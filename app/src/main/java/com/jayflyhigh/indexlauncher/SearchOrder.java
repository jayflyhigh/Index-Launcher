package com.jayflyhigh.indexlauncher;
import java.util.regex.Pattern;
final class SearchOrder {
 private static final Pattern SEPARATORS=Pattern.compile("[\\s\\p{Zs}().-]");
 private static final Pattern NUMBER=Pattern.compile("\\+?[0-9]+");
 private static final Pattern NANP=Pattern.compile("1?[2-9][0-9]{2}[2-9][0-9]{6}");
 // Keep extensions, pause/wait sequences and service codes distinct.
 static String numberKey(String raw,String normalized){
  String compact=SEPARATORS.matcher(raw).replaceAll("");
  if(!NUMBER.matcher(compact).matches())return compact.isEmpty()?raw:compact;
  if(normalized!=null&&normalized.startsWith("+")&&NUMBER.matcher(normalized).matches())return normalized;
  if(NANP.matcher(compact).matches())return (compact.length()==10?"+1":"+")+compact;
  return compact;
 }
 static String displayName(String original,String custom){
  String trimmed=custom.trim();
  return trimmed.isEmpty()?original:trimmed;
 }
 static int rank(int mode,int type,String name,String phone,String q,String digits){
  if(type!=mode)return -1;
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
