package com.jayflyhigh.indexlauncher;

final class GlancePolicy {
 static boolean showContent(boolean secret,boolean unlocked){
  return !secret&&unlocked;
 }
 static boolean atHome(int letter,boolean editing,boolean searching,boolean aliases,boolean scoped){
  return letter<0&&!editing&&!searching&&!aliases&&!scoped;
 }
 // Room already excludes dock padding, search bar and margins.
 static int height(int room,int visibleKeys,int clockSpace){
  return Math.max(0,room-visibleKeys-clockSpace);
 }
 static boolean dismiss(float distance,int width){return width>0&&Math.abs(distance)>=width*.25f;}
}
