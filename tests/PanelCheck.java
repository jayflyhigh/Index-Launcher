package com.jayflyhigh.indexlauncher;
class PanelCheck {
 public static void main(String[] args){
  for(int i=0;i<26;i++)assert PanelState.holdKey(i).equals("hold:"+(char)('A'+i));
  assert PanelState.holdKey(GridSpec.HASH).equals("hold:#");
  assert PanelState.assignmentRank(0,1,"app:b","app:b")==0;
  assert PanelState.assignmentRank(0,0,"app:a",null)==1;
  assert PanelState.assignmentRank(0,1,"app:b",null)==2;
  String first="app:maps",second="app:music";
  assert PanelState.appTap(false,false,null,first)==PanelState.AppTap.LAUNCH;
  assert PanelState.appTap(true,false,null,first)==PanelState.AppTap.STAR;
  assert PanelState.canStar(true,false);
  assert !PanelState.canStar(false,false);
  assert !PanelState.canStar(true,true);
  for(boolean editing:new boolean[]{true,false}){
   assert PanelState.appTap(editing,editing,first,second)==PanelState.AppTap.SELECT;
   assert PanelState.appTap(editing,editing,second,first)==PanelState.AppTap.SELECT;
  }
  assert PanelState.appTap(false,false,second,new String(second))==PanelState.AppTap.DISMISS;
  assert PanelState.appTap(true,true,second,new String(second))==PanelState.AppTap.DISMISS;
  // A removed or renamed shortcut target must not make the next tap change favorites.
  assert PanelState.appTap(true,true,null,first)==PanelState.AppTap.SELECT;
  assert PanelState.resultOutline(0,false)==0xff91edba;
  assert PanelState.resultOutline(1,false)==0xff72deff;
  assert PanelState.resultOutline(2,false)==0;
  for(int type=0;type<=2;type++)assert PanelState.resultOutline(type,true)==0;
  for(int letter=0;letter<=GridSpec.HASH;letter++){
   assert !PanelState.lookupHeader(false,letter,true);
   assert !PanelState.lookupHeader(false,letter,false);
   assert PanelState.lookupHeader(true,letter,true);
  }
  assert PanelState.lookupHeader(false,-1,true);
  assert !PanelState.lookupHeader(false,-1,false);
  assert PanelState.lookupHeader(true,-1,true);
  for(int flags=0;flags<32;flags++){
   boolean lookup=(flags&1)!=0,search=(flags&2)!=0,scoped=(flags&4)!=0,ready=(flags&8)!=0,empty=(flags&16)!=0;
   for(int letter=-1;letter<=GridSpec.HASH;letter++)
    assert PanelState.canAddLookup(lookup,search,scoped,ready,letter,empty)==(flags==25&&letter>=0);
  }
  // Long press only edits live, saved app/website results in Lookup.
  for(int flags=0;flags<8;flags++){
   boolean lookup=(flags&1)!=0,saved=(flags&2)!=0,visible=(flags&4)!=0;
   for(int type=0;type<=2;type++)
    assert PanelState.canEditLookup(lookup,type,saved,visible)==(flags==7&&type!=1);
  }
  assert PanelState.categoryLabel(0).equals("Apps");
  assert PanelState.categoryLabel(1).equals("Contacts");
  for(int letter=-1;letter<=GridSpec.COUNT;letter++){
   for(int flags=0;flags<16;flags++){
    assert PanelState.favoriteEditAvailable(letter,(flags&1)!=0,(flags&2)!=0,(flags&4)!=0,(flags&8)!=0)
      ==(letter>=0&&letter<GridSpec.COUNT&&flags==0);
   }
  }
  int hash=GridSpec.HASH;
  assert PanelState.dotY(PanelState.APP_DOT)==.13f;
  assert PanelState.dotY(PanelState.CONTACT_DOT)==.87f;
  assert PanelState.dotY(PanelState.ALIAS_DOT)==.87f;
  int[] dots=new int[GridSpec.COUNT];
  for(int key=0;key<=hash;key++){
   assert dots[key]==0;
   PanelState.markFavorite(dots,key,1);
   assert dots[key]==PanelState.CONTACT_DOT;
   PanelState.markFavorite(dots,key,0);
   PanelState.markFavorite(dots,key,0);
   assert dots[key]==3;
   dots[key]=0;
   PanelState.markFavorite(dots,key,0);
   assert dots[key]==PanelState.APP_DOT;
  }
  PanelState.markFavorite(dots,-1,0);
  for(int f=0;f<16;f++)assert PanelState.canAddHere((f&1)!=0,(f&2)!=0,(f&4)!=0,(f&8)!=0)==(f==11);
  for(String name:new String[]{"1Password","+1 555","@home","#work","🎉 Party","½ Price"}){
   assert PanelState.initial(name,name)==hash;
  }
  assert PanelState.initial("Émile","emile")==4;
  assert PanelState.initial("東京","東京")!=hash;
  assert PanelState.initial("{Test","{test")==hash;
  assert !PanelState.matches(hash,hash,false,false);
  assert PanelState.matches(hash,hash,true,false);
  assert PanelState.matches(hash,hash,false,true);
  assert !PanelState.matches(hash,0,false,true);
  assert !PanelState.matches(0,0,false,false);
  assert PanelState.matches(0,0,true,false);
  // The neutral home is still empty; only the editor exposes the full list,
  // including unindexed names, numbers, symbols, and non-favorites.
  for(int initial=-1;initial<=hash;initial++){
   for(boolean favorite:new boolean[]{false,true}){
    assert PanelState.matches(-1,initial,true,favorite);
    assert !PanelState.matches(-1,initial,false,favorite);
    for(int key=0;key<=hash;key++){
     assert PanelState.matches(key,initial,true,favorite)==(key==initial);
     assert PanelState.matches(key,initial,false,favorite)==(key==initial&&favorite);
    }
   }
  }
  PanelState.Choice home=new PanelState.Choice(-1,1);
  assert home.mode==0;
  for(int letter=0;letter<=hash;letter++){
   PanelState.Choice apps=home.tap(letter),contacts=apps.tap(letter);
   assert apps.letter==letter&&apps.mode==0&&contacts.letter==letter&&contacts.mode==1;
   assert !PanelState.canHoldToEdit(home.letter,letter,false,false,false);
   assert PanelState.canHoldToEdit(apps.letter,letter,false,false,false);
   assert !PanelState.canHoldToEdit(apps.letter,letter,true,false,false);
   assert !PanelState.canHoldToEdit(apps.letter,letter,false,true,false);
   assert !PanelState.canHoldToEdit(apps.letter,letter,false,false,true);
   assert !PanelState.canHoldToEdit(apps.letter,(letter+1)%GridSpec.COUNT,false,false,false);
   assert apps.preview(letter)==apps&&contacts.preview(letter)==contacts;
   assert contacts.tap(letter).letter==letter&&contacts.tap(letter).mode==0;
   PanelState.Choice pending=home.toggleEditor();
   assert pending.letter==-1&&pending.mode==1&&home.mode==0;
   assert pending.toggleEditor().mode==0;
   assert pending.tap(letter).mode==1&&pending.tap(letter).letter==letter;
   PanelState.Choice editor=contacts;
   for(int n=0;n<1000;n++){
    editor=editor.toggleEditor();
    assert editor.mode==n%2&&editor.letter==letter;
   }
   assert contacts.mode==1&&contacts.letter==letter;
   for(int n=0;n<1000;n++){
    editor=editor.tap(letter);
    assert editor.mode==n%2&&editor.letter==letter;
   }
   for(int k=0;k<=hash;k++)if(k!=letter){
    for(PanelState.Choice current:new PanelState.Choice[]{apps,contacts}){
     PanelState.Choice preview=current.preview(k),next=current.tap(k);
     assert preview.letter==k&&preview.mode==current.mode;
     assert next.letter==k&&next.mode==current.mode;
     assert next.tap(k).mode!=current.mode&&next.tap(k).letter==k;
    }
   }
  }
  // Both the beginning and end of a tap must have a visible keyboard.
  for(int flags=0;flags<128;flags++){
   assert PanelState.switchOnTap((flags&1)==0,(flags&2)!=0,(flags&4)==0,(flags&8)==0,(flags&16)!=0,(flags&32)!=0,
     (flags&64)!=0?500:120,500)==(flags==0);
  }
  assert PanelState.reopenOnTap(true,false,false,120,500);
  assert !PanelState.reopenOnTap(true,true,false,120,500);
  assert !PanelState.reopenOnTap(false,false,false,120,500);
  assert !PanelState.reopenOnTap(true,false,true,120,500);
  assert !PanelState.reopenOnTap(true,false,false,500,500);
  assert PanelState.switchOnSpace(true,false,true,0," ");
  int spaceCategory=0;
  String query="";
  for(int i=0;i<4;i++){
   if(PanelState.switchOnSpace(true,false,true,query.length()," "))spaceCategory=GridSpec.nextMode(spaceCategory);
   assert query.isEmpty()&&spaceCategory==(i+1)%2;
  }
  assert !PanelState.switchOnSpace(true,false,true,"New".length()," ");
  assert !PanelState.switchOnSpace(true,false,false,0," ");
  assert !PanelState.switchOnSpace(false,false,true,0," ");
  assert !PanelState.switchOnSpace(true,true,true,0," ");
  assert !PanelState.switchOnSpace(true,false,true,1," ");
  assert !PanelState.switchOnSpace(true,false,true,6," ");
  for(String input:new String[]{"","  "," Google Maps","Google Maps","a","\t","\n","\u00a0"})
   assert !PanelState.switchOnSpace(true,false,true,0,input);
  PanelState.SearchKeyboard keyboard=new PanelState.SearchKeyboard();
  assert !keyboard.open()&&!keyboard.requestHide();
  keyboard.requestShow();assert !keyboard.open();
  assert keyboard.observe(true)&&keyboard.open();
  assert keyboard.requestHide()&&!keyboard.open();
  assert !keyboard.requestHide()&&!keyboard.observe(true)&&!keyboard.open();
  assert !keyboard.observe(false)&&!keyboard.open();
  keyboard.requestShow();assert !keyboard.open();
  assert keyboard.observe(true)&&keyboard.open();
  assert keyboard.observe(false)&&!keyboard.open(); // system Back
  keyboard.requestShow();assert keyboard.requestHide()&&!keyboard.open(); // drag before IME opens
  assert !keyboard.observe(false)&&!keyboard.open();
  keyboard.requestShow();assert keyboard.observe(true)&&keyboard.open();
  System.out.println("Panel checks passed");
 }
}
