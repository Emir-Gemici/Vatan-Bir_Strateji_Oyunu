param(
    [string]$OutDir = "",
    [string]$ExeName = "",
    [string]$Channel = "M4",
    [string]$GitSha = "",
    [switch]$CommercialClean,
    [switch]$DemoBuild,
    [switch]$SkipTests
)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if ($DemoBuild) { $CommercialClean = $true }
if (!$env:JAVA_HOME) { $env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11" }
$bin = "$env:JAVA_HOME\bin"
$csc = "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
if (!(Test-Path -LiteralPath $csc)) { throw "csc.exe bulunamadı: $csc" }

[xml]$pom = Get-Content pom.xml -Raw -Encoding UTF8
$ver = $pom.project.version
if (!$GitSha) {
    try { $GitSha = (git rev-parse --short HEAD 2>$null).Trim() } catch { $GitSha = "local" }
    if (!$GitSha) { $GitSha = "local" }
}
$profileName = if ($DemoBuild) { "Demo" } elseif ($CommercialClean) { "CommercialClean" } else { "Full" }
$isDemoStr = if ($DemoBuild) { "true" } else { "false" }
if (!$ExeName) {
    $chanPart = if ($Channel) { "-$Channel" } else { "" }
    $ExeName = "VATAN-v$ver$chanPart-$profileName-Windows-x64.exe"
}

$dest = if ($OutDir) { [IO.Path]::GetFullPath($OutDir) } else { Join-Path $PWD "target\windows-$([guid]::NewGuid().ToString('N').Substring(0,8))" }
$inputDir = "$dest\input"
$runtime = "$dest\runtime"
$exe = "$dest\$ExeName"

$mvnProps = @(
    "-Dvatan.build.channel=$Channel",
    "-Dvatan.build.profile=$profileName",
    "-Dvatan.demo.build=$isDemoStr",
    "-Dvatan.git.sha=$GitSha"
)
if ($SkipTests) { $mvnProps += "-DskipTests" }

if ($CommercialClean) {
    if ($SkipTests) {
        .\mvnw.cmd -B -Pcommercial-clean @mvnProps clean package
    } else {
        .\mvnw.cmd -B -Pcommercial-clean @mvnProps clean test package
    }
} else {
    .\mvnw.cmd -B @mvnProps clean package
}
if ($LASTEXITCODE) { throw "Maven failed" }

New-Item -ItemType Directory -Force -Path $inputDir | Out-Null
$jar = "$($pom.project.artifactId)-$ver.jar"
if ($CommercialClean) {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $z = [IO.Compression.ZipFile]::OpenRead("$PWD\target\$jar")
    $mp3Cnt = ($z.Entries | Where-Object { $_.FullName -match '\.mp3$|^voice/' }).Count
    $lgplCnt = ($z.Entries | Where-Object { $_.FullName -match '^(javazoom|org/tritonus)/' }).Count
    $z.Dispose()
    Write-Output "COMMERCIAL_CLEAN_CHECK MP3_COUNT=$mp3Cnt LGPL_COUNT=$lgplCnt"
    if ($mp3Cnt -ne 0 -or $lgplCnt -ne 0) {
        throw "CommercialClean violation: MP3_COUNT=$mp3Cnt LGPL_COUNT=$lgplCnt"
    }
}
Copy-Item -LiteralPath "target\$jar" -Destination "$inputDir\vatan.jar"

& "$bin\jlink.exe" --add-modules java.se,jdk.unsupported,jdk.charsets,jdk.localedata,jdk.crypto.ec,jdk.zipfs,jdk.unsupported.desktop,jdk.accessibility,jdk.management --include-locales en,tr --strip-debug --no-header-files --no-man-pages --output $runtime
if ($LASTEXITCODE) { throw "jlink failed" }

$jpArgs = @(
    "--type", "app-image",
    "--name", "VATAN",
    "--input", $inputDir,
    "--dest", $dest,
    "--main-jar", "vatan.jar",
    "--main-class", "com.vatan.main.Vatan",
    "--runtime-image", $runtime,
    "--java-options", "-Dfile.encoding=UTF-8",
    "--java-options", "-Dprism.dirtyopts=false",
    "--java-options", "--enable-native-access=ALL-UNNAMED",
    "--app-version", $pom.project.version
)
if ($DemoBuild) {
    $jpArgs += @("--arguments", "--demo", "--arguments", "--clean-audio")
}
& "$bin\jpackage.exe" @jpArgs
if ($LASTEXITCODE) { throw "jpackage failed" }

# Native GPU Routing: keep unpatched VATAN-PowerSave.exe (+ matching .cfg!) and patch primary VATAN.exe with .vgpu exports
$nativeExe = "$dest\VATAN\VATAN.exe"
$powerSaveExe = "$dest\VATAN\VATAN-PowerSave.exe"
(Get-Item -LiteralPath $nativeExe).IsReadOnly = $false
Copy-Item -LiteralPath $nativeExe -Destination $powerSaveExe -Force
(Get-Item -LiteralPath $powerSaveExe).IsReadOnly = $false
Copy-Item -LiteralPath "$dest\VATAN\app\VATAN.cfg" -Destination "$dest\VATAN\app\VATAN-PowerSave.cfg" -Force

& "$bin\java.exe" -cp "target\$jar" com.vatan.gpu.PeGpuExportPatcher "$nativeExe"
if ($LASTEXITCODE) { throw "PeGpuExportPatcher failed" }

# Verify exports via Windows kernel LoadLibraryExW + GetProcAddress
$verifyCode = @"
using System;
using System.Runtime.InteropServices;
public static class ExportCheck {
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    static extern IntPtr LoadLibraryExW(string path, IntPtr file, uint flags);
    [DllImport("kernel32.dll", CharSet = CharSet.Ansi, SetLastError = true)]
    static extern IntPtr GetProcAddress(IntPtr module, string name);
    [DllImport("kernel32.dll")]
    static extern bool FreeLibrary(IntPtr module);
    public static void Verify(string discreteExe, string powerSaveExe) {
        IntPtr h1 = LoadLibraryExW(discreteExe, IntPtr.Zero, 1);
        if (h1 == IntPtr.Zero) throw new Exception("LoadLibraryExW failed on " + discreteExe);
        try {
            IntPtr pNv = GetProcAddress(h1, "NvOptimusEnablement");
            IntPtr pAmd = GetProcAddress(h1, "AmdPowerXpressRequestHighPerformance");
            IntPtr pJli = GetProcAddress(h1, "jvmLauncherGetAPI");
            if (pNv == IntPtr.Zero || pAmd == IntPtr.Zero || pJli == IntPtr.Zero)
                throw new Exception("Missing required exports on VATAN.exe");
            int nvVal = Marshal.ReadInt32(pNv);
            int amdVal = Marshal.ReadInt32(pAmd);
            if (nvVal != 1 || amdVal != 1)
                throw new Exception("Unexpected GPU export values: nv=" + nvVal + " amd=" + amdVal);
            Console.WriteLine("GPU_EXPORTS_OK VATAN.exe NvOptimusEnablement=" + nvVal + " AmdPowerXpressRequestHighPerformance=" + amdVal + " jvmLauncherGetAPI=OK");
        } finally { FreeLibrary(h1); }

        IntPtr h2 = LoadLibraryExW(powerSaveExe, IntPtr.Zero, 1);
        if (h2 == IntPtr.Zero) throw new Exception("LoadLibraryExW failed on " + powerSaveExe);
        try {
            if (GetProcAddress(h2, "NvOptimusEnablement") != IntPtr.Zero ||
                GetProcAddress(h2, "AmdPowerXpressRequestHighPerformance") != IntPtr.Zero)
                throw new Exception("VATAN-PowerSave.exe must not export GPU high-perf hints");
            Console.WriteLine("POWERSAVE_OK VATAN-PowerSave.exe unpatched");
        } finally { FreeLibrary(h2); }
    }
}
"@
Add-Type -TypeDefinition $verifyCode
[ExportCheck]::Verify($nativeExe, $powerSaveExe)

$noticesSrc = "src\main\resources\META-INF\THIRD_PARTY_NOTICES.txt"
if (Test-Path -LiteralPath $noticesSrc) {
    Copy-Item -LiteralPath $noticesSrc -Destination "$dest\VATAN\THIRD_PARTY_NOTICES.txt" -Force
    Copy-Item -LiteralPath $noticesSrc -Destination "$dest\THIRD_PARTY_NOTICES.txt" -Force
}

$infoVer = "$ver-$Channel-$profileName+$GitSha"
$asmInfoPath = "$dest\AssemblyInfo.generated.cs"
$asmInfo = @"
using System.Reflection;
[assembly: AssemblyTitle("VATAN 3D — v$ver-$Channel ($profileName)")]
[assembly: AssemblyProduct("VATAN")]
[assembly: AssemblyVersion("$ver.0")]
[assembly: AssemblyFileVersion("$ver.0")]
[assembly: AssemblyInformationalVersion("$infoVer")]
"@
[IO.File]::WriteAllText($asmInfoPath, $asmInfo, (New-Object Text.UTF8Encoding($false)))

Add-Type -AssemblyName System.IO.Compression.FileSystem
[IO.Compression.ZipFile]::CreateFromDirectory("$dest\VATAN", "$dest\game.zip", [IO.Compression.CompressionLevel]::Fastest, $false)
& $csc /nologo /target:winexe /platform:x64 /optimize+ /codepage:65001 /define:CUSTOM_ASSEMBLY_INFO /reference:System.IO.Compression.dll /reference:System.IO.Compression.FileSystem.dll "/resource:$dest\game.zip,game.zip" "/out:$exe" scripts\WindowsLauncher.cs $asmInfoPath
if ($LASTEXITCODE) { throw "Windows launcher build failed" }

$check = Start-Process -FilePath $exe -ArgumentList "--extract `"$dest\check`"" -WindowStyle Hidden -Wait -PassThru
if ($check.ExitCode) { throw "Extraction failed" }
$srcFiles = Get-ChildItem "$dest\VATAN" -File -Recurse
$chkFiles = Get-ChildItem "$dest\check" -File -Recurse
if ($srcFiles.Count -ne $chkFiles.Count) { throw "Extracted file count mismatch: $($srcFiles.Count) vs $($chkFiles.Count)" }
$srcFiles | ForEach-Object {
    $copy = "$dest\check" + $_.FullName.Substring("$dest\VATAN".Length)
    if ((Get-FileHash -LiteralPath $_.FullName).Hash -ne (Get-FileHash -LiteralPath $copy).Hash) { throw "Mismatch: $copy" }
}
Remove-Item -LiteralPath "$dest\check" -Recurse -Force -ErrorAction SilentlyContinue

$sha = (Get-FileHash -Algorithm SHA256 -LiteralPath $exe).Hash.ToLowerInvariant()
$shaFile = "$exe.sha256"
[IO.File]::WriteAllText($shaFile, "$sha  $ExeName`n", (New-Object Text.UTF8Encoding($false)))
Write-Output "EXE_PATH=$exe"
Write-Output "SHA256=$sha"
Write-Output "SHA256_FILE=$shaFile"
Get-FileHash $exe | Format-List
