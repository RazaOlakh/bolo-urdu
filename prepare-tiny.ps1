#Requires -Version 7.3
# Requires Rust with aarch64-linux-android, Python 3, Git and Android NDK r27d.
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
$w="$env:USERPROFILE\AppData\Local\Temp\BoloKit\tiny"
$ndk=if($env:ANDROID_NDK_HOME){$env:ANDROID_NDK_HOME}else{"$w\android-ndk-r27d"}
$rev='82df8aaa266baacd80f54f80459028dd24e55b31'
New-Item -ItemType Directory -Force $w | Out-Null
if(!(Test-Path "$w/lib")){
 git clone --no-checkout --filter=blob:none https://github.com/dkaraush/tinyasr.git "$w/lib"
 git -C "$w/lib" checkout $rev -- src include LICENSE Cargo.toml
}
git -C "$w/lib" ls-tree -r $rev -- src include LICENSE Cargo.toml | ForEach-Object {
 $a=$_ -split '\s+'
 if((git -C "$w/lib" hash-object $a[3]) -ne $a[2]){throw $a[3]}
}
$files=@{
 'hi-mr-ur.tzf.gz'='5F537351717B1770462A9D5B5C073E02A8F861B7610AFCF517F7B7127CFF3840'
 'silero_vad.onnx.gz'='4F4FD094F7D05A852D037C5C190C91FD2C0B87047F4F788DA63AD7322E7FBC13'
}
foreach($file in $files.Keys){
 if(!(Test-Path "$w/$file")){curl.exe -fsSL "https://raw.githubusercontent.com/dkaraush/tinyasr/$rev/models/$file" -o "$w/$file"}
 if((Get-FileHash "$w/$file").Hash -ne $files[$file]){throw $file}
 python -c "import gzip,pathlib,sys; p=pathlib.Path(sys.argv[1]); p.with_suffix('').write_bytes(gzip.decompress(p.read_bytes()))" "$w/$file"
}
if(!(Test-Path "$w/Silero-LICENSE")){curl.exe -fsSL https://raw.githubusercontent.com/snakers4/silero-vad/master/LICENSE -o "$w/Silero-LICENSE"}
cargo build --manifest-path "$w/lib/Cargo.toml" --target-dir "$w/android" --release --features c-api --target aarch64-linux-android
$bin="$ndk/toolchains/llvm/prebuilt/windows-x86_64/bin"
& "$bin/aarch64-linux-android29-clang.cmd" -shared -fPIC -O2 '-Wl,-z,max-page-size=16384,--exclude-libs,ALL,--no-undefined' "-I$w/lib/include" "$PSScriptRoot/native/tiny.c" "$w/android/aarch64-linux-android/release/libtinyasr.a" -landroid -llog -ldl -lm -o "$w/libbolo_tiny.so"
& "$bin/llvm-strip.exe" "$w/libbolo_tiny.so"
& "$bin/llvm-nm.exe" -D --defined-only "$w/libbolo_tiny.so"
