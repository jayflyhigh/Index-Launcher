package com.jayflyhigh.indexlauncher;
class PanelCheck {
 public static void main(String[] args){
  String first="app:maps",second="app:music";
  assert PanelState.appTap(false,false,null,first)==PanelState.AppTap.LAUNCH;
  assert PanelState.appTap(true,false,null,first)==PanelState.AppTap.STAR;
  assert PanelState.canStar(true,false);
  assert !PanelState.canStar(false,false);
  assert !PanelState.canStar(true,true);
  for(boolean editing:new boolean[]{true,false}){
   assert PanelState.appTap(editing,editing,first,second)==PanelState.AppTap.SELECT;
   assert PanelState.appTap(editing,editing,second,first)==PanelState.AppTap.SELECT;
  }
  assert PanelState.appTap(false,false,second,new String(second))==PanelState.AppTap.DISMISS;
  assert PanelState.appTap(true,true,second,new String(second))==PanelState.AppTap.SELECT;
  // A removed or renamed shortcut target must not make the next tap change favorites.
  assert PanelState.appTap(true,true,null,first)==PanelState.AppTap.SELECT;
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
  assert PanelState.tapLetter(hash,hash,false)==-1;
  for(int letter=0;letter<=hash;letter++){
   for(int next=0;next<=hash;next++){
    int result=PanelState.tapLetter(letter,next,true);
    assert result==next;
    assert PanelState.matches(result,next,true,false);
   }
   assert PanelState.tapLetter(-1,letter,false)==letter;
   assert PanelState.tapLetter(letter,letter,false)==-1;
   for(int other=0;other<=hash;other++)if(other!=letter)assert PanelState.tapLetter(letter,other,false)==other;
   assert !PanelState.header(false,false,false,letter,true);
   assert !PanelState.header(false,false,false,letter,false);
   assert PanelState.header(false,false,true,letter,true);
   assert PanelState.header(true,false,false,letter,true);
   assert PanelState.header(false,true,false,letter,true);
  }
  assert PanelState.header(false,false,false,-1,false);
  assert !PanelState.header(false,false,false,-1,true);
  System.out.println("Panel checks passed");
 }
}
