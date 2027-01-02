package com.jayflyhigh.indexlauncher;

import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import static android.view.View.*;

// The launcher owns the explanations and choices. Android owns all grants.
final class LauncherSetup {
 private final Home home;
 private final SharedPreferences state;
 private final LinearLayout page,content;
 private final ScrollView scroll;
 private final TextView contacts,shade,defaultHome;
 private final int green=0xff91edba,blue=0xff72deff;
 private boolean fromSettings,restoreKeyboard;

 LauncherSetup(Home h){
  home=h;
  // Device-specific setup is separate from backup and restore.
  state=h.getSharedPreferences("launcher_setup",0);
  page=h.box(true);
  page.setBackgroundColor(home.theme.surface(0xff0a0b0d));
  page.setVisibility(GONE);
  scroll=new ScrollView(h);
  content=h.box(true);
  scroll.addView(content,-1,-2);
  h.grow(page,scroll);
  h.safe.addView(page,-1,-1);

  LinearLayout top=h.box(false);
  ImageView icon=new ImageView(h);
  icon.setImageDrawable(h.getApplicationInfo().loadIcon(h.getPackageManager()));
  top.addView(icon,h.dp(42),h.dp(42));
  TextView title=label("Index Launcher",23,h.WHITE);
  title.setTypeface(Typeface.DEFAULT_BOLD);
  title.setPadding(h.dp(12),0,0,0);
  top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  top.setPadding(0,h.dp(18),0,h.dp(10));
  content.addView(top,-1,-2);
  content.addView(label("Choose what to enable. You can change these options later in Launcher Settings.",15,h.MUTED),-1,-2);
  contacts=card("Contacts","Find people by name or number, see their photos and save favorite contacts.",blue,
    v->requestContacts());
  shade=card("Android notification panel","Swipe down anywhere on Home for At a glance. If the dashboard bell doesn’t open the Android panel, enable “Index Launcher notification panel” in Accessibility. It only opens the notification panel. It can’t read your screen or notifications.",blue,
    v->h.launch(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
  defaultHome=card("Default home app","Choose Index Launcher to open it when you press Home.",green,
    v->h.launch(new Intent(Settings.ACTION_HOME_SETTINGS)));
  TextView done=h.action("Done",v->close());
  done.setTextColor(0xff12251a);
  done.setTypeface(Typeface.DEFAULT_BOLD);
  h.bg(done,green,26);
  LinearLayout.LayoutParams params=h.lp(-1,h.dp(52));
  params.topMargin=h.dp(12);
  page.addView(done,params);
 }
 private TextView label(String value,int size,int color){
  TextView t=home.text(value,size,color);
  t.setSingleLine(false);t.setEllipsize(null);t.setLineSpacing(home.dp(2),1f);
  return t;
 }
 private TextView card(String title,String detail,int color,OnClickListener onClick){
  LinearLayout card=home.box(true);
  int pad=home.dp(16);
  card.setPadding(pad,pad,pad,home.dp(12));
  card.setBackground(home.shape(0xff202329,22));
  TextView name=label(title,17,home.WHITE);
  name.setTypeface(Typeface.DEFAULT_BOLD);
  card.addView(name,-1,-2);
  TextView body=label(detail,14,home.MUTED);
  body.setPadding(0,home.dp(6),0,home.dp(12));
  card.addView(body,-1,-2);
  TextView button=home.action("",onClick);
  button.setTextColor(home.theme.foreground(color));
  button.setSingleLine(false);
  button.setMinHeight(home.dp(48));
  button.setPadding(home.dp(8),home.dp(6),home.dp(8),home.dp(6));
  card.addView(button,-1,-2);
  LinearLayout.LayoutParams params=home.lp(-1,-2);
  params.topMargin=home.dp(12);
  content.addView(card,params);
  return button;
 }
 boolean visible(){return page.getVisibility()==VISIBLE;}
 void firstRun(){
  if(!state.getBoolean("shown",false)){
   show(false);
   state.edit().putBoolean("shown",true).apply();
  }
 }
 void show(boolean focusShade){
  if(visible())return;
  fromSettings=home.settingsPage.getVisibility()==VISIBLE;
  restoreKeyboard=home.field.hasFocus()&&(home.search||home.alias!=null);
  if(restoreKeyboard){
   home.field.clearFocus();
   ((android.view.inputmethod.InputMethodManager)home.getSystemService(Context.INPUT_METHOD_SERVICE))
      .hideSoftInputFromWindow(home.field.getWindowToken(),0);
  }
  home.root.setVisibility(GONE);
  home.setSettingsVisible(false);
  page.setVisibility(VISIBLE);
  home.updatePanel();
  refresh();
  scroll.post(()->scroll.scrollTo(0,focusShade?((View)shade.getParent()).getTop():0));
 }
 void close(){
  if(!visible())return;
  page.setVisibility(GONE);
  home.root.setVisibility(VISIBLE);
   if(fromSettings)home.setSettingsVisible(true);
  home.updatePanel();
  if(restoreKeyboard)home.focusSearch();
 }
 private boolean blocked(){
  return state.getBoolean("contactsAsked",false)&&
   !home.shouldShowRequestPermissionRationale(android.Manifest.permission.READ_CONTACTS);
 }
 void requestContacts(){
  if(home.allowed())return;
  if(blocked()){
   home.launch(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.fromParts("package",home.getPackageName(),null)));
   return;
  }
  home.requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS},1);
 }
 void contactsResult(int[] grants){
  if(grants.length!=0)state.edit().putBoolean("contactsAsked",true).apply();
  refresh();
 }
 private void status(TextView button,boolean active,String enabled,String action){
  button.setEnabled(!active);
  button.setText(active?"✓  "+enabled:action);
  button.setTextColor(home.theme.foreground(active?green:button==defaultHome?green:blue));
  home.bg(button,active?0xff293b33:button==defaultHome?0xff20543d:0xff264f78,14);
 }
 void refresh(){
  if(!visible())return;
  boolean granted=home.allowed();
  status(contacts,granted,"Contacts allowed",!granted&&blocked()?"Open app permissions":"Allow contacts");
  status(shade,ShadeService.connected(),"Panel shortcut enabled","Open accessibility settings");
  ResolveInfo current=home.getPackageManager().resolveActivity(
    new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
  boolean active=current!=null&&current.activityInfo!=null&&home.getPackageName().equals(current.activityInfo.packageName);
  status(defaultHome,active,"Default home app","Choose home app");
 }
}
