package com.jayflyhigh.indexlauncher;
final class Pull {
 enum Action { NONE, SHADE }
 private float x,y;
 private boolean tracking;
 private int direction;
 void reset(){tracking=false;}
 void start(float a,float b,boolean pad){
  x=a;y=b;tracking=!pad;direction=0;
 }
 Action move(float a,float b,int slop,int distance){
  if(!tracking)return Action.NONE;
  float dx=Math.abs(a-x),dy=b-y;
  if(dx>slop&&dx>Math.abs(dy)){reset();return Action.NONE;}
  if(direction==0&&Math.abs(dy)>slop)direction=dy<0?-1:1;
  if(direction*dy < -slop){reset();return Action.NONE;}
  if(Math.abs(dy)<distance||Math.abs(dy)<=1.5f*dx)return Action.NONE;
  reset();
  return dy>0?Action.SHADE:Action.NONE;
 }
}
