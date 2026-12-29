package com.jayflyhigh.indexlauncher;

final class GridSpec {
 // Physical order only. Store favorites and selections by the original A-Z IDs.
 private static final String ORDER="QWERTYUIOPASDFGHJKL@ZXCVBNM?";
 static int idAt(int index){
  char c=ORDER.charAt(index);
  return c=='@'?26:c=='?'?27:c-'A';
 }
 final int size,gap,left,height,keyHeight;
 private final int pitch,span;
 GridSpec(int width,int available,int desiredGap,int maxSize){
  gap=Math.max(0,Math.min(desiredGap,Math.min(width/20,available/8)));
  size=Math.max(0,Math.min(maxSize,Math.min((width-9*gap)/10,(available-2*gap)/3)));
  keyHeight=Math.min((available-2*gap)/3,Math.min(maxSize,(size*4+1)/3));
  height=keyHeight*3+gap*2;
  pitch=size+gap;
  span=10*pitch-gap;
  left=(width-span)/2;
 }
 int x(int i){
  if(i<10)return left+i*pitch;
  if(i<19)return left+pitch/2+(i-10)*pitch;
  if(i==19)return left;
  return left+pitch+pitch/2+(i-20)*pitch;
 }
 int width(int i){
  if(i==19)return size+pitch/2;
  if(i==27)return left+span-x(i);
  return size;
 }
 int y(int i){return (i<10?0:i<19?1:2)*(keyHeight+gap);}
}
