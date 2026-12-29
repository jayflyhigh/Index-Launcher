package com.jayflyhigh.indexlauncher;

final class GridSpec {
 static final int HASH=26, COUNT=27, COLUMNS=9;
 static int nextMode(int mode){return mode==0?1:0;}
 final int gap,height,keyHeight;
 private final int width;
 GridSpec(int width,int available,int desiredGap,int maxSize){
  this.width=width;
  gap=Math.min(desiredGap,Math.min(width/18,available/5));
  int size=(width-8*gap)/COLUMNS;
  keyHeight=Math.min(Math.min(maxSize,Math.round(size*1.15f)),(available-2*gap)/3);
  height=3*keyHeight+2*gap;
 }
 // Distribute leftover pixels so the outside edges line up with the search bar.
 private int edge(int col){return col*(width+gap)/COLUMNS;}
 int x(int i){return edge(i%COLUMNS);}
 int width(int i){return edge(i%COLUMNS+1)-gap-x(i);}
 int y(int i){return i/COLUMNS*(keyHeight+gap);}
}
