package app.bolo.urdumix;
import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.widget.*;
import android.view.*;
import android.graphics.Color;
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
  item.setMinHeight(p.dp(48));item.setTextColor(Ui.colors(this).title);engines.addView(item);
 }
 void models(ModelPack first){new ModelDialog(this,engines,first);}
 Button bubble,direct;
 boolean setup;
 TextView typingStatus;
 void option(String name,String key){
  CheckBox box=new CheckBox(this);
  box.setText(name);box.setMinHeight(p.dp(48));
  box.setChecked(p.prefs.getBoolean(key,false));
  box.setOnCheckedChangeListener((v,on)->p.prefs.edit().putBoolean(key,on).apply());
  settings.addView(box);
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
  home.refreshBubble();home.refreshVoice();
  if(languageChoice!=null)languageChoice.setText("Language · "+p.languageMode().label);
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
  if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0){pendingBubble=true;permission();return;}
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
  if(Panel.bubbleDraft!=null&&!p.busy){
   String pending=Panel.bubbleDraft;
   new AlertDialog.Builder(this).setTitle("Bubble draft")
    .setMessage("The input field changed. Open the dictation here?")
    .setNegativeButton("Later",null).setPositiveButton("Open",(d,w)->{
     useDraft(pending);
    }).show();
  }
  if(setup){
   setup=false;
   if(Settings.canDrawOverlays(this))toggle();
   else typingStatus.setText("Bubble is off. Allow Appear on top for Bolo, then try again.");
  }
 }
 @Override public void onRequestPermissionsResult(int code,String[] names,int[] results){
  super.onRequestPermissionsResult(code,names,results);
  if(code==1){
   if(results.length==0||results[0]!=android.content.pm.PackageManager.PERMISSION_GRANTED){
    p.problem("Microphone permission is required.");
    if(!shouldShowRequestPermissionRationale(android.Manifest.permission.RECORD_AUDIO))
     new AlertDialog.Builder(this).setTitle("Allow microphone access")
      .setMessage("Open App info and allow Microphone under Permissions.")
      .setNegativeButton("Cancel",null).setPositiveButton("App info",(d,w)->
       startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName())))).show();
   }else if(pendingBubble){toggle();}
   pendingBubble=false;
  }
 }
 void permission(){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},1);}
 private DictateView home;
 private LinearLayout shell,appBar,nav,settings;
 private FrameLayout content;
 private ScrollView dictatePage,settingsPage;
 private HistoryView history;
 private DictionaryView dictionary;
 private boolean pendingBubble;
 private int page,returnTab;
 private final Button[] tabs=new Button[3];
 private final String[] tabNames={"Dictate","History","Dictionary"};
 private final String[] tabIcons={"voice","history","book"};

 private LinearLayout column(){
  LinearLayout layout=new LinearLayout(this);
  layout.setOrientation(LinearLayout.VERTICAL);
  return layout;
 }
 private LinearLayout settingsRow(){
  LinearLayout row=new Ui.Actions(this);
  settings.addView(row,-1,-2);
  return row;
 }
 private TextView settingsText(String value,int sp,int color){
  TextView text=new TextView(this);
  text.setText(value);text.setTextColor(color);text.setTextSize(sp);
  text.setPadding(p.dp(6),p.dp(5),p.dp(6),p.dp(5));
  settings.addView(text,-1,-2);
  return text;
 }
 private Button settingButton(String title,Runnable action){
  Button button=p.button(settingsRow(),title,false,action);
  button.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
  return button;
 }
 private static final class ScreenState {
  final String draft,undo,lookup;
  final int page,returnTab;
  ScreenState(Main main){
   draft=main.p.draft;undo=main.p.undo;page=main.page;returnTab=main.returnTab;
   lookup=main.dictionary==null?"":main.dictionary.query();
  }
 }
 @Override public Object onRetainNonConfigurationInstance(){return new ScreenState(this);}
 @Override public void onCreate(Bundle saved){
  Ui.theme(this);
  super.onCreate(saved);
  p=new Panel(this,null);
  home=new DictateView(this,p);
  dictatePage=Ui.scroll(p);dictatePage.setFillViewport(true);
  dictatePage.setPadding(p.dp(12),0,p.dp(12),0);
  dictatePage.setClipToPadding(false);
  buildSettings();
  buildShell();
  ScreenState previous=(ScreenState)getLastNonConfigurationInstance();
  if(previous!=null){
   p.undo=previous.undo;p.showExact(previous.draft);returnTab=previous.returnTab;
   if(!previous.lookup.isEmpty()){dictionary=new DictionaryView(this);dictionary.setQuery(previous.lookup);}
  }else if(Intent.ACTION_SEND.equals(getIntent().getAction())){
   String text=getIntent().getStringExtra(Intent.EXTRA_TEXT);
   if(text!=null)p.showExact(text);
  }
  showPage(previous==null?0:previous.page);
 }
 private Button languageChoice,updateButton;
 void renderUpdate(String label,boolean enabled){
  if(updateButton==null)return;
  updateButton.setText(label);updateButton.setEnabled(enabled);
 }
 private void chooseLanguage(){
  LanguageMode[] modes=LanguageMode.values();
  String[] labels=new String[modes.length];
  for(int i=0;i<modes.length;i++)labels[i]=modes[i].label;
  new AlertDialog.Builder(this).setTitle("Dictation language")
   .setSingleChoiceItems(labels,p.languageMode().ordinal(),(d,which)->{
    p.setLanguage(modes[which]);d.dismiss();refresh();
   }).setNegativeButton("Close",null).show();
 }
 private void buildShell(){
  Ui.Palette colors=Ui.colors(this);
  FrameLayout root=new FrameLayout(this);
  root.setBackgroundColor(colors.base);
  getWindow().getDecorView().setSystemUiVisibility(
   View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|
    (colors.light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
  getWindow().setStatusBarColor(Color.TRANSPARENT);
  getWindow().setNavigationBarColor(colors.nav);
  getWindow().setNavigationBarContrastEnforced(false);
  if(android.os.Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
  root.setOnApplyWindowInsetsListener((view,insets)->{
   if(android.os.Build.VERSION.SDK_INT>=30){
    android.graphics.Insets edges=insets.getInsets(WindowInsets.Type.systemBars()|
     WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    view.setPadding(edges.left,edges.top,edges.right,edges.bottom);
   }else view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                         insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
   return insets;
  });
  shell=new LinearLayout(this){
   @Override protected void onMeasure(int width,int height){
    super.onMeasure(MeasureSpec.makeMeasureSpec(Math.min(MeasureSpec.getSize(width),p.dp(560)),MeasureSpec.EXACTLY),height);
   }
  };
  shell.setOrientation(1);
  root.addView(shell,new FrameLayout.LayoutParams(-1,-1,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  appBar=new LinearLayout(this);
  appBar.setGravity(Gravity.CENTER_VERTICAL);
  appBar.setPadding(p.dp(16),p.dp(4),p.dp(12),p.dp(4));
  appBar.setMinimumHeight(p.dp(getResources().getConfiguration().screenHeightDp<740?60:72));
  shell.addView(appBar,-1,-2);
  content=new FrameLayout(this);
  shell.addView(content,new LinearLayout.LayoutParams(-1,0,1));
  nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);nav.setBackgroundColor(colors.nav);
  nav.setPadding(p.dp(4),p.dp(4),p.dp(4),p.dp(4));
  for(int i=0;i<tabs.length;i++){
   final int tab=i;
   Button button=new Button(this);
   button.setText(tabNames[i]);button.setAllCaps(false);button.setTextSize(13);
   button.setMinWidth(0);button.setMinimumWidth(0);button.setMinHeight(p.dp(64));
   button.setBackground(Ui.actionBackground(this,Color.TRANSPARENT,16));
   button.setPadding(p.dp(2),p.dp(6),p.dp(2),p.dp(6));
   button.setOnClickListener(v->showPage(tab));
   tabs[i]=button;
   nav.addView(button,new LinearLayout.LayoutParams(0,-2,1));
  }
  shell.addView(nav,-1,-2);
  setContentView(root);
 }
 private void showPage(int next){
  if(p.busy&&next!=page){Toast.makeText(this,"Finish dictation first",Toast.LENGTH_SHORT).show();return;}
  if(page==next&&content.getChildCount()>0)return;
  if(next==3&&page!=3)returnTab=page;
  page=next;
  if(page==1)getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
  appBar.removeAllViews();
  Ui.Palette colors=Ui.colors(this);
  if(page==0){
   ImageView logo=new ImageView(this);
   logo.setImageDrawable(new Glyph("voice",Color.WHITE,p.dp(27)));
   logo.setPadding(p.dp(6),p.dp(6),p.dp(6),p.dp(6));
   logo.setBackground(Panel.bg(0xff492576,p.dp(9)));
   logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   appBar.addView(logo,p.dp(38),p.dp(38));
  }else{
   appBar.addView(iconButton("back","Back",()->showPage(page==3?returnTab:0)),p.dp(48),p.dp(48));
  }
  TextView title=new TextView(this);
  title.setText(page==0?"Bolo  |  بولو":page==3?"Settings":tabNames[page]);
  title.setTextColor(colors.title);title.setTextSize(24);Ui.heading(title);
  title.setPaddingRelative(p.dp(8),0,p.dp(4),0);
  appBar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  if(page!=3)appBar.addView(iconButton("settings","Settings",()->showPage(3)),p.dp(48),p.dp(48));
  content.removeAllViews();
  View body;
  if(page==1){
   if(history==null)history=new HistoryView(this);else history.reload();
   body=history.view;
  }else if(page==2){
   if(dictionary==null)dictionary=new DictionaryView(this);
   body=dictionary.view;
  }else body=page==3?settingsPage:dictatePage;
  content.addView(body,-1,-1);
  nav.setVisibility(page==3?View.GONE:View.VISIBLE);
  for(int i=0;i<tabs.length;i++){
   boolean selected=i==page;
   Button tab=tabs[i];
   tab.setSelected(selected);tab.setTextColor(colors.title);
   tab.setTypeface(selected?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);
   Glyph glyph=new Glyph(tabIcons[i],selected?colors.selected:colors.title,p.dp(24));
   android.graphics.drawable.LayerDrawable icon=new android.graphics.drawable.LayerDrawable(
    new android.graphics.drawable.Drawable[]{Panel.bg(selected?colors.selection:Color.TRANSPARENT,p.dp(16)),glyph});
   icon.setLayerSize(1,p.dp(24),p.dp(24));icon.setLayerGravity(1,Gravity.CENTER);
   icon.setBounds(0,0,p.dp(60),p.dp(31));
   tab.setCompoundDrawables(null,icon,null,null);
  }
  home.refresh();
  if(page==3&&updateButton!=null)AppUpdate.show(this);
 }
 private void acceptDraft(String draft){
  if(Panel.bubbleDraft==draft)Panel.bubbleDraft=null;
  p.undo=p.draft;p.showExact(draft);showPage(0);
 }
 void useDraft(String draft){
  if(p.draft.isEmpty()||p.draft.equals(draft)){
   acceptDraft(draft);return;
  }
  new AlertDialog.Builder(this).setTitle("Replace current draft?")
   .setNegativeButton("Cancel",null).setPositiveButton("Replace",(d,w)->{
    acceptDraft(draft);
   }).show();
 }
 private Button iconButton(String icon,String label,Runnable action){
  Button button=new Button(this);
  button.setBackground(Ui.actionBackground(this,Color.TRANSPARENT,24));
  button.setPadding(p.dp(12),p.dp(12),p.dp(12),p.dp(12));
  button.setCompoundDrawablesRelative(new Glyph(icon,Ui.colors(this).title,p.dp(24)),null,null,null);
  button.setContentDescription(label);button.setOnClickListener(v->action.run());
  return button;
 }
 void chooseVoice(){
  if(p.busy)return;
  ModelPack current=p.recognitionPack(p.languageMode());
  if(current!=null&&!current.ready(ModelDialog.folder(this))){models(current);return;}
  int count=engines.getChildCount(), selected=0;
  String[] options=new String[count];
  int[] ids=new int[count];
  for(int i=0;i<count;i++){
   RadioButton item=(RadioButton)engines.getChildAt(i);
   ids[i]=item.getId();options[i]=item.getText().toString();
   if(ids[i]==p.engineId())selected=i;
  }
  new AlertDialog.Builder(this).setTitle("Voice")
   .setSingleChoiceItems(options,selected,(d,which)->{d.dismiss();engines.check(ids[which]);})
   .setNeutralButton("Offline models",(d,w)->models(ModelPack.TINY))
   .setNegativeButton("Close",null).show();
 }
 @Override public void onBackPressed(){
  if(page!=0){showPage(page==3?returnTab:0);return;}
  super.onBackPressed();
 }
 void buildSettings(){
  settings=column();
  settings.setPadding(p.dp(12),0,p.dp(12),p.dp(16));
  settingsPage=Ui.scroll(settings);
  settingButton("Appearance",()->new AlertDialog.Builder(this).setTitle("Appearance")
   .setSingleChoiceItems(new String[]{"Dark","Light"},Ui.colors(this).light?1:0,(d,which)->{
    d.dismiss();
    boolean light=which==1;
    if(light!=Ui.colors(this).light){
     p.prefs.edit().putBoolean("lightAppearance",light).apply();recreate();
    }
   }).setNegativeButton("Close",null).show());
  Button floating=section("Keyboard bubble");
  int bubbleStart=settings.getChildCount();
  bubble=p.button(settingsRow(),"Enable bubble",false,this::toggle);
  typingStatus=settingsText("",14,Ui.colors(this).muted);
  typingStatus.setPadding(p.dp(8),p.dp(4),p.dp(8),p.dp(8));Ui.live(typingStatus);
  settingsText("Tap to record and stop. Drag to move.",15,Ui.colors(this).muted);
  direct=p.button(settingsRow(),"Direct typing off · Set up",false,this::directSetup);
  CheckBox large=new CheckBox(this);
  large.setText("Larger bubble · بڑا ببل");
  large.setMinHeight(p.dp(48));
  large.setChecked(p.prefs.getBoolean("largeBubble",false));
  large.setOnCheckedChangeListener((v,on)->{
   p.prefs.edit().putBoolean("largeBubble",on).apply();
   Bubble.resize();
  });
  settings.addView(large);
  p.button(settingsRow(),"Choose position · ببل کی جگہ",false,this::choosePosition);
  option("Lock position · ببل کو ہلنے سے روکیں","lockBubble");
  option("Ignore a second tap for 0.45 s · فوری دوسرا ٹچ نظر انداز کریں","filterTap");
  option("Vibrate when ready · مائیک تیار ہونے پر وائبریشن","readyFeedback");
  settingsText("لاک ہونے پر بھی ببل کی جگہ اوپر والے بٹن سے بدل سکتے ہیں۔",15,Ui.colors(this).muted);
  p.button(settingsRow(),"Reset bubble position",false,()->Bubble.resetPosition(this));
  EditText test=new EditText(this);test.setMinHeight(p.dp(48));test.setHint("Tap to test keyboard");test.setSingleLine(true);settings.addView(test,-1,-2);
  fold(floating,bubbleStart);
  Button voice=section("Voice & language");
  Button lab=section("Tools");
  int start=settings.getChildCount();
  p.button(settingsRow(),"Record once · TinyASR vs Groq",true,()->{
   if(p.busy){Toast.makeText(this,"Stop recording first",0).show();return;}
   if(!ModelPack.TINY.ready(ModelDialog.folder(this))){models(ModelPack.TINY);return;}
   if(!p.prefs.contains("sealed")){if(current!=voice||open==null)voice.performClick();Toast.makeText(this,"Set your Groq API key first",1).show();return;}
   new AlertDialog.Builder(this).setTitle("Compare one recording?")
    .setMessage("After Stop, this recording goes to Groq and runs locally on TinyASR. No AI edits or dictionary. Results stay in memory for 5 minutes. Your usual engine stays selected.\n\nایک ہی آواز دونوں ماڈلز کو ملے گی۔ مثال کے طور پر کہیں\nآج کی meeting صبح 10 بجے ہے۔")
    .setNegativeButton("Cancel",null).setPositiveButton("Record",(d,w)->{
     if(!p.busy){showPage(0);dictatePage.scrollTo(0,0);p.listen(true);}
    }).show();
  });
  p.button(settingsRow(),"Last result · 5 min",false,this::compare);
  Button trial=p.button(settingsRow(),"Test Urdu · آج بارش نہیں ہو رہی۔",false,()->{});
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
  Button testAI=p.button(settingsRow(),"Test 16 samples on Groq",false,()->{});
  testAI.setOnClickListener(v->Examples.run(this,testAI));
  fold(lab,start);
  start=settings.getChildCount();
  engines=new RadioGroup(this);
  engine(101,"Phone speech service");
  engine(103,"Groq · Whisper Large V3 · Online");
  for(ModelPack pack:OfflineCatalog.ALL)engine(pack.id,pack.title+" · Offline");
  Button language=settingButton("Language · "+p.languageMode().label,()->chooseLanguage());
  languageChoice=language;
  settings.addView(engines);
  settingButton("Offline models",()->models(ModelPack.TINY));
  settingsText("Groq کو منتخب کرنے پر Stop دبانے کے بعد آواز آن لائن بھیجی جائے گی۔ ہر ریکارڈنگ کی حد 10 منٹ ہے۔",14,Ui.colors(this).muted);
  Button key=p.button(settingsRow(),"Set Groq API key",false,()->keyDialog(engines));
  CheckBox polish=new CheckBox(this);
  polish.setMinHeight(p.dp(48));
  polish.setText("AI correction · Groq GPT-OSS 120B");
  polish.setChecked(p.prefs.getBoolean("polish",false));
  polish.setOnCheckedChangeListener((v,on)->p.prefs.edit().putBoolean("polish",on).apply());
  settings.addView(polish);
  settingsText("Groq میں AI تصحیح کے لیے متن بھی بھیجا جاتا ہے۔ فون کی اپنی سروس انٹرنیٹ استعمال کر سکتی ہے۔",14,Ui.colors(this).muted);
  fold(voice,start);
  Runnable update=()->{
   engines.setOnCheckedChangeListener(null);
   engines.check(p.engineId());
   engines.setOnCheckedChangeListener(engineChoice);
   int selected=engines.getCheckedRadioButtonId();
   voice.setText("Voice & language");
   home.refreshVoice();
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
  p.button(settingsRow(),"Voice and privacy · رازداری",false,()->new AlertDialog.Builder(this)
   .setTitle("Your dictation · آپ کی آواز")
   .setMessage("Optional models download from GitHub or Hugging Face. Offline speech stays on this phone. Your phone speech provider may use its servers. Groq receives audio after Stop in online mode and text for optional AI correction. Text tests send samples. Comparing engines sends the recording to Groq after confirmation. The last Groq comparison is available for up to five minutes.\n\nDirect typing uses field information when allowed. Otherwise the bubble copies your draft. Keyboard history may retain copies. Avoid dictating secrets.\n\nآف لائن ماڈل فون پر چلتا ہے۔ فون کی اپنی سروس آواز آن لائن بھیج سکتی ہے۔ گروق موڈ میں آواز اور اختیاری تصحیح کے لیے متن بھی آن لائن جاتا ہے۔ کلپ بورڈ میں تحریر باقی رہ سکتی ہے۔ پاس ورڈ یا راز نہ بولیں۔")
   .setPositiveButton("Close",null).show());
  if(AppUpdate.supported(this))updateButton=settingButton("Check for updates",()->AppUpdate.action(this));
 }
 LinearLayout open;
 Button section(String name){
  Button header=p.button(settingsRow(),name,false,()->{});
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
 void fold(Button header,int start){fold(header,start,settings.getChildCount()-start);}
 void fold(Button header,int start,int count){
  LinearLayout card=new LinearLayout(this);
  card.setOrientation(LinearLayout.VERTICAL);
  card.setBackground(Ui.surface(this,Ui.colors(this).card,18));
  card.setPadding(p.dp(12),p.dp(10),p.dp(12),p.dp(10));
  for(int i=0;i<count;i++){
   View item=settings.getChildAt(start);
   settings.removeViewAt(start);card.addView(item,-1,-2);
  }
  card.setVisibility(8);
  settings.addView(card,settings.indexOfChild((View)header.getParent())+1);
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
  if(p.busy){
   p.draft=p.beforeRecording;
   p.preview.setText(p.draft);
   p.end();p.problem("Dictation interrupted. Tap to try again.");
  }
  super.onPause();
 }
}








