package com.jayflyhigh.indexlauncher;

// Measure the full alphabet independently of how much of it is visible.
// Only the visible height and the gap above the search bar animate.
final class AlphabetDock {
 final GridSpec grid;
 final int gap,grip,visibleKeys,room;
 AlphabetDock(int width,int available,int fullGap,int gripHeight,
              int desiredKeyGap,int maxKeySize,int reserveLimit,
              boolean alphabet,float expansion){
  this(width,available,fullGap,gripHeight,desiredKeyGap,maxKeySize,reserveLimit,alphabet,expansion,false);
 }
 AlphabetDock(int width,int available,int fullGap,int gripHeight,
              int desiredKeyGap,int maxKeySize,int reserveLimit,
              boolean alphabet,float expansion,boolean qwerty){
  this(width,available,fullGap,gripHeight,desiredKeyGap,maxKeySize,reserveLimit,alphabet,expansion,qwerty,qwerty);
 }
 AlphabetDock(int width,int available,int fullGap,int gripHeight,
              int desiredKeyGap,int maxKeySize,int reserveLimit,
              boolean alphabet,float expansion,boolean qwerty,boolean largeKeys){
  this(width,available,fullGap,gripHeight,desiredKeyGap,maxKeySize,reserveLimit,alphabet,expansion,qwerty,largeKeys,null);
 }
 AlphabetDock(int width,int available,int fullGap,int gripHeight,
              int desiredKeyGap,int maxKeySize,int reserveLimit,
              boolean alphabet,float expansion,boolean qwerty,boolean largeKeys,GridSpec reference){
  float fraction=Math.max(0f,Math.min(1f,expansion));
  gap=alphabet?Math.round(fullGap*fraction):0;
  grip=alphabet?gripHeight:0;
  room=Math.max(0,available-gap-grip);
  int fullRoom=Math.max(0,available-grip-fullGap);
  int reserve=Math.min(reserveLimit,fullRoom/2);
  grid=reference==null?new GridSpec(width,fullRoom-reserve,desiredKeyGap,maxKeySize,qwerty,largeKeys):new GridSpec(width,fullRoom-reserve,desiredKeyGap,qwerty,reference);
  visibleKeys=alphabet?Math.round(grid.height*fraction):0;
 }
}
