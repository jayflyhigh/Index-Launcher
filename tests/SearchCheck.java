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
  for(int n:new int[]{0,1,2,15,500})for(int m:new int[]{0,1,3,20,1000}){
   List<Object> rows=new ArrayList<>();
   List<Integer> contacts=new ArrayList<>(),apps=new ArrayList<>();
   for(int i=0;i<n;i++)contacts.add(10000+i);
   for(int i=0;i<m;i++)apps.add(i);
   SearchOrder.appendGroup(rows,"Contacts",contacts);
   SearchOrder.appendGroup(rows,"Apps",apps);
   int pos=0;
   if(n>0)assert rows.get(pos++).equals("Contacts");
   for(int i=n-1;i>=0;i--)assert rows.get(pos++).equals(contacts.get(i));
   if(m>0)assert rows.get(pos++).equals("Apps");
   for(int i=m-1;i>=0;i--)assert rows.get(pos++).equals(apps.get(i));
   assert pos==rows.size();
   rows.clear();
   SearchOrder.appendGroup(rows,null,apps);
   assert rows.size()==m;
   if(m>0)assert rows.get(m-1).equals(0);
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
