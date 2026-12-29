package com.jayflyhigh.indexlauncher;
final class SearchOrder {
 static final int BOTH=-1;
 // A short category gives its unused space to the longer list.
 static int sectionHeight(int available,int count,int other,int row,int gap){
  int want=Math.max(0,count*(row+gap)-gap);
  int sibling=Math.max(0,other*(row+gap)-gap);
  return Math.min(want,Math.max(available/2,available-sibling));
 }
 static String displayName(String original,String custom){
  String trimmed=custom.trim();
  return trimmed.isEmpty()?original:trimmed;
 }
 static int rank(int mode,int type,String name,String phone,String q,String digits){
  if(mode!=BOTH&&type!=mode)return -1;
  if(q.isEmpty()||name.equals(q))return 0;
  boolean number=type==1&&!digits.isEmpty();
  if(number&&phone.equals(digits))return 0;
  if(name.startsWith(q)||(number&&phone.startsWith(digits)))return 1;
  if(name.contains(q)||(number&&phone.contains(digits)))return 2;
  return -1;
 }
 static int visibleTop(int top,int rowHeight,int viewport){
  return Math.max(0,Math.min(top,viewport-rowHeight));
 }
 static int index(boolean search,int count,int row){return search?count-1-row:row;}
}
