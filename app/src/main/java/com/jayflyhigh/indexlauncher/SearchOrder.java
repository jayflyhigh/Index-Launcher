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
 // Only try a correction if normal search returned nothing. Keep numeric queries literal.
 static boolean canSuggest(String q){
  if(q.length()<4)return false;
  for(int i=0;i<q.length();i++)if(!Character.isLetter(q.charAt(i)))return false;
  return true;
 }
 // Compare against the name or its prefix using a single edit, without a distance matrix.
 static int suggestionRank(String name,String q){
  int n=q.length(),m=name.length();
  if(m<n-1)return -1;
  int i=0;
  while(i<n&&i<m&&q.charAt(i)==name.charAt(i))i++;
  if(i==n)return -1;
  boolean replace=m>=n&&name.regionMatches(i+1,q,i+1,n-i-1);
  boolean swap=m>=n&&i+1<n&&q.charAt(i)==name.charAt(i+1)&&q.charAt(i+1)==name.charAt(i)
      &&name.regionMatches(i+2,q,i+2,n-i-2);
  boolean missing=m>=n+1&&name.regionMatches(i+1,q,i,n-i);
  boolean extra=(m==n-1||n>=5)&&name.regionMatches(i,q,i+1,n-i-1);
  if(((replace||swap)&&m==n)||(missing&&m==n+1)||(extra&&m==n-1))return 3;
  return replace||swap||missing||extra?4:-1;
 }
 static int visibleTop(int top,int rowHeight,int viewport){
  return Math.max(0,Math.min(top,viewport-rowHeight));
 }
 static int index(boolean search,int count,int row){return search?count-1-row:row;}
}
