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
}
