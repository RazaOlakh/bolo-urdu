package app.bolo.urdumix;
import java.io.*;
import java.net.*;
import java.nio.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import java.util.UUID;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;

final class Groq {
 static final int MAX=16000*600;
 static final String URL_STRING="https://api.groq.com/openai/v1/audio/transcriptions";
 static byte[] header(int samples){
  ByteBuffer b=ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
  b.put("RIFF".getBytes(UTF_8)).putInt(36+samples*2).put("WAVEfmt ".getBytes(UTF_8));
  b.putInt(16).putShort((short)1).putShort((short)1).putInt(16000).putInt(32000);
  b.putShort((short)2).putShort((short)16).put("data".getBytes(UTF_8)).putInt(samples*2);
  return b.array();
 }
 static String field(String boundary,String name,String value){
  return "--"+boundary+"\r\nContent-Disposition: form-data; name=\""+name+"\"\r\n\r\n"+value+"\r\n";
 }
 static byte[] prefix(String b){
  return prefix(b,LanguageMode.MIXED);
 }
 static byte[] prefix(String b,LanguageMode mode){
  return (field(b,"model","whisper-large-v3")+field(b,"language",mode.language())+field(b,"temperature","0")+
   field(b,"prompt",mode.prompt())+
   "--"+b+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(UTF_8);
 }
 volatile HttpsURLConnection connection;
 volatile boolean cancelled;
 void cancel(){
  cancelled=true;
  HttpsURLConnection h=connection;
  if(h!=null)new Thread(h::disconnect).start();
 }
 int error=105;
 String send(String key,short[] pcm,int count)throws Exception{
  return send(key,pcm,count,LanguageMode.MIXED);
 }
 String send(String key,short[] pcm,int count,LanguageMode mode)throws Exception{
  String b=UUID.randomUUID().toString();
  byte[] head=prefix(b,mode),tail=("\r\n--"+b+"--\r\n").getBytes(UTF_8);
  HttpsURLConnection h=(HttpsURLConnection)new URL(URL_STRING).openConnection();
  connection=h;
  try{
   if(cancelled)return "";
   h.setInstanceFollowRedirects(false);h.setUseCaches(false);
   h.setConnectTimeout(15000);h.setReadTimeout(60000);
   h.setRequestMethod("POST");h.setDoOutput(true);
   h.setRequestProperty("Authorization","Bearer "+key);
   h.setRequestProperty("Content-Type","multipart/form-data; boundary="+b);
   h.setFixedLengthStreamingMode(head.length+44+count*2+tail.length);
   try(OutputStream out=new BufferedOutputStream(h.getOutputStream())){
    out.write(head);out.write(header(count));
    ByteBuffer buf=ByteBuffer.allocate(16384).order(ByteOrder.LITTLE_ENDIAN);
    for(int i=0;i<count;i+=8192){
     if(cancelled)return "";
     int n=Math.min(8192,count-i);
     buf.asShortBuffer().put(pcm,i,n);out.write(buf.array(),0,n*2);
    }
    out.write(tail);
   }
   int status=h.getResponseCode();
   if(status!=200){error=(status==401||status==403)?101:status==429?102:104;return "";}
   StringBuilder json=new StringBuilder();
   try(BufferedReader reader=new BufferedReader(new InputStreamReader(h.getInputStream(),UTF_8))){
    String line;while((line=reader.readLine())!=null)json.append(line);
   }
   error=103;
   String text=new JSONObject(json.toString()).getString("text").trim();
   return text.matches("(?s).*[\u0900-\u097F].*")?"":text;
  }finally{connection=null;h.disconnect();}
 }
}
