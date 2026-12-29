package com.jayflyhigh.indexlauncher;
import static com.jayflyhigh.indexlauncher.Pull.Action.*;
class PullCheck{
 public static void main(String[] args){
  Pull p=new Pull();
  for(int d=1;d<=5;d++){
   int s=8*d,t=56*d;
   for(boolean pad:new boolean[]{false,true}){
    p.start(0,0,false,pad);assert p.move(0,-t,s,t)==SHOW;
    p.start(0,0,true,pad);assert p.move(0,-t,s,t)==NONE;assert p.move(0,t,s,t)==NONE;
    p.start(0,0,true,pad);assert p.move(3,t-1,s,t)==NONE;
    assert p.move(5,t,s,t)==(pad?HIDE:SHADE);
    assert p.move(5,t*2,s,t)==NONE;
   }
   p.start(0,0,false,false);assert p.move(0,0,s,t)==NONE;assert p.move(0,t,s,t)==SHADE;
   p.start(0,0,false,true);assert p.move(t,3,s,t)==NONE;assert p.move(t,2*t,s,t)==NONE;
   p.start(0,0,true,true);p.reset();assert p.move(0,t,s,t)==NONE;
  }
  System.out.println("Pull cases passed");
 }
}
