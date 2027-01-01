package app.bolo.urdumix;

import java.io.File;
import java.nio.charset.StandardCharsets;
import org.json.*;

final class Tiny {
 static { System.loadLibrary("bolo_tiny"); }
 private final StringBuilder text=new StringBuilder();
 private native boolean runFile(String path,String vad,short[] pcm,int size,LocalSpeech job);
 // Each native callback delivers one UTF-8 word array.
 private void append(byte[] utf8) throws JSONException {
  JSONArray words=new JSONArray(new String(utf8,StandardCharsets.UTF_8));
  for(int i=0;i<words.length();i++){
   JSONObject word=words.getJSONObject(i);
   if(text.length()>0&&!word.optBoolean("join"))text.append(' ');
   text.append(word.getString("text"));
  }
 }
 String decode(File dir,short[] pcm,int size,LocalSpeech job) throws Exception {
  if(!runFile(ModelPack.TINY.file(dir,0).getPath(),ModelPack.TINY.file(dir,1).getPath(),pcm,size,job))throw new IllegalStateException();
  return text.toString().trim();
 }
}
