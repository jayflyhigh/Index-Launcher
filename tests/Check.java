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
   GridSpec g=new GridSpec(w,h-reserve,Math.round(7*density),Math.round(56*density));
   for(int i=0;i<28;i++){
    assert g.x(i)>=0&&g.x(i)+g.size<=w&&g.y(i)>=0&&g.y(i)+g.size<=g.height;
    if(i%7!=0)assert g.x(i)-g.x(i-1)-g.size==Math.round(7*density);
    if(i>=7)assert g.y(i)-g.y(i-7)-g.size==Math.round(7*density);
   }
   assert g.height+Math.round((42+action)*density)<=h;
   cases++;
  }
  System.out.println(cases+" grid cases passed");
 }
}
