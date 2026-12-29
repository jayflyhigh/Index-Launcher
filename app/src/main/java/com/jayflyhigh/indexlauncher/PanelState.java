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
 static AppTap appTap(boolean edit,String current,String tapped){
  if(current!=null)return current.equals(tapped)?AppTap.DISMISS:AppTap.SELECT;
  return edit?AppTap.STAR:AppTap.LAUNCH;
 }
 static int tapLetter(int current,int tapped){return current==tapped?-1:tapped;}
 static boolean header(boolean search,boolean edit,boolean need,int letter,boolean used){
  return search || edit || need || (letter<0 && !used);
 }
}
