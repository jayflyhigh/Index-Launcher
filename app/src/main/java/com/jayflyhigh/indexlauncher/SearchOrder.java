package com.jayflyhigh.indexlauncher;
final class SearchOrder {
 static final int BOTH=-1;
 static boolean includesContacts(int scope,String query){
  return scope==1||(scope==BOTH&&!query.isEmpty());
 }
 // Allocate entire rows. Apps get the odd slot unless contacts need it more.
 static int sectionHeight(int available,int count,int other,int row,int gap,boolean apps){
  if(count==0||available<row)return 0;
  int slots=(available+(other>0?2:1)*gap)/(row+gap);
  int share=other==0?slots:(slots+(count>other||count==other&&apps?1:0))/2;
  int rows=Math.min(count,Math.max(share,slots-other));
  return Math.max(0,rows*(row+gap)-gap);
 }
 static String displayName(String original,String custom){
  String trimmed=custom.trim();
  return trimmed.isEmpty()?original:trimmed;
 }
 static int rank(int mode,int type,String name,String phone,String q,String digits){
  if(type==1?!includesContacts(mode,q):mode==1)return -1;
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
