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
 android.view.inputmethod.EditorInfo target;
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
  Orb(){
   super(Bubble.this);
   slop=ViewConfiguration.get(getContext()).getScaledTouchSlop();
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
   setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
   setContentDescription("Start dictation");
   setOnClickListener(v->{
    if(!visible||!panel.mic.isEnabled())return;
    if(!panel.busy){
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
   if(!title.equals(getContentDescription())){setContentDescription(title);invalidate();}
  }
  final LinearGradient rim=new LinearGradient(16,7,32,41,0xff41f9ff,0xff622ff7,Shader.TileMode.CLAMP);
  final int[] colors={0xff39ecfa,0xff54e2ff,0xff70c1ff,0xff92a2ff,0xffad86ff,0xffbf78ff};
  final int[] heights={80,188,304,144,230,105};
  protected void onDraw(Canvas c){
   c.scale(getWidth()/48f,getHeight()/48f);
   c.scale(.95f,.95f,24,24);
   ink.setStyle(Paint.Style.FILL);ink.setShader(rim);
   c.drawCircle(24,24,20,ink);
   ink.setShader(null);ink.setColor(0xff0e1325);
   c.drawCircle(24,24,18.3f,ink);
   boolean recording=panel.busy&&panel.mic.isEnabled();
   if(recording&&!(panel.local!=null?panel.local.ready:panel.phoneReady)){
    ink.setColor(0xffffc65a);c.drawCircle(24,24,6,ink);postInvalidateDelayed(30);return;
   }
   if(panel.busy&&!recording){
    ink.setColor(0xff91d6ff);
    for(int i=18;i<=30;i+=6)c.drawCircle(i,24,2,ink);
    return;
   }
   ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeWidth(2.7f);
   for(int i=0;i<6;i++){
    float x=24+(i-2.5f)*4.6f;
    float h=recording&&android.animation.ValueAnimator.areAnimatorsEnabled()?6.5f+4.5f*(float)Math.sin(SystemClock.uptimeMillis()*.009+i*1.35):heights[i]/29.5f;
    ink.setColor(recording?(i%2==0?0xffff687d:0xffff996e):colors[i]);
    c.drawLine(x,24-h,x,24+h,ink);
   }
   if(recording&&android.animation.ValueAnimator.areAnimatorsEnabled())postInvalidateDelayed(40);
  }
  public boolean onTouchEvent(MotionEvent e){
   float dx=e.getRawX()-x,dy=e.getRawY()-y;
   switch(e.getActionMasked()){
    case MotionEvent.ACTION_DOWN:
     x=e.getRawX();y=e.getRawY();right=params.x;bottom=params.y;
     touch.down(panel.prefs.getBoolean("lockBubble",false),slop,getWidth());break;
    case MotionEvent.ACTION_MOVE:
     if(!touch.move(Math.hypot(dx,dy)))break;
     Point area=available();

     params.x=Math.max(0,Math.min(area.x-getWidth(),right-Math.round(dx)));
     params.y=Math.max(0,Math.min(area.y-getHeight(),bottom-Math.round(dy)));
     wm.updateViewLayout(panel,params);break;
    case MotionEvent.ACTION_UP:
     if(touch.dragged())position.edit().remove("anchor").putInt("x",params.x).putInt("screenY",params.y).apply();
     if(touch.tap(Math.hypot(dx,dy)))performClick();
     break;
    case MotionEvent.ACTION_CANCEL:
    case MotionEvent.ACTION_POINTER_DOWN:
     touch.cancel();params.x=right;params.y=bottom;wm.updateViewLayout(panel,params);break;
   }
   return true;
  }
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
   else{params.flags|=FLAG_NOT_TOUCHABLE;params.alpha=0;target=null;orb.touch.cancel();panel.reset();}
   try{if(show)place();else wm.updateViewLayout(panel,params);}catch(RuntimeException e){stopSelf();return;}
  }
  orb.sync();
  handler.postDelayed(this::check,250);
 }
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){
  int[] pos=new int[2];orb.getLocationOnScreen(pos);out.println("BoloMic visible="+visible+" center="+(pos[0]+orb.getWidth()/2)+","+(pos[1]+orb.getHeight()/2)+" busy="+panel.busy);
 }
 public void onDestroy(){
  running=false;handler.removeCallbacksAndMessages(null);
  instance=null;
  if(panel!=null){panel.reset();if(panel.getParent()!=null)wm.removeViewImmediate(panel);}
  super.onDestroy();
 }
}


