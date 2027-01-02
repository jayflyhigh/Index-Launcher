package com.jayflyhigh.indexlauncher;

import java.util.Locale;

/** Labels and editing for Index's built-in alphabet and symbol keyboard. */
final class SearchPad {
 private static final String[] SYMBOLS={
  "1","2","3","4","5","6","7","8","9",
  "0",".","/","-",":","?","&","=","_",
  "+","@","#","%","!","(",")","'","~"
 };
 static String label(int key,boolean symbols){
  if(key<0||key>=GridSpec.COUNT)return "";
  return symbols?SYMBOLS[key]:key==GridSpec.HASH?"#":String.valueOf((char)('A'+key));
 }
 static String input(int key,boolean symbols,boolean uppercase){
  String label=label(key,symbols);
  return symbols||uppercase?label:label.toLowerCase(Locale.ROOT);
 }
 static int backspaceStart(CharSequence text,int cursor){
  int at=Math.max(0,Math.min(text.length(),cursor));
  return at==0?0:Character.offsetByCodePoints(text,at,-1);
 }
}
