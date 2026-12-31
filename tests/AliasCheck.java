package com.jayflyhigh.indexlauncher;
import java.io.*;
import java.util.*;
class AliasCheck {
 public static void main(String[] args)throws IOException{
  String url="https://www.youtube.com/results?search_query={query}";
  String app="app:youtube",site="website:youtube";
  for(String target:new String[]{null,app,site,null}){
   assert AliasSearch.isTarget(target,new String(app))==app.equals(target);
   assert AliasSearch.isTarget(target,new String(site))==site.equals(target);
  }
  assert AliasSearch.rowAccessory(true,true,null,app)==AliasSearch.RowAccessory.NONE;
  assert AliasSearch.rowAccessory(true,true,app,app)==AliasSearch.RowAccessory.DOT;
  assert AliasSearch.rowAccessory(true,true,app,site)==AliasSearch.RowAccessory.NONE;
  assert AliasSearch.rowAccessory(true,true,site,site)==AliasSearch.RowAccessory.DOT;
  assert AliasSearch.rowAccessory(true,false,app,app)==AliasSearch.RowAccessory.NONE;
  assert AliasSearch.rowAccessory(false,true,app,app)==AliasSearch.RowAccessory.BUTTON;
  assert AliasSearch.rowAccessory(false,true,null,app)==AliasSearch.RowAccessory.BUTTON;
  assert AliasSearch.rowAccessory(false,false,app,app)==AliasSearch.RowAccessory.NONE;
  int templates=0;
  for(String pkg:AliasSearch.packages()){
   List<String> probes=new ArrayList<>();
   assert AliasSearch.suggest(pkg,u->{probes.add(u);return false;}).isEmpty();
   assert !probes.isEmpty();
   for(String probe:probes){
    String template=AliasSearch.suggest(pkg,probe::equals);
    assert AliasSearch.valid(template):template;
    assert template.contains("{query}"):template;
    assert AliasSearch.expand(template,"a b&c").contains("a%20b%26c"):template;
    assert probe.equals(AliasSearch.expand(template,"test"));
    templates++;
   }
  }
  assert AliasSearch.suggest("com.google.android.youtube",u->true).equals(url);
  assert AliasSearch.suggest("com.android.vending",u->u.startsWith("https://")).startsWith("https://play.google.com/");
  assert AliasSearch.suggest("org.unknown",u->true).isEmpty();
  assert AliasSearch.suggest("com.google.android.youtube",u->false).isEmpty();
  System.out.println(templates+" search URLs checked across "+AliasSearch.packages().size()+" packages");
  assert AliasSearch.valid(url);
  assert AliasSearch.valid("spotify:search:%s");
  assert AliasSearch.valid("https://example.org/?q=");
  assert AliasSearch.expand(url,"  café & a+b#1  ").equals("https://www.youtube.com/results?search_query=caf%C3%A9%20%26%20a%2Bb%231");
  assert AliasSearch.expand("test://search/%s","a/b").equals("test://search/a%2Fb");
  assert AliasSearch.expand("https://example.org/?q=","a b").endsWith("q=a%20b");
  for(String bad:new String[]{"","file:///q=","content://abc/q=","intent://abc","javascript:alert(1)","https://{query}.com/","https://example.org","example.com","https://a@b.com/","https://example.org/{typo}"})assert !AliasSearch.valid(bad):bad;
  assert AliasSearch.visible(true,0,false,false,true);
  assert !AliasSearch.visible(true,0,true,false,true);
  for(int letter=-1;letter<=GridSpec.HASH;letter++){
   assert AliasSearch.visible(true,letter,false,true,true);
   assert !AliasSearch.visible(false,letter,false,true,true);
   assert !AliasSearch.visible(true,letter,true,true,true);
   assert !AliasSearch.visible(true,letter,false,true,false);
  }
  assert !AliasSearch.visible(false,0,false,false,true);
  assert !AliasSearch.visible(true,-1,false,false,true);
  assert !AliasSearch.visible(true,0,false,false,false);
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
