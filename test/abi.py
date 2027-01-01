"""Inspect both Android ARM payloads in the signed release."""
import sys
import zipfile

libraries = {"libbolo_tiny.so", "libonnxruntime.so", "libsherpa-onnx-jni.so",
             "libsherpa-onnx-c-api.so", "libsherpa-onnx-cxx-api.so"}
with zipfile.ZipFile(sys.argv[1]) as apk:
    assert apk.testzip() is None
    for abi, elf_class, machine in [("armeabi-v7a", 1, 40), ("arm64-v8a", 2, 183)]:
        prefix = "lib/" + abi + "/"
        names = [p[len(prefix):] for p in apk.namelist() if p.startswith(prefix) and p.endswith(".so")]
        assert len(names) == len(libraries) and set(names) == libraries, names
        for name in names:
            data = apk.read(prefix + name)
            assert data[:6] == b"\x7fELF" + bytes([elf_class, 1]), (abi, name)
            assert int.from_bytes(data[18:20], "little") == machine, (abi, name)
            if name == "libbolo_tiny.so":
                assert b"Java_app_bolo_urdumix_Tiny_runFile\0" in data
        print(abi, "verified", len(names), "native libraries and TinyASR JNI entry point")
