param(
    [string]$OutDir = "",
    [string]$ExeName = "VATAN-3D-Windows-x64.exe"
)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if (!$env:JAVA_HOME) { $env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11" }
$bin = "$env:JAVA_HOME\bin"
$csc = "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
if (!(Test-Path -LiteralPath $csc)) { throw "csc.exe bulunamadı: $csc" }
$dest = if ($OutDir) { $OutDir } else { Join-Path $PWD "target\windows-$([guid]::NewGuid().ToString('N').Substring(0,8))" }
$inputDir = "$dest\input"
$runtime = "$dest\runtime"
$exe = "$dest\$ExeName"
New-Item -ItemType Directory -Force -Path $inputDir | Out-Null

.\mvnw.cmd -B clean package
if ($LASTEXITCODE) { throw "Maven failed" }
[xml]$pom = Get-Content pom.xml -Raw -Encoding UTF8
$jar = "$($pom.project.artifactId)-$($pom.project.version).jar"
Copy-Item -LiteralPath "target\$jar" -Destination "$inputDir\vatan.jar"
& "$bin\jlink.exe" --add-modules java.se,jdk.unsupported,jdk.charsets,jdk.localedata,jdk.crypto.ec,jdk.zipfs,jdk.unsupported.desktop,jdk.accessibility,jdk.management --include-locales en,tr --strip-debug --no-header-files --no-man-pages --output $runtime
if ($LASTEXITCODE) { throw "jlink failed" }
& "$bin\jpackage.exe" --type app-image --name VATAN --input $inputDir --dest $dest --main-jar vatan.jar --main-class com.vatan.main.Vatan --runtime-image $runtime --java-options "-Dfile.encoding=UTF-8" --java-options "--enable-native-access=ALL-UNNAMED" --app-version $pom.project.version
if ($LASTEXITCODE) { throw "jpackage failed" }
Add-Type -AssemblyName System.IO.Compression.FileSystem
[IO.Compression.ZipFile]::CreateFromDirectory("$dest\VATAN", "$dest\game.zip", [IO.Compression.CompressionLevel]::Fastest, $false)
& $csc /nologo /target:winexe /platform:x64 /optimize+ /codepage:65001 /reference:System.IO.Compression.dll /reference:System.IO.Compression.FileSystem.dll "/resource:$dest\game.zip,game.zip" "/out:$exe" scripts\WindowsLauncher.cs
if ($LASTEXITCODE) { throw "Windows launcher build failed" }
$check = Start-Process -FilePath $exe -ArgumentList "--extract `"$dest\check`"" -WindowStyle Hidden -Wait -PassThru
if ($check.ExitCode) { throw "Extraction failed" }
Get-ChildItem "$dest\VATAN" -File -Recurse | ForEach-Object {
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
