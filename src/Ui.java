package app.bolo.urdumix;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

// Material-style roles shared by the framework widgets. No support library.
final class Ui {
 static final class Palette {
  final int base,card,nav,tonal,title,muted,accent,ink,selection,selected,wave,waveEnd,ready,divider,error;
  final boolean light;
  Palette(boolean light){
   this.light=light;
   base=light?0xfffaf8ff:0xff100c19; card=light?0xffffffff:0xff241c33;
   nav=light?0xfff3effa:0xff1d162b; tonal=light?0xffeee8fa:0xff392d4b;
   title=light?0xff21192f:0xfff6f3fc; muted=light?0xff5f556f:0xffc0b6d1;
   accent=light?0xff6940b4:0xffc5a5ff; ink=light?0xffffffff:0xff241238;
   selection=light?0xffe5d8fc:accent; selected=light?0xff542491:ink;
   wave=light?0xff6940b4:0xff9360e8; waveEnd=light?0xffad7aea:0xffd3a7ff;
   ready=light?0xff11694d:0xff74debd; divider=light?0xffded6ea:0xff514460;
   error=light?0xffa12c32:0xffffb4ab;
  }
 }
 private static final Palette DARK=new Palette(false), LIGHT=new Palette(true);
 static Palette colors(Context c){
  return c.getSharedPreferences("words",0).getBoolean("lightAppearance",false)?LIGHT:DARK;
 }
 static void theme(android.app.Activity activity){
  int id=activity.getResources().getIdentifier(colors(activity).light?"BoloLight":"BoloDark","style",activity.getPackageName());
  if(id!=0)activity.setTheme(id);
 }
 static GradientDrawable surface(Context c,int fill,int radius){
  GradientDrawable shape=Panel.bg(fill,dp(c,radius));
  if(colors(c).light)shape.setStroke(dp(c,1),colors(c).divider);
  return shape;
 }
 static Drawable actionBackground(Context c,int color,int radius){
  StateListDrawable shape=new StateListDrawable();
  GradientDrawable border=Panel.bg(color,dp(c,radius));
  Palette palette=colors(c);
  border.setStroke(dp(c,2),color==palette.accent?palette.ink:palette.accent);
  shape.addState(new int[]{android.R.attr.state_focused},border);
  shape.addState(new int[]{},Panel.bg(color,dp(c,radius)));
  return new RippleDrawable(ColorStateList.valueOf(colors(c).light?0x226940b4:0x33c5a5ff),shape,null);
 }
 static int dp(Context c,int n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static void live(TextView t){
  t.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
 }
 static void heading(TextView t){
  t.setAccessibilityHeading(true);
  t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
 }
 static void style(Button b,boolean filled){
  Context c=b.getContext();
  Palette p=colors(c);
  int h=dp(c,48);
  b.setMinHeight(h);b.setMinimumHeight(h);b.setMinWidth(h);b.setMinimumWidth(h);
  b.setSingleLine(false);b.setAllCaps(false);b.setEllipsize(null);
  b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  int[] disabled={-android.R.attr.state_enabled},focused={android.R.attr.state_focused};
  int[] normal={};
  b.setTextColor(new ColorStateList(new int[][]{disabled,normal},new int[]{p.muted,filled?p.ink:p.title}));
  int fill=filled?p.accent:p.tonal, radius=dp(c,filled?28:16);
  StateListDrawable shape=new StateListDrawable();
  shape.addState(disabled,Panel.bg(p.card,radius));
  GradientDrawable ring=Panel.bg(fill,radius);
  ring.setStroke(dp(c,3),filled?p.ink:p.accent);
  shape.addState(focused,ring);shape.addState(normal,Panel.bg(fill,radius));
  b.setBackground(new RippleDrawable(ColorStateList.valueOf(filled?0x3025144b:0x28ffffff),shape,null));
  b.setStateListAnimator(null);
  b.setPadding(dp(c,10),dp(c,10),dp(c,10),dp(c,10));
 }
 // Equal columns when labels fit. Preserve reading order when stacking.
 static final class Actions extends LinearLayout {
  Actions(Context c){super(c);setGravity(Gravity.CENTER);}
  protected void onMeasure(int width,int height){
   int count=0,required=0;
   for(int i=0;i<getChildCount();i++){
    TextView b=(TextView)getChildAt(i);
    if(b.getVisibility()==GONE)continue;
    count++;
    int size=(int)Math.ceil(android.text.Layout.getDesiredWidth(b.getText(),b.getPaint()));
    required=Math.max(required,Math.max(b.getMinimumWidth(),size+b.getCompoundPaddingLeft()+b.getCompoundPaddingRight())+dp(getContext(),8));
   }
   boolean stack=LayoutRules.stack(MeasureSpec.getSize(width)-getPaddingLeft()-getPaddingRight(),required,count);
   int direction=stack?VERTICAL:HORIZONTAL;
   if(direction!=getOrientation()){
    setOrientation(direction);
    for(int i=0;i<getChildCount();i++){
     LayoutParams lp=(LayoutParams)getChildAt(i).getLayoutParams();
     lp.width=stack?LayoutParams.MATCH_PARENT:0;lp.weight=stack?0:1;
    }
   }
   super.onMeasure(width,height);
  }
 }
 static ScrollView page(Panel panel){
  Context c=panel.getContext();
  ScrollView scroll=new ScrollView(c);
  scroll.setBackgroundColor(colors(c).base);
  scroll.setOnApplyWindowInsetsListener((v,i)->{
   v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
   return i;
  });
  LinearLayout body=new LinearLayout(c){
   protected void onMeasure(int width,int height){
    int w=MeasureSpec.getSize(width);
    int gutter=LayoutRules.gutter(w,getResources().getDisplayMetrics().density);
    setPadding(gutter,dp(c,12),gutter,dp(c,28));
    super.onMeasure(width,height);
   }
  };
  body.setOrientation(LinearLayout.VERTICAL);body.addView(panel,-1,-2);scroll.addView(body);
  return scroll;
 }
 static void fitDialog(android.app.AlertDialog dialog,Context c){
  dialog.getWindow().setLayout(Math.min(c.getResources().getDisplayMetrics().widthPixels,dp(c,680)),-1);
 }
 static ScrollView scroll(View v){
  ScrollView s=new ScrollView(v.getContext());s.addView(v);return s;
 }
 static void bind(TextView label,EditText field){
  field.setId(View.generateViewId());label.setLabelFor(field.getId());
  field.setMinHeight(dp(field.getContext(),48));
 }
}
