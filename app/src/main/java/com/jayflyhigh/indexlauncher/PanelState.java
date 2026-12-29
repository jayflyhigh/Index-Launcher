package com.jayflyhigh.indexlauncher;
final class PanelState {
 static int resizeRoom(int height,int keys,int clock,int gap,int minimum){
  return Math.max(0,height-keys-clock-gap-minimum);
 }
 static float coverScale(int w,int h,int frameW,int frameH){
  return Math.max((float)frameW/w,(float)frameH/h);
 }
 static float drag(float start,float opposite,float dy,int room,boolean top){
  if(room<=0)return start;
  return Math.max(0f,Math.min(1f-opposite,start+(top?dy:-dy)/room));
 }
 static int initial(String name,String folded){
  if(name.isEmpty()||!Character.isLetter(name.codePointAt(0)))return GridSpec.HASH;
  if(folded.isEmpty())return -1;
  int key=folded.charAt(0)-'a';
  return key>=0&&key<26?key:-1;
 }
 static boolean matches(int key,int initial,boolean edit,boolean favorite){
  return key>=0&&key==initial&&(key==GridSpec.HASH||edit||favorite);
 }
 static int tapLetter(int current,int tapped){return current==tapped?-1:tapped;}
 static boolean wallpaper(boolean image,boolean search,boolean edit,boolean empty){
  return image && !search && !edit && empty;
 }
 static boolean header(boolean search,boolean edit,boolean need,int letter,boolean used){
  return search || edit || need || (letter<0 && !used);
 }
}
