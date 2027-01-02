package com.jayflyhigh.indexlauncher;

import java.net.IDN;
import java.net.URI;
import java.util.Locale;

/** Recognize HTTP(S) addresses without treating ordinary searches as URLs. */
final class WebAddress {
 private WebAddress(){}
 static String normalize(String input){
  if(input==null)return "";
  String term=input.trim();
  if(term.isEmpty()||term.length()>4096||term.startsWith("//"))return "";
  for(int i=0;i<term.length();i++)
   if(Character.isWhitespace(term.charAt(i))||Character.isSpaceChar(term.charAt(i))||Character.isISOControl(term.charAt(i)))return "";
  boolean explicit=term.regionMatches(true,0,"https://",0,8)||term.regionMatches(true,0,"http://",0,7);
  if(!explicit&&term.contains("://"))return "";
  try{
   URI uri=new URI(explicit?term:"https://"+term);
   String scheme=uri.getScheme().toLowerCase(Locale.ROOT);
   if(!scheme.equals("https")&&!scheme.equals("http"))return "";
   String authority=uri.getRawAuthority();
   if(authority==null||authority.isEmpty()||authority.contains("@")||authority.contains("%"))return "";
   String host,port="";
   if(authority.startsWith("[")){
    // URI validates an IPv6 literal and rejects malformed bracketed hosts.
    int end=authority.indexOf(']');
    if(end<0||uri.getHost()==null)return "";
    host=authority.substring(0,end+1);port=authority.substring(end+1);
   }else{
    int colon=authority.lastIndexOf(':');
    String raw=colon<0?authority:authority.substring(0,colon);
    if(colon>=0)port=authority.substring(colon);
    if(raw.isEmpty()||raw.contains(":"))return "";
    host=IDN.toASCII(raw,IDN.USE_STD3_ASCII_RULES).toLowerCase(Locale.ROOT);
    if(host.length()>253)return "";
    String domain=host.endsWith(".")?host.substring(0,host.length()-1):host;
    if(domain.isEmpty())return "";
    String[] labels=domain.split("\\.",-1);
    for(String label:labels)if(label.isEmpty()||label.length()>63)return "";
    if(domain.matches("[0-9.]+")){
     if(labels.length!=4)return "";
     for(String label:labels)if(label.length()>3||Integer.parseInt(label)>255)return "";
    }else if(!explicit&&!domain.equals("localhost")){
     String last=labels[labels.length-1];
     if(labels.length<2||!last.matches("[a-z]{2,63}|xn--[a-z0-9-]{2,59}"))return "";
    }
   }
   if(!port.isEmpty()){
    if(!port.matches(":[0-9]{1,5}"))return "";
    int number=Integer.parseInt(port.substring(1));
    if(number<1||number>65535)return "";
   }
   StringBuilder url=new StringBuilder(scheme).append("://").append(host).append(port);
   if(uri.getRawPath()!=null)url.append(uri.getRawPath());
   if(uri.getRawQuery()!=null)url.append('?').append(uri.getRawQuery());
   if(uri.getRawFragment()!=null)url.append('#').append(uri.getRawFragment());
   return new URI(url.toString()).toASCIIString();
  }catch(IllegalArgumentException|java.net.URISyntaxException invalid){return "";}
 }
 static boolean recognized(String term){return !normalize(term).isEmpty();}
}
