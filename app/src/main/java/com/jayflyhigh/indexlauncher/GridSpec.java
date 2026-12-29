package com.jayflyhigh.indexlauncher;

final class GridSpec {
 static final int APPS=26, SEARCH=27, CONTACTS=28, COUNT=29;
 // Only the physical position changes. Favorites use stable A-Z IDs.
 private static final String ORDER="QWERTYUIOPASDFGHJKLZXCVBNM";
 static int idAt(int index){return index<26?ORDER.charAt(index)-'A':index;}
 final int size,gap,left,height,keyHeight,shortcutHeight;
 private final int pitch,span,side;
 GridSpec(int width,int available,int desiredGap,int maxSize){
  gap=Math.max(0,Math.min(desiredGap,Math.min(width/20,available/10)));
  int room=Math.max(0,available-3*gap);
  size=Math.max(0,Math.min(maxSize,Math.min((width-9*gap)/10,room/3)));
  keyHeight=Math.min(room/4,Math.min(maxSize,(size*4+1)/3));
  shortcutHeight=Math.min(room-3*keyHeight,Math.min(maxSize,Math.round(keyHeight*1.16f)));
  height=3*(keyHeight+gap)+shortcutHeight;
  pitch=size+gap;
  span=10*pitch-gap;
  left=(width-span)/2;
  side=size+pitch/2;
 }
 int x(int i){
  if(i<10)return left+i*pitch;
  if(i<19)return left+pitch/2+(i-10)*pitch;
  if(i<26)return left+3*pitch/2+(i-19)*pitch;
  if(i==APPS)return left;
  if(i==SEARCH)return left+side+gap;
  return left+span-side;
 }
 int width(int i){return i<26?size:i==SEARCH?span-2*(side+gap):side;}
 int y(int i){return (i<10?0:i<19?1:i<26?2:3)*(keyHeight+gap);}
 int heightAt(int i){return i<26?keyHeight:shortcutHeight;}
}
