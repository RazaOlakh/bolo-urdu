package app.bolo.urdumix;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.os.Build;
import android.os.SystemClock;
import android.text.*;
import android.view.*;
import android.widget.*;

final class DictateView {
 private final Main host;
 private final Panel panel;
 private final Ui.Palette colors;
 private final TextView state, elapsed, voice, offline, caption, urdu, bubbleStatus;
 private final Switch bubble;
 private final Wave wave;

 DictateView(Main host,Panel panel){
  this.host=host;this.panel=panel;colors=Ui.colors(host);
  for(View view:new View[]{panel.label,panel.preview,panel.expand,panel.accept,panel.clear,panel.mic,panel.progress}){
   ((ViewGroup)view.getParent()).removeView(view);
  }
  panel.removeAllViews();
  panel.setPadding(0,0,0,dp(12));

  LinearLayout card=column();
  card.setPadding(dp(18),dp(10),dp(18),dp(8));
  card.setBackground(Ui.surface(host,colors.card,22));
  panel.addView(card,-1,-2);
  state=text("",14,colors.muted);
  state.setMinimumHeight(dp(38));
  Ui.live(state);
  LinearLayout statusRow=new LinearLayout(host);
  statusRow.setGravity(Gravity.CENTER_VERTICAL);
  statusRow.addView(state,new LinearLayout.LayoutParams(0,-2,1));
  elapsed=text("",13,colors.muted);
  elapsed.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  statusRow.addView(elapsed,-2,-2);
  card.addView(statusRow,-1,-2);

  panel.preview.setTextSize(23);
  panel.preview.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
  panel.preview.setGravity(Gravity.TOP|Gravity.START);
  panel.preview.setLineSpacing(dp(5),1.2f);
  panel.preview.setPadding(0,dp(4),0,dp(6));
  panel.preview.setMinHeight(dp(108));
  panel.preview.setMaxHeight(dp(130));
  panel.preview.setMaxLines(Integer.MAX_VALUE);
  panel.preview.setTextIsSelectable(true);
  card.addView(panel.preview,-1,-2);

  panel.label.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_NONE);
  panel.label.setGravity(Gravity.START);
  card.addView(panel.label,-1,-2);
  panel.progress.setIndeterminateTintList(ColorStateList.valueOf(colors.accent));
  card.addView(panel.progress,-1,dp(3));
  divider(card,false);
  LinearLayout actions=new LinearLayout(host);
  actions.setGravity(Gravity.CENTER_VERTICAL);card.addView(actions,-1,-2);
  footer(actions,panel.expand,"Full text","document");
  divider(actions,true);
  footer(actions,panel.accept,"Copy","copy");
  divider(actions,true);
  footer(actions,panel.clear,"Clear","clear");

  LinearLayout voiceRow=new LinearLayout(host);
  voiceRow.setGravity(Gravity.CENTER);
  voiceRow.setPadding(0,dp(12),0,0);
  panel.addView(voiceRow,-1,-2);
  voice=text("",15,colors.title);
  voice.setGravity(Gravity.CENTER);
  voice.setMinimumHeight(dp(48));
  voice.setPadding(dp(16),dp(4),dp(12),dp(4));
  voice.setBackground(Ui.actionBackground(host,colors.tonal,28));
  voice.setCompoundDrawablePadding(dp(8));
  voice.setCompoundDrawablesRelative(null,null,new Glyph("down",colors.title,dp(18)),null);
  voice.setFocusable(true);
  voice.setOnClickListener(v->host.chooseVoice());
  voiceRow.addView(voice,new LinearLayout.LayoutParams(0,-2,3));
  offline=text("Offline",14,colors.ready);
  offline.setGravity(Gravity.CENTER);
  offline.setPadding(dp(4),0,0,0);
  offline.setCompoundDrawablesRelative(new Glyph("check",colors.ready,dp(17)),null,null,null);
  voiceRow.addView(offline,-2,-2);

  LinearLayout recording=column();
  recording.setGravity(Gravity.CENTER);
  recording.setPadding(0,dp(14),0,dp(14));
  panel.addView(recording,new LinearLayout.LayoutParams(-1,-2,1));
  FrameLayout stage=new FrameLayout(host);
  wave=new Wave();
  stage.addView(wave,new FrameLayout.LayoutParams(-1,-1));
  panel.mic.setBackground(Ui.actionBackground(host,colors.accent,56));
  panel.mic.setTextColor(android.graphics.Color.TRANSPARENT);
  panel.mic.setPadding(0,0,0,0);panel.mic.setMinimumHeight(0);panel.mic.setMinHeight(0);
  FrameLayout.LayoutParams center=new FrameLayout.LayoutParams(dp(110),dp(110),Gravity.CENTER);
  stage.addView(panel.mic,center);
  ImageView glyph=new ImageView(host);
  glyph.setImageDrawable(new Glyph("mic",colors.ink,dp(46)));
  glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  stage.addView(glyph,new FrameLayout.LayoutParams(dp(46),dp(46),Gravity.CENTER));
  micGlyph=glyph;
  recording.addView(stage,-1,dp(compact()?152:164));
  caption=text("",20,colors.title);
  caption.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  urdu=text("",19,colors.title);
  for(TextView label:new TextView[]{caption,urdu}){
   label.setGravity(Gravity.CENTER);
   label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   label.setOnClickListener(v->panel.mic.performClick());
   label.setFocusable(false);
   recording.addView(label,-1,-2);
  }

  LinearLayout bubbleRow=new LinearLayout(host);
  bubbleRow.setGravity(Gravity.CENTER_VERTICAL);bubbleRow.setMinimumHeight(dp(66));
  bubbleRow.setPadding(dp(14),dp(6),dp(12),dp(6));
  bubbleRow.setBackground(Ui.surface(host,colors.card,18));
  ImageView keyboard=new ImageView(host);
  keyboard.setImageDrawable(new Glyph("keyboard",colors.title,dp(26)));
  keyboard.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  bubbleRow.addView(keyboard,dp(30),dp(28));
  View border=new View(host);
  border.setBackgroundColor(colors.divider);
  LinearLayout.LayoutParams rule=new LinearLayout.LayoutParams(dp(1),dp(30));
  rule.setMargins(dp(10),0,dp(12),0);
  bubbleRow.addView(border,rule);
  LinearLayout words=column();
  TextView title=text("Keyboard bubble",16,colors.title);
  title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));words.addView(title);
  bubbleStatus=text("",14,colors.muted);words.addView(bubbleStatus);
  words.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  bubbleRow.addView(words,new LinearLayout.LayoutParams(0,-2,1));
  bubble=new Switch(host);
  bubble.setContentDescription("Keyboard bubble");
  bubble.setMinWidth(dp(48));bubble.setMinHeight(dp(48));
  bubble.setThumbTintList(toggleColors(colors.ink,colors.muted));
  bubble.setTrackTintList(toggleColors(colors.accent,colors.divider));
  bubble.setOnClickListener(v->{refreshBubble();host.toggle();});
  bubbleRow.setOnClickListener(v->bubble.performClick());
  bubbleRow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  bubbleRow.setFocusable(false);
  bubbleRow.addView(bubble,-2,-2);panel.addView(bubbleRow,-1,-2);

  panel.label.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int start,int count,int after){}
   public void onTextChanged(CharSequence s,int start,int before,int count){refresh();}
   public void afterTextChanged(Editable s){}
  });
  panel.onUiChanged=this::refresh;
  refresh();
 }
 private final ImageView micGlyph;
 private final Runnable clock=new Runnable(){
  public void run(){
   if(panel.busy&&panel.mic.isEnabled()&&elapsed.isShown()){
    long seconds=(Panel.now()-panel.sessionStarted)/1000;
    elapsed.setText(String.format(java.util.Locale.ROOT,"%d:%02d",seconds/60,seconds%60));
    elapsed.postDelayed(this,1000);
   }
  }
 };
 private int dp(int value){return panel.dp(value);}
 private boolean compact(){return host.getResources().getConfiguration().screenHeightDp<740;}
 private LinearLayout column(){LinearLayout layout=new LinearLayout(host);layout.setOrientation(1);return layout;}
 private TextView text(String value,int sp,int color){
  TextView text=new TextView(host);text.setText(value);text.setTextSize(sp);text.setTextColor(color);return text;
 }
 private ColorStateList toggleColors(int checked,int unchecked){
  return new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{checked,unchecked});
 }
 private void divider(LinearLayout container,boolean vertical){
  View line=new View(host);line.setBackgroundColor(colors.divider);
  container.addView(line,vertical?dp(1):-1,vertical?dp(26):dp(1));
 }
 private void footer(LinearLayout actions,Button button,String title,String icon){
  button.setText(title);button.setBackground(Ui.actionBackground(host,Color.TRANSPARENT,12));
  button.setTextSize(13);button.setMinHeight(dp(58));button.setMinimumWidth(0);button.setMinWidth(0);
  button.setPadding(dp(2),dp(5),dp(2),dp(4));
  button.setGravity(Gravity.CENTER);button.setCompoundDrawablePadding(dp(3));
  button.setCompoundDrawables(null,new Glyph(icon,colors.title,dp(22)),null,null);
  actions.addView(button,new LinearLayout.LayoutParams(0,-2,1));
 }
 void refreshBubble(){
  boolean running=Bubble.running;
  String mode=!running?"Off":CursorService.enabled()?"Direct typing is on":"Clipboard mode";
  bubble.setChecked(running);
  bubbleStatus.setText(mode);
  if(Build.VERSION.SDK_INT>=30)bubble.setStateDescription(mode);
  else bubble.setContentDescription("Keyboard bubble, "+mode);
 }
 void refreshVoice(){
  LanguageMode mode=panel.languageMode();
  ModelPack model=panel.recognitionPack(mode);
  boolean ready=model!=null&&model.ready(ModelDialog.folder(host));
  boolean missing=model!=null&&!ready;
  String engine=model!=null?model.title:panel.engineId()==103?"Groq":"Phone";
  voice.setText(missing?"Set up "+model.title:mode.label+" · "+engine);
  voice.setEnabled(!panel.busy);
  offline.setVisibility(ready?View.VISIBLE:View.GONE);
 }
 void refresh(){
  boolean listening=panel.busy&&panel.mic.isEnabled();
  boolean processing=panel.busy&&!listening;
  boolean hasText=!panel.draft.isEmpty();
  boolean microphoneReady=panel.local!=null?panel.local.ready:panel.phoneReady;
  String status=processing?"Processing…":listening?(microphoneReady?"Listening…":"Starting…"):hasText?"Text ready":"Ready";
  if(!status.contentEquals(state.getText())){
   state.setText(status);
   android.graphics.drawable.GradientDrawable dot=Panel.bg(panel.busy?colors.accent:colors.ready,dp(5));
   dot.setBounds(0,0,dp(9),dp(9));state.setCompoundDrawablePadding(dp(12));
   state.setCompoundDrawablesRelative(dot,null,null,null);
  }
  elapsed.removeCallbacks(clock);
  elapsed.setVisibility(listening?View.VISIBLE:View.GONE);
  if(listening)clock.run();
  caption.setText(processing?"Processing…":listening?"Tap to stop":"Tap to speak");
  urdu.setText(processing?"":listening?"روکیں":"بولیں");
  urdu.setVisibility(processing?View.INVISIBLE:View.VISIBLE);
  micGlyph.setImageDrawable(new Glyph(listening?"stop":"mic",colors.ink,dp(46)));
  micGlyph.setAlpha(processing?.5f:1f);
  panel.mic.setContentDescription(processing?"Processing":listening?"Tap to stop":"Tap to speak");
  panel.preview.setHint(panel.busy?"":"Your words will appear here");
  panel.preview.setGravity(Gravity.TOP|Gravity.START);
  panel.expand.setVisibility(View.VISIBLE);
  panel.expand.setEnabled(hasText&&!panel.busy);
  panel.clear.setText(listening?"Cancel":panel.undo!=null&&!hasText?"Undo":"Clear");
  panel.clear.setEnabled(listening||!panel.busy&&(hasText||panel.undo!=null));
  boolean error=panel.label.getCurrentTextColor()==colors.error;
  panel.label.setVisibility(!panel.busy&&error?View.VISIBLE:View.GONE);
  // Keep the transcript and microphone in their original positions.
  panel.progress.setVisibility(processing?View.VISIBLE:View.INVISIBLE);
  refreshVoice();refreshBubble();
  wave.invalidate();
 }
 private final class Wave extends View {
  private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final int[] levels={3,4,5,6,9,13,18,27,36,19,24,46,66,55,36,23};
  Wave(){super(host);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  @Override protected void onDraw(Canvas canvas){
   float x=getWidth()/2f,y=getHeight()/2f,density=getResources().getDisplayMetrics().density;
   boolean animate=panel.busy&&panel.mic.isEnabled()&&isShown()&&ValueAnimator.areAnimatorsEnabled();
   float pulse=animate?(float)Math.sin(SystemClock.uptimeMillis()/380d):0;
   paint.setStyle(Paint.Style.FILL);
   paint.setShader(new RadialGradient(x,y,76*density,new int[]{colors.wave&0xffffff|0x44000000,colors.wave&0xffffff},null,Shader.TileMode.CLAMP));
   canvas.drawCircle(x,y,76*density,paint);
   paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(density);
   paint.setColor(colors.wave);paint.setAlpha(160);
   canvas.drawCircle(x,y,(64+pulse*1.5f)*density,paint);
   canvas.drawCircle(x,y,(72+pulse*2)*density,paint);
   float space=Math.max(0,x-72*density);
   int count=Math.min(levels.length,(int)(space/(4*density)));
   paint.setStrokeCap(Paint.Cap.ROUND);
   for(int i=0;i<count;i++){
    int level=levels[i*levels.length/count];
    float distance=space*(count-i-.4f)/count+72*density;
    float half=level*density*.45f;
    paint.setColor(i%2==0?colors.wave:colors.waveEnd);
    paint.setStrokeWidth(Math.min(4*density,(level+5)*density/5));
    canvas.drawLine(x-distance,y-half,x-distance,y+half,paint);
    canvas.drawLine(x+distance,y-half,x+distance,y+half,paint);
   }
   if(animate)postInvalidateDelayed(32);
  }
 }
}
