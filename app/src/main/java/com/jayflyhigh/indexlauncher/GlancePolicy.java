package com.jayflyhigh.indexlauncher;

import java.util.HashSet;
import java.util.Set;

final class GlancePolicy {
 // Keep only active notification keys, not their contents or a notification history.
 static final class Dismissals {
  private final Set<String> hidden=new HashSet<>();
  void requested(String key,boolean clearable){if(!clearable)hidden.add(key);}
  boolean visible(String key){return !hidden.contains(key);}
  void removed(String key){hidden.remove(key);}
  void retainActive(Set<String> active){hidden.retainAll(active);}
 }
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
