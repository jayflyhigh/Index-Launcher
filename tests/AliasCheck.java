package com.jayflyhigh.indexlauncher;
import java.io.*;
import java.util.*;
class AliasCheck {
 public static void main(String[] args)throws IOException{
  String url="https://www.youtube.com/results?search_query={query}";
  assert AliasSearch.valid(url);
  assert AliasSearch.valid("spotify:search:%s");
  assert AliasSearch.valid("https://example.org/?q=");
  assert AliasSearch.expand(url,"  café & a+b#1  ").equals("https://www.youtube.com/results?search_query=caf%C3%A9%20%26%20a%2Bb%231");
  assert AliasSearch.expand("test://search/%s","a/b").equals("test://search/a%2Fb");
  assert AliasSearch.expand("https://example.org/?q=","a b").endsWith("q=a%20b");
  for(String bad:new String[]{"","file:///q=","content://abc/q=","intent://abc","javascript:alert(1)","https://{query}.com/","https://example.org","example.com","https://a@b.com/","https://example.org/{typo}"})assert !AliasSearch.valid(bad):bad;
  assert AliasSearch.visible(true,0,false,false,true);
  assert !AliasSearch.visible(true,0,true,false,true);
  assert !AliasSearch.visible(true,0,false,true,true);
  assert !AliasSearch.visible(false,0,false,false,true);
  assert !AliasSearch.visible(true,-1,false,false,true);
  assert !AliasSearch.visible(true,0,false,false,false);
  int red=AliasSearch.color(new int[]{0xffffffff,0xffffffff,0xffff0000,0});
  assert (red>>16&255)==255&&(red&255)<128;
  assert AliasSearch.luminance(AliasSearch.color(new int[]{0xff000000}))>=.255;
  String key="alias:app:org.example/.Main";
  Map<String,Object> data=Collections.singletonMap(key,url);
  assert url.equals(LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(data))).get(key));
  try{
   LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(Collections.singletonMap(key,"file:///"))));
   throw new AssertionError();
  }catch(IOException expected){}
  System.out.println("Alias Search checks passed");
 }
}
