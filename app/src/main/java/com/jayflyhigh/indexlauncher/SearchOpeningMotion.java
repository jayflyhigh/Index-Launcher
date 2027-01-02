package com.jayflyhigh.indexlauncher;

/** Shared progress for the home alphabet retract and the search results reveal. */
final class SearchOpeningMotion {
 static float clamp(float progress){return Math.max(0,Math.min(1,progress));}
 static int retract(int initial,float progress,int capacity){
  return Math.max(0,Math.min(capacity,Math.round(Math.max(0,initial)*(1-clamp(progress)))));
 }
 static int reveal(int initial,int desired,int capacity,float progress){
  int room=Math.max(0,capacity),from=Math.min(room,Math.max(0,initial)),to=Math.min(room,Math.max(0,desired));
  return Math.max(0,Math.min(room,Math.round(from+(to-from)*clamp(progress))));
 }
 static float continueWith(float prior,float imeFraction){return clamp(prior+(1-prior)*clamp(imeFraction));}
}
