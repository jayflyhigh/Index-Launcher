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
   GridSpec g=new GridSpec(w,h-reserve,Math.round(4*density),Math.round(56*density));
   String expected="QWERTYUIOPASDFGHJKLZXCVBNM@?#";
   assert g.width(26)==g.width(28) && g.width(27)>4*g.size;
   assert g.x(26)==g.x(0) && g.x(27)*2+g.width(27)==g.x(0)+g.x(9)+g.size;
   assert Math.abs(g.x(19)-g.x(0)-(g.x(9)-g.x(25)))<=1;
   assert g.y(28)+g.heightAt(28)==g.height;
   assert g.x(10)-g.x(0)==(g.size+g.gap)/2;
   assert g.x(28)+g.width(28)==g.x(9)+g.size;
   assert g.height<=h-reserve;
   for(int i=0;i<29;i++){
    int id=GridSpec.idAt(i);
    assert (id==26?'@':id==27?'?':id==28?'#':(char)('A'+id))==expected.charAt(i);
    assert g.width(i)>0&&g.keyHeight>0&&g.x(i)>=0&&g.x(i)+g.width(i)<=w;
    assert g.y(i)>=0&&g.y(i)+g.heightAt(i)<=g.height;
    if(i==10||i==19||i==26)assert g.y(i)-g.y(i-1)==g.keyHeight+g.gap;
    else if(i>0)assert g.x(i)-g.x(i-1)-g.width(i-1)==g.gap;
   }
   assert g.height+Math.round((42+action)*density)<=h;
   cases++;
  }
  System.out.println(cases+" grid cases passed");
 }
}
