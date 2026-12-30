package com.jayflyhigh.indexlauncher;
class GlanceCheck {
 public static void main(String[] args){
  for(int i=0;i<16;i++){
   boolean a=(i&1)!=0,b=(i&2)!=0,c=(i&4)!=0,d=(i&8)!=0;
   assert GlancePolicy.canDismiss(a,b)==((i&3)==1);
   assert GlancePolicy.showContent(c,d)==((i&12)==8);
   assert GlancePolicy.atHome(-1,a,b,c,d)==(i==0);
   assert !GlancePolicy.atHome(0,a,b,c,d);
   assert !GlancePolicy.atHome(GridSpec.HASH,a,b,c,d);
   assert GlancePolicy.count(i,true)==i;
   assert GlancePolicy.count(i,false)==(i==0?0:1);
   assert GlancePolicy.layers(i,true)==0;
   assert GlancePolicy.layers(i,false)==(i<2?0:i==2?1:2);
   assert GlancePolicy.toggleStack(false,false,i,3,-50,36)==(i>1);
   assert GlancePolicy.toggleStack(true,true,i,3,50,36)==(i>1);
   assert !GlancePolicy.toggleStack(true,false,i,3,50,36);
   assert !GlancePolicy.toggleStack(false,false,i,90,-50,36);
   assert !GlancePolicy.toggleStack(false,false,i,0,-20,36);
   assert !GlancePolicy.toggleStack(false,true,i,0,50,36);
  }
  assert GlancePolicy.dismiss(100,400)&&GlancePolicy.dismiss(-101,400);
  assert !GlancePolicy.dismiss(99,400)&&!GlancePolicy.dismiss(-30,400);
  assert !GlancePolicy.dismiss(0,0);
  System.out.println("At a Glance checks passed");
 }
}
