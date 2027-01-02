package com.jayflyhigh.indexlauncher;
final class PanelState {
 static String holdKey(int key){
  if(key<0||key>=GridSpec.COUNT)throw new IllegalArgumentException();
  return "hold:"+(key==GridSpec.HASH?"#":String.valueOf((char)('A'+key)));
 }
 static int assignmentRank(int letter,int initial,String id,String current){
  return id.equals(current)?0:letter==initial?1:2;
 }
 static int initial(String name,String folded){
  if(name.isEmpty()||!Character.isLetter(name.codePointAt(0)))return GridSpec.HASH;
  if(folded.isEmpty())return -1;
  int key=folded.charAt(0)-'a';
  return key>=0&&key<26?key:-1;
 }
 static boolean matches(int key,int initial,boolean edit,boolean favorite){
  // With no letter chosen, the editor includes every item in the current category.
  if(key<0)return edit;
  return key==initial&&(edit||favorite);
 }
 // Lookup cards keep their original neutral styling, including scoped Lookup.
 static int resultOutline(int type,boolean lookup){
  return lookup?0:type==0?0xff91edba:type==1?0xff72deff:0;
 }
 static boolean canAddLookup(boolean lookup,boolean searching,boolean scoped,boolean ready,int letter,boolean empty){
  return lookup&&!searching&&!scoped&&ready&&letter>=0&&empty;
 }
 // A saved app or website can be edited from any visible Lookup result,
 // including searches and scoped Lookup; contacts and normal app rows cannot.
 static boolean canEditLookup(boolean lookup,int type,boolean saved,boolean visible){
  return lookup&&saved&&visible&&(type==0||type==2);
 }
 static boolean lookupHeader(boolean searching,int letter,boolean empty){
  return searching||(letter<0&&empty);
 }
 static final int APP_DOT=1,CONTACT_DOT=2,ALIAS_DOT=4;
 // Center the app indicator above the glyph, contact and Lookup below.
 static float dotY(int category){return category==APP_DOT?.13f:.87f;}
 static boolean aliasMatches(int[] dots,int initial,int letter){
  int key=initial>=0&&initial<dots.length?initial:GridSpec.HASH;
  dots[key]|=ALIAS_DOT;
  return letter<0||letter==key;
 }
 static void markFavorite(int[] dots,int initial,int type){
  if(initial>=0&&initial<dots.length)dots[initial]|=type==0?APP_DOT:CONTACT_DOT;
 }
 static String categoryLabel(int mode){return mode==0?"Apps":"Contacts";}
 static boolean favoriteEditAvailable(int letter,boolean editing,boolean searching,boolean lookup,boolean scoped){
  return letter>=0&&letter<GridSpec.COUNT&&!editing&&!searching&&!lookup&&!scoped;
 }
 static boolean canHoldToEdit(int selected,int pressed,boolean editing,boolean aliases,boolean moved){
  return pressed>=0&&selected==pressed&&!editing&&!aliases&&!moved;
 }
 static boolean canAddHere(boolean browsing,boolean ready,boolean permissionNeeded,boolean empty){
  return browsing&&ready&&!permissionNeeded&&empty;
 }
 enum AppTap { LAUNCH, STAR, SELECT, DISMISS }
 static boolean canStar(boolean edit,boolean locked){return edit&&!locked;}
 static AppTap appTap(boolean edit,boolean locked,String current,String tapped){
  if(locked&&current==null)return AppTap.SELECT;
  if(current!=null)return current.equals(tapped)?AppTap.DISMISS:AppTap.SELECT;
  return edit?AppTap.STAR:AppTap.LAUNCH;
 }
 // A preview never advances the cycle. Only a completed tap can do that.
 static final class Choice {
  final int letter,mode;
  Choice(int letter,int mode){this(letter,mode,false);}
  Choice(int letter,int mode,boolean editing){
   this.letter=letter;
   this.mode=letter<0&&!editing?0:mode;
  }
  Choice toggleEditor(){return new Choice(letter,GridSpec.nextMode(mode),true);}
  // A new letter keeps the current category in favorites and in the editor.
  Choice preview(int key){return key==letter?this:new Choice(key,mode);}
  Choice tap(int key){
   return key==letter?new Choice(key,GridSpec.nextMode(mode)):preview(key);
  }
 }
 /** Actual IME visibility is separate from an asynchronous show/hide request. */
 static final class SearchKeyboard {
  private boolean visible,opening,hiding;
  boolean open(){return visible&&!hiding;}
  boolean observe(boolean next){
   boolean before=open();
   visible=next;
   if(next)opening=false;
   else hiding=false;
   return before!=open();
  }
  void requestShow(){hiding=false;opening=!visible;}
  boolean requestHide(){
   if(hiding||!visible&&!opening)return false;
   hiding=true;opening=false;return true;
  }
 }
 static boolean switchOnSpace(boolean searching,boolean alias,boolean keyboardOpen,int length,CharSequence input){
  return searching&&!alias&&keyboardOpen&&length==0&&input!=null&&input.length()==1&&input.charAt(0)==' ';
 }
 static boolean switchOnTap(boolean searching,boolean alias,boolean keyboardAtDown,boolean keyboardAtUp,boolean moved,boolean selecting,long elapsed,int timeout){
  return searching&&!alias&&keyboardAtDown&&keyboardAtUp&&!moved&&!selecting&&elapsed<timeout;
 }
 static boolean reopenOnTap(boolean typing,boolean keyboardAtDown,boolean moved,long elapsed,int timeout){
  return typing&&!keyboardAtDown&&!moved&&elapsed<timeout;
 }
}
