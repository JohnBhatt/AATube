Set-Location $PSScriptRoot
if(!$env:COVE_PASS){throw "Set COVE_PASS before building"}
New-Item -Force -ItemType Directory classes,dex | Out-Null
$ErrorActionPreference='Stop'
$env:JAVA_HOME=(Resolve-Path jdk17.0.21_1).Path
$env:Path="$env:JAVA_HOME\bin;$PWD\android-15;$env:Path"
$jar='android-35/android.jar'
javac --release 8 -classpath $jar -d classes src/Player.java
if($LASTEXITCODE){throw 'compile'}
$files=(Get-ChildItem classes -Recurse -Filter *.class).FullName
d8.bat --min-api 26 --lib $jar --output dex $files
if($LASTEXITCODE){throw 'dex'}
aapt.exe package -f -M AndroidManifest.xml -S res -I $jar -F raw.apk dex
if($LASTEXITCODE){throw 'package'}
zipalign.exe -f 4 raw.apk aligned.apk
if(!(Test-Path player.jks)){keytool -genkeypair -keystore player.jks -alias cove -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Cove Local" -storepass:env COVE_PASS -keypass:env COVE_PASS}
$out='AATube.apk'
apksigner.bat sign --v4-signing-enabled false --ks player.jks --ks-pass env:COVE_PASS --out $out aligned.apk
apksigner.bat verify --verbose $out
aapt.exe list $out



