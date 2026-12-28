package com.jayflyhigh.indexlauncher;
final class GridSpec {
 final int size,gap,left,height;
 GridSpec(int width,int available,int desiredGap,int maxSize){
  gap=Math.max(0,Math.min(desiredGap,Math.min(width/14,available/8)));
  size=Math.max(0,Math.min(maxSize,Math.min((width-6*gap)/7,(available-3*gap)/4)));
  height=size*4+gap*3;
  left=(width-7*size-6*gap)/2;
 }
 int x(int i){return left+i%7*(size+gap);}
 int y(int i){return i/7*(size+gap);}
}
