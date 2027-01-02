package com.jayflyhigh.indexlauncher;
class GlanceCheck {
 public static void main(String[] args){
  for(int i=0;i<16;i++){
   boolean a=(i&1)!=0,b=(i&2)!=0,c=(i&4)!=0,d=(i&8)!=0;
   assert GlancePolicy.showContent(c,d)==((i&12)==8);
   assert GlancePolicy.atHome(-1,a,b,c,d)==(i==0);
   assert !GlancePolicy.atHome(0,a,b,c,d);
   assert !GlancePolicy.atHome(GridSpec.HASH,a,b,c,d);
  }
  for(int room=0;room<=1200;room++)for(int clock:new int[]{62,66}){
   for(int keys:new int[]{0,1,72,144,168}){
    int panel=GlancePolicy.height(room,keys,clock);
    assert panel>=0;
    assert panel+clock+keys==Math.max(room,clock+keys);
   }
  }
  // Hiding the three rows and their 8dp gap frees the entire area down to the grip.
  assert GlancePolicy.height(700,0,62)-GlancePolicy.height(692,144,62)==152;
  assert GlancePolicy.dismiss(100,400)&&GlancePolicy.dismiss(-101,400);
  assert !GlancePolicy.dismiss(99,400)&&!GlancePolicy.dismiss(-30,400);
  assert !GlancePolicy.dismiss(0,0);
  System.out.println("At a Glance checks passed");
 }
}
