package com.jayflyhigh.indexlauncher;

/** Geometry for outlined palettes: measure the visible face, not the offset shadow. */
final class ThemeSpacing {
 private ThemeSpacing(){}
 static int face(int size,int shadow){return Math.max(0,size-shadow);}
 static int shortcutSize(int width,int height,int border,int shadow){
  return Math.max(0,face(Math.min(width,height),shadow)-2*border);
 }
 static float keyFont(int width,int height,int border,int shadow,float max){
  float w=Math.max(0,face(width,shadow)-2*border);
  float h=Math.max(0,face(height,shadow)-2*border);
  return Math.max(1,Math.min(max,Math.min(w*.58f,h*.49f)));
 }
 static float dotRadius(int width,int height,int border,int shadow){
  float w=face(width,shadow),h=face(height,shadow);
  return Math.max(0,Math.min(Math.min(w,h)*.052f,(h-2*border)/8f));
 }
 static float dotY(int height,int shadow,int border,float radius,boolean upper){
  float h=face(height,shadow);
  float inset=Math.min(h/2f,Math.max(h*.14f,border+radius+.5f));
  return upper?inset:h-inset;
 }
 static int settingsRowHeight(float fontScale){
  return Math.round(58*Math.min(1.35f,Math.max(1f,fontScale)));
 }
 static boolean stackBackupButtons(int screenDp,float fontScale){
  return screenDp<400||fontScale>1.2f;
 }
 static int pickerRowHeight(float fontScale){
  return Math.round(84*Math.max(1f,Math.min(1.6f,fontScale)));
 }
 static int pickerPreviewWidth(int dialogWidth,int preferred,int minimum){
  return Math.min(preferred,Math.max(minimum,dialogWidth/4));
 }
 static int pickerDialogHeight(int usableHeight,int margin,int fixedHeight,int rowsHeight){
  return Math.max(1,Math.min(Math.max(1,usableHeight-margin),fixedHeight+rowsHeight));
 }
 static int pickerScrollHeight(int screenHeight,int fixedHeight,int rowsHeight){
  return Math.max(1,Math.min(rowsHeight,Math.max(1,screenHeight-fixedHeight)));
 }
}
