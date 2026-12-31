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
 private final TextView status,lookup,reset,save,upload,refreshIcon;
 private final ImageView image;
 private String page="",suggestion="",icon="";
 private int revision,iconRevision;
 private boolean manualIcon;
 private String savedKey,savedRecord;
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
  LinearLayout iconLine=home.box(false);
  image=new ImageView(home);iconLine.addView(image,dp(48),dp(48));
  iconLine.addView(new Space(home),dp(14),1);
  upload=home.action("Upload icon",v->{
   Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
   try{home.startActivityForResult(pick,PICK_ICON);}
   catch(ActivityNotFoundException|SecurityException error){home.toast("Cannot open the image picker");}
  });
  home.grow(iconLine,upload);details.addView(iconLine,-1,dp(52));
  refreshIcon=home.action("Find HD icon",v->find(true));
  details.addView(refreshIcon,-1,dp(46));refreshIcon.setVisibility(GONE);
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
   refreshIcon.setVisibility(manualIcon?VISIBLE:GONE);
   suggestion=WebsiteAlias.preset(page);
   lookup.setText("Check website again");
   status.setText("Your saved search URL stays in place unless you edit it or choose Use default.");
   TextView remove=home.action("Remove from Lookup",v->owner.save(existing.id,null));
   home.bg(remove,0xff472830,13);remove.setTextColor(0xffffb8bc);
   details.addView(remove,-1,dp(50));
  }
  reset.setVisibility(suggestion.isEmpty()?GONE:VISIBLE);
  visible(existing!=null);
  address.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable s){
    revision++;lookup.setEnabled(true);refreshIcon.setEnabled(true);visible(false);lookup.setText("Continue");
    status.setText("Continue to check this website.");
   }
  });
 }
 private void visible(boolean on){
  details.setVisibility(on?VISIBLE:GONE);save.setVisibility(on?VISIBLE:GONE);
 }
 private void urlDefault(){url.setText(suggestion);url.setSelection(url.length());}
 private boolean active(){return !home.isDestroyed()&&home.aliasPage==owner&&owner.websiteEditor==this;}
 private void find(){find(false);}
 private void find(boolean replaceManual){
  String next=WebsiteAlias.normalize(address.getText().toString());
  if(next.isEmpty()){address.setError("Enter a website address, for example reddit.com");return;}
  home.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(address.getWindowToken(),0);
  boolean changed=!page.equals(next);
  page=next;
  if(changed){
   iconRevision++;manualIcon=false;icon="";refreshIcon.setVisibility(GONE);name.setText(WebsiteAlias.label(page));
   image.setImageResource(android.R.drawable.ic_menu_compass);url.setText("");
  }
  suggestion=WebsiteAlias.preset(page);
  if(url.length()==0&&!suggestion.isEmpty())urlDefault();
  reset.setVisibility(suggestion.isEmpty()?GONE:VISIBLE);
  visible(true);lookup.setText("Check website again");
  status.setText("Checking for a search URL and icon… You can also enter your own.");
  int token=++revision,iconToken=iconRevision;
  lookup.setEnabled(false);refreshIcon.setEnabled(false);
  home.sites.execute(()->{
   WebsiteLookup result=new WebsiteLookup();result.lookup(next);
   Bitmap bitmap=WebsiteLookup.bitmap(result.icon);
   home.runOnUiThread(()->{
    if(token!=revision||home.isDestroyed())return;
    // A preset can be saved before its icon arrives. Never overwrite a later
    // edit, a manually selected image, or an alias that has been removed.
    if(savedKey!=null){
     if(bitmap!=null&&savedRecord.equals(home.prefs.getString(savedKey,null))){
      WebsiteAlias previous=WebsiteAlias.decode(savedRecord);
      if(previous!=null&&iconToken==iconRevision&&(!previous.manualIcon||replaceManual)&&
       WebsiteLookup.quality(result.icon)>WebsiteLookup.quality(previous.icon)){
       WebsiteAlias updated=new WebsiteAlias(previous.page,previous.name,previous.template,result.icon);
       home.prefs.edit().putString(savedKey,updated.encode()).apply();
       home.load();
      }
     }
     return;
    }
    if(!active())return;
    lookup.setEnabled(true);refreshIcon.setEnabled(true);
    suggestion=result.template;
    reset.setVisibility(suggestion.isEmpty()?GONE:VISIBLE);
    if(url.length()==0&&!suggestion.isEmpty())urlDefault();
    boolean improved=bitmap!=null&&iconToken==iconRevision&&(!manualIcon||replaceManual)&&
      WebsiteLookup.quality(result.icon)>WebsiteLookup.quality(icon);
    if(improved){
     icon=result.icon;manualIcon=false;refreshIcon.setVisibility(GONE);image.setImageBitmap(bitmap);
    }
    status.setText((suggestion.isEmpty()?"No default found. Enter the search URL.":"Default available. Review or edit the search URL.")+
     (icon.isEmpty()?" No icon found. You can upload one.":replaceManual&&!improved?" No sharper icon found; kept your current icon.":""));
   });
  });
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
    manualIcon=true;icon=encoded;refreshIcon.setVisibility(VISIBLE);image.setImageBitmap(bitmap);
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
