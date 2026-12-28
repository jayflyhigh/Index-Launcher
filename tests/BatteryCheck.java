package com.jayflyhigh.indexlauncher;
class BatteryCheck{
 public static void main(String[] a){
  for(int i=0;i<=100;i++)assert BatteryLevel.percent(i,100)==i;
  assert BatteryLevel.percent(2,3)==67;
  assert BatteryLevel.percent(-1,100)==-1;
  assert BatteryLevel.percent(7,0)==-1;
  assert BatteryLevel.percent(220,200)==100;
  System.out.println("Battery checks passed");
 }
}
