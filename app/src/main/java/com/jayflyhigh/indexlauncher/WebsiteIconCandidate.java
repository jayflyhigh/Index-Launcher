package com.jayflyhigh.indexlauncher;

import java.net.URI;
import java.util.*;
import java.util.regex.*;

/** Rank site-advertised raster icons before making bounded network requests. */
final class WebsiteIconCandidate {
 static final int TARGET=256, HD_MIN=192;
 final String url;
 final int priority;
 WebsiteIconCandidate(String url,int priority){this.url=url;this.priority=priority;}
 static String resolve(String page,String link){
  try{
   String value=WebsiteAlias.normalize(URI.create(page).resolve(link.trim()).toString());
   return value.startsWith("https://")?value:"";
  }catch(IllegalArgumentException ignored){return "";}
 }
 static int declaredSize(String sizes){
  int best=0;
  Matcher m=Pattern.compile("(?i)(\\d{1,5})x(\\d{1,5})").matcher(sizes);
  while(m.find())best=Math.max(best,Math.min(Integer.parseInt(m.group(1)),Integer.parseInt(m.group(2))));
  return best;
 }
 static boolean raster(String url,String type){
  if(type.toLowerCase(Locale.ROOT).contains("svg"))return false;
  try{return !URI.create(url).getPath().toLowerCase(Locale.ROOT).endsWith(".svg");}
  catch(RuntimeException ignored){return false;}
 }
 static void add(Map<String,WebsiteIconCandidate> icons,String page,String href,String sizes,String type,int defaultSize){
  String url=resolve(page,href);
  if(url.isEmpty()||href.trim().isEmpty()||!raster(url,type))return;
  int size=declaredSize(sizes);
  int priority=size>0?Math.min(size,TARGET):defaultSize;
  WebsiteIconCandidate old=icons.get(url);
  if(old==null||old.priority<priority)icons.put(url,new WebsiteIconCandidate(url,priority));
 }
 static void fromLink(Map<String,WebsiteIconCandidate> icons,String page,String tag){
  Set<String> rel=new HashSet<>(Arrays.asList(WebsiteAlias.attr(tag,"rel").toLowerCase(Locale.ROOT).split("\\s+")));
  boolean touch=rel.contains("apple-touch-icon")||rel.contains("apple-touch-icon-precomposed");
  if(touch||rel.contains("icon"))
   add(icons,page,WebsiteAlias.attr(tag,"href"),WebsiteAlias.attr(tag,"sizes"),WebsiteAlias.attr(tag,"type"),touch?180:48);
 }
 static List<WebsiteIconCandidate> ranked(Map<String,WebsiteIconCandidate> icons){
  List<WebsiteIconCandidate> result=new ArrayList<>(icons.values());
  result.sort((a,b)->Integer.compare(b.priority,a.priority));
  return result;
 }
 static boolean needsFallback(int score){return score<HD_MIN;}
 // Only a public-looking DNS hostname is sent to image lookup services.
 // Never pass the website's full URL, path, credentials or search text.
 static String fallbackDomain(String page){
  try{
   if(WebsiteAlias.normalize(page).isEmpty())return "";
   URI uri=URI.create(page);
   if(uri.getRawUserInfo()!=null)return "";
   String host=uri.getHost().toLowerCase(Locale.ROOT);
   if(!host.matches("(?=.{1,253}$)(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z][a-z0-9-]{1,62}")||
     host.matches(".*\\.(?:local|localhost|internal|lan|home|test|invalid|example|onion)"))return "";
   return host;
  }catch(RuntimeException ignored){return "";}
 }
 static List<String> fallbackUrls(String page){
  String host=fallbackDomain(page);
  if(host.isEmpty())return Collections.emptyList();
  return Arrays.asList("https://icon.horse/icon/"+host+"/256/png?fallback=404",
   "https://a.favicon.im/"+host+"?larger=true&throw-error-on-404=true");
 }
 // Icon Horse can rasterize a real vector logo but also resize small bitmaps.
 // Its source-size header lets us reject a placeholder or a fake HD upscale.
 static int sourceQuality(String header){
  if("vector".equalsIgnoreCase(header))return TARGET;
  return declaredSize(header==null?"":header);
 }
 // Real decoded pixels matter, not the filename or claimed sizes. Reward a
 // square, detailed icon; capped resolution prevents oversized assets winning.
 static int quality(int width,int height){
  if(width<=0||height<=0)return 0;
  int shortest=Math.min(width,height),longest=Math.max(width,height);
  return Math.min(TARGET,shortest)*shortest/longest;
 }
}
