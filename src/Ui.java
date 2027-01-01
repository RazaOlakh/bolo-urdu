package app.bolo.urdumix;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

// Material-style roles shared by the framework widgets. No support library.
final class Ui {
 static final int BASE=0xff141320, CARD=0xff211e31, TONAL=0xff363149;
 static final int TITLE=0xfff5efff, MUTED=0xffd0c9df, ACCENT=0xffc7b5ff;
 static final int INK=0xff25144b, ERROR=0xffffb4ab, RING=0xff8cebd9;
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
  int h=dp(c,48);
  b.setMinHeight(h);b.setMinimumHeight(h);b.setMinWidth(h);b.setMinimumWidth(h);
  b.setSingleLine(false);b.setAllCaps(false);b.setEllipsize(null);
  b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  int[] disabled={-android.R.attr.state_enabled},focused={android.R.attr.state_focused};
  int[] normal={};
  b.setTextColor(new ColorStateList(new int[][]{disabled,normal},new int[]{0xffafa9be,filled?INK:TITLE}));
  int fill=filled?ACCENT:TONAL, radius=dp(c,filled?28:16);
  StateListDrawable shape=new StateListDrawable();
  shape.addState(disabled,Panel.bg(0xff302d3e,radius));
  GradientDrawable ring=Panel.bg(fill,radius);
  ring.setStroke(dp(c,3),filled?0xff513987:RING);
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
  scroll.setBackgroundColor(BASE);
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
