package com.jayflyhigh.indexlauncher;
final class PanelState {
 static int tapLetter(int current,int tapped){return current==tapped?-1:tapped;}
 static boolean wallpaper(boolean image,boolean search,boolean edit,boolean empty){
  return image && !search && !edit && empty;
 }
 static boolean header(boolean search,boolean edit,boolean need,int letter,boolean used){
  return search || edit || need || (letter<0 && !used);
 }
}
