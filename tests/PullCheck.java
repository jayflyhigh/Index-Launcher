package com.jayflyhigh.indexlauncher;
import static com.jayflyhigh.indexlauncher.Pull.Action.*;
class PullCheck{
 public static void main(String[] args){
  Pull p=new Pull();
  for(int d=1;d<=5;d++){
   int s=8*d,t=40*d;
   for(boolean nearBar:new boolean[]{false,true})for(boolean open:new boolean[]{false,true}){
    int threshold=nearBar?t/2:t;
    int sign=open?-1:1;
    for(boolean background:new boolean[]{false,true}){
     p.start(0,0,nearBar,open,background);
     assert p.move(3,sign*(threshold-1),s,t,false)==NONE;
     assert p.move(5,sign*threshold,s,t,false)==(open?CLOSE:OPEN);
     assert p.move(5,sign*t*2,s,t,true)==NONE;
     p.start(0,0,nearBar,open,background);
     assert p.move(0,-sign*t,s,t,true)==NONE&&p.dragged();
     p.start(0,0,nearBar,open,background);
     assert p.move(1,1,s,t,true)==(open&&background?CLOSE:NONE);
     assert !p.dragged();
     p.start(0,0,nearBar,open,background);
     assert p.move(t,0,s,t,false)==NONE;
     assert p.move(0,sign*t,s,t,true)==NONE;
     p.start(0,0,nearBar,open,background);p.reset();
     assert p.move(0,sign*t,s,t,true)==NONE;
     p.start(0,0,nearBar,open,background);
     assert p.move(0,-sign*(s+1),s,t,false)==NONE;
     assert p.move(0,sign*t,s,t,true)==NONE;
     p.start(0,0,nearBar,open,background);
     assert p.move(0,sign*t,s,t,true)==(open?CLOSE:OPEN);
    }
   }
  }
  System.out.println("Dashboard swipes, control taps and background taps passed");
 }
}
