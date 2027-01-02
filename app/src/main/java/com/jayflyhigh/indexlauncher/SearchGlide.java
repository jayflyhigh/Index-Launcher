package com.jayflyhigh.indexlauncher;

/** Direct glide spelling. Each new key center adds its character once. */
final class SearchGlide {
 private int first=-1,last=-1;
 private boolean gliding,held,symbols;
 boolean active(){return first>=0;}
 boolean gliding(){return gliding;}
 boolean held(){return held;}
 int first(){return first;}
 int last(){return last;}
 void start(int key,boolean symbols){
  cancel();first=last=key;this.symbols=symbols;
 }
 void hold(){held=true;}
 boolean visit(int key){
  if(!active()||held||key<0||key==last)return false;
  gliding=true;last=key;return true;
 }
 String move(int key){
  boolean started=gliding;
  if(!visit(key))return "";
  String prefix=started?"":SearchPad.input(first,symbols,false);
  return prefix+SearchPad.input(key,symbols,false);
 }
 void cancel(){first=last=-1;gliding=held=false;}
 /** A small center inset prevents brushes along adjacent key edges. */
 static int keyAt(GridSpec grid,float x,float y,boolean center){
  if(grid==null||grid.keyHeight<=0||x<0||y<0||y>=grid.height)return -1;
  int row=(int)(y/(grid.keyHeight+grid.gap));
  if(row>=3)return -1;
  for(int key=0;key<GridSpec.COUNT;key++){
   if(!grid.visible(key)||grid.row(key)!=row)continue;
   float left=grid.x(key),top=grid.y(key),width=grid.width(key),height=grid.keyHeight;
   float ix=center?width*.13f:0,iy=center?height*.13f:0;
   if(x>=left+ix&&x<left+width-ix&&y>=top+iy&&y<top+height-iy)return key;
  }
  return -1;
 }
}
