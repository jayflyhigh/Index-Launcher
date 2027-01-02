package com.jayflyhigh.indexlauncher;
final class BatteryLevel {
 // External power remains connected even if charging pauses or reaches 100%.
 static boolean isPlugged(int powerSource){return powerSource>0;}
 static String untilFull(boolean full,boolean charging,long millis){
  if(full)return "Full";
  if(!charging)return "Not charging";
  if(millis<=0)return "Charging";
  long minutes=1+(millis-1)/60000;
  long hours=minutes/60;
  if(hours==0)return minutes+"m to full";
  return hours+"h"+(minutes%60==0?"":" "+minutes%60+"m")+" to full";
 }
 static int percent(int level,int scale){
  if(level<0 || scale<=0)return -1;
  return Math.min(100,Math.round(100f*level/scale));
 }
}
