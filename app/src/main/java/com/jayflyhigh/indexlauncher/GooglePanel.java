package com.jayflyhigh.indexlauncher;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.*;
import android.widget.*;

/** A browser sheet inside the launcher, rather than a separate Activity or dialog. */
final class GooglePanel extends FrameLayout {
 static final String GOOGLE="https://www.google.com/";
 final Home home;
 final LinearLayout page,sheet;
 final FrameLayout viewport;
 ValueAnimator slide;
 float reveal;
 final EditText address;
 final WebView web;
 final ProgressBar progress;
 boolean closing,disposed;
 GooglePanel(Home home){
  super(home);this.home=home;
  setClickable(true);
  setClipChildren(true);
  if(Build.VERSION.SDK_INT>=28)setAccessibilityPaneTitle("Google browser");
  page=new LinearLayout(home);page.setOrientation(LinearLayout.VERTICAL);

  LayoutParams pageParams=new LayoutParams(-1,-1);pageParams.topMargin=home.dp(6);pageParams.bottomMargin=home.dp(6);
  addView(page,pageParams);
  web=new WebView(home);web.setBackgroundColor(Color.WHITE);
  web.setFocusable(true);
  WebSettings settings=web.getSettings();
  // Honor the site's mobile viewport and start at its normal text size.
  settings.setUseWideViewPort(true);
  settings.setLoadWithOverviewMode(true);
  settings.setTextZoom(100);
  settings.setBuiltInZoomControls(true);
  settings.setDisplayZoomControls(false);
  settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);
  settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
  settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  settings.setSafeBrowsingEnabled(true);
  settings.setSupportMultipleWindows(false);
  settings.setJavaScriptCanOpenWindowsAutomatically(false);
  viewport=new FrameLayout(home);viewport.setClipChildren(true);
  page.addView(viewport,new LinearLayout.LayoutParams(-1,0,1));
  sheet=new LinearLayout(home);sheet.setOrientation(LinearLayout.VERTICAL);
  sheet.setBackground(round(Color.WHITE,22));sheet.setClipToOutline(true);
  viewport.addView(sheet,new FrameLayout.LayoutParams(-1,-1));
  viewport.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->positionSheet());
  sheet.addView(web,new LinearLayout.LayoutParams(-1,0,1));
  progress=new ProgressBar(home,null,android.R.attr.progressBarStyleHorizontal);
  progress.setMax(100);progress.setVisibility(INVISIBLE);
  sheet.addView(progress,new LinearLayout.LayoutParams(-1,home.dp(3)));
  LinearLayout toolbar=new LinearLayout(home);toolbar.setGravity(Gravity.CENTER_VERTICAL);
  toolbar.setPadding(home.dp(4),home.dp(3),home.dp(4),home.dp(3));
  toolbar.setBackground(round(home.theme.surface(0xff24272e),22));
  page.addView(toolbar,new LinearLayout.LayoutParams(-1,home.dp(58)));
  TextView back=button("‹","Close Google and return to Index");back.setOnClickListener(v->close(true));
  toolbar.addView(back,home.dp(48),-1);
  address=new EditText(home);address.setSingleLine(true);
  address.setHint("Search Google or enter URL");address.setTextSize(15);
  address.setTextColor(home.WHITE);address.setHintTextColor(home.MUTED);
  address.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
  address.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
  address.setBackground(round(home.theme.surface(0xff393d43),20));
  address.setPadding(home.dp(12),0,home.dp(12),0);
  toolbar.addView(address,new LinearLayout.LayoutParams(0,home.dp(46),1));
  TextView go=button("Go","Search Google or open website");go.setOnClickListener(v->submit());
  toolbar.addView(go,home.dp(48),-1);
  address.setOnEditorActionListener((v,id,event)->{
   if(event==null||event.getAction()==android.view.KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)submit();
   return true;
  });
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return !isWeb(request.getUrl());}
   @Override public boolean shouldOverrideUrlLoading(WebView view,String url){return !isWeb(Uri.parse(url));}
   @Override public boolean onRenderProcessGone(WebView view,RenderProcessGoneDetail detail){
    if(!disposed){home.toast("Google page closed. Please try again.");close(false);}
    return true;
   }
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public void onProgressChanged(WebView view,int amount){
    if(disposed)return;
    progress.setProgress(amount);progress.setVisibility(amount<100?VISIBLE:INVISIBLE);
   }
  });
 }
 GradientDrawable round(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(home.dp(radius));return d;
 }
 TextView button(String title,String description){
  TextView b=new TextView(home);b.setText(title);b.setTextColor(home.WHITE);
  b.setTextSize(title.equals("‹")?30:15);b.setGravity(Gravity.CENTER);b.setContentDescription(description);return b;
 }
 static boolean isWeb(Uri uri){
  return "https".equalsIgnoreCase(uri.getScheme())||"http".equalsIgnoreCase(uri.getScheme());
 }
 void open(){
  home.safe.addView(this,new FrameLayout.LayoutParams(-1,-1));
  home.root.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  // The lower bar stays anchored while the sheet rises over the alphabet.
  sheet.setVisibility(INVISIBLE);
  post(()->{
   if(disposed||closing)return;
   positionSheet();sheet.setVisibility(VISIBLE);animateSheet(true);
   address.requestFocus();
   address.post(()->{
    if(disposed||closing)return;
    if(Build.VERSION.SDK_INT>=30){
     WindowInsetsController controller=address.getWindowInsetsController();
     if(controller!=null){controller.show(WindowInsets.Type.ime());return;}
    }
    InputMethodManager manager=home.getSystemService(InputMethodManager.class);
    if(manager!=null)manager.showSoftInput(address,InputMethodManager.SHOW_IMPLICIT);
   });
   web.loadUrl(GOOGLE);
  });
 }
 void positionSheet(){sheet.setTranslationY((1f-reveal)*viewport.getHeight());}
 void stopSlide(){if(slide!=null){slide.removeAllListeners();slide.removeAllUpdateListeners();slide.cancel();slide=null;}}
 void animateSheet(boolean expand){
  stopSlide();
  if(!ValueAnimator.areAnimatorsEnabled()){
   reveal=expand?1f:0f;positionSheet();if(!expand)dispose();return;
  }
  slide=ValueAnimator.ofFloat(reveal,expand?1f:0f);
  slide.setDuration(expand?300:210);
  slide.setInterpolator(new PathInterpolator(.2f,.72f,.2f,1f));
  slide.addUpdateListener(a->{reveal=(Float)a.getAnimatedValue();positionSheet();});
  slide.addListener(new android.animation.AnimatorListenerAdapter(){
   @Override public void onAnimationEnd(android.animation.Animator a){slide=null;if(!expand)dispose();}
  });
  slide.start();
 }
 void hideKeyboard(){
  InputMethodManager manager=home.getSystemService(InputMethodManager.class);
  if(manager!=null)manager.hideSoftInputFromWindow(address.getWindowToken(),0);
 }
 void submit(){
  String term=address.getText().toString().trim();
  if(term.isEmpty()||disposed||closing)return;
  String url=WebAddress.normalize(term);
  if(url.isEmpty())url=Uri.parse(GOOGLE+"search").buildUpon().appendQueryParameter("q",term).build().toString();
  web.loadUrl(url);hideKeyboard();address.clearFocus();web.requestFocus();
 }
 void back(){
  if(closing||disposed)return;
  if(!home.searchPadCollapsed){hideKeyboard();return;}
  if(web.canGoBack())web.goBack();else close(true);
 }
 void close(boolean animate){
  if(disposed)return;
  if(closing){if(!animate)dispose();return;}
  closing=true;hideKeyboard();address.clearFocus();
  if(animate)animateSheet(false);else dispose();
 }
 void dispose(){
  if(disposed)return;
  disposed=true;stopSlide();
  home.safe.removeView(this);
  sheet.removeView(web);web.stopLoading();web.destroy();
  home.root.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_AUTO);
  if(home.googlePanel==this)home.googlePanel=null;
 }
}
