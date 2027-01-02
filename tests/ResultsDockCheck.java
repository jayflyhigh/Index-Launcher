package com.jayflyhigh.indexlauncher;
final class ResultsDockCheck {
 public static void main(String[] args){
  int cases=0;
  for(int room:new int[]{0,100,240,480,720,1200})
   for(int keys:new int[]{0,80,140,190})
    for(int clock:new int[]{0,62})
     for(int actions:new int[]{0,48})
      for(int settings:new int[]{0,100,400})
       for(int notifications:new int[]{0,100}){
        int cap=ResultsDock.capacity(room,keys,clock,actions,6,settings,notifications);
        assert cap>=0&&cap<=room;
        if(room>=keys+clock+actions+6+settings+notifications)
         assert cap+keys+clock+actions+6+settings+notifications==room;
        ResultsDock.Motion motion=new ResultsDock.Motion();
        assert motion.height(0,cap,0,true)==0;
        int previous=0;
        for(int t=0;t<=250;t+=10){
         int actual=motion.height(500,cap,t,true);
         assert actual>=previous&&actual<=cap;
         previous=actual;
        }
        assert previous==Math.min(cap,500);
        for(int t=260;t<=510;t+=10){
         int actual=motion.height(0,cap,t,true);
         assert actual<=previous&&actual>=0;
         previous=actual;
        }
        assert previous==0;
        cases++;
       }
  ResultsDock.Motion m=new ResultsDock.Motion();
  assert m.height(0,400,0,true)==0;
  m.height(400,400,1,true);
  int middle=m.height(400,400,70,true);
  assert middle>0&&middle<400;
  assert m.height(100,400,70,true)==middle; // retarget without a jump
  assert m.height(100,70,71,true)<=70; // IME resize never overflows
  assert m.height(0,70,72,false)==0; // settings take exclusive space
  assert m.height(70,70,73,false)==70; // animations disabled
  System.out.println(cases+" result dock sizing and slide animation cases passed");
 }
}
