package com.jayflyhigh.indexlauncher;
final class SearchGlideCheck {
 public static void main(String[] args){
  SearchGlide glide=new SearchGlide();
  glide.start(0,false);
  assert glide.move(0).isEmpty()&&!glide.gliding();
  assert glide.move(-1).isEmpty();
  assert glide.move(1).equals("ab");
  assert glide.move(1).isEmpty();
  assert glide.move(-1).isEmpty();
  assert glide.move(1).isEmpty();
  assert glide.move(0).equals("a");
  glide.cancel();assert !glide.active()&&glide.move(2).isEmpty();
  glide.start(2,false);glide.hold();assert glide.move(4).isEmpty();
  glide.cancel();glide.start(0,true);assert glide.move(1).equals("12");
  glide.cancel();glide.start(26,false);assert glide.move(0).equals("#a");
  for(int width:new int[]{240,320,400,540,720}){
   GridSpec grid=new GridSpec(width,240,4,56);
   for(int i=0;i<GridSpec.COUNT;i++){
    assert SearchGlide.keyAt(grid,grid.x(i)+grid.width(i)/2f,grid.y(i)+grid.keyHeight/2f,true)==i;
    assert SearchGlide.keyAt(grid,grid.x(i),grid.y(i)+grid.keyHeight/2f,true)==-1;
    assert SearchGlide.keyAt(grid,grid.x(i),grid.y(i)+grid.keyHeight/2f,false)==i;
   }
   assert SearchGlide.keyAt(grid,-1,5,true)==-1;
   assert SearchGlide.keyAt(grid,5,grid.height,true)==-1;
  }
  System.out.println("Glide ordering, repeated keys, symbols, hold and hit-zone checks passed");
 }
}
