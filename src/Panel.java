package app.bolo.urdumix;
import android.content.*;
import android.content.pm.PackageManager;
import android.speech.*;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.ArrayList;

class Panel extends LinearLayout {
 final Context c;
 final TextView label,preview;
 final Button mic,accept;
 final SharedPreferences prefs;
 SpeechRecognizer recognizer;
 LocalSpeech local;
 boolean busy=false;
 boolean phoneReady=false;
 Dictation session;
 boolean recordHistory;
 long started;
 int failures;
 static long now(){return SystemClock.elapsedRealtime();}
 String draft="";
 int generation;
 interface Sink {boolean put(String value);}
 final Sink sink;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 static GradientDrawable bg(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;
 }
 TextView line(String text,int size,int color){
  TextView v=new TextView(c);v.setText(text);v.setTextColor(color);v.setTextSize(size);v.setGravity(Gravity.CENTER);v.setPadding(0,dp(3),0,dp(3));addView(v);return v;
 }
 LinearLayout row(){
  LinearLayout v=new LinearLayout(c);v.setGravity(Gravity.CENTER);addView(v,-1,-2);return v;
 }
 Button button(LinearLayout row,String name,boolean primary,Runnable action){
  Button b=new Button(c);b.setText(name);b.setAllCaps(false);b.setTextSize(15);b.setPadding(dp(3),0,dp(3),0);
  b.setTextColor(primary?0xff09202c:0xffe6f4fa);b.setBackground(bg(primary?0xffc7b5ff:0xff363149,dp(16)));
  b.setMinHeight(dp(49));b.setSingleLine(false);
  LayoutParams lp=new LayoutParams(0,LayoutParams.WRAP_CONTENT,1);lp.setMargins(dp(3),dp(4),dp(3),dp(4));row.addView(b,lp);
  b.setOnClickListener(v->action.run());return b;
 }
 Panel(Context context,Sink output){
  super(context);c=context;sink=output;prefs=c.getSharedPreferences("words",0);Lexicon.get(c);
  setBackgroundColor(0xff141320);setPadding(dp(10),dp(6),dp(10),dp(8));setOrientation(VERTICAL);
  label=line("BOLO   /   اردو + English",14,0xffcabbff);
  preview=line("مائیک دبائیں اور اردو میں بولیں",18,0xfff3f6fa);
  preview.setMinHeight(dp(60));preview.setMaxLines(3);preview.setMovementMethod(new android.text.method.ScrollingMovementMethod());
  LinearLayout controls=row();
  button(controls,"Clear",false,()->reset());
  mic=button(controls,"Mic",true,()->listen());
  accept=button(controls,output==null?"Copy":"Insert",false,()->{
   if(busy||draft.isEmpty())return;
   if(sink!=null){
    if(sink.put(draft))reset();else label.setText("متن درج نہیں ہوا");
   } else {
    c.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Bolo",draft));
    label.setText("کاپی ہو گیا");
   }
  });
  accept.setEnabled(false);
 }
 void end(){
  if(local!=null){local.cancel();local=null;}
  generation++;busy=false;phoneReady=false;
  if(recognizer!=null){recognizer.destroy();recognizer=null;}
  mic.setText("Mic");mic.setEnabled(true);accept.setEnabled(!draft.isEmpty());
 }
 void reset(){draft="";end();label.setText("BOLO   /   اردو + English");preview.setText("مائیک دبائیں اور اردو میں بولیں");}
 void show(String raw){
  draft=Mix.clean(raw,Lexicon.get(c).rules());preview.setText(draft);preview.scrollTo(0,0);
  label.setText("متن چیک کریں");accept.setEnabled(!draft.isEmpty());
 }
 void error(int code){
  end();preview.setText(draft);
  if(code>=101&&code<=106){
   label.setText(new String[]{"Check your Groq API key and access","Groq limit reached · Try later",
    "No clear Urdu or English detected","Groq request failed","Check your internet connection","Microphone unavailable"}[code-101]);return;
  }
  if(code==100){label.setText("Offline dictation failed · Please retry");return;}
  label.setText(code==9?"Bolo ایپ میں مائیک کی اجازت دیں":code==12||code==13?"اردو دستیاب نہیں، فون کی زبانیں چیک کریں":code==1||code==2?"انٹرنیٹ چیک کریں":"دوبارہ کوشش کریں  ·  "+code);
 }
 void displayDraft(){
  draft=Mix.clean(session.current(),Lexicon.get(c).rules());
  preview.setText(draft);
  preview.post(()->{if(preview.getLayout()!=null)preview.scrollTo(0,Math.max(0,preview.getLayout().getHeight()-preview.getHeight()+preview.getTotalPaddingTop()+preview.getTotalPaddingBottom()));});
 }
 void finishText(){
  session.stop();end();displayDraft();accept.setEnabled(!draft.isEmpty());
  if(draft.isEmpty()){label.setText("متن نہیں ملا، دوبارہ بولیں");return;}
  if(recordHistory){
   recordHistory=false;
   Lexicon store=Lexicon.get(c);
   store.remember(Mix.clean(session.spoken(),store.rules()));
  }
  if(sink==null){label.setText("متن تیار ہے");return;}
  if(sink.put(draft)){reset();label.setText("متن لکھ دیا گیا");}
  else label.setText("متن درج نہیں ہوا، Insert دبائیں");
 }
 void stopNow(){
  if(!session.active())return;
  session.stop();mic.setEnabled(false);label.setText("آخری الفاظ …");
  if(local!=null){if(local.tiny)label.setText("TinyASR …");else if(local.cloud!=null)label.setText("Groq · Transcribing…");local.stop=true;return;}
  if(recognizer==null){finishText();return;}
  int id=generation;
  recognizer.stopListening();
  postDelayed(()->{if(generation==id)complete("",0);},5000);
 }
 void listen(){listen(false);}
 void listen(boolean compare){
  if(busy){stopNow();return;}
  ModelPack needed=compare?ModelPack.TINY:prefs.getBoolean("groq",false)?null:
   prefs.getBoolean("tiny",false)?ModelPack.TINY:prefs.getBoolean("local",false)?ModelPack.SMALL:null;
  if(needed!=null&&!needed.ready(ModelDialog.folder(c))){
   if(c instanceof Main)((Main)c).models(needed);
   else Toast.makeText(c,"Open Bolo → Offline models → "+needed.title,Toast.LENGTH_LONG).show();
   return;
  }
  if(c.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
   if(c instanceof Main)((Main)c).permission();else error(9);return;
  }
  boolean online=compare||prefs.getBoolean("groq",false);
  boolean tiny=compare||(!online&&prefs.getBoolean("tiny",false));
  if(tiny||online||prefs.getBoolean("local",false)){
   recordHistory=!compare&&Lexicon.get(c).tracking();session=new Dictation(draft);busy=true;mic.setText("Stop");accept.setEnabled(false);
   label.setText("مائیک تیار ہو رہا ہے …");local=new LocalSpeech(this,++generation,online,tiny,compare);local.start();return;
  }
  if(!SpeechRecognizer.isRecognitionAvailable(c)){label.setText("فون کی Speech service دستیاب نہیں");return;}
  recordHistory=!compare&&Lexicon.get(c).tracking();session=new Dictation(draft);failures=0;busy=true;mic.setText("Stop");accept.setEnabled(false);
  startPart();
 }
 void complete(String result,int code){
  generation++;phoneReady=false;
  if(recognizer!=null){recognizer.destroy();recognizer=null;}
  session.finishPart(result);displayDraft();
  if(!session.active()){finishText();return;}
  if(code!=0&&code!=6&&code!=7&&code!=8){error(code);return;}
  if(now()-started<500||code==8)failures++;else failures=0;
  if(failures>4){error(8);return;}
  int token=generation;
  label.setText("مائیک دوبارہ تیار ہو رہا ہے …");
  postDelayed(()->{if(generation==token&&busy&&session.active())startPart();},failures>0?350L*failures:80);
 }
 void startPart(){
  final int id=++generation;started=now();
  try{
   recognizer=SpeechRecognizer.createSpeechRecognizer(c);
   label.setText("مائیک تیار ہو رہا ہے …");
   recognizer.setRecognitionListener(new RecognitionListener(){
    public void onReadyForSpeech(Bundle p){if(id==generation&&session.active()){phoneReady=true;label.setText("بولیں … آخر میں Stop دبائیں");}}
    public void onBeginningOfSpeech(){}
    public void onRmsChanged(float v){}
    public void onBufferReceived(byte[] a){}
    public void onEndOfSpeech(){}
    public void onError(int e){if(id==generation)complete("",e);}
    public void onResults(Bundle b){read(b,2);}
    public void onSegmentResults(Bundle b){read(b,1);}
    public void onEndOfSegmentedSession(){if(id==generation)complete("",0);}
    public void onPartialResults(Bundle b){read(b,0);}
    void read(Bundle b,int kind){
     if(id!=generation)return;
     ArrayList<String> a=b==null?null:b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
     String text=a==null||a.isEmpty()||a.get(0)==null?"":a.get(0).trim();
     if(text.matches("(?s).*[\\u0900-\\u097F].*")){
      if(kind==0)return;
      session.finishPart("");displayDraft();end();label.setText("اردو رسم الخط نہیں ملا، متن چیک کریں");return;
     }
     if(kind==2){complete(text,0);return;}
     if(text.isEmpty())return;
     if(kind==1)session.segment(text);else session.partial(text);
     displayDraft();
    }
    public void onEvent(int type,Bundle data){}
   });
   Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
    .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ur-PK")
    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true)
    .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,15000)
    .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,15000);
   if(android.os.Build.VERSION.SDK_INT>=33)
    intent.putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION,RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS);
   recognizer.startListening(intent);
  }catch(RuntimeException e){error(5);}
 }
}
