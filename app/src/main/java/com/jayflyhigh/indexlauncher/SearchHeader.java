package com.jayflyhigh.indexlauncher;

/** Search status text and Two-Tone category colors. */
final class SearchHeader {
 final String title,detail;
 final boolean empty;
 private SearchHeader(String title,String detail,boolean empty){
  this.title=title;this.detail=detail;this.empty=empty;
 }
 static boolean twoTone(boolean searching,boolean lookup,boolean scoped){
  return searching&&!lookup&&!scoped;
 }
 static String status(SearchHeader heading,int count,boolean suggested,boolean needsContacts){
  if(needsContacts||heading.empty)return "";
  return heading.detail.equals("Enter opens website")?heading.detail:suggested?count+(count==1?" suggestion":" suggestions"):heading.detail;
 }
 // These are fixed semantic tab faces; the neutral inactive face stays
 // identical to the selected wallpaper color whenever a picker is active.
 static int tabFace(int mode,boolean active,boolean light,int neutral){
  if(!active)return neutral|0xff000000;
  return light?(mode==0?0xffcdebdc:0xffcfe5fa):(mode==0?0xff20543d:0xff264f78);
 }
 static int contrastText(int face){
  return WallpaperPalette.contrast(0xff000000,face)>=WallpaperPalette.contrast(0xffffffff,face)?0xff000000:0xffffffff;
 }
 static int categoryAccent(int mode,int face,double minimum){
  int toward=contrastText(face);
  int ink=toward==0xff000000?(mode==0?0xff17452c:0xff153d76):(mode==0?0xff91edba:0xffa9cfff);
  // Never alter the face to make the label or edge readable.
  for(int i=0;i<32&&WallpaperPalette.contrast(ink,face)<minimum;i++)ink=WallpaperPalette.blend(ink,toward,.16);
  return WallpaperPalette.contrast(ink,face)>=minimum?ink:toward;
 }
 static SearchHeader create(int mode,boolean lookup,boolean ready,boolean needsContacts,int count,boolean hasQuery,boolean suggested,boolean webFallback){
  return create(mode,lookup,ready,needsContacts,count,hasQuery,suggested,webFallback,false);
 }
 static SearchHeader create(int mode,boolean lookup,boolean ready,boolean needsContacts,int count,boolean hasQuery,boolean suggested,boolean webFallback,boolean website){
  String category=lookup?"Lookup":mode==0?"Apps":"Contacts";
  if(needsContacts&&!lookup)return new SearchHeader(category,"Allow access to choose contacts",false);
  if(!ready)return new SearchHeader(category,website?"Enter opens website":"Loading…",false);
  if(count==0){
   String title=lookup?(hasQuery?"No matching Lookup entries":"No Lookup entries"):
     hasQuery?(mode==0?"No matching apps":"No matching contacts"):(mode==0?"No apps found":"No contacts found");
   String detail=hasQuery?(website?"Press Enter to open website":webFallback?"Press Enter to search the web":"Try another search"):
     lookup?"Add entries in Launcher Settings":"";
   return new SearchHeader(title,detail,true);
  }
  String detail=website?"Enter opens website":suggested?"Did you mean? · "+count+(count==1?" suggestion":" suggestions"):
   hasQuery?count+(count==1?" match":" matches"):lookup?count+(count==1?" search option":" search options"):count+" available";
  return new SearchHeader(category,detail,false);
 }
}
