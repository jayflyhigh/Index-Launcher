package com.jayflyhigh.indexlauncher;

final class GridSpec {
 static final int HASH=26, SEARCH=27, TOGGLE=28, COUNT=29;
 private static final int COLUMNS=7, SEARCH_ROW=28;
 // The final two grid keys are # and the mode toggle. Search spans the next row.
 static int idAt(int index){return index==27?TOGGLE:index==SEARCH_ROW?SEARCH:index;}
 static int nextMode(int mode){return mode==0?1:0;}
 final int size,gap,left,height,keyHeight,shortcutHeight;
 private final int span;
 GridSpec(int width,int available,int desiredGap,int maxSize){
  gap=Math.max(0,Math.min(desiredGap,Math.min(width/14,available/14)));
  size=Math.max(0,Math.min(maxSize,(width-6*gap)/COLUMNS));
  int room=Math.max(0,available-5*gap);
  keyHeight=Math.min(size,room/5);
  shortcutHeight=Math.min(room-4*keyHeight,Math.min(maxSize,Math.round(size*1.06f)));
  height=4*keyHeight+5*gap+shortcutHeight;
  span=COLUMNS*size+6*gap;
  left=(width-span)/2;
 }
 int padHeight(boolean expanded){return expanded?height:shortcutHeight;}
 int x(int i){return left+i%COLUMNS*(size+gap);}
 int width(int i){return i==SEARCH_ROW?span:size;}
 int y(int i){return i==SEARCH_ROW?height-shortcutHeight:i/COLUMNS*(keyHeight+gap);}
 int heightAt(int i){return i==SEARCH_ROW?shortcutHeight:keyHeight;}
}
