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
 static int count(int size,boolean all){return all?size:Math.min(1,size);}
 static int layers(int size,boolean all){
  return all?0:Math.min(2,Math.max(0,size-1));
 }
 static boolean toggleStack(boolean all,boolean header,int size,float dx,float dy,int threshold){
  if(size<2||Math.abs(dy)<threshold||Math.abs(dy)<=Math.abs(dx)*1.5f)return false;
  return all?header&&dy>0:dy<0;
 }
 static boolean dismiss(float distance,int width){return width>0&&Math.abs(distance)>=width*.25f;}
}
