package com.jayflyhigh.indexlauncher;
final class BatteryLevel {
 // The first battery broadcast after each start is a snapshot, not a plug event.
 static final class Connection {
  private boolean known,connected;
  void reset(){known=false;}
  boolean update(boolean plugged){
   boolean newlyConnected=known&&!connected&&plugged;
   known=true;
   connected=plugged;
   return newlyConnected;
  }
 }
 static int percent(int level,int scale){
  if(level<0 || scale<=0)return -1;
  return Math.min(100,Math.round(100f*level/scale));
 }
}
