package app.bolo.urdumix;

import android.content.res.AssetManager;
import java.nio.charset.StandardCharsets;
import org.json.*;

final class Tiny {
 static { System.loadLibrary("bolo_tiny"); }
 private final StringBuilder text=new StringBuilder();
 private native boolean run(AssetManager assets,short[] pcm,int size,LocalSpeech job);
 // Each native callback delivers one UTF-8 word array.
 private void append(byte[] utf8) throws JSONException {
  JSONArray words=new JSONArray(new String(utf8,StandardCharsets.UTF_8));
  for(int i=0;i<words.length();i++){
   JSONObject word=words.getJSONObject(i);
   if(text.length()>0&&!word.optBoolean("join"))text.append(' ');
   text.append(word.getString("text"));
  }
 }
 String decode(AssetManager assets,short[] pcm,int size,LocalSpeech job) throws Exception {
  if(!run(assets,pcm,size,job))throw new IllegalStateException();
  return text.toString().trim();
 }
}
