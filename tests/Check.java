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
   int inset=Math.round(8*density);
   int room=h-Math.round(6*density)-Math.round(52*density)-3*inset;
   w-=2*inset;
   int reserve=Math.min(Math.round((136+action)*density),room/2);
   GridSpec g=new GridSpec(w,room-reserve,Math.round(3*density),Math.round(56*density));
   assert GridSpec.COUNT==27 && GridSpec.HASH==26;
   assert GridSpec.nextMode(0)==1 && GridSpec.nextMode(1)==0;
   assert g.height<=room-reserve;
   for(int i=0;i<27;i++){
    assert g.width(i)>0 && g.keyHeight>0;
    assert g.y(i)==(i/9)*(g.keyHeight+g.gap);
    if(i%9==0)assert g.x(i)==0;
    else assert g.x(i)==g.x(i-1)+g.width(i-1)+g.gap;
    if(i%9==8)assert g.x(i)+g.width(i)==w;
   }
   assert g.y(26)+g.keyHeight==g.height;
   cases++;
  }
  System.out.println(cases+" grid cases passed");
 }
}
