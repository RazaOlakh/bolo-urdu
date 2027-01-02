package app.bolo.urdumix;

import android.graphics.*;
import android.graphics.drawable.Drawable;

// Rounded outline controls drawn at a shared 24-unit grid.
final class Glyph extends Drawable {
 private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final String name;
 private final int color;

 Glyph(String name,int color,int size){
  this.name=name;this.color=color;setBounds(0,0,size,size);
 }
 private void line(Canvas canvas,float... points){
  Path path=new Path();path.moveTo(points[0],points[1]);
  for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);
  canvas.drawPath(path,ink);
 }
 @Override public void draw(Canvas canvas){
  Rect bounds=getBounds();
  canvas.save();
  canvas.translate(bounds.left,bounds.top);
  canvas.scale(bounds.width()/24f,bounds.height()/24f);
  ink.setColor(color);ink.setStrokeWidth(1.7f);
  ink.setStyle(Paint.Style.STROKE);ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeJoin(Paint.Join.ROUND);
  switch(name){
   case "voice":
    float[] heights={3,6,9,6,3};
    for(int i=0;i<5;i++)line(canvas,4+i*4,12-heights[i],4+i*4,12+heights[i]);
    break;
   case "mic":
    ink.setStyle(Paint.Style.FILL);canvas.drawRoundRect(8,2,16,15,4,4,ink);
    ink.setStyle(Paint.Style.STROKE);canvas.drawArc(5,6,19,18,0,180,false,ink);
    line(canvas,12,18,12,22);break;
   case "stop":
    ink.setStyle(Paint.Style.FILL);canvas.drawRoundRect(5,5,19,19,2,2,ink);break;
   case "history":
    canvas.drawCircle(12,12,9,ink);line(canvas,12,6,12,12,16,14);break;
   case "book":
    canvas.drawRoundRect(3,3,21,21,2,2,ink);
    line(canvas,12,4,12,20);line(canvas,6,8,9,8);line(canvas,15,8,18,8);break;
   case "keyboard":
    canvas.drawRoundRect(2,5,22,19,3,3,ink);
    for(int y=9;y<=13;y+=4)for(int x=6;x<=18;x+=4)canvas.drawPoint(x,y,ink);
    line(canvas,8,16,16,16);break;
   case "document":
    line(canvas,5,3,15,3,19,7,19,21,5,21,5,3);
    line(canvas,14,3,14,8,19,8);line(canvas,8,12,16,12);line(canvas,8,16,16,16);break;
   case "copy":
    canvas.drawRoundRect(3,7,16,21,2,2,ink);
    line(canvas,8,3,18,3,21,6,21,16);break;
   case "clear":
    line(canvas,3,15,14,4,21,11,12,20,8,20,3,15);
    line(canvas,8,10,15,17);break;
   case "down":
    line(canvas,6,9,12,15,18,9);break;
   case "back":
    line(canvas,13,5,6,12,13,19);line(canvas,6,12,21,12);break;
   case "check":
    canvas.drawCircle(12,12,9,ink);line(canvas,7,12,10,15,17,9);break;
   case "settings":
    Path gear=new Path();
    for(int i=0;i<32;i++){
     double angle=Math.PI*i/16;
     float radius=(i%4==1||i%4==2)?10:8;
     float x=12+radius*(float)Math.sin(angle),y=12-radius*(float)Math.cos(angle);
     if(i==0)gear.moveTo(x,y);else gear.lineTo(x,y);
    }
    gear.close();canvas.drawPath(gear,ink);canvas.drawCircle(12,12,3,ink);break;
  }
  canvas.restore();
 }
 @Override public void setAlpha(int alpha){}
 @Override public void setColorFilter(ColorFilter filter){}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
