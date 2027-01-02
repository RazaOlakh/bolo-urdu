package app.bolo.urdumix;

import java.io.*;
import java.net.*;
import java.nio.file.*;

public class PackCheck {
 static URL mock(int status,String bytes)throws Exception{
  return new URL(null,"https://test.invalid/",new URLStreamHandler(){
   protected URLConnection openConnection(URL u){
    return new HttpURLConnection(u){
     public int getResponseCode(){return status;}
     public String getHeaderField(String name){return "bytes 1-2/3";}
     public InputStream getInputStream(){
      if(status==206&&!"bytes=1-".equals(getRequestProperty("Range")))throw new AssertionError();
      return new ByteArrayInputStream(bytes.getBytes());
     }
     public void disconnect(){}
     public boolean usingProxy(){return false;}
     public void connect(){}
    };
   }
  });
 }
 public static void main(String[] args)throws Exception{
  if(OfflineCatalog.ALL.length!=7||OfflineCatalog.find(101)!=null||OfflineCatalog.find(103)!=null||
    OfflineCatalog.find(102)!=ModelPack.SMALL||OfflineCatalog.find(104)!=ModelPack.TINY||
    !"11.3%".equals(ModelPack.TINY.errorRate()))throw new AssertionError("Voice selection or score");
  java.util.Set<String> names=new java.util.HashSet<>();
  for(ModelPack m:OfflineCatalog.ALL){
   if(OfflineCatalog.find(m.id)!=m||m.edits<0||m.total<=0||m.parts.length!=(m==ModelPack.TINY?2:3))
    throw new AssertionError(m.title);
   if(!m.source.equals(ModelPack.BASE)&&!m.source.matches("https://huggingface[.]co/csukuangfj/sherpa-onnx-whisper-[a-z0-9-]+/resolve/[a-f0-9]{40}/"))
    throw new AssertionError(m.source);
   for(ModelPack.Part p:m.parts){
    if(!names.add(p.name)||p.name.contains("/")||!p.sha.matches("[a-f0-9]{64}")||p.length<=0)
     throw new AssertionError(p.name);
    if(args.length>0&&args[0].equals("probe")){
     HttpURLConnection c=(HttpURLConnection)new URL(m.source+p.name).openConnection();
     c.setConnectTimeout(15000);c.setReadTimeout(20000);
     c.setRequestProperty("Accept-Encoding","identity");c.setRequestProperty("Range","bytes=1-");
     try{
      int code=c.getResponseCode();
      if(code==200?c.getContentLengthLong()!=p.length:code!=206||
        !("bytes 1-"+(p.length-1)+"/"+p.length).equals(c.getHeaderField("Content-Range")))
       throw new IOException(p.name+" status "+code);
      System.out.println(p.name+" HTTP "+code);
     }finally{c.disconnect();}
    }
   }
   System.out.println(m.title+" "+ModelPack.mb(m.total)+" "+m.errorRate());
  }
  File dir=Files.createTempDirectory("bolo-models").toFile();
  ModelPack.Part part=new ModelPack.Part("test",3,"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
  ModelPack pack=new ModelPack("test",0,0,ModelPack.BASE,part);
  for(int status:new int[]{200,206}){
   Files.writeString(new File(dir,"test.part").toPath(),"a");
   pack.fetch(dir,part,mock(status,status==206?"bc":"abc"));
   if(!pack.ready(dir)||pack.bytes(dir)!=3)throw new AssertionError();
   pack.clear(dir);
  }
  for(String invalid:new String[]{"a","axc","abcd"}){
   try{pack.fetch(dir,part,mock(200,invalid));throw new AssertionError();}
   catch(IOException expected){}
   if(pack.ready(dir))throw new AssertionError();
   pack.clear(dir);
  }
  pack.pause=true;
  pack.fetch(dir,part,mock(200,"abc"));
  if(pack.ready(dir))throw new AssertionError();
  pack.clear(dir);
  Files.delete(dir.toPath());
  System.out.println("Resume, restart, pause, deletion, truncation and integrity checks passed");
  if(args.length>0&&args[0].equals("live")){
   File live=Files.createTempDirectory("bolo-live").toFile();
   for(ModelPack m:new ModelPack[]{ModelPack.TINY,ModelPack.SMALL}){
    for(ModelPack.Part p:m.parts){
     m.fetch(live,p,new URL(m.source+p.name));
     System.out.println(p.name+" verified");
    }
    if(!m.ready(live))throw new AssertionError();
    m.clear(live);
   }
   Files.delete(live.toPath());
  }
 }
}
