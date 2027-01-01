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
  File dir=Files.createTempDirectory("bolo-models").toFile();
  ModelPack.Part part=new ModelPack.Part("test",3,"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
  ModelPack pack=new ModelPack("test",0,part);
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
  if(args.length>0){
   File live=Files.createTempDirectory("bolo-live").toFile();
   for(ModelPack m:new ModelPack[]{ModelPack.TINY,ModelPack.SMALL}){
    for(ModelPack.Part p:m.parts){
     m.fetch(live,p,new URL(ModelPack.BASE+p.name));
     System.out.println(p.name+" verified");
    }
    if(!m.ready(live))throw new AssertionError();
    m.clear(live);
   }
   Files.delete(live.toPath());
  }
 }
}
