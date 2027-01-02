package com.jayflyhigh.indexlauncher;
import java.util.*;
class SearchCheck {
 static String[] names={"amap","amy","brad","map","maps","mark","zoom"};
 static int[] types={0,1,1,0,0,1,0};
 static String[] numbers={"","9045551200","3215551111","","","9045551234",""};
 static void check(int m,String q,String expected){
  List<Integer> matches=new ArrayList<>();
  int[] rank=new int[names.length];
  for(int i=0;i<names.length;i++){
   rank[i]=SearchOrder.rank(m,types[i],names[i],numbers[i],q,q.replaceAll("[^0-9]",""));
   if(rank[i]>=0)matches.add(i);
  }
  matches.sort(Comparator.comparingInt(i->rank[i]));
  List<String> bottomUp=new ArrayList<>();
  for(int row=matches.size()-1;row>=0;row--)bottomUp.add(names[matches.get(SearchOrder.index(true,matches.size(),row))]);
  if(!String.join(",",bottomUp).equals(expected))throw new AssertionError(bottomUp);
 }
 public static void main(String[] args){
  String key="+19045551234";
  for(String number:new String[]{"9045551234","904-555-1234","(904) 555.1234","1 904 555 1234","+1 (904) 555-1234","+1 904 555 1234"})
   assert SearchOrder.numberKey(number,null).equals(key):number;
  assert SearchOrder.numberKey("020 7946 0123","+442079460123").equals(SearchOrder.numberKey("+44 20 7946 0123",null));
  for(String other:new String[]{"9045551234,55","9045551234;1","*9045551234#","9045551234 ext 1"})
   assert !SearchOrder.numberKey(other,key).equals(key);
  assert !SearchOrder.numberKey("904-555-1235",null).equals(key);
  assert !SearchOrder.numberKey("+449045551234",null).equals(key);
  check(0,"","amap,map,maps,zoom");check(1,"","amy,brad,mark");
  check(0,"m","map,maps,amap,zoom");check(0,"ma","map,maps,amap");
  check(0,"map","map,maps,amap");check(0,"maps","maps");check(0,"mark","");
  check(1,"ma","mark");check(1,"m","mark,amy");check(1,"904","amy,mark");
  check(1,"1234","mark");check(0,"904","");check(1,"zoom","");
  check(GridSpec.nextMode(0),"ma","mark");
  check(GridSpec.nextMode(1),"ma","map,maps,amap");
  for(String q:new String[]{"yotube","yuotube","youutube","youtibe","youtubee"}){
   assert SearchOrder.canSuggest(q);
   assert SearchOrder.suggestionRank("youtube",q)==3:q;
  }
  assert SearchOrder.suggestionRank("jamiemorgan","jamiee")==4;
  assert SearchOrder.suggestionRank("youtube","yutibe")==-1;
  assert SearchOrder.suggestionRank("maps","mark")==-1;
  assert !SearchOrder.canSuggest("ma")&&!SearchOrder.canSuggest("9045551234");
  assert !SearchOrder.canSuggest("ma1k");
  String index="indexlauncher";
  assert SearchOrder.rank(0,0,index,"","index","")==1;
  assert SearchOrder.rank(0,0,index,"","launcher","")==2;
  assert SearchOrder.rank(0,0,index,"",index,"")==0;
  assert SearchOrder.rank(1,0,index,"","index","")==-1;
  int initial=PanelState.initial("Index Launcher",index);
  assert initial==8&&PanelState.matches(8,initial,true,false);
  assert PanelState.matches(8,initial,false,true);
  String renamed=SearchOrder.displayName("Maps","  Travel  ");
  assert renamed.equals("Travel");
  assert PanelState.initial(renamed,"travel")==19;
  assert SearchOrder.rank(0,0,"travel","","trav","")==1;
  assert SearchOrder.displayName("Maps","  ").equals("Maps");
  assert PanelState.initial(SearchOrder.displayName("Maps","1 Map"),"1map")==GridSpec.HASH;
  // Keep middle rows fixed and move a clipped bottom row only as far as needed.
  assert SearchOrder.visibleTop(125,62,300)==125;
  assert SearchOrder.visibleTop(270,62,300)==238;
  assert SearchOrder.visibleTop(-15,62,300)==0;
  assert SearchOrder.visibleTop(20,62,40)==0;
  for(int i=0;i<100;i++)assert SearchOrder.index(true,100,SearchOrder.index(true,100,i))==i;
  assert SearchOrder.index(false,5,0)==0;
  for(int mode=0;mode<2;mode++){
   SearchHeader h=SearchHeader.create(mode,false,true,false,42,false,false,false);
   assert !h.empty&&h.title.equals(mode==0?"Apps":"Contacts")&&h.detail.equals("42 available");
   h=SearchHeader.create(mode,false,true,false,1,true,false,false);
   assert !h.empty&&h.detail.equals("1 match");
   h=SearchHeader.create(mode,false,true,false,0,true,false,true);
   assert h.empty&&h.title.equals(mode==0?"No matching apps":"No matching contacts");
   assert h.detail.equals("Press Enter to search the web");
   h=SearchHeader.create(mode,false,true,false,0,false,false,false);
   assert h.empty&&h.title.equals(mode==0?"No apps found":"No contacts found")&&h.detail.isEmpty();
   h=SearchHeader.create(mode,false,false,false,0,true,false,false);
   assert !h.empty&&h.detail.equals("Loading…");
  }
  SearchHeader h=SearchHeader.create(1,false,true,true,0,true,false,true);
  assert !h.empty&&h.title.equals("Contacts")&&h.detail.startsWith("Allow");
  h=SearchHeader.create(0,true,true,false,0,false,false,false);
  assert h.empty&&h.title.equals("No Lookup entries");
  h=SearchHeader.create(0,true,true,false,0,true,false,true);
  assert h.empty&&h.title.equals("No matching Lookup entries")&&h.detail.equals("Press Enter to search the web");
  h=SearchHeader.create(0,false,true,false,3,true,true,false);
  assert !h.empty&&h.detail.equals("Did you mean? · 3 suggestions");
  assert SearchHeader.twoTone(true,false,false);
  assert !SearchHeader.twoTone(false,false,false);
  assert !SearchHeader.twoTone(true,true,false);
  assert !SearchHeader.twoTone(true,false,true);
  assert SearchHeader.status(h,3,true,false).equals("3 suggestions");
  assert SearchHeader.status(SearchHeader.create(0,false,true,false,0,true,false,true),0,false,false).isEmpty();
  assert SearchHeader.status(SearchHeader.create(1,false,false,false,0,false,false,false),0,false,false).equals("Loading…");
  int colors=0;
  for(int r=0;r<256;r+=17)for(int g=0;g<256;g+=17)for(int b=0;b<256;b+=17){
   int seed=0xff000000|r<<16|g<<8|b;
   int green=SearchHeader.categoryAccent(0,seed,3.1);
   int blue=SearchHeader.categoryAccent(1,seed,3.1);
   assert green!=blue:"category stripe colors collapsed";
   assert WallpaperPalette.contrast(green,seed)>=3.1&&WallpaperPalette.contrast(blue,seed)>=3.1;
   for(int mode=0;mode<2;mode++)for(boolean light:new boolean[]{false,true}){
    int inactive=SearchHeader.tabFace(mode,false,light,seed);
    assert inactive==seed:"inactive tab must preserve picked RGB";
    assert WallpaperPalette.contrast(SearchHeader.categoryAccent(mode,inactive,4.5),inactive)>=4.5;
    int active=SearchHeader.tabFace(mode,true,light,seed);
    assert WallpaperPalette.contrast(SearchHeader.contrastText(active),active)>=4.5;
    assert WallpaperPalette.contrast(SearchHeader.categoryAccent(mode,active,3.1),active)>=3.1;
    assert active!=SearchHeader.tabFace(1-mode,true,light,seed);
   }
   colors++;
  }
  System.out.println("Search, search prompt and "+colors+" Two-Tone contrast cases passed");
 }
}
