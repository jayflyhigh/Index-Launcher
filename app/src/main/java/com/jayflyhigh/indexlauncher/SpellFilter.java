package com.jayflyhigh.indexlauncher;

import java.util.Locale;

/** A local filter: the originating letter and category never change while spelling. */
final class SpellFilter {
 final int letter,mode;
 private String typed="";
 SpellFilter(int letter,int mode){
  if(letter<0||letter>=GridSpec.COUNT||mode<0||mode>1)throw new IllegalArgumentException();
  this.letter=letter;this.mode=mode;
 }
 static boolean available(int letter,boolean edit,boolean search,boolean lookup,boolean scoped){
  return letter>=0&&letter<GridSpec.COUNT&&!edit&&!search&&!lookup&&!scoped;
 }
 static boolean showEmpty(boolean active,boolean ready,boolean permissionNeeded,boolean empty){
  return active&&ready&&!permissionNeeded&&empty;
 }
 static String emptyMessage(int mode){return mode==0?"No matching apps":"No matching contacts";}
 String query(){return typed;}
 String display(){return typed.toUpperCase(Locale.ROOT);}
 boolean hasInput(){return !typed.isEmpty();}
 void clear(){typed="";}
 void press(int key){
  if(key==GridSpec.HASH){
   if(hasInput()){
    typed=typed.substring(0,typed.length()-1);
   }
  }else if(key>=0&&key<26&&typed.length()<80){
   typed+=(char)('a'+key);
  }
 }
 // Match a contiguous fragment anywhere in the normalized name, without
 // changing the letter/category scope. Home already folds case, accents and spaces.
 boolean matches(int initial,int type,boolean favorite,String normalizedName){
  return initial==letter&&type==mode&&favorite&&normalizedName.contains(typed);
 }
}
