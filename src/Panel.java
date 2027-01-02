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
 final Ui.Palette colors;
 Runnable onUiChanged=()->{};
 static Panel active;
 static String bubbleDraft;
 String undo;
 final TextView label,preview;
 final Button mic,accept;
 final SharedPreferences prefs;
 SpeechRecognizer recognizer;
 LocalSpeech local;
 boolean busy=false;
 boolean phoneReady=false;
 Dictation session;
 LanguageMode sessionMode=LanguageMode.MIXED;
 boolean recordHistory;
 long started;
 long sessionStarted;
 int failures;
 static long now(){return SystemClock.elapsedRealtime();}
 String draft="",beforeRecording="";
 int generation;
 private long micTap;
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
  LinearLayout v=new Ui.Actions(c);addView(v,-1,-2);return v;
 }
 Button button(LinearLayout row,String name,boolean primary,Runnable action){
  Button b=new Button(c);b.setText(name);Ui.style(b,primary);
  LayoutParams lp=new LayoutParams(0,LayoutParams.WRAP_CONTENT,1);
  lp.setMargins(dp(3),dp(4),dp(3),dp(4));row.addView(b,lp);
  b.setOnClickListener(v->action.run());return b;
 }
 final Button clear,expand;
 final ProgressBar progress;
 Panel(Context context,Sink output){
  super(context);c=context;colors=Ui.colors(c);sink=output;prefs=c.getSharedPreferences("words",0);Lexicon.get(c);
  setBackgroundColor(colors.base);setOrientation(VERTICAL);
  LinearLayout card=new LinearLayout(c);
  card.setOrientation(VERTICAL);card.setBackground(bg(colors.card,dp(24)));
  card.setPadding(dp(12),dp(12),dp(12),dp(12));addView(card,-1,-2);
  label=line("Urdu + English",14,colors.accent);Ui.live(label);
  preview=line("",19,colors.title);
  preview.setHintTextColor(colors.muted);
  preview.setPadding(dp(6),dp(8),dp(6),dp(8));
  preview.setMinHeight(dp(88));preview.setMaxLines(4);
  preview.setTextDirection(TEXT_DIRECTION_FIRST_STRONG);
  expand=button(row(),"Read full text · مکمل متن",false,this::fullText);
  progress=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);
  progress.setIndeterminate(true);
  progress.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  addView(progress,-1,dp(6));
  LinearLayout controls=row();
  clear=button(controls,"Clear",false,this::clearOrCancel);
  mic=button(controls,"Mic",true,()->{
   long time=now();
   if(c instanceof Main&&busy&&time-micTap<300)return;
   micTap=time;listen();
  });
  accept=button(controls,output==null?"Copy":"Insert",false,()->{
   if(busy||draft.isEmpty())return;
   if(sink!=null){
    if(sink.put(draft))reset();else problem("متن درج نہیں ہوا");
   } else {
    copy();
   }
  });
  while(getChildCount()>1){
   View child=getChildAt(1);removeViewAt(1);card.addView(child,-1,-2);
  }
  idle();
 }
 void copy(){
  c.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Bolo",draft));
  // Android 13 and later already provide a clipboard confirmation.
  if(android.os.Build.VERSION.SDK_INT<33)Toast.makeText(c,"Copied",Toast.LENGTH_SHORT).show();
 }
 void fullText(){
  if(!(c instanceof android.app.Activity)||busy||draft.isEmpty())return;
  TextView full=new TextView(c);
  full.setText(draft);full.setTextSize(23);full.setTextColor(colors.title);
  full.setPadding(dp(20),dp(10),dp(20),dp(10));
  full.setTextDirection(TEXT_DIRECTION_FIRST_STRONG);full.setTextAlignment(TEXT_ALIGNMENT_TEXT_START);
  full.setLineSpacing(dp(5),1.2f);full.setTextIsSelectable(true);
  new android.app.AlertDialog.Builder(c).setTitle("Full text").setView(Ui.scroll(full))
   .setNeutralButton("Copy",(d,w)->copy()).setPositiveButton("Close",null).show();
 }
 void clearOrCancel(){
  if(!busy){
   if(c instanceof Main){
    if(undo!=null&&draft.isEmpty()){String cleared=undo;undo=null;showExact(cleared);return;}
    undo=draft;
   }
   reset();return;
  }
  if(!mic.isEnabled())return;
  draft=beforeRecording;recordHistory=false;end();
  preview.setText(draft);label.setText("Recording cancelled · ریکارڈنگ منسوخ");
 }
 void idle(){
  beforeRecording="";clear.setText("Clear");
  mic.setText("Mic");mic.setContentDescription("Mic, start dictation");mic.setEnabled(true);
  preview.setHint("Tap Mic to start\nبولنے کے لیے مائیک دبائیں");
  progress.setVisibility(GONE);label.setTextColor(colors.accent);
  updateDraft();
 }
 void updateDraft(){
  boolean hasText=!draft.isEmpty();
  accept.setEnabled(hasText&&!busy);clear.setEnabled(busy?mic.isEnabled():hasText);
  expand.setVisibility(hasText&&!busy&&c instanceof android.app.Activity?VISIBLE:GONE);
  preview.setGravity((hasText?Gravity.START:Gravity.CENTER_HORIZONTAL)|Gravity.CENTER_VERTICAL);
  if(!hasText)preview.scrollTo(0,0);
  onUiChanged.run();
 }
 void recording(){
  active=this;sessionStarted=now();undo=null;beforeRecording=draft;clear.setText("Cancel");
  busy=true;mic.setText("Stop");mic.setContentDescription("Stop dictation");
  preview.setHint("");label.setTextColor(colors.accent);
  progress.setVisibility(VISIBLE);updateDraft();
  if(c instanceof android.app.Activity)mic.post(()->{if(busy)mic.requestRectangleOnScreen(new android.graphics.Rect(0,0,mic.getWidth(),mic.getHeight()),false);});
 }
 void problem(String text){label.setTextColor(colors.error);label.setText(text);}
 void end(){
  if(local!=null){local.cancel();local=null;}
  if(active==this)active=null;
  generation++;busy=false;phoneReady=false;
  if(recognizer!=null){recognizer.destroy();recognizer=null;}
  idle();
 }
 void reset(){draft="";end();label.setText("Urdu + English");preview.setText("");}
 void show(String raw){showExact(Mix.clean(raw,Lexicon.get(c).rules()));}
 void showExact(String text){
  draft=text;preview.setText(draft);preview.scrollTo(0,0);label.setTextColor(colors.accent);
  label.setText("متن چیک کریں");updateDraft();
 }
 void error(int code){
  end();label.setTextColor(colors.error);preview.setText(draft);
  if(code>=101&&code<=106){
   label.setText(new String[]{"Check your Groq API key and access","Groq limit reached · Try later",
    "No clear Urdu or English detected","Groq request failed","Check your internet connection","Microphone unavailable"}[code-101]);return;
  }
  if(code==100){label.setText("Offline dictation failed · Retry or choose a smaller model");return;}
  label.setText(code==9?"Bolo ایپ میں مائیک کی اجازت دیں":code==12||code==13?"اردو دستیاب نہیں، فون کی زبانیں چیک کریں":code==1||code==2?"انٹرنیٹ چیک کریں":"دوبارہ کوشش کریں  ·  "+code);
 }
 void displayDraft(){
  String spoken=formattedSpeech();
  draft=Dictation.join(beforeRecording,spoken);
  preview.setText(draft);
  preview.post(()->{if(preview.getLayout()!=null)preview.scrollTo(0,Math.max(0,preview.getLayout().getHeight()-preview.getHeight()+preview.getTotalPaddingTop()+preview.getTotalPaddingBottom()));});
 }
 private String formattedSpeech(){
  String spoken=session.spoken();
  if(!sessionMode.accepts(spoken))return "";
  String formatted=sessionMode.format(spoken,Lexicon.get(c).rules());
  return sessionMode.accepts(formatted)?formatted:"";
 }
 void finishText(){
  session.stop();
  String spoken=formattedSpeech();
  displayDraft();end();updateDraft();
  if(spoken.isEmpty()){
   problem(sessionMode==LanguageMode.ENGLISH?"No clear English detected":"No speech detected · دوبارہ بولیں");
   return;
  }
  if(recordHistory){
   recordHistory=false;
   Lexicon store=Lexicon.get(c);
   store.remember(spoken);
  }
  if(sink==null){label.setText("متن تیار ہے");return;}
  if(sink.put(draft)){reset();label.setText("متن لکھ دیا گیا");}
  else label.setText("متن درج نہیں ہوا، Insert دبائیں");
 }
 void stopNow(){
  if(!session.active())return;
  session.stop();clear.setEnabled(false);mic.setEnabled(false);mic.setContentDescription("Finishing dictation");label.setText("آخری الفاظ …");
  onUiChanged.run();
  if(local!=null){if(local.tiny)label.setText("TinyASR …");else if(local.cloud!=null)label.setText("Groq · Transcribing…");else label.setText(local.pack.title+" · Transcribing…");local.stop=true;return;}
  if(recognizer==null){finishText();return;}
  int id=generation;
  recognizer.stopListening();
  postDelayed(()->{if(generation==id)complete("",0);},5000);
 }
 LanguageMode languageMode(){return LanguageMode.fromKey(prefs.getString(LanguageMode.PREFERENCE,""));}
 void setLanguage(LanguageMode mode){prefs.edit().putString(LanguageMode.PREFERENCE,mode.key).apply();}
 ModelPack recognitionPack(LanguageMode mode){
  ModelPack chosen=OfflineCatalog.find(engineId());
  if(chosen!=ModelPack.TINY||mode!=LanguageMode.ENGLISH)return chosen;
  java.io.File folder=ModelDialog.folder(c);
  for(ModelPack candidate:OfflineCatalog.ALL){
   if(candidate!=ModelPack.TINY&&candidate.ready(folder))return candidate;
  }
  return OfflineCatalog.find(105);
 }
 int engineId(){
  if(prefs.getBoolean("groq",false))return 103;
  if(prefs.getBoolean("tiny",false))return 104;
  if(!prefs.getBoolean("local",false))return 101;
  int saved=prefs.getInt("whisperId",102);
  return OfflineCatalog.find(saved)!=null?saved:102;
 }
 void listen(){listen(false);}
 void listen(boolean compare){
  if(busy){if(mic.isEnabled())stopNow();return;}
  if(active!=null&&active!=this){Toast.makeText(c,"Finish the other dictation first",Toast.LENGTH_SHORT).show();return;}
  int engine=engineId();
  LanguageMode mode=compare?LanguageMode.MIXED:languageMode();
  ModelPack needed=compare?ModelPack.TINY:recognitionPack(mode);
  if(needed!=null&&!needed.ready(ModelDialog.folder(c))){
   if(c instanceof Main)((Main)c).models(needed);
   else Toast.makeText(c,mode==LanguageMode.ENGLISH&&engine==104?
      "English needs a downloaded Whisper model · Offline models":
      "Open Bolo → Offline models → "+needed.title,Toast.LENGTH_LONG).show();
   return;
  }
  if(c.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
   if(c instanceof Main)((Main)c).permission();else error(9);return;
  }
  sessionMode=mode;
  boolean online=compare||engine==103;
  if(needed!=null||online){
   recordHistory=!compare&&Lexicon.get(c).tracking();session=new Dictation(draft);recording();
   label.setText("مائیک تیار ہو رہا ہے …");local=new LocalSpeech(this,++generation,online,needed,compare);local.start();return;
  }
  if(!SpeechRecognizer.isRecognitionAvailable(c)){problem("Speech service unavailable. Choose another option under Voice.");return;}
  recordHistory=!compare&&Lexicon.get(c).tracking();session=new Dictation(draft);failures=0;recording();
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
    .putExtra(RecognizerIntent.EXTRA_LANGUAGE,sessionMode.locale())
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
