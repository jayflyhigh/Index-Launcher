package com.jayflyhigh.indexlauncher;
import static com.jayflyhigh.indexlauncher.Pull.Action.*;
class PullCheck{
 public static void main(String[] args){
  Pull p=new Pull();
  for(int d=1;d<=5;d++){
   int s=8*d,t=44*d;
   for(boolean searchBar:new boolean[]{false,true}){
    int threshold=searchBar?t/2:t;
    p.start(0,0,searchBar);assert p.move(0,-t,s,t)==NONE;assert p.move(0,t,s,t)==NONE;
    p.start(0,0,searchBar);assert p.move(3,threshold-1,s,t)==NONE;
    assert p.move(5,threshold,s,t)==SHADE;
    assert p.move(5,t*2,s,t)==NONE;
   }
   p.start(0,0,false);assert p.move(0,0,s,t)==NONE;assert p.move(0,t,s,t)==SHADE;
   p.start(0,0,false);assert p.move(t,3,s,t)==NONE;assert p.move(t,2*t,s,t)==NONE;
   p.start(0,0,false);p.reset();assert p.move(0,t,s,t)==NONE;
  }
  System.out.println("Pull cases passed");
 }
}
