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
  if(last==null||Panel.now()>=expiry){last=null;Toast.makeText(this,"Record with Groq first · Results expire in 5 minutes",1).show();return;}
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Last Groq dictation").setMessage(last)
   .setPositiveButton("Close",null).setNeutralButton("Clear",(dialog,w)->last=null).create();
  d.show();
 }
 Panel p;
 Button bubble,direct;
 boolean setup;
 TextView typingStatus,bubbleHeading;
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
    .setView(grid).setNegativeButton("Cancel",null).create();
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
   "Clipboard mode. Tap Paste after Stop. Direct typing requires optional Accessibility access.");
  direct.setVisibility(!blocked&&android.os.Build.VERSION.SDK_INT>=33?0:8);
  direct.setText(ready?"Stop direct typing":"Direct typing off · Set up");
  bubble.setText(Bubble.running?"Turn off bubble":"Enable bubble");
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
  if(setup){setup=false;if(Settings.canDrawOverlays(this))toggle();}
 }
 void permission(){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},1);}
 public void onCreate(Bundle b){
  super.onCreate(b);
  ScrollView s=new ScrollView(this);s.setBackgroundColor(0xff0c1c27);
  s.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;});
  LinearLayout body=new LinearLayout(this);body.setOrientation(1);s.addView(body);setContentView(s);
  Panel intro=new Panel(this,null);intro.removeAllViews();
  body.addView(intro);intro.setPadding(24,60,24,16);
  intro.line("Bolo",36,0xff61e2c7);
  intro.line("اردو بولیں، نام English میں لکھیں",20,0xffffffff);
  intro.line("فون کی Speech service آواز آن لائن بھی بھیج سکتی ہے۔ مائیک صرف بٹن دبانے پر چلتا ہے۔",15,0xffb7ccda);
  p=new Panel(this,null);body.addView(p);
  p.prefs.edit().remove("voiceRoute").apply();
  p.button(p.row(),"Bubble controls · ببل کی سیٹنگز",false,()->{
   bubble.requestFocusFromTouch();
   s.smoothScrollTo(0,p.getTop()+bubbleHeading.getTop());
  });
  p.button(p.row(),"Compare last dictation · 5 min",false,this::compare);
  Button trial=p.button(p.row(),"Test Urdu · اب مجھے یاد نہیں رہنے دو",false,()->{});
  trial.setOnClickListener(v->{
   trial.setEnabled(false);trial.setText("Testing…");
   new Thread(()->{
    Review r=new Review("اب مجھے یاد نہیں رہنے دو");
    try{Polish.correct(new Groq(),Vault.read(p.prefs),r);}catch(Exception e){r.state="Check key";}
    runOnUiThread(()->{
     trial.setText("Urdu test · "+r.state+" · "+r.output);
     trial.setEnabled(true);
    });
   }).start();
  });
  CheckBox polish=new CheckBox(this);
  polish.setText("AI correction · Groq GPT-OSS 120B");
  polish.setChecked(p.prefs.getBoolean("polish",false));
  polish.setOnCheckedChangeListener((v,on)->p.prefs.edit().putBoolean("polish",on).apply());
  p.addView(polish);
  p.line("صرف Groq موڈ میں متن بھی تصحیح کے لیے بھیجا جائے گا۔ ٹیسٹ کے بٹن سے صرف 16 نمونے بھیجے جائیں گے۔",14,0xffc7dce5);
  Button testAI=p.button(p.row(),"Test 16 samples on Groq",false,()->{});
  testAI.setOnClickListener(v->Examples.run(this,testAI));
  p.line("Speech engine",18,0xff61e2c7);
  RadioGroup engines=new RadioGroup(this);
  for(String name:new String[]{"Phone speech service","Whisper Small · Offline","Groq · Whisper Large V3 · Online"}){
   RadioButton item=new RadioButton(this);item.setId(101+engines.getChildCount());item.setText(name);engines.addView(item);
  }
  p.addView(engines);
  p.line("Groq کو منتخب کرنے پر Stop دبانے کے بعد آواز آن لائن بھیجی جائے گی۔ ہر ریکارڈنگ کی حد 10 منٹ ہے۔",14,0xffc7dce5);
  Button key=p.button(p.row(),"Set Groq API key",false,()->keyDialog(engines));
  Runnable update=()->{
   engines.check(p.prefs.getBoolean("groq",false)?103:p.prefs.getBoolean("local",false)?102:101);
   key.setText(p.prefs.contains("sealed")?"Manage Groq API key":"Set Groq API key");
  };
  p.prefs.registerOnSharedPreferenceChangeListener(keyListener=(sp,k)->{
   if("sealed".equals(k))update.run();
  });
  update.run();
  engines.setOnCheckedChangeListener((group,id)->{
   if(id<101||id>103)return;
   if(id==103&&!p.prefs.contains("sealed")){update.run();keyDialog(group);return;}
   p.prefs.edit().putBoolean("groq",id==103).putBoolean("local",id==102).apply();
  });
  if(Intent.ACTION_SEND.equals(getIntent().getAction())){
   String text=getIntent().getStringExtra(Intent.EXTRA_TEXT);if(text!=null)p.show(text);
  }
  bubbleHeading=p.line("Samsung Keyboard  ·  Bubble",18,0xff61e2c7);
  bubbleHeading.setAccessibilityHeading(true);
  p.line("Tap Pulse to speak. Tap again to stop. Drag to move.",15,0xffc7dce5);
  typingStatus=p.line("",14,0xffc7dce5);
  direct=p.button(p.row(),"Direct typing off · Set up",false,this::directSetup);
  direct.setVisibility(android.os.Build.VERSION.SDK_INT>=33?0:8);
  bubble=p.button(p.row(),"Enable bubble",true,this::toggle);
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
  p.button(p.row(),"Voice and privacy · رازداری",false,()->new AlertDialog.Builder(this)
   .setTitle("Your dictation · آپ کی آواز")
   .setMessage("Whisper Small processes speech on this phone. Your phone speech provider may use its servers. Groq receives audio after Stop in online mode and text for optional AI correction. Groq tests send sample text. The last Groq comparison is available for up to five minutes.\n\nDirect typing uses field information when allowed. Otherwise the bubble copies your draft. Keyboard history may retain copies. Avoid dictating secrets.\n\nآف لائن ماڈل فون پر چلتا ہے۔ فون کی اپنی سروس آواز آن لائن بھیج سکتی ہے۔ گروق موڈ میں آواز اور اختیاری تصحیح کے لیے متن بھی آن لائن جاتا ہے۔ کلپ بورڈ میں تحریر باقی رہ سکتی ہے۔ پاس ورڈ یا راز نہ بولیں۔")
   .setPositiveButton("Close",null).show());
  EditText test=new EditText(this);test.setHint("Tap to test keyboard");test.setSingleLine(true);p.addView(test,-1,-2);

  p.line("اپنی لغت",19,0xff61e2c7);
  p.line("ہر سطر میں ایک تبدیلی لکھیں، مثلاً کارفور=Carrefour",15,0xffc7dce5);
  EditText words=new EditText(this);words.setTextColor(0xfff7fafa);words.setTextSize(16);words.setMinLines(6);
  words.setText(p.prefs.getString("list",Mix.DEFAULTS));words.setGravity(android.view.Gravity.TOP);
  p.button(p.row(),"Save dictionary",true,()->{
   p.prefs.edit().putString("list",words.getText().toString()).apply();
   Toast.makeText(this,"لغت محفوظ ہو گئی",Toast.LENGTH_SHORT).show();
  });
  p.addView(words,-1,-2);intro.requestFocus();s.post(()->s.scrollTo(0,0));
 }
 SharedPreferences.OnSharedPreferenceChangeListener keyListener;
 public void onDestroy(){p.prefs.unregisterOnSharedPreferenceChangeListener(keyListener);super.onDestroy();}
 void keyDialog(RadioGroup group){
  EditText input=new EditText(this);
  input.setHint("gsk_…");input.setSingleLine(true);input.setSaveEnabled(false);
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
 public void onPause(){p.end();super.onPause();}
}








