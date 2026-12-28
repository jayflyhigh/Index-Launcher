package com.jayflyhigh.indexlauncher;
final class Pull {
 private float x,y;
 private boolean tracking;
 void reset(){tracking=false;}
 void start(float a,float b){x=a;y=b;tracking=true;}
 boolean move(float a,float b,int slop,int distance){
  if(!tracking)return false;
  float dx=Math.abs(a-x),dy=b-y;
  if(dy < -slop || (dx>slop&&dx>Math.abs(dy))){reset();return false;}
  if(dy>=distance&&dy>1.5f*dx){reset();return true;}
  return false;
 }
}
