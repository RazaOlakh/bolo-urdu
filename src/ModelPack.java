package app.bolo.urdumix;

import java.io.*;
import java.net.*;
import java.security.*;
import java.util.Locale;

// Weight files only. Native libraries remain in the signed APK.
final class ModelPack {
 static final String BASE="https://github.com/RazaOlakh/bolo-urdu/releases/download/models-v1/";
 static final ModelPack TINY=new ModelPack("TinyASR",104,32,BASE,
  new Part("hi-mr-ur.tzf",42916681,"8b936c34c4aa1857425c016e5e304db87419129d3509835fd539ade5ddd4a133"),
  new Part("silero_vad.onnx",2204103,"f6f4407b41e05e277e7f5cfd9b9ae957b1dfe763c6076a934734c0b448e09b31"));
 static final ModelPack SMALL=new ModelPack("Whisper Small",102,116,BASE,
  new Part("small-encoder.int8.onnx",112442483,"4cbe7b22fa9026b843b60a68640c747de05bafb1a11b57edc0e66c232d9f33a9"),
  new Part("small-decoder.int8.onnx",262226114,"acad50b5c782696e91b55914cc5ab4f756f1532f76e22aa6fc615f39fb69a8ee"),
  new Part("small-tokens.txt",816730,"b34b360dbb493e781e479794586d661700670d65564001f23024971d1f2fa126"));
 static final class Part {
  final String name,sha;
  final long length;
  Part(String name,long length,String sha){this.name=name;this.length=length;this.sha=sha;}
 }
 final String title,source;
 final int id,edits;
 String errorRate(){return edits<0?"Not tested":String.format(Locale.ROOT,"%.1f%%",100.0*edits/284);}
 boolean large(){return total>=900000000L;}
 final Part[] parts;
 final long total;
 volatile boolean running,pause,removing;
 volatile String status="";
 ModelPack(String title,int id,int edits,String source,Part... parts){
  this.edits=edits;this.source=source;
  this.title=title;this.id=id;this.parts=parts;
  long n=0;for(Part p:parts)n+=p.length;total=n;
 }
 File file(File dir,int i){return new File(dir,parts[i].name);}
 boolean ready(File dir){
  if(removing)return false;
  for(Part p:parts)if(new File(dir,p.name).length()!=p.length)return false;
  return true;
 }
 long bytes(File dir){
  long n=0;
  for(Part p:parts)n+=Math.min(p.length,Math.max(new File(dir,p.name).length(),new File(dir,p.name+".part").length()));
  return n;
 }
 static String mb(long bytes){return String.format(Locale.ROOT,"%.1f MB",bytes/1000000.0);}
 synchronized void start(File dir){
  if(running||removing||ready(dir))return;
  running=true;pause=false;status="Connecting…";
  new Thread(()->{
   try{
    if(!dir.isDirectory()&&!dir.mkdirs()&&!dir.isDirectory())throw new IOException();
    if(dir.getUsableSpace()<total-bytes(dir)+5000000L){status="Free up storage and retry";return;}
    for(Part p:parts){
     if(pause)break;
     fetch(dir,p,new URL(source+p.name));
    }
    status=ready(dir)?"": "Paused";
   }catch(IOException|RuntimeException e){status=pause?"Paused":"Download failed · Retry";}
   finally{running=false;}
  },"Download-"+id).start();
 }
 void fetch(File dir,Part p,URL url)throws IOException{
  File target=new File(dir,p.name),tmp=new File(dir,p.name+".part");
  if(target.length()==p.length)return;
  long offset=tmp.length();
  if(offset>p.length){discard(tmp);offset=0;}
  byte[] buf=new byte[65536];
  if(offset<p.length){
   status="Downloading…";
   HttpURLConnection c=(HttpURLConnection)url.openConnection();
   try{
    c.setConnectTimeout(15000);c.setReadTimeout(20000);
    c.setRequestProperty("Accept-Encoding","identity");
    if(offset>0)c.setRequestProperty("Range","bytes="+offset+"-");
    int code=c.getResponseCode();
    if(code==200)offset=0;
    else if(code!=206||!("bytes "+offset+"-"+(p.length-1)+"/"+p.length).equals(c.getHeaderField("Content-Range")))
     throw new IOException("Unexpected model response");
    try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(tmp,offset>0)){
     int n;
     while(!pause&&(n=in.read(buf))!=-1){
      offset+=n;
      if(offset>p.length)throw new IOException("Oversized model");
      out.write(buf,0,n);
     }
    }
   }finally{c.disconnect();}
  }
  if(pause)return;
  if(tmp.length()!=p.length)throw new IOException("Incomplete");
  status="Verifying…";
  MessageDigest hash;
  try{hash=MessageDigest.getInstance("SHA-256");}catch(NoSuchAlgorithmException e){throw new IOException(e);}
  try(InputStream in=new FileInputStream(tmp)){
   int n;while(!pause&&(n=in.read(buf))!=-1)hash.update(buf,0,n);
  }
  if(pause)return;
  StringBuilder hex=new StringBuilder();
  for(byte b:hash.digest())hex.append(String.format(Locale.ROOT,"%02x",b&255));
  if(!p.sha.equals(hex.toString())){discard(tmp);throw new IOException("Verification failed");}
  if(!tmp.renameTo(target))throw new IOException("Install failed");
 }
 private static void discard(File f)throws IOException{
  if(f.exists()&&!f.delete())throw new IOException("Delete failed");
 }
 void clear(File dir)throws IOException{
  for(Part p:parts){discard(new File(dir,p.name));discard(new File(dir,p.name+".part"));}
 }
}
