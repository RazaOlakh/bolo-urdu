#Requires -Version 7.3
param([Parameter(Mandatory)][string]$InputApk,[Parameter(Mandatory)][string]$OutputApk)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
$dir="$env:USERPROFILE\AppData\Local\BoloUrduBuild\Access120"
$key="$dir\access.p12"
$secret="$dir\password.dpapi"
$tools="$env:USERPROFILE\AppData\Local\Temp\BoloKit\android-15"
$info=& "$tools\aapt2.exe" dump badging $InputApk
if(!$info[0].StartsWith("package: name='app.bolo.urdumix.access' ") -or !($info -match "^launchable-activity: name='app.bolo.urdumix.Main'")){throw 'Wrong application identity'}
if(Test-Path $OutputApk){throw 'Output already exists'}
if(!(Test-Path $dir)){
 New-Item -ItemType Directory -Path $dir | Out-Null
 $sid=[Security.Principal.WindowsIdentity]::GetCurrent().User.Value
 icacls.exe $dir /inheritance:r /grant:r "*${sid}:(OI)(CI)F" | Out-Null
 $bytes=[Security.Cryptography.RandomNumberGenerator]::GetBytes(36)
 try{
  $encrypted=[Security.Cryptography.ProtectedData]::Protect($bytes,$null,'CurrentUser')
  [IO.File]::WriteAllBytes($secret,$encrypted)
 }finally{[Array]::Clear($bytes,0,$bytes.Length)}
}
$password=[Security.Cryptography.ProtectedData]::Unprotect([IO.File]::ReadAllBytes($secret),$null,'CurrentUser')
try{
 $env:BOLO_ACCESS_SIGN=[Convert]::ToBase64String($password)
 if(!(Test-Path $key)){
  if(Test-Path "$dir\certificate.txt"){throw 'Missing existing keystore'}
  keytool -genkeypair -alias boloaccess -keystore $key -storetype PKCS12 -storepass:env BOLO_ACCESS_SIGN -keyalg RSA -keysize 3072 -validity 12000 -dname "CN=Bolo Access"
 }
 keytool -list -alias boloaccess -keystore $key -storepass:env BOLO_ACCESS_SIGN | Out-Null
 $candidate=Join-Path (Split-Path $InputApk) 'access-signed.apk'
 java -jar "$tools\lib\apksigner.jar" sign --ks $key --ks-key-alias boloaccess --ks-pass env:BOLO_ACCESS_SIGN --out $candidate $InputApk
}finally{
 [Array]::Clear($password,0,$password.Length)
 $env:BOLO_ACCESS_SIGN=$null
}
$cert=java -jar "$tools\lib\apksigner.jar" verify --print-certs $candidate
$fingerprint=($cert -match '^Signer #1 certificate SHA-256 digest: ')[0]
if(!$fingerprint){throw 'No certificate'}
if(Test-Path "$dir\certificate.txt"){
 if((Get-Content "$dir\certificate.txt") -ne $fingerprint){throw 'Certificate mismatch'}
}else{Set-Content "$dir\certificate.txt" $fingerprint}
$fingerprint
[IO.File]::Copy($candidate,$OutputApk,$false)
