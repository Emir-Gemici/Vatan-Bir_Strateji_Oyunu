param(
    [string]$OutDir = "",
    [string]$ExeName = "",
    [string]$Channel = "Release",
    [string]$GitSha = "",
    [string]$BuildId = "",
    [string]$SigningThumbprint = "",
    [switch]$Offline,
    [switch]$CommercialClean,
    [switch]$DemoBuild,
    [switch]$SkipTests
)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if ($DemoBuild) { $CommercialClean = $true }

# Sign the two VATAN launchers after GPU export patching and before embedding.
# A requested signing run must never silently produce an unsigned candidate.
$certificate = $null
if ($SigningThumbprint) {
    if ($SigningThumbprint -notmatch '^[0-9a-fA-F]{40}$') { throw 'Invalid signing certificate thumbprint' }
    $matchesFound = @(Get-ChildItem -Path Cert:\CurrentUser\My,Cert:\LocalMachine\My -CodeSigningCert |
        Where-Object { $_.Thumbprint -eq $SigningThumbprint -and $_.HasPrivateKey -and
            $_.NotBefore -le (Get-Date) -and $_.NotAfter -gt (Get-Date) })
    if (!$matchesFound.Count) { throw 'No usable code signing certificate with this thumbprint' }
    $certificate = $matchesFound[0]
} else {
    Write-Warning 'Unsigned local QA package. Windows App Control may block execution.'
}

function Set-VatanExecutableSignature([string]$FilePath) {
    if (!$certificate) { return }
    $null = Set-AuthenticodeSignature -LiteralPath $FilePath -Certificate $certificate -HashAlgorithm SHA256
    $signature = Get-AuthenticodeSignature -LiteralPath $FilePath
    if ($signature.Status -ne 'Valid' -or $signature.SignerCertificate.Thumbprint -ne $SigningThumbprint) {
        throw "Authenticode verification failed for $FilePath ($($signature.Status))"
    }
}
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
if (!$BuildId) { $BuildId = [DateTime]::UtcNow.ToString("yyyyMMddTHHmmssZ", [Globalization.CultureInfo]::InvariantCulture) }
if ($Channel -notmatch '^[A-Za-z0-9_.-]{1,24}$' -or $GitSha -notmatch '^(local|[0-9a-fA-F]{7,40})$' -or
    $BuildId -notmatch '^[A-Za-z0-9_-]{1,32}$') { throw "Invalid version metadata" }
$profileName = if ($DemoBuild) { "Demo" } elseif ($CommercialClean) { "CommercialClean" } else { "Full" }
$baseProfile = if ($CommercialClean) { "CommercialClean" } else { "Full" }
$versionLabel = if ($Channel -eq 'Release') { $ver -replace '\.0$','' } else { "$ver-$Channel" }
if (!$ExeName) {
    $ExeName = "VATAN-v$versionLabel-$profileName-$GitSha-$BuildId-Windows-x64.exe"
}
if ($ExeName -ne [IO.Path]::GetFileName($ExeName) -or !$ExeName.EndsWith(".exe")) { throw "Invalid EXE name" }

$dest = if ($OutDir) { [IO.Path]::GetFullPath($OutDir) } else { Join-Path $PWD "target\windows-$([guid]::NewGuid().ToString('N').Substring(0,8))" }
$inputDir = "$dest\input"
$runtime = "$dest\runtime"
$exe = "$dest\$ExeName"
if ((Test-Path -LiteralPath $dest) -and (Get-ChildItem -LiteralPath $dest -Force | Select-Object -First 1)) {
    throw "Use a fresh output folder: $dest"
}

$mvnProps = @(
    "-Dvatan.build.channel=$Channel",
    "-Dvatan.build.profile=$baseProfile",
    "-Dvatan.build.id=$BuildId",
    "-Dvatan.demo.build=false",
    "-Dvatan.git.sha=$GitSha"
)
if ($Offline) { $mvnProps += "-o" }
if ($SkipTests) { $mvnProps += "-DskipTests" }

if ($CommercialClean) {
    if ($SkipTests) {
        .\mvnw.cmd -B '-Pcommercial-clean,windows-x64' @mvnProps clean package
    } else {
        .\mvnw.cmd -B '-Pcommercial-clean,windows-x64' @mvnProps clean test package
    }
} else {
    .\mvnw.cmd -B '-Pwindows-x64' @mvnProps clean package
}
if ($LASTEXITCODE) { throw "Maven failed" }

New-Item -ItemType Directory -Force -Path $inputDir | Out-Null
$jar = "$($pom.project.artifactId)-$ver.jar"
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zNative = [IO.Compression.ZipFile]::OpenRead("$PWD\target\$jar")
$nonWinCnt = ($zNative.Entries | Where-Object { $_.FullName -match '\.(so|dylib)$|^(linux|macos)/' }).Count
$zNative.Dispose()
Write-Output "WINDOWS_X64_NATIVE_CHECK NON_WIN_COUNT=$nonWinCnt"
if ($nonWinCnt -ne 0) {
    throw "windows-x64 profile violation: NON_WIN_COUNT=$nonWinCnt"
}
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
$productJar = "$inputDir\vatan.jar"
if ($DemoBuild) {
    & "$bin\java.exe" "-Dfile.encoding=UTF-8" -cp "target\$jar" --source 21 scripts\ChapterOneImage.java "target\$jar" $productJar "$dest\chapter1-stage"
    if ($LASTEXITCODE) { throw "Chapter 1 source compilation failed" }
} else {
    Copy-Item -LiteralPath "target\$jar" -Destination $productJar
}
& "$bin\java.exe" "-Dfile.encoding=UTF-8" "-Duser.home=$dest\package-test" "-Dvatan.profile.dir=$dest\package-test\.vatan" `
    "-Dvatan.require.isolated.profile=true" -cp $productJar --source 21 scripts\VerifyWindowsImage.java `
    $productJar $profileName $ver $Channel $GitSha $BuildId
if ($LASTEXITCODE) { throw "Staged image verification failed" }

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
Set-VatanExecutableSignature $nativeExe
Set-VatanExecutableSignature $powerSaveExe
[ExportCheck]::Verify($nativeExe, $powerSaveExe)

$noticesSrc = "src\main\resources\META-INF\THIRD_PARTY_NOTICES.txt"
Copy-Item -LiteralPath $noticesSrc -Destination "$dest\VATAN\THIRD_PARTY_NOTICES.txt"
Copy-Item -LiteralPath $noticesSrc -Destination "$dest\THIRD_PARTY_NOTICES.txt"
$licenseDir = "$dest\VATAN\licenses"
New-Item -ItemType Directory -Path $licenseDir | Out-Null
foreach ($name in @(
    'Apache-2.0', 'CC-BY-4.0', 'GLFW-zlib', 'LWJGL-BSD-3-Clause',
    'OpenJFX-GPL-2-with-classpath', 'OpenJFX-ASSEMBLY-EXCEPTION', 'OpenJFX-ADDITIONAL-LICENSE-INFO',
    'OpenJFX-Mesa', 'OpenJFX-JPEG', 'Jackson-core-NOTICE', 'Jackson-databind-NOTICE',
    'Jackson-core-FastDoubleParser-NOTICE', 'Jackson-core-thirdparty-LICENSE'
)) {
    $license = Join-Path $PSScriptRoot "licenses\$name.txt"
    if ((Get-Item -LiteralPath $license).Length -lt 100) { throw "Invalid license notice: $name" }
    Copy-Item -LiteralPath $license -Destination $licenseDir
}
if (!$CommercialClean) {
    $lgplLicense = Join-Path $PSScriptRoot "licenses\LGPL-2.1.txt"
    if ((Test-Path -LiteralPath $lgplLicense) -and (Get-Item -LiteralPath $lgplLicense).Length -ge 100) {
        Copy-Item -LiteralPath $lgplLicense -Destination $licenseDir
    } else {
        Write-Warning 'scripts\licenses\LGPL-2.1.txt is absent; Full bundles LGPL-2.1 audio libraries (mp3spi/jlayer/tritonus-share). Add the authentic GNU LGPL-2.1 text before external distribution.'
    }
}

$infoVer = "$ver-$Channel-$profileName+$GitSha.$BuildId"
$meta = [ordered]@{
    version = "$ver"; channel = $Channel; profile = $profileName; gitSha = $GitSha; buildId = $BuildId
    exeName = $ExeName; jarSha256 = (Get-FileHash -LiteralPath $productJar -Algorithm SHA256).Hash.ToLowerInvariant()
    licenseFiles = @(Get-ChildItem -LiteralPath $licenseDir -File | Sort-Object Name | ForEach-Object {
        [ordered]@{ name = $_.Name; sha256 = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant() }
    })
    noticesSha256 = (Get-FileHash -LiteralPath $noticesSrc -Algorithm SHA256).Hash.ToLowerInvariant()
    distribution = $(if ($Channel -eq 'Release') { 'release' } else { 'local-qa' })
    launcherSigning = $(if ($certificate) { $certificate.Thumbprint } else { 'unsigned' })
}
$utf8 = New-Object Text.UTF8Encoding($false)
[IO.File]::WriteAllText("$dest\VATAN\BUILD.json", ($meta | ConvertTo-Json), $utf8)
$asmInfoPath = "$dest\AssemblyInfo.generated.cs"
$asmInfo = @"
using System.Reflection;
[assembly: AssemblyTitle("VATAN 3D — v$versionLabel ($profileName)")]
[assembly: AssemblyProduct("VATAN")]
[assembly: AssemblyVersion("$ver.0")]
[assembly: AssemblyFileVersion("$ver.0")]
[assembly: AssemblyInformationalVersion("$infoVer")]
"@
[IO.File]::WriteAllText($asmInfoPath, $asmInfo, (New-Object Text.UTF8Encoding($false)))

Add-Type -AssemblyName System.IO.Compression.FileSystem
[IO.Compression.ZipFile]::CreateFromDirectory("$dest\VATAN", "$dest\game.zip", [IO.Compression.CompressionLevel]::Fastest, $false)
$symbols = if ($DemoBuild) { "CUSTOM_ASSEMBLY_INFO,DEMO" } else { "CUSTOM_ASSEMBLY_INFO" }
& $csc /nologo /target:winexe /platform:x64 /optimize+ /codepage:65001 "/define:$symbols" /reference:System.IO.Compression.dll /reference:System.IO.Compression.FileSystem.dll "/resource:$dest\game.zip,game.zip" "/out:$exe" scripts\WindowsLauncher.cs $asmInfoPath
if ($LASTEXITCODE) { throw "Windows launcher build failed" }
Set-VatanExecutableSignature $exe

$check = Start-Process -FilePath $exe -ArgumentList "--extract `"$dest\check`"" -WindowStyle Hidden -Wait -PassThru
if ($check.ExitCode) { throw "Extraction failed" }
$srcFiles = Get-ChildItem "$dest\VATAN" -File -Recurse
$chkFiles = Get-ChildItem "$dest\check" -File -Recurse
if ($srcFiles.Count -ne $chkFiles.Count) { throw "Extracted file count mismatch: $($srcFiles.Count) vs $($chkFiles.Count)" }
$srcFiles | ForEach-Object {
    $copy = "$dest\check" + $_.FullName.Substring("$dest\VATAN".Length)
    if ((Get-FileHash -LiteralPath $_.FullName).Hash -ne (Get-FileHash -LiteralPath $copy).Hash) { throw "Mismatch: $copy" }
}
Write-Output "EXTRACTED_OK files=$($chkFiles.Count)"

$sha = (Get-FileHash -Algorithm SHA256 -LiteralPath $exe).Hash.ToLowerInvariant()
$meta['exeSha256'] = $sha
$meta['zipSha256'] = (Get-FileHash -LiteralPath "$dest\game.zip" -Algorithm SHA256).Hash.ToLowerInvariant()
$meta['extractedFilesVerified'] = $chkFiles.Count
[IO.File]::WriteAllText("$exe.json", ($meta | ConvertTo-Json), $utf8)
$shaFile = "$exe.sha256"
[IO.File]::WriteAllText($shaFile, "$sha  $ExeName`n", (New-Object Text.UTF8Encoding($false)))
Write-Output "EXE_PATH=$exe"
Write-Output "SHA256=$sha"
Write-Output "SHA256_FILE=$shaFile"
Get-FileHash $exe | Format-List
