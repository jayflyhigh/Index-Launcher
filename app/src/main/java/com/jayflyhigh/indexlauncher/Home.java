package com.jayflyhigh.indexlauncher;
import android.app.*;

import android.content.*;
import android.content.pm.*;
import android.database.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.ContactsContract.CommonDataKinds.Phone;
import android.provider.ContactsContract.Contacts;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.text.Normalizer;
import static android.view.Gravity.*;
import static android.view.View.*;

public class Home extends Activity {
 GooglePanel googlePanel;
 WallpaperEditor.Session wallpaperSession;
 WallpaperColorsPage colorsPage;
 boolean pickerAfterWallpaper;
 WallpaperPalette wallpaperPalette=WallpaperPalette.off();
 void wallpaperPaletteChanged(){
  if(wallpaperPalette.mode!=WallpaperPalette.AUTOMATIC)return;
  int[] colors=WallpaperColorSource.scan(this);
  if(colors.length==0)return;
  WallpaperPalette next=wallpaperPalette.withColors(colors);
  if(next.encode().equals(wallpaperPalette.encode()))return;
  wallpaperPalette=next;prefs.edit().putString(WallpaperPalette.KEY,next.encode()).apply();
  adaptiveWallpaperChanged();
 }

 LauncherTheme theme=LauncherTheme.DEFAULT;
 android.app.WallpaperManager.OnColorsChangedListener glassWallpaperListener;
 boolean adaptiveRefreshPending;
 void adaptiveWallpaperChanged(){
  if(wallpaperSession!=null||colorsPage!=null){adaptiveRefreshPending=true;return;}
  adaptiveRefreshPending=false;
  if(!isFinishing()&&!isDestroyed())recreate();
 }
 // Use the platform's antialiased, proportional letters rather than a pixel font.
 private final Typeface pocketRegular=Typeface.create("sans-serif",Typeface.NORMAL);
 private final Typeface pocketMedium=Typeface.create("sans-serif-medium",Typeface.NORMAL);
 Typeface pocketTypeface(){return pocketMedium;}
 int WHITE=0xfff4f5f7, MUTED=0xffc6cbd3;
 final int TILE=0xff494f59, ROW=0xff393f49;
 int accent=0xffb8edac,tint=0xff36553e,mode,letter=-1;
 boolean edit,search,aliasMode,assigning;
 boolean searchPadCollapsed,searchSymbols;
 FrameLayout searchToolsFrame;
 LinearLayout searchTools;
 TextView symbolButton;
 static final int PURPLE=0xffd8acff;
 LookupButton aliasButton;
 PanelState.Choice beforeAliases;
 final ExecutorService sites=Executors.newFixedThreadPool(2);
 // Keep the editor locked even if a rename or uninstall removes the selected row.
 boolean favoritesLocked;
 LinearLayout root,clock,clockRow,header,actions,bar,settings,controls;
 FrameLayout safe;
 int safeInsetLeft,safeInsetTop,safeInsetRight,safeInsetBottom;
 boolean imeAnimating;
 boolean searchOpening;
 float searchOpeningProgress,openingImeStart;
 int openingKeys,openingGap,openingResults,openingClock,openingClockTop,openingClockBottom;
 GridSpec openingGrid;
 android.animation.ValueAnimator searchOpeningAnimator;
 WindowInsets pendingImeInsets;
 int legacyMaxViewport;
 LinearLayout results,emptyFavorites,emptyLookup,searchModes,searchEmpty;
 TextView emptyTitle,emptyHint,appsTab,contactsTab,searchCount,searchEmptyTitle,searchEmptyDetail,searchAllow;
 FrameLayout settingsPage,resultsFrame;
 final ResultsDock.Motion resultsMotion=new ResultsDock.Motion();
 boolean resultsLayoutPosted, immediateSearchResults;
 final Runnable resultsLayout=()->{resultsLayoutPosted=false;if(root!=null)root.requestLayout();};
 ScrollView settingsScroll;
 boolean settingsOutsideTouch;
 float settingsExpansion;
 android.animation.ValueAnimator settingsAnimation;
 boolean settingsClosing;
 AliasSettings aliasPage;
 LauncherSetup setup;
 Glance glance;
 final ArrayList<Entry> display=new ArrayList<>();
 TextView prompt,clear;
 TextView done;
 Pad keys;
 AlphabetButton alphabetButton;
 boolean keyboardCollapsed;
 float keyboardExpansion=1f;
 android.animation.ValueAnimator keyboardAnimation;
 ImageButton send;
 Entry alias;
 EditText field;
 ResultList list;
 class ResultList extends ListView {
  boolean keepPlace;
  // Keep the original row even if the user scrolls the list behind Lookup.
  int savedTop,savedIndex;
  String savedId;
  void saveAnchor(){
   View first=getChildAt(0);
   savedIndex=getFirstVisiblePosition();
   savedTop=first==null?0:first.getTop()-getListPaddingTop();
   savedId=first!=null&&first.getTag() instanceof Entry?((Entry)first.getTag()).id:null;
  }
  void resumeAnchor(){
   if(display.isEmpty())return;
   int index=Math.min(savedIndex,display.size()-1);
   for(int i=0;i<display.size();i++)if(display.get(i).id.equals(savedId)){index=i;break;}
   keepPlace=true;restorePending=false;previousHeight=-1;
   setSelectionFromTop(index,savedTop);
  }
  int previousHeight;
  ResultList(){super(Home.this);}
  // All result rows have a fixed height. Avoid constructing and measuring
  // multiple app/contact cards on every frame of the expanding dock.
  @Override protected void onMeasure(int w,int h){
   if(MeasureSpec.getMode(h)==MeasureSpec.AT_MOST){
    long content=(long)display.size()*dp(spacedTheme()?68:62)
      +(long)Math.max(0,display.size()-1)*getDividerHeight()+getListPaddingTop()+getListPaddingBottom();
    h=MeasureSpec.makeMeasureSpec((int)Math.min(MeasureSpec.getSize(h),content),MeasureSpec.EXACTLY);
   }
   super.onMeasure(w,h);
  }
  // Use the attached rows, which still represent the previous adapter contents.
  // Prefer the held app, or the visible neighborhood if it has been removed.
  void restorePlace(int height){
   int fallback=-1,offset=0;
   for(int child=0;child<getChildCount();child++){
    View row=getChildAt(child);
    if(!(row.getTag() instanceof Entry))continue;
    String id=((Entry)row.getTag()).id;
    if(id==null)continue;
    Entry target=selected!=null?selected:alias;
    boolean held=target!=null&&id.equals(target.id);
    if(!held&&fallback>=0)continue;
    for(int position=0;position<display.size();position++){
     Object item=display.get(position);
     if(!(item instanceof Entry)||!id.equals(((Entry)item).id))continue;
     int top=row.getTop()-getListPaddingTop();
     if(held){
      int room=height-getListPaddingTop()-getListPaddingBottom();
      setSelectionFromTop(position,SearchOrder.visibleTop(top,row.getHeight(),room));
      return;
     }
     fallback=position;offset=top;break;
    }
   }
   if(fallback>=0)setSelectionFromTop(fallback,offset);
  }
  boolean restorePending;
  @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
   int height=b-t;
   if(list.keepPlace&&previousHeight>=0&&(restorePending||height!=previousHeight))restorePlace(height);
   previousHeight=height;restorePending=false;
   super.onLayout(changed,l,t,r,b);
  }
 }
 TextView[] buttons=new TextView[GridSpec.COUNT];
 SharedPreferences prefs;
 ExecutorService worker=Executors.newSingleThreadExecutor();
 final ExecutorService artwork=Executors.newFixedThreadPool(2);
 ArrayList<Entry> all=new ArrayList<>(),shown=new ArrayList<>();
 ArrayList<Entry> catalogSource,appCatalog,contactCatalog;
 SwipePredictor.Dictionary appSwipe=new SwipePredictor.Dictionary(),contactSwipe=new SwipePredictor.Dictionary(),lookupSwipe=new SwipePredictor.Dictionary();
 final SwipePredictor.Dictionary commonSwipe=new SwipePredictor.Dictionary();
 static volatile SwipePredictor.Dictionary englishSwipe;
 boolean englishSwipeLoading;
 {SwipePredictor.addCommon(commonSwipe);}
 Map<String,Drawable> icons=new HashMap<>();
 final android.util.LruCache<String,Bitmap> photos=new android.util.LruCache<String,Bitmap>(4*1024*1024){
  protected int sizeOf(String key,Bitmap value){return value.getAllocationByteCount();}
 };
 Set<String> loading=new HashSet<>();
 Entry selected;
 String query="";
 int generation;
 volatile int favoriteRevision;
 boolean ready;
 class Entry {
  String name,original,id,num,norm,thumbnail,formatted;
  Uri contactUri;
  long photoId;
  boolean photoLoading,photoMissing;
  final Object avatarTag=new Object();
  ComponentName app;
  int type,initial,rank;String phoneDigits;
  WebsiteAlias website;
  Bitmap websiteIcon;
  Entry(String key,WebsiteAlias site){
   id=key;website=site;name=original=site.name;type=2;phoneDigits="";
   norm=fold(name);initial=PanelState.initial(name,norm);
  }
  Entry(String n,String phone,ComponentName a){
   name=n.trim();app=a;num=phone;phoneDigits=a==null?phone.replaceAll("[^0-9]",""):"";type=a==null?1:0;
   id=a==null?"tel:"+phone:"app:"+a.flattenToString();
   original=name;
   if(app!=null)name=SearchOrder.displayName(original,prefs.getString("rename:"+id,""));
   norm=fold(name);initial=PanelState.initial(name,norm);
  }
  Set<String> oldKeys;
  void rememberKey(String key){
   if(key.equals(id))return;
   if(oldKeys==null)oldKeys=new HashSet<>();
   oldKeys.add(key);
  }
  boolean favorite;
  boolean star(){return favorite;}
  boolean storedFavorite(){
   if(prefs.getBoolean(id,false))return true;
   if(oldKeys!=null)for(String key:oldKeys)if(prefs.getBoolean(key,false))return true;
   return false;
  }
 }
 static final java.util.regex.Pattern DIACRITICS=java.util.regex.Pattern.compile("\\p{M}"),SPACES=java.util.regex.Pattern.compile("\\s+");
 String fold(String s){return SPACES.matcher(DIACRITICS.matcher(Normalizer.normalize(s,Normalizer.Form.NFD)).replaceAll("").toLowerCase(Locale.ROOT)).replaceAll("");}
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 boolean spacedTheme(){return theme!=LauncherTheme.DEFAULT;}
 int themeShadow(int radius){return theme.neo()?dp(radius<=8?2:3):0;}
 int themeBorder(){return spacedTheme()&&!theme.expressive()?Math.max(1,dp(theme.strokeWidth())):0;}
 int lookupWidth(){return dp(theme.pda()?96:spacedTheme()?92:LOOKUP_WIDTH);}
 int clockHeight(){return dp(spacedTheme()?52:48);}
 int settingsRowHeight(){return dp(spacedTheme()?ThemeSpacing.settingsRowHeight(getResources().getConfiguration().fontScale):50);}
 void settingsFacePadding(View view,int left,int top,int right,int bottom,int radius){
  int border=themeBorder(),shadow=themeShadow(radius);
  view.setPadding(dp(left)+border,dp(top)+border,dp(right)+border+shadow,dp(bottom)+border+shadow);
 }
 int barHeight(){return dp(spacedTheme()?60:52);}
 LinearLayout box(boolean vertical){LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(vertical?CENTER_HORIZONTAL:CENTER_VERTICAL);return l;}
 LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 void grow(LinearLayout l,View v){l.addView(v,l.getOrientation()==1?new LinearLayout.LayoutParams(-1,0,1):new LinearLayout.LayoutParams(0,-1,1));}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);if(theme.pda())t.setTypeface(pocketRegular);else if(theme.mono())t.setTypeface(Typeface.MONOSPACE);t.setTextSize(size);t.setGravity(CENTER_VERTICAL);t.setTextColor(theme.foreground(color));t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setIncludeFontPadding(false);return t;}
 void surfaceColor(GradientDrawable fill,int color,boolean bevel){
  if(theme.glass()&&(color>>>24)<255){fill.setOrientation((theme==LauncherTheme.AURORA_GLASS||theme==LauncherTheme.HOLOGRAPHIC_GLASS)?GradientDrawable.Orientation.TL_BR:GradientDrawable.Orientation.TOP_BOTTOM);fill.setColors(theme.glassGradient(color));}
  else if(bevel){fill.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);fill.setColors(theme.bevel(color));}
  else fill.setColor(color);
 }
 GradientDrawable shape(int c,int r){
  GradientDrawable g=new GradientDrawable();boolean border=theme.bordered(c);
  int mapped=theme.surface(c);surfaceColor(g,mapped,theme.beveled()&&border);g.setCornerRadius(dp(theme.radius(r)));
  if(theme.colorPickerOutlineToken(c))g.setStroke(Math.max(1,dp(1)),theme.colorPickerEdge(mapped));
  else if(border)g.setStroke(Math.max(1,dp(theme.strokeWidth())),theme.borderColor());
  return g;
 }
 Drawable surfaceDrawable(int c,int r){return surfaceDrawable(shape(c,r),c,r);}
 Drawable surfaceDrawable(GradientDrawable fill,int c,int r){
  if(!theme.neo()||!theme.bordered(c))return fill;
  GradientDrawable shadow=new GradientDrawable();
  shadow.setColor(Color.BLACK);shadow.setCornerRadius(dp(theme.radius(r)));
  LayerDrawable layers=new LayerDrawable(new Drawable[]{shadow,fill});
  int offset=themeShadow(r);
  layers.setLayerInset(0,offset,offset,0,0);
  layers.setLayerInset(1,0,0,offset,offset);
  layers.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
  layers.setPadding(0,0,0,0);
  return layers;
 }
 // The two digital themes add fine hardware-inspired details only to the
 // shell background, leaving the tappable keys and results unobscured.
 Drawable dockSurface(){
  Drawable base=surfaceDrawable(theme.dex()?theme.shellColor():0xff202329,22);
  if(!theme.spaceConsole()&&!theme.terminal())return base;
  final boolean console=theme.spaceConsole();
  Drawable detail=new Drawable(){
   final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   final Path clip=new Path();
   @Override public void draw(Canvas c){
    Rect b=getBounds();
    c.save();clip.reset();
    clip.addRoundRect(new RectF(b),dp(theme.radius(22)),dp(theme.radius(22)),Path.Direction.CW);
    c.clipPath(clip);
    if(console){
     p.setColor(0xffe4ad41);p.setStrokeWidth(dp(2));p.setStrokeCap(Paint.Cap.SQUARE);
     for(int i=0;i<3;i++){
      float left=b.left+dp(13+i*5),right=b.right-dp(13+i*5);
      c.drawLine(left,b.top+dp(6),left+dp(3),b.top+dp(3),p);
      c.drawLine(right,b.top+dp(6),right-dp(3),b.top+dp(3),p);
     }
    }else{
     p.setColor(0x092cff58);p.setStrokeWidth(Math.max(1,dp(.5f)));
     for(int y=b.top+dp(4);y<b.bottom;y+=Math.max(2,dp(4)))
      c.drawLine(b.left+dp(2),y,b.right-dp(2),y,p);
    }
    c.restore();
   }
   @Override public void setAlpha(int alpha){p.setAlpha(alpha);}
   @Override public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);}
   @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  };
  LayerDrawable decorated=new LayerDrawable(new Drawable[]{base,detail});
  decorated.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
  decorated.setPadding(0,0,0,0);
  return decorated;
 }
 void bg(View t,int c,int r){t.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(theme.light()?0x22000000:0x44ffffff),surfaceDrawable(c,r),null));}
 TextView action(String s,OnClickListener f){TextView t=text(s,15,accent);t.setGravity(CENTER);bg(t,tint,13);t.setOnClickListener(f);return t;}
 void shortcutButton(TextView button){shortcutButton(button,theme.light()?WHITE:Color.WHITE);}
 void shortcutButton(TextView button,int labelColor){
  button.setTextColor(theme.foreground(labelColor));
  button.setTextSize(13);
  button.setAutoSizeTextTypeUniformWithConfiguration(spacedTheme()?9:10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  bg(button,tint,11);
  button.setBackground(new InsetDrawable(button.getBackground(),0,dp(6),0,dp(6)));
  button.setPadding(dp(3),0,dp(3)+themeShadow(11),themeShadow(11));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);
  if(actions.getChildCount()>0)p.leftMargin=dp(spacedTheme()?6:10);
  actions.addView(button,p);
 }
 final Pull pull=new Pull();
 boolean consumedPull,alphabetPress;
 PanelState.Choice origin;
 PanelState.Choice choice(){return new PanelState.Choice(letter,mode,edit);}
 void showChoice(PanelState.Choice next){
  letter=next.letter;mode=next.mode;selected=null;favoritesLocked=false;
  list.keepPlace=false;refresh();list.setSelection(0);
 }
 void toggleAliases(){
  if(edit||alias!=null)return;
  tick();
  if(!aliasMode){
   beforeAliases=choice();aliasMode=true;
   showChoice(new PanelState.Choice(-1,0));
  }else{
   aliasMode=false;showChoice(beforeAliases);
  }
  if(search)anchorBest();
 }
 boolean favoriteEditAvailable(){return PanelState.favoriteEditAvailable(letter,edit,search,aliasMode,alias!=null);}
 void openBarAction(){
  if(search&&alias==null){searchBrowser();return;}
  if(favoriteEditAvailable()){
   tick();editCurrentFavorites();
  }else if(!edit&&!search&&alias==null)toggleAliases();
 }
 String heldApp(int key){
  return key<0?null:prefs.getString(PanelState.holdKey(key),null);
 }
 boolean beginAssignment(){
  if(keyboardCollapsed||keyboardAnimation!=null||edit||usingSearchPad()||pull.dragged())return false;
  pull.reset();tick();
  if(glance.opened)glance.close(false);
  origin=aliasMode?beforeAliases:choice();
  aliasMode=false;edit=assigning=true;
  showAssignment(letter);
  return true;
 }
 void showAssignment(int key){
  showChoice(new PanelState.Choice(key,0));
  results.animate().cancel();
  results.setTranslationY(dp(54));
  results.animate().translationY(0).setDuration(210)
    .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
 }
 String keyName(int key){return key==GridSpec.HASH?"#":String.valueOf((char)('A'+key));}
 void assignApp(Entry app){
  if(!assigning||letter<0||app.app==null||!shown.contains(app))return;
  tick();
  boolean remove=app.id.equals(heldApp(letter));
  prefs.edit().putString(PanelState.holdKey(letter),remove?null:app.id).apply();
  toast(remove?"Shortcut removed from "+keyName(letter):"Hold "+keyName(letter)+" to open "+app.name);
  refresh();list.setSelection(0);
 }
 boolean launchHeldApp(int key){
  if(edit||aliasMode||usingSearchPad()||keyboardCollapsed||keyboardAnimation!=null||glance.opened||pull.dragged())return false;
  String id=heldApp(key);
  if(id==null)return false;
  pull.reset();tick();
  for(Entry app:all)if(app.app!=null&&id.equals(app.id)){
   openApp(app);return true;
  }
  toast(ready?"App unavailable. Hold A–Z to reassign.":"Loading apps…");
  return true;
 }
 void tapLetter(int key){
  if(padCollapsed()||keyboardAnimation!=null)return;
  if(usingSearchPad()){typeSearchKey(key,false);return;}
  if(assigning){showAssignment(key);return;}
  if(aliasMode){
   if(key==letter)showChoice(new PanelState.Choice(-1,0));
   else showChoice(new PanelState.Choice(key,0));
   return;
  }
  PanelState.Choice next=choice().tap(key);
  if(key==letter)tick();
  showChoice(next);
 }
 void tick(){bar.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);}
 final Rect hitArea=new Rect();
 boolean hit(View view,int x,int y){
  return view.isShown()&&view.getGlobalVisibleRect(hitArea)&&hitArea.contains(x,y);
 }
 final SearchGlide searchGlide=new SearchGlide();
 final SwipePredictor.Trace swipeTrace=new SwipePredictor.Trace();
 final FreeSwipe freeSwipe=new FreeSwipe();
 final Path swipeTrail=new Path();
 final Paint swipeInk=new Paint(Paint.ANTI_ALIAS_FLAG);
 final int[] glidePadOrigin=new int[2];
 int searchGlideHighlight=-1;
 LinearLayout swipeChoices;
 final TextView[] swipeChoiceButtons=new TextView[3];
 List<String> swipeAlternatives=Collections.emptyList();
 String swipeSnapshot="";
 int swipeWordStart=-1,swipeWordEnd=-1;
 float searchGlideX,searchGlideY;
 final Runnable holdSearchKey=()->{
  if(!searchGlide.active()||searchGlide.gliding()||searchGlide.held()||
     !usingSearchPad()||padCollapsed()||!hasWindowFocus())return;
  int first=searchGlide.first();
  if(!searchSymbols&&first<GridSpec.HASH){
   searchGlide.hold();buttons[first].performLongClick();
  }
 };
 void highlightSearchKey(int key){
  if(searchGlideHighlight==key)return;
  int old=searchGlideHighlight;searchGlideHighlight=key;
  if(old>=0&&buttons[old]!=null)buttons[old].invalidate();
  if(key>=0&&buttons[key]!=null)buttons[key].invalidate();
 }
 void cancelSearchGlide(){
  if(keys!=null)keys.removeCallbacks(holdSearchKey);
  searchGlide.cancel();freeSwipe.clear();swipeTrace.clear();swipeTrail.reset();highlightSearchKey(-1);if(keys!=null)keys.invalidate();
 }
 int searchKeyAt(float x,float y,boolean center){
  return SearchGlide.keyAt(keys.spec,x-glidePadOrigin[0],y-glidePadOrigin[1],center);
 }
 void trackSwipe(float rawX,float rawY){
  float x=rawX-glidePadOrigin[0],y=rawY-glidePadOrigin[1];
  swipeTrace.add(x,y);swipeTrail.lineTo(x,y);
 }
 void buildSwipeChoices(){
  swipeChoices=box(false);swipeChoices.setGravity(CENTER_VERTICAL);swipeChoices.setVisibility(GONE);
  for(int i=0;i<swipeChoiceButtons.length;i++){
   final int index=i;
   TextView chip=swipeChoiceButtons[i]=text("",14,WHITE);
   chip.setSingleLine(true);chip.setEllipsize(TextUtils.TruncateAt.END);chip.setGravity(CENTER);
   chip.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   chip.setPadding(dp(5),0,dp(5),0);
   chip.setOnClickListener(v->chooseSwipeAlternative(index));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(34),1);
   if(i>0)lp.leftMargin=dp(4);swipeChoices.addView(chip,lp);
  }
  controls.addView(swipeChoices,-1,dp(38));
 }
 void clearSwipeChoices(){
  swipeAlternatives=Collections.emptyList();swipeSnapshot="";swipeWordStart=swipeWordEnd=-1;
  if(swipeChoices!=null&&swipeChoices.getVisibility()!=GONE){
   immediateSearchResults=true;swipeChoices.setVisibility(GONE);
  }
 }
 void showSwipeChoices(List<String> words,int start,int end){
  if(swipeChoices==null||words.size()<2||padCollapsed())return;
  swipeAlternatives=new ArrayList<>(words);swipeWordStart=start;swipeWordEnd=end;
  swipeSnapshot=field.getText().toString();
  for(int i=0;i<swipeChoiceButtons.length;i++){
   TextView chip=swipeChoiceButtons[i];
   if(i>=words.size()){chip.setVisibility(GONE);continue;}
   chip.setVisibility(VISIBLE);chip.setText(words.get(i));
   chip.setTextColor(i==0?theme.selectedText():WHITE);
   bg(chip,i==0?theme.selectedKey(accent):0xff383c43,8);
   chip.setContentDescription((i==0?"Current swipe word: ":"Replace swipe word with ")+words.get(i));
  }
  immediateSearchResults=true;swipeChoices.setVisibility(VISIBLE);root.requestLayout();
 }
 void insertSwipeWord(List<String> words){
  String word=words.get(0);
  int cursor=field.getSelectionStart(),end=field.getSelectionEnd();
  if(cursor<0||end<0)cursor=end=field.length();
  int start=Math.min(cursor,end);
  boolean space=cursor>0&&cursor==end&&Character.isLetterOrDigit(field.getText().charAt(cursor-1));
  insertSearchText(space?" "+word:word);
  showSwipeChoices(words,start+(space?1:0),start+(space?1:0)+word.length());
 }
 void chooseSwipeAlternative(int index){
  if(index<0||index>=swipeAlternatives.size()||!swipeSnapshot.contentEquals(field.getText())||
     swipeWordStart<0||swipeWordEnd>field.length())return;
  ArrayList<String> words=new ArrayList<>(swipeAlternatives);
  String word=words.remove(index);words.add(0,word);
  int start=swipeWordStart,end=swipeWordEnd;
  tick();field.getText().replace(start,end,word);field.setSelection(start+word.length());
  showSwipeChoices(words,start,start+word.length());
 }
 boolean searchGlideTouch(MotionEvent ev){
  int action=ev.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){
   cancelSearchGlide();
   if(!usingSearchPad()||padCollapsed()||keyboardAnimation!=null||
      !root.isShown()||!keys.isShown()||setup.visible()||aliasPage!=null)return false;
   keys.getLocationOnScreen(glidePadOrigin);
   int key=searchKeyAt(ev.getRawX(),ev.getRawY(),false);
   if(key<0||!buttons[key].isEnabled()||!hit(buttons[key],(int)ev.getRawX(),(int)ev.getRawY()))return false;
   searchGlide.start(key,searchSymbols);freeSwipe.start(key,ev.getEventTime());highlightSearchKey(key);
   float localX=ev.getRawX()-glidePadOrigin[0],localY=ev.getRawY()-glidePadOrigin[1];
   swipeTrace.add(localX,localY);swipeTrail.moveTo(localX,localY);
   searchGlideX=ev.getRawX();searchGlideY=ev.getRawY();
   keys.postDelayed(holdSearchKey,ViewConfiguration.getLongPressTimeout());
   pull.reset();consumedPull=false;return true;
  }
  if(!searchGlide.active())return false;
  if(action==MotionEvent.ACTION_CANCEL||ev.getPointerCount()!=1||!usingSearchPad()||padCollapsed()){
   cancelSearchGlide();return true;
  }
  if(action!=MotionEvent.ACTION_MOVE&&action!=MotionEvent.ACTION_UP)return true;
  float x=ev.getRawX(),y=ev.getRawY();
  if(Math.hypot(x-searchGlideX,y-searchGlideY)>ViewConfiguration.get(this).getScaledTouchSlop())
   keys.removeCallbacks(holdSearchKey);
  if(!searchGlide.held()){
   // Track the continuous gesture, without inserting characters crossed on
   // the way. Only the symbol pad retains direct consecutive-key entry.
   StringBuilder entered=new StringBuilder();
   float offsetX=x-ev.getX(),offsetY=y-ev.getY();
   for(int i=0;i<ev.getHistorySize();i++){
    float px=ev.getHistoricalX(i)+offsetX,py=ev.getHistoricalY(i)+offsetY;
    int crossing=searchKeyAt(px,py,true);
    if(searchSymbols)entered.append(searchGlide.move(crossing));else {searchGlide.visit(crossing);freeSwipe.visit(crossing,ev.getHistoricalEventTime(i));}
    trackSwipe(px,py);
   }
   int crossing=searchKeyAt(x,y,action!=MotionEvent.ACTION_UP);
   if(searchSymbols)entered.append(searchGlide.move(crossing));else {searchGlide.visit(crossing);freeSwipe.visit(crossing,ev.getEventTime());}
   trackSwipe(x,y);
   if(searchGlide.gliding()){keys.removeCallbacks(holdSearchKey);keys.invalidate();}
   if(searchSymbols&&entered.length()>0){tick();insertSearchText(entered.toString());}
   highlightSearchKey(searchKeyAt(x,y,false));
  }
  if(action==MotionEvent.ACTION_UP){
   int first=searchGlide.first();
   boolean tap=!searchGlide.gliding()&&!searchGlide.held()&&searchKeyAt(x,y,false)==first;
   List<String> predictions=new ArrayList<>();
   boolean predict=!searchSymbols&&searchGlide.gliding()&&!searchGlide.held();
   if(predict){
    int end=searchKeyAt(x,y,false);if(end<0)end=searchGlide.last();
    SwipePredictor.Dictionary vocabulary=aliasMode?lookupSwipe:mode==1?contactSwipe:appSwipe;
    String spelling=freeSwipe.finish(end,ev.getEventTime());
    String literal=freeSwipe.pauses()>0?spelling:FreeSwipe.corners(keys.spec,swipeTrace,first,end);
    // A slow start alone must never switch the recognition mode.
    if(freeSwipe.explicit()&&freeSwipe.pauses()>=2&&!spelling.isEmpty())predictions.add(spelling);
    for(String word:SwipePredictor.suggest(keys.spec,swipeTrace,first,end,vocabulary,commonSwipe,englishSwipe))
     if(!predictions.contains(word))predictions.add(word);
    if(!literal.isEmpty()&&!predictions.contains(literal)&&(predictions.size()<3||freeSwipe.pauses()>0)){
     if(predictions.size()>=3)predictions.set(2,literal);else predictions.add(literal);
    }
    if(predictions.size()>3)predictions=predictions.subList(0,3);
   }
   cancelSearchGlide();
   if(tap)buttons[first].performClick();
   else if(!predictions.isEmpty()){tick();insertSwipeWord(predictions);}
   else if(predict)toast("Pause briefly on each letter to spell freely");
  }
  return true;
 }
 public boolean dispatchTouchEvent(MotionEvent ev){
  if(googlePanel!=null||wallpaperSession!=null||colorsPage!=null)return super.dispatchTouchEvent(ev);
  int a=ev.getActionMasked();
  if(a==MotionEvent.ACTION_DOWN)settingsOutsideTouch=false;
  if(settingsOutsideTouch)return true;
  // The expanded dock owns settings touches; tapping anywhere else collapses it.
  if(settingsPage!=null&&settingsPage.getVisibility()==VISIBLE){
   if(a==MotionEvent.ACTION_DOWN&&!hit(settingsPage,(int)ev.getRawX(),(int)ev.getRawY())){
    settingsOutsideTouch=true;closeSettings();return true;
   }
   return settingsClosing||super.dispatchTouchEvent(ev);
  }
  if(a==MotionEvent.ACTION_DOWN){
   consumedPull=false;alphabetPress=false;pull.reset();
   if(root.getVisibility()==VISIBLE&&!usingSearchPad()&&!edit){
    int x=(int)ev.getRawX(),y=(int)ev.getRawY();
    boolean onCard=glance.opened&&glance.onCard(x,y);
    // Let a scrolling list finish its gesture, even if it reaches the end.
    if(!onCard||!glance.canScrollUpward()){
     boolean background=glance.opened&&!onCard&&!hit(controls,x,y)&&glance.backgroundAt(x,y);
     alphabetPress=hit(alphabetButton,x,y);
     pull.start(ev.getX(),ev.getY(),hit(bar,x,y),glance.opened,background);
    }
   }
  }
  if(consumedPull)return true;
  if(a==MotionEvent.ACTION_CANCEL||ev.getPointerCount()!=1||root.getVisibility()!=VISIBLE)pull.reset();
  if(a==MotionEvent.ACTION_MOVE||a==MotionEvent.ACTION_UP){
   Pull.Action gesture=pull.move(ev.getX(),ev.getY(),ViewConfiguration.get(this).getScaledTouchSlop(),dp(40),a==MotionEvent.ACTION_UP);
   if(gesture!=Pull.Action.NONE){
    consumedPull=true;cancelTouch(ev);
    if(gesture==Pull.Action.OPEN){
     if(letter>=0||aliasMode)returnHome(new PanelState.Choice(-1,0));
     glance.open();
    }else glance.close(true);
    return true;
   }
  }
  if(a==MotionEvent.ACTION_UP&&alphabetPress&&pull.dragged()){
   cancelTouch(ev);return true;
  }
  return super.dispatchTouchEvent(ev);
 }
 private void cancelTouch(MotionEvent ev){
  MotionEvent cancel=MotionEvent.obtain(ev);
  cancel.setAction(MotionEvent.ACTION_CANCEL);
  super.dispatchTouchEvent(cancel);cancel.recycle();
 }
 void openShade(){
  try{
   if(ShadeService.expand())return;
  }catch(RuntimeException ignored){}
  try{
   Object manager=getSystemService("statusbar");
   manager.getClass().getMethod("expandNotificationsPanel").invoke(manager);
   return;
  }catch(ReflectiveOperationException|RuntimeException ignored){}
  setup.show(true);
 }
 public void onCreate(Bundle b){
  prefs=getSharedPreferences("index",0);
  keyboardCollapsed=prefs.getBoolean("keyboardCollapsed",false);
  keyboardExpansion=keyboardCollapsed?0f:1f;
  theme=LauncherTheme.from(prefs.getString(LauncherTheme.KEY,"default"));
  // Custom wallpaper colors belong to Default only. Keep them saved when switching away.
  wallpaperPalette=theme==LauncherTheme.DEFAULT?WallpaperPalette.read(prefs.getString(WallpaperPalette.KEY,null)):WallpaperPalette.off();
  if(wallpaperPalette.mode==WallpaperPalette.AUTOMATIC){
   wallpaperPalette=new WallpaperPalette(WallpaperPalette.MANUAL,wallpaperPalette.style,wallpaperPalette.tone,wallpaperPalette.intensity,wallpaperPalette.index,wallpaperPalette.colors);
   prefs.edit().putString(WallpaperPalette.KEY,wallpaperPalette.encode()).apply();
  }
  LauncherTheme.configure(theme,wallpaperPalette);
  if(Build.VERSION.SDK_INT>=27){
   try{
    android.app.WallpaperColors colors=android.app.WallpaperManager.getInstance(this).getWallpaperColors(android.app.WallpaperManager.FLAG_SYSTEM);
    if(colors!=null)LauncherTheme.adaptiveWallpaper(colors.getPrimaryColor().toArgb());
   }catch(RuntimeException ignored){}
  }
  if(theme.light()){
   int style=getResources().getIdentifier(theme.expressive()?"IndexExpressive":"IndexInk","style",getPackageName());
   if(style!=0)setTheme(style);
   WHITE=theme.foreground(WHITE);MUTED=theme.foreground(MUTED);
   accent=theme.foreground(accent);tint=theme.surface(tint);
  }
  if(theme.exactPicker()||theme.device()){
   WHITE=theme.foreground(0xfff4f5f7);MUTED=theme.foreground(0xffc6cbd3);
  }
  super.onCreate(b);
  if(Build.VERSION.SDK_INT>=29){
   // Android must not add a contrast scrim to transparent launcher system bars.
   getWindow().setStatusBarContrastEnforced(false);
   getWindow().setNavigationBarContrastEnforced(false);
  }
  if(Build.VERSION.SDK_INT>=27&&(theme==LauncherTheme.ADAPTIVE_GLASS||wallpaperPalette.mode==WallpaperPalette.AUTOMATIC)){
   glassWallpaperListener=(colors,which)->{
    if((which&android.app.WallpaperManager.FLAG_SYSTEM)!=0&&colors!=null){
     boolean changed=LauncherTheme.adaptiveWallpaper(colors.getPrimaryColor().toArgb());
     if(wallpaperPalette.mode==WallpaperPalette.AUTOMATIC)wallpaperPaletteChanged();
     else if(theme==LauncherTheme.ADAPTIVE_GLASS&&changed)adaptiveWallpaperChanged();
    }
   };
   try{android.app.WallpaperManager.getInstance(this).addOnColorsChangedListener(glassWallpaperListener,new android.os.Handler(android.os.Looper.getMainLooper()));}catch(RuntimeException ignored){}
  }
  if(!prefs.getBoolean("usedFavorites",false)){
   for(Map.Entry<String,?> entry:prefs.getAll().entrySet()){
    String key=entry.getKey();
    if((key.startsWith("app:")||key.startsWith("tel:"))&&Boolean.TRUE.equals(entry.getValue())){
     prefs.edit().putBoolean("usedFavorites",true).apply();break;
    }
   }
  }
  safe=new FrameLayout(this);
  root=new LinearLayout(this){
   protected void onMeasure(int ws,int hs){
    int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);
    int panelMargin=((LinearLayout.LayoutParams)controls.getLayoutParams()).topMargin;
    int innerWidth=Math.max(0,w-controls.getPaddingLeft()-controls.getPaddingRight());
    LinearLayout.LayoutParams dock=(LinearLayout.LayoutParams)bar.getLayoutParams();
    int available=h-dock.height-panelMargin-controls.getPaddingTop()-controls.getPaddingBottom();
    boolean systemSearch=usingSearchPad(),opening=systemSearch&&searchOpening;
    boolean resized=resizeHeight(searchToolsFrame,0);
    int fullGap=dp(spacedTheme()?10:8),homeGap=dp(spacedTheme()?4:3),reserve=dp(6+62+68+48);
    // The alphabet keeps its original geometry as it retracts. This avoids
    // the keys shrinking or changing position when IME insets reduce the root.
    AlphabetDock layout=new AlphabetDock(innerWidth,Math.max(0,available),fullGap,homeGap,dp(56),reserve,
     !systemSearch,keyboardExpansion);
    boolean dashboard=glance!=null&&glance.panel.getVisibility()==VISIBLE&&!systemSearch;
    // Use shorter rows on compact screens instead of hiding the alphabet after it opens.
    GridSpec alphabet=layout.grid;
    if(dashboard){
     int budget=Math.max(dp(72),available-fullGap-dp(232));
     if(alphabet.height>budget)alphabet=new GridSpec(innerWidth,budget,homeGap,dp(56));
    }
    int visibleGap=opening?SearchOpeningMotion.retract(openingGap,searchOpeningProgress,Math.max(0,available)):layout.gap;
    int visibleKeys=opening?SearchOpeningMotion.retract(openingKeys,searchOpeningProgress,Math.max(0,available-visibleGap)):dashboard?Math.round(alphabet.height*keyboardExpansion):layout.visibleKeys;
    GridSpec keyGrid=opening&&openingGrid!=null?openingGrid:alphabet;
    LinearLayout.LayoutParams keyParams=(LinearLayout.LayoutParams)keys.getLayoutParams();
    if(keyParams.bottomMargin!=visibleGap){keyParams.bottomMargin=visibleGap;resized=true;}
    resized|=keys.updateGeometry(keyGrid,visibleKeys);
    int room=Math.max(0,available-visibleGap);
    boolean compactSettings=spacedTheme()&&settingsPage!=null&&settingsPage.getVisibility()==VISIBLE&&
     SettingsDock.height(room,visibleKeys,clockHeight()+dp(14),0,0,dp(590),1)<dp(210);
    LinearLayout.LayoutParams clockParams=(LinearLayout.LayoutParams)clock.getLayoutParams();
    if(opening&&openingClock>0){
     int ch=SearchOpeningMotion.retract(openingClock,searchOpeningProgress,room);
     int ct=SearchOpeningMotion.retract(openingClockTop,searchOpeningProgress,Math.max(0,room-ch));
     int cb=SearchOpeningMotion.retract(openingClockBottom,searchOpeningProgress,Math.max(0,room-ch-ct));
     resizeHeight(clock,ch);clockParams.topMargin=ct;clockParams.bottomMargin=cb;
     clock.setAlpha(1-searchOpeningProgress);clock.setVisibility(ch>0?VISIBLE:GONE);
    }else{
     int extra=0;
     if(dashboard){
      int panelHeight=GlancePolicy.height(room,visibleKeys,clockHeight()+dp(14));
      resizeHeight(glance.panel,panelHeight);
      extra=Math.round(glance.reveal*panelHeight);
     }
     resizeHeight(clock,clockHeight()+extra);clockParams.topMargin=dp(8);clockParams.bottomMargin=dp(6);
     clock.setAlpha(1f);clock.setVisibility(!edit&&!search&&alias==null&&!compactSettings&&(dashboard||room-visibleKeys>=dp(220))?VISIBLE:GONE);
    }
    int top=clock.getVisibility()==VISIBLE?0:dp(6);
    if(getPaddingTop()!=top)setPadding(0,top,0,0);
    int clockSpace=clock.getVisibility()==VISIBLE?clockParams.height+clockParams.topMargin+clockParams.bottomMargin:0;
    int actionSpace=(actions.getVisibility()==VISIBLE?dp(48):0)+(swipeChoices!=null&&swipeChoices.getVisibility()==VISIBLE?dp(38):0);
    boolean settingsOpen=settingsPage.getVisibility()==VISIBLE;
    int settingsHeight=settingsOpen?SettingsDock.height(room,visibleKeys,clockSpace,actionSpace,
      getPaddingTop(),dp(590),settingsExpansion):0;
    if(settingsOpen){
     resized|=resizeHeight(settingsPage,settingsHeight);
    }
    int capacity=ResultsDock.capacity(room,visibleKeys,clockSpace,actionSpace,getPaddingTop(),settingsHeight,0);
    boolean hasContent=false;
    for(int i=0;i<results.getChildCount();i++)if(results.getChildAt(i).getVisibility()!=GONE){hasContent=true;break;}
    int resultPadding=hasContent?dp(4):0;
    if(results.getPaddingBottom()!=resultPadding)results.setPadding(0,0,0,resultPadding);
    // Measure only enough list rows to fill the remaining screen. Keep the
    // content at its measured height and animate the enclosing clipped frame.
    int desired=0;
    if(!settingsOpen&&hasContent&&capacity>0){
     results.measure(MeasureSpec.makeMeasureSpec(innerWidth,MeasureSpec.EXACTLY),
       MeasureSpec.makeMeasureSpec(capacity,MeasureSpec.AT_MOST));
     desired=Math.min(capacity,results.getMeasuredHeight());
    }
    long now=android.os.SystemClock.uptimeMillis();
    boolean animate=!settingsOpen&&!imeAnimating&&keyboardAnimation==null&&(Build.VERSION.SDK_INT<26||android.animation.ValueAnimator.areAnimatorsEnabled());
    int visible;
    if(opening){
     visible=SearchOpeningMotion.reveal(openingResults,desired,capacity,searchOpeningProgress);
     resultsMotion.height(visible,capacity,now,false);
    }else visible=resultsMotion.height(desired,capacity,now,animate&&!immediateSearchResults);
    immediateSearchResults=false;
    boolean contentResized=resizeHeight(results,desired);
    if(contentResized)resultsFrame.forceLayout();
    resized|=contentResized;
    resized|=resizeHeight(resultsFrame,visible);
    if(resized)controls.forceLayout();
    if(resultsMotion.running&&!resultsLayoutPosted){
     resultsLayoutPosted=true;postOnAnimation(resultsLayout);
    }
    super.onMeasure(ws,hs);
   }
  };
  root.setOrientation(LinearLayout.VERTICAL);
  safe.addView(root,-1,-1);
  applySafePadding();
  if(Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   safe.setOnApplyWindowInsetsListener((v,i)->{
    pendingImeInsets=i;
    // During animation the OS sends the final inset before the keyboard
    // moves. Keep the current geometry until onProgress supplies each frame.
    if(!imeAnimating)applyWindowInsets(i);
    observeSystemIme(i.isVisible(WindowInsets.Type.ime()));
    return WindowInsets.CONSUMED;
   });
   safe.setWindowInsetsAnimationCallback(new WindowInsetsAnimation.Callback(WindowInsetsAnimation.Callback.DISPATCH_MODE_STOP){
    @Override public void onPrepare(WindowInsetsAnimation animation){
     if((animation.getTypeMask()&WindowInsets.Type.ime())!=0){
      imeAnimating=true;
      if(searchOpening){openingImeStart=searchOpeningProgress;stopOpeningAnimator();}
     }
    }
    @Override public WindowInsets onProgress(WindowInsets insets,List<WindowInsetsAnimation> running){
     if(imeAnimating)applyWindowInsets(insets);
     if(searchOpening)for(WindowInsetsAnimation animation:running){
      if((animation.getTypeMask()&WindowInsets.Type.ime())!=0){
       advanceSearchOpening(SearchOpeningMotion.continueWith(openingImeStart,animation.getInterpolatedFraction()));break;
      }
     }
     return insets;
    }
    @Override public void onEnd(WindowInsetsAnimation animation){
     if((animation.getTypeMask()&WindowInsets.Type.ime())==0)return;
     imeAnimating=false;
     if(searchOpening)finishSearchOpening();
     WindowInsets finalInsets=safe.getRootWindowInsets();
     if(finalInsets==null)finalInsets=pendingImeInsets;
     if(finalInsets!=null){applyWindowInsets(finalInsets);observeSystemIme(finalInsets.isVisible(WindowInsets.Type.ime()));}
     if(list!=null&&search&&!list.keepPlace)list.post(Home.this::anchorBest);
    }
   });
  }else{
   // adjustResize moves the bar on Android 8–10. Observe viewport changes
   // so scroll-to-hide and Back behave the same on those releases.
   safe.getViewTreeObserver().addOnGlobalLayoutListener(()->{
    Rect frame=new Rect();safe.getWindowVisibleDisplayFrame(frame);
    int viewport=Math.min(safe.getHeight(),frame.height());
    if(viewport<=0)return;
    legacyMaxViewport=Math.max(legacyMaxViewport,viewport);
    observeSystemIme(legacyMaxViewport-viewport>dp(90));
   });
  }
  clock=box(true);clockRow=box(false);
  if(theme.dex()){
   GradientDrawable screen=shape(0xf5111418,24);
   screen.setStroke(dp(4),theme.shellColor());
   clock.setBackground(screen);
  }else clock.setBackground(surfaceDrawable(0xf5111418,24));
  clock.setPadding(dp(spacedTheme()?10:12),spacedTheme()?themeBorder():0,dp(spacedTheme()?10:12)+themeShadow(24),themeShadow(24));
  clock.addView(clockRow,-1,clockHeight()-clock.getPaddingTop()-clock.getPaddingBottom());
  TextClock time=new TextClock(this);
  time.setFormat12Hour("h:mm a");time.setFormat24Hour("HH:mm");
  time.setTypeface(theme.mono()?Typeface.MONOSPACE:theme.pda()?pocketTypeface():Typeface.DEFAULT_BOLD);
  addClockItem(time,20,32);
  addClockDivider(clockRow);
  TextClock date=new TextClock(this);
  date.setFormat12Hour("EEE, MMM d");date.setFormat24Hour("EEE, MMM d");
  date.setTypeface(theme.mono()?Typeface.MONOSPACE:theme.pda()?pocketTypeface():Typeface.create("sans-serif-medium",Typeface.NORMAL));
  addClockItem(date,16,36);
  addClockDivider(clockRow);
  battery=text("—",17,Color.WHITE);
  battery.setTypeface(theme.mono()?Typeface.MONOSPACE:theme.pda()?pocketTypeface():Typeface.DEFAULT_BOLD);
  batteryIcon.setBounds(0,0,dp(23),dp(16));
  battery.setCompoundDrawablePadding(dp(4));
  battery.setCompoundDrawablesRelative(batteryIcon,null,null,null);
  addClockItem(battery,17,32);
  LinearLayout.LayoutParams clockLayout=lp(-1,clockHeight());
  clockLayout.topMargin=dp(8);clockLayout.bottomMargin=dp(6);
  root.addView(clock,clockLayout);
  results=new LinearLayout(this);
  results.setOrientation(LinearLayout.VERTICAL);results.setGravity(BOTTOM);results.setPadding(0,0,0,dp(4));
  // A weighted empty spacer keeps the complete dock bottom-aligned.
  grow(root,new Space(this));
  header=box(false);
  header.setMinimumHeight(dp(56));
  LinearLayout.LayoutParams headerLayout=lp(-1,-2);
  headerLayout.bottomMargin=dp(7);
  results.addView(header,headerLayout);
  // Keep the full tap target, rounded surface and text in the same measured view.
  emptyFavorites=box(true);
  emptyFavorites.setGravity(CENTER);
  emptyFavorites.setMinimumHeight(dp(62));
  bg(emptyFavorites,0xbb101318,14);
  emptyFavorites.setPadding(dp(16),dp(10),dp(16),dp(10));
  emptyTitle=emptyLine("",17);
  emptyHint=emptyLine("Tap here to add favorites",13);
  emptyFavorites.addView(emptyTitle,-1,-2);
  LinearLayout.LayoutParams hintLayout=lp(-1,-2);
  hintLayout.topMargin=dp(2);
  emptyFavorites.addView(emptyHint,hintLayout);
  emptyFavorites.setVisibility(GONE);
  results.addView(emptyFavorites,-1,-2);
  emptyLookup=box(false);
  emptyLookup.setVisibility(GONE);
  TextView addLookupApp=lookupAddButton("Add App",false);
  TextView addLookupWebsite=lookupAddButton("Add Website",true);
  emptyLookup.addView(addLookupApp,new LinearLayout.LayoutParams(0,dp(52),1));
  LinearLayout.LayoutParams websiteButton= new LinearLayout.LayoutParams(0,dp(52),1);
  websiteButton.leftMargin=dp(8);
  emptyLookup.addView(addLookupWebsite,websiteButton);
  results.addView(emptyLookup,-1,-2);
  buildSearchModes();
  list=new ResultList();
  list.setDivider(new ColorDrawable(0));list.setDividerHeight(dp(spacedTheme()?8:7));
  list.setPadding(0,0,0,0);list.setAdapter(adapter);
  results.addView(list,lp(-1,-2));
  list.setOnScrollListener(new AbsListView.OnScrollListener(){
   public void onScroll(AbsListView v,int first,int visible,int count){}
   public void onScrollStateChanged(AbsListView v,int state){
    if(state!=SCROLL_STATE_TOUCH_SCROLL)return;
    if(search||edit||alias!=null)list.keepPlace=true;
    dismissSearchKeyboardForScroll();
   }
  });
  list.addOnLayoutChangeListener((v,l,t,r,bottom,ol,ot,or,ob)->{
   if(search&&!searchOpening&&!imeAnimating&&selected==null&&!list.keepPlace&&bottom-t!=ob-ot&&list.getLastVisiblePosition()<display.size()-1)list.post(this::anchorBest);
  });
  actions=box(false);actions.setPadding(dp(4),0,dp(4),0);
  bar=box(false);bar.setLayoutDirection(LAYOUT_DIRECTION_LTR);
  if(spacedTheme())bar.setPadding(dp(2),dp(2),dp(2)+themeShadow(26),dp(2)+themeShadow(26));
  alphabetButton=new AlphabetButton();
  bar.addView(alphabetButton,dp(68),-1);
  prompt=text("",17,WHITE);if(theme.neo()||theme.expressive())prompt.setTypeface(Typeface.DEFAULT_BOLD);else if(theme.pda()||theme.dex())prompt.setTypeface(pocketTypeface());prompt.setPadding(dp(8),0,dp(2),0);
  prompt.setAutoSizeTextTypeUniformWithConfiguration(12,17,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  prompt.setOnClickListener(v->{
   if(search||alias!=null||assigning)return;
   if(edit){
    tick();
    showChoice(choice().toggleEditor());
   }else startSearch();
  });
  prompt.setOnLongClickListener(v->{
   pull.reset();
   if(!edit&&!search&&alias==null)openGoogle();
   return true;
  });
  prompt.setOnTouchListener(new OnTouchListener(){
   float x,y;boolean canceled;
   public boolean onTouch(View v,MotionEvent event){
    if(event.getActionMasked()==MotionEvent.ACTION_DOWN){
     x=event.getX();y=event.getY();canceled=false;
    }else if(!canceled&&(event.getPointerCount()>1||
      Math.hypot(event.getX()-x,event.getY()-y)>ViewConfiguration.get(Home.this).getScaledTouchSlop())){
     canceled=true;v.cancelLongPress();v.setPressed(false);
    }
    return canceled;
   }
  });
  grow(bar,prompt);
  field=new SearchField();field.setSingleLine();if(theme.pda())field.setTypeface(pocketRegular);else if(theme.mono())field.setTypeface(Typeface.MONOSPACE);field.setTextSize(16);field.setTextColor(WHITE);field.setHintTextColor(theme.foreground(0xffd7dbe2));field.setBackground(null);field.setPadding(dp(spacedTheme()?12:14),0,dp(spacedTheme()?3:0),0);field.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI);grow(bar,field);
  field.addTextChangedListener(new TextWatcher(){
   int previousLength;boolean switchingSpace;
   public void beforeTextChanged(CharSequence s,int a,int b,int c){if(!switchingSpace)previousLength=s.length();}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable e){
   if(switchingSpace)return;
   // An IME commits Space as ordinary text, not necessarily as a key event.
   // Consume only one Space entered into a genuinely empty app/contact query.
   if(PanelState.switchOnSpace(search,aliasMode||alias!=null,!searchPadCollapsed,previousLength,e)){
    switchingSpace=true;
    try{BaseInputConnection.removeComposingSpans(e);e.clear();}finally{switchingSpace=false;}
    query="";updateSearchActions();selectSearchCategory(GridSpec.nextMode(mode));return;
   }
   clearSwipeChoices();updateSearchActions();
   if(alias!=null)return;
   query=e.toString().trim();
   if(search){
    boolean filterOnly=twoToneSearch()&&selected==null&&!favoritesLocked&&searchModes.getVisibility()==VISIBLE;
    list.keepPlace=false;selected=null;
    immediateSearchResults=true;
    if(filterOnly)refresh(true);else refresh();
    anchorBest();
   }
  }});
  field.setOnEditorActionListener((v,id,e)->{
   if(e!=null&&(e.getAction()!=KeyEvent.ACTION_DOWN||e.getRepeatCount()!=0))return true;
   submitSearch();
   return true;
  });
  clear=text("×",25,WHITE);clear.setGravity(CENTER);
  clear.setContentDescription("Delete one character; hold to clear search");
  clear.setOnClickListener(v->{tick();deleteSearchCharacter();});
  clear.setOnLongClickListener(v->{tick();field.getText().clear();return true;});
  bar.addView(clear,dp(48),-1);
  send=new ImageButton(this);
  bg(send,Color.TRANSPARENT,26);
  send.setPadding(dp(10),dp(10),dp(10),dp(10));
  send.setScaleType(ImageView.ScaleType.FIT_CENTER);
  send.setOnClickListener(v->submitAlias());
  bar.addView(send,dp(52),dp(52));
  done=text("✓",24,WHITE);done.setGravity(CENTER);
  done.setContentDescription("Finish editing favorites");
  done.setOnClickListener(v->{if(edit)returnHome(origin);});
  bar.addView(done,dp(52),-1);
  aliasButton=new LookupButton();
  aliasButton.setOnClickListener(v->openBarAction());
  aliasButton.setOnLongClickListener(v->{
   if(!edit&&!search&&!aliasMode&&alias==null){pull.reset();tick();editCurrentFavorites();return true;}
   return false;
  });
  bar.addView(aliasButton,lookupWidth(),dp(48));
  controls=box(true);
  controls.setBackground(dockSurface());
  int pad=dp(spacedTheme()?10:8);
  controls.setPadding(pad,pad,pad+themeShadow(22),pad+themeShadow(22));
  LinearLayout.LayoutParams panelLayout=lp(-1,-2);
  panelLayout.topMargin=dp(6);
  root.addView(controls,panelLayout);
  resultsFrame=new FrameLayout(this);
  resultsFrame.setClipChildren(true);resultsFrame.setClipToPadding(true);
  resultsFrame.addView(results,new FrameLayout.LayoutParams(-1,0,BOTTOM));
  controls.addView(resultsFrame,lp(-1,0));
  controls.addView(actions,-1,dp(48));
  buildSwipeChoices();
  keys=new Pad();
  LinearLayout.LayoutParams keyLayout=lp(-1,-2);
  keyLayout.bottomMargin=dp(spacedTheme()?10:8);
  controls.addView(keys,keyLayout);
  for(int i=0;i<GridSpec.COUNT;i++){

   final int j=i;
   TextView k=buttons[j]=new Key(j);k.setId(View.generateViewId());k.setGravity(CENTER);if(theme.calculator())k.setTypeface(Typeface.DEFAULT_BOLD);else if(theme.spaceConsole())k.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));else if(theme.neo())k.setTypeface(Typeface.create("sans-serif-black",Typeface.NORMAL));else if(theme.pda()||theme.dex()||theme.expressive())k.setTypeface(pocketTypeface());
   k.setOnClickListener(v->tapLetter(j));
   k.setOnLongClickListener(v->{
    if(usingSearchPad()){if(!searchSymbols&&j<GridSpec.HASH){typeSearchKey(j,true);return true;}return false;}
    if(launchHeldApp(j))return true;
    if(!PanelState.canHoldToEdit(letter,j,edit,aliasMode,false))return false;
    pull.reset();editCurrentFavorites();
    return true;
   });
   k.setText(j==GridSpec.HASH?"#":""+(char)(65+j));
   keys.addView(k,new ViewGroup.LayoutParams(-2,-2));
  }
  buildSearchTools();
  controls.addView(bar,lp(-1,barHeight()));
  time.setOnClickListener(v->launch(new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)));
  date.setOnClickListener(v->clockShortcut(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_CALENDAR),
     new Intent(Intent.ACTION_VIEW,ContentUris.withAppendedId(android.provider.CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(),System.currentTimeMillis()))));
  battery.setOnClickListener(v->clockShortcut(new Intent(Intent.ACTION_POWER_USAGE_SUMMARY),
     new Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS)));
  OnLongClickListener hold=v->{
   if(search||alias!=null)return false;
   if(edit)return true;
   openSettings();return true;
  };
  for(View item:new View[]{time,date,battery})item.setOnLongClickListener(hold);
  for(View v:new View[]{root,results,clock,header,keys,safe}){
   v.setOnLongClickListener(hold);
   v.setOnClickListener(t->{
    if(!edit&&!search&&alias==null&&(letter>=0||aliasMode))returnHome(new PanelState.Choice(-1,0));
   });
  }
  buildSettingsDock();
  glance=new Glance(this);
  clock.addView(glance.panel,lp(-1,0));
  finishSettingsDock();
  setup=new LauncherSetup(this);
  setContentView(safe);refresh();safe.post(this::applyStatus);
  if(b!=null&&b.getBoolean("setupVisible"))setup.show(false);
  else setup.firstRun();
 }
 static final int SETTINGS_STATUS=0,SETTINGS_WALLPAPER=1,SETTINGS_APP=2,SETTINGS_WEB=3,
    SETTINGS_GLANCE=4,SETTINGS_PERMISSIONS=5,SETTINGS_SAVE=6,SETTINGS_RESTORE=7,SETTINGS_THEMES=8,SETTINGS_RESET_COLOR=9,SETTINGS_COLOR_PICKER=10;
 static final int SETTINGS_GREEN=0xffb8edac,SETTINGS_ICON_BG=0xff34413b;
 LinearLayout settingsAccess;
 void buildSettingsDock(){
  // The settings are the top child of the same rounded letter/search dock.
  // Only this child grows or collapses; no detached window covers the home.
  settingsPage=new FrameLayout(this);
  settingsPage.setVisibility(GONE);
  settingsPage.setClickable(true);
  settingsPage.setClipChildren(true);
  if(Build.VERSION.SDK_INT>=28)settingsPage.setAccessibilityPaneTitle("Launcher Settings");
  controls.addView(settingsPage,0,lp(-1,0));
  LinearLayout panel=box(true);
  panel.setPadding(dp(spacedTheme()?2:4),0,dp(spacedTheme()?2:4),dp(spacedTheme()?12:8));
  settingsPage.addView(panel,-1,-1);

  // A small sheet-style grab handle replaces the boxed arrow. The entire
  // header is a generous tap target, and a downward swipe also retracts it.
  FrameLayout top=new FrameLayout(this);
  bg(top,Color.TRANSPARENT,12);
  top.setContentDescription("Launcher Settings. Tap or swipe down to collapse.");
  top.setFocusable(true);
  top.setOnClickListener(v->closeSettings());
  View handle=new View(this);
  handle.setBackground(shape(theme.divider(0xff777d86),3));
  handle.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  FrameLayout.LayoutParams grip=new FrameLayout.LayoutParams(dp(32),dp(4),TOP|CENTER_HORIZONTAL);
  grip.topMargin=dp(spacedTheme()?6:4);
  top.addView(handle,grip);
  TextView title=text("Launcher Settings",20,WHITE);
  if(theme.dex()&&!theme.wallpaperColors())title.setTextColor(0xffffffff);
  title.setGravity(CENTER);
  title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  title.setAutoSizeTextTypeUniformWithConfiguration(14,20,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  title.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  FrameLayout.LayoutParams label=new FrameLayout.LayoutParams(-1,dp(38),TOP);
  label.topMargin=dp(spacedTheme()?15:12);
  top.addView(title,label);
  top.setOnTouchListener(new OnTouchListener(){
   float x,y;
   public boolean onTouch(View v,MotionEvent e){
    switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();break;
     case MotionEvent.ACTION_MOVE:
     case MotionEvent.ACTION_UP:
      float dy=e.getRawY()-y,dx=e.getRawX()-x;
      if(dy>dp(30)&&dy>Math.abs(dx)*1.5f){
       v.setPressed(false);
       closeSettings();
       return true;
      }
      break;
    }
    return false;
   }
  });
  panel.addView(top,-1,dp(spacedTheme()?60:54));

  settingsScroll=new ScrollView(this);
  settingsScroll.setFillViewport(false);
  settingsScroll.setVerticalScrollBarEnabled(true);
  settingsScroll.setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
  settingsScroll.setFocusableInTouchMode(true);
  settingsScroll.setClickable(true);
  grow(panel,settingsScroll);
  settings=box(true);
  settings.setPadding(0,dp(spacedTheme()?2:0),dp(spacedTheme()?2:0),dp(spacedTheme()?10:8));
  settings.setClickable(true);
  settingsScroll.addView(settings,-1,-2);
  View divider=new View(this);
  divider.setBackgroundColor(theme.divider(0xff41464e));
  LinearLayout.LayoutParams line=lp(-1,dp(1));
  line.topMargin=dp(spacedTheme()?8:6);
  panel.addView(divider,line);
  LinearLayout appearance=settingsGroup("Appearance");
  Switch status=new Switch(this);
  status.setText("Show status bar");status.setTextSize(theme.pda()?15:spacedTheme()?14:15);
  status.setTextColor(WHITE);status.setChecked(prefs.getBoolean("showStatus",true));
  status.setSingleLine(true);status.setEllipsize(TextUtils.TruncateAt.END);
  status.setPadding(dp(10),0,dp(10),0);status.setCompoundDrawablePadding(dp(10));
  status.setCompoundDrawablesRelative(settingsIcon(SETTINGS_STATUS),null,null,null);
  status.setSwitchPadding(dp(spacedTheme()?8:6));
  status.setThumbTintList(android.content.res.ColorStateList.valueOf(WHITE));
  status.setTrackTintList(new android.content.res.ColorStateList(new int[][]{
   new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xff719d6b,theme.divider(0xff555c65)}));
  bg(status,theme.expressive()?0xff383c43:0xff2b3037,12);
  if(spacedTheme()){
   settingsFacePadding(status,8,4,8,4,12);
   status.setCompoundDrawablePadding(dp(7));
   status.setSingleLine(false);status.setMaxLines(2);
   status.setGravity(CENTER_VERTICAL);
   status.setAutoSizeTextTypeUniformWithConfiguration(theme.pda()?12:11,theme.pda()?15:14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  }
  status.setOnCheckedChangeListener((button,on)->{prefs.edit().putBoolean("showStatus",on).apply();applyStatus();});
  appearance.addView(status,-1,settingsRowHeight());
  settingsDivider(appearance);
  settingsRow(appearance,"Change wallpaper",SETTINGS_WALLPAPER,v->PanelImage.choose(this));
  settingsDivider(appearance);
  TextView themes=settingsRow(appearance,"Themes",SETTINGS_THEMES,v->chooseTheme());
  themes.setContentDescription("Themes, current: "+theme.label);
  if(theme==LauncherTheme.DEFAULT){
   settingsDivider(appearance);
   TextView colors=settingsRow(appearance,"Color Picker",SETTINGS_COLOR_PICKER,v->WallpaperColorsPage.show(this));
   colors.setContentDescription("Color Picker");
   if(ColorPickerMath.showReset(theme,wallpaperPalette)){
    settingsDivider(appearance);
    TextView resetColor=settingsRow(appearance,"Reset Color back to default",SETTINGS_RESET_COLOR,v->resetWallpaperColor());
    resetColor.setSingleLine(false);
    resetColor.setHorizontallyScrolling(false);
    resetColor.setMaxLines(2);
    resetColor.setAutoSizeTextTypeUniformWithConfiguration(dp(10),Math.max(dp(11),dp(15)),1,android.util.TypedValue.COMPLEX_UNIT_PX);
    resetColor.setContentDescription("Reset Color back to default");
   }
  }

  LinearLayout lookup=settingsGroup("Lookup");
  settingsRow(lookup,"Lookup Apps",SETTINGS_APP,v->openLookupSettings(false));
  settingsDivider(lookup);
  settingsRow(lookup,"Lookup Websites",SETTINGS_WEB,v->openLookupSettings(true));

  settingsAccess=settingsGroup("Notifications & access");
 }
 void chooseTheme(){ThemePicker.show(this);}
 void resetWallpaperColor(){
  if(theme!=LauncherTheme.DEFAULT)return;
  if(!prefs.contains(WallpaperPalette.KEY)){
   toast("Default colors are already active");return;
  }
  // Reset just the custom palette; keep the wallpaper cache, favorites and all other preferences.
  prefs.edit().remove(WallpaperPalette.KEY).apply();
  wallpaperPalette=WallpaperPalette.off();
  toast("Default colors restored");
  recreate();
 }
 void finishSettingsDock(){
  settingsDivider(settingsAccess);
  settingsRow(settingsAccess,"Permissions and setup",SETTINGS_PERMISSIONS,v->setup.show(false));
  LinearLayout backup=settingsGroup("Backup & restore");
  boolean stacked=spacedTheme()&&ThemeSpacing.stackBackupButtons(
   getResources().getConfiguration().screenWidthDp,getResources().getConfiguration().fontScale);
  LinearLayout files=box(stacked);
  files.setPadding(dp(spacedTheme()?2:6),dp(6),dp(spacedTheme()?2:6),0);
  TextView save=settingsButton("Back up",SETTINGS_SAVE,v->chooseBackup(true));
  TextView restore=settingsButton("Restore",SETTINGS_RESTORE,v->chooseBackup(false));
  if(stacked){
   files.addView(save,-1,settingsRowHeight());
   LinearLayout.LayoutParams second=lp(-1,settingsRowHeight());second.topMargin=dp(6);files.addView(restore,second);
  }else{
   int height=spacedTheme()?settingsRowHeight():dp(48);
   files.addView(save,new LinearLayout.LayoutParams(0,height,1));
   LinearLayout.LayoutParams restoreLayout=new LinearLayout.LayoutParams(0,height,1);
   restoreLayout.leftMargin=dp(6);files.addView(restore,restoreLayout);
  }
  backup.addView(files,-1,-2);
  settingsNote(backup,"Saves favorites, names, URLs and settings. Backups include unencrypted contact numbers; keep them private.");
 }
 LinearLayout settingsGroup(String label){
  TextView heading=text(label,13,MUTED);
  if(theme.dex()&&!theme.wallpaperColors())heading.setTextColor(0xffffffff);
  heading.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  if(Build.VERSION.SDK_INT>=28)heading.setAccessibilityHeading(true);
  heading.setPadding(dp(spacedTheme()?6:4),dp(spacedTheme()?10:6),dp(spacedTheme()?4:0),dp(spacedTheme()?8:6));
  if(spacedTheme()){heading.setSingleLine(false);heading.setMaxLines(2);}
  settings.addView(heading,-1,-2);
  LinearLayout group=box(true);
  group.setBackground(surfaceDrawable(0xff2b3037,17));
  if(spacedTheme())settingsFacePadding(group,4,4,4,4,17);
  else group.setPadding(dp(3),dp(3),dp(3),dp(3));
  LinearLayout.LayoutParams item=lp(-1,-2);item.bottomMargin=dp(spacedTheme()?8:5);
  settings.addView(group,item);
  return group;
 }
 void settingsDivider(LinearLayout group){
  if(theme.neo()||theme.pda()||theme.dex()||theme.expressive()){group.addView(new Space(this),-1,dp(6));return;}
  View divider=new View(this);divider.setBackgroundColor(theme.divider(0xff3d424b));
  LinearLayout.LayoutParams line=lp(-1,dp(1));line.leftMargin=dp(spacedTheme()?44:52);line.rightMargin=dp(11);
  if(spacedTheme()){line.topMargin=dp(3);line.bottomMargin=dp(3);}
  group.addView(divider,line);
 }
 TextView settingsRow(LinearLayout group,String label,int icon,OnClickListener listener){
  TextView row=text(label,15,WHITE);
  row.setPadding(dp(10),0,dp(12),0);row.setCompoundDrawablePadding(dp(10));
  row.setCompoundDrawablesRelative(settingsIcon(icon),null,settingsIcon(-1),null);
  row.setAutoSizeTextTypeUniformWithConfiguration(12,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  bg(row,theme.expressive()?0xff393f49:0xff2b3037,12);
  if(spacedTheme()){
   settingsFacePadding(row,8,4,8,4,12);
   row.setCompoundDrawablePadding(dp(7));
   row.setSingleLine(false);row.setMaxLines(2);
   row.setAutoSizeTextTypeUniformWithConfiguration(theme.pda()?12:11,theme.pda()?16:15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  }
  row.setOnClickListener(listener);
  group.addView(row,-1,settingsRowHeight());return row;
 }
 TextView settingsButton(String label,int icon,OnClickListener listener){
  TextView button=text(label,14,SETTINGS_GREEN);
  button.setGravity(CENTER);button.setPadding(dp(6),0,dp(6),0);
  button.setCompoundDrawablePadding(dp(4));
  button.setCompoundDrawablesRelative(settingsIcon(icon),null,null,null);
  button.setAutoSizeTextTypeUniformWithConfiguration(11,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  bg(button,0xff34413b,12);
  if(spacedTheme()){
   settingsFacePadding(button,5,3,5,3,12);
   button.setSingleLine(false);button.setMaxLines(2);
  }
  button.setOnClickListener(listener);return button;
 }
 void settingsNote(LinearLayout group,String message){
  TextView note=text(message,12,MUTED);note.setSingleLine(false);note.setEllipsize(null);
  note.setPadding(dp(spacedTheme()?10:12),dp(spacedTheme()?10:6),dp(spacedTheme()?10:12),dp(spacedTheme()?10:8));
  if(spacedTheme())note.setLineSpacing(dp(2),1f);
  group.addView(note,-1,-2);
 }
 Drawable settingsIcon(int kind){
  Drawable icon=new Drawable(){
   final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
   void line(Canvas c,float x,float y,float a,float b){c.drawLine(x,y,a,b,ink);}
   @Override public void draw(Canvas c){
    Rect b=getBounds();c.save();c.translate(b.left,b.top);
    c.scale(b.width()/32f,b.height()/32f);
    ink.setStyle(Paint.Style.FILL);ink.setColor(theme.surface(SETTINGS_ICON_BG));
    if(kind!=-1)c.drawRoundRect(0,0,32,32,9,9,ink);
    ink.setColor(kind==-1?MUTED:theme.foreground(SETTINGS_GREEN));ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(kind==-1?2.8f:1.55f);
    ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeJoin(Paint.Join.ROUND);
    if(kind==-1){line(c,11,8,19,16);line(c,19,16,11,24);}
    else if(kind==SETTINGS_STATUS){
     // Phone/status strip with time, signal and battery.
     c.drawRoundRect(7,8,25,24,3,3,ink);line(c,7,14,25,14);
     line(c,10,11,14,11);line(c,17,12,17,10);line(c,19,12,19,9.5f);
     c.drawRoundRect(21,10,23.5f,12,0.5f,0.5f,ink);
    }else if(kind==SETTINGS_WALLPAPER){
     c.drawRoundRect(7,8,25,24,3,3,ink);c.drawCircle(13,13,2,ink);
     line(c,8,21,14,16);line(c,14,16,18,20);line(c,18,20,21,17);line(c,21,17,24,20);
    }else if(kind==SETTINGS_THEMES){
     // Artist palette: appearance and theme selection.
     Path palette=new Path();palette.moveTo(16,7);
     palette.cubicTo(10,7,6.5f,11,6.5f,16.5f);palette.cubicTo(6.5f,22,10.8f,25,15,25);
     palette.cubicTo(18,25,19,23,17.5f,21);palette.cubicTo(16.2f,19.1f,17.5f,17.7f,19.6f,17.7f);
     palette.lineTo(21,17.7f);palette.cubicTo(27.2f,17.5f,26,11,22,8.5f);palette.cubicTo(20.5f,7.5f,18.5f,7,16,7);palette.close();
     c.drawPath(palette,ink);ink.setStyle(Paint.Style.FILL);
     c.drawCircle(11.1f,13.7f,1.4f,ink);c.drawCircle(15.5f,10.7f,1.4f,ink);c.drawCircle(20,11.3f,1.4f,ink);c.drawCircle(10.8f,18.8f,1.4f,ink);
    }else if(kind==SETTINGS_COLOR_PICKER){
     // Eyedropper tip and diagonal bulb.
     Path stem=new Path();stem.moveTo(17.5f,11.5f);stem.lineTo(9,20);stem.lineTo(8,24);
     stem.lineTo(12,23);stem.lineTo(20.5f,14.5f);c.drawPath(stem,ink);
     c.save();c.rotate(45,21,11);c.drawRoundRect(18.5f,5.5f,23.5f,16.5f,2,2,ink);c.restore();
     line(c,15.5f,10,22,16.5f);
    }else if(kind==SETTINGS_RESET_COLOR){
     // Counterclockwise restore arrow, with a color sample in the center.
     c.drawArc(7.5f,7.5f,24.5f,24.5f,215,300,false,ink);
     line(c,7.8f,10.5f,7.8f,15);line(c,7.8f,15,12.2f,15);
     c.drawCircle(16,16,2.5f,ink);
    }else if(kind==SETTINGS_APP){
     // App tiles with search lens.
     c.drawRoundRect(7,7,13,13,1.3f,1.3f,ink);c.drawRoundRect(16,7,22,13,1.3f,1.3f,ink);
     c.drawRoundRect(7,16,13,22,1.3f,1.3f,ink);c.drawCircle(20,20,3.5f,ink);line(c,22.5f,22.5f,25,25);
    }else if(kind==SETTINGS_WEB){
     c.drawCircle(16,16,9,ink);c.drawOval(12,7,20,25,ink);line(c,7,16,25,16);line(c,9,11.5f,23,11.5f);line(c,9,20.5f,23,20.5f);
    }else if(kind==SETTINGS_GLANCE){
     // At-a-glance notification card.
     c.drawRoundRect(7,8,25,24,3,3,ink);c.drawCircle(11.5f,13,1.6f,ink);
     line(c,15.5f,12.5f,21,12.5f);line(c,10.5f,17,21.5f,17);line(c,10.5f,20.5f,18,20.5f);
    }else if(kind==SETTINGS_PERMISSIONS){
     Path shield=new Path();shield.moveTo(16,7);shield.lineTo(24,10);shield.lineTo(23,18);
     shield.quadTo(22,23,16,26);shield.quadTo(10,23,9,18);shield.lineTo(8,10);
     shield.close();c.drawPath(shield,ink);line(c,12,16,15,19);line(c,15,19,20,13);
    }else{
     // Backup/export and restore/import use opposing arrows with an archive tray.
     c.drawRoundRect(7,18,25,25,2,2,ink);line(c,10,21.5f,12,21.5f);
     line(c,16,7,16,17);
     if(kind==SETTINGS_SAVE){line(c,12,11,16,7);line(c,16,7,20,11);}
     else{line(c,12,13,16,17);line(c,16,17,20,13);}
    }
    c.restore();
   }
   @Override public void setAlpha(int a){ink.setAlpha(a);}
   @Override public void setColorFilter(ColorFilter f){ink.setColorFilter(f);}
   @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  };
  int size=dp(kind==-1?16:spacedTheme()?28:32);icon.setBounds(0,0,size,size);return icon;
 }
 static final int SAVE_BACKUP=71,OPEN_BACKUP=72;
 void chooseBackup(boolean save){
  Intent intent=new Intent(save?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
  intent.addCategory(Intent.CATEGORY_OPENABLE);
  intent.setType(save?"application/octet-stream":"*/*");
  if(save)intent.putExtra(Intent.EXTRA_TITLE,"Index-Launcher-"+java.time.LocalDate.now()+".indexbackup");
  try{startActivityForResult(intent,save?SAVE_BACKUP:OPEN_BACKUP);}
  catch(ActivityNotFoundException|SecurityException e){toast("Cannot open the file picker");}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==WallpaperEditor.Session.PICK){if(wallpaperSession!=null)wallpaperSession.picked(result,data);return;}
  if(request==WebsiteEditor.PICK_ICON){
   if(result==RESULT_OK&&data!=null&&aliasPage!=null&&aliasPage.websiteEditor!=null)
    aliasPage.websiteEditor.picked(data.getData());
   return;
  }
  if((request!=SAVE_BACKUP&&request!=OPEN_BACKUP)||result!=RESULT_OK)return;
  Uri uri=data==null?null:data.getData();
  if(uri==null||!"content".equals(uri.getScheme())){toast("Choose a file in Android’s file picker");return;}
  boolean save=request==SAVE_BACKUP;
  AlertDialog progress=busyDialog(save?"Saving backup…":"Checking backup…");
  worker.execute(()->{
   try{
    if(save){
     byte[] bytes=LauncherBackup.encode(prefs.getAll());
     try(java.io.OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
      if(out==null)throw new java.io.IOException();
      out.write(bytes);
     }
     finishFileTask(progress,()->toast("Launcher backup saved"));
    }else{
     Map<String,Object> restored;
     try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
      if(in==null)throw new java.io.IOException();
      restored=LauncherBackup.read(in);
     }
     finishFileTask(progress,true,()->confirmRestore(restored));
    }
   }catch(java.io.IOException|RuntimeException e){
    finishFileTask(progress,()->toast(save?"Could not save backup":"Cannot read this backup. Nothing changed."));
   }
  });
 }
 final Set<AlertDialog> dialogs=new HashSet<>();
 AlertDialog showDialogWindow(AlertDialog dialog){
  dialogs.add(dialog);
  dialog.setOnDismissListener(d->dialogs.remove(dialog));
  dialog.show();
  return dialog;
 }
 void dismissDialogs(){
  for(AlertDialog dialog:new ArrayList<>(dialogs))dialog.dismiss();
  dialogs.clear();
 }
 AlertDialog busyDialog(String message){
  return showDialogWindow(new AlertDialog.Builder(this).setMessage(message).setCancelable(false).create());
 }
 void finishFileTask(AlertDialog dialog,Runnable complete){
  finishFileTask(dialog,false,complete);
 }
 void finishFileTask(AlertDialog dialog,boolean checkingRestore,Runnable complete){
  runOnUiThread(()->{
   if(isFinishing()||isDestroyed())return;
   // Home cancels pending confirmation, but a confirmed write must still finish.
   boolean wasVisible=dialog.isShowing();
   dialog.dismiss();
   if(wasVisible||!checkingRestore)complete.run();
  });
 }
 void confirmRestore(Map<String,Object> restored){
  int apps=0,contacts=0,renames=0,aliases=0;
  for(String key:restored.keySet()){
   if(key.startsWith("app:"))apps++;
   if(key.startsWith("tel:"))contacts++;
   if(key.startsWith("rename:"))renames++;
   if(key.startsWith("alias:")||key.startsWith(WebsiteAlias.PREFIX))aliases++;
  }
  String summary="Favorite apps  •  "+apps+"\nFavorite contacts  •  "+contacts+"\nRenamed apps  •  "+renames+"\nSearch URLs  •  "+aliases;
  showDialogWindow(new AlertDialog.Builder(this).setTitle("Restore Index Launcher?")
   .setMessage(summary+"\n\nThis replaces your current favorites, app names, search URLs and launcher settings. Your apps, contacts and wallpaper stay unchanged.")
   .setNegativeButton("Cancel",null).setPositiveButton("Restore",(dialog,which)->restoreBackup(restored)).create());
 }
 void restoreBackup(Map<String,Object> restored){
  AlertDialog progress=busyDialog("Restoring launcher…");
  worker.execute(()->{
   Map<String,?> previous=prefs.getAll();
   boolean saved=replaceSettings(restored);
   // SharedPreferences changes memory even when the disk write fails.
   boolean reverted=saved||replaceSettings(previous);
   finishFileTask(progress,()->{
    if(saved){toast("Launcher restored");recreate();}
    else toast(reverted?"Restore failed. Previous settings kept.":"Restore failed. Check available storage.");
   });
  });
 }
 boolean replaceSettings(Map<String,?> values){
  SharedPreferences.Editor edit=prefs.edit().clear();
  for(Map.Entry<String,?> item:values.entrySet()){
   String key=item.getKey();Object value=item.getValue();
   if(key.equals("mode")||key.equals("toggleLeft"))continue;
   if(value instanceof Boolean)edit.putBoolean(key,(Boolean)value);
   else if(value instanceof Integer)edit.putInt(key,(Integer)value);
   else if(value instanceof String)edit.putString(key,(String)value);
  }
  return edit.commit();
 }
 // Two-Tone is confined to ordinary Apps/Contacts search. The Lookup
 // and favorites layouts keep their existing purple and letter controls.
 boolean twoToneSearch(){return SearchHeader.twoTone(search,aliasMode,alias!=null);}
 void updateSearchModeAvailability(){
  if(appsTab==null||contactsTab==null)return;
  boolean enabled=twoToneSearch()&&!searchPadCollapsed;
  appsTab.setEnabled(enabled);contactsTab.setEnabled(enabled);
  appsTab.setContentDescription(enabled?"Search apps":"Apps — expand keyboard to switch");
  contactsTab.setContentDescription(enabled?"Search contacts":"Contacts — expand keyboard to switch");
 }
 void dismissSearchKeyboardForScroll(){
  if(!usingSearchPad()||field==null||searchPadCollapsed)return;
  list.keepPlace=true;setKeyboardCollapsed(true,true);
 }
 void selectSearchCategory(int next){
  if(!twoToneSearch()||searchPadCollapsed||mode==next||next<0||next>1)return;
  clearSwipeChoices();mode=next;selected=null;list.keepPlace=false;
  tick();refresh();anchorBest();
 }
 void buildSearchModes(){
  searchModes=box(false);
  searchModes.setGravity(CENTER_VERTICAL);
  searchModes.setVisibility(GONE);
  appsTab=searchModeTab("Apps",0);
  contactsTab=searchModeTab("Contacts",1);
  LinearLayout.LayoutParams appLayout=new LinearLayout.LayoutParams(0,dp(48),1);
  appLayout.rightMargin=dp(6);
  searchModes.addView(appsTab,appLayout);
  LinearLayout.LayoutParams contactLayout=new LinearLayout.LayoutParams(0,dp(48),1.15f);
  contactLayout.rightMargin=dp(8);
  searchModes.addView(contactsTab,contactLayout);
  searchCount=text("",12,Color.WHITE);
  searchCount.setTextColor(WHITE);
  searchCount.setSingleLine(false);
  searchCount.setMaxLines(2);
  searchCount.setGravity(END|CENTER_VERTICAL);
  searchCount.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  searchModes.addView(searchCount,new LinearLayout.LayoutParams(0,dp(48),1.25f));
  LinearLayout.LayoutParams modesLayout=lp(-1,dp(48));
  modesLayout.bottomMargin=dp(4);
  results.addView(searchModes,modesLayout);

  // Even when the filter is empty, the tabs stay actionable and the
  // status is a separate, properly measured card immediately below them.
  searchEmpty=box(true);
  searchEmpty.setVisibility(GONE);
  searchEmpty.setGravity(CENTER);
  searchEmpty.setBackground(surfaceDrawable(0xf5111418,14));
  settingsFacePadding(searchEmpty,14,12,14,12,14);
  searchEmptyTitle=resultHeaderLine("",16,WHITE,true,true);
  searchEmptyDetail=resultHeaderLine("",13,MUTED,false,true);
  searchEmpty.addView(searchEmptyTitle,-1,-2);
  LinearLayout.LayoutParams detailLayout=lp(-1,-2);detailLayout.topMargin=dp(4);
  searchEmpty.addView(searchEmptyDetail,detailLayout);
  searchAllow=text("Allow",14,WHITE);
  searchAllow.setGravity(CENTER);searchAllow.setTypeface(Typeface.DEFAULT_BOLD);
  searchAllow.setOnClickListener(v->setup.requestContacts());
  LinearLayout.LayoutParams allowLayout=lp(-1,dp(44));allowLayout.topMargin=dp(8);
  searchEmpty.addView(searchAllow,allowLayout);
  results.addView(searchEmpty,-1,-2);
 }
 TextView searchModeTab(String label,int category){
  TextView tab=text(label,14,WHITE);
  tab.setGravity(CENTER);
  tab.setPadding(dp(4),0,dp(4),0);
  tab.setFocusable(true);
  tab.setFocusableInTouchMode(false);
  tab.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  tab.setOnClickListener(v->selectSearchCategory(category));
  return tab;
 }
 void styleSearchModeTab(TextView tab,int category,boolean active){
  int face=SearchHeader.tabFace(category,active,theme.light(),theme.surface(0xff24272e));
  int edge=SearchHeader.categoryAccent(category,face,3.1);
  int ink=active?SearchHeader.contrastText(face):SearchHeader.categoryAccent(category,face,4.5);
  GradientDrawable pill=new GradientDrawable();
  pill.setColor(face);pill.setCornerRadius(dp(20));pill.setStroke(Math.max(1,dp(active?1.6f:1f)),edge);
  tab.setBackground(new InsetDrawable(new RippleDrawable(android.content.res.ColorStateList.valueOf(
   SearchHeader.contrastText(face)==Color.BLACK?0x22000000:0x33ffffff),pill,null),0,dp(6),0,dp(6)));
  tab.setBackgroundTintList(null);
  tab.setPadding(dp(4),0,dp(4),0);
  tab.setTextColor(ink);
  tab.setTypeface(theme.mono()?Typeface.MONOSPACE:theme.pda()||theme.dex()?pocketTypeface():active?Typeface.DEFAULT_BOLD:Typeface.create("sans-serif-medium",Typeface.NORMAL));
  tab.setSelected(active);
  tab.setContentDescription(category==0?"Search apps":"Search contacts");
 }
 void updateSearchModes(SearchHeader heading,int count,boolean suggested,boolean need){
  boolean visible=twoToneSearch();
  searchModes.setVisibility(visible?VISIBLE:GONE);
  searchEmpty.setVisibility(visible&&(heading.empty||need)?VISIBLE:GONE);
  if(!visible)return;
  if(appsTab.getBackground()==null||appsTab.isSelected()!=(mode==0))
   styleSearchModeTab(appsTab,0,mode==0);
  if(contactsTab.getBackground()==null||contactsTab.isSelected()!=(mode==1))
   styleSearchModeTab(contactsTab,1,mode==1);
  updateSearchModeAvailability();
  String status=SearchHeader.status(heading,count,suggested,need);
  if(!status.contentEquals(searchCount.getText()))searchCount.setText(status);
  searchCount.setVisibility(status.isEmpty()?INVISIBLE:VISIBLE);
  if(heading.empty||need){
   searchEmptyTitle.setText(need?"Allow contacts access":heading.title);
   searchEmptyDetail.setText(need?"Grant permission to search your contacts.":heading.detail);
   searchEmptyDetail.setVisibility(heading.detail.isEmpty()?GONE:VISIBLE);
   searchAllow.setVisibility(need?VISIBLE:GONE);
   if(need){
    int face=SearchHeader.tabFace(1,true,theme.light(),ROW);
    GradientDrawable button=new GradientDrawable();
    button.setColor(face);button.setCornerRadius(dp(12));button.setStroke(Math.max(1,dp(1)),SearchHeader.categoryAccent(1,face,3.1));
    searchAllow.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),button,null));
    searchAllow.setTextColor(SearchHeader.contrastText(face));
   }
  }
 }
 // Header text wraps inside the actual measured card instead of being
 // squeezed into fixed-height rows, including large system font sizes.
 TextView resultHeaderLine(String label,int size,int color,boolean bold,boolean centered){
  TextView line=text(label,size,color);
  line.setSingleLine(false);
  line.setHorizontallyScrolling(false);
  line.setMaxLines(2);
  line.setIncludeFontPadding(true);
  line.setGravity((centered?CENTER_HORIZONTAL:START)|CENTER_VERTICAL);
  if(bold)line.setTypeface(theme.mono()?Typeface.create("monospace",Typeface.BOLD):theme.pda()||theme.dex()?pocketTypeface():Typeface.DEFAULT_BOLD);
  return line;
 }
 void renderResultHeader(String title,String detail,boolean centered,boolean allowContacts){
  header.removeAllViews();
  LinearLayout titles=box(true);
  titles.setGravity(CENTER_VERTICAL);
  if(!title.isEmpty())titles.addView(resultHeaderLine(title,17,WHITE,true,centered),-1,-2);
  if(!detail.isEmpty()){
   LinearLayout.LayoutParams detailLayout=lp(-1,-2);
   if(!title.isEmpty())detailLayout.topMargin=dp(2);
   titles.addView(resultHeaderLine(detail,13,MUTED,false,centered),detailLayout);
  }
  header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
  if(allowContacts){
   TextView allow=action("Allow",v->setup.requestContacts());
   allow.setAutoSizeTextTypeUniformWithConfiguration(10,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   LinearLayout.LayoutParams buttonLayout=lp(dp(70),dp(42));
   buttonLayout.leftMargin=dp(8);
   header.addView(allow,buttonLayout);
  }
 }
 void applyWindowInsets(WindowInsets i){
  if(Build.VERSION.SDK_INT<30)return;
  Insets fixed=i.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.mandatorySystemGestures());
  Insets visible=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime());
  int cutoutTop=i.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top;
  safeInsetLeft=Math.max(fixed.left,visible.left);safeInsetTop=Math.max(cutoutTop,visible.top);
  safeInsetRight=Math.max(fixed.right,visible.right);safeInsetBottom=Math.max(fixed.bottom,visible.bottom);
  applySafePadding();
 }
 void observeSystemIme(boolean visible){
  boolean collapsed=!visible;
  if(searchPadCollapsed==collapsed)return;
  searchPadCollapsed=collapsed;
  updateSearchModeAvailability();
 }
 void applySafePadding(){
  if(safe==null)return;
  int margin=dp(16),left=safeInsetLeft+margin,right=safeInsetRight+margin,bottom=safeInsetBottom+dp(16);
  if(safe.getPaddingLeft()!=left||safe.getPaddingRight()!=right||safe.getPaddingTop()!=safeInsetTop||safe.getPaddingBottom()!=bottom)
   safe.setPadding(left,safeInsetTop,right,bottom);
 }
 void applySearchDockWidth(){
  applySafePadding();
  if(controls==null)return;
  int regular=dp(spacedTheme()?10:8),side=regular;
  int right=side+themeShadow(22),bottom=regular+themeShadow(22);
  if(controls.getPaddingLeft()!=side||controls.getPaddingRight()!=right||controls.getPaddingTop()!=regular||controls.getPaddingBottom()!=bottom)
   controls.setPadding(side,regular,right,bottom);
 }
 void updatePanel(){
  applySearchDockWidth();
  glance.sync();
  boolean popup=settingsPage.getVisibility()==VISIBLE;
  boolean separatePage=setup.visible()||aliasPage!=null;
  // Leave the keys, bar and wallpaper at full opacity. Only the available
  // area above the shared dock changes; settings retain exclusive focus.
  for(View view:new View[]{clock,results,actions,bar,glance.panel})
   view.setImportantForAccessibility(popup?IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS:IMPORTANT_FOR_ACCESSIBILITY_AUTO);
  updateAlphabetVisibility();
  // Only actual content gets a surface. Never darken the wallpaper when
  // going home, choosing a letter, searching, or editing favorites.
  header.setBackground(header.getVisibility()==VISIBLE?surfaceDrawable(0xf5111418,14):null);
  // Reapply the insets after assigning the drawable (including shadowed themes).
  settingsFacePadding(header,14,9,14,9,14);
  safe.setBackgroundColor(separatePage&&colorsPage==null?theme.surface(0xff0a0b0d):Color.TRANSPARENT);
 }
 TextView lookupAddButton(String label,boolean website){
  TextView button=text(label,15,WHITE);
  button.setGravity(CENTER);
  button.setSingleLine(false);button.setMaxLines(2);
  button.setAutoSizeTextTypeUniformWithConfiguration(10,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  button.setPadding(dp(6),0,dp(6),0);bg(button,0xff583780,14);
  button.setOnClickListener(v->{
   if(!PanelState.canAddLookup(aliasMode,search,alias!=null,ready,letter,shown.isEmpty())||aliasPage!=null)return;
   openLookupSettings(website);
  });
  return button;
 }
 void openLookupSettings(boolean websites){
  if(aliasPage!=null)return;
  // Remember the actual entry point instead of opening Launcher Settings
  // behind a Lookup shortcut. The current letter/mode remains unchanged.
  boolean returnToLookup=settingsPage.getVisibility()!=VISIBLE;
  aliasPage=new AliasSettings(this,websites,returnToLookup);
  aliasPage.show();
 }
 boolean editLookupEntry(Entry entry){
  if(aliasPage!=null||!PanelState.canEditLookup(aliasMode,entry.type,hasAlias(entry),shown.contains(entry)))return false;
  // Keep the current Lookup letter, filter, scoped query and list position.
  list.keepPlace=true;
  getSystemService(InputMethodManager.class).hideSoftInputFromWindow(field.getWindowToken(),0);
  field.clearFocus();
  aliasPage=new AliasSettings(this,entry.website!=null,true);
  aliasPage.showEntry(entry);
  return true;
 }
 boolean usingSearchPad(){return search||alias!=null;}
 boolean usingQwerty(){return false;}
 boolean padCollapsed(){return usingSearchPad()?searchPadCollapsed:keyboardCollapsed;}
 void beginSearchPad(){
  cancelSearchGlide();clearSwipeChoices();stopKeyboardAnimation();searchPadCollapsed=true;searchSymbols=false;
  stopOpeningAnimator();
  openingGrid=keys.spec;
  openingKeys=keys.getVisibility()==VISIBLE?keys.getHeight():0;
  openingGap=openingKeys>0?((LinearLayout.LayoutParams)keys.getLayoutParams()).bottomMargin:0;
  openingResults=resultsFrame.getHeight();
  glance.close(false);
  openingClock=clock.getVisibility()==VISIBLE?clockHeight():0;
  LinearLayout.LayoutParams cp=(LinearLayout.LayoutParams)clock.getLayoutParams();
  openingClockTop=openingClock>0?cp.topMargin:0;openingClockBottom=openingClock>0?cp.bottomMargin:0;
  searchOpening=android.animation.ValueAnimator.areAnimatorsEnabled();
  searchOpeningProgress=searchOpening?0:1;
  if(searchOpening){
   // Fallback also covers floating keyboards, hardware keyboards, and
   // pre-Android 11. The actual IME animation takes over if available.
   searchOpeningAnimator=android.animation.ValueAnimator.ofFloat(0,1);
   searchOpeningAnimator.setDuration(280);
   searchOpeningAnimator.setInterpolator(new android.view.animation.PathInterpolator(.2f,.72f,.2f,1f));
   searchOpeningAnimator.addUpdateListener(a->advanceSearchOpening((Float)a.getAnimatedValue()));
   searchOpeningAnimator.addListener(new android.animation.AnimatorListenerAdapter(){
    @Override public void onAnimationEnd(android.animation.Animator a){searchOpeningAnimator=null;finishSearchOpening();}
   });
   searchOpeningAnimator.start();
  }
 }
 void stopOpeningAnimator(){
  if(searchOpeningAnimator!=null){
   searchOpeningAnimator.removeAllListeners();searchOpeningAnimator.removeAllUpdateListeners();
   searchOpeningAnimator.cancel();searchOpeningAnimator=null;
  }
 }
 void advanceSearchOpening(float progress){
  if(!searchOpening)return;
  searchOpeningProgress=Math.max(searchOpeningProgress,SearchOpeningMotion.clamp(progress));
  if(keys!=null)keys.setAlpha(1f-searchOpeningProgress*.35f);
  if(root!=null)root.requestLayout();
 }
 void finishSearchOpening(){
  stopOpeningAnimator();searchOpening=false;searchOpeningProgress=1;
  if(keys!=null)keys.setAlpha(1f);
  if(root!=null){updateAlphabetVisibility();root.requestLayout();}
  if(list!=null&&search&&!list.keepPlace)list.post(this::anchorBest);
 }
 void cancelSearchOpening(){
  stopOpeningAnimator();searchOpening=false;searchOpeningProgress=1;
  if(keys!=null)keys.setAlpha(1f);
 }
 void restoreHomePad(){
  cancelSearchOpening();cancelSearchGlide();clearSwipeChoices();stopKeyboardAnimation();searchPadCollapsed=true;searchSymbols=false;
  keyboardExpansion=keyboardCollapsed?0f:1f;
 }
 void buildSearchTools(){
  searchToolsFrame=new FrameLayout(this);
  searchToolsFrame.setClipChildren(true);
  searchToolsFrame.setVisibility(GONE);
  searchTools=box(false);searchTools.setGravity(CENTER_VERTICAL);
  symbolButton=searchTool("123","Switch to numbers and symbols",v->{
   cancelSearchGlide();clearSwipeChoices();searchSymbols=!searchSymbols;renderKeys(new int[GridSpec.COUNT]);root.requestLayout();
  });
  searchTool("Space","Space",v->insertSearchText(" "));
  searchTool("Enter","Submit search",v->submitSearch());
  searchToolsFrame.addView(searchTools,new FrameLayout.LayoutParams(-1,dp(40),BOTTOM));
  controls.addView(searchToolsFrame,lp(-1,0));
 }
 TextView searchTool(String label,String description,OnClickListener click){
  TextView item=text(label,14,WHITE);item.setGravity(CENTER);
  item.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  bg(item,0xff383c43,8);item.setContentDescription(description);
  item.setOnClickListener(v->{if(usingSearchPad()&&!padCollapsed()&&keyboardAnimation==null){tick();click.onClick(v);}});
  LinearLayout.LayoutParams size=new LinearLayout.LayoutParams(0,-1,label.equals("Space")?1.65f:1f);
  if(searchTools.getChildCount()>0)size.leftMargin=dp(4);
  searchTools.addView(item,size);return item;
 }
 void typeSearchKey(int key,boolean uppercase){
  if(!usingSearchPad()||padCollapsed()||keyboardAnimation!=null)return;
  tick();insertSearchText(SearchPad.input(key,searchSymbols,uppercase));
 }
 void insertSearchText(String value){
  if(!usingSearchPad()||value.isEmpty())return;
  Editable text=field.getText();int start=field.getSelectionStart(),end=field.getSelectionEnd();
  if(start<0||end<0)start=end=text.length();
  int from=Math.min(start,end),to=Math.max(start,end);
  text.replace(from,to,value);field.setSelection(Math.min(from+value.length(),text.length()));
 }
 void deleteSearchCharacter(){
  if(!usingSearchPad())return;
  Editable text=field.getText();int start=field.getSelectionStart(),end=field.getSelectionEnd();
  if(start<0||end<0)start=end=text.length();
  int from=Math.min(start,end),to=Math.max(start,end);
  if(from==to)from=SearchPad.backspaceStart(text,from);
  if(from<to){text.delete(from,to);field.setSelection(Math.min(from,text.length()));}
 }
 void updateAlphabetVisibility(){
  boolean collapsed=padCollapsed();
  boolean systemSearch=usingSearchPad();
  alphabetButton.setVisibility(systemSearch?GONE:VISIBLE);
  alphabetButton.invalidate();
  alphabetButton.setLongClickable(!collapsed&&!edit&&!systemSearch);
  alphabetButton.setContentDescription(collapsed?"Expand alphabet keyboard":edit?"Collapse alphabet keyboard":"Collapse alphabet keyboard. Hold to assign apps to letters");
  boolean visible=systemSearch?searchOpening&&openingKeys>0:(keyboardExpansion>0f||keyboardAnimation!=null);
  keys.setVisibility(visible?VISIBLE:GONE);
  boolean interactive=!systemSearch&&!collapsed&&keyboardAnimation==null&&settingsPage.getVisibility()!=VISIBLE;
  keys.setImportantForAccessibility(interactive?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  for(int i=0;i<keys.getChildCount();i++)keys.getChildAt(i).setEnabled(interactive);
  if(searchToolsFrame!=null){
   searchToolsFrame.setVisibility(GONE);
   searchToolsFrame.setImportantForAccessibility(interactive&&usingSearchPad()?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
   for(int i=0;i<searchTools.getChildCount();i++)searchTools.getChildAt(i).setEnabled(interactive);
  }
  updateSearchModeAvailability();
 }
 void stopKeyboardAnimation(){
  if(keyboardAnimation==null)return;
  keyboardAnimation.removeAllListeners();keyboardAnimation.cancel();keyboardAnimation=null;
 }
 void setKeyboardCollapsed(boolean collapsed,boolean animate){
  if(usingSearchPad()){
   if(collapsed)hideSystemSearchKeyboard();else focusSearch();
   return;
  }
  cancelSearchGlide();if(collapsed)clearSwipeChoices();stopKeyboardAnimation();pull.reset();
  keyboardCollapsed=collapsed;prefs.edit().putBoolean("keyboardCollapsed",collapsed).apply();
  float target=collapsed?0f:1f;
  if(!animate||keyboardExpansion==target){
   keyboardExpansion=target;updateAlphabetVisibility();root.requestLayout();return;
  }
  keyboardAnimation=android.animation.ValueAnimator.ofFloat(keyboardExpansion,target);
  keyboardAnimation.setDuration(collapsed?145:175);
  keyboardAnimation.setInterpolator(new android.view.animation.PathInterpolator(.2f,.8f,.2f,1f));
  keyboardAnimation.addUpdateListener(a->{keyboardExpansion=(Float)a.getAnimatedValue();alphabetButton.invalidate();root.requestLayout();});
  keyboardAnimation.addListener(new android.animation.AnimatorListenerAdapter(){
   @Override public void onAnimationEnd(android.animation.Animator a){
    keyboardExpansion=target;keyboardAnimation=null;updateAlphabetVisibility();root.requestLayout();
   }
  });
  updateAlphabetVisibility();keyboardAnimation.start();
 }
 void stopSettingsAnimation(){
  if(settingsAnimation==null)return;
  settingsAnimation.removeAllListeners();
  settingsAnimation.cancel();settingsAnimation=null;
 }
 // Used by the full-screen Lookup and setup pages, and by Home navigation.
 // Returning from them restores the same expanded dock without a new animation.
 void setSettingsVisible(boolean visible){
  stopSettingsAnimation();
  settingsClosing=false;settingsExpansion=visible?1f:0f;
  settingsPage.setVisibility(visible?VISIBLE:GONE);
  root.requestLayout();
 }
 void animateSettings(boolean expand){
  stopSettingsAnimation();
  settingsClosing=!expand;
  if(expand)settingsPage.setVisibility(VISIBLE);
  settingsAnimation=android.animation.ValueAnimator.ofFloat(settingsExpansion,expand?1f:0f);
  settingsAnimation.setDuration(expand?280:220);
  settingsAnimation.setInterpolator(new android.view.animation.PathInterpolator(.2f,.8f,.2f,1f));
  settingsAnimation.addUpdateListener(a->{
   settingsExpansion=(Float)a.getAnimatedValue();
   root.requestLayout();
  });
  settingsAnimation.addListener(new android.animation.AnimatorListenerAdapter(){
   @Override public void onAnimationEnd(android.animation.Animator a){
    settingsAnimation=null;
    if(!expand){
     setSettingsVisible(false);
     updatePanel();safe.requestApplyInsets();
    }
   }
  });
  settingsAnimation.start();
 }
 void openSettings(){
  if(settingsPage.getVisibility()==VISIBLE||setup.visible()||aliasPage!=null||search||alias!=null||edit)return;
  pull.reset();
  settingsScroll.scrollTo(0,0);
  animateSettings(true);
  updatePanel();
  settingsScroll.requestFocus();
 }
 void closeSettings(){
  if(aliasPage!=null)aliasPage.close();
  if(settingsPage.getVisibility()!=VISIBLE||settingsClosing)return;
  animateSettings(false);
 }
 void applyStatus(){
  boolean on=prefs.getBoolean("showStatus",true);
  if(Build.VERSION.SDK_INT>=30){
   WindowInsetsController ctl=getWindow().getInsetsController();
   if(ctl==null)return;
   if(on)ctl.show(WindowInsets.Type.statusBars());
   else ctl.hide(WindowInsets.Type.statusBars());
  }else{
   View decor=getWindow().getDecorView();
   int flags=decor.getSystemUiVisibility();
   decor.setSystemUiVisibility(on?flags&~SYSTEM_UI_FLAG_FULLSCREEN:flags|SYSTEM_UI_FLAG_FULLSCREEN);
  }
  safe.requestApplyInsets();
 }
 public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus&&setup!=null){applyStatus();setup.refresh();glance.focusReturned();}}
 boolean resizeHeight(View view,int height){
  if(view.getLayoutParams().height==height)return false;
  view.getLayoutParams().height=height;view.forceLayout();return true;
 }
 class Pad extends ViewGroup {
  GridSpec spec;
  int visibleHeight=-1;
  boolean updateGeometry(GridSpec next,int visible){
   boolean changed=spec==null||!spec.sameGeometry(next)||visibleHeight!=visible;
   spec=next;visibleHeight=visible;
   if(changed)forceLayout();
   return changed;
  }
  Pad(){super(Home.this);setClipChildren(true);setClipToPadding(true);}
  protected void onMeasure(int ws,int hs){

   for(int i=0;i<getChildCount();i++){
    TextView key=(TextView)getChildAt(i);
    if(key.getVisibility()==GONE||!spec.visible(i))continue;
    float font;
    if(spec.largeKeys){
     int border=spacedTheme()?themeBorder():0,shadow=spacedTheme()?themeShadow(8):0;
     float faceWidth=Math.max(1,spec.width(i)-shadow-2*border),faceHeight=Math.max(1,spec.keyHeight-shadow-2*border);
     font=Math.max(1,Math.min(dp(22),Math.min(faceWidth*.68f,faceHeight*.52f)));
    }else font=spacedTheme()?ThemeSpacing.keyFont(spec.width(i),spec.keyHeight,themeBorder(),themeShadow(8),dp(19)):
     Math.min(dp(19),Math.min(spec.width(i)*.54f,spec.keyHeight*.58f));
    if(spacedTheme()){
     int border=themeBorder(),shadow=themeShadow(8);
     key.setIncludeFontPadding(false);
     if(key.getPaddingLeft()!=border||key.getPaddingRight()!=border+shadow||key.getPaddingTop()!=border||key.getPaddingBottom()!=border+shadow)
      key.setPadding(border,border,border+shadow,border+shadow);
    }
    if(key.getTextSize()!=font)key.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,font);
    key.measure(MeasureSpec.makeMeasureSpec(spec.width(i),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(spec.keyHeight,MeasureSpec.EXACTLY));
   }
   setMeasuredDimension(MeasureSpec.getSize(ws),visibleHeight);
  }
  @Override protected void dispatchDraw(Canvas canvas){
   super.dispatchDraw(canvas);
   if(searchGlide.active()&&searchGlide.gliding()&&!searchSymbols){
    swipeInk.setStyle(Paint.Style.STROKE);swipeInk.setStrokeCap(Paint.Cap.ROUND);
    swipeInk.setStrokeJoin(Paint.Join.ROUND);swipeInk.setStrokeWidth(dp(5));
    swipeInk.setColor((accent&0x00ffffff)|0x99000000);
    canvas.drawPath(swipeTrail,swipeInk);
   }
  }
  protected void onLayout(boolean changed,int l,int t,int r,int b){
   for(int i=0;i<buttons.length;i++){
    if(getChildAt(i).getVisibility()==GONE||!spec.visible(i))continue;
    int x=spec.x(i),y=spec.y(i);
    getChildAt(i).layout(x,y,x+spec.width(i),y+spec.keyHeight);
   }
  }
 }
 class Key extends TextView {
  int pos,dots,lastKeyAccent;boolean keyRendered;Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  String overviewId;
  Drawable overviewIcon;
  Key(int i){super(Home.this);pos=i;}
  void bindOverview(Entry app){
   String id=app==null?null:app.id;
   if(Objects.equals(overviewId,id))return;
   overviewId=id;
   setOverviewIcon(id==null?null:icons.get(id));
   if(app!=null&&overviewIcon==null)requestIcon(app);
  }
  void setOverviewIcon(Drawable icon){
   Drawable.ConstantState state=icon==null?null:icon.getConstantState();
   overviewIcon=state==null?icon:state.newDrawable(getResources());
   invalidate();
  }
  void drawOverview(Canvas c,int size,int shadow,int border){
   int x=(getWidth()-shadow-size)/2,y=(getHeight()-shadow-size)/2;
   int edge=Math.round(size*.81f);
   // Keep the app mark clear of the lower-right letter badge.
   int left=x+Math.round(size*.04f),top=y+Math.round(size*.04f);
   overviewIcon.setBounds(left,top,left+edge,top+edge);
   overviewIcon.draw(c);
   float radius=size*.225f;
   float cx=getWidth()-shadow-border-radius-size*.035f;
   float cy=getHeight()-shadow-border-radius-size*.035f;
   p.setStyle(Paint.Style.FILL);
   p.setColor(0xff15181e);
   c.drawCircle(cx,cy,radius,p);
   p.setColor(Color.WHITE);p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(size*.32f);
   c.drawText(getText(),0,getText().length(),cx,cy-(p.ascent()+p.descent())/2f,p);
  }
  protected void onDraw(Canvas c){
   if(searchGlideHighlight==pos){
    float inset=dp(2),right=getWidth()-themeShadow(8)-inset,bottom=getHeight()-themeShadow(8)-inset;
    p.setStyle(Paint.Style.FILL);p.setColor((accent&0x00ffffff)|0x44000000);
    c.drawRoundRect(inset,inset,right,bottom,dp(6),dp(6),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));p.setColor(accent);
    c.drawRoundRect(inset,inset,right,bottom,dp(6),dp(6),p);p.setStyle(Paint.Style.FILL);
   }
   if(assigning&&overviewIcon!=null){
    int shadow=themeShadow(8),border=themeBorder();
    int size=ThemeSpacing.shortcutSize(getWidth(),getHeight(),border,shadow);
    if(size>0){drawOverview(c,size,shadow,border);return;}
   }
   super.onDraw(c);
   if(dots==0)return;
   float x=getWidth()/2f,h=getHeight(),r=Math.min(getWidth(),h)*.052f;
   float top=h*PanelState.dotY(PanelState.APP_DOT),bottom=h*PanelState.dotY(PanelState.CONTACT_DOT);
   if(spacedTheme()){
    int shadow=themeShadow(8),border=themeBorder();
    x=ThemeSpacing.face(getWidth(),shadow)/2f;
    r=ThemeSpacing.dotRadius(getWidth(),getHeight(),border,shadow);
    top=ThemeSpacing.dotY(getHeight(),shadow,border,r*1.18f,true);
    bottom=ThemeSpacing.dotY(getHeight(),shadow,border,r*1.18f,false);
   }
   if(r<=0)return;
   if((dots&PanelState.ALIAS_DOT)!=0)drawDot(c,x,bottom,r*1.18f,PURPLE);
   if((dots&PanelState.APP_DOT)!=0)drawDot(c,x,top,r,0xff91edba);
   if((dots&PanelState.CONTACT_DOT)!=0)drawDot(c,x,bottom,r,0xff72deff);
  }
  void drawDot(Canvas c,float x,float y,float r,int color){
   if((pos==letter&&!theme.light()&&!theme.glass()&&!theme.wallpaperColors())||(theme.glass()&&pos!=letter)){
    p.setColor(0xff172229);c.drawCircle(x,y,r*(theme.glass()?1.40f:1.5f),p);
   }
   if(theme.exactPicker()&&pos!=letter){
    p.setColor(theme.colorPickerEdge(theme.surface(0xff383c43)));c.drawCircle(x,y,r*1.45f,p);
   }
   p.setColor(theme.dotColor(color,pos==letter));c.drawCircle(x,y,r,p);
  }
 }
 boolean allowed(){return checkSelfPermission(android.Manifest.permission.READ_CONTACTS)==0;}
 public void onRequestPermissionsResult(int r,String[] p,int[] g){
  super.onRequestPermissionsResult(r,p,g);
  if(r==1){setup.contactsResult(g);load();}
 }
 @Override protected void onSaveInstanceState(Bundle out){
  super.onSaveInstanceState(out);
  out.putBoolean("setupVisible",setup.visible());
 }
 void clockShortcut(Intent primary,Intent fallback){
  try{startActivity(primary);}
  catch(ActivityNotFoundException|SecurityException unavailable){launch(fallback);}
 }
 void addClockDivider(LinearLayout row){
  View line=new View(this);
  line.setBackgroundColor(theme.device()?theme.borderColor():theme.light()?0xff777777:0xbbffffff);
  LinearLayout.LayoutParams params=lp(dp(1),dp(22));
  params.leftMargin=params.rightMargin=dp(spacedTheme()?4:6);
  row.addView(line,params);
 }
 void addClockItem(TextView v,int maxSize,int weight){
  v.setSingleLine(true);
  // Keep auto-sizing constrained to each column, including the battery drawable.
  v.setHorizontallyScrolling(false);
  v.setEllipsize(TextUtils.TruncateAt.END);v.setIncludeFontPadding(false);
  v.setGravity(CENTER);v.setTextColor(theme.foreground(Color.WHITE));
  v.setAutoSizeTextTypeUniformWithConfiguration(10,maxSize,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  clockRow.addView(v,new LinearLayout.LayoutParams(0,-1,weight));
 }
 TextView battery;
 final BatteryIcon batteryIcon=new BatteryIcon();
 class BatteryIcon extends Drawable {
  final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
  int level=-1;
  boolean charging,full;
  final Path bolt=new Path();
  BatteryIcon(){
   pen.setStrokeCap(Paint.Cap.ROUND);
   bolt.moveTo(12.2f,2);bolt.lineTo(6.5f,9);bolt.lineTo(10,9);
   bolt.lineTo(8.7f,14);bolt.lineTo(14.5f,7);bolt.lineTo(11,7);bolt.close();
  }
  public void draw(Canvas canvas){
   canvas.save();
   canvas.translate(getBounds().left,getBounds().top);
   canvas.scale(getBounds().width()/23f,getBounds().height()/16f);
   pen.setColor(theme.foreground(charging?0xff92f5be:Color.WHITE));
   pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.35f);
   canvas.drawRoundRect(1,2.3f,20,13.7f,2.6f,2.6f,pen);
   canvas.drawLine(22,6.5f,22,9.5f,pen);
   pen.setStyle(Paint.Style.FILL);
   if(charging)canvas.drawPath(bolt,pen);
   else if(level>0)canvas.drawRoundRect(3,4.3f,3+Math.max(1,15*level/100f),11.7f,1,1,pen);
   canvas.restore();
  }
  public void setAlpha(int a){pen.setAlpha(a);}
  public void setColorFilter(ColorFilter f){pen.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 final BroadcastReceiver charge=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){
   if(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED.equals(i.getAction())){glance.updateInfo();return;}
   int n=BatteryLevel.percent(i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),i.getIntExtra(BatteryManager.EXTRA_SCALE,-1));
   boolean plugged=BatteryLevel.isPlugged(i.getIntExtra(BatteryManager.EXTRA_PLUGGED,0));
   int status=i.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
   batteryIcon.level=n;
   batteryIcon.full=status==BatteryManager.BATTERY_STATUS_FULL||n==100;
   batteryIcon.charging=plugged&&!batteryIcon.full&&status==BatteryManager.BATTERY_STATUS_CHARGING;
   if(glance!=null)glance.updateInfo();
   batteryIcon.invalidateSelf();
   battery.setText(n<0?"—":n+"%");
   String level=n<0?"Battery unavailable":"Battery "+n+" percent";
   battery.setContentDescription(batteryIcon.charging?level+", charging":plugged?level+", plugged in":level);
  }
 };
 // Also refresh if an install finishes while the launcher stays in front.
 final BroadcastReceiver installed=new BroadcastReceiver(){
  public void onReceive(Context context,Intent i){
   if(Intent.ACTION_PACKAGE_ADDED.equals(i.getAction()))load();
  }
 };
 protected void onStart(){
  super.onStart();
  IntentFilter info=new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
  info.addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED);
  registerReceiver(charge,info);
  IntentFilter packages=new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
  packages.addDataScheme("package");
  registerReceiver(installed,packages);
 }
 protected void onPause(){glance.pause();cancelSearchGlide();pull.reset();super.onPause();}
 protected void onStop(){unregisterReceiver(installed);unregisterReceiver(charge);super.onStop();}
 void loadSwipeEnglish(){
  if(englishSwipe!=null||englishSwipeLoading||artwork.isShutdown())return;
  englishSwipeLoading=true;
  artwork.execute(()->{
   try{
    int id=getResources().getIdentifier("swipe_english","raw",getPackageName());
    SwipePredictor.Dictionary dictionary=new SwipePredictor.Dictionary();
    try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(getResources().openRawResource(id),java.nio.charset.StandardCharsets.US_ASCII))){
     String line;while((line=reader.readLine())!=null){
      if(Thread.currentThread().isInterrupted())return;
      dictionary.addPlain(line);
     }
    }
    englishSwipe=dictionary;
   }catch(java.io.IOException|RuntimeException ignored){}
   finally{runOnUiThread(()->englishSwipeLoading=false);}
  });
 }
 protected void onResume(){super.onResume();setup.refresh();glance.resume();load();if(wallpaperPalette.mode==WallpaperPalette.AUTOMATIC)wallpaperPaletteChanged();}
 protected void onNewIntent(Intent i){
  super.onNewIntent(i);
  if(!i.hasCategory(Intent.CATEGORY_HOME)&&!Intent.ACTION_MAIN.equals(i.getAction()))return;
  // Home always leaves the whole interaction. Back still unwinds one level.
  if(colorsPage!=null)colorsPage.close(false);
  if(wallpaperSession!=null){if(wallpaperSession.isApplying())return;wallpaperSession.close(false);}
  glance.close(false);pull.reset();dismissDialogs();setup.close();
  if(aliasPage!=null)aliasPage.close();
  setSettingsVisible(false);
  if(googlePanel!=null)googlePanel.close(false);
  returnHome(new PanelState.Choice(-1,0));
 }
 protected void onDestroy(){if(googlePanel!=null)googlePanel.dispose();if(colorsPage!=null){colorsPage.destroy();colorsPage=null;}if(Build.VERSION.SDK_INT>=27&&glassWallpaperListener!=null){try{android.app.WallpaperManager.getInstance(this).removeOnColorsChangedListener(glassWallpaperListener);}catch(RuntimeException ignored){}}if(wallpaperSession!=null){wallpaperSession.destroy();wallpaperSession=null;}if(root!=null)root.removeCallbacks(resultsLayout);cancelSearchOpening();stopKeyboardAnimation();stopSettingsAnimation();dismissDialogs();worker.shutdownNow();artwork.shutdownNow();sites.shutdownNow();super.onDestroy();}
 void load(){
  int token=++generation,revision=favoriteRevision;
  worker.execute(()->{
   ArrayList<Entry> next=new ArrayList<>();Set<String> ids=new HashSet<>();PackageManager pm=getPackageManager();
   // Include Index exactly once, even on devices that omit the current Home activity.
   ComponentName self=getComponentName();
   ids.add(self.flattenToString());
   next.add(new Entry(getApplicationInfo().loadLabel(pm).toString(),"",self));
   for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
    ActivityInfo a=r.activityInfo;
    ComponentName cn=new ComponentName(a.packageName,a.name);
    if(ids.add(cn.flattenToString()))next.add(new Entry(r.loadLabel(pm).toString(),"",cn));
   }
   if(allowed())try(Cursor c=getContentResolver().query(Phone.CONTENT_URI,new String[]{Phone.DISPLAY_NAME,Phone.NUMBER,Phone.PHOTO_THUMBNAIL_URI,Phone.PHOTO_ID,Phone.NORMALIZED_NUMBER,Phone.CONTACT_ID,Phone.LOOKUP_KEY},null,null,null)){
    Map<String,Entry> contacts=new HashMap<>();
    while(c!=null&&c.moveToNext()){
     String n=c.getString(0),p=c.getString(1);if(TextUtils.isEmpty(p))continue;
     String key="tel:"+SearchOrder.numberKey(p,c.getString(4));
     Entry contact=contacts.get(key);
     if(contact==null){
      contact=new Entry(TextUtils.isEmpty(n)?p:n,p,null);
      contact.id=key;
      contact.formatted=contact.phoneDigits.length()==10&&p.equals(contact.phoneDigits)?
        p.substring(0,3)+"-"+p.substring(3,6)+"-"+p.substring(6):p;
      long contactId=c.getLong(5);
      contact.contactUri=Contacts.getLookupUri(contactId,c.getString(6));
      if(contact.contactUri==null)contact.contactUri=ContentUris.withAppendedId(Contacts.CONTENT_URI,contactId);
      contacts.put(key,contact);next.add(contact);
     }
     contact.rememberKey("tel:"+p);
     if(TextUtils.isEmpty(contact.thumbnail)){
      contact.thumbnail=c.getString(2);
      contact.photoId=c.getLong(3);
     }
    }
    // Also recognize favorites from a backup whose original formatting is gone.
    for(String old:prefs.getAll().keySet())if(old.startsWith("tel:")){
     Entry contact=contacts.get("tel:"+SearchOrder.numberKey(old.substring(4),null));
     if(contact!=null)contact.rememberKey(old);
    }
   }catch(RuntimeException e){runOnUiThread(()->toast("Contacts could not be loaded"));}
   for(Map.Entry<String,?> item:prefs.getAll().entrySet()){
    if(!item.getKey().startsWith(WebsiteAlias.PREFIX)||!(item.getValue() instanceof String))continue;
    WebsiteAlias website=WebsiteAlias.decode((String)item.getValue());
    if(website!=null){
     Entry entry=new Entry(item.getKey(),website);
     entry.websiteIcon=WebsiteLookup.bitmap(website.icon);
     next.add(entry);
    }
   }
   for(Entry item:next)if(item.website==null)item.favorite=item.storedFavorite();
   Collections.sort(next,(a,b)->a.norm.compareTo(b.norm));
   // Index each category once, on the catalogue worker, rather than
   // scanning all installed apps while filtering a large contact list.
   ArrayList<Entry> apps=new ArrayList<>(),contactsOnly=new ArrayList<>();
   for(Entry entry:next){if(entry.type==0)apps.add(entry);else if(entry.type==1)contactsOnly.add(entry);}
   runOnUiThread(()->{if(token==generation&&!isDestroyed()){if(revision!=favoriteRevision){load();return;}all=next;catalogSource=next;appCatalog=apps;contactCatalog=contactsOnly;ready=true;refresh();anchorBest();if(aliasPage!=null)aliasPage.appsChanged();}});
  });
 }
 void returnHome(PanelState.Choice target){
  boolean typing=search||alias!=null;
  if(assigning){results.animate().cancel();results.setTranslationY(0);}
  aliasMode=false;alias=null;assigning=edit=search=false;
  if(typing){
   restoreHomePad();
   ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(field.getWindowToken(),0);
   field.setText("");field.clearFocus();
  }
  showChoice(target);
 }
 class SearchField extends EditText {
  float x,y;
  int cursor;
  boolean moved,selecting,keyboardAtDown;
  SearchField(){super(Home.this);setShowSoftInputOnFocus(true);setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);}
  @Override public boolean performLongClick(){
   selecting=true;pull.reset();return super.performLongClick();
  }
  @Override public boolean onTouchEvent(MotionEvent event){
   int action=event.getActionMasked();
   if(action==MotionEvent.ACTION_DOWN){
    x=event.getX();y=event.getY();moved=false;selecting=hasSelection();
    keyboardAtDown=!searchPadCollapsed;cursor=getSelectionStart();
   }else if(event.getPointerCount()!=1||action==MotionEvent.ACTION_CANCEL||
     Math.hypot(event.getX()-x,event.getY()-y)>ViewConfiguration.get(Home.this).getScaledTouchSlop())moved=true;
   if(selecting)pull.reset();
   boolean result=super.onTouchEvent(event);
   if(action==MotionEvent.ACTION_UP){
    long elapsed=event.getEventTime()-event.getDownTime();
    int timeout=ViewConfiguration.getLongPressTimeout();
    if(PanelState.reopenOnTap(usingSearchPad(),keyboardAtDown,moved,elapsed,timeout)){
     Home.this.focusSearch();
    }else if(PanelState.switchOnTap(search&&!aliasMode,alias!=null,keyboardAtDown,!searchPadCollapsed,moved,selecting||hasSelection(),elapsed,timeout)){
     if(cursor>=0&&cursor<=length())setSelection(cursor);
     selectSearchCategory(GridSpec.nextMode(mode));
    }
   }
   return result;
  }
 }
 void anchorBest(){
  if(search&&!list.keepPlace&&!display.isEmpty())list.setSelection(display.size()-1);
 }
 void updateSearchActions(){
  boolean active=field.length()>0;
  clear.setVisibility(active?VISIBLE:GONE);
  if(aliasButton!=null&&search&&alias==null){
   aliasButton.setEnabled(!field.getText().toString().trim().isEmpty());
   aliasButton.setAlpha(aliasButton.isEnabled()?1f:.55f);
   aliasButton.setContentDescription(isWebQuery(field.getText().toString().trim())?"Web: open website":"Web: search the web");
  }
 }
 // Keep a 48dp touch target around the compact pill.
 // One tap target for both the A–Z label and the rotating triangle.
 final class AlphabetButton extends View {
  private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path triangle=new Path();
  private static final String LABEL="A–Z";
  AlphabetButton(){
   super(Home.this);
   setFocusable(true);
   setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(
    theme.light()?0x22000000:0x33ffffff),null,shape(Color.WHITE,24)));
   setOnClickListener(v->{
    if(usingSearchPad())return;
    tick();setKeyboardCollapsed(!keyboardCollapsed,true);
   });
   setOnLongClickListener(v->beginAssignment());
   ink.setTypeface(theme.mono()?Typeface.MONOSPACE:Typeface.DEFAULT_BOLD);
   ink.setTextSize(Math.min(dp(18),android.util.TypedValue.applyDimension(
    android.util.TypedValue.COMPLEX_UNIT_SP,16,getResources().getDisplayMetrics())));
   float half=dp(5);
   triangle.moveTo(-half,half*.7f);triangle.lineTo(half,half*.7f);
   triangle.lineTo(0,-half*.7f);triangle.close();
  }
  @Override public CharSequence getAccessibilityClassName(){return Button.class.getName();}
  @Override protected void onDraw(Canvas c){
   super.onDraw(c);
   float center=getHeight()/2f;
   float size=ink.measureText(LABEL);
   float left=(getWidth()-size-dp(15))/2f;
   ink.setColor(accent);
   c.drawText(LABEL,left,center-(ink.ascent()+ink.descent())/2f,ink);
   c.save();
   c.translate(left+size+dp(10),center);
   c.rotate(180f*keyboardExpansion);
   c.drawPath(triangle,ink);
   c.restore();
   ink.setColor(theme.divider(0xffd7dbe2));
   ink.setAlpha(180);
   c.drawRect(getWidth()-Math.max(1,dp(1)),center-dp(10),getWidth(),center+dp(10),ink);
  }
 }
 static final int LOOKUP_WIDTH=88;
 class LookupButton extends View {
  String label="Lookup";
  boolean editLabel,webLabel;
  final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
  final Rect bounds=new Rect();
  float left,baseline,iconCenter;
  LookupButton(){
   super(Home.this);
   setFocusable(true);
   ink.setTypeface(theme.mono()?Typeface.MONOSPACE:(theme.pda()||theme.dex())?pocketTypeface():Typeface.create(theme.neo()?"sans-serif-black":"sans-serif-medium",Typeface.NORMAL));
   showMode(false);
  }
  void showMode(boolean active){showMode(active,"Lookup");}
  void showEditMode(){showMode(false,"Edit Mode");}
  void showWebMode(){showMode(false,"Web");}
  void showMode(boolean active,String nextLabel){
   if(getBackground()!=null&&isSelected()==active&&label.equals(nextLabel))return;
   label=nextLabel;editLabel=label.equals("Edit Mode");webLabel=label.equals("Web");
   setSelected(active);
   ink.setColor(active&&theme.wallpaperColors()?theme.selectedText():active?((theme.pda()||theme.dex()||theme.expressive()||theme.device())?theme.selectedText():theme.ink()?Color.WHITE:theme.neo()?Color.BLACK:0xff251534):theme.foreground(Color.WHITE));
   Drawable fill=surfaceDrawable(active&&theme.wallpaperColors()?theme.selectedKey(theme.foreground(PURPLE)):active?((theme.pda()||theme.dex()||theme.expressive()||theme.device())?theme.selectedKey(accent):theme.ink()?0xff202020:theme.neo()?0xffd9b9ff:PURPLE):0xff24272e,18);
   Drawable ripple=new RippleDrawable(android.content.res.ColorStateList.valueOf(active||theme.light()?0x33000000:0x44ffffff),fill,null);
   setBackground(new InsetDrawable(ripple,dp(4),dp(7),dp(4),dp(7)));
   setContentDescription(webLabel?"Web":editLabel?"Edit Mode: choose favorites for this letter":active?"Exit Lookup":"Lookup apps and websites");
   if(getWidth()>0&&getHeight()>0)measureInk(getWidth(),getHeight());
   invalidate();
  }
  protected void onSizeChanged(int w,int h,int oldWidth,int oldHeight){
   super.onSizeChanged(w,h,oldWidth,oldHeight);measureInk(w,h);
  }
  void measureInk(int w,int h){
   // Fit the complete word using the actual font, including bold accessibility fonts.
   int available=Math.max(1,w-2*dp(11)-dp(13)-dp(5)-(spacedTheme()?themeShadow(18):0));
   float preferred=android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,13,getResources().getDisplayMetrics());
   ink.setTextSize(Math.min(preferred,dp(15)));
   while(ink.getTextSize()>1){
    ink.getTextBounds(label,0,label.length(),bounds);
    if(Math.max(ink.measureText(label),bounds.width())<=available)break;
    ink.setTextSize(ink.getTextSize()-1);
   }
   left=(w-dp(13)-dp(5)-bounds.width()-(spacedTheme()?themeShadow(18):0))/2f;
   iconCenter=(h-(spacedTheme()?themeShadow(18):0))/2f;
   baseline=iconCenter-(ink.ascent()+ink.descent())/2f;
  }
  protected void onDraw(Canvas c){
   float unit=dp(13)/8f,top=iconCenter-dp(13)/2f;
   if(webLabel){
    float cx=left+4*unit,cy=top+4*unit,radius=3.65f*unit;
    ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(dp(1.1f));
    c.drawCircle(cx,cy,radius,ink);c.drawOval(cx-radius*.48f,cy-radius,cx+radius*.48f,cy+radius,ink);
    c.drawLine(cx-radius,cy,cx+radius,cy,ink);ink.setStyle(Paint.Style.FILL);
   }else if(editLabel){
    // Pencil outline accompanies Edit Mode, distinct from the Lookup grid.
    ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(dp(1.25f));ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeJoin(Paint.Join.ROUND);
    Path pencil=new Path();
    pencil.moveTo(left+unit,top+7*unit);
    pencil.lineTo(left+1.5f*unit,top+4.5f*unit);
    pencil.lineTo(left+5.5f*unit,top+.5f*unit);
    pencil.lineTo(left+7.5f*unit,top+2.5f*unit);
    pencil.lineTo(left+3.5f*unit,top+6.5f*unit);
    pencil.close();c.drawPath(pencil,ink);
    c.drawLine(left+4.5f*unit,top+1.5f*unit,left+6.5f*unit,top+3.5f*unit,ink);
    ink.setStyle(Paint.Style.FILL);
   }else for(int x=0;x<2;x++)for(int y=0;y<2;y++){
    float l=left+x*5*unit,t=top+y*5*unit;
    c.drawRoundRect(l,t,l+3*unit,t+3*unit,unit*.8f,unit*.8f,ink);
   }
   c.drawText(label,left+dp(13)+dp(5)-bounds.left,baseline,ink);
  }
 }
 Intent aliasIntent(Entry app,String url){
  return new Intent(Intent.ACTION_VIEW,Uri.parse(url))
   .addCategory(Intent.CATEGORY_BROWSABLE).setPackage(app.app.getPackageName());
 }
 void submitAlias(){
  String term=field.getText().toString().trim();
  if(alias==null||term.isEmpty()){focusSearch();return;}
  String url=alias.website==null?prefs.getString("alias:"+alias.id,""):alias.website.template;
  if(!AliasSearch.valid(url)){toast("Check the URL in Lookup");return;}
  if(alias.website!=null){
   if(!WebsiteAlias.validSearch(url)){toast("Check the URL in Lookup Websites");return;}
   Intent web=new Intent(Intent.ACTION_VIEW,Uri.parse(AliasSearch.expand(url,term))).addCategory(Intent.CATEGORY_BROWSABLE);
   try{startActivity(inBrowser(web));returnHome(new PanelState.Choice(-1,0));}
   catch(ActivityNotFoundException|SecurityException ex){toast("Cannot open this search in a browser");}
   return;
  }
  Intent intent=aliasIntent(alias,AliasSearch.expand(url,term));
  try{startActivity(intent);returnHome(aliasMode?new PanelState.Choice(-1,0):search?origin:choice());}
  catch(ActivityNotFoundException|SecurityException ex){
   toast(alias.name+" cannot open this link. Check its URL in Lookup.");
  }
 }
 class Surface {
  int target,current;
  boolean bevel;
  final boolean pickerOutline;
  final View view;
  final int radius;float corner;
  android.animation.ValueAnimator animation;
  GradientDrawable fill;
  Surface(View v,int color,int radius){
   this.radius=radius;view=v;
   pickerOutline=theme.colorPickerOutline()&&(v==bar||v instanceof Key);
   current=target=theme.surface(color);bevel=theme.beveled()&&theme.bordered(color);fill=shape(color,radius);
   corner=cornerFor(current);fill.setCornerRadius(corner);
   if(pickerOutline)fill.setStroke(Math.max(1,dp(1)),theme.colorPickerEdge(current));
   int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
   v.setBackground(surfaceDrawable(fill,color,radius));
   if(theme.glass()||theme.exactPicker())v.setBackgroundTintList(null);
   if(spacedTheme()||pickerOutline||theme.glass())v.setPadding(l,t,r,b);
  }
  float cornerFor(int color){return dp(theme.expressive()&&radius==8&&theme.expressiveSelected(color)?26:theme.radius(radius));}
  void color(int color){
   color=theme.surface(color);
   if(color==target)return;
   target=color;
   if(animation!=null)animation.cancel();
   if(theme.glass()){
    // A GradientDrawable can hold a previous gradient shader when switching
    // between translucent glass and opaque category fills. Install a new face
    // instead of mutating the drawable across those states.
    current=color;corner=cornerFor(color);
    GradientDrawable next=new GradientDrawable();
    surfaceColor(next,color,false);next.setCornerRadius(corner);
    if((color>>>24)<255)next.setStroke(Math.max(1,dp(theme.strokeWidth())),theme.borderColor());
    int l=view.getPaddingLeft(),t=view.getPaddingTop(),r=view.getPaddingRight(),b=view.getPaddingBottom();
    fill=next;view.setBackgroundTintList(null);view.setBackground(next);view.setPadding(l,t,r,b);
    view.invalidate();return;
   }
   animation=android.animation.ValueAnimator.ofArgb(current,color);
   animation.setDuration(theme.expressive()?200:115);
   float from=corner,to=cornerFor(color);
   animation.addUpdateListener(a->{
    surfaceColor(fill,current=(Integer)a.getAnimatedValue(),bevel);
    if(pickerOutline)fill.setStroke(Math.max(1,dp(1)),theme.colorPickerEdge(current));
    if(theme.expressive()){corner=from+(to-from)*a.getAnimatedFraction();fill.setCornerRadius(corner);}
   });
   animation.start();
  }
 }
 void paintSurface(View v,int color,int radius){
  if(v.getTag()==null)v.setTag(new Surface(v,color,radius));
  else ((Surface)v.getTag()).color(color);
 }
 void styleSearchBar(){
  boolean scoped=alias!=null,neutral=!edit&&!search&&!scoped&&!aliasMode&&letter<0;
  boolean favoriteEdit=favoriteEditAvailable();
  String category=PanelState.categoryLabel(mode);
  done.setContentDescription(assigning?"Finish assigning apps":"Finish editing favorites");
  String hint=assigning?"Letter shortcuts":neutral?"Start Searching":edit?"Edit "+category:scoped?"Search in "+alias.name:aliasMode?"Lookup anything":favoriteEdit?category:mode==0?"Search apps":"Search contacts";
  prompt.setText(hint);field.setHint(hint);
  prompt.setContentDescription(hint+(!edit&&!search&&!scoped?". Hold to open Google":""));
  boolean typing=search||scoped;
  prompt.setVisibility(typing?GONE:VISIBLE);field.setVisibility(typing?VISIBLE:GONE);
  paintSurface(bar,scoped?theme.lookupSearchSurface():neutral?0xff393d43:tint,26);
  int foreground=scoped?theme.lookupSearchText():WHITE;
  field.setTextColor(foreground);field.setHintTextColor(scoped?theme.lookupSearchHint():theme.foreground(0xffd7dbe2));
  clear.setTextColor(foreground);
  if(Build.VERSION.SDK_INT>=29&&field.getTextCursorDrawable()!=null){
   Drawable cursor=field.getTextCursorDrawable().mutate();
   cursor.setTint(foreground);
   field.setTextCursorDrawable(cursor);
  }
  aliasButton.setVisibility(edit||scoped?GONE:VISIBLE);
  aliasButton.setEnabled(true);aliasButton.setAlpha(1f);
  int buttonWidth=favoriteEdit?dp(116):lookupWidth();
  if(aliasButton.getLayoutParams().width!=buttonWidth){aliasButton.getLayoutParams().width=buttonWidth;aliasButton.requestLayout();}
  if(search&&!scoped)aliasButton.showWebMode();else if(favoriteEdit)aliasButton.showEditMode();else aliasButton.showMode(aliasMode);
  done.setVisibility(edit?VISIBLE:GONE);
  if(scoped)bindAppIcon(send,alias);
  else {send.setTag(null);send.setImageDrawable(null);}
  send.setVisibility(scoped?VISIBLE:GONE);
  send.setContentDescription(hint);
  updateSearchActions();
 }
 String checkedWebQuery;
 boolean recognizedWebQuery;
 boolean isWebQuery(String term){
  if(!term.equals(checkedWebQuery)){checkedWebQuery=term;recognizedWebQuery=WebAddress.recognized(term);}
  return recognizedWebQuery;
 }
 boolean canSearchWebOnEnter(){
  return search&&alias==null&&!query.isEmpty()&&(isWebQuery(query)||ready&&shown.isEmpty());
 }
 void submitSearch(){
  if(alias!=null)submitAlias();
  else if(search&&isWebQuery(query))searchBrowser(query);
  else if(search&&!shown.isEmpty()){
   Entry best=shown.get(0);
   for(Entry e:shown)if(e.rank<best.rank)best=e;
   selected=null;open(best);
  }
  else if(canSearchWebOnEnter())searchBrowser(query);
 }
 void searchBrowser(){
  searchBrowser(field.getText().toString().trim());
 }
 void searchBrowser(String term){
  term=term.trim();
  if(term.isEmpty())return;
  String website=WebAddress.normalize(term);
  Uri url=website.isEmpty()?Uri.parse("https://www.google.com/search").buildUpon().appendQueryParameter("q",term).build():Uri.parse(website);
  Intent request=new Intent(Intent.ACTION_VIEW,url).addCategory(Intent.CATEGORY_BROWSABLE);
  launch(inBrowser(request));
 }
 Intent inBrowser(Intent request){
  // Resolve a generic web link first so a search app's verified link does not override the browser.
  Intent probe=new Intent(Intent.ACTION_VIEW,Uri.parse("https://example.invalid/")).addCategory(Intent.CATEGORY_BROWSABLE);
  ComponentName browser=probe.resolveActivity(getPackageManager());
  if(browser!=null&&!"android".equals(browser.getPackageName())){
   Intent directed=new Intent(request).setPackage(browser.getPackageName());
   if(directed.resolveActivity(getPackageManager())!=null)return directed;
  }
  return request;
 }
 // Keep the app filter independent of the text sent to a chosen app.
 boolean hasAlias(Entry entry){
  return entry.website!=null||(entry.app!=null&&prefs.contains("alias:"+entry.id));
 }
 boolean showLookup(Entry entry){
  return aliasMode?hasAlias(entry):AliasSearch.visible(entry.app!=null,letter,edit,search,hasAlias(entry));
 }
 void startAlias(Entry app){
  if(!shown.contains(app)||!showLookup(app))return;
  boolean entering=alias==null;
  if(entering){
   list.saveAnchor();aliasFilter=field.getText().toString();aliasCursor=field.getSelectionStart();
  }
  if(entering&&!search)beginSearchPad();
  alias=app;selected=null;list.keepPlace=true;
  if(entering)field.setText("");
  refresh();focusSearch();
 }
 String aliasFilter="";
 int aliasCursor;
 void exitAlias(){
  restoreFilter();
  if(!search){
   field.clearFocus();
   ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(field.getWindowToken(),0);
  }
  refresh();list.resumeAnchor();
 }
 void restoreFilter(){
  // Suppress the normal filter watcher until the original text is back.
  field.setText(aliasFilter);field.setSelection(Math.max(0,Math.min(aliasCursor,field.length())));
  alias=null;
  if(!search)restoreHomePad();
 }
 TextView emptyLine(String label,int size){
  TextView line=new TextView(this);
  line.setText(label);line.setTextSize(size);line.setTextColor(WHITE);
  line.setGravity(CENTER);line.setIncludeFontPadding(true);
  return line;
 }
 void editCurrentFavorites(){
  origin=choice();edit=true;
  if(keyboardCollapsed)setKeyboardCollapsed(false,true);
  showChoice(origin);
 }
 void startSearch(){
  origin=choice();beginSearchPad();
  list.keepPlace=false;favoritesLocked=edit=false;search=true;selected=null;
  query="";if(field.length()>0)field.setText("");
  refresh();anchorBest();focusSearch();
 }
 void focusSearch(){
  if(!usingSearchPad())return;
  field.setShowSoftInputOnFocus(true);field.requestFocus();
  field.post(()->{
   if(!usingSearchPad()||!field.hasFocus()||!field.isShown())return;
   if(Build.VERSION.SDK_INT>=30){
    WindowInsetsController controller=field.getWindowInsetsController();
    if(controller!=null){controller.show(WindowInsets.Type.ime());return;}
   }
   InputMethodManager manager=getSystemService(InputMethodManager.class);
   if(manager!=null)manager.showSoftInput(field,InputMethodManager.SHOW_IMPLICIT);
  });
 }
 void hideSystemSearchKeyboard(){
  if(searchOpening)finishSearchOpening();
  searchPadCollapsed=true;updateSearchModeAvailability();
  if(Build.VERSION.SDK_INT>=30){
   WindowInsetsController controller=field.getWindowInsetsController();
   if(controller!=null){controller.hide(WindowInsets.Type.ime());return;}
  }
  InputMethodManager manager=getSystemService(InputMethodManager.class);
  if(manager!=null)manager.hideSoftInputFromWindow(field.getWindowToken(),0);
 }
 void dismissShortcuts(){
  favoritesLocked=false;
  selected=null;
  refresh();
 }
 void openGoogle(){
  if(googlePanel!=null||edit||search||alias!=null||settingsPage.getVisibility()==VISIBLE)return;
  glance.close(false);pull.reset();tick();
  try{googlePanel=new GooglePanel(this);googlePanel.open();}
  catch(RuntimeException error){if(googlePanel!=null)googlePanel.dispose();toast("Unable to open Google; check Android System WebView");}
 }
 public void onBackPressed(){
  if(googlePanel!=null){googlePanel.back();return;}
  if(colorsPage!=null){colorsPage.close(false);return;}
  if(wallpaperSession!=null){if(!wallpaperSession.isApplying())wallpaperSession.close(false);return;}
  if(setup.visible()){setup.close();return;}
  if(aliasPage!=null){aliasPage.back();return;}
  if(settingsPage.getVisibility()==VISIBLE){closeSettings();return;}
  if(glance.back())return;
  if(selected!=null||favoritesLocked)dismissShortcuts();
  else if(usingSearchPad()&&!searchPadCollapsed)setKeyboardCollapsed(true,true);
  else if(alias!=null)exitAlias();
  else if(search&&aliasMode){
   search=false;restoreHomePad();field.clearFocus();
   getSystemService(InputMethodManager.class).hideSoftInputFromWindow(field.getWindowToken(),0);
   field.setText("");showChoice(origin);
  }
  else if(search)returnHome(new PanelState.Choice(-1,0));
  else if(aliasMode)toggleAliases();
  else if(edit)returnHome(origin);
  else if(letter>=0)returnHome(new PanelState.Choice(-1,0));
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void launch(Intent i){try{startActivity(i);}catch(RuntimeException ex){toast("No available app for this action");}}
 void openApp(Entry e){
  // Selecting Index is equivalent to Home, including from search and glides.
  if(getComponentName().equals(e.app)){
   returnHome(new PanelState.Choice(-1,0));return;
  }
  int flags=Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED;
  LauncherApps launcher=getSystemService(LauncherApps.class);
  if(launcher!=null){
   try{
    launcher.startMainActivity(e.app,android.os.Process.myUserHandle(),null,null);
    return;
   }catch(RuntimeException ex){
    android.util.Log.w("IndexLauncher","Trying standard launch for "+e.app.flattenToShortString(),ex);
   }
  }
  RuntimeException failure;
  try{
   startActivity(Intent.makeMainActivity(e.app).addFlags(flags));
   return;
  }catch(RuntimeException ex){failure=ex;}
  try{
   Intent fresh=getPackageManager().getLaunchIntentForPackage(e.app.getPackageName());
   if(fresh!=null&&!e.app.equals(fresh.getComponent())){
    startActivity(fresh.addFlags(flags));return;
   }
  }catch(RuntimeException ex){failure=ex;}
  android.util.Log.w("IndexLauncher","Launch failed for "+e.app.flattenToShortString(),failure);
  if(failure instanceof SecurityException)toast("Android blocked opening "+e.name);
  else if(failure instanceof ActivityNotFoundException)toast(e.name+" is unavailable. Refreshing apps…");
  else toast("Could not open "+e.name+" ("+failure.getClass().getSimpleName()+")");
  load();
 }
 void renameApp(Entry app){
  EditText input=new EditText(this);
  input.setSingleLine(true);input.setHint(app.original);
  input.setText(app.name);input.selectAll();
  input.setImeOptions(EditorInfo.IME_ACTION_DONE);
  FrameLayout content=new FrameLayout(this);
  content.setPadding(dp(20),dp(8),dp(20),0);
  content.addView(input,-1,-2);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Rename app")
    .setView(content).setNegativeButton("Cancel",null)
    .setNeutralButton("Reset",(d,w)->saveName(app,""))
    .setPositiveButton("Save",(d,w)->saveName(app,input.getText().toString())).create();
  input.setOnEditorActionListener((v,id,event)->{
   if(id!=EditorInfo.IME_ACTION_DONE)return false;
   dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();return true;
  });
  input.requestFocus();
  dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
  showDialogWindow(dialog);
 }
 void saveName(Entry app,String value){
  String name=SearchOrder.displayName(app.original,value);
  String key="rename:"+app.id;
  if(name.equals(app.original))prefs.edit().remove(key).apply();
  else prefs.edit().putString(key,name).apply();
  if(!favoritesLocked)selected=null;
  if(!search&&!edit&&app.star())letter=PanelState.initial(name,fold(name));
  refresh();load();
 }
 void playStore(String pkg){
  try{
   startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id="+pkg))
     .setPackage("com.android.vending"));
  }catch(ActivityNotFoundException|SecurityException ex){
   launch(new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/apps/details?id="+pkg)));
  }
 }
 void appShortcuts(Entry app){
  String pkg=app.app.getPackageName();
  Uri target=Uri.fromParts("package",pkg,null);
  shortcutButton(action("Rename",v->renameApp(app)));
  shortcutButton(action("Play Store",v->playStore(pkg)));
  shortcutButton(action("App Info",v->launch(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,target))));
  shortcutButton(action("Uninstall",v->launch(new Intent(Intent.ACTION_DELETE,target))));
 }
 void selectApp(Entry e){
  if(alias!=null){
   restoreFilter();field.clearFocus();
   ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(field.getWindowToken(),0);
  }
  favoritesLocked=edit;
  list.keepPlace=true;
  selected=e;
  refresh();
 }
 void open(Entry e){
  if(assigning){assignApp(e);return;}
  if(!shown.contains(e))return;
  if(aliasMode){startAlias(e);return;}
  if(e.app!=null){
   switch(PanelState.appTap(edit,favoritesLocked,selected==null?null:selected.id,e.id)){
    case SELECT: selectApp(e);return;
    case DISMISS: dismissShortcuts();return;
    case STAR: star(e);return;
    case LAUNCH: openApp(e);return;
   }
  }
  if(edit){star(e);return;}
  list.keepPlace=true;
  selected=selected==e?null:e;refresh();
 }
 void star(Entry e){
  if(!PanelState.canStar(edit,favoritesLocked)||!shown.contains(e))return;
  SharedPreferences.Editor change=prefs.edit().putBoolean(e.id,!e.star()).putBoolean("usedFavorites",true);
  if(e.oldKeys!=null)for(String key:e.oldKeys)change.remove(key);
  change.apply();e.favorite=!e.favorite;favoriteRevision++;list.keepPlace=true;
  selected=null;refresh();
 }
 Boolean renderedQwerty;
 void renderKeys(int[] dots){
  if(usingSearchPad()&&searchOpening)return;
  boolean typing=usingSearchPad(),qwerty=usingQwerty();
  if(renderedQwerty==null||renderedQwerty!=qwerty){
   renderedQwerty=qwerty;
   // Accessibility reading order follows the actual left-to-right layout.
   int previous=View.NO_ID;
   for(int position=0;position<(qwerty?26:GridSpec.COUNT);position++){
    View key=buttons[GridSpec.visualKey(position,qwerty)];
    key.setAccessibilityTraversalAfter(previous);previous=key.getId();
   }
   buttons[GridSpec.HASH].setVisibility(qwerty?GONE:VISIBLE);
   keys.requestLayout();
  }
  Map<String,Entry> overview=null;
  if(assigning){
   overview=new HashMap<>();
   for(Entry app:all)if(app.app!=null)overview.put(app.id,app);
  }
  for(int i=0;i<GridSpec.COUNT;i++){
   boolean chosen=!typing&&i==letter;
   Key k=(Key)buttons[i];int newDots=typing?0:dots[i];
   String keyLabel=typing?SearchPad.label(i,searchSymbols):i==GridSpec.HASH?"#":String.valueOf((char)('A'+i));
   String shortcut=typing||edit||aliasMode?null:heldApp(i);
   String assignedId=assigning?heldApp(i):null;
   Entry assigned=assignedId==null?null:overview.get(assignedId);
   k.bindOverview(assigned);
   if(assigning)newDots=0;
   boolean hold=typing?!searchSymbols&&i<GridSpec.HASH:shortcut!=null||PanelState.canHoldToEdit(letter,i,edit,aliasMode,false);
   String description=typing?"Type "+keyLabel:(i==GridSpec.HASH?"Numbers and symbols":keyLabel)+
     ((newDots&PanelState.APP_DOT)!=0?", favorite apps":"")+
     ((newDots&PanelState.CONTACT_DOT)!=0?", favorite contacts":"")+
     ((newDots&PanelState.ALIAS_DOT)!=0?", Lookup available":"");
   if(assigning)description=keyLabel+", "+(assigned!=null?assigned.name:assignedId==null?"unassigned":"app unavailable")+", tap to assign";
   else if(shortcut!=null)description+=", hold to open assigned app";
   if(k.keyRendered&&k.dots==newDots&&k.isSelected()==chosen&&k.isLongClickable()==hold&&
     (!chosen||k.lastKeyAccent==accent)&&keyLabel.contentEquals(k.getText())&&description.contentEquals(k.getContentDescription()))continue;
   k.keyRendered=true;k.lastKeyAccent=accent;k.dots=newDots;
   if(!keyLabel.contentEquals(k.getText()))k.setText(keyLabel);
   paintSurface(k,chosen?theme.selectedKey(accent):0xff383c43,8);
   k.setTextColor(chosen?theme.selectedText():WHITE);k.setSelected(chosen);
   k.setLongClickable(hold);k.setContentDescription(description);
   k.invalidate();
  }
  if(symbolButton!=null){symbolButton.setText(searchSymbols?"ABC":"123");symbolButton.setContentDescription(searchSymbols?"Switch to alphabet":"Switch to numbers and symbols");}
 }
 void refresh(){refresh(false);}
 void refresh(boolean filterOnly){
  if(!filterOnly){
  accent=theme.foreground(aliasMode?PURPLE:mode==0?0xff91edba:0xff72deff);
  tint=theme.surface(aliasMode?0xff583780:mode==0?0xff20543d:0xff264f78);
  }
  int[] dots=new int[GridSpec.COUNT];shown.clear();
  String q=fold(query),digits=mode==1&&query.matches("[+0-9(). -]+")?query.replaceAll("[^0-9]",""):"";
  boolean contactsVisible=allowed();
  List<Entry> candidates=search&&!aliasMode&&catalogSource==all?(mode==0?appCatalog:contactCatalog):all;
  for(Entry e:candidates){
   if(aliasMode){
    if(!hasAlias(e))continue;
    if(!PanelState.aliasMatches(dots,e.initial,search?-1:letter))continue;
    e.rank=SearchOrder.rank(0,0,e.norm,"",search?q:"","");
    if(e.rank<0&&e.website!=null&&WebsiteAlias.host(e.website.page).contains(q))e.rank=2;
    if(e.rank>=0)shown.add(e);
    continue;
   }
   if(e.website!=null||e.type==1&&!contactsVisible)continue;
   if(assigning){
    if(letter>=0&&e.app!=null)shown.add(e);
    continue;
   }
   boolean favorite=!search&&e.star();
   if(favorite)PanelState.markFavorite(dots,e.initial,e.type);
   if(e.type!=mode)continue;
   if(search){
    e.rank=SearchOrder.rank(mode,e.type,e.norm,e.phoneDigits,q,digits);
    if(e.type==1&&!digits.isEmpty()&&e.id.startsWith("tel:+")){
     int international=SearchOrder.rank(mode,e.type,e.norm,e.id.substring(5),q,digits);
     if(international>=0&&(e.rank<0||international<e.rank))e.rank=international;
    }
    if(e.rank>=0)shown.add(e);
   }else if(PanelState.matches(letter,e.initial,edit,favorite))shown.add(e);
  }
  if(assigning&&letter>=0){
   String current=heldApp(letter);
   shown.sort(Comparator.comparingInt(e->PanelState.assignmentRank(letter,e.initial,e.id,current)));
  }
  boolean suggested=false;
  if(search&&!aliasMode&&shown.isEmpty()&&(mode==0||contactsVisible)&&SearchOrder.canSuggest(q)){
   for(Entry e:candidates)if(e.type==mode){
    e.rank=SearchOrder.suggestionRank(e.norm,q);
    if(e.rank>=0)shown.add(e);
   }
   suggested=!shown.isEmpty();
  }
  // Entries are already sorted when the catalogue is loaded.
  // Reloading packages creates new entries. Drop selections that disappeared.
  if(selected!=null&&!shown.contains(selected)){
   String id=selected.id;selected=null;
   for(Entry item:shown)if(item.id.equals(id)){selected=item;break;}
  }
  if(alias!=null){
   Entry target=null;
   for(Entry item:shown)if(item.id.equals(alias.id)){target=item;break;}
   if(target==null)restoreFilter();
   else alias=target;
  }
  if(shown.isEmpty())list.keepPlace=false;
  boolean changed=display.size()!=shown.size();
  if(!changed)for(int i=0;i<shown.size();i++){
   if(display.get(i)!=shown.get(SearchOrder.index(search,shown.size(),i))){changed=true;break;}
  }
  if(changed){
   display.clear();display.addAll(shown);
   if(search)Collections.reverse(display);
  }
  if(filterOnly){
   list.setVisibility(display.isEmpty()?GONE:VISIBLE);
   list.restorePending=false;
   boolean need=mode==1&&!contactsVisible;
   SearchHeader heading=SearchHeader.create(mode,false,ready,need,shown.size(),!query.isEmpty(),suggested,canSearchWebOnEnter(),isWebQuery(query));
   updateSearchModes(heading,shown.size(),suggested,need);
   if(changed)adapter.notifyDataSetChanged();
   return;
  }
  LinearLayout.LayoutParams viewport=(LinearLayout.LayoutParams)list.getLayoutParams();
  // Rows wrap to their actual content; the outer dock enforces the scrollable
  // viewport on every screen size, including the full-list favorites editor.
  boolean twoTone=twoToneSearch();
  viewport.height=ViewGroup.LayoutParams.WRAP_CONTENT;
  viewport.weight=0;
  list.setVisibility(display.isEmpty()?GONE:VISIBLE);
  list.restorePending=list.keepPlace;
  list.setVerticalScrollBarEnabled(search||edit||aliasMode);
  list.setScrollBarStyle(View.SCROLLBARS_INSIDE_INSET);
  list.setStackFromBottom(search);
  renderKeys(dots);
  styleSearchBar();
  header.removeAllViews();actions.removeAllViews();
  boolean need=!aliasMode&&mode==1&&!contactsVisible;
  boolean browsing=!search&&!edit&&letter>=0;
  boolean addHere=!aliasMode&&alias==null&&PanelState.canAddHere(browsing,ready,need,shown.isEmpty());
  emptyFavorites.setVisibility(addHere?VISIBLE:GONE);
  emptyLookup.setVisibility(PanelState.canAddLookup(aliasMode,search,alias!=null,ready,letter,shown.isEmpty())?VISIBLE:GONE);
  if(addHere){
   emptyTitle.setText(mode==0?"No favorite apps":"No favorite contacts");
   emptyHint.setTextColor(accent);
   final int key=letter,categoryAtTap=mode;
   emptyFavorites.setOnClickListener(v->{
    if(v.isShown()&&!edit&&!search&&alias==null&&letter==key&&mode==categoryAtTap&&shown.isEmpty())editCurrentFavorites();
   });
  }
  boolean displayHeader=alias==null&&(aliasMode?PanelState.lookupHeader(search,letter,shown.isEmpty()):browsing ? need||!ready : search||edit||!prefs.getBoolean("usedFavorites",false));
  SearchHeader searchHeading=search?SearchHeader.create(mode,aliasMode,ready,need,shown.size(),!query.isEmpty(),suggested,canSearchWebOnEnter(),isWebQuery(query)):null;
  updateSearchModes(searchHeading,shown.size(),suggested,need);
  header.setVisibility(displayHeader&&!twoTone?VISIBLE:GONE);
  if(displayHeader&&!twoTone){
   if(search){
    renderResultHeader(searchHeading.title,searchHeading.detail,searchHeading.empty,need);
   }else{
    String title=edit?"Edit favorite "+(mode==0?"apps":"contacts"):letter<0?"Choose a letter":"";
    String sub="";
    if(need)sub="Allow access to choose contacts";
    else if(!ready)sub="Loading…";
    else if(letter<0)sub=edit?(shown.isEmpty()?"No "+(mode==0?"apps":"contacts"):"All "+(mode==0?"apps":"contacts")+" · "+shown.size()):"Hold Lookup to edit favorites";
    else if(edit&&shown.isEmpty())sub="No matches for this letter";
    if(favoritesLocked)sub="Press Back to choose favorites again";
    if(aliasMode){
     title="Lookup";
     sub=!ready?"Loading…":shown.isEmpty()?"Set up Lookup in Launcher Settings":
      shown.size()+(shown.size()==1?" search option":" search options");
    }
    if(assigning){
     title=letter<0?"Shortcut overview":"Hold "+keyName(letter)+" to open";
     sub=letter<0?"Tap a key to assign or change an app":!ready?"Loading…":"Tap an app to assign or remove it";
    }
    renderResultHeader(title,sub,false,need);
   }
  }
  updatePanel();
  if(selected!=null&&selected.app!=null)appShortcuts(selected);
  else if(selected!=null){
   String p=selected.num;
   shortcutButton(action("Call",v->launch(new Intent(Intent.ACTION_DIAL,Uri.fromParts("tel",p,null)))));
   shortcutButton(action("Message",v->launch(new Intent(Intent.ACTION_SENDTO,Uri.fromParts("smsto",p,null)))));
   String d=p.replaceAll("[^0-9]","");String international=d.length()==10&&!p.startsWith("+")?"1"+d:d;
   TextView wa=action("WhatsApp",v->launch(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/"+international)).setPackage("com.whatsapp")));
   shortcutButton(wa,0xff61dc93);
  }
  actions.setVisibility(selected==null?GONE:VISIBLE);root.requestLayout();adapter.notifyDataSetChanged();
 }
 // Keep the initial visible until the contacts provider returns a usable thumbnail.
 View contactAvatar(Entry e){
  FrameLayout circle=new FrameLayout(this);
  circle.setBackground(shape(tint,20));
  circle.setClipToOutline(true);
  TextView initial=text(e.name.isEmpty()?"?":e.name.substring(0,e.name.offsetByCodePoints(0,1)),18,accent);
  initial.setGravity(CENTER);
  circle.addView(initial,-1,-1);
  if(TextUtils.isEmpty(e.thumbnail)||e.photoMissing)return circle;
  ImageView photo=new ImageView(this);
  photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
  photo.setTag(e.avatarTag);
  circle.addView(photo,-1,-1);
  String key=e.thumbnail+"#"+e.photoId;
  Bitmap cached=photos.get(key);
  if(cached!=null)photo.setImageBitmap(cached);
  else if(!e.photoLoading&&!artwork.isShutdown()){
   e.photoLoading=true;
   artwork.execute(()->{
    Bitmap decoded=null;
    try(java.io.InputStream in=getContentResolver().openInputStream(Uri.parse(e.thumbnail))){
     if(in!=null)decoded=BitmapFactory.decodeStream(in);
    }catch(java.io.IOException|RuntimeException ignored){
     // A removed photo or revoked permission leaves the initial in place.
    }
    Bitmap result=decoded;
    runOnUiThread(()->{
     e.photoLoading=false;
     if(isDestroyed())return;
     if(result==null){e.photoMissing=true;return;}
     photos.put(key,result);
     ImageView visible=list.findViewWithTag(e.avatarTag);
     if(visible!=null)visible.setImageBitmap(result);
    });
   });
  }
  return circle;
 }
 final BaseAdapter adapter=new Rows();
 ImageView appIcon(Entry e){
  ImageView icon=new ImageView(this);
  bindAppIcon(icon,e);
  return icon;
 }
 void bindAppIcon(ImageView icon,Entry e){
  icon.setTag(e.id);
  icon.setImageDrawable(null);
  if(e.website!=null){
   if(e.websiteIcon==null)icon.setImageResource(android.R.drawable.ic_menu_compass);
   else icon.setImageBitmap(e.websiteIcon);
   return;
  }
  setIcon(icon,icons.get(e.id));
  requestIcon(e);
 }
 void requestIcon(Entry e){
  if(!icons.containsKey(e.id)&&loading.add(e.id)&&!artwork.isShutdown())artwork.execute(()->{
   Drawable img;
   try{img=getPackageManager().getActivityIcon(e.app);}
   catch(Exception ex){img=getPackageManager().getDefaultActivityIcon();}
   Drawable result=img;
   runOnUiThread(()->{
    if(isDestroyed())return;
    icons.put(e.id,result);loading.remove(e.id);
    setIcon(list.findViewWithTag(e.id),result);
    // A shortcut can change or the overview can close while artwork loads.
    if(assigning)for(TextView button:buttons){
     Key key=(Key)button;
     if(e.id.equals(key.overviewId))key.setOverviewIcon(result);
    }
    // An earlier alias may finish loading after a switch or Back.
    if(e.id.equals(send.getTag()))setIcon(send,result);
    if(aliasPage!=null)aliasPage.iconLoaded(e.id,result);
   });
  });
 }
 void setIcon(ImageView view,Drawable icon){
  if(view==null||icon==null)return;
  Drawable.ConstantState state=icon.getConstantState();
  view.setImageDrawable(state==null?icon:state.newDrawable(getResources()));
 }
 // A rounded, colored line on the leading edge distinguishes search
 // results without a heavy full-card outline or changing the chosen fill.
 class TwoToneResult extends LinearLayout {
  final Paint edge=new Paint(Paint.ANTI_ALIAS_FLAG);
  TwoToneResult(int color){
   super(Home.this);setOrientation(HORIZONTAL);setGravity(CENTER_VERTICAL);
   setWillNotDraw(false);edge.setColor(color);
  }
  @Override protected void onDraw(Canvas canvas){
   super.onDraw(canvas);
   float bottom=getHeight()-themeShadow(16)-dp(10);
   if(bottom>dp(10))canvas.drawRoundRect(dp(2),dp(10),dp(5),bottom,dp(2),dp(2),edge);
  }
 }
 // Rebind existing search cards instead of allocating a new row hierarchy,
 // drawables, text auto-size configurations and listeners for every scroll.
 final class SearchRow extends TwoToneResult {
  final FrameLayout avatar=new FrameLayout(Home.this);
  final ImageView icon=new ImageView(Home.this);
  final TextView name,number;
  LookupButton lookup;
  Entry bound;
  int renderedFill=Integer.MIN_VALUE,renderedType=-1;
  SearchRow(){
   super(0);
   setPadding(dp(13),dp(6),dp(spacedTheme()?7:4)+themeShadow(16),dp(6)+themeShadow(16));
   setLayoutParams(new AbsListView.LayoutParams(-1,dp(spacedTheme()?68:62)));
   addView(avatar,dp(40),dp(40));
   LinearLayout lines=box(true);lines.setGravity(CENTER_VERTICAL);lines.setPadding(dp(12),0,dp(5),0);
   name=text("",16,WHITE);
   if(theme.pda()||theme.expressive())name.setTypeface(pocketTypeface());
   name.setAutoSizeTextTypeUniformWithConfiguration(dp(12),dp(16),1,android.util.TypedValue.COMPLEX_UNIT_PX);
   name.setEllipsize(TextUtils.TruncateAt.END);
   lines.addView(name,-1,dp(48));
   number=text("",theme.pda()?14:13,MUTED);
   number.setAutoSizeTextTypeUniformWithConfiguration(dp(theme.pda()?12:10),dp(theme.pda()?14:13),1,android.util.TypedValue.COMPLEX_UNIT_PX);
   lines.addView(number,-1,dp(22));grow(this,lines);
   setOnClickListener(v->{if(bound!=null)open(bound);});
   setOnLongClickListener(v->{
    Entry e=bound;if(e==null)return false;
    if(e.contactUri!=null){launch(new Intent(Intent.ACTION_VIEW,e.contactUri));return true;}
    if(e.app==null)return false;
    if(selected!=null&&selected.id.equals(e.id))dismissShortcuts();else selectApp(e);
    return true;
   });
  }
  void bind(Entry e){
   setTag(e);
   int fill=e==selected?(e.type==0?0xff20543d:0xff264f78):0xff24272e;
   if(fill!=renderedFill||e.type!=renderedType){
    renderedFill=fill;renderedType=e.type;
    edge.setColor(SearchHeader.categoryAccent(e.type,theme.surface(fill),3.1));bg(this,fill,16);invalidate();
   }
   if(bound!=e){
    bound=e;
    boolean contact=e.type==1;
    name.setSingleLine(contact);if(!contact)name.setMaxLines(2);
    resizeHeight(name,dp(contact?26:48));
    name.setText(e.name);
    number.setVisibility(contact?VISIBLE:GONE);
    if(contact)number.setText(e.formatted);
    avatar.removeAllViews();
    if(contact)avatar.addView(contactAvatar(e),-1,-1);
    else {avatar.addView(icon,-1,-1);bindAppIcon(icon,e);}
    setLongClickable(e.app!=null||e.contactUri!=null);
   }else if(e.type!=1&&icon.getDrawable()==null)bindAppIcon(icon,e);
   else if(e.type==1&&!TextUtils.isEmpty(e.thumbnail)){
    ImageView photo=avatar.findViewWithTag(e.avatarTag);
    if(photo!=null&&photo.getDrawable()==null){
     Bitmap cached=photos.get(e.thumbnail+"#"+e.photoId);
     if(cached!=null)photo.setImageBitmap(cached);
    }
   }
   boolean eligible=showLookup(e);
   if(eligible){
    if(lookup==null){
     lookup=new LookupButton();lookup.setOnClickListener(v->{if(bound!=null)startAlias(bound);});
     addView(lookup,lookupWidth(),dp(48));
    }
    lookup.showMode(false);lookup.setContentDescription("Lookup in "+e.name);lookup.setVisibility(VISIBLE);
   }else if(lookup!=null)lookup.setVisibility(GONE);
  }
 }
 class Rows extends BaseAdapter {
  public int getCount(){return display.size();}
  public Object getItem(int i){return display.get(i);}
  public long getItemId(int i){return i;}
  public int getViewTypeCount(){return 2;}
  public int getItemViewType(int i){return twoToneSearch()?1:0;}
  public View getView(int i,View old,ViewGroup parent){
   Entry e=display.get(i);
   boolean twoTone=twoToneSearch();
   if(twoTone){
    SearchRow row=old instanceof SearchRow?(SearchRow)old:new SearchRow();
    row.bind(e);return row;
   }
   int fill=twoTone?(e==selected?(e.type==0?0xff20543d:0xff264f78):0xff24272e):e==selected?tint:ROW;
   LinearLayout r=twoTone?new TwoToneResult(SearchHeader.categoryAccent(e.type,theme.surface(fill),3.1)):box(false);
   r.setTag(e);r.setPadding(dp(twoTone?13:10),dp(6),dp(spacedTheme()?7:4)+themeShadow(16),dp(6)+themeShadow(16));
   r.setLayoutParams(new AbsListView.LayoutParams(-1,dp(spacedTheme()?68:62)));
   int outline=twoTone?0:theme.outline(PanelState.resultOutline(e.type,aliasMode||alias!=null));
   if(outline==0)bg(r,fill,16);
   else{
    GradientDrawable card=shape(fill,16);
    card.setStroke(dp(theme.neo()?2:1.5f),outline);
    r.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(theme.light()?0x22000000:0x44ffffff),surfaceDrawable(card,fill,16),null));
   }
   if(e.type!=1){
    r.addView(appIcon(e),dp(40),dp(40));
   }else{
    r.addView(contactAvatar(e),dp(40),dp(40));
   }
   LinearLayout lines=box(true);lines.setGravity(CENTER_VERTICAL);lines.setPadding(dp(12),0,dp(5),0);
   TextView name=text(e.name,16,WHITE);
   if(theme.pda()||theme.expressive())name.setTypeface(pocketTypeface());
   name.setAutoSizeTextTypeUniformWithConfiguration(dp(12),dp(16),1,android.util.TypedValue.COMPLEX_UNIT_PX);
   if(e.type!=1){name.setSingleLine(false);name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);}
   if(aliasMode)name.setSingleLine(true);
   lines.addView(name,-1,dp(!aliasMode&&e.type==0?48:26));
   if(aliasMode)lines.addView(text(e.website==null?"App":"Website",13,MUTED),-1,dp(22));
   if(e.type==1){
    TextView number=text(e.formatted,theme.pda()?14:13,MUTED);
    number.setAutoSizeTextTypeUniformWithConfiguration(dp(theme.pda()?12:10),dp(theme.pda()?14:13),1,android.util.TypedValue.COMPLEX_UNIT_PX);
    lines.addView(number,-1,dp(22));
   }
   grow(r,lines);
   OnLongClickListener shortcuts=assigning||aliasMode||e.app==null?null:v->{
    if(selected!=null&&selected.id.equals(e.id))dismissShortcuts();
    else selectApp(e);
    return true;
   };
   if(aliasMode)r.setOnLongClickListener(v->editLookupEntry(e));
   else if(e.contactUri!=null)r.setOnLongClickListener(v->{
    launch(new Intent(Intent.ACTION_VIEW,e.contactUri));
    return true;
   });
   else if(shortcuts!=null)r.setOnLongClickListener(shortcuts);
   if(assigning){
    boolean assigned=e.id.equals(heldApp(letter));
    TextView marker=text(assigned?"✓":"○",23,assigned?accent:MUTED);
    marker.setGravity(CENTER);
    marker.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    r.setSelected(assigned);
    r.setContentDescription((assigned?"Clear ":"Assign ")+e.name+" on "+keyName(letter));
    r.addView(marker,dp(48),dp(48));
   }else if(edit){
    boolean favorite=!search&&e.star();
    TextView star=action(favorite?"★":"☆",v->star(e));
    star.setTextSize(23);star.setTextColor(favorite?accent:MUTED);star.setBackground(null);
    star.setContentDescription((favorite?"Remove favorite ":"Favorite ")+e.name);
    if(favoritesLocked){
     star.setEnabled(false);
     star.setAlpha(.35f);
     star.setContentDescription((favorite?"Favorite, ":"Not a favorite, ")+e.name);
    }else if(shortcuts!=null)star.setOnLongClickListener(shortcuts);
    r.addView(star,dp(48),dp(48));
   }
   AliasSearch.RowAccessory accessory=AliasSearch.rowAccessory(aliasMode,showLookup(e),alias==null?null:alias.id,e.id);
   if(aliasMode){
    boolean active=accessory==AliasSearch.RowAccessory.DOT;
    r.setSelected(active);
    View dot=new View(Home.this);
    dot.setBackground(shape(PURPLE,8));
    dot.setVisibility(active?VISIBLE:INVISIBLE);
    dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    LinearLayout.LayoutParams marker=lp(dp(8),dp(8));
    marker.leftMargin=dp(8);marker.rightMargin=dp(12);
    r.addView(dot,marker);
   }else if(!assigning&&accessory==AliasSearch.RowAccessory.BUTTON){
    LookupButton button=new LookupButton();
    button.showMode(AliasSearch.isTarget(alias==null?null:alias.id,e.id));
    button.setContentDescription("Lookup in "+e.name);
    button.setOnClickListener(v->startAlias(e));
    r.addView(button,lookupWidth(),dp(48));
   }
   r.setOnClickListener(v->open(e));
   return r;
  }
 };
}
