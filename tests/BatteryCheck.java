package com.jayflyhigh.indexlauncher;
class BatteryCheck{
 public static void main(String[] a){
  for(int i=0;i<=100;i++)assert BatteryLevel.percent(i,100)==i;
  assert BatteryLevel.percent(2,3)==67;
  assert BatteryLevel.percent(-1,100)==-1;
  assert BatteryLevel.percent(7,0)==-1;
  assert BatteryLevel.percent(220,200)==100;
  assert !BatteryLevel.isPlugged(0);
  for(int source:new int[]{1,2,4,8}){
   assert BatteryLevel.isPlugged(source);
   assert BatteryLevel.isPlugged(source);
   assert !BatteryLevel.isPlugged(0);
  }
  assert BatteryLevel.untilFull(true,false,-1).equals("Full");
  assert BatteryLevel.untilFull(false,false,60000).equals("Not charging");
  assert BatteryLevel.untilFull(false,true,-1).equals("Charging");
  assert BatteryLevel.untilFull(false,true,1).equals("1m to full");
  assert BatteryLevel.untilFull(false,true,3600000).equals("1h to full");
  assert BatteryLevel.untilFull(false,true,4250000).equals("1h 11m to full");
  System.out.println("Battery checks passed");
 }
}
