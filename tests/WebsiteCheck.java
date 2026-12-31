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
  assert WebsiteAlias.googleImages(" A & B ").equals("https://www.google.com/search?udm=2&tbm=isch&q=A%20%26%20B%20icon");
  assert WebsiteAlias.googleImageSearch("YouTube red logo & PNG").endsWith("q=YouTube%20red%20logo%20%26%20PNG");
  assert WebsiteAlias.googleImageSearch("icon").endsWith("q=icon");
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
  List<String> picker=WebsiteIconCandidate.pickerUrls("https://www.example.com/path?private=1");
  assert picker.size()==4&&picker.get(2).equals("https://www.google.com/s2/favicons?domain=www.example.com&sz=256");
  assert picker.get(3).equals("https://icons.duckduckgo.com/ip3/www.example.com.ico");
  assert WebsiteIconCandidate.logoTitle("File:Rotten Tomatoes logo.svg","Rotten Tomatoes");
  assert WebsiteIconCandidate.logoTitle("File:Reddit Icon.svg","Reddit");
  assert !WebsiteIconCandidate.logoTitle("File:Reddit office photo.jpg","Reddit");
  assert !WebsiteIconCandidate.logoTitle("File:Example logo.svg","X");
  assert WebsiteIconCandidate.logoTitle("File:X logo.svg","X");
  assert WebsiteIconCandidate.commonsQuery("YouTube",12).contains("gsroffset=12");
  assert WebsiteIconCandidate.commonsQuery("YouTube",12).contains("gsrnamespace=6");
  assert WebsiteIconCandidate.publicDomain("CC0 1.0");
  assert WebsiteIconCandidate.publicDomain("Public domain");
  assert !WebsiteIconCandidate.publicDomain("CC BY-SA 4.0");
  assert fallback.get(0).equals("https://icon.horse/icon/www.example.com/256/png?fallback=404");
  assert fallback.get(1).equals("https://a.favicon.im/www.example.com?larger=true&throw-error-on-404=true");
  for(String privatePage:new String[]{"https://localhost","https://192.168.0.1","https://intranet.local",
    "https://[::1]","https://intranet.internal","https://user@example.com","https://example.com.evil.test"})
   assert WebsiteIconCandidate.fallbackUrls(privatePage).isEmpty():privatePage;
  assert WebsiteAlias.decode(page+"\tExample\t"+link+"\tSGk=").manualIcon;
  assert WebsiteAlias.decode(new WebsiteAlias(page,"Example",link,"SGk=",true).encode()).manualIcon;
  assert !WebsiteAlias.decode(new WebsiteAlias(page,"Example",link,"SGk=",false).encode()).manualIcon;
  // Same artwork at different sizes should keep the higher-quality option.
  int[] blue=new int[WebsiteIconChoice.SAMPLE*WebsiteIconChoice.SAMPLE];
  int[] nearBlue=blue.clone(),green=blue.clone(),clearBlue=blue.clone(),clearGreen=blue.clone();
  Arrays.fill(blue,0xff135bcd);Arrays.fill(nearBlue,0xff145ace);Arrays.fill(green,0xff15b538);
  Arrays.fill(clearBlue,0x00135bcd);Arrays.fill(clearGreen,0x0015b538);
  for(int i=0;i<32;i++){clearBlue[i]=0xff135bcd;clearGreen[i]=0xff135bcd;}
  List<WebsiteIconChoice> choices=new ArrayList<>();
  WebsiteIconChoice small=new WebsiteIconChoice("small",32,32,blue);
  WebsiteIconChoice hd=new WebsiteIconChoice("large",256,256,nearBlue);
  WebsiteIconChoice other=new WebsiteIconChoice("other",128,128,green);
  assert WebsiteIconChoice.merge(choices,small);
  assert WebsiteIconChoice.merge(choices,other);
  assert WebsiteIconChoice.merge(choices,hd);
  assert choices.size()==2&&choices.get(0)==hd&&choices.get(1)==other;
  assert !WebsiteIconChoice.merge(choices,small);
  assert !WebsiteIconChoice.merge(choices,new WebsiteIconChoice("identical",256,256,blue));
  assert hd.resolution().equals("256 × 256");
  assert new WebsiteIconChoice("transparentA",64,64,clearBlue).sameArt(
   new WebsiteIconChoice("transparentB",64,64,clearGreen));
  assert !new WebsiteIconChoice("wide",256,64,blue).sameArt(hd);
  for(int i=0;i<40;i++){
   int[] sig=new int[blue.length];Arrays.fill(sig,0xff000000|(i*4<<16)|((i%5)*50<<8)|((i%3)*80));
   WebsiteIconChoice.merge(choices,new WebsiteIconChoice("choice"+i,96,96,sig));
  }
  assert choices.size()<=WebsiteIconChoice.LIMIT;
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
