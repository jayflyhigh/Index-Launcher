package com.jayflyhigh.indexlauncher;
final class PanelState {
 static int initial(String name,String folded){
  if(name.isEmpty()||!Character.isLetter(name.codePointAt(0)))return GridSpec.HASH;
  if(folded.isEmpty())return -1;
  int key=folded.charAt(0)-'a';
  return key>=0&&key<26?key:-1;
 }
 static boolean matches(int key,int initial,boolean edit,boolean favorite){
  return key>=0&&key==initial&&(edit||favorite);
 }
 enum AppTap { LAUNCH, STAR, SELECT, DISMISS }
 static boolean canStar(boolean edit,boolean locked){return edit&&!locked;}
 static AppTap appTap(boolean edit,boolean locked,String current,String tapped){
  if(locked&&current==null)return AppTap.SELECT;
  if(current!=null)return current.equals(tapped)?AppTap.DISMISS:AppTap.SELECT;
  return edit?AppTap.STAR:AppTap.LAUNCH;
 }
 // A preview never advances the cycle. Only a completed tap can do that.
 static final class Choice {
  final int letter,mode;
  Choice(int letter,int mode){this.letter=letter;this.mode=letter<0?0:mode;}
  Choice preview(int key){return key==letter?this:new Choice(key,0);}
  Choice tap(int key,boolean editing){
   if(key!=letter)return preview(key);
   return new Choice(mode==1&&!editing?-1:key,GridSpec.nextMode(mode));
  }
 }
 static boolean switchOnTap(boolean searching,boolean alias,boolean moved,boolean selecting,long elapsed,int timeout){
  return searching&&!alias&&!moved&&!selecting&&elapsed<timeout;
 }
}
