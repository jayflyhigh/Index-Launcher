package com.jayflyhigh.indexlauncher;
import java.util.*;
import java.io.*;

class WebsiteCheck {
 public static void main(String[] args)throws IOException{
  String page="https://example.com/catalog/";
  assert WebsiteAlias.normalize(" example.com/catalog/ ").equals(page);
  for(String bad:new String[]{"","javascript:alert(1)","https://user@x.org","file:///path","https://bad host","https://site.org:90000"})
   assert WebsiteAlias.normalize(bad).isEmpty():bad;
  assert WebsiteAlias.preset("https://www.google.com").equals("https://www.google.com/search?q={query}");
  assert WebsiteAlias.preset("https://www.google.com/maps").contains("/maps/search/");
  assert WebsiteAlias.preset("https://reddit.com").equals("https://www.reddit.com/search/?q={query}");
  assert WebsiteAlias.preset("https://www.youtube.com").contains("search_query=");
  assert WebsiteAlias.preset(page).isEmpty();
  assert WebsiteAlias.iconQuery(" IMDb ").equals("IMDb icon");
  assert WebsiteAlias.iconQuery("A & B").equals("A & B icon");
  assert WebsiteAlias.iconQuery("  ").isEmpty();
  String form="<form action='find' METHOD=get><input type='hidden' name='lang' value='en'>"+
    "<input type='hidden' name='secret' value='xyz'><input type=search name=terms></form>";
  String link=WebsiteAlias.form(page,form);
  assert link.equals(page+"find?lang=en&terms={query}"):link;
  assert AliasSearch.expand(link,"A & B").endsWith("terms=A%20%26%20B");
  assert WebsiteAlias.form(page,form.replace("get","post")).isEmpty();
  assert WebsiteAlias.form(page,form.replace("find","//other.org/find")).isEmpty();
  assert WebsiteAlias.form(page,"<form><input name=email></form>").isEmpty();
  assert WebsiteAlias.form(page,"<form action='/search'><input name='q'></form>").equals("https://example.com/search?q={query}");
  assert WebsiteAlias.openSearch(page,"<Url type='text/html' template='https://example.com/find?a=1&amp;q={searchTerms}'/>")
    .equals("https://example.com/find?a=1&q={query}");
  assert WebsiteAlias.validSearch("https://example.com/?q=%s");
  assert !WebsiteAlias.validSearch("spotify:search:{query}");
  assert !WebsiteAlias.validSearch("https://{query}.org/search");
  assert WebsiteAlias.resolve(page,"//elsewhere.com/icon.png").isEmpty();
  Map<String,WebsiteIconCandidate> icons=new LinkedHashMap<>();
  WebsiteIconCandidate.fromLink(icons,page,"<link rel='shortcut icon' href='/tiny.png' sizes='16x16'>");
  WebsiteIconCandidate.fromLink(icons,page,"<link rel='apple-touch-icon-precomposed' href='//cdn.example.net/icon.png' sizes='180x180'>");
  WebsiteIconCandidate.fromLink(icons,page,"<link rel=icon href='/large.png' sizes='32x32 256x256'>");
  WebsiteIconCandidate.fromLink(icons,page,"<link rel=icon href='/vector.svg?v=2' sizes='any'>");
  WebsiteIconCandidate.fromLink(icons,page,"<link rel=stylesheet href='/style.css'>");
  WebsiteIconCandidate.fromLink(icons,page,"<link rel=icon href='http://example.com/icon.png'>");
  List<WebsiteIconCandidate> ranked=WebsiteIconCandidate.ranked(icons);
  assert ranked.size()==3;
  assert ranked.get(0).url.equals("https://example.com/large.png");
  assert ranked.get(1).url.equals("https://cdn.example.net/icon.png");
  assert WebsiteIconCandidate.quality(192,192)>WebsiteIconCandidate.quality(32,32);
  assert WebsiteIconCandidate.quality(256,256)>WebsiteIconCandidate.quality(512,64);
  assert WebsiteIconCandidate.quality(1024,1024)==256;
  assert WebsiteIconCandidate.needsFallback(180);
  assert !WebsiteIconCandidate.needsFallback(192);
  assert WebsiteIconCandidate.sourceQuality("vector")==256;
  assert WebsiteIconCandidate.sourceQuality("32x32")==32;
  assert WebsiteIconCandidate.sourceQuality(null)==0;
  List<String> fallback=WebsiteIconCandidate.fallbackUrls("https://www.example.com/private/path?q=secret#fragment");
  assert fallback.size()==2;
  assert fallback.get(0).equals("https://icon.horse/icon/www.example.com/256/png?fallback=404");
  assert fallback.get(1).equals("https://a.favicon.im/www.example.com?larger=true&throw-error-on-404=true");
  for(String privatePage:new String[]{"https://localhost","https://192.168.0.1","https://intranet.local",
    "https://[::1]","https://intranet.internal","https://user@example.com","https://example.com.evil.test"})
   assert WebsiteIconCandidate.fallbackUrls(privatePage).isEmpty():privatePage;
  assert WebsiteAlias.decode(page+"\tExample\t"+link+"\tSGk=").manualIcon;
  assert WebsiteAlias.decode(new WebsiteAlias(page,"Example",link,"SGk=",true).encode()).manualIcon;
  assert !WebsiteAlias.decode(new WebsiteAlias(page,"Example",link,"SGk=",false).encode()).manualIcon;
  int[] dots=new int[GridSpec.COUNT];
  assert PanelState.aliasMatches(dots,4,-1);
  assert !PanelState.aliasMatches(dots,7,4);
  assert PanelState.aliasMatches(dots,4,4);
  assert PanelState.aliasMatches(dots,-1,GridSpec.HASH);
  assert dots[4]==4&&dots[7]==4&&dots[GridSpec.HASH]==4&&dots[0]==0;
  String key="website:1";
  WebsiteAlias site=new WebsiteAlias(page,"Example",link,"SGk=");
  Map<String,Object> prefs=new HashMap<>();
  prefs.put(key,site.encode());
  prefs.put("alias:app:demo",link);
  Map<String,Object> restored=LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(prefs)));
  WebsiteAlias copy=WebsiteAlias.decode((String)restored.get(key));
  assert copy.name.equals(site.name)&&copy.page.equals(page)&&copy.template.equals(link)&&copy.icon.equals(site.icon);
  assert restored.get("alias:app:demo").equals(link);
  prefs.put(key,"invalid");
  try{LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(prefs)));throw new AssertionError();}
  catch(IOException expected){}
  System.out.println("Website URLs, discovery, purple indicators and backup checks passed");
 }
}
