#Requires -Version 7.3
param([switch]$Development,[switch]$PrepareOnly,[switch]$Access)
if($Access -and ($Development -or $PrepareOnly)){throw 'Use -Access by itself'}
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
Set-Location $PSScriptRoot
$kit="$env:USERPROFILE\AppData\Local\Temp\BoloKit"
$env:JAVA_HOME=(Get-ChildItem "$kit\jdk-*" -Directory | Select-Object -First 1).FullName
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$tools="$kit\android-15"
$jar="$kit\android-35\android.jar"
$off="$kit\offline"
$model="$off\sherpa-onnx-whisper-small"
$b="$env:TEMP\run-$([guid]::NewGuid().ToString('N'))"
New-Item -ItemType Directory -Force "$b\classes","$b\test" | Out-Null
$manifestPath='AndroidManifest.xml'
$resources='res'
if($Access){
 $manifestPath="$b\AndroidManifest.xml"
 $resources="$b\res"
 Copy-Item res $resources -Recurse
 (Get-Content "$resources\drawable\logo.xml" -Raw).Replace('#123342','#382267').Replace('#60EDD0','#F5EEFF') | Set-Content "$resources\drawable\logo.xml" -Encoding utf8NoBOM
 (Get-Content AndroidManifest.xml -Raw).Replace('package="app.bolo.urdumix"','package="app.bolo.urdumix.access"').Replace('android:name=".','android:name="app.bolo.urdumix.').Replace('Bolo Urdu','Bolo 1.22').Replace('Bolo · Append','Bolo 1.22 · Append') | Set-Content $manifestPath -Encoding utf8NoBOM
}
& "$tools\aapt2.exe" compile --dir $resources -o "$b\res.zip"
& "$tools\aapt2.exe" link -I $jar --manifest $manifestPath -o "$b\plain.apk" "$b\res.zip"
javac -encoding UTF-8 --release 11 -cp "$jar;$off\classes.jar;$off\kotlin.jar" -d "$b\classes" src\TouchGuide.java src\Mix.java src\Lexicon.java src\DictionaryView.java src\Main.java src\Panel.java src\Dictation.java src\Bubble.java src\CursorService.java src\Tiny.java src\LocalSpeech.java src\Groq.java src\Vault.java src\Polish.java src\Examples.java src\Review.java src\Append.java
javac -encoding UTF-8 --release 11 -cp "$b\classes" -d "$b\test" test\Check.java
java -cp "$b\classes;$b\test" app.bolo.urdumix.Check
jar cf "$b\program.jar" -C "$b\classes" .
java -cp "$off\r8.jar" com.android.tools.r8.D8 --min-api 29 --lib $jar --output $b "$b\program.jar" "$off\classes.jar" "$off\kotlin.jar"
jar uf "$b\plain.apk" -C $b classes.dex
New-Item -ItemType Directory -Force "$b\lib\arm64-v8a","$b\assets" | Out-Null
Push-Location $b
try {
 jar xf "$off\runtime.aar" jni/arm64-v8a
 foreach($so in 'libonnxruntime.so','libsherpa-onnx-jni.so','libsherpa-onnx-c-api.so','libsherpa-onnx-cxx-api.so'){
  Copy-Item -LiteralPath "$b\jni\arm64-v8a\$so" -Destination "$b\lib\arm64-v8a\$so"
 }
} finally { Pop-Location }
New-Item -ItemType Directory -Force "$b\assets\licenses" | Out-Null
foreach($notice in 'Kotlin','ONNXRuntime','Sherpa','Whisper'){
 Copy-Item "$PSScriptRoot\licenses\$notice.txt" "$b\assets\licenses"
}
Copy-Item "$PSScriptRoot\LICENSE" "$b\assets\licenses\Bolo.txt"
Copy-Item "$model\small-encoder.int8.onnx","$model\small-decoder.int8.onnx","$model\small-tokens.txt" "$b\assets"
Copy-Item "$kit\tiny\libbolo_tiny.so" "$b\lib\arm64-v8a"
Copy-Item "$kit\tiny\hi-mr-ur.tzf","$kit\tiny\silero_vad.onnx" "$b\assets"
Copy-Item "$kit\tiny\lib\LICENSE" "$b\assets\licenses\TinyASR.txt"
Copy-Item "$kit\tiny\Silero-LICENSE" "$b\assets\licenses\Silero.txt"
jar uf0 "$b\plain.apk" -C $b lib -C $b assets
& "$tools\zipalign.exe" -f -P 16 4 "$b\plain.apk" "$b\aligned.apk"
$keyDir=if($Development){"$env:LOCALAPPDATA\BoloUrduDev"}else{"$env:USERPROFILE\AppData\Local\BoloUrduBuild"}
New-Item -ItemType Directory -Force $keyDir | Out-Null
$version=([xml](Get-Content AndroidManifest.xml -Raw)).manifest.versionName
if($PrepareOnly){
 $unsigned=Join-Path $keyDir "Bolo-Urdu-$version-unsigned.apk"
 & "$tools\zipalign.exe" -c -P 16 4 "$b\aligned.apk"
 & "$tools\aapt2.exe" dump badging "$b\aligned.apk" | Select-String "^package:"
 Copy-Item -LiteralPath "$b\aligned.apk" -Destination $unsigned
 Get-FileHash $unsigned | Format-List Hash
 return
}
if($Access){
 $apk="Bolo-Access-$version.apk"
 & ./sign-access.ps1 -InputApk "$b\aligned.apk" -OutputApk "$PSScriptRoot\$apk"
}elseif($Development){
 $key="$keyDir\development.p12"
 $apk="Bolo-Urdu-$version-dev.apk"
 if(!(Test-Path $key)){
  keytool -genkeypair -keystore $key -storetype PKCS12 -storepass android -alias development -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=Bolo Development"
 }
 java -jar "$tools\lib\apksigner.jar" sign --ks $key --ks-pass pass:android --out $apk "$b\aligned.apk"
}else{
$key="$keyDir\bolo.p12"
if(!(Test-Path $key)){throw 'Missing original signing keystore'}
if(!$env:BOLO_KEY){$env:BOLO_KEY=Read-Host 'Signing password' -MaskInput}
$apk="Bolo-Urdu-$version.apk"
java -jar "$tools\lib\apksigner.jar" sign --ks $key --ks-pass env:BOLO_KEY --out $apk "$b\aligned.apk"
}
java -jar "$tools\lib\apksigner.jar" verify --verbose $apk
$entries=jar tf $apk
foreach($name in 'lib/arm64-v8a/libbolo_tiny.so','assets/hi-mr-ur.tzf','assets/silero_vad.onnx','lib/arm64-v8a/libsherpa-onnx-jni.so','lib/arm64-v8a/libonnxruntime.so','assets/small-decoder.int8.onnx','assets/small-encoder.int8.onnx','assets/small-tokens.txt'){
 if($entries -notcontains $name){throw "Missing $name"}
}
& "$tools\aapt2.exe" dump badging $apk | Select-String 'package:|permission|sdkVersion|launchable'
