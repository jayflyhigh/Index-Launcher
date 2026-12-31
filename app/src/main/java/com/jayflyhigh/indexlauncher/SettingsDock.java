package com.jayflyhigh.indexlauncher;

// Height available for settings without moving the existing bottom controls.
final class SettingsDock {
 private SettingsDock(){}
 static int height(int room,int keys,int clock,int actions,int topPadding,int cap,float expansion){
  int available=Math.max(0,room-keys-clock-actions-topPadding);
  return Math.round(Math.min(available,cap)*Math.max(0f,Math.min(1f,expansion)));
 }
}
