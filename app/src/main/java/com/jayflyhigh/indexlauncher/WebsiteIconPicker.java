package com.jayflyhigh.indexlauncher;

import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.text.InputType;
import android.view.inputmethod.*;
import android.webkit.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import static android.view.View.*;

/** In-launcher Google Images and progressive direct-site icon picker. */
final class WebsiteIconPicker {
 private final Home home;
 private final String page,current,label;
 private final Consumer<String> selected;
 private final Runnable upload;
 private final List<WebsiteIconChoice> choices=new ArrayList<>();
 private final Map<String,Bitmap> previews=new HashMap<>();
 private final ExecutorService workers=Executors.newFixedThreadPool(4);
 private final ExecutorService imageWorker=Executors.newSingleThreadExecutor();
 private final TextView status,retry,googleTab,websiteTab,back,forward,go;
 private final EditText query;
 private final LinearLayout browserBar;
 private final WebView images;
 private boolean googleMode=true,applying,googleLoading;
 private String googleError="";
 private final GridView grid;
 private final BaseAdapter adapter;
 private AlertDialog dialog;
 private int attempt,pending;
 private boolean closed;
 private int dp(int n){return home.dp(n);}
 WebsiteIconPicker(Home home,String page,String label,String current,Consumer<String> selected,Runnable upload){
  this.home=home;this.page=page;this.current=current;this.label=label;this.selected=selected;this.upload=upload;
  LinearLayout content=home.box(true);
  content.setPadding(dp(8),dp(6),dp(8),dp(6));
  // Focus the container until the user explicitly wants to edit a search.
  content.setFocusableInTouchMode(true);
  LinearLayout tabs=home.box(false);tabs.setPadding(0,dp(4),0,dp(4));
  googleTab=home.action("Google Images",v->showMode(true));styleAction(googleTab);
  websiteTab=home.action("Website icons",v->showMode(false));styleAction(websiteTab);
  home.grow(tabs,googleTab);tabs.addView(new Space(home),dp(8),1);home.grow(tabs,websiteTab);
  content.addView(tabs,-1,dp(44));
  browserBar=home.box(false);browserBar.setGravity(Gravity.CENTER_VERTICAL);
  back=home.action("‹",v->navigate(-1));styleAction(back);back.setContentDescription("Go back");
  forward=home.action("›",v->navigate(1));styleAction(forward);forward.setContentDescription("Go forward");
  browserBar.addView(back,dp(40),dp(44));
  browserBar.addView(new Space(home),dp(4),1);browserBar.addView(forward,dp(40),dp(44));
  browserBar.addView(new Space(home),dp(6),1);
  query=new EditText(home);query.setSingleLine(true);query.setTextSize(14);query.setTextColor(home.WHITE);
  query.setHint("Search images");query.setHintTextColor(home.MUTED);query.setContentDescription("Search Google Images");
  query.setBackground(home.shape(0xff202329,12));query.setPadding(dp(10),0,dp(8),0);
  query.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
  query.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
  query.setText(WebsiteAlias.iconQuery(label.trim().isEmpty()?WebsiteAlias.label(page):label));
  query.setSelectAllOnFocus(true);
  query.setOnEditorActionListener((v,id,event)->{
   boolean enter=event!=null&&(event.getKeyCode()==KeyEvent.KEYCODE_ENTER||event.getKeyCode()==KeyEvent.KEYCODE_NUMPAD_ENTER);
   if(id==EditorInfo.IME_ACTION_SEARCH||id==EditorInfo.IME_ACTION_GO||enter){
    if(event==null||event.getAction()==KeyEvent.ACTION_DOWN)submitSearch();return true;
   }
   return false;
  });
  browserBar.addView(query,new LinearLayout.LayoutParams(0,dp(44),1));
  browserBar.addView(new Space(home),dp(6),1);
  go=home.action("Go",v->submitSearch());styleAction(go);go.setContentDescription("Search images");
  browserBar.addView(go,dp(40),dp(44));
  content.addView(browserBar,-1,dp(48));
  status=home.text("Tap to preview · hold an image to apply",13,home.MUTED);
  status.setGravity(Gravity.CENTER);content.addView(status,-1,dp(28));
  grid=new GridView(home);
  grid.setNumColumns(2);grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
  grid.setHorizontalSpacing(dp(8));grid.setVerticalSpacing(dp(8));
  grid.setClipToPadding(false);grid.setPadding(dp(2),dp(4),dp(2),dp(4));
  grid.setSelector(home.shape(0x22d8acff,12));
  adapter=new BaseAdapter(){
   public int getCount(){return choices.size();}
   public Object getItem(int position){return choices.get(position);}
   public long getItemId(int position){return choices.get(position).encoded.hashCode();}
   public View getView(int position,View old,ViewGroup parent){return tile(choices.get(position));}
  };
  grid.setAdapter(adapter);
  grid.setOnItemClickListener((parent,view,position,id)->{
   if(closed||!(view.getTag() instanceof String))return;
   String chosen=(String)view.getTag();
   dialog.dismiss();selected.accept(chosen);
  });
  int screenHeight=home.getResources().getDisplayMetrics().heightPixels;
  FrameLayout results=new FrameLayout(home);
  results.addView(grid,new FrameLayout.LayoutParams(-1,-1));
  images=new WebView(home);
  configureImages();
  results.addView(images,new FrameLayout.LayoutParams(-1,-1));
  // AlertDialog measures its custom panel with wrap-content constraints. A
  // zero-height weighted child can collapse even in a tall dialog. Give the
  // WebView a real viewport, and resize it explicitly for the keyboard.
  // Give browsing nearly the whole available screen, not a fixed half-screen
  // cap. The small browser controls stay above and below the results.
  int normalResultsHeight=Math.max(dp(140),screenHeight-dp(200));
  content.addView(results,-1,normalResultsHeight);
  LinearLayout buttons=home.box(false);buttons.setPadding(0,dp(4),0,0);
  retry=home.action("Reload",v->{if(googleMode)reloadImages();else search();});styleAction(retry);
  TextView chooseFile=home.action("Upload icon",v->{dialog.dismiss();upload.run();});styleAction(chooseFile);
  home.grow(buttons,retry);buttons.addView(new Space(home),dp(8),1);home.grow(buttons,chooseFile);
  TextView close=home.action("Close",v->dialog.dismiss());styleAction(close);
  buttons.addView(new Space(home),dp(8),1);home.grow(buttons,close);
  content.addView(buttons,-1,dp(48));
  // Avoid the duplicate dialog title and separate Cancel row, which would
  // otherwise take space away from the web page.
  dialog=new AlertDialog.Builder(home).setView(content).create();
  WebsiteIconChoice existing=WebsiteLookup.choice(current,"Current");
  if(existing!=null)WebsiteIconChoice.merge(choices,existing);
  content.requestFocus();
  home.showDialogWindow(dialog);
  Window window=dialog.getWindow();
  if(window!=null){
   // AlertDialog may otherwise mark a WebView-only custom view as non-IME-focusable.
   window.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
   window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
   window.setBackgroundDrawable(home.shape(0xff202329,12));
   window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.WRAP_CONTENT);
   View decor=window.getDecorView();
   decor.getViewTreeObserver().addOnGlobalLayoutListener(()->{
    if(closed)return;
    Rect visible=new Rect();decor.getWindowVisibleDisplayFrame(visible);
    int available=visible.height()>0?Math.min(screenHeight,visible.height()):screenHeight;
    int chrome=Math.max(dp(180),decor.getHeight()-results.getHeight());
    int height=Math.max(dp(72),Math.min(normalResultsHeight,available-chrome-dp(8)));
    if(results.getLayoutParams().height!=height){
     results.getLayoutParams().height=height;results.requestLayout();
    }
   });
  }
  if(Build.VERSION.SDK_INT>=33){
   dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,()->{
    if(!handleBack())dialog.dismiss();
   });
  }else dialog.setOnKeyListener((d,key,event)->{
   if(key!=KeyEvent.KEYCODE_BACK||!canHandleBack())return false;
   if(event.getAction()==KeyEvent.ACTION_UP)handleBack();return true;
  });
  dialog.setOnDismissListener(d->{
   closed=true;attempt++;workers.shutdownNow();imageWorker.shutdownNow();previews.clear();
   images.stopLoading();results.removeView(images);images.destroy();home.dialogs.remove(dialog);
  });
  showMode(true);
  // Wait until the restored, non-zero viewport is attached before navigating.
  googleLoading=true;updateStatus();
  images.post(()->{if(!closed&&images.getUrl()==null)loadImages();});
  search();
 }
 private void styleAction(TextView view){
  home.bg(view,0xff48335f,12);view.setTextColor(home.theme.foreground(Home.PURPLE));
  view.setAutoSizeTextTypeUniformWithConfiguration(11,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
 }
 private void search(){
  if(closed||pending>0)return;
  int token=++attempt;
  List<String> providers=WebsiteIconCandidate.pickerUrls(page);
  boolean commons=!providers.isEmpty()&&!WebsiteIconCandidate.brandQuery(label).isEmpty();
  pending=1+providers.size()+(commons?1:0);
  updateStatus();
  // Search actual logo collections immediately, alongside direct site metadata
  // and cached favicons. Repeat searches page forward rather than returning
  // only the same few results.
  run(token,emit->new WebsiteLookup().siteChoices(page,emit));
  if(commons){
   int offset=(token-1)*12;
   run(token,emit->new WebsiteLookup().commonsChoices(page,label,offset,emit));
  }
  for(int n=0;n<providers.size();n++){
   final int provider=n;
   run(token,emit->new WebsiteLookup().providerChoice(page,provider,emit));
  }
 }
 private interface Discovery {void run(Consumer<WebsiteIconChoice> emit);}
 private void run(int token,Discovery discovery){
  workers.execute(()->{
   try{
    discovery.run(choice->home.runOnUiThread(()->{
     if(closed||token!=attempt||home.isDestroyed())return;
     if(WebsiteIconChoice.merge(choices,choice)){
      Set<String> retained=new HashSet<>();
      for(WebsiteIconChoice item:choices)retained.add(item.encoded);
      previews.keySet().retainAll(retained);
      adapter.notifyDataSetChanged();
     }
     updateStatus();
    }));
   }finally{
    home.runOnUiThread(()->{
     if(closed||token!=attempt||home.isDestroyed())return;
     pending--;updateStatus();

    });
   }
  });
 }
 private void updateStatus(){
  retry.setEnabled(!applying&&(googleMode||pending==0));retry.setAlpha(retry.isEnabled()?1f:.5f);
  updateNavigation();
  if(applying){status.setText("Downloading selected image…");return;}
  if(googleMode){
   status.setText(!googleError.isEmpty()?googleError:googleLoading?"Loading Google Images…":"Tap to preview · hold an image to apply");return;
  }
  int count=choices.size();
  if(pending>0)status.setText(count==0?"Searching for icons…":count+" found · searching…");
  else status.setText(count==0?"No icons found. Try Upload icon.":count+(count==1?" icon available":" icons available")+" · best first");
 }
 private void showMode(boolean google){
  if(closed||applying)return;
  if(!google)hideKeyboard();
  googleMode=google;
  browserBar.setVisibility(google?VISIBLE:GONE);
  images.setVisibility(google?VISIBLE:GONE);grid.setVisibility(google?GONE:VISIBLE);
  googleTab.setSelected(google);websiteTab.setSelected(!google);
  home.bg(googleTab,google?0xff635080:0xff30343b,12);
  home.bg(websiteTab,google?0xff30343b:0xff635080,12);
  retry.setText(google?"Reload":"Search more");updateStatus();
 }
 private void loadImages(){
  if(closed||applying)return;
  googleLoading=true;googleError="";updateStatus();
  images.loadUrl(WebsiteAlias.googleImageSearch(query.getText().toString()));
 }
 private void submitSearch(){
  if(closed||applying||!googleMode)return;
  String value=query.getText().toString().trim();
  if(value.isEmpty())return;
  hideKeyboard();query.clearFocus();images.requestFocus();
  googleLoading=true;googleError="";updateStatus();
  images.loadUrl(WebsiteAlias.googleImageSearch(value));
 }
 private void reloadImages(){
  if(closed||applying||!googleMode)return;
  hideKeyboard();googleLoading=true;googleError="";updateStatus();
  if(images.getUrl()==null||images.getUrl().equals("about:blank"))loadImages();else images.reload();
 }
 private void hideKeyboard(){
  if(dialog==null||dialog.getWindow()==null)return;
  InputMethodManager ime=home.getSystemService(InputMethodManager.class);
  if(ime!=null)ime.hideSoftInputFromWindow(dialog.getWindow().getDecorView().getWindowToken(),0);
 }
 private boolean keyboardVisible(){
  if(Build.VERSION.SDK_INT<30||dialog==null||dialog.getWindow()==null)return false;
  WindowInsets insets=dialog.getWindow().getDecorView().getRootWindowInsets();
  return insets!=null&&insets.isVisible(WindowInsets.Type.ime());
 }
 private boolean canHandleBack(){
  return keyboardVisible()||googleMode&&!applying&&images.canGoBack();
 }
 private boolean handleBack(){
  if(keyboardVisible()){hideKeyboard();return true;}
  if(googleMode&&!applying&&images.canGoBack()){navigate(-1);return true;}
  return false;
 }
 private void navigate(int direction){
  if(closed||applying||!googleMode)return;
  if(direction<0?!images.canGoBack():!images.canGoForward())return;
  hideKeyboard();query.clearFocus();images.requestFocus();
  if(direction<0)images.goBack();else images.goForward();
 }
 private void updateNavigation(){
  if(closed)return;
  boolean usable=googleMode&&!applying;
  back.setEnabled(usable&&images.canGoBack());back.setAlpha(back.isEnabled()?1f:.35f);
  forward.setEnabled(usable&&images.canGoForward());forward.setAlpha(forward.isEnabled()?1f:.35f);
  query.setEnabled(usable);go.setEnabled(usable);go.setAlpha(usable?1f:.5f);
 }
 private void syncSearch(String url){
  if(closed||url==null)return;
  Uri uri=Uri.parse(url);
  if(googlePage(uri)&&!query.hasFocus()&&"/search".equals(uri.getPath())){
   String value=uri.getQueryParameter("q");
   if(value!=null&&!value.equals(query.getText().toString()))query.setText(value);
  }
  updateNavigation();
 }
 private static boolean googlePage(Uri uri){
  if(uri==null||!"https".equals(uri.getScheme())||uri.getUserInfo()!=null)return false;
  String host=uri.getHost();
  if("consent.google.com".equals(host))return true;
  if(!"www.google.com".equals(host)&&!"google.com".equals(host))return false;
  String path=uri.getPath();
  return path!=null&&(path.equals("/")||path.equals("/search")||path.equals("/imgres")||
   path.startsWith("/sorry/")||path.equals("/sorry")||path.equals("/webhp"));
 }
 @SuppressWarnings("SetJavaScriptEnabled")
 private void configureImages(){
  WebSettings settings=images.getSettings();
  settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);
  images.setFocusable(true);images.setFocusableInTouchMode(true);
  settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
  settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  settings.setGeolocationEnabled(false);settings.setSupportMultipleWindows(false);
  settings.setJavaScriptCanOpenWindowsAutomatically(false);
  images.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
    return request.isForMainFrame()&&!googlePage(request.getUrl());
   }
   @Override public boolean shouldOverrideUrlLoading(WebView view,String url){return !googlePage(Uri.parse(url));}
   @Override public void doUpdateVisitedHistory(WebView view,String url,boolean reload){syncSearch(url);}
   @Override public void onPageStarted(WebView view,String url,Bitmap favicon){
    if(closed)return;googleLoading=true;googleError="";updateStatus();
   }
   @Override public void onPageFinished(WebView view,String url){
    if(closed)return;googleLoading=false;syncSearch(url);updateStatus();
   }
   @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){
    if(closed||!request.isForMainFrame())return;
    googleLoading=false;googleError="Google Images couldn’t load. Tap Reload.";updateStatus();
   }
   @Override public void onReceivedHttpError(WebView view,WebResourceRequest request,WebResourceResponse response){
    if(closed||!request.isForMainFrame())return;
    googleLoading=false;googleError="Google returned "+response.getStatusCode()+". Try Reload.";updateStatus();
   }
  });
  images.setWebChromeClient(new WebChromeClient());
  images.setOnLongClickListener(v->{
   if(closed||applying||!googleMode)return true;
   WebView.HitTestResult hit=images.getHitTestResult();
   if(hit==null)return false;
   if(hit.getType()==WebView.HitTestResult.IMAGE_TYPE){
    applyImage(null,hit.getExtra());return true;
   }
   // Anchored thumbnails have a separate image URL and link. Ask the WebView
   // for the selected node, rather than parsing or scraping Google results.
   if(hit.getType()==WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE||
      hit.getType()==WebView.HitTestResult.UNKNOWN_TYPE||
      hit.getType()==WebView.HitTestResult.SRC_ANCHOR_TYPE){
    Handler callback=new Handler(Looper.getMainLooper(),message->{
     if(closed||applying||!googleMode)return true;
     String src=message.getData().getString("src");
     String href=message.getData().getString("url");
     if(href==null)href=hit.getExtra();
     String original=originalGoogleImage(href);
     if(original!=null||src!=null&&!src.isEmpty())applyImage(original,src);
     else home.toast("Hold directly on an image to apply it.");
     return true;
    });
    images.requestFocusNodeHref(callback.obtainMessage(1));return true;
   }
   return false;
  });
 }
 private static String originalGoogleImage(String address){
  if(address==null)return null;
  Uri uri=Uri.parse(address);
  if(!googlePage(uri)||!"/imgres".equals(uri.getPath()))return null;
  return uri.getQueryParameter("imgurl");
 }
 private void applyImage(String original,String preview){
  if(closed||applying)return;
  applying=true;updateStatus();
  imageWorker.execute(()->{
   String result="";
   // Prefer an explicit original image URL when Google supplies one. If the
   // host rejects the download, use the displayed image as the fallback.
   for(String source:new String[]{original,preview}){
    if(source==null||source.isEmpty()||Thread.currentThread().isInterrupted())continue;
    try{result=new WebsiteLookup().selectedImage(source);}
    catch(java.io.IOException|RuntimeException ignored){}
    if(!result.isEmpty())break;
   }
   final String icon=result;
   home.runOnUiThread(()->{
    if(closed||home.isDestroyed())return;
    applying=false;updateStatus();
    if(icon.isEmpty()){home.toast("Couldn't download that image. Try a different one.");return;}
    dialog.dismiss();selected.accept(icon);
   });
  });
 }
 private View tile(WebsiteIconChoice choice){
  boolean active=choice.encoded.equals(current);
  LinearLayout card=home.box(true);
  card.setTag(choice.encoded);
  card.setGravity(Gravity.CENTER);card.setPadding(dp(8),dp(8),dp(8),dp(6));
  card.setLayoutParams(new AbsListView.LayoutParams(-1,dp(116)));
  GradientDrawable background=home.shape(active?0xff49365d:0xff30343b,12);
  if(active)background.setStroke(dp(2),home.theme.foreground(Home.PURPLE));
  card.setBackground(background);
  FrameLayout preview=new FrameLayout(home);preview.setBackground(new Checker());
  preview.setClipToOutline(true);
  ImageView icon=new ImageView(home);
  icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
  Bitmap bitmap=previews.get(choice.encoded);
  if(bitmap==null){bitmap=WebsiteLookup.bitmap(choice.encoded);if(bitmap!=null)previews.put(choice.encoded,bitmap);}
  icon.setImageBitmap(bitmap);
  FrameLayout.LayoutParams imageParams=new FrameLayout.LayoutParams(dp(54),dp(54),Gravity.CENTER);
  preview.addView(icon,imageParams);card.addView(preview,dp(68),dp(68));
  TextView resolution=home.text(choice.resolution()+(choice.score>=WebsiteIconCandidate.HD_MIN?" · HD":""),12,active?Home.PURPLE:home.WHITE);
  resolution.setGravity(Gravity.CENTER);card.addView(resolution,-1,dp(22));
  TextView tag=home.text(active?"Current":choice.source,11,Home.PURPLE);
  tag.setGravity(Gravity.CENTER);card.addView(tag,-1,dp(12));
  card.setContentDescription(choice.resolution()+", "+choice.source+(active?", current icon":choice.score>=WebsiteIconCandidate.HD_MIN?", HD":""));
  card.setSelected(active);
  // Accessibility can activate the GridView item, not individual decorative children.
  icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  return card;
 }
 private final class Checker extends android.graphics.drawable.Drawable{
  final Paint paint=new Paint();
  public void draw(Canvas canvas){
   Rect bounds=getBounds();int size=Math.max(1,dp(8));
   for(int y=bounds.top;y<bounds.bottom;y+=size)for(int x=bounds.left;x<bounds.right;x+=size){
    paint.setColor((((x-bounds.left)/size+(y-bounds.top)/size)&1)==0?0xff464a52:0xff333740);
    canvas.drawRect(x,y,Math.min(x+size,bounds.right),Math.min(y+size,bounds.bottom),paint);
   }
  }
  public void setAlpha(int alpha){paint.setAlpha(alpha);}
  public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);}
  public int getOpacity(){return PixelFormat.OPAQUE;}
 }
}
