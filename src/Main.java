package app.bolo.urdumix;
import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.widget.*;
import android.view.inputmethod.*;
import android.provider.Settings;
public class Main extends Activity {
 static String last;
 static long expiry;
 static final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
 static final Runnable forget=()->last=null;
 static void remember(String report){
  timer.removeCallbacks(forget);last=report;expiry=Panel.now()+300000;
  timer.postDelayed(forget,300000);
 }
 void compare(){
  if(last==null||Panel.now()>=expiry){last=null;Toast.makeText(this,"Record with Groq or compare first · Results expire in 5 minutes",1).show();return;}
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Last result").setMessage(last)
   .setPositiveButton("Close",null).setNeutralButton("Clear",(dialog,w)->last=null).create();
  d.show();
 }
 Panel p;
 RadioGroup engines;
 RadioGroup.OnCheckedChangeListener engineChoice;
 void engine(int id,String name){
  RadioButton item=new RadioButton(this);item.setId(id);item.setText(name);
  item.setMinHeight(p.dp(48));item.setTextColor(0xfff0ecff);engines.addView(item);
 }
 void models(ModelPack first){new ModelDialog(this,engines,first);}
 Button bubble,direct;
 boolean setup;
 TextView typingStatus;
 void heading(String name){
  TextView t=p.line(name,16,Ui.ACCENT);Ui.heading(t);
  t.setPadding(p.dp(6),p.dp(18),p.dp(6),p.dp(4));
 }
 void option(String name,String key){
  CheckBox box=new CheckBox(this);
  box.setText(name);box.setMinHeight(p.dp(48));
  box.setChecked(p.prefs.getBoolean(key,false));
  box.setOnCheckedChangeListener((v,on)->p.prefs.edit().putBoolean(key,on).apply());
  p.addView(box);
 }
 void choosePosition(){
  LinearLayout grid=new LinearLayout(this);
  grid.setOrientation(LinearLayout.VERTICAL);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Bubble position · جگہ منتخب کریں")
    .setView(Ui.scroll(grid)).setNegativeButton("Cancel",null).create();
  String[] names={"Top left","Top centre","Top right","Middle left","Centre","Middle right","Lower left","Lower centre","Lower right"};
  for(int row=0;row<3;row++){
   LinearLayout line=new LinearLayout(this);
   line.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_LTR);
   grid.addView(line,-1,-2);
   for(int col=0;col<3;col++){
    int slot=row*3+col;
    p.button(line,names[slot],false,()->{
     Bubble.anchor(this,slot);
     dialog.dismiss();
     Toast.makeText(this,names[slot],Toast.LENGTH_SHORT).show();
    });
   }
  }
  dialog.show();
 }

 boolean protectedMode(){
  if(android.os.Build.VERSION.SDK_INT<37)return false;
  // The local build kit targets API 35. Query the public API when present.
  try{
   Class<?> api=Class.forName("android.security.advancedprotection.AdvancedProtectionManager");
   Object service=getSystemService(api);
   return service!=null && Boolean.TRUE.equals(api.getMethod("isAdvancedProtectionEnabled").invoke(service));
  }catch(ReflectiveOperationException|RuntimeException e){return false;}
 }
 void refresh(){
  boolean ready=CursorService.enabled(), blocked=!ready&&protectedMode();
  typingStatus.setText(ready?"Direct typing is on. Stop inserts text in the same field.":
   blocked?"Advanced Protection is on. Bolo copies to the clipboard. Tap Paste on Samsung Keyboard.":
   "Clipboard mode · Tap Paste after Stop.\nرکنے کے بعد کی بورڈ سے پیسٹ کریں۔");
  direct.setVisibility(!blocked&&android.os.Build.VERSION.SDK_INT>=33?0:8);
  direct.setText(ready?"Stop direct typing":"Direct typing off · Set up");
  bubble.setText(Bubble.running?"Turn off bubble · ببل بند کریں":"Enable bubble · ببل چلائیں");
  if(!Bubble.running)typingStatus.setText("Open the keyboard to see the bubble once enabled.\nببل کی بورڈ کے ساتھ ظاہر ہو گا۔");
 }
 void directSetup(){
  if(CursorService.enabled()){
   p.prefs.edit().remove("cursorConsentV1").apply();
   refresh();
   Toast.makeText(this,"Clipboard mode. You can also disable Bolo in Accessibility settings.",Toast.LENGTH_LONG).show();
   return;
  }
  if(protectedMode()){refresh();return;}
  new AlertDialog.Builder(this)
   .setTitle("Allow direct typing?")
   .setMessage("Bolo uses Android Accessibility to check the active text field and its input type when you tap the bubble. After Stop it tries to insert your dictation in that same field. It skips recognised password fields.\n\nBolo does not read existing messages, store or share field details, or press Send. If direct typing is unavailable, the draft goes to the clipboard.\n\nبولو موجودہ خانے کی قسم دیکھ کر آپ کی بولی ہوئی تحریر اسی میں درج کرتا ہے۔ پرانے پیغامات نہیں پڑھتا اور خانے کی معلومات محفوظ یا شیئر نہیں کرتا۔ اجازت نہ دیں تو متن کلپ بورڈ میں جائے گا۔")
   .setNegativeButton("Use clipboard",(d,w)->p.prefs.edit().remove("cursorConsentV1").apply())
   .setPositiveButton("I agree",(d,w)->{
    p.prefs.edit().putBoolean("cursorConsentV1",true).apply();
    if(CursorService.enabled())refresh();
    else startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
   }).show();
 }
 void toggle(){
  if(Bubble.running){stopService(new Intent(this,Bubble.class));bubble.postDelayed(this::refresh,400);return;}
  if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0){permission();return;}
  if(!Settings.canDrawOverlays(this)){
   setup=true;
   startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));
   return;
  }
  startForegroundService(new Intent(this,Bubble.class));
  bubble.postDelayed(this::refresh,500);
 }
 public void onResume(){
  super.onResume();refresh();
  if(setup){
   setup=false;
   if(Settings.canDrawOverlays(this))toggle();
   else typingStatus.setText("Bubble is off. Allow Appear on top for Bolo, then try again.");
  }
 }
 @Override public void onRequestPermissionsResult(int code,String[] names,int[] results){
  super.onRequestPermissionsResult(code,names,results);
  if(code==1){
   if(results.length==0||results[0]!=android.content.pm.PackageManager.PERMISSION_GRANTED)
    p.problem("Microphone blocked. Open App info → Permissions → Microphone.");
   else{p.label.setTextColor(Ui.ACCENT);p.label.setText("Microphone ready · Tap Mic or Enable bubble");}
  }
 }
 void permission(){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},1);}
 public void onCreate(Bundle b){
  super.onCreate(b);
  p=new Panel(this,null);
  ScrollView s=Ui.page(p);setContentView(s);
  p.prefs.edit().remove("voiceRoute").apply();
  TextView title=p.line("Bolo   ·   بولو",26,Ui.TITLE);
  Ui.heading(title);
  android.graphics.drawable.Drawable mark=getDrawable(getApplicationInfo().icon);
  if(mark!=null){mark.setBounds(0,0,p.dp(40),p.dp(40));title.setCompoundDrawablesRelative(mark,null,null,null);}
  title.setCompoundDrawablePadding(p.dp(12));title.setPadding(p.dp(4),0,0,p.dp(14));
  p.removeView(title);p.addView(title,0);
  heading("Keyboard bubble   ·   ببل");
  bubble=p.button(p.row(),"Enable bubble",false,this::toggle);
  typingStatus=p.line("",14,Ui.MUTED);
  typingStatus.setPadding(p.dp(8),p.dp(4),p.dp(8),p.dp(8));Ui.live(typingStatus);
  Button floating=section("Bubble settings   ·   ببل کی سیٹنگز");
  heading("Voice & words   ·   آواز اور الفاظ");
  Button voice=section("Voice");
  p.button(p.row(),"Offline models   ·   آف لائن ماڈل",false,()->models(ModelPack.TINY));
  LinearLayout library=p.row();
  p.button(library,"Dictionary · لغت",false,this::dictionary);
  p.button(library,"History · ہسٹری",false,()->new HistoryView(this));
  heading("Tools   ·   مزید");
  Button lab=section("Compare & test   ·   موازنہ");
  int start=p.getChildCount();
  p.button(p.row(),"Record once · TinyASR vs Groq",true,()->{
   if(p.busy){Toast.makeText(this,"Stop recording first",0).show();return;}
   if(!ModelPack.TINY.ready(ModelDialog.folder(this))){models(ModelPack.TINY);return;}
   if(!p.prefs.contains("sealed")){voice.performClick();Toast.makeText(this,"Set your Groq API key first",1).show();return;}
   new AlertDialog.Builder(this).setTitle("Compare one recording?")
    .setMessage("After Stop, this recording goes to Groq and runs locally on TinyASR. No AI edits or dictionary. Results stay in memory for 5 minutes. Your usual engine stays selected.\n\nایک ہی آواز دونوں ماڈلز کو ملے گی۔ مثال کے طور پر کہیں\nآج کی meeting صبح 10 بجے ہے۔")
    .setNegativeButton("Cancel",null).setPositiveButton("Record",(d,w)->{
     if(!p.busy){lab.performClick();s.scrollTo(0,0);p.listen(true);}
    }).show();
  });
  p.button(p.row(),"Last result · 5 min",false,this::compare);
  Button trial=p.button(p.row(),"Test Urdu · آج بارش نہیں ہو رہی۔",false,()->{});
  trial.setOnClickListener(v->{
   trial.setEnabled(false);trial.setText("Testing…");
   new Thread(()->{
    Review r=new Review("آج بارش نہیں ہو رہی۔");
    try{Polish.correct(new Groq(),Vault.read(p.prefs),r);}catch(Exception e){r.state="Check key";}
    runOnUiThread(()->{
     trial.setText("Urdu test · "+r.state+" · "+r.output);
     trial.setEnabled(true);
    });
   }).start();
  });
  Button testAI=p.button(p.row(),"Test 16 samples on Groq",false,()->{});
  testAI.setOnClickListener(v->Examples.run(this,testAI));
  fold(lab,start);
  start=p.getChildCount();
  engines=new RadioGroup(this);
  engine(101,"Phone speech service");
  engine(103,"Groq · Whisper Large V3 · Online");
  for(ModelPack pack:OfflineCatalog.ALL)engine(pack.id,pack.title+" · Offline");
  p.addView(engines);
  p.line("Groq کو منتخب کرنے پر Stop دبانے کے بعد آواز آن لائن بھیجی جائے گی۔ ہر ریکارڈنگ کی حد 10 منٹ ہے۔",14,0xffc7dce5);
  Button key=p.button(p.row(),"Set Groq API key",false,()->keyDialog(engines));
  CheckBox polish=new CheckBox(this);
  polish.setMinHeight(p.dp(48));
  polish.setText("AI correction · Groq GPT-OSS 120B");
  polish.setChecked(p.prefs.getBoolean("polish",false));
  polish.setOnCheckedChangeListener((v,on)->p.prefs.edit().putBoolean("polish",on).apply());
  p.addView(polish);
  p.line("Groq میں AI تصحیح کے لیے متن بھی بھیجا جاتا ہے۔ فون کی اپنی سروس انٹرنیٹ استعمال کر سکتی ہے۔",14,0xffcbc7dd);
  fold(voice,start);
  Runnable update=()->{
   engines.setOnCheckedChangeListener(null);
   engines.check(p.engineId());
   engines.setOnCheckedChangeListener(engineChoice);
   int selected=engines.getCheckedRadioButtonId();
   voice.setText("Voice   ·   "+((RadioButton)engines.findViewById(selected)).getText());
   arrow(voice,open!=null&&current==voice);
   polish.setEnabled(selected==103);
   key.setText(p.prefs.contains("sealed")?"Manage Groq API key":"Set Groq API key");
  };
  p.prefs.registerOnSharedPreferenceChangeListener(keyListener=(sp,k)->{
   if("sealed".equals(k))update.run();
  });
  update.run();
  engines.setOnCheckedChangeListener(engineChoice=(group,id)->{
   ModelPack selected=OfflineCatalog.find(id);
   if(id!=101&&id!=103&&selected==null)return;
   if(selected!=null&&!selected.ready(ModelDialog.folder(this))){
    update.run();
    models(selected);return;
   }
   if(id==103&&!p.prefs.contains("sealed")){update.run();keyDialog(group);return;}
   LocalSpeech.worker.execute(()->{
    if(LocalSpeech.loaded!=selected)LocalSpeech.unload();
   });
   p.prefs.edit().putBoolean("groq",id==103).putBoolean("local",selected!=null&&id!=104).putBoolean("tiny",id==104).putInt("whisperId",id).apply();
   update.run();
  });
  if(Intent.ACTION_SEND.equals(getIntent().getAction())){
   String text=getIntent().getStringExtra(Intent.EXTRA_TEXT);if(text!=null)p.show(text);
  }
  start=p.getChildCount();
  p.line("Tap to record and stop. Drag to move.",15,0xffc7dce5);
  direct=p.button(p.row(),"Direct typing off · Set up",false,this::directSetup);
  CheckBox large=new CheckBox(this);
  large.setText("Larger bubble · بڑا ببل");
  large.setMinHeight(p.dp(48));
  large.setChecked(p.prefs.getBoolean("largeBubble",false));
  large.setOnCheckedChangeListener((v,on)->{
   p.prefs.edit().putBoolean("largeBubble",on).apply();
   Bubble.resize();
  });
  p.addView(large);
  p.button(p.row(),"Choose position · ببل کی جگہ",false,this::choosePosition);
  option("Lock position · ببل کو ہلنے سے روکیں","lockBubble");
  option("Ignore a second tap for 0.45 s · فوری دوسرا ٹچ نظر انداز کریں","filterTap");
  option("Vibrate when ready · مائیک تیار ہونے پر وائبریشن","readyFeedback");
  p.line("لاک ہونے پر بھی ببل کی جگہ اوپر والے بٹن سے بدل سکتے ہیں۔",15,0xffc7dce5);
  p.button(p.row(),"Reset bubble position",false,()->Bubble.resetPosition(this));
  EditText test=new EditText(this);test.setMinHeight(p.dp(48));test.setHint("Tap to test keyboard");test.setSingleLine(true);p.addView(test,-1,-2);
  fold(floating,start);
  p.button(p.row(),"Voice and privacy · رازداری",false,()->new AlertDialog.Builder(this)
   .setTitle("Your dictation · آپ کی آواز")
   .setMessage("Optional models download from GitHub or Hugging Face. Offline speech stays on this phone. Your phone speech provider may use its servers. Groq receives audio after Stop in online mode and text for optional AI correction. Text tests send samples. Comparing engines sends the recording to Groq after confirmation. The last Groq comparison is available for up to five minutes.\n\nDirect typing uses field information when allowed. Otherwise the bubble copies your draft. Keyboard history may retain copies. Avoid dictating secrets.\n\nآف لائن ماڈل فون پر چلتا ہے۔ فون کی اپنی سروس آواز آن لائن بھیج سکتی ہے۔ گروق موڈ میں آواز اور اختیاری تصحیح کے لیے متن بھی آن لائن جاتا ہے۔ کلپ بورڈ میں تحریر باقی رہ سکتی ہے۔ پاس ورڈ یا راز نہ بولیں۔")
   .setPositiveButton("Close",null).show());
 }
 LinearLayout open;
 Button section(String name){
  Button header=p.button(p.row(),name,false,()->{});
  header.setCompoundDrawablePadding(p.dp(6));
  header.setPadding(p.dp(14),p.dp(8),p.dp(14),p.dp(8));
  header.setGravity(android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.START);
  arrow(header,false);
  return header;
 }
 void arrow(Button header,boolean expanded){
  header.setCompoundDrawablesRelativeWithIntrinsicBounds(0,0,expanded?android.R.drawable.arrow_up_float:android.R.drawable.arrow_down_float,0);
  if(android.os.Build.VERSION.SDK_INT>=30)header.setStateDescription(expanded?"Expanded":"Collapsed");
  else header.setContentDescription(header.getText()+(expanded?", expanded":", collapsed"));
 }
 Button current;
 void fold(Button header,int start){
  LinearLayout card=new LinearLayout(this);
  card.setOrientation(LinearLayout.VERTICAL);
  card.setBackground(Panel.bg(Ui.CARD,p.dp(18)));
  card.setPadding(p.dp(12),p.dp(10),p.dp(12),p.dp(10));
  while(p.getChildCount()>start){
   android.view.View item=p.getChildAt(start);
   p.removeViewAt(start);card.addView(item,-1,-2);
  }
  card.setVisibility(8);
  p.addView(card,p.indexOfChild((android.view.View)header.getParent())+1);
  header.setOnClickListener(v->{
   boolean expand=open!=card;
   if(open!=null){open.setVisibility(8);arrow(current,false);}
   open=expand?card:null;current=header;
   if(expand){
    arrow(header,true);card.setVisibility(0);
    header.post(()->{if(open==card)header.requestRectangleOnScreen(
     new android.graphics.Rect(0,0,header.getWidth(),header.getHeight()+p.dp(96)),false);});
   }
  });
 }
 void dictionary(){new DictionaryView(this);}
 SharedPreferences.OnSharedPreferenceChangeListener keyListener;
 public void onDestroy(){p.prefs.unregisterOnSharedPreferenceChangeListener(keyListener);super.onDestroy();}
 void keyDialog(RadioGroup group){
  EditText input=new EditText(this);
  input.setMinHeight(p.dp(48));input.setHint("gsk_…");input.setSingleLine(true);input.setSaveEnabled(false);
  input.setImportantForAutofill(android.view.View.IMPORTANT_FOR_AUTOFILL_NO);
  input.setInputType(1|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  input.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
  AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Groq API key")
   .setMessage("Paste the full key. Stored encrypted on this phone. Stop sends recorded audio to Groq when this mode is selected. Your Groq plan limits and rates apply.")
   .setView(input).setNegativeButton("Cancel",null).setPositiveButton("Save & select",null);
  if(p.prefs.contains("sealed"))b.setNeutralButton("Remove",(d,w)->{
   try{Vault.remove(p.prefs);group.check(101);}
   catch(Exception e){Toast.makeText(this,"Could not remove key",1).show();}
  });
  AlertDialog dialog=b.create();
  dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
  dialog.setOnDismissListener(d->input.setText(""));
  dialog.show();
  dialog.getButton(-1).setOnClickListener(v->{
   String token=input.getText().toString().trim();
   if(!token.matches("gsk_[A-Za-z0-9_-]{20,}")){input.setError("Paste the entire key including gsk_");return;}
   try{Vault.save(p.prefs,token);group.check(103);dialog.dismiss();}
   catch(Exception e){input.setError("Secure storage unavailable");}
  });
 }
 public void onPause(){
  if(p.busy)p.label.setText("Dictation interrupted · Check the draft before starting again.");
  p.end();super.onPause();
 }
}








