package com.jayflyhigh.indexlauncher;
final class BatteryLevel {
 // External power remains connected even if charging pauses or reaches 100%.
 static boolean isPlugged(int powerSource){return powerSource>0;}
 static int percent(int level,int scale){
  if(level<0 || scale<=0)return -1;
  return Math.min(100,Math.round(100f*level/scale));
 }
}
