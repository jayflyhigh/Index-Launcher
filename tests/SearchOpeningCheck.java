package com.jayflyhigh.indexlauncher;
final class SearchOpeningCheck {
 public static void main(String[] args){
  int cases=0;
  for(int initial:new int[]{0,24,72,150,220})
   for(int desired:new int[]{0,48,120,480})
    for(int capacity:new int[]{0,40,100,300,800}){
     int lastRetract=Math.min(initial,capacity);
     int lastReveal=lastRetract;
     for(int i=0;i<=20;i++){
      float p=i/20f;
      int retract=SearchOpeningMotion.retract(initial,p,capacity);
      int reveal=SearchOpeningMotion.reveal(initial,desired,capacity,p);
      assert retract>=0&&retract<=capacity&&retract<=lastRetract;
      assert reveal>=0&&reveal<=capacity;
      if(desired>=initial)assert reveal>=lastReveal;else assert reveal<=lastReveal;
      lastRetract=retract;lastReveal=reveal;
      float resume=SearchOpeningMotion.continueWith(.35f,p);
      assert resume>=.35f&&resume<=1f;
      cases++;
     }
     assert lastRetract==0&&lastReveal==Math.min(desired,capacity);
    }
  // Taking over from a fallback animation does not reset the progress.
  assert SearchOpeningMotion.continueWith(.4f,0)==.4f;
  assert SearchOpeningMotion.continueWith(.4f,1)==1f;
  System.out.println(cases+" synchronized alphabet retract and result reveal checks passed");
 }
}
