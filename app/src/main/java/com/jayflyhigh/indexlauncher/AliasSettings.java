package com.jayflyhigh.indexlauncher;

import android.app.AlertDialog;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class AliasSettings extends BaseAdapter {
 private final Home home;
 private final ArrayList<Home.Entry> apps=new ArrayList<>();
 private final EditText filter;

 AliasSettings(Home home){
  this.home=home;
  filter=new EditText(home);
  filter.setSingleLine();
  filter.setHint("Find an app");
 }
 void show(){
  LinearLayout body=home.box(true);
  body.setPadding(home.dp(20),home.dp(8),home.dp(20),0);
  body.addView(filter,-1,-2);
  ListView list=new ListView(home);
  list.setAdapter(this);
  list.setOnItemClickListener((parent,row,index,id)->edit(apps.get(index)));
  body.addView(list,new LinearLayout.LayoutParams(-1,home.dp(360),1));
  filter.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable s){reload();list.setSelection(0);}
  });
  reload();
  AlertDialog dialog=new AlertDialog.Builder(home).setTitle("Alias Search").setView(body)
   .setPositiveButton("Done",null).create();
  dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
  dialog.show();
 }
 private void reload(){
  String q=home.fold(filter.getText().toString());
  apps.clear();
  for(Home.Entry e:home.all)if(e.app!=null&&(e.norm.contains(q)||home.fold(e.original).contains(q)))apps.add(e);
  apps.sort(Comparator.comparing(e->!home.prefs.contains("alias:"+e.id)));
  notifyDataSetChanged();
 }
 public int getCount(){return apps.size();}
 public Home.Entry getItem(int i){return apps.get(i);}
 public long getItemId(int i){return i;}
 public View getView(int i,View old,ViewGroup parent){
  Home.Entry app=getItem(i);
  LinearLayout row=home.box(true);
  row.setGravity(Gravity.START);
  row.setPadding(0,home.dp(10),0,home.dp(10));
  TextView name=new TextView(home);
  name.setText(app.name);name.setTextSize(17);name.setSingleLine();
  row.addView(name,-1,-2);
  TextView detail=new TextView(home);
  detail.setText(home.prefs.getString("alias:"+app.id,app.app.getPackageName()));
  detail.setSingleLine();detail.setEllipsize(TextUtils.TruncateAt.END);detail.setAlpha(.75f);
  row.addView(detail,-1,-2);
  return row;
 }
 private void edit(Home.Entry app){
  String key="alias:"+app.id;
  EditText url=new EditText(home);
  url.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
  url.setSingleLine();url.setHint("Search URL");
  url.setText(home.prefs.getString(key,""));url.setSelection(url.length());
  LinearLayout body=home.box(true);
  body.setPadding(home.dp(20),home.dp(8),home.dp(20),0);
  TextView help=new TextView(home);
  help.setText("Use a link this app can open. Put {query} where your search goes, or end the URL with = to append it.\n\nExample for YouTube\nhttps://www.youtube.com/results?search_query={query}\n\nAdd the app to your letter favorites to see its search icon.");
  body.addView(help,-1,-2);
  body.addView(url,-1,-2);
  AlertDialog.Builder builder=new AlertDialog.Builder(home).setTitle(app.name)
   .setNegativeButton("Cancel",null).setPositiveButton("Save",null);
  if(home.prefs.contains(key))builder.setNeutralButton("Remove",(dialog,id)->save(key,null));
  ScrollView scroll=new ScrollView(home);scroll.addView(body);
  AlertDialog dialog=builder.setView(scroll).show();
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   String value=url.getText().toString().trim();
   if(!AliasSearch.valid(value)){url.setError("Enter a valid search link, such as https://example.com/search?q={query}");return;}
   save(key,value);dialog.dismiss();
  });
 }
 private void save(String key,String value){
  home.prefs.edit().putString(key,value).apply();
  reload();home.refresh();
 }
}
