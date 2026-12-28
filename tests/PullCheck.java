package com.jayflyhigh.indexlauncher;
class PullCheck{
 public static void main(String[] args){
  Pull p=new Pull();
  for(int d=1;d<=5;d++){
   int s=8*d,t=56*d;
   p.start(0,0);assert !p.move(0,0,s,t);assert !p.move(3,t-1,s,t);assert p.move(5,t,s,t);assert !p.move(5,t*2,s,t);
   p.start(0,0);assert !p.move(0,-t,s,t);assert !p.move(0,t,s,t);
   p.start(0,0);assert !p.move(t,3,s,t);assert !p.move(t,2*t,s,t);
   p.start(0,0);p.reset();assert !p.move(0,t,s,t);
  }
  System.out.println("Pull cases passed");
 }
}
