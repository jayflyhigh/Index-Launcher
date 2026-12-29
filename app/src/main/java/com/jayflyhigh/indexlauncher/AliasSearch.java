package com.jayflyhigh.indexlauncher;

import java.net.URI;
import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;
import java.util.*;

final class AliasSearch {
 static boolean visible(boolean app,int letter,boolean edit,boolean search,boolean configured){
  return app&&letter>=0&&!edit&&!search&&configured;
 }
 static String expand(String url,String term){
  String encoded;
  try{encoded=URLEncoder.encode(term.trim(),"UTF-8").replace("+","%20").replace("*","%2A");}
  catch(UnsupportedEncodingException impossible){throw new AssertionError(impossible);}
  String template=url.replace("%s","{query}");
  return template.contains("{query}")?template.replace("{query}",encoded):template+encoded;
 }
 static boolean valid(String url){
  if(url==null||url.length()>4096||url.isEmpty())return false;
  try{
   String marker="indexquerymarker";
   URI uri=new URI(expand(url,marker));
   String scheme=uri.getScheme();
   if(scheme==null||scheme.contains(marker)||!scheme.equals(scheme.toLowerCase(Locale.ROOT)))return false;
   if(Arrays.asList("file","content","data","javascript","intent","tel","sms","smsto","mailto","android.resource").contains(scheme))return false;
   String authority=uri.getRawAuthority();
   if(authority!=null&&(authority.contains(marker)||authority.contains("@")))return false;
   if(scheme.equals("https")||scheme.equals("http"))return uri.getHost()!=null&&uri.getPort()<=65535;
   return !uri.getRawSchemeSpecificPart().equals(marker);
  }catch(Exception invalid){return false;}
 }

 // Group similar colors so antialiasing and gradients don't outweigh the logo.
 static int color(int[] pixels){
  int[] score=new int[512],sample=new int[512];
  int best=0;
  for(int p:pixels){
   if((p>>>24)<180)continue;
   int r=p>>16&255,g=p>>8&255,b=p&255;
   int spread=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
   int bucket=(r>>5)*64+(g>>5)*8+(b>>5);
   score[bucket]+=1+spread;
   sample[bucket]=p|0xff000000;
   if(score[bucket]>score[best])best=bucket;
  }
  if(score[best]==0)return 0xff91edba;
  int value=sample[best];
  // Maintain contrast with the dark results row.
  while(luminance(value)<.255){
   int r=value>>16&255,g=value>>8&255,b=value&255;
   value=0xff000000|((r+(255-r)/6)<<16)|((g+(255-g)/6)<<8)|(b+(255-b)/6);
  }
  return value;
 }
 static double linear(int channel){
  double x=(channel&255)/255.0;
  return x<=.04045?x/12.92:Math.pow((x+.055)/1.055,2.4);
 }
 static double luminance(int color){
  return .2126*linear(color>>16)+.7152*linear(color>>8)+.0722*linear(color);
 }
}
