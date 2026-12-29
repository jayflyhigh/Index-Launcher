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
  check(0,"","amap,map,maps,zoom");check(1,"","amy,brad,mark");
  check(0,"m","map,maps,amap,zoom");check(0,"ma","map,maps,amap");
  check(0,"map","map,maps,amap");check(0,"maps","maps");check(0,"mark","");
  check(1,"ma","mark");check(1,"m","mark,amy");check(1,"904","amy,mark");
  check(1,"1234","mark");check(0,"904","");check(1,"zoom","");
  check(SearchOrder.BOTH,"ma","map,maps,mark,amap");
  check(SearchOrder.BOTH,"904","amy,mark");
  check(SearchOrder.BOTH,"","amap,map,maps,zoom");
  assert !SearchOrder.includesContacts(SearchOrder.BOTH,"");
  assert SearchOrder.includesContacts(SearchOrder.BOTH,"m");
  assert SearchOrder.includesContacts(1,"");
  assert SearchOrder.sectionHeight(400,1,12,62,7,true)==62;
  assert SearchOrder.sectionHeight(400,12,1,62,7,true)==338;
  assert SearchOrder.sectionHeight(400,12,0,62,7,true)==338;
  for(int d:new int[]{1,2,3,4})for(int h=0;h<=960*d;h++)
   for(int n:new int[]{0,1,2,3,100})for(int m:new int[]{0,1,2,3,100}){
    int row=62*d,gap=7*d;
    int apps=SearchOrder.sectionHeight(h,n,m,row,gap,true);
    int contacts=SearchOrder.sectionHeight(h,m,n,row,gap,false);
    assert apps+contacts<=h;
    assert apps==0||(apps+gap)%(row+gap)==0;
    assert contacts==0||(contacts+gap)%(row+gap)==0;
    if(h>=2*row&&n>0&&m>0)assert apps>=row&&contacts>=row;
    if(h>=row&&(n==0||m==0)&&n+m>0)assert apps+contacts>=row;
   }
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
  System.out.println("Search checks passed");
 }
}
