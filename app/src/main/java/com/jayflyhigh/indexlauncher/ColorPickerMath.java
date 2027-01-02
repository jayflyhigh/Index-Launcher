package com.jayflyhigh.indexlauncher;
import java.util.Locale;

/** Coordinate mapping and descriptive names for an exact sampled RGB color. */
final class ColorPickerMath {
 private ColorPickerMath(){}
 static boolean showReset(LauncherTheme theme,WallpaperPalette palette){return theme==LauncherTheme.DEFAULT&&palette!=null&&palette.enabled();}
 static int coordinate(float position,float start,float span,int pixels){
  if(pixels<=1||span<=0)return 0;
  return Math.max(0,Math.min(pixels-1,(int)Math.floor((position-start)/span*pixels)));
 }
 // Relative movement turns the whole preview into a trackpad. Clamping each
 // step (rather than the final offset) lets a drag reverse immediately at an edge.
 static final class Drag {
  float x,y,lastX,lastY;
  boolean dragging;
  void begin(float pickerX,float pickerY,float touchX,float touchY){
   x=pickerX;y=pickerY;lastX=touchX;lastY=touchY;dragging=false;
  }
  boolean move(float touchX,float touchY,float slop,int width,int height){
   float dx=touchX-lastX,dy=touchY-lastY;
   if(!dragging&&Math.hypot(dx,dy)<=slop)return false;
   dragging=true;
   x=Math.max(0,Math.min(Math.max(0,width-1),x+dx));
   y=Math.max(0,Math.min(Math.max(0,height-1),y+dy));
   lastX=touchX;lastY=touchY;
   return true;
  }
 }
 static String hex(int c){return String.format(Locale.ROOT,"#%06X",c&0xffffff);}
 static String name(int c){
  float r=(c>>16&255)/255f,g=(c>>8&255)/255f,b=(c&255)/255f;
  float max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b)),delta=max-min,light=(max+min)/2;
  if(max<.075f)return "Black";
  if(min>.94f)return "White";
  float saturation=delta==0?0:delta/(1-Math.abs(2*light-1));
  if(delta<.075f||saturation<.12f){
   if(light>.81f)return "Light Gray";
   if(light<.22f)return "Dark Gray";
   return "Gray";
  }
  float hue=60*(max==r?((g-b)/delta+6)%6:max==g?(b-r)/delta+2:(r-g)/delta+4);
  String base=hue<15||hue>=345?"Red":hue<43?"Orange":hue<67?"Yellow":hue<90?"Lime":
   hue<155?"Green":hue<185?"Teal":hue<210?"Cyan":hue<250?"Blue":hue<280?"Violet":hue<315?"Purple":"Pink";
  if(base.equals("Red")&&light>.63f)return saturation>.65f?"Pink":"Rose";
  if(base.equals("Orange")&&light<.42f)return "Brown";
  if(base.equals("Yellow")&&light<.40f)return "Olive";
  if(light<.19f)return "Deep "+base;
  if(light<.36f)return "Dark "+base;
  if(light>.76f)return "Light "+base;
  if(saturation<.40f)return "Muted "+base;
  if(base.equals("Blue")&&hue>=222&&hue<243&&saturation>.7f)return "Royal Blue";
  return base;
 }
 static WallpaperPalette palette(int c){return new WallpaperPalette(WallpaperPalette.MANUAL,1,0,100,0,new int[]{c|0xff000000});}
}
