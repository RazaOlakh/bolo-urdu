package app.bolo.urdumix;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.provider.Settings;
import static android.view.WindowManager.LayoutParams.*;

public class Bubble extends Service {
 static boolean running;
 WindowManager wm;
 Panel panel;
 WindowManager.LayoutParams params;
 Handler handler=new Handler(Looper.getMainLooper());
 boolean visible;
 Orb orb;
 PopupWindow languages;
 android.view.inputmethod.EditorInfo target;
 boolean directAttempt;
 static Bubble instance;
 SharedPreferences position;
 int bubbleSize(){return panel.dp(panel.prefs.getBoolean("largeBubble",false)?72:48);}
 static void resize(){
  Bubble b=instance;
  if(b==null)return;
  b.params.width=b.params.height=b.bubbleSize();
  if(b.visible)b.place();
 }
 static void resetPosition(Context context){
  context.getSharedPreferences("pulsePosition",0).edit().clear().apply();
  if(instance!=null&&instance.visible)instance.place();
 }
 static void anchor(Context context,int slot){
  context.getSharedPreferences("pulsePosition",0).edit().clear().putInt("anchor",slot).apply();
  if(instance!=null&&instance.visible)instance.place();
 }
 void place(){
  closeLanguages();
  Point area=available();
  int xmax=Math.max(0,area.x-params.width),ymax=Math.max(0,area.y-params.height);
  params.x=Math.max(0,Math.min(xmax,position.getInt("x",xmax/2)));
  params.y=Math.max(0,Math.min(ymax,position.getInt("screenY",ymax*2/3)));
  int slot=position.getInt("anchor",-1);
  if(slot>=0&&slot<9){
   params.x=TouchGuide.offset(xmax,slot%3);
   params.y=TouchGuide.offset(ymax,slot/3);
  }
  wm.updateViewLayout(panel,params);
 }
 Point available(){
  Point size=new Point();
  wm.getDefaultDisplay().getRealSize(size);
  if(Build.VERSION.SDK_INT>=30){
   WindowMetrics metrics=wm.getCurrentWindowMetrics();
   Rect bounds=metrics.getBounds();
   android.graphics.Insets bars=metrics.getWindowInsets().getInsetsIgnoringVisibility(
    WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   size.set(bounds.width()-bars.left-bars.right,bounds.height()-bars.top-bars.bottom);
  }
  return size;
 }
 class Orb extends View {
  Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
  float x,y;
  int right,bottom;
  final TouchGuide touch=new TouchGuide();
  boolean wasReady;
  final int slop;
  final Runnable hold=()->{if(visible&&touch.hold())performLongClick();};
  Orb(){
   super(Bubble.this);
   slop=ViewConfiguration.get(getContext()).getScaledTouchSlop();
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
   setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
   setContentDescription("Start dictation");
   setOnLongClickListener(v->{showLanguages();return true;});
   setOnClickListener(v->{
    if(!visible||!panel.mic.isEnabled())return;
    if(languages!=null){closeLanguages();return;}
    if(!panel.busy){
     directAttempt=CursorService.enabled();
     target=CursorService.editor();
     if(CursorService.password(target)){
      Toast.makeText(getContext(),"Password field",Toast.LENGTH_SHORT).show();target=null;return;
     }
    }
    if(!touch.accept(Panel.now(),!panel.busy,panel.prefs.getBoolean("filterTap",false)))return;
    panel.mic.performClick();sync();
   });
  }
  @Override public CharSequence getAccessibilityClassName(){return Button.class.getName();}
  void sync(){
   boolean ready=panel.busy&&panel.mic.isEnabled()&&
     (panel.local!=null?panel.local.ready:panel.phoneReady);
   if(ready&&!wasReady&&panel.prefs.getBoolean("readyFeedback",false))
    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
   wasReady=ready;
   if(isEnabled()!=(visible&&panel.mic.isEnabled()))setEnabled(visible&&panel.mic.isEnabled());
   int importance=visible?IMPORTANT_FOR_ACCESSIBILITY_YES:IMPORTANT_FOR_ACCESSIBILITY_NO;
   if(getImportantForAccessibility()!=importance)setImportantForAccessibility(importance);
   if(!panel.busy)target=null;
   String title=!panel.busy?"Start dictation":!panel.mic.isEnabled()?"Finishing":
     ready?"Recording. Tap to stop":"Starting microphone. Tap to stop";
   title+=" · "+(panel.busy?panel.sessionMode:panel.languageMode()).label;
   if(!title.equals(getContentDescription())){setContentDescription(title);invalidate();}
  }
  private final LinearGradient rim=new LinearGradient(16,7,32,41,0xff41f9ff,0xff622ff7,Shader.TileMode.CLAMP);
  private final int[] waveformColors={0xff39ecfa,0xff54e2ff,0xff70c1ff,0xff92a2ff,0xffad86ff,0xffbf78ff};
  private final int[] waveformHeights={80,188,304,144,230,105};
  @Override protected void onDraw(Canvas canvas){
   int saved=canvas.save();
   canvas.scale(getWidth()/48f,getHeight()/48f);
   canvas.scale(.95f,.95f,24,24);
   ink.setStyle(Paint.Style.FILL);
   ink.setShader(rim);
   canvas.drawCircle(24,24,20,ink);
   ink.setShader(null);
   ink.setColor(0xff0e1325);
   canvas.drawCircle(24,24,18.3f,ink);
   if(languages!=null){
    ink.setStyle(Paint.Style.STROKE);
    ink.setStrokeWidth(4);
    ink.setColor(0xff74debd);
    canvas.drawCircle(24,24,21,ink);
    ink.setStyle(Paint.Style.FILL);
   }
   boolean recording=panel.busy&&panel.mic.isEnabled();
   boolean ready=panel.local!=null?panel.local.ready:panel.phoneReady;
   boolean animate=recording&&ready&&visible&&android.animation.ValueAnimator.areAnimatorsEnabled();
   if(recording&&!ready){
    ink.setColor(0xffffc65a);
    canvas.drawCircle(24,24,6,ink);
   }else if(panel.busy&&!recording){
    ink.setColor(0xff91d6ff);
    for(int x=18;x<=30;x+=6)canvas.drawCircle(x,24,2,ink);
   }else{
    ink.setStrokeCap(Paint.Cap.ROUND);
    ink.setStrokeWidth(2.7f);
    long time=SystemClock.uptimeMillis();
    for(int i=0;i<waveformHeights.length;i++){
     float x=24+(i-2.5f)*4.6f;
     float height=animate?6.5f+4.5f*(float)Math.sin(time*.009+i*1.35):waveformHeights[i]/29.5f;
     ink.setColor(recording?(i%2==0?0xffff687d:0xffff996e):waveformColors[i]);
     canvas.drawLine(x,24-height,x,24+height,ink);
    }
   }
   canvas.restoreToCount(saved);
   if(animate)postInvalidateDelayed(40);
  }
  public boolean onTouchEvent(MotionEvent e){
   float dx=e.getRawX()-x,dy=e.getRawY()-y;
   switch(e.getActionMasked()){
    case MotionEvent.ACTION_DOWN:
     x=e.getRawX();y=e.getRawY();right=params.x;bottom=params.y;
     touch.down(panel.prefs.getBoolean("lockBubble",false),slop,getWidth());
     handler.postDelayed(hold,ViewConfiguration.getLongPressTimeout());break;
    case MotionEvent.ACTION_MOVE:
     if(Math.hypot(dx,dy)>slop)handler.removeCallbacks(hold);
     if(!touch.move(Math.hypot(dx,dy)))break;
     closeLanguages();
     Point area=available();

     params.x=Math.max(0,Math.min(area.x-getWidth(),right-Math.round(dx)));
     params.y=Math.max(0,Math.min(area.y-getHeight(),bottom-Math.round(dy)));
     wm.updateViewLayout(panel,params);break;
    case MotionEvent.ACTION_UP:
     handler.removeCallbacks(hold);
     if(touch.dragged())position.edit().remove("anchor").putInt("x",params.x).putInt("screenY",params.y).apply();
     if(touch.tap(Math.hypot(dx,dy)))performClick();
     break;
    case MotionEvent.ACTION_CANCEL:
    case MotionEvent.ACTION_POINTER_DOWN:
     handler.removeCallbacks(hold);
     touch.cancel();params.x=right;params.y=bottom;wm.updateViewLayout(panel,params);break;
   }
   return true;
  }
 }
 void closeLanguages(){
  PopupWindow popup=languages;
  if(popup!=null)popup.dismiss();
 }
 void showLanguages(){
  if(!visible||!orb.isAttachedToWindow())return;
  if(languages!=null){closeLanguages();return;}
  Ui.Palette colors=Ui.colors(this);
  RadioGroup options=new RadioGroup(this);
  options.setOrientation(LinearLayout.VERTICAL);
  int padding=panel.dp(10);
  options.setPadding(padding,padding,padding,padding);
  TextView title=new TextView(this);
  title.setText(panel.busy?"Next recording":"Dictation language");
  title.setTextSize(15);title.setTextColor(colors.muted);
  title.setPadding(padding,0,padding,padding);
  Ui.heading(title);
  options.addView(title);
  for(LanguageMode mode:LanguageMode.values()){
   RadioButton choice=new RadioButton(this);
   choice.setId(mode.ordinal()+1);
   choice.setText(mode.label);choice.setTextColor(colors.title);
   choice.setButtonTintList(android.content.res.ColorStateList.valueOf(colors.accent));
   choice.setMinHeight(panel.dp(48));
   choice.setOnClickListener(v->selectLanguage(mode));
   options.addView(choice,-1,-2);
  }
  options.check(panel.languageMode().ordinal()+1);
  ScrollView menu=new ScrollView(this);
  menu.addView(options);
  Rect visibleFrame=new Rect();
  orb.getWindowVisibleDisplayFrame(visibleFrame);
  WindowInsets insets=orb.getRootWindowInsets();
  if(Build.VERSION.SDK_INT>=30&&insets!=null&&insets.isVisible(WindowInsets.Type.ime())){
   int bottom=wm.getCurrentWindowMetrics().getBounds().bottom-
      insets.getInsets(WindowInsets.Type.ime()).bottom;
   visibleFrame.bottom=Math.min(visibleFrame.bottom,bottom);
  }
  int width=Math.min(panel.dp(270),visibleFrame.width()-padding*2);
  if(width<panel.dp(160)||visibleFrame.height()<panel.dp(96))return;
  options.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                  View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
  int[] location=new int[2];orb.getLocationOnScreen(location);
  int height=Math.min(options.getMeasuredHeight(),visibleFrame.height()-padding*2);
  int x=Math.max(visibleFrame.left+padding,Math.min(location[0]+orb.getWidth()-width,
        visibleFrame.right-width-padding));
  int below=location[1]+orb.getHeight()+padding;
  int above=location[1]-height-padding;
  int y=below+height<=visibleFrame.bottom-padding?below:above;
  y=Math.max(visibleFrame.top+padding,Math.min(y,visibleFrame.bottom-height-padding));
  PopupWindow popup=new PopupWindow(menu,width,height,false);
  popup.setBackgroundDrawable(Ui.surface(this,colors.card,18));
  popup.setOutsideTouchable(true);
  popup.setIsLaidOutInScreen(true);
  popup.setIsClippedToScreen(true);
  popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
  popup.setElevation(panel.dp(8));
  popup.setOnDismissListener(()->{languages=null;orb.sync();orb.invalidate();});
  try{
   popup.showAtLocation(orb,Gravity.TOP|Gravity.LEFT,x,y);
   languages=popup;orb.invalidate();
  }catch(WindowManager.BadTokenException ignored){
   // The keyboard may close between the long press and window creation.
  }
 }
 void selectLanguage(LanguageMode mode){
  panel.setLanguage(mode);
  closeLanguages();
  Toast.makeText(this,panel.busy?"Next recording · "+mode.label:mode.label,Toast.LENGTH_SHORT).show();
 }
 public IBinder onBind(Intent intent){return null;}
 public int onStartCommand(Intent intent,int startFlags,int id){
  if(intent==null||"stop".equals(intent.getAction())||!Settings.canDrawOverlays(this)){
   stopSelf();return START_NOT_STICKY;
  }
  if(running)return START_NOT_STICKY;
  getSystemService(NotificationManager.class).createNotificationChannel(
   new NotificationChannel("bubble","Bolo bubble",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Bubble.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
  try{
   startForeground(23,new Notification.Builder(this,"bubble").setSmallIcon(getApplicationInfo().icon)
    .setContentTitle(getApplicationInfo().loadLabel(getPackageManager())).setContentText("Keyboard bubble enabled").setContentIntent(open)
    .addAction(0,"Turn off",stop).setOngoing(true).build());
   wm=getSystemService(WindowManager.class);
   panel=new Panel(this,text->{
    boolean inserted=CursorService.insert(target,text);
    target=null;
    if(inserted)return true;
    if(directAttempt){
     Panel.bubbleDraft=text;
     Toast.makeText(this,"Field changed · Open Bolo to recover your draft",Toast.LENGTH_LONG).show();
     return true;
    }
    ClipData data=ClipData.newPlainText("Bolo",text);
    PersistableBundle extras=new PersistableBundle();
    extras.putBoolean("android.content.extra.IS_SENSITIVE",true);
    data.getDescription().setExtras(extras);
    getSystemService(ClipboardManager.class).setPrimaryClip(data);
    Toast.makeText(this,"Copied · Tap Paste",Toast.LENGTH_SHORT).show();
    return true;
   }){
    void error(int code){super.error(code);Toast.makeText(c,label.getText(),Toast.LENGTH_SHORT).show();}
    void finishText(){boolean empty=session.current().trim().isEmpty();super.finishText();
     if(empty)Toast.makeText(c,label.getText(),Toast.LENGTH_SHORT).show();}
   };
   Button mic=panel.mic;
   ((ViewGroup)mic.getParent()).removeView(mic);
   panel.removeAllViews();panel.setPadding(0,0,0,0);panel.setBackgroundColor(0);
   orb=new Orb();
   panel.addView(orb,new LinearLayout.LayoutParams(-1,-1));
   int side=bubbleSize();
   position=getSharedPreferences("pulsePosition",0);
   int flags=FLAG_NOT_FOCUSABLE|FLAG_NOT_TOUCH_MODAL|FLAG_NOT_TOUCHABLE;
   params=new WindowManager.LayoutParams(side,side,TYPE_APPLICATION_OVERLAY,flags,PixelFormat.TRANSLUCENT);
   params.setTitle("BoloMic");params.gravity=Gravity.BOTTOM|Gravity.RIGHT;
   params.alpha=0;
   params.softInputMode=SOFT_INPUT_ADJUST_NOTHING;
   if(Build.VERSION.SDK_INT>=30)params.setFitInsetsTypes(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   wm.addView(panel,params);running=true;instance=this;check();
  }catch(RuntimeException e){Toast.makeText(this,"Bubble unavailable",Toast.LENGTH_SHORT).show();stopSelf();}
  return START_NOT_STICKY;
 }
 void check(){
  if(!running)return;
  if(!Settings.canDrawOverlays(this)){stopSelf();return;}
  WindowInsets in=panel.getRootWindowInsets();
  boolean show=false;
  if(in!=null && getSystemService(PowerManager.class).isInteractive()
    && !getSystemService(KeyguardManager.class).isKeyguardLocked()){
   if(Build.VERSION.SDK_INT>=30)show=in.isVisible(WindowInsets.Type.ime());
   Rect frame=new Rect();panel.getWindowVisibleDisplayFrame(frame);
   Point screen=new Point();wm.getDefaultDisplay().getRealSize(screen);
   show|=frame.height()>0 && screen.y-frame.bottom>panel.dp(130);
   if(Build.VERSION.SDK_INT>=30)show|=wm.getCurrentWindowMetrics().getWindowInsets().isVisible(WindowInsets.Type.ime());
  }
  if(show!=visible){
   visible=show;
   if(show){
    params.flags&=~FLAG_NOT_TOUCHABLE;params.alpha=1;
   }
   else{
    params.flags|=FLAG_NOT_TOUCHABLE;params.alpha=0;target=null;orb.touch.cancel();
    handler.removeCallbacks(orb.hold);closeLanguages();
    if(panel.mic.isEnabled())panel.reset();
   }
   try{if(show)place();else wm.updateViewLayout(panel,params);}catch(RuntimeException e){stopSelf();return;}
  }
  orb.sync();
  handler.postDelayed(this::check,250);
 }
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){
  int[] pos=new int[2];orb.getLocationOnScreen(pos);out.println("BoloMic visible="+visible+" center="+(pos[0]+orb.getWidth()/2)+","+(pos[1]+orb.getHeight()/2)+" busy="+panel.busy);
 }
 public void onDestroy(){
  running=false;handler.removeCallbacksAndMessages(null);closeLanguages();
  instance=null;
  if(panel!=null){panel.reset();if(panel.getParent()!=null)wm.removeViewImmediate(panel);}
  super.onDestroy();
 }
}


