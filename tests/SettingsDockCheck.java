package com.jayflyhigh.indexlauncher;
public final class SettingsDockCheck {
 public static void main(String[] args){
  assert SettingsDock.height(640,150,62,0,0,590,0)==0;
  assert SettingsDock.height(640,150,62,0,0,590,1)==428;
  assert SettingsDock.height(640,150,62,0,0,590,.5f)==214;
  assert SettingsDock.height(280,100,0,48,6,590,1)==126;
  assert SettingsDock.height(120,150,0,0,6,590,1)==0;
  assert SettingsDock.height(1200,150,62,0,0,590,1)==590;
  assert SettingsDock.height(640,150,62,0,0,590,2)==428;
  System.out.println("Settings dock checks passed");
 }
}
