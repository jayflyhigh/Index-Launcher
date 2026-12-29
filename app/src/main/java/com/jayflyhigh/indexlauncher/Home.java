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
 final int WHITE=0xfff4f5f7, MUTED=0xffc6cbd3, TILE=0xff494f59, ROW=0xff393f49;
 int accent=0xffb8edac,tint=0xff36553e,mode,letter=-1;
 boolean edit,search;
 // Keep the editor locked even if a rename or uninstall removes the selected row.
 boolean favoritesLocked;
 LinearLayout root,clock,header,actions,bar,settings,controls;
 FrameLayout safe;
 LinearLayout results;
 ScrollView settingsPage;
 AliasSettings aliasPage;
 final ArrayList<Entry> display=new ArrayList<>();
 TextView prompt,clear;
 Key toggle;
 Pad keys;
 View globe,divider;
 ImageButton send;
 Entry alias;
 EditText field;
 ResultList list;
 class ResultList extends ListView {
  boolean keepPlace;
  int previousHeight;
  ResultList(){super(Home.this);}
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
   if(list.keepPlace&&(restorePending||height!=previousHeight))restorePlace(height);
   previousHeight=height;restorePending=false;
   super.onLayout(changed,l,t,r,b);
  }
 }
 TextView[] buttons=new TextView[GridSpec.COUNT];
 SharedPreferences prefs;
 ExecutorService worker=Executors.newSingleThreadExecutor();
 ArrayList<Entry> all=new ArrayList<>(),shown=new ArrayList<>();
 Map<String,Drawable> icons=new HashMap<>();
 final android.util.LruCache<String,Bitmap> photos=new android.util.LruCache<String,Bitmap>(4*1024*1024){
  protected int sizeOf(String key,Bitmap value){return value.getAllocationByteCount();}
 };
 Set<String> loading=new HashSet<>();
 Entry selected;
 String query="";
 int generation;
 boolean ready;
 class Entry {
  String name,original,id,num,norm,thumbnail;
  Uri contactUri;
  long photoId;
  boolean photoLoading,photoMissing;
  final Object avatarTag=new Object();
  ComponentName app;
  int type,initial,rank;String phoneDigits;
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
  boolean star(){
   if(prefs.getBoolean(id,false))return true;
   if(oldKeys!=null)for(String key:oldKeys)if(prefs.getBoolean(key,false))return true;
   return false;
  }
 }
 String fold(String s){return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("\\s+","");}
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 LinearLayout box(boolean vertical){LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(vertical?CENTER_HORIZONTAL:CENTER_VERTICAL);return l;}
 LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 void grow(LinearLayout l,View v){l.addView(v,l.getOrientation()==1?new LinearLayout.LayoutParams(-1,0,1):new LinearLayout.LayoutParams(0,-1,1));}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setGravity(CENTER_VERTICAL);t.setTextColor(color);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setIncludeFontPadding(false);return t;}
 GradientDrawable shape(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
 void bg(View t,int c,int r){t.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x44ffffff),shape(c,r),null));}
 TextView action(String s,OnClickListener f){TextView t=text(s,15,accent);t.setGravity(CENTER);bg(t,tint,13);t.setOnClickListener(f);return t;}
 void shortcutButton(TextView button){shortcutButton(button,Color.WHITE);}
 void shortcutButton(TextView button,int labelColor){
  button.setTextColor(labelColor);
  button.setTextSize(13);
  button.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  bg(button,tint,11);
  button.setBackground(new InsetDrawable(button.getBackground(),0,dp(6),0,dp(6)));
  button.setPadding(dp(3),0,dp(3),0);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);
  if(actions.getChildCount()>0)p.leftMargin=dp(10);
  actions.addView(button,p);
 }
 // Own the entire pointer stream only when it began on a browsing key.
 // Direct touches on rows still go to ListView and its long-click handlers.
 int glideStart=-1,previousLetter;
 float startX,startY;
 boolean moved;
 View hovered;
 final Rect hitArea=new Rect();
 boolean hit(View view,int x,int y){
  return view.isShown()&&view.getGlobalVisibleRect(hitArea)&&hitArea.contains(x,y);
 }
 int keyAt(int x,int y){
  for(int i=0;i<buttons.length;i++)if(hit(buttons[i],x,y))return i;
  return -1;
 }
 View favoriteAt(int x,int y){
  if(!hit(list,x,y))return null;
  for(int i=0;i<list.getChildCount();i++){
   View row=list.getChildAt(i);
   int index=list.getFirstVisiblePosition()+i;
   // Reject stale children between a letter change and the next layout.
   if(index<display.size()&&row.getTag()==display.get(index)&&hit(row,x,y))return row;
  }
  return null;
 }
 void highlight(View row){
  if(hovered==row)return;
  if(hovered!=null){
   bg(hovered,ROW,16);hovered.setScaleX(1);hovered.setScaleY(1);
  }
  hovered=row;
  if(row!=null){
   bg(row,tint,16);row.setScaleX(1.01f);row.setScaleY(1.04f);
   row.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
  }
 }
 void cancelGlide(){
  if(glideStart<0)return;
  glideStart=-1;highlight(null);pull.reset();
  if(!edit&&!search&&letter!=previousLetter)pick(previousLetter);
 }
 boolean glide(MotionEvent ev){
  int a=ev.getActionMasked(),x=(int)ev.getRawX(),y=(int)ev.getRawY();
  if(a==MotionEvent.ACTION_DOWN){
   if(edit||search||!keys.isShown())return false;
   glideStart=keyAt(x,y);
   if(glideStart<0)return false;
   previousLetter=letter;startX=x;startY=y;moved=false;
   if(letter!=glideStart||selected!=null)pick(glideStart);
   return true;
  }
  if(glideStart<0)return false;
  if(a==MotionEvent.ACTION_CANCEL||ev.getPointerCount()!=1||!keys.isShown()){
   cancelGlide();consumedPull=true;return true;
  }
  int slop=ViewConfiguration.get(this).getScaledTouchSlop();
  if(Math.hypot(x-startX,y-startY)>slop)moved=true;
  int key=keyAt(x,y);
  // Moving upward from the lower rows must not pick intervening letters.
  boolean sameRow=key>=0&&key/GridSpec.COLUMNS==glideStart/GridSpec.COLUMNS;
  if(moved&&sameRow&&letter!=key){
   highlight(null);pick(key);
   buttons[key].performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
  }
  View row=moved?favoriteAt(x,y):null;
  highlight(row);
  if(a==MotionEvent.ACTION_UP){
   int first=glideStart;
   glideStart=-1;highlight(null);
   if(row!=null)open((Entry)row.getTag());
   else if(!moved&&previousLetter==first)pick(-1);
   else if(moved&&!sameRow)pick(previousLetter);
  }
  return true;
 }
 final Pull pull=new Pull();
 boolean consumedPull;
 public boolean dispatchTouchEvent(MotionEvent ev){
  int a=ev.getActionMasked();
  if(a==MotionEvent.ACTION_DOWN){
   cancelGlide();consumedPull=false;pull.reset();
   if(root.getVisibility()==VISIBLE&&ev.getY()>=safe.getPaddingTop()){
    Rect area=new Rect();
    int x=(int)ev.getRawX(),y=(int)ev.getRawY();
    boolean onBar=bar.isShown()&&bar.getGlobalVisibleRect(area)&&area.contains(x,y);
    boolean onPad=keys.isShown()&&keys.getGlobalVisibleRect(area)&&area.contains(x,y);
    boolean inList=list.isShown()&&list.getGlobalVisibleRect(area)&&area.contains(x,y);
    if(onBar||onPad||(!search&&!edit&&(!inList||!list.canScrollVertically(-1))))
     pull.start(ev.getX(),ev.getY(),onBar);
   }
  }
  if(consumedPull)return true;
  if(a==MotionEvent.ACTION_CANCEL||ev.getPointerCount()!=1||root.getVisibility()!=VISIBLE)pull.reset();
  Pull.Action gesture=Pull.Action.NONE;
  if(a==MotionEvent.ACTION_MOVE||a==MotionEvent.ACTION_UP)
   gesture=pull.move(ev.getX(),ev.getY(),ViewConfiguration.get(this).getScaledTouchSlop(),dp(44));
  if(gesture!=Pull.Action.NONE){
   consumedPull=true;
   cancelGlide();
   MotionEvent cancel=MotionEvent.obtain(ev);cancel.setAction(MotionEvent.ACTION_CANCEL);
   super.dispatchTouchEvent(cancel);cancel.recycle();
   if(gesture==Pull.Action.SHADE)openShade();
   return true;
  }
  if(a==MotionEvent.ACTION_UP)pull.reset();
  return glide(ev)||super.dispatchTouchEvent(ev);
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
  showDialogWindow(new AlertDialog.Builder(this).setTitle("Swipe down for notifications")
   .setMessage("To open notifications on this device, enable Index Launcher swipe down in Accessibility settings. This optional service only opens the shade. It does not read your screen or notifications.")
   .setNegativeButton("Cancel",null).setPositiveButton("Open settings",(d,w)->launch(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))).create());
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  prefs=getSharedPreferences("index",0);mode=prefs.getInt("mode",0);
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
    int keyGap=((LinearLayout.LayoutParams)keys.getLayoutParams()).bottomMargin;
    int panelMargin=((LinearLayout.LayoutParams)controls.getLayoutParams()).topMargin;
    int innerWidth=Math.max(0,w-controls.getPaddingLeft()-controls.getPaddingRight());
    LinearLayout.LayoutParams dock=(LinearLayout.LayoutParams)bar.getLayoutParams();
    int room=Math.max(0,h-dock.height-keyGap-panelMargin-controls.getPaddingTop()-controls.getPaddingBottom());
    int reserve=Math.min(dp(6+62+68+(selected==null?0:48)),room/2);
    keys.spec=new GridSpec(innerWidth,room-reserve,dp(3),dp(56));
    keys.forceLayout();controls.forceLayout();
    clock.setVisibility(!edit&&!search&&room-keys.spec.height>=dp(220)?VISIBLE:GONE);
    setPadding(0,clock.getVisibility()==VISIBLE?0:dp(6),0,0);
    super.onMeasure(ws,hs);
   }
  };
  root.setOrientation(LinearLayout.VERTICAL);
  safe.addView(root,-1,-1);
  safe.setPadding(dp(16),0,dp(16),dp(16));
  if(Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   safe.setOnApplyWindowInsetsListener((v,i)->{
    Insets fixed=i.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.mandatorySystemGestures());
    Insets visible=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime());
    // A hidden status bar can still reserve a swipe zone above the cutout.
    int cutoutTop=i.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top;
    v.setPadding(Math.max(fixed.left,visible.left)+dp(16),Math.max(cutoutTop,visible.top),
     Math.max(fixed.right,visible.right)+dp(16),Math.max(fixed.bottom,visible.bottom)+dp(16));
    return WindowInsets.CONSUMED;
   });
  }
  clock=box(false);
  clock.setBackground(shape(0xf5111418,24));
  clock.setPadding(dp(12),0,dp(12),0);
  TextClock time=new TextClock(this);
  time.setFormat12Hour("h:mm a");time.setFormat24Hour("HH:mm");
  time.setTypeface(Typeface.DEFAULT_BOLD);
  addClockItem(time,20,32);
  addClockDivider();
  TextClock date=new TextClock(this);
  date.setFormat12Hour("EEE, MMM d");date.setFormat24Hour("EEE, MMM d");
  date.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  addClockItem(date,16,36);
  addClockDivider();
  battery=text("—",17,Color.WHITE);
  battery.setTypeface(Typeface.DEFAULT_BOLD);
  batteryIcon.setBounds(0,0,dp(34),dp(34));
  battery.setCompoundDrawablePadding(dp(4));
  battery.setCompoundDrawablesRelative(batteryIcon,null,null,null);
  addClockItem(battery,17,32);
  LinearLayout.LayoutParams clockLayout=lp(-1,dp(48));
  clockLayout.topMargin=dp(8);clockLayout.bottomMargin=dp(6);
  root.addView(clock,clockLayout);
  results=new LinearLayout(this);
  results.setOrientation(LinearLayout.VERTICAL);results.setGravity(BOTTOM);results.setPadding(0,0,0,dp(4));
  grow(root,results);
  header=box(false);results.addView(header,-1,dp(62));
  list=new ResultList();
  list.setDivider(new ColorDrawable(0));list.setDividerHeight(dp(7));
  list.setPadding(0,0,0,0);list.setAdapter(adapter);
  results.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  list.setOnScrollListener(new AbsListView.OnScrollListener(){
   public void onScroll(AbsListView v,int first,int visible,int count){}
   public void onScrollStateChanged(AbsListView v,int state){
    if(search&&state==SCROLL_STATE_TOUCH_SCROLL)list.keepPlace=true;
   }
  });
  list.addOnLayoutChangeListener((v,l,t,r,bottom,ol,ot,or,ob)->{
   if(search&&selected==null&&bottom-t!=ob-ot)list.post(this::anchorBest);
  });
  actions=box(false);actions.setPadding(dp(4),0,dp(4),0);root.addView(actions,-1,dp(48));
  bar=box(false);bar.setLayoutDirection(LAYOUT_DIRECTION_LTR);
  prompt=text("",17,WHITE);prompt.setPadding(dp(18),0,0,0);
  prompt.setOnClickListener(v->{if(!edit)startSearch();});grow(bar,prompt);
  field=new EditText(this);field.setSingleLine();field.setTextSize(16);field.setTextColor(WHITE);field.setHintTextColor(0xffd7dbe2);field.setBackground(null);field.setPadding(dp(14),0,0,0);field.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI);grow(bar,field);
  field.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}public void afterTextChanged(Editable e){
   updateGlobe();
   if(alias!=null)return;
   query=e.toString().trim();
   if(search){list.keepPlace=false;selected=null;refresh();anchorBest();}
  }});
  field.setOnEditorActionListener((v,id,e)->{if(alias!=null){if(e==null||e.getAction()==KeyEvent.ACTION_DOWN)submitAlias();}else if(!shown.isEmpty())open(shown.get(0));return true;});
  clear=text("×",25,WHITE);clear.setGravity(CENTER);
  clear.setContentDescription("Clear search");
  clear.setOnClickListener(v->{
   if(field.length()>0)field.getText().clear();
   focusSearch();
  });
  bar.addView(clear,dp(48),-1);
  globe=new View(this){
   final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
   final RectF meridian=new RectF();
   protected void onDraw(Canvas c){
    float x=getWidth()/2f,y=getHeight()/2f,r=dp(10);
    ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(dp(1.6f));ink.setColor(WHITE);
    c.drawCircle(x,y,r,ink);
    meridian.set(x-r*.44f,y-r,x+r*.44f,y+r);
    c.drawOval(meridian,ink);
    c.drawLine(x-r,y,x+r,y,ink);
   }
  };
  globe.setContentDescription("Search the web in browser");
  globe.setFocusable(true);globe.setOnClickListener(v->searchBrowser());
  bg(globe,Color.TRANSPARENT,18);bar.addView(globe,dp(48),dp(48));updateGlobe();
  send=new ImageButton(this);
  bg(send,Color.TRANSPARENT,26);
  send.setPadding(dp(10),dp(10),dp(10),dp(10));
  send.setScaleType(ImageView.ScaleType.FIT_CENTER);
  send.setOnClickListener(v->submitAlias());
  bar.addView(send,dp(52),dp(52));
  divider=new View(this);divider.setBackgroundColor(0x99ffffff);
  toggle=new Key(GridSpec.COUNT);
  toggle.setFocusable(true);bg(toggle,Color.TRANSPARENT,26);
  toggle.setOnClickListener(v->{
   if(edit){pick(letter);return;}
   mode=GridSpec.nextMode(mode);
   prefs.edit().putInt("mode",mode).apply();
   if(search){selected=null;list.keepPlace=false;refresh();anchorBest();}
   else pick(letter);
   if(mode==1&&!allowed())permission();
  });
  toggle.setOnLongClickListener(v->{
   boolean enter=!edit;
   pick(letter);
   if(enter){
    edit=true;refresh();
    if(mode==1&&!allowed())permission();
   }
   return true;
  });
  positionToggle(divider,prefs.getBoolean("toggleLeft",false));
  controls=box(true);
  controls.setBackground(shape(0xff202329,22));
  controls.setPadding(dp(8),dp(8),dp(8),dp(8));
  LinearLayout.LayoutParams panelLayout=lp(-1,-2);
  panelLayout.topMargin=dp(6);
  root.addView(controls,panelLayout);
  keys=new Pad();
  LinearLayout.LayoutParams keyLayout=lp(-1,-2);
  keyLayout.bottomMargin=dp(8);
  controls.addView(keys,keyLayout);
  for(int i=0;i<GridSpec.COUNT;i++){

   final int j=i;
   TextView k=buttons[j]=new Key(j);k.setGravity(CENTER);
   k.setOnClickListener(v->{
    int next=PanelState.tapLetter(letter,j,edit);
    if(!edit)pick(next);
    else if(next!=letter){
     // Keep the editor and any shortcut lock until Back.
     letter=next;selected=null;list.keepPlace=false;
     refresh();list.setSelection(0);
    }
   });
   k.setText(j==GridSpec.HASH?"#":""+(char)(65+j));
   keys.addView(k,new ViewGroup.LayoutParams(-2,-2));
  }
  controls.addView(bar,lp(-1,dp(52)));
  OnLongClickListener hold=v->{
   if(search||alias!=null)return false;
   if(edit){pick(letter);return true;}
   openSettings();return true;
  };
  for(View v:new View[]{root,results,clock,header,keys,safe}){
   v.setOnLongClickListener(hold);
   v.setOnClickListener(t->{
    if(edit)pick(letter);
   });
  }
  settings=box(true);settings.setPadding(0,dp(6),0,0);
  LinearLayout top=box(false);
  TextView title=text("Launcher Settings",22,WHITE);
  title.setAutoSizeTextTypeUniformWithConfiguration(14,22,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  grow(top,title);
  top.addView(action("Done",v->closeSettings()),dp(78),dp(44));
  settings.addView(top,-1,dp(78));
  Switch status=new Switch(this);status.setText("Show status bar");status.setTextSize(17);
  status.setTextColor(WHITE);status.setChecked(prefs.getBoolean("showStatus",true));
  status.setPadding(dp(18),0,dp(18),0);bg(status,TILE,16);
  status.setOnCheckedChangeListener((button,on)->{prefs.edit().putBoolean("showStatus",on).apply();applyStatus();});
  settings.addView(status,-1,dp(68));
  LinearLayout placement=box(true);
  placement.setPadding(dp(14),dp(12),dp(14),dp(6));
  placement.setBackground(shape(TILE,16));
  TextView label=text("Apps and Contacts icon position",17,WHITE);
  label.setSingleLine(false);
  placement.addView(label,-1,-2);
  RadioGroup sides=new RadioGroup(this);
  sides.setOrientation(LinearLayout.HORIZONTAL);
  sides.setLayoutDirection(LAYOUT_DIRECTION_LTR);
  RadioButton left=sideOption("Left"),right=sideOption("Right");
  sides.addView(left,new RadioGroup.LayoutParams(0,-1,1));
  sides.addView(right,new RadioGroup.LayoutParams(0,-1,1));
  sides.check(prefs.getBoolean("toggleLeft",false)?left.getId():right.getId());
  sides.setOnCheckedChangeListener((group,id)->{
   boolean onLeft=id==left.getId();
   prefs.edit().putBoolean("toggleLeft",onLeft).apply();
   positionToggle(divider,onLeft);
  });
  placement.addView(sides,-1,dp(52));
  LinearLayout.LayoutParams placementLayout=lp(-1,-2);
  placementLayout.topMargin=dp(12);
  settings.addView(placement,placementLayout);
  LinearLayout.LayoutParams aliasLayout=lp(-1,dp(52));aliasLayout.topMargin=dp(16);
  settings.addView(action("Alias Search",v->{aliasPage=new AliasSettings(this);aliasPage.show();}),aliasLayout);
  TextView caption=text("Wallpaper",17,WHITE);caption.setGravity(START|BOTTOM);
  settings.addView(caption,-1,dp(48));
  LinearLayout.LayoutParams change=lp(-1,dp(52));change.topMargin=dp(12);
  settings.addView(action("Change home wallpaper",v->PanelImage.choose(this)),change);
  TextView backupTitle=text("Backup and Restore",17,WHITE);
  backupTitle.setGravity(START|BOTTOM);
  settings.addView(backupTitle,-1,dp(48));
  TextView info=text("Save favorites, custom app names, search URLs and launcher settings. Backups include favorite contacts’ phone numbers and are not encrypted. Keep the file private.",14,MUTED);
  info.setSingleLine(false);info.setPadding(0,dp(8),0,dp(12));
  settings.addView(info,-1,-2);
  LinearLayout files=box(false);
  grow(files,action("Back up",v->chooseBackup(true)));
  files.addView(new Space(this),dp(10),1);
  grow(files,action("Restore",v->chooseBackup(false)));
  settings.addView(files,-1,dp(52));
  settingsPage=new ScrollView(this);settingsPage.addView(settings,-1,-2);
  settingsPage.setVisibility(GONE);safe.addView(settingsPage,-1,-1);
  setContentView(safe);refresh();safe.post(this::applyStatus);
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
   if(key.startsWith("alias:"))aliases++;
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
   if(value instanceof Boolean)edit.putBoolean(key,(Boolean)value);
   else if(value instanceof Integer)edit.putInt(key,(Integer)value);
   else if(value instanceof String)edit.putString(key,(String)value);
  }
  return edit.commit();
 }
 RadioButton sideOption(String label){
  RadioButton option=new RadioButton(this);
  option.setId(View.generateViewId());
  option.setText(label);option.setTextSize(16);option.setTextColor(WHITE);
  option.setButtonTintList(android.content.res.ColorStateList.valueOf(WHITE));
  return option;
 }
 void positionToggle(View divider,boolean left){
  // Move only the mode switch and separator. Keep input and query actions in order.
  bar.removeView(toggle);
  bar.removeView(divider);
  bar.addView(divider,left?0:bar.getChildCount(),lp(dp(1),dp(28)));
  bar.addView(toggle,left?0:bar.getChildCount(),lp(dp(54),dp(52)));
  prompt.setPadding(dp(left?12:18),0,dp(left?18:0),0);
  field.setPadding(dp(left?10:14),0,dp(left?10:0),0);
 }
 void updatePanel(){
  boolean opaque=search||edit||aliasPage!=null||settingsPage.getVisibility()==VISIBLE;
  header.setBackground(!opaque&&header.getVisibility()==VISIBLE?shape(0xbb101318,14):null);
  safe.setBackgroundColor(opaque?0xff0a0b0d:shown.isEmpty()?0x33000000:0x88000000);
 }
 void openSettings(){
  if(edit)pick(letter);
  settingsPage.scrollTo(0,0);
  settingsPage.setVisibility(VISIBLE);
  root.setVisibility(GONE);updatePanel();
 }
 void closeSettings(){if(aliasPage!=null)aliasPage.close();settingsPage.setVisibility(GONE);root.setVisibility(VISIBLE);updatePanel();safe.requestApplyInsets();}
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
 public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus&&safe!=null)applyStatus();}
 class Pad extends ViewGroup {
  GridSpec spec;
  Pad(){super(Home.this);}
  protected void onMeasure(int ws,int hs){

   for(int i=0;i<getChildCount();i++){
    TextView key=(TextView)getChildAt(i);
    if(key.getVisibility()==GONE)continue;
    float font=Math.min(dp(19),Math.min(spec.width(i)*.54f,spec.keyHeight*.58f));
    if(key.getTextSize()!=font)key.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,font);
    key.measure(MeasureSpec.makeMeasureSpec(spec.width(i),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(spec.keyHeight,MeasureSpec.EXACTLY));
   }
   setMeasuredDimension(MeasureSpec.getSize(ws),spec.height);
  }
  protected void onLayout(boolean changed,int l,int t,int r,int b){
   for(int i=0;i<buttons.length;i++){
    if(getChildAt(i).getVisibility()==GONE)continue;
    int x=spec.x(i),y=spec.y(i);
    getChildAt(i).layout(x,y,x+spec.width(i),y+spec.keyHeight);
   }
  }
 }
 class Key extends TextView {
  int pos;boolean dot;Paint p=new Paint(1);
  Key(int i){super(Home.this);pos=i;}
  protected void onDraw(Canvas c){
   super.onDraw(c);float a=getWidth()/2f;p.setColor(getCurrentTextColor());p.setStyle(Paint.Style.FILL);
   if(pos<=GridSpec.HASH){if(dot){p.setColor(pos==letter?0xff142017:accent);c.drawCircle(a,getHeight()*.87f,Math.min(a,getHeight()/2f)*.1f,p);}return;}
   float half=Math.min(a,getHeight()/2f);
   c.save();c.translate(a-half,getHeight()/2f-half);c.scale(half/24,half/24);
   if(edit){
    p.setStrokeWidth(3);p.setStrokeCap(Paint.Cap.ROUND);
    c.drawLine(13,24,21,32,p);c.drawLine(21,32,36,16,p);
   }else if(mode==0){
    for(int x=15;x<=33;x+=9)for(int y=15;y<=33;y+=9)c.drawCircle(x,y,3,p);
   }else{
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);
    c.drawCircle(24,17,5,p);c.drawArc(14,26,34,42,180,180,false,p);c.drawLine(14,34,34,34,p);
   }
   c.restore();
  }
 }
 boolean allowed(){return checkSelfPermission(android.Manifest.permission.READ_CONTACTS)==0;}
 void permission(){requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS},1);}
 public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);load();}
 void addClockDivider(){
  View line=new View(this);
  line.setBackgroundColor(0xbbffffff);
  LinearLayout.LayoutParams params=lp(dp(1),dp(22));
  params.leftMargin=params.rightMargin=dp(6);
  clock.addView(line,params);
 }
 void addClockItem(TextView v,int maxSize,int weight){
  v.setSingleLine(true);
  // Keep auto-sizing constrained to each column, including the battery drawable.
  v.setHorizontallyScrolling(false);
  v.setEllipsize(TextUtils.TruncateAt.END);v.setIncludeFontPadding(false);
  v.setGravity(CENTER);v.setTextColor(Color.WHITE);
  v.setAutoSizeTextTypeUniformWithConfiguration(10,maxSize,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  clock.addView(v,new LinearLayout.LayoutParams(0,-1,weight));
 }
 TextView battery;
 final BatteryIcon batteryIcon=new BatteryIcon();
 class BatteryIcon extends Drawable {
  final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
  boolean plugged;
  BatteryIcon(){
   pen.setColor(Color.WHITE);
   pen.setStrokeCap(Paint.Cap.ROUND);
   pen.setStrokeJoin(Paint.Join.ROUND);
  }
  public void draw(Canvas canvas){
   canvas.save();
   canvas.translate(getBounds().left,getBounds().top);
   canvas.scale(getBounds().width()/34f,getBounds().height()/34f);
   pen.setStyle(Paint.Style.STROKE);
   if(plugged){
    pen.setStrokeWidth(3);
    canvas.drawLine(12,4,12,12,pen);
    canvas.drawLine(22,4,22,12,pen);
    canvas.drawLine(6,12,28,12,pen);
    canvas.drawLine(8,12,8,17,pen);
    canvas.drawLine(26,12,26,17,pen);
    canvas.drawArc(8,8,26,26,0,180,false,pen);
    canvas.drawLine(17,26,17,31,pen);
   }else{
    pen.setStrokeWidth(2.3f);
    canvas.drawRoundRect(2,9,29,25,3,3,pen);
    pen.setStyle(Paint.Style.FILL);
    canvas.drawRoundRect(31,14,34,20,1,1,pen);
   }
   canvas.restore();
  }
  public void setAlpha(int a){pen.setAlpha(a);}
  public void setColorFilter(ColorFilter f){pen.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 final BroadcastReceiver charge=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){
   int n=BatteryLevel.percent(i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),i.getIntExtra(BatteryManager.EXTRA_SCALE,-1));
   boolean plugged=BatteryLevel.isPlugged(i.getIntExtra(BatteryManager.EXTRA_PLUGGED,0));
   batteryIcon.plugged=plugged;
   batteryIcon.invalidateSelf();
   battery.setText(n<0?"—":n+"%");
   String level=n<0?"Battery unavailable":"Battery "+n+" percent";
   battery.setContentDescription(plugged?level+", plugged in":level);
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
  registerReceiver(charge,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
  IntentFilter packages=new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
  packages.addDataScheme("package");
  registerReceiver(installed,packages);
 }
 protected void onPause(){cancelGlide();super.onPause();}
 protected void onStop(){unregisterReceiver(installed);unregisterReceiver(charge);super.onStop();}
 protected void onResume(){super.onResume();load();}
 protected void onNewIntent(Intent i){
  super.onNewIntent(i);
  if(!i.hasCategory(Intent.CATEGORY_HOME)&&!Intent.ACTION_MAIN.equals(i.getAction()))return;
  // Home always leaves the whole interaction. Back still unwinds one level.
  cancelGlide();dismissDialogs();
  closeSettings();
  pick(-1);
 }
 protected void onDestroy(){dismissDialogs();worker.shutdownNow();super.onDestroy();}
 void load(){
  int token=++generation;
  worker.execute(()->{
   ArrayList<Entry> next=new ArrayList<>();Set<String> ids=new HashSet<>();PackageManager pm=getPackageManager();
   for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
    ActivityInfo a=r.activityInfo;if(a.packageName.equals(getPackageName()))continue;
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
   Collections.sort(next,(a,b)->a.norm.compareTo(b.norm));
   runOnUiThread(()->{if(token==generation&&!isDestroyed()){all=next;ready=true;refresh();anchorBest();if(aliasPage!=null)aliasPage.appsChanged();}});
  });
 }
 void pick(int l){
  alias=null;
  list.keepPlace=false;letter=l;selected=null;favoritesLocked=edit=search=false;
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(field.getWindowToken(),0);
  field.setText("");field.clearFocus();refresh();list.setSelection(0);
 }
 void anchorBest(){
  if(search&&!list.keepPlace&&!display.isEmpty())list.setSelection(display.size()-1);
 }
 void updateGlobe(){
  boolean active=!field.getText().toString().trim().isEmpty();
  globe.setVisibility(active&&alias==null?VISIBLE:GONE);clear.setVisibility(active?VISIBLE:GONE);
 }
 class Magnifier extends View {
  final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
  Magnifier(int color){
   super(Home.this);
   ink.setColor(color);ink.setStyle(Paint.Style.STROKE);
   ink.setStrokeWidth(dp(2.5f));ink.setStrokeCap(Paint.Cap.ROUND);
   setFocusable(true);bg(this,Color.TRANSPARENT,24);
  }
  protected void onDraw(Canvas canvas){
   float x=getWidth()/2f-dp(2),y=getHeight()/2f-dp(2);
   canvas.drawCircle(x,y,dp(8),ink);
   canvas.drawLine(x+dp(6),y+dp(6),x+dp(12),y+dp(12),ink);
  }
 }
 Intent aliasIntent(Entry app,String url){
  return new Intent(Intent.ACTION_VIEW,Uri.parse(url))
   .addCategory(Intent.CATEGORY_BROWSABLE).setPackage(app.app.getPackageName());
 }
 void submitAlias(){
  String term=field.getText().toString().trim();
  if(alias==null||term.isEmpty()){focusSearch();return;}
  String url=prefs.getString("alias:"+alias.id,"");
  if(!AliasSearch.valid(url)){toast("Check the URL in Alias Search");return;}
  Intent intent=aliasIntent(alias,AliasSearch.expand(url,term));
  try{startActivity(intent);pick(letter);}
  catch(ActivityNotFoundException|SecurityException ex){
   toast(alias.name+" cannot open this link. Check its URL in Alias Search.");
  }
 }
 void styleSearchBar(){
  boolean scoped=alias!=null;
  String hint=edit?"Edit Favorites":scoped?"Search in "+alias.name:mode==0?"Search apps":"Search contacts";
  prompt.setText(hint);field.setHint(hint);
  boolean typing=search||scoped;
  prompt.setVisibility(typing?GONE:VISIBLE);field.setVisibility(typing?VISIBLE:GONE);
  bar.setBackground(shape(scoped?Color.WHITE:tint,26));
  int foreground=scoped?Color.BLACK:WHITE;
  field.setTextColor(foreground);field.setHintTextColor(scoped?Color.BLACK:0xffd7dbe2);
  clear.setTextColor(foreground);
  if(Build.VERSION.SDK_INT>=29&&field.getTextCursorDrawable()!=null)
   field.getTextCursorDrawable().mutate().setTint(foreground);
  toggle.setVisibility(scoped?GONE:VISIBLE);
  divider.setVisibility(scoped?GONE:VISIBLE);
  if(scoped)bindAppIcon(send,alias);
  else {send.setTag(null);send.setImageDrawable(null);}
  send.setVisibility(scoped?VISIBLE:GONE);
  send.setContentDescription(hint);
  updateGlobe();
 }
 void searchBrowser(){
  String term=field.getText().toString().trim();
  if(term.isEmpty())return;
  Uri url=Uri.parse("https://www.google.com/search").buildUpon().appendQueryParameter("q",term).build();
  Intent request=new Intent(Intent.ACTION_VIEW,url).addCategory(Intent.CATEGORY_BROWSABLE);
  // Resolve a generic web link first so a search app's verified link does not override the browser.
  Intent probe=new Intent(Intent.ACTION_VIEW,Uri.parse("https://example.invalid/")).addCategory(Intent.CATEGORY_BROWSABLE);
  ComponentName browser=probe.resolveActivity(getPackageManager());
  if(browser!=null&&!"android".equals(browser.getPackageName())){
   try{startActivity(new Intent(request).setPackage(browser.getPackageName()));return;}
   catch(ActivityNotFoundException|SecurityException ignored){}
  }
  launch(request);
 }
 // Keep the app filter independent of the text sent to a chosen app.
 void startAlias(Entry app){
  if(mode!=0||!AliasSearch.visible(app.app!=null,letter,edit,search,prefs.contains("alias:"+app.id)))return;
  boolean entering=alias==null;
  alias=app;selected=null;list.keepPlace=true;
  if(entering)field.setText("");
  refresh();focusSearch();
 }
 void restoreFilter(){
  // Suppress the normal filter watcher until the original text is back.
  field.setText(query);field.setSelection(field.length());
  alias=null;
 }
 void startSearch(){
  list.keepPlace=false;favoritesLocked=edit=false;search=true;selected=null;refresh();anchorBest();focusSearch();
 }
 void focusSearch(){
  field.requestFocus();
  field.post(()->{
   if(field.hasFocus()&&(search||alias!=null))
    ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(field,InputMethodManager.SHOW_IMPLICIT);
  });
 }
 void dismissShortcuts(){
  favoritesLocked=false;
  selected=null;
  refresh();
 }
 public void onBackPressed(){
  if(glideStart>=0){cancelGlide();consumedPull=true;return;}
  if(aliasPage!=null){aliasPage.back();return;}
  if(settingsPage.getVisibility()==VISIBLE){closeSettings();return;}
  if(selected!=null||favoritesLocked)dismissShortcuts();
  else if(alias!=null&&search){restoreFilter();refresh();}
  else if(edit||search||alias!=null)pick(letter);
  else if(letter>=0)pick(-1);
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void launch(Intent i){try{startActivity(i);}catch(RuntimeException ex){toast("No available app for this action");}}
 void openApp(Entry e){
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
  if(e.app!=null){
   switch(PanelState.appTap(edit,favoritesLocked,selected==null?null:selected.id,e.id)){
    case SELECT: selectApp(e);return;
    case DISMISS: dismissShortcuts();return;
    case STAR: star(e);return;
    case LAUNCH: openApp(e);return;
   }
  }
  if(edit){star(e);return;}
  if(search)list.keepPlace=true;
  selected=selected==e?null:e;refresh();
 }
 void star(Entry e){
  if(!PanelState.canStar(edit,favoritesLocked))return;
  SharedPreferences.Editor change=prefs.edit().putBoolean(e.id,!e.star()).putBoolean("usedFavorites",true);
  if(e.oldKeys!=null)for(String key:e.oldKeys)change.remove(key);
  change.apply();
  selected=null;refresh();
 }
 void refresh(){
  accent=mode==0?0xff91edba:0xff72deff;tint=mode==0?0xff20543d:0xff264f78;
  boolean[] dots=new boolean[GridSpec.HASH+1];shown.clear();
  String q=fold(query),digits=mode==1&&query.matches("[+0-9(). -]+")?query.replaceAll("[^0-9]",""):"";
  for(Entry e:all){
   if(e.type!=mode)continue;
   boolean favorite=e.star();if(favorite&&e.initial>=0&&e.initial<dots.length)dots[e.initial]=true;
   if(search){
    e.rank=SearchOrder.rank(mode,e.type,e.norm,e.phoneDigits,q,digits);
    if(e.type==1&&!digits.isEmpty()&&e.id.startsWith("tel:+")){
     int international=SearchOrder.rank(mode,e.type,e.norm,e.id.substring(5),q,digits);
     if(international>=0&&(e.rank<0||international<e.rank))e.rank=international;
    }
    if(e.rank>=0)shown.add(e);
   }else if(PanelState.matches(letter,e.initial,edit,favorite))shown.add(e);
  }
  if(search&&!q.isEmpty()){
   Comparator<Entry> byRank=(a,b)->Integer.compare(a.rank,b.rank);
   Collections.sort(shown,byRank);
  }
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
  display.clear();
  display.addAll(shown);
  if(search)Collections.reverse(display);
  LinearLayout.LayoutParams viewport=(LinearLayout.LayoutParams)list.getLayoutParams();
  viewport.height=search?0:ViewGroup.LayoutParams.WRAP_CONTENT;
  viewport.weight=search?1:0;
  list.setVisibility(display.isEmpty()?GONE:VISIBLE);
  list.restorePending=list.keepPlace;
  list.setVerticalScrollBarEnabled(search);
  list.setScrollBarStyle(View.SCROLLBARS_INSIDE_INSET);
  list.setStackFromBottom(search);
  for(int i=0;i<GridSpec.COUNT;i++){
   Key k=(Key)buttons[i];k.dot=i<dots.length&&dots[i];
   bg(k,i==letter?accent:0xff383c43,8);
   k.setTextColor(i==letter?0xff121616:WHITE);
   k.setSelected(i==letter);
   k.setContentDescription((i==GridSpec.HASH?"Numbers and symbols":k.getText())+(k.dot?", has favorites":""));
   k.invalidate();
  }
  styleSearchBar();
  toggle.setTextColor(accent);
  toggle.setContentDescription(edit?"Finish editing favorites":(mode==0?"Apps active. Switch to Contacts":"Contacts active. Switch to Apps")+". Hold to edit favorites");
  toggle.invalidate();
  header.removeAllViews();actions.removeAllViews();
  boolean need=mode==1&&!allowed();
  boolean displayHeader=alias==null&&PanelState.header(search,edit,need,letter,prefs.getBoolean("usedFavorites",false));
  header.setVisibility(displayHeader?VISIBLE:GONE);
  if(displayHeader){
   String title=need?"Contacts":search?(mode==0?"Apps":"Contacts"):edit?"Choose favorites":"Choose a letter";
   String sub=!ready?"Loading…":need?"Allow access to choose contacts":search?(shown.isEmpty()?"No matches":query.isEmpty()?"All "+(mode==0?"apps":"contacts")+" · "+shown.size():shown.size()+(shown.size()==1?" match":" matches")):edit?(letter<0?"Tap a letter to get started":shown.isEmpty()?"No matches for this letter":""):"Hold the Apps or Contacts icon to edit favorites";
   if(favoritesLocked){
    title="App shortcuts";
    sub="Press Back to choose favorites again";
   }
   LinearLayout titles=box(true);titles.setGravity(CENTER_VERTICAL);
   titles.addView(text(title,17,WHITE),-1,dp(26));
   if(!sub.isEmpty())titles.addView(text(sub,12,MUTED),-1,dp(21));
   grow(header,titles);
   if(need)header.addView(action("Allow",v->permission()),dp(70),dp(42));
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
  actions.setVisibility(selected==null?GONE:VISIBLE);keys.setVisibility(search?GONE:VISIBLE);root.requestLayout();adapter.notifyDataSetChanged();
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
  else if(!e.photoLoading&&!worker.isShutdown()){
   e.photoLoading=true;
   worker.execute(()->{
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
  setIcon(icon,icons.get(e.id));
  if(!icons.containsKey(e.id)&&loading.add(e.id)&&!worker.isShutdown())worker.execute(()->{
   Drawable img;
   try{img=getPackageManager().getActivityIcon(e.app);}
   catch(Exception ex){img=getPackageManager().getDefaultActivityIcon();}
   Drawable result=img;
   runOnUiThread(()->{
    if(isDestroyed())return;
    icons.put(e.id,result);loading.remove(e.id);
    setIcon(list.findViewWithTag(e.id),result);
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
 class Rows extends BaseAdapter {
  public int getCount(){return display.size();}
  public Object getItem(int i){return display.get(i);}
  public long getItemId(int i){return i;}
  public View getView(int i,View old,ViewGroup parent){
   Entry e=display.get(i);LinearLayout r=box(false);r.setTag(e);r.setPadding(dp(10),dp(6),dp(4),dp(6));r.setLayoutParams(new AbsListView.LayoutParams(-1,dp(62)));
   bg(r,e==selected?tint:ROW,16);
   if(e.type==0){
    r.addView(appIcon(e),dp(40),dp(40));
   }else{
    r.addView(contactAvatar(e),dp(40),dp(40));
   }
   LinearLayout lines=box(true);lines.setGravity(CENTER_VERTICAL);lines.setPadding(dp(12),0,dp(5),0);
   TextView name=text(e.name,16,WHITE);
   name.setAutoSizeTextTypeUniformWithConfiguration(dp(12),dp(16),1,android.util.TypedValue.COMPLEX_UNIT_PX);
   if(e.type==0){name.setSingleLine(false);name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);}
   lines.addView(name,-1,dp(e.type==0?48:26));
   if(e.type==1){
    TextView number=text(e.num,13,MUTED);
    number.setAutoSizeTextTypeUniformWithConfiguration(dp(10),dp(13),1,android.util.TypedValue.COMPLEX_UNIT_PX);
    lines.addView(number,-1,dp(22));
   }
   grow(r,lines);
   OnLongClickListener shortcuts=e.app==null?null:v->{
    if(!favoritesLocked&&selected!=null&&selected.id.equals(e.id))dismissShortcuts();
    else selectApp(e);
    return true;
   };
   if(e.contactUri!=null)r.setOnLongClickListener(v->{
    launch(new Intent(Intent.ACTION_VIEW,e.contactUri));
    return true;
   });
   else if(shortcuts!=null)r.setOnLongClickListener(shortcuts);
   if(edit){
    boolean favorite=e.star();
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
   if(AliasSearch.visible(e.app!=null,letter,edit,search,prefs.contains("alias:"+e.id))){
    Magnifier button=new Magnifier(Color.WHITE);
    button.setContentDescription("Search in "+e.name);
    button.setOnClickListener(v->startAlias(e));
    r.addView(button,dp(48),dp(48));
   }
   r.setOnClickListener(v->open(e));
   return r;
  }
 };
}
