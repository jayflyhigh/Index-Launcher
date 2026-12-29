package com.jayflyhigh.indexlauncher;
class BatteryCheck{
 public static void main(String[] a){
  for(int i=0;i<=100;i++)assert BatteryLevel.percent(i,100)==i;
  assert BatteryLevel.percent(2,3)==67;
  assert BatteryLevel.percent(-1,100)==-1;
  assert BatteryLevel.percent(7,0)==-1;
  assert BatteryLevel.percent(220,200)==100;
  BatteryLevel.Connection power=new BatteryLevel.Connection();
  assert !power.update(true);  // already plugged in at launch
  assert !power.update(true);
  assert !power.update(false);
  assert power.update(true);
  for(int i=0;i<100;i++)assert !power.update(true);
  assert !power.update(false);
  assert power.update(true);   // reconnect
  assert !power.update(false);
  power.reset();
  assert !power.update(true); // plugged in while away
  power.reset();
  assert !power.update(false);
  assert power.update(true);
  System.out.println("Battery checks passed");
 }
}
