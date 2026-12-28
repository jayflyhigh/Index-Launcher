package com.jayflyhigh.indexlauncher;
final class BatteryLevel {
 static int percent(int level,int scale){
  if(level<0 || scale<=0)return -1;
  return Math.min(100,Math.round(100f*level/scale));
 }
}
