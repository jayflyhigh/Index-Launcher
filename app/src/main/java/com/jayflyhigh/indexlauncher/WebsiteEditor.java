package com.jayflyhigh.indexlauncher;

import android.content.*;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.io.InputStream;
import java.util.UUID;
import static android.view.View.*;

final class WebsiteEditor {
 static final int PICK_ICON=73;
 private final AliasSettings owner;
 private final Home home;
 private final Home.Entry existing;
 private final LinearLayout body,details;
 private final EditText address,name,url;
 private final TextView status,lookup,reset,save,upload,searchIcon;
 private final ImageView image;
 private String page="",suggestion="",icon="";
 private int revision,iconRevision;
 private boolean manualIcon;
 private String savedKey,savedRecord,refreshKey,refreshRecord;
 private int dp(int value){return home.dp(value);}
 private EditText input(String hint,boolean multi){
  EditText e=owner.input(hint);
  e.setContentDescription(hint);
  e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI|
   InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS|(multi?InputType.TYPE_TEXT_FLAG_MULTI_LINE:0));
  e.setSingleLine(!multi);
  if(multi){e.setMinLines(2);e.setMaxLines(5);}
  e.setBackground(home.shape(0xff202329,12));
  e.setPadding(dp(12),dp(12),dp(12),dp(12));e.setTextDirection(TEXT_DIRECTION_LTR);
  return e;
 }
 WebsiteEditor(AliasSettings owner,Home.Entry existing,LinearLayout editor){
  this.owner=owner;home=owner.home;this.existing=existing;
  ScrollView scroll=new ScrollView(home);
  body=home.box(true);body.setPadding(dp(14),dp(12),dp(14),dp(14));
  body.setBackground(home.shape(home.ROW,16));
  body.addView(home.text("Website URL",17,home.WHITE),-1,dp(40));
  address=input("https://example.com",false);
  body.addView(address,-1,dp(52));
  address.setImeOptions(EditorInfo.IME_ACTION_GO|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
  address.setOnEditorActionListener((v,id,event)->{find();return true;});
  body.addView(new Space(home),1,dp(10));
  lookup=home.action("Continue",v->find());body.addView(lookup,-1,dp(48));
  status=owner.note("Index checks the website for a search URL and icon when you continue.",home.MUTED);
  body.addView(status,-1,-2);
  details=home.box(true);body.addView(details,-1,-2);
  LinearLayout iconLine=home.box(false);iconLine.setGravity(Gravity.TOP);
  image=new ImageView(home);LinearLayout.LayoutParams imageParams=home.lp(dp(48),dp(48));
  imageParams.topMargin=dp(2);iconLine.addView(image,imageParams);
  iconLine.addView(new Space(home),dp(14),1);
  upload=home.action("Upload icon",v->uploadIcon());
  LinearLayout iconButtons=home.box(true);
  iconButtons.addView(upload,-1,dp(52));
  searchIcon=home.action("Search for icon",v->searchForIcon());
  LinearLayout.LayoutParams refreshParams=home.lp(-1,dp(52));refreshParams.topMargin=dp(6);
  iconButtons.addView(searchIcon,refreshParams);
  iconLine.addView(iconButtons,new LinearLayout.LayoutParams(0,-2,1));
  details.addView(iconLine,-1,-2);
  details.addView(home.text("Website name",17,home.WHITE),-1,dp(46));
  name=input("Website name",false);name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});
  details.addView(name,-1,dp(52));
  LinearLayout label=home.box(false);home.grow(label,home.text("Search URL",17,home.WHITE));
  reset=home.action("Use default",v->urlDefault());label.addView(reset,dp(110),dp(42));
  details.addView(label,-1,dp(62));
  url=input("https://example.com/search?q={query}",true);
  details.addView(url,-1,-2);
  details.addView(owner.note("Put {query} where your search text goes. Review the link before saving. Website searches open in your browser.",home.MUTED),-1,-2);
  scroll.addView(body,-1,-2);home.grow(editor,scroll);
  save=home.action("Save",v->save());
  LinearLayout.LayoutParams lp=home.lp(-1,dp(52));lp.topMargin=dp(12);editor.addView(save,lp);
  if(existing!=null){
   WebsiteAlias site=existing.website;
   page=site.page;address.setText(page);name.setText(site.name);url.setText(site.template);
   icon=site.icon;manualIcon=site.manualIcon;home.bindAppIcon(image,existing);
   suggestion=WebsiteAlias.preset(page);
   lookup.setText("Check website again");
   status.setText("Your saved search URL stays in place unless you edit it or choose Use default.");
   TextView remove=home.action("Remove from Lookup",v->owner.save(existing.id,null));
   home.bg(remove,0xff472830,13);remove.setTextColor(home.theme.foreground(0xffffb8bc));
   details.addView(remove,-1,dp(50));
  }
  reset.setVisibility(suggestion.isEmpty()?GONE:VISIBLE);
  visible(existing!=null);
  address.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable s){
    revision++;lookup.setEnabled(true);visible(false);lookup.setText("Continue");
    status.setText("Continue to check this website.");
   }
  });
 }
 private void visible(boolean on){
  details.setVisibility(on?VISIBLE:GONE);save.setVisibility(on?VISIBLE:GONE);
 }
 private void urlDefault(){url.setText(suggestion);url.setSelection(url.length());}
 private boolean active(){return !home.isDestroyed()&&home.aliasPage==owner&&owner.websiteEditor==this;}
 private void uploadIcon(){
  if(!active())return;
  Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
  try{home.startActivityForResult(pick,PICK_ICON);}
  catch(ActivityNotFoundException|SecurityException error){home.toast("Cannot open the image picker");}
 }
 private void searchForIcon(){
  String next=WebsiteAlias.normalize(address.getText().toString());
  if(next.isEmpty()||!next.equals(page)){address.setError("Check the website address first");return;}
  String label=name.getText().toString().trim();
  if(label.isEmpty())label=WebsiteAlias.label(page);
  home.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(name.getWindowToken(),0);
  int token=revision;
  new WebsiteIconPicker(home,next,label,icon,chosen->{
   if(!active()||token!=revision||!page.equals(next))return;
   if(chosen.equals(icon)&&manualIcon)return;
   Bitmap bitmap=WebsiteLookup.bitmap(chosen);
   if(bitmap==null){home.toast("Cannot read this icon");return;}
   // Explicitly chosen icons must never be overwritten by automatic discovery.
   iconRevision++;manualIcon=true;icon=chosen;image.setImageBitmap(bitmap);
   // Existing saved websites can apply an icon immediately, without saving
   // unrelated unsaved name or URL edits. New websites save with their icon.
   if(existing!=null&&existing.website.page.equals(page)){
    String saved=home.prefs.getString(existing.id,null);
    WebsiteAlias previous=saved==null?null:WebsiteAlias.decode(saved);
    if(previous!=null&&previous.page.equals(page)){
     home.prefs.edit().putString(existing.id,new WebsiteAlias(previous.page,previous.name,previous.template,chosen,true).encode()).apply();
     home.load();
    }
   }
   home.toast("Icon applied");
  },this::uploadIcon);
 }
 private void find(){
  String next=WebsiteAlias.normalize(address.getText().toString());
  if(next.isEmpty()){address.setError("Enter a website address, for example reddit.com");return;}
  home.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(address.getWindowToken(),0);
  boolean changed=!page.equals(next);
  page=next;
  if(changed){
   iconRevision++;manualIcon=false;icon="";name.setText(WebsiteAlias.label(page));
   image.setImageResource(android.R.drawable.ic_menu_compass);url.setText("");
  }
  suggestion=WebsiteAlias.preset(page);
  if(url.length()==0&&!suggestion.isEmpty())urlDefault();
  reset.setVisibility(suggestion.isEmpty()?GONE:VISIBLE);
  visible(true);lookup.setText("Check website again");
  status.setText("Checking for a search URL and icon… You can also enter your own.");
  int token=++revision,iconToken=iconRevision;
  final int initialQuality=WebsiteLookup.quality(icon);
  final boolean canReplace=!manualIcon;
  refreshKey=null;refreshRecord=null;
  if(existing!=null&&existing.website.page.equals(next)&&canReplace){
   String record=home.prefs.getString(existing.id,null);
   WebsiteAlias stored=record==null?null:WebsiteAlias.decode(record);
   if(stored!=null&&stored.page.equals(next)&&!stored.manualIcon){
    refreshKey=existing.id;refreshRecord=record;
   }
  }
  lookup.setEnabled(false);
  home.sites.execute(()->{
   WebsiteLookup result=new WebsiteLookup();result.lookup(next);
   String firstIcon=result.icon,template=result.template;
   int bestQuality=Math.max(initialQuality,WebsiteLookup.quality(firstIcon));
   boolean searching=canReplace&&WebsiteIconCandidate.needsFallback(bestQuality)&&
    !WebsiteIconCandidate.fallbackDomain(next).isEmpty();
   home.runOnUiThread(()->applyLookup(token,iconToken,template,firstIcon,searching,false));
   if(searching){
    String better=new WebsiteLookup().fallback(next,bestQuality);
    home.runOnUiThread(()->applyLookup(token,iconToken,template,better,false,true));
   }
  });
 }
 private void applyLookup(int token,int iconToken,String template,String found,
                          boolean searching,boolean finalFallback){
  if(token!=revision||home.isDestroyed())return;
  boolean mayApply=iconToken==iconRevision&&!manualIcon;
  int newQuality=mayApply?WebsiteLookup.quality(found):0;
  // Both stages can complete after Save or after leaving an existing editor.
  // Only update the icon of the exact, unchanged record; never recreate a
  // removed site, overwrite a later edit or replace a newly uploaded image.
  String key=savedKey!=null?savedKey:refreshKey;
  String expected=savedKey!=null?savedRecord:refreshRecord;
  if(newQuality>0&&key!=null&&expected!=null&&expected.equals(home.prefs.getString(key,null))){
   WebsiteAlias previous=WebsiteAlias.decode(expected);
   if(previous!=null&&!previous.manualIcon&&
      newQuality>WebsiteLookup.quality(previous.icon)){
    String updated=new WebsiteAlias(previous.page,previous.name,previous.template,found).encode();
    home.prefs.edit().putString(key,updated).apply();
    if(savedKey!=null)savedRecord=updated;
    else refreshRecord=updated;
    home.load();
   }
  }
  if(savedKey!=null||!active())return;
  lookup.setEnabled(!searching);
  suggestion=template;
  reset.setVisibility(suggestion.isEmpty()?GONE:VISIBLE);
  if(url.length()==0&&!suggestion.isEmpty())urlDefault();
  boolean improved=newQuality>WebsiteLookup.quality(icon);
  if(improved){
   Bitmap bitmap=WebsiteLookup.bitmap(found);
   if(bitmap!=null){icon=found;manualIcon=false;image.setImageBitmap(bitmap);}
  }
  String message=suggestion.isEmpty()?"No default found. Enter the search URL.":"Default available. Review or edit the search URL.";
  if(searching)message+=" Searching for a sharper icon in the background…";
  else if(icon.isEmpty())message+=" No icon found. You can upload one.";
  else if(finalFallback)message+=improved?" Sharper icon applied.":" Best available icon kept.";
  status.setText(message);
 }
 void picked(Uri uri){
  if(uri==null||!"content".equals(uri.getScheme()))return;
  int token=++iconRevision;upload.setEnabled(false);save.setEnabled(false);upload.setText("Loading icon…");
  home.worker.execute(()->{
   String result="";
   try(InputStream in=home.getContentResolver().openInputStream(uri)){
    result=new WebsiteLookup().uploaded(in);
   }catch(Exception ignored){}
   final String encoded=result;
   Bitmap bitmap=WebsiteLookup.bitmap(encoded);
   home.runOnUiThread(()->{
    if(!active())return;
    upload.setEnabled(true);save.setEnabled(true);upload.setText("Upload icon");
    if(token!=iconRevision)return;
    if(bitmap==null){home.toast("Cannot read this image. Try a PNG or JPEG.");return;}
    manualIcon=true;icon=encoded;image.setImageBitmap(bitmap);
   });
  });
 }
 private void save(){
  String label=name.getText().toString().trim(),link=url.getText().toString().trim();
  if(label.isEmpty()){name.requestFocus();name.setError("Enter a website name");return;}
  if(!WebsiteAlias.validSearch(link)){url.requestFocus();url.setError("Enter an HTTP or HTTPS search URL with {query}");return;}
  String id=existing==null?WebsiteAlias.PREFIX+UUID.randomUUID():existing.id;
  WebsiteAlias record=new WebsiteAlias(page,label,link,icon,manualIcon);
  if(WebsiteAlias.decode(record.encode())==null){home.toast("Check your website details");return;}
  savedKey=id;savedRecord=record.encode();
  owner.save(id,savedRecord);
 }
}
