package com.jayflyhigh.indexlauncher;

// Vertical gestures only change the dashboard. Taps still belong to the
// underlying controls unless the gesture started on empty dashboard space.
final class Pull {
 enum Action { NONE, OPEN, CLOSE }
 private float x,y;
 private boolean tracking,nearBar,opened,backgroundTap,dragged;
 private int direction;
 void reset(){tracking=false;}
 void start(float a,float b,boolean nearBar,boolean opened,boolean background){
  x=a;y=b;tracking=true;this.nearBar=nearBar;this.opened=opened;
  backgroundTap=opened&&background;direction=0;dragged=false;
 }
 boolean dragged(){return dragged;}
 Action move(float a,float b,int slop,int distance,boolean released){
  if(!tracking)return Action.NONE;
  float dx=Math.abs(a-x),dy=b-y;
  if(dx*dx+dy*dy>slop*slop){backgroundTap=false;dragged=true;}
  if(released){
   reset();
   if(backgroundTap)return Action.CLOSE;
  }
  if(dx>slop&&dx>Math.abs(dy)){reset();return Action.NONE;}
  if(direction==0&&Math.abs(dy)>slop)direction=dy<0?-1:1;
  if(direction*dy < -slop){reset();return Action.NONE;}
  if(nearBar)distance=Math.max(slop+1,distance/2);
  if(Math.abs(dy)<distance||Math.abs(dy)<=1.5f*dx)return Action.NONE;
  reset();
  if(opened)return dy<0?Action.CLOSE:Action.NONE;
  return dy>0?Action.OPEN:Action.NONE;
 }
}
