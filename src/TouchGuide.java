package app.bolo.urdumix;

/** Touch decisions independent of Android so they can be regression tested. */
final class TouchGuide {
 private boolean tracking, dragging, fixed;
 private double limit;
 private long lastStart = -1;
 void down(boolean locked,int slop,int diameter){
  tracking=true;
  dragging=false;
  fixed=locked;
  limit=locked?Math.max(slop,diameter/2.0):slop;
 }
 boolean move(double distance){
  if(!tracking)return false;
  if(distance>limit){
   if(fixed)cancel();
   else dragging=true;
  }
  return dragging;
 }
 boolean hold(){
  if(!tracking||dragging)return false;
  cancel();
  return true;
 }
 boolean tap(double distance){
  boolean result=tracking&&!dragging&&distance<=limit;
  cancel();
  return result;
 }
 boolean dragged(){return tracking&&dragging;}
 void cancel(){tracking=false;dragging=false;}
 boolean accept(long now,boolean starting,boolean filter){
  if(starting){lastStart=now;return true;}
  return !filter||lastStart<0||now-lastStart>=450;
 }
 static int offset(int available,int slot){
  return Math.round(Math.max(0,available)*(2-slot)/2f);
 }
}
