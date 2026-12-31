package com.jayflyhigh.indexlauncher;

import java.net.URI;
import java.util.*;
import java.util.regex.*;

// Website records are self-contained so backup/restore doesn't depend on an
// external photo URI or on the site being reachable again.
final class WebsiteAlias {
 static final String PREFIX="website:";
 final String page,name,template,icon;
 final boolean manualIcon;
 WebsiteAlias(String page,String name,String template,String icon){
  this(page,name,template,icon,false);
 }
 WebsiteAlias(String page,String name,String template,String icon,boolean manualIcon){
  this.page=page;this.name=name;this.template=template;this.icon=icon;this.manualIcon=manualIcon;
 }
 String encode(){return page+"\t"+name+"\t"+template+"\t"+icon+"\t"+(manualIcon?"manual":"auto");}
 static WebsiteAlias decode(String value){
  String[] f=value.split("\t",-1);
  if((f.length!=4&&f.length!=5)||normalize(f[0]).isEmpty()||!normalize(f[0]).equals(f[0])||
    f[1].trim().isEmpty()||f[1].length()>120||f[1].contains("\n")||
    !validSearch(f[2])||f[3].length()>40000)return null;
  try{Base64.getDecoder().decode(f[3]);}catch(IllegalArgumentException invalid){return null;}
  if(f.length==5&&!f[4].equals("auto")&&!f[4].equals("manual"))return null;
  // Old records do not identify uploaded icons. Preserve them until the user explicitly requests a replacement.
  return new WebsiteAlias(f[0],f[1],f[2],f[3],f.length==4?!f[3].isEmpty():f[4].equals("manual"));
 }
 static String normalize(String text){
  String s=text.trim();
  if(s.isEmpty()||s.length()>4096||s.startsWith("//"))return "";
  if(!s.contains("://"))s="https://"+s;
  try{
   URI u=new URI(s);
   if(!("https".equalsIgnoreCase(u.getScheme())||"http".equalsIgnoreCase(u.getScheme()))||
     u.getHost()==null||u.getRawUserInfo()!=null||u.getPort()>65535||u.getPort()==0)return "";
   return u.getScheme().toLowerCase(Locale.ROOT)+s.substring(s.indexOf(':'));
  }catch(Exception e){return "";}
 }
 static boolean validSearch(String url){
  return (url.startsWith("https://")||url.startsWith("http://"))&&AliasSearch.valid(url)
   &&!normalize(AliasSearch.expand(url,"test")).isEmpty();
 }
 static String host(String page){
  return URI.create(page).getHost().toLowerCase(Locale.ROOT).replaceFirst("^www\\.","");
 }
 static String label(String page){
  String h=host(page);
  if(h.equals("youtube.com"))return "YouTube";
  if(h.equals("imdb.com"))return "IMDb";
  if(h.equals("github.com"))return "GitHub";
  if(h.equals("wikipedia.org")||h.endsWith(".wikipedia.org"))return "Wikipedia";
  String first=h.split("\\.")[0];
  return first.isEmpty()?h:first.substring(0,1).toUpperCase(Locale.ROOT)+first.substring(1);
 }
 static String iconQuery(String name){
  String trimmed=name.trim();
  return trimmed.isEmpty()?"":trimmed+" icon";
 }
 static String googleImages(String name){
  return googleImageSearch(iconQuery(name));
 }
 static String googleImageSearch(String query){
  return AliasSearch.expand("https://www.google.com/search?udm=2&tbm=isch&q={query}",query);
 }
 static String preset(String page){
  String host=host(page);
  if(host.equals("google.com")){
   String path=URI.create(page).getPath();
   return path.equals("/maps")||path.startsWith("/maps/")?"https://www.google.com/maps/search/?api=1&query={query}":"https://www.google.com/search?q={query}";
  }
  if(host.equals("wikipedia.org"))host="en.wikipedia.org";
  if(host.equals("stackoverflow.com"))return "https://stackoverflow.com/search?q={query}";
  if(host.equals("rottentomatoes.com"))return "https://www.rottentomatoes.com/search?search={query}";
  return AliasSearch.forHost(host);
 }
 private static final Pattern ATTRIBUTE=Pattern.compile("([a-zA-Z_:][-a-zA-Z0-9_:.]*)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))");
 static String attr(String tag,String name){
  Matcher m=ATTRIBUTE.matcher(tag);
  while(m.find())if(name.equalsIgnoreCase(m.group(1))){
   String s=m.group(2)!=null?m.group(2):m.group(3)!=null?m.group(3):m.group(4);
   return s.replace("&amp;","&").replace("&#38;","&");
  }
  return "";
 }
 // Only suggest same-site, HTTPS searches. Don't guess a URL for an unknown site.
 static String resolve(String page,String link){
  try{
   URI result=URI.create(page).resolve(link.trim());
   String value=normalize(result.toString());
   if(value.startsWith("https://")&&host(value).equals(host(page)))return value;
  }catch(IllegalArgumentException ignored){}
  return "";
 }
 static String form(String page,String html){
  Matcher forms=Pattern.compile("(?is)<form\\b([^>]*)>(.*?)</form\\s*>").matcher(html);
  while(forms.find()){
   String method=attr(forms.group(1),"method");
   if(!method.isEmpty()&&!"GET".equalsIgnoreCase(method))continue;
   String action=attr(forms.group(1),"action");
   String base=resolve(page,action.isEmpty()?page:action);
   if(base.isEmpty())continue;
   Matcher inputs=Pattern.compile("(?is)<input\\b[^>]*>").matcher(forms.group(2));
   String key="";StringBuilder extras=new StringBuilder();
   while(inputs.find()){
    String tag=inputs.group(),type=attr(tag,"type"),name=attr(tag,"name");
    if(!name.matches("[a-zA-Z0-9_.-]{1,64}"))continue;
    if("search".equalsIgnoreCase(type)||((type.isEmpty()||"text".equalsIgnoreCase(type))&&
       name.matches("(?i)q|query|search|s|keyword|search_query")))key=name;
    if("hidden".equalsIgnoreCase(type)&&name.matches("(?i)lang|language|type|category|scope")&&
       attr(tag,"value").matches("[a-zA-Z0-9_-]{1,40}"))extras.append(name).append('=').append(attr(tag,"value")).append('&');
   }
   if(!key.isEmpty()){
    String candidate=base.split("[?#]",2)[0]+"?"+extras+key+"={query}";
    if(validSearch(candidate))return candidate;
   }
  }
  return "";
 }
 static String openSearch(String page,String xml){
  Matcher tags=Pattern.compile("(?is)<(?:\\w+:)?url\\b[^>]+>").matcher(xml);
  while(tags.find()){
   String tag=tags.group(),type=attr(tag,"type"),method=attr(tag,"method");
   if(!type.equalsIgnoreCase("text/html")||(!method.isEmpty()&&!method.equalsIgnoreCase("get")))continue;
   String template=attr(tag,"template").replace("{searchTerms}","{query}").replace("{searchTerms?}","{query}");
   if(template.contains("{query}")&&validSearch(template)&&!resolve(page,AliasSearch.expand(template,"test")).isEmpty())return template;
  }
  return "";
 }
}
