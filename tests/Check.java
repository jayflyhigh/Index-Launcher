package com.jayflyhigh.indexlauncher;
class Check {
 public static void main(String[] args){
  int cases=0;
  for(int width:new int[]{320,360,393,412,480,600,720,844})
  for(int height:new int[]{320,400,568,640,720,800,844,915,1024})
  for(float density:new float[]{1,1.5f,2,2.625f,2.75f,3,3.5f})
  for(int nav:new int[]{0,24,48,64})
  for(int top:new int[]{0,24,40})
  for(int action:new int[]{0,48}){
   int w=Math.round(width*density)-2*Math.round(16*density);
   int h=Math.round(height*density)-Math.round((top+6)*density)-Math.round((nav+16)*density);
   int reserve=Math.min(Math.round((172+action)*density),h/2);
   GridSpec g=new GridSpec(w,h-reserve,Math.round(6*density),Math.round(56*density));
   assert GridSpec.COUNT==29;
   assert GridSpec.nextMode(0)==1 && GridSpec.nextMode(1)==0;
   assert GridSpec.idAt(26)==GridSpec.HASH;
   assert GridSpec.idAt(27)==GridSpec.TOGGLE;
   assert GridSpec.idAt(28)==GridSpec.SEARCH;
   assert g.height<=h-reserve;
   assert g.padHeight(false)==g.heightAt(28);
   assert g.padHeight(true)-g.padHeight(false)==g.y(28);
   for(int i=0;i<28;i++){
    if(i<26)assert GridSpec.idAt(i)==i;
    assert g.width(i)==g.size && g.heightAt(i)==g.keyHeight;
    assert g.width(i)>0 && g.keyHeight>0 && g.x(i)>=0 && g.x(i)+g.width(i)<=w;
    assert g.y(i)==(i/7)*(g.keyHeight+g.gap);
    if(i%7==0)assert g.x(i)==g.x(0);
    else assert g.x(i)-g.x(i-1)==g.size+g.gap;
   }
   assert g.x(28)==g.x(0) && g.x(28)+g.width(28)==g.x(27)+g.width(27);
   assert g.y(28)==g.y(27)+g.keyHeight+2*g.gap;
   assert g.heightAt(28)>0 && g.y(28)+g.heightAt(28)==g.height;
   assert g.height+Math.round((42+action)*density)<=h;
   cases++;
  }
  System.out.println(cases+" grid cases passed");
 }
}
