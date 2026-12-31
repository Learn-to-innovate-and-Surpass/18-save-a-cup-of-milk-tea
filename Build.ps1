# Local APK build for Windows (PowerShell 7, JDK 17+ and Android SDK 36).
[CmdletBinding()]
param(
    [string] $Sdk = $env:ANDROID_HOME,
    [string] $JavaHome = $env:JAVA_HOME,
    [string] $Output = (Join-Path $PSScriptRoot 'out'),
    [string] $SigningDir = (Join-Path $env:LOCALAPPDATA 'YibeiUpgrade\signing'),
    [string] $Tools = '36.0.0'
)
$ErrorActionPreference='Stop'
if (!$Sdk -or !$JavaHome) { throw 'Set ANDROID_HOME and JAVA_HOME first.' }
if (!$IsWindows) { throw 'The signing password is protected by Windows DPAPI. Run this script on Windows.' }
$bt=Join-Path $Sdk "build-tools\$Tools"
$platform=Join-Path $Sdk 'platforms\android-36\android.jar'
$java=Join-Path $JavaHome 'bin\java.exe'
$javac=Join-Path $JavaHome 'bin\javac.exe'

$keytool=Join-Path $JavaHome 'bin\keytool.exe'
$aapt=Join-Path $bt 'aapt2.exe'
$d8=Join-Path $bt 'lib\d8.jar'
$sign=Join-Path $bt 'lib\apksigner.jar'
$align=Join-Path $bt 'zipalign.exe'
foreach($file in @($platform,$java,$javac,$keytool,$aapt,$d8,$sign,$align)) {
    if (!(Test-Path -LiteralPath $file -PathType Leaf)) {throw "Missing $file"}
}
function Invoke-BuildTool {
    $Program=$args[0]
    $cliArgs=$args[1..($args.Length-1)]
    & $Program @cliArgs
    if ($LASTEXITCODE -ne 0) { throw "Failed ($LASTEXITCODE) $Program" }
}
$main=Join-Path $PSScriptRoot 'app\src\main'
$leaf='yibei-build-' + [Guid]::NewGuid().ToString('N')
$stage=Join-Path $env:TEMP $leaf
$intended=[IO.Path]::GetFullPath($stage)
if (Test-Path -LiteralPath $stage) {throw "Build directory exists $stage"}
try {
foreach ($dir in @('src','classes','dex','tests')) {
    New-Item -ItemType Directory -Force -Path (Join-Path $stage $dir) | Out-Null
}
$stage=(Resolve-Path -LiteralPath $stage).Path
New-Item -Path $Output -ItemType Directory -Force | Out-Null
$Output=(Resolve-Path -LiteralPath $Output).Path
Copy-Item -LiteralPath $main -Destination "$stage\inputs" -Recurse
$main=Join-Path $stage 'inputs'
$goal=Join-Path $main 'java\app\yibei\upgrade\Goal.java'
Invoke-BuildTool $javac --release 11 -encoding UTF-8 -d "$stage\tests" $goal "$PSScriptRoot\test\GoalTest.java"
Invoke-BuildTool $java -cp "$stage\tests" app.yibei.upgrade.GoalTest
Invoke-BuildTool $aapt compile --dir "$main\res" -o "$stage\resources.zip"
Invoke-BuildTool $aapt link -I $platform --manifest "$main\AndroidManifest.xml" --java "$stage\src" --min-sdk-version 23 --target-sdk-version 36 -o "$stage\base.apk" "$stage\resources.zip"
$files=(Get-ChildItem -LiteralPath "$main\java","$stage\src" -Filter '*.java' -File -Recurse).FullName
Invoke-BuildTool $javac --release 8 '-Xlint:-options' -encoding UTF-8 '-g:source,lines' -classpath $platform -d "$stage\classes" @files
[IO.Compression.ZipFile]::CreateFromDirectory("$stage\classes","$stage\classes.jar")
Invoke-BuildTool $java -cp $d8 com.android.tools.r8.D8 --min-api 23 --release --lib $platform --output "$stage\dex" "$stage\classes.jar"
$zip=[IO.Compression.ZipFile]::Open("$stage\base.apk",[IO.Compression.ZipArchiveMode]::Update)
try {
    foreach ($dex in (Get-ChildItem -LiteralPath "$stage\dex" -Filter 'classes*.dex')) {
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,$dex.FullName,$dex.Name,[IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
} finally {$zip.Dispose()}
Invoke-BuildTool $align -f -p 4 "$stage\base.apk" "$stage\aligned.apk"
$key=Join-Path $SigningDir 'upgrade.p12'
$passFile=Join-Path $SigningDir 'password.dpapi'
$alias='upgrade'
New-Item -Path $SigningDir -ItemType Directory -Force | Out-Null
if ((Test-Path -LiteralPath $key) -and !(Test-Path -LiteralPath $passFile)) {
    throw 'Existing key without DPAPI passphrase. Restore its matching passphrase file.'
}
if (!(Test-Path -LiteralPath $passFile)) {
    $bytes=New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
    $secret=ConvertTo-SecureString ([Convert]::ToBase64String($bytes)) -AsPlainText -Force
    $secret | ConvertFrom-SecureString | Set-Content -LiteralPath $passFile -Encoding ascii -NoNewline
    [Array]::Clear($bytes,0,$bytes.Length)
}
$secure=Get-Content -LiteralPath $passFile -Raw | ConvertTo-SecureString
$env:YIBEI_LOCAL_KEY=([PSCredential]::new('app',$secure)).GetNetworkCredential().Password
try {
    if (!(Test-Path -LiteralPath $key)) {
        Invoke-BuildTool $keytool -genkeypair -keystore $key -storetype PKCS12 '-storepass:env' YIBEI_LOCAL_KEY '-keypass:env' YIBEI_LOCAL_KEY -alias $alias -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity 18000 -dname 'CN=Yibei Upgrade, O=Personal App, C=CN' -noprompt
    }
    Invoke-BuildTool $java --enable-native-access=ALL-UNNAMED -jar $sign sign --ks $key --ks-key-alias $alias --ks-pass env:YIBEI_LOCAL_KEY --key-pass env:YIBEI_LOCAL_KEY --v4-signing-enabled false --out "$stage\app.apk" "$stage\aligned.apk"
} finally { Remove-Item -LiteralPath 'Env:\YIBEI_LOCAL_KEY' -ErrorAction SilentlyContinue }
Invoke-BuildTool $java --enable-native-access=ALL-UNNAMED -jar $sign verify --verbose --print-certs "$stage\app.apk"
Invoke-BuildTool $align -c -p 4 "$stage\app.apk"
Invoke-BuildTool $aapt dump badging "$stage\app.apk" | Select-String "^package:|^minSdkVersion|^sdkVersion|^targetSdkVersion|^uses-permission|^application-label:|^launchable-activity"
$apk=Join-Path $Output '省一杯奶茶.apk'
Copy-Item -LiteralPath "$stage\app.apk" -Destination $apk -Force
Get-FileHash -LiteralPath $apk -Algorithm SHA256 | Format-List
Write-Host "APK $apk"
} finally {
    if (Test-Path -LiteralPath $stage -PathType Container) {
        $created=Get-Item -LiteralPath $stage -Force
        if ($created.FullName -eq $intended -and $created.Name -eq $leaf -and
            !($created.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
            Remove-Item -LiteralPath $created.FullName -Recurse -Force
        }
    }
}

