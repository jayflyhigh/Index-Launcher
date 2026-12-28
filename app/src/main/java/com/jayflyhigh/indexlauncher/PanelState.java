package com.jayflyhigh.indexlauncher;
final class PanelState {
 static boolean wallpaper(boolean image,boolean search,boolean edit,boolean empty){
  return image && !search && !edit && empty;
 }
 static boolean header(boolean search,boolean edit,boolean need,int letter,boolean used){
  return search || edit || need || (letter<0 && !used);
 }
}
