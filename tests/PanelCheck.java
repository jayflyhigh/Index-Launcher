package com.jayflyhigh.indexlauncher;
class PanelCheck {
 public static void main(String[] args){
  int hash=GridSpec.HASH;
  for(String name:new String[]{"1Password","+1 555","@home","#work","🎉 Party","½ Price"}){
   assert PanelState.initial(name,name)==hash;
  }
  assert PanelState.initial("Émile","emile")==4;
  assert PanelState.initial("東京","東京")!=hash;
  assert PanelState.initial("{Test","{test")==hash;
  assert !PanelState.matches(hash,hash,false,false);
  assert PanelState.matches(hash,hash,true,false);
  assert PanelState.matches(hash,hash,false,true);
  assert !PanelState.matches(hash,0,false,true);
  assert !PanelState.matches(0,0,false,false);
  assert PanelState.matches(0,0,true,false);
  assert PanelState.tapLetter(hash,hash)==-1;
  int room=PanelState.resizeRoom(760,280,24,6,152);
  assert room==298;
  assert room-PanelState.resizeRoom(760,280,24,42,152)==36;
  assert PanelState.drag(.5f,0,room,room,false)==0;
  assert PanelState.resizeRoom(400,280,24,6,152)==0;
  assert PanelState.coverScale(1000,2000,500,600)==.5f;
  assert PanelState.coverScale(1000,2000,500,900)==.5f;
  assert PanelState.coverScale(2000,1000,500,750)==.75f;
  for(boolean top:new boolean[]{true,false}){
   int direction=top?1:-1;
   assert PanelState.drag(0,.25f,direction*100,400,top)==.25f;
   assert PanelState.drag(.5f,.25f,direction*900,400,top)==.75f;
   assert PanelState.drag(.5f,.25f,-direction*900,400,top)==0;
   assert PanelState.drag(.5f,.25f,100,0,top)==.5f;
  }
  for(int letter=0;letter<=hash;letter++){
   assert PanelState.tapLetter(-1,letter)==letter;
   assert PanelState.tapLetter(letter,letter)==-1;
   for(int other=0;other<=hash;other++)if(other!=letter)assert PanelState.tapLetter(letter,other)==other;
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
