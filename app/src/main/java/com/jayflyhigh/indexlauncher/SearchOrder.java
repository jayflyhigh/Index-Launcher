package com.jayflyhigh.indexlauncher;
final class SearchOrder {
 static final int BOTH=-1;
 static boolean includesContacts(int scope,String query){
  return scope==1||(scope==BOTH&&!query.isEmpty());
 }
 // Ranked entries are best first. Reverse each group for bottom-up reading.
 static void appendGroup(java.util.List<Object> rows,String title,java.util.List<?> ranked){
  if(ranked.isEmpty())return;
  if(title!=null)rows.add(title);
  for(int i=ranked.size()-1;i>=0;i--)rows.add(ranked.get(i));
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
