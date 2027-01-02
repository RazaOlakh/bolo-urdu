package app.bolo.urdumix;
import android.media.*;
import java.io.File;
import com.k2fsa.sherpa.onnx.*;
import java.util.Arrays;
import java.util.concurrent.*;

final class LocalSpeech {
 static final int RATE=16000;
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 final ModelPack pack;
 static OfflineRecognizer model;
 static ModelPack loaded;
 private static String loadedLanguage;
 // Only the serial decoder worker may access the native recognizer.
 static void unload(){
  if(model!=null){model.release();model=null;}
  loaded=null;loadedLanguage=null;
 }
 volatile boolean stop,cancel;
 final Panel panel;
 final int id;
 final File dir;
 final Groq cloud;
 final boolean correct,tiny,compare;
 final LanguageMode mode;
 final long tap=Panel.now();
 volatile boolean ready;
 long latency;
 LocalSpeech(Panel p,int token,boolean online,ModelPack pack,boolean compare){this.pack=pack;this.mode=p.sessionMode;this.tiny=pack==ModelPack.TINY;this.compare=compare;panel=p;id=token;dir=ModelDialog.folder(p.c);correct=online&&mode==LanguageMode.MIXED&&p.prefs.getBoolean("polish",false);cloud=online?new Groq():null;}
 void cancel(){cancel=true;if(cloud!=null)cloud.cancel();}
 void start(){new Thread(this::capture,"BoloAudio").start();}
 void fail(){
  fail(cloud==null?100:106);
 }
 void fail(int code){
  panel.post(()->{if(panel.generation==id&&!cancel)panel.error(code);});
 }
 void upload(short[] raw,int n){
  if(cancel)return;
  int loud=0;
  for(int i=0;i<n;i++)if(Math.abs((int)raw[i])>180)loud++;
  if(n<1600||loud<100){fail(103);return;}
  String key;
  try{key=Vault.read(panel.prefs);}catch(Exception e){fail(101);return;}
  try{
   String text=cloud.send(key,raw,n,mode);
   if(text.isEmpty()){fail(cloud.error);return;}
   if(correct&&!cancel)panel.post(()->{if(!cancel&&id==panel.generation)panel.label.setText("Groq · Editing…");});
   Review review=new Review(text);review.readyMs=latency;
   if(correct&&!cancel&&panel.prefs.getBoolean("polish",false))Polish.correct(cloud,key,review);
   panel.post(()->{
    if(cancel||id!=panel.generation)return;
    panel.session.segment(review.output);
    panel.displayDraft();
    Main.remember(review.report(panel.draft));
    panel.finishText();
   });
  }catch(Exception e){fail(cloud.error);}
 }
 void tinyDecode(short[] audio,int size){
  unload();
  if(cancel)return;
  String result;
  try{result=new Tiny().decode(dir,audio,size,this);}
  catch(Exception|LinkageError e){fail(100);return;}
  if(cancel)return;
  if(!compare){
   panel.post(()->{
    if(cancel||id!=panel.generation)return;
    if(!result.isEmpty())panel.session.segment(result);
    else {panel.error(103);return;}
    panel.finishText();
   });
   return;
  }
  panel.post(()->{if(!cancel&&id==panel.generation)panel.label.setText("Groq …");});
  String other;
  try{other=cloud.send(Vault.read(panel.prefs),audio,size);}
  catch(Exception e){other="";}
  String report="TinyASR · Urdu\n"+(result.isEmpty()?"—":result)+"\n\nGroq · Whisper Large V3\n"+
    (other.isEmpty()?"No transcript · check connection, key and quota":other);
  panel.post(()->{
   if(cancel||id!=panel.generation)return;
   panel.end();
   panel.label.setText("Comparison ready · 5 min");
   Main.remember(report);
   ((Main)panel.c).compare();
  });
 }
 void capture(){
  AudioRecord mic=null;
  try{
   int min=AudioRecord.getMinBufferSize(RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
   if(min<0)throw new IllegalStateException();
   mic=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,RATE,
    AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min*2,16000));
   if(cancel)return;
   mic.startRecording();
   if(mic.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IllegalStateException();
   // Give Whisper sentence context while leaving headroom in its 30 s window.
   short[] raw=new short[(tiny||cloud!=null?5:25)*RATE];
   int n=0;
   while(!cancel&&!stop){
    int count=mic.read(raw,n,Math.min(800,raw.length-n));
    if(count<=0)throw new IllegalStateException();
    if(!ready){
     latency=Panel.now()-tap;ready=true;
     panel.post(()->{if(!stop&&!cancel&&id==panel.generation)panel.label.setText("بولیں … آخر میں Stop دبائیں");});
    }
    n+=count;
    if(n==raw.length){
     if(tiny||cloud!=null){
      if(n==Groq.MAX)break;
      raw=Arrays.copyOf(raw,Math.min(Groq.MAX,n*2));continue;
     }
     int cut=quietPoint(raw);
     queue(Arrays.copyOf(raw,cut),false);
     System.arraycopy(raw,cut,raw,0,n-cut);n-=cut;
    }
   }
   mic.stop();
   if(tiny||cloud!=null){
    mic.release();mic=null;
    if(!stop&&!cancel){
     panel.post(()->{
      if(stop||cancel||id!=panel.generation)return;
      String limit="10 min limit · Tap Stop to transcribe";
      panel.label.setText(limit);
      if(panel.sink!=null)android.widget.Toast.makeText(panel.c,limit,1).show();
     });
     while(!stop&&!cancel)android.os.SystemClock.sleep(100);
    }
    if(!cancel){
     if(tiny){
      final short[] audio=raw;
      final int size=n;
      worker.execute(()->tinyDecode(audio,size));
     }else upload(raw,n);
    }
    return;
   }
   if(!cancel)queue(Arrays.copyOf(raw,n),true);
  }catch(RuntimeException e){fail();}
  finally{if(mic!=null)mic.release();}
 }
 static int quietPoint(short[] data){
  long best=Long.MAX_VALUE;int cut=data.length;
  for(int i=data.length-RATE*3/2;i<=data.length-1600;i+=800){
   long energy=0;
   for(int j=i;j<i+1600;j++)energy+=(long)data[j]*data[j];
   if(energy<best){best=energy;cut=i+800;}
  }
  return cut;
 }
 static OfflineRecognizer load(File dir,ModelPack pack,String language){
  OfflineWhisperModelConfig w=new OfflineWhisperModelConfig();
  w.setEncoder(pack.file(dir,0).getPath());w.setDecoder(pack.file(dir,1).getPath());
  w.setLanguage(language);w.setTask("transcribe");
  OfflineModelConfig m=new OfflineModelConfig();m.setWhisper(w);
  m.setTokens(pack.file(dir,2).getPath());m.setNumThreads(4);m.setModelType("whisper");
  OfflineRecognizerConfig cfg=new OfflineRecognizerConfig();cfg.setModelConfig(m);
  return new OfflineRecognizer(null,cfg);
 }
 String decode(short[] raw){
  int loud=0;
  float[] samples=new float[raw.length+RATE*3/2];
  for(int i=0;i<raw.length;i++){
   samples[i]=raw[i]/32768f;
   if(Math.abs((int)raw[i])>180)loud++;
  }
  if(loud<100||raw.length<1600)return "";
  if(!pack.ready(dir))throw new IllegalStateException();
  if(model==null||loaded!=pack||!mode.language().equals(loadedLanguage)){
   unload();model=load(dir,pack,mode.language());loaded=pack;loadedLanguage=mode.language();
  }
  OfflineStream stream=model.createStream();
  try{
   stream.acceptWaveform(samples,RATE);model.decode(stream);
   return model.getResult(stream).getText().trim();
  }finally{stream.release();}
 }
 void queue(short[] raw,boolean last){
  worker.execute(()->{
   if(cancel)return;
   try{
    String result=decode(raw);
    if(result.matches("(?s).*[\\u0900-\\u097F].*")){fail();return;}
    panel.post(()->{
     if(cancel||id!=panel.generation)return;
     if(!result.isEmpty())panel.session.segment(result);
     if(last)panel.finishText();else panel.displayDraft();
    });
   }catch(RuntimeException|LinkageError|OutOfMemoryError e){unload();fail();}
  });
 }
}




