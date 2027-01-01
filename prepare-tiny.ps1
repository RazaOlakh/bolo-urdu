#Requires -Version 7.3
# Requires Rust with aarch64-linux-android and armv7-linux-androideabi, Python 3, Git and Android NDK r27d.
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
if(!(Test-Path "$w/Silero-LICENSE")){curl.exe -fsSL https://raw.githubusercontent.com/snakers4/silero-vad/master/LICENSE -o "$w/Silero-LICENSE"}
cargo build --manifest-path "$w/lib/Cargo.toml" --target-dir "$w/android" --release --features c-api --target aarch64-linux-android
$bin="$ndk/toolchains/llvm/prebuilt/windows-x86_64/bin"
& "$bin/aarch64-linux-android29-clang.cmd" -shared -fPIC -O2 '-Wl,-z,max-page-size=16384,--exclude-libs,ALL,--no-undefined' "-I$w/lib/include" "$PSScriptRoot/native/tiny.c" "$w/android/aarch64-linux-android/release/libtinyasr.a" -landroid -llog -ldl -lm -o "$w/libbolo_tiny.so"
& "$bin/llvm-strip.exe" "$w/libbolo_tiny.so"
& "$bin/llvm-nm.exe" -D --defined-only "$w/libbolo_tiny.so"
New-Item -ItemType Directory -Force "$w/armv7" | Out-Null
cargo rustc --manifest-path "$w/lib/Cargo.toml" --target-dir "$w/android" --release --features c-api --target armv7-linux-androideabi -- -C target-feature=+neon
& "$bin/armv7a-linux-androideabi29-clang.cmd" -shared -fPIC -O2 '-Wl,-z,max-page-size=16384,--exclude-libs,ALL,--no-undefined' "-I$w/lib/include" "$PSScriptRoot/native/tiny.c" "$w/android/armv7-linux-androideabi/release/libtinyasr.a" -landroid -llog -ldl -lm -o "$w/armv7/libbolo_tiny.so"
& "$bin/llvm-strip.exe" "$w/armv7/libbolo_tiny.so"
& "$bin/llvm-nm.exe" -D --defined-only "$w/armv7/libbolo_tiny.so"
