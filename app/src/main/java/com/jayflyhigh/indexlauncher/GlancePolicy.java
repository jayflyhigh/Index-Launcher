package com.jayflyhigh.indexlauncher;

final class GlancePolicy {
 static boolean canDismiss(boolean clearable,boolean ongoing){
  return clearable&&!ongoing;
 }
 static boolean showContent(boolean secret,boolean unlocked){
  return !secret&&unlocked;
 }
 static boolean atHome(int letter,boolean editing,boolean searching,boolean aliases,boolean scoped){
  return letter<0&&!editing&&!searching&&!aliases&&!scoped;
 }
 static int count(int size,boolean all){return all?size:Math.min(2,size);}
 static boolean dismiss(float distance,int width){return width>0&&Math.abs(distance)>=width*.25f;}
}
