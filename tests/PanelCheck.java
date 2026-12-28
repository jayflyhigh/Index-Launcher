package com.jayflyhigh.indexlauncher;
class PanelCheck {
 public static void main(String[] args){
  for(int letter=0;letter<26;letter++){
   assert !PanelState.header(false,false,false,letter,true);
   assert !PanelState.header(false,false,false,letter,false);
   assert PanelState.header(false,false,true,letter,true);
   assert PanelState.header(true,false,false,letter,true);
   assert PanelState.header(false,true,false,letter,true);
  }
  assert PanelState.header(false,false,false,-1,false);
  assert !PanelState.header(false,false,false,-1,true);
  assert PanelState.wallpaper(true,false,false,true);
  assert !PanelState.wallpaper(true,false,false,false);
  assert !PanelState.wallpaper(false,false,false,true);
  for(boolean empty:new boolean[]{false,true}){
   assert !PanelState.wallpaper(true,true,false,empty);
   assert !PanelState.wallpaper(true,false,true,empty);
  }
  System.out.println("Panel checks passed");
 }
}
