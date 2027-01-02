package app.bolo.urdumix;

// Stable IDs are persisted by both the app and bubble. New packs use immutable
// sherpa-onnx revisions. Never change a file in place under an existing name.
final class OfflineCatalog {
 private static ModelPack whisper(String name,int id,int edits,String slug,String revision,
                                  long enc,String encHash,long dec,String decHash){
  String root="https://huggingface.co/csukuangfj/sherpa-onnx-whisper-"+slug+"/resolve/"+revision+"/";
  return new ModelPack("Whisper "+name,id,edits,root,
   new ModelPack.Part(slug+"-encoder.int8.onnx",enc,encHash),
   new ModelPack.Part(slug+"-decoder.int8.onnx",dec,decHash),
   new ModelPack.Part(slug+"-tokens.txt",816730L,"b34b360dbb493e781e479794586d661700670d65564001f23024971d1f2fa126"));
 }

 // Word edits on the same Urdu corpus. See docs/dictation-tests.md.
 static final ModelPack[] ALL={
  ModelPack.TINY,
  whisper("Tiny",105,230,"tiny","65176e2deb88badc814a94058666cadccc29b61c",
   12937772L,"d24fb083ae3b1041fc24e97971d60e280c9342201fbb67b0ab428a8b4a51a434",
   89855401L,"d2fece8dd42771f1df975c6c0445770d0c292bf7547c2cae04a6c0cc57540925"),
  whisper("Base",106,162,"base","bb53ee204431c90d314c1cc08d28d23e5b7927cc",
   29120534L,"0b8fb1304b6109976038efff5ace81720e00386f3ff6b54ee8c75291ca0a1e11",
   130672026L,"9759d217388a01b3a4c7c15533201067b48ae819c4daafc8624e64b9409dc02d"),
  ModelPack.SMALL,
  whisper("Medium",107,96,"medium","8c31d28503847560985df21f90e14f0c736e075e",
   374196283L,"1c54582b4d829de0089f6cb63bbbdb3bf7555398bacaf855fbecf1a84dfd193e",
   571059257L,"595d00a338a365a7bfa0ca7f296cabc639583bef770ab6130df90f49a6412747"),
  whisper("Turbo",108,196,"turbo","2ca6ff69fc878651b770880507669577ac41c2ff",
   674716297L,"b02dcdf54f348741e93fe732b67d933c8dcb6735655f710640143081db38878b",
   361080764L,"20accd02388482eb3a46bd615631adfdc85e1eb2c7db9ea3f02a40ffe6b81547"),
  whisper("Large V3",109,99,"large-v3","2a6507094dd6020d939d78e3f1834a1d06267fca",
   766671985L,"d531cf17248acc43e8c09b472a0877055e770877857a5332fc1304b36534ec85",
   1008265203L,"ebc6bfd88e162a46cb3edee8a7e727e1dcbc65cabecb19e2573695e4d495e1af")
 };
 static ModelPack find(int id){
  for(ModelPack pack:ALL)if(pack.id==id)return pack;
  return null;
 }
}
