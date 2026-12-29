package com.jayflyhigh.indexlauncher;
final class Pull {
 enum Action { NONE, SHOW, HIDE, SHADE }
 private float x,y;
 private boolean tracking,expanded,onPad;
 private int direction;
 void reset(){tracking=false;}
 void start(float a,float b,boolean visible,boolean pad){
  x=a;y=b;tracking=true;expanded=visible;onPad=pad;direction=0;
 }
 Action move(float a,float b,int slop,int distance){
  if(!tracking)return Action.NONE;
  float dx=Math.abs(a-x),dy=b-y;
  if(dx>slop&&dx>Math.abs(dy)){reset();return Action.NONE;}
  if(direction==0&&Math.abs(dy)>slop)direction=dy<0?-1:1;
  if(direction*dy < -slop){reset();return Action.NONE;}
  if(Math.abs(dy)<distance||Math.abs(dy)<=1.5f*dx)return Action.NONE;
  reset();
  if(dy<0)return expanded?Action.NONE:Action.SHOW;
  return expanded&&onPad?Action.HIDE:Action.SHADE;
 }
}
