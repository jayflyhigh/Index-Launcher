package com.jayflyhigh.indexlauncher;

import java.net.URI;
import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;
import java.util.*;

final class AliasSearch {
 // Package IDs remain stable when users rename their apps.
 private static final Map<String,String[]> links=new LinkedHashMap<>();
 private static void add(String pkg,String... urls){links.put(pkg,urls);}
 static {
  add("com.google.android.youtube","https://www.youtube.com/results?search_query={query}");
  add("com.google.android.apps.youtube.music","https://music.youtube.com/search?q={query}");
  add("com.google.android.apps.maps","https://www.google.com/maps/search/?api=1&query={query}","geo:0,0?q={query}");
  add("com.android.vending","market://search?q={query}&c=apps","https://play.google.com/store/search?q={query}&c=apps");
  add("com.google.android.googlequicksearchbox","https://www.google.com/search?q={query}");
  add("com.google.android.gm","https://mail.google.com/mail/u/0/#search/{query}");
  add("com.google.android.apps.docs","https://drive.google.com/drive/search?q={query}");
  add("com.google.android.apps.photos","https://photos.google.com/search/{query}");
  add("com.spotify.music","https://open.spotify.com/search/{query}","spotify:search:{query}");
  add("com.reddit.frontpage","https://www.reddit.com/search/?q={query}");
  add("com.pinterest","https://www.pinterest.com/search/pins/?q={query}");
  add("com.twitter.android","https://x.com/search?q={query}","https://twitter.com/search?q={query}");
  add("com.facebook.katana","https://www.facebook.com/search/top/?q={query}");
  add("com.zhiliaoapp.musically","https://www.tiktok.com/search?q={query}");
  add("com.linkedin.android","https://www.linkedin.com/search/results/all/?keywords={query}");
  add("com.amazon.mShop.android.shopping","https://www.amazon.com/s?k={query}");
  add("com.ebay.mobile","https://www.ebay.com/sch/i.html?_nkw={query}");
  add("com.etsy.android","https://www.etsy.com/search?q={query}");
  add("com.walmart.android","https://www.walmart.com/search?q={query}");
  add("com.target.ui","https://www.target.com/s?searchTerm={query}");
  add("com.bestbuy.android","https://www.bestbuy.com/site/searchpage.jsp?st={query}");
  add("com.thehomedepot","https://www.homedepot.com/s/{query}");
  add("org.wikipedia","https://en.wikipedia.org/wiki/Special:Search?search={query}");
  add("com.github.android","https://github.com/search?q={query}");
  add("com.imdb.mobile","https://www.imdb.com/find/?q={query}");
  add("com.netflix.mediaclient","https://www.netflix.com/search?q={query}");
  add("tv.twitch.android.app","https://www.twitch.tv/search?term={query}");
  add("com.soundcloud.android","https://soundcloud.com/search?q={query}");
  add("com.apple.android.music","https://music.apple.com/us/search?term={query}");
  add("com.yelp.android","https://www.yelp.com/search?find_desc={query}");
  add("com.waze","https://waze.com/ul?q={query}");
  add("com.microsoft.bing","https://www.bing.com/search?q={query}");
  add("com.duckduckgo.mobile.android","https://duckduckgo.com/?q={query}");
  add("com.microsoft.emmx","https://www.bing.com/search?q={query}");
  add("com.brave.browser","https://search.brave.com/search?q={query}");
  for(String pkg:new String[]{"com.android.chrome","com.chrome.beta","com.chrome.dev","org.mozilla.firefox","org.mozilla.fenix","com.sec.android.app.sbrowser","com.opera.browser","com.opera.mini.native"})
   add(pkg,"https://www.google.com/search?q={query}");
 }
 static String forHost(String host){
  for(String[] candidates:links.values())for(String url:candidates)
   if(url.startsWith("https://")&&WebsiteAlias.host(expand(url,"test")).equals(host))return url;
  return "";
 }
 static Set<String> packages(){return Collections.unmodifiableSet(links.keySet());}
 static String suggest(String pkg,java.util.function.Predicate<String> accepts){
  String[] candidates=links.get(pkg);
  if(candidates!=null)for(String template:candidates)
   if(accepts.test(expand(template,"test")))return template;
  return "";
 }
 static boolean isTarget(String activeId,String rowId){
  return activeId!=null&&activeId.equals(rowId);
 }
 enum RowAccessory { NONE, BUTTON, DOT }
 static RowAccessory rowAccessory(boolean lookupMode,boolean eligible,String activeId,String rowId){
  if(!eligible)return RowAccessory.NONE;
  if(lookupMode)return isTarget(activeId,rowId)?RowAccessory.DOT:RowAccessory.NONE;
  return RowAccessory.BUTTON;
 }
 static boolean visible(boolean app,int letter,boolean edit,boolean search,boolean configured){
  return app&&configured&&!edit&&(search||letter>=0);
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
