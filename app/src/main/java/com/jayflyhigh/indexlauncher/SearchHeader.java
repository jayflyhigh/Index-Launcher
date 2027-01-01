package com.jayflyhigh.indexlauncher;

/** Copy and presentation state for the single search status card. */
final class SearchHeader {
 final String title,detail;
 final boolean empty;
 private SearchHeader(String title,String detail,boolean empty){
  this.title=title;this.detail=detail;this.empty=empty;
 }
 static SearchHeader create(int mode,boolean lookup,boolean ready,boolean needsContacts,int count,boolean hasQuery,boolean suggested,boolean webFallback){
  String category=lookup?"Lookup":mode==0?"Apps":"Contacts";
  if(needsContacts&&!lookup)return new SearchHeader(category,"Allow access to choose contacts",false);
  if(!ready)return new SearchHeader(category,"Loading…",false);
  if(count==0){
   String title=lookup?(hasQuery?"No matching Lookup entries":"No Lookup entries"):
     hasQuery?(mode==0?"No matching apps":"No matching contacts"):(mode==0?"No apps found":"No contacts found");
   String detail=hasQuery?(webFallback?"Press Enter to search the web":"Try another search"):
     lookup?"Add entries in Launcher Settings":"";
   return new SearchHeader(title,detail,true);
  }
  String detail=suggested?"Did you mean? · "+count+(count==1?" suggestion":" suggestions"):
   hasQuery?count+(count==1?" match":" matches"):lookup?count+(count==1?" search option":" search options"):count+" available";
  return new SearchHeader(category,detail,false);
 }
}
