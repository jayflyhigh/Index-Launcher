package com.jayflyhigh.indexlauncher;

// The keyboard and search bar occupy a fixed bottom region. Results consume
// only the room left above it, and the shared panel grows from the bottom.
final class ResultsDock {
 static int capacity(int room,int keys,int clock,int actions,int padding,int settings,int notifications){
  return Math.max(0,room-keys-clock-actions-padding-settings-notifications);
 }
 static final class Motion {
  private static final long DURATION=150;
  private int target=-1;
  private float start;
  private long since;
  boolean running;
  private float value(long now){
   if(!running)return target;
   float t=Math.max(0f,Math.min(1f,(now-since)/(float)DURATION));
   if(t>=1f){running=false;return target;}
   float rest=1f-t;
   return start+(target-start)*(1f-rest*rest*rest);
  }
  int height(int desired,int available,long now,boolean animate){
   int cap=Math.max(0,available),next=Math.max(0,Math.min(cap,desired));
   if(target<0||!animate){
    target=next;start=next;running=false;
    return next;
   }
   float current=Math.max(0,Math.min(cap,value(now)));
   if(next!=target){
    start=current;target=next;since=now;running=Math.round(start)!=target;
   }
   return Math.max(0,Math.min(cap,Math.round(value(now))));
  }
 }
}
