package app.bolo.urdumix;

// All inputs are measured pixels. Keep policy independent of Android Views.
final class LayoutRules {
 static boolean stack(int available,int widest,int count){
  return count>1 && widest>available/count;
 }
 static int gutter(int width,float density){
  int minimum=Math.round((width>=Math.round(600*density)?24:12)*density);
  return Math.max(minimum,(width-Math.round(680*density)+1)/2);
 }
}
