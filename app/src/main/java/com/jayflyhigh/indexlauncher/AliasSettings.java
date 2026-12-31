package com.jayflyhigh.indexlauncher;

import android.graphics.drawable.Drawable;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;
import static android.view.View.*;

final class AliasSettings extends BaseAdapter {
 final Home home;
 final boolean websites,quickAdd;
 WebsiteEditor websiteEditor;
 final String heading;
 private final ArrayList<Home.Entry> apps=new ArrayList<>();
 private final Map<String,String> defaults=new HashMap<>();
 private final EditText filter;
 private final LinearLayout picker;
 private final ListView list;
 private final TextView count;
 private LinearLayout editor;

 AliasSettings(Home home,boolean websites){this(home,websites,false);}
 AliasSettings(Home home,boolean websites,boolean quickAdd){
  this.websites=websites;this.quickAdd=quickAdd;
  heading=websites?"Lookup Websites":"Lookup Apps";
  this.home=home;
  picker=home.box(true);
  picker.setPadding(0,dp(6),0,0);
  picker.setFocusableInTouchMode(true);
  picker.addView(title(heading,"Done",v->close()),-1,dp(72));
  LinearLayout find=home.box(false);
  find.setBackground(home.shape(home.ROW,26));
  filter=input(websites?"Find a website":"Find an app");
  Home.LookupButton lookup=home.new LookupButton();
  lookup.setContentDescription(websites?"Find a website":"Find an app");
  lookup.setOnClickListener(v->{
   filter.requestFocus();
   home.getSystemService(InputMethodManager.class).showSoftInput(filter,InputMethodManager.SHOW_IMPLICIT);
  });
  find.addView(lookup,dp(Home.LOOKUP_WIDTH),dp(48));
  filter.setSingleLine();
  filter.setImeOptions(EditorInfo.IME_ACTION_DONE|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
  home.grow(find,filter);
  TextView clear=home.text("×",25,home.WHITE);
  clear.setGravity(Gravity.CENTER);clear.setVisibility(GONE);
  clear.setContentDescription("Clear search");
  clear.setOnClickListener(v->filter.setText(""));
  find.addView(clear,dp(48),-1);
  picker.addView(find,-1,dp(52));
  if(websites){
   LinearLayout.LayoutParams add=home.lp(-1,dp(50));add.topMargin=dp(12);
   picker.addView(home.action("+ Add Website",v->edit(null)),add);
  }
  count=home.text("",14,home.MUTED);
  count.setPadding(dp(4),0,0,0);
  picker.addView(count,-1,dp(44));
  list=new ListView(home);
  list.setDivider(null);list.setDividerHeight(dp(8));
  list.setSelector(home.shape(0x22ffffff,16));list.setDrawSelectorOnTop(true);
  list.setAdapter(this);
  list.setOnItemClickListener((parent,row,index,id)->edit(apps.get(index)));
  home.grow(picker,list);
  filter.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable s){
    clear.setVisibility(s.length()==0?GONE:VISIBLE);
    reload();list.setSelection(0);
   }
  });
 }
 private int dp(int n){return home.dp(n);}
 private LinearLayout title(String heading,String action,OnClickListener click){
  LinearLayout top=home.box(false);
  TextView label=home.text(heading,22,home.WHITE);
  label.setAutoSizeTextTypeUniformWithConfiguration(14,22,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  home.grow(top,label);
  top.addView(home.action(action,click),dp(80),dp(44));
  return top;
 }
 EditText input(String hint){
  EditText field=new EditText(home);
  field.setTextSize(16);field.setBackground(null);field.setPadding(0,0,0,0);
  field.setTextColor(home.WHITE);field.setHintTextColor(home.MUTED);
  field.setHint(hint);
  return field;
 }
 void show(){
  home.settingsPage.setVisibility(GONE);
  home.root.setVisibility(GONE);
  home.safe.addView(picker,-1,-1);
  picker.requestFocus();
  home.updatePanel();
  reload();
  if(quickAdd&&websites)edit(null);
 }
 private void hideKeyboard(){
  home.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(picker.getWindowToken(),0);
 }
 void back(){
  if(editor==null||quickAdd&&websites){close();return;}
  hideKeyboard();
  home.safe.removeView(editor);editor=null;websiteEditor=null;
  picker.setVisibility(VISIBLE);picker.requestFocus();
 }
 void close(){
  hideKeyboard();
  if(editor!=null)home.safe.removeView(editor);
  home.safe.removeView(picker);
  home.aliasPage=null;
  if(quickAdd){
   home.settingsPage.setVisibility(GONE);
   home.root.setVisibility(VISIBLE);
  }else home.settingsPage.setVisibility(VISIBLE);
  home.updatePanel();
  home.safe.requestApplyInsets();
 }
 void iconLoaded(String id,Drawable icon){
  home.setIcon(list.findViewWithTag(id),icon);
  if(editor!=null)home.setIcon(editor.findViewWithTag(id),icon);
 }
 private int appGeneration;
 void appsChanged(){
  appGeneration++;
  defaults.clear();
  reload();
 }
 void reload(){
  int generation=appGeneration;
  String q=home.fold(filter.getText().toString());
  apps.clear();
  if(websites){
   for(Home.Entry e:home.all)if(e.website!=null&&(e.norm.contains(q)||home.fold(e.website.page).contains(q)))apps.add(e);
   count.setText(!home.ready?"Loading websites…":apps.isEmpty()?(q.isEmpty()?"Add a website to get started":"No matching websites"):
    apps.size()+(apps.size()==1?" saved website":" saved websites"));
   notifyDataSetChanged();return;
  }
  int saved=0;
  for(Home.Entry e:home.all){
   if(e.app==null||!(e.norm.contains(q)||home.fold(e.original).contains(q)))continue;
   if(home.prefs.contains("alias:"+e.id))saved++;
   apps.add(e);
  }
  apps.sort(Comparator.comparing(e->!home.prefs.contains("alias:"+e.id)));
  count.setText(!home.ready?"Loading apps…":apps.isEmpty()?"No matching apps":
   apps.size()+(apps.size()==1?" app":" apps")+"   •   "+saved+" saved");
  notifyDataSetChanged();
  // Resolve package-specific links off the UI thread before displaying availability.
  List<Home.Entry> pending=new ArrayList<>();
  for(Home.Entry app:apps){
   String pkg=app.app.getPackageName();
   if(AliasSearch.packages().contains(pkg)&&!defaults.containsKey(pkg)){
    defaults.put(pkg,null);
    pending.add(app);
   }
  }
  if(!pending.isEmpty())home.worker.execute(()->{
   Map<String,String> found=new HashMap<>();
   for(Home.Entry app:pending)found.put(app.app.getPackageName(),suggestion(app));
   home.runOnUiThread(()->{
    if(home.aliasPage!=this||home.isDestroyed()||generation!=appGeneration)return;
    defaults.putAll(found);notifyDataSetChanged();
   });
  });
 }
 public int getCount(){return apps.size();}
 public Home.Entry getItem(int i){return apps.get(i);}
 public long getItemId(int i){return i;}
 private LinearLayout appRow(Home.Entry app,boolean detail){
  LinearLayout row=home.box(false);
  row.setBackground(home.shape(home.ROW,16));
  row.setPadding(dp(14),dp(8),dp(14),dp(8));
  row.addView(home.appIcon(app),dp(42),dp(42));
  LinearLayout text=home.box(true);text.setGravity(Gravity.CENTER_VERTICAL);
  text.setPadding(dp(12),0,dp(8),0);
  text.addView(home.text(app.name,17,home.WHITE),-1,dp(25));
  String saved=websites?app.website.template:home.prefs.getString("alias:"+app.id,null);
  String pkg=websites?app.website.page:app.app.getPackageName();
  String link=defaults.get(pkg);
  String subtitle=detail?pkg:saved!=null?"Saved  ·  "+saved:
   !TextUtils.isEmpty(link)?"Default available":link==null&&defaults.containsKey(pkg)?"Checking…":"Custom URL";
  text.addView(home.text(subtitle,13,!detail&&saved!=null?home.accent:home.MUTED),-1,dp(21));
  home.grow(row,text);
  if(!detail)row.addView(home.text("›",26,home.MUTED),dp(16),-1);
  return row;
 }
 public View getView(int i,View old,ViewGroup parent){
  LinearLayout row=appRow(getItem(i),false);
  row.setLayoutParams(new AbsListView.LayoutParams(-1,dp(70)));
  return row;
 }
 TextView note(String value,int color){
  TextView t=home.text(value,14,color);
  t.setSingleLine(false);t.setEllipsize(null);t.setLineSpacing(dp(3),1);
  t.setPadding(0,dp(10),0,dp(10));
  return t;
 }
 private String suggestion(Home.Entry app){
  return AliasSearch.suggest(app.app.getPackageName(),url->{
   try{return home.aliasIntent(app,url).resolveActivity(home.getPackageManager())!=null;}
   catch(SecurityException ignored){return false;}
  });
 }
 private void edit(Home.Entry app){
  hideKeyboard();
  picker.setVisibility(GONE);
  editor=home.box(true);
  editor.setFocusableInTouchMode(true);
  editor.setPadding(0,dp(6),0,0);
  editor.addView(title(heading,"Cancel",v->back()),-1,dp(72));
  if(websites){
   websiteEditor=new WebsiteEditor(this,app,editor);
   home.safe.addView(editor,-1,-1);editor.requestFocus();return;
  }
  ScrollView scroll=new ScrollView(home);
  LinearLayout body=home.box(true);
  body.addView(appRow(app,true),-1,dp(72));
  body.addView(new Space(home),1,dp(14));
  LinearLayout card=home.box(true);
  card.setPadding(dp(16),dp(12),dp(16),dp(8));
  card.setBackground(home.shape(home.ROW,16));
  String key="alias:"+app.id;
  String saved=home.prefs.getString(key,null);
  String cached=defaults.get(app.app.getPackageName());
  String suggested=cached==null?suggestion(app):cached;
  LinearLayout label=home.box(false);
  home.grow(label,home.text("Search URL",17,home.WHITE));
  EditText url=input("https://example.com/search?q={query}");
  url.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  url.setMinLines(2);url.setMaxLines(5);url.setGravity(Gravity.START|Gravity.TOP);
  url.setBackground(home.shape(0xff202329,12));url.setPadding(dp(12),dp(12),dp(12),dp(12));
  url.setTextDirection(TEXT_DIRECTION_LTR);
  url.setText(saved==null?suggested:saved);
  url.setContentDescription("Search URL for "+app.name);
  if(!suggested.isEmpty()){
   TextView reset=home.action("Use default",v->{url.setText(suggested);url.setSelection(url.length());});
   label.addView(reset,dp(108),dp(42));
  }
  card.addView(label,-1,dp(48));
  card.addView(new Space(home),1,dp(6));
  card.addView(url,-1,-2);
  String help=saved!=null?"Edit the saved URL to change how this app searches.":
   suggested.isEmpty()?"No matching search link found. Enter a URL this app can open.":
   "Suggested for "+app.name+". Save it as is or edit the URL.";
  card.addView(note(help+" The launcher replaces {query} with your search text.",home.MUTED),-1,-2);
  body.addView(card,-1,-2);
  body.addView(note("Tap Lookup beside "+app.name+" in Apps search or your letter favorites.",home.MUTED),-1,-2);
  if(saved!=null){
   TextView remove=home.action("Remove from Lookup",v->save(key,null));
   home.bg(remove,0xff472830,13);remove.setTextColor(0xffffb8bc);
   body.addView(remove,-1,dp(50));
  }
  scroll.addView(body,-1,-2);home.grow(editor,scroll);
  LinearLayout.LayoutParams bottom=home.lp(-1,dp(52));bottom.topMargin=dp(12);
  editor.addView(home.action("Save",v->{
   String value=url.getText().toString().trim();
   if(!AliasSearch.valid(value)){
    url.requestFocus();url.setError("Enter a valid search URL with {query} where your search goes.");return;
   }
   save(key,value);
  }),bottom);
  home.safe.addView(editor,-1,-1);
  editor.requestFocus();
 }
 void save(String key,String value){
  home.prefs.edit().putString(key,value).apply();
  if(websites){
   home.all.removeIf(e->e.id.equals(key));
   if(value!=null)home.all.add(home.new Entry(key,WebsiteAlias.decode(value)));
   home.all.sort(Comparator.comparing(e->e.norm));
   home.load();
  }
  if(quickAdd){
   int letter=home.letter;
   if(value!=null){
    String id=websites?key:key.substring("alias:".length());
    for(Home.Entry entry:home.all)if(entry.id.equals(id)){
     letter=entry.initial<0?GridSpec.HASH:entry.initial;
     break;
    }
   }
   close();
   home.showChoice(new PanelState.Choice(letter,0));
   return;
  }
  back();reload();home.refresh();
 }
}
