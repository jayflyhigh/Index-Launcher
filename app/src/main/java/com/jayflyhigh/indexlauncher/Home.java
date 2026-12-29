package com.jayflyhigh.indexlauncher;
import android.app.*;
import java.io.IOException;
import android.content.*;
import android.content.pm.*;
import android.database.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.ContactsContract.CommonDataKinds.Phone;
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
 LinearLayout root,clock,header,actions,bar,settings;
 FrameLayout safe,panel;
 WallpaperView wallpaper;
 LinearLayout results;
 TextView choosePhoto,clearPhoto;
 ScrollView settingsPage;
 static final int PHOTO=312;
 static final ExecutorService photoWorker=Executors.newSingleThreadExecutor();
 int photoToken;
 boolean hasImage;
 Pad keys;
 View globe;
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
    String id=((Entry)row.getTag()).id;
    if(id==null)continue;
    boolean held=selected!=null&&id.equals(selected.id);
    if(!held&&fallback>=0)continue;
    for(int i=0;i<shown.size();i++){
     if(!id.equals(shown.get(i).id))continue;
     int position=SearchOrder.index(true,shown.size(),i);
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
   if(keepPlace&&(restorePending||height!=previousHeight))restorePlace(height);
   previousHeight=height;restorePending=false;
   super.onLayout(changed,l,t,r,b);
  }
 }
 TextView[] buttons=new TextView[GridSpec.COUNT];
 SharedPreferences prefs;
 ExecutorService worker=Executors.newSingleThreadExecutor();
 ArrayList<Entry> all=new ArrayList<>(),shown=new ArrayList<>();
 Map<String,Drawable> icons=new HashMap<>();
 Set<String> loading=new HashSet<>();
 Entry selected;
 String query="";
 int generation;
 boolean ready;
 class Entry {
  String name,original,id,num,norm;
  ComponentName app;
  int type,initial,rank;String phoneDigits;
  Entry(String n,String phone,ComponentName a){
   name=n.trim();app=a;num=phone;phoneDigits=a==null?phone.replaceAll("[^0-9]",""):"";type=a==null?1:0;
   id=a==null?"tel:"+phone:"app:"+a.flattenToString();
   original=name;
   if(app!=null)name=SearchOrder.displayName(original,prefs.getString("rename:"+id,""));
   norm=fold(name);initial=PanelState.initial(name,norm);
  }
  boolean star(){return prefs.getBoolean(id,false);}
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
 void shortcutButton(TextView button){
  button.setTextSize(13);
  button.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  bg(button,tint,11);
  button.setBackground(new InsetDrawable(button.getBackground(),0,dp(6),0,dp(6)));
  button.setPadding(dp(3),0,dp(3),0);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);
  if(actions.getChildCount()>0)p.leftMargin=dp(10);
  actions.addView(button,p);
 }
 FrameLayout resizeTools;
 float topGap,bottomGap;
 int resizeRoom;
 boolean resizing;
 final Pull pull=new Pull();
 boolean consumedPull,lettersVisible;
 public boolean dispatchTouchEvent(MotionEvent ev){
  int a=ev.getActionMasked();
  if(resizing){
   if(a==MotionEvent.ACTION_DOWN){
    Rect frame=new Rect();
    panel.getGlobalVisibleRect(frame);
    if(!frame.contains((int)ev.getRawX(),(int)ev.getRawY()))finishResize();
   }
   if(resizing)return super.dispatchTouchEvent(ev);
  }
  if(a==MotionEvent.ACTION_DOWN){
   consumedPull=false;pull.reset();
   if(!search&&root.getVisibility()==VISIBLE&&ev.getY()>=safe.getPaddingTop()){
    Rect area=new Rect();
    boolean inList=list.getGlobalVisibleRect(area)&&area.contains((int)ev.getRawX(),(int)ev.getRawY());
    // Route by the starting point, including the gaps between letter keys.
    boolean onPad=keys.getGlobalVisibleRect(area)&&area.contains((int)ev.getRawX(),(int)ev.getRawY());
    if(onPad||(!edit&&(!inList||!list.canScrollVertically(-1))))
     pull.start(ev.getX(),ev.getY(),lettersVisible,onPad);
   }
  }
  if(consumedPull)return true;
  if(a==MotionEvent.ACTION_CANCEL||ev.getPointerCount()!=1||search||root.getVisibility()!=VISIBLE)pull.reset();
  Pull.Action gesture=Pull.Action.NONE;
  if(a==MotionEvent.ACTION_MOVE||a==MotionEvent.ACTION_UP)
   gesture=pull.move(ev.getX(),ev.getY(),ViewConfiguration.get(this).getScaledTouchSlop(),dp(44));
  if(gesture!=Pull.Action.NONE){
   consumedPull=true;
   MotionEvent cancel=MotionEvent.obtain(ev);cancel.setAction(MotionEvent.ACTION_CANCEL);
   super.dispatchTouchEvent(cancel);cancel.recycle();
   if(gesture==Pull.Action.SHADE)openShade();
   else setLettersVisible(gesture==Pull.Action.SHOW);
   return true;
  }
  if(a==MotionEvent.ACTION_UP)pull.reset();
  return super.dispatchTouchEvent(ev);
 }
 void setLettersVisible(boolean visible){
  lettersVisible=visible;
  if(visible)refresh();else pick(-1);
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
  new AlertDialog.Builder(this).setTitle("Swipe down for notifications")
   .setMessage("To open notifications on this device, enable Index Launcher swipe down in Accessibility settings. This optional service only opens the shade. It does not read your screen or notifications.")
   .setNegativeButton("Cancel",null).setPositiveButton("Open settings",(d,w)->launch(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))).show();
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
  topGap=prefs.getFloat("wallTop",0);
  bottomGap=prefs.getFloat("wallBottom",0);
  safe=new FrameLayout(this);safe.setBackgroundColor(0xff0a0b0d);
  root=new LinearLayout(this){
   protected void onMeasure(int ws,int hs){
    int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);
    int keyGap=((LinearLayout.LayoutParams)keys.getLayoutParams()).topMargin;
    int reserve=Math.min(keyGap+dp(62+68+(selected==null?0:48)),h/2);
    GridSpec old=keys.spec;keys.spec=new GridSpec(w,Math.max(0,h-reserve),dp(6),dp(56));
    if(old==null||old.shortcutHeight!=keys.spec.shortcutHeight||old.keyHeight!=keys.spec.keyHeight||old.size!=keys.spec.size||old.gap!=keys.spec.gap)keys.forceLayout();
    clock.setVisibility(!edit&&!search&&h-keys.spec.padHeight(lettersVisible)-keyGap>=dp(220)?VISIBLE:GONE);
    // Reserve the clock, gap and keys before sizing the wallpaper.
    boolean showClock=clock.getVisibility()==VISIBLE;
    resizeRoom=showClock&&wallpaper.getVisibility()==VISIBLE
      ?PanelState.resizeRoom(h,keys.spec.padHeight(lettersVisible),clock.getLayoutParams().height,keyGap,dp(152)):0;
    int top=Math.round(resizeRoom*topGap);
    int bottom=Math.min(resizeRoom-top,Math.round(resizeRoom*bottomGap));
    setPadding(0,showClock?top:dp(6),0,0);
    ((LinearLayout.LayoutParams)panel.getLayoutParams()).bottomMargin=bottom;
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
  TextClock time=new TextClock(this);
  time.setFormat12Hour("h:mm a");time.setFormat24Hour("HH:mm");
  time.setTypeface(Typeface.create("sans-serif-medium",0));
  addClockItem(time,START,WHITE,16,30);
  TextClock date=new TextClock(this);
  date.setFormat12Hour("EEE, MMM d");date.setFormat24Hour("EEE, MMM d");
  addClockItem(date,CENTER_HORIZONTAL,MUTED,14,40);
  battery=text("—",14,WHITE);
  batteryIcon.setBounds(0,0,dp(22),dp(12));
  battery.setCompoundDrawablePadding(dp(6));
  battery.setCompoundDrawablesRelative(null,null,batteryIcon,null);
  addClockItem(battery,END,WHITE,14,30);
  root.addView(clock,-1,dp(24));
  panel=new FrameLayout(this);
  panel.setBackground(shape(0xff14171c,20));panel.setClipToOutline(true);
  GradientDrawable border=shape(Color.TRANSPARENT,20);
  border.setStroke(dp(1),0xff606873);panel.setForeground(border);
  grow(root,panel);
  wallpaper=new WallpaperView();
  wallpaper.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  panel.addView(wallpaper,-1,-1);
  results=box(true);results.setGravity(BOTTOM);results.setPadding(dp(9),dp(5),dp(9),dp(9));
  panel.addView(results,-1,-1);
  resizeTools=new FrameLayout(this);
  resizeTools.setVisibility(GONE);
  resizeTools.setOnClickListener(v->finishResize());
  resizeTools.setBackgroundColor(0x33000000);
  panel.addView(resizeTools,-1,-1);
  addHandle(true);addHandle(false);
  LinearLayout controls=box(false);
  controls.addView(action("Reset",v->{topGap=bottomGap=0;root.requestLayout();saveFrame();}),dp(80),dp(48));
  LinearLayout.LayoutParams done=lp(dp(80),dp(48));done.leftMargin=dp(10);
  controls.addView(action("Done",v->finishResize()),done);
  resizeTools.addView(controls,new FrameLayout.LayoutParams(-2,-2,CENTER));
  header=box(false);results.addView(header,-1,dp(62));
  list=new ResultList();list.setDivider(new ColorDrawable(0));list.setDividerHeight(dp(7));list.setVerticalScrollBarEnabled(false);list.setAdapter(adapter);
  results.addView(list,-1,-2);
  list.addOnLayoutChangeListener((v,l,t,r,bottom,ol,ot,or,ob)->{
   if(search&&selected==null&&bottom-t!=ob-ot)list.post(this::anchorBest);
  });
  actions=box(false);actions.setPadding(dp(4),0,dp(4),0);root.addView(actions,-1,dp(48));
  bar=box(false);bg(bar,TILE,16);field=new EditText(this);field.setSingleLine();field.setTextSize(16);field.setTextColor(WHITE);field.setHintTextColor(0xffd7dbe2);field.setBackground(null);field.setPadding(dp(14),0,0,0);field.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI);grow(bar,field);
  field.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}public void afterTextChanged(Editable e){query=e.toString().trim();updateGlobe();if(search){list.keepPlace=false;selected=null;refresh();anchorBest();}}});
  field.setOnEditorActionListener((v,id,e)->{if(!shown.isEmpty())open(shown.get(0));return true;});
  TextView clear=text("×",25,WHITE);clear.setGravity(CENTER);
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
  LinearLayout.LayoutParams searchLayout=lp(-1,dp(52));
  searchLayout.topMargin=dp(12);
  root.addView(bar,searchLayout);
  keys=new Pad();
  LinearLayout.LayoutParams keyLayout=lp(-1,-2);
  keyLayout.topMargin=dp(6);
  root.addView(keys,keyLayout);
  for(int i=0;i<GridSpec.COUNT;i++){

   final int j=GridSpec.idAt(i);TextView k=buttons[j]=new Key(j);k.setGravity(CENTER);k.setTextSize(17);k.setOnClickListener(v->{
    if(j<=GridSpec.HASH)pick(PanelState.tapLetter(letter,j));
    else if(j==GridSpec.SEARCH)startSearch();
    else if(j==GridSpec.TOGGLE){
     mode=GridSpec.nextMode(mode);
     prefs.edit().putInt("mode",mode).apply();
     pick(letter);
     if(mode==1&&!allowed())permission();
    }
   });
   if(j<=GridSpec.HASH){
    k.setText(j==GridSpec.HASH?"#":""+(char)(65+j));
    k.setOnLongClickListener(v->{pick(j);edit=true;refresh();return true;});
   }
   keys.addView(k,new ViewGroup.LayoutParams(-2,-2));
  }
  OnLongClickListener hold=v->{
   if(search)return false;
   if(edit){pick(letter);return true;}
   if((v==results||v==header)&&wallpaper.getVisibility()==VISIBLE){
    if(resizeRoom==0){toast("More screen height is needed to resize");return true;}
    pull.reset();resizing=true;
    results.setVisibility(INVISIBLE);resizeTools.setVisibility(VISIBLE);
    return true;
   }
   openSettings();return true;
  };
  for(View v:new View[]{root,results,clock,header,keys,safe}){
   v.setOnLongClickListener(hold);
   v.setOnClickListener(t->{
    if(edit){pick(letter);return;}
    if(t==results&&!search&&letter<0&&!hasImage)chooseImage();
   });
  }
  settings=box(true);settings.setPadding(0,dp(6),0,0);
  LinearLayout top=box(false);
  TextView title=text("Launcher settings",22,WHITE);grow(top,title);
  top.addView(action("Done",v->closeSettings()),dp(78),dp(44));
  settings.addView(top,-1,dp(78));
  Switch status=new Switch(this);status.setText("Show status bar");status.setTextSize(17);
  status.setTextColor(WHITE);status.setChecked(prefs.getBoolean("showStatus",true));
  status.setPadding(dp(18),0,dp(18),0);bg(status,TILE,16);
  status.setOnCheckedChangeListener((button,on)->{prefs.edit().putBoolean("showStatus",on).apply();applyStatus();});
  settings.addView(status,-1,dp(68));
  TextView caption=text("Wallpaper",17,WHITE);caption.setGravity(START|BOTTOM);
  settings.addView(caption,-1,dp(48));
  settings.addView(text("Inside the frame above the alphabet",13,MUTED),-1,dp(34));
  choosePhoto=action("Choose image",v->chooseImage());
  clearPhoto=action("Remove wallpaper",v->photo(null,true));
  settings.addView(choosePhoto,-1,dp(52));
  LinearLayout.LayoutParams clearLp=lp(-1,dp(48));clearLp.topMargin=dp(10);
  settings.addView(clearPhoto,clearLp);clearPhoto.setVisibility(GONE);
  settingsPage=new ScrollView(this);settingsPage.addView(settings,-1,-2);
  settingsPage.setVisibility(GONE);safe.addView(settingsPage,-1,-1);
  setContentView(safe);refresh();safe.post(this::applyStatus);photo(null,false);
 }
 void chooseImage(){
  Intent get=new Intent(Intent.ACTION_GET_CONTENT).setType("image/*");
  Intent gallery=new Intent(Intent.ACTION_PICK).setDataAndType(
    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,"image/*");
  Intent files=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
  Intent chooser=Intent.createChooser(get,"Choose wallpaper from");
  chooser.putExtra(Intent.EXTRA_ALTERNATE_INTENTS,new Intent[]{gallery,new Intent(Intent.ACTION_PICK).setType("image/*"),files});
  try{startActivityForResult(chooser,PHOTO);}
  catch(ActivityNotFoundException|SecurityException e){
   try{startActivityForResult(files,PHOTO);}
   catch(ActivityNotFoundException|SecurityException unavailable){toast("No image picker available");}
  }
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request!=PHOTO||result!=RESULT_OK)return;
  Uri uri=data==null?null:data.getData();
  ClipData clip=data==null?null:data.getClipData();
  if(uri==null&&clip!=null&&clip.getItemCount()>0)uri=clip.getItemAt(0).getUri();
  if(uri==null||!ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())){
   toast("Unable to read image. Try another gallery or Files.");
   return;
  }
  photo(uri,false);
 }
 void photo(Uri uri,boolean remove){
  int token=++photoToken;
  if(uri!=null||remove){choosePhoto.setText("Updating…");choosePhoto.setEnabled(false);clearPhoto.setEnabled(false);}
  photoWorker.execute(()->{
   Bitmap next=null;boolean failed=false;
   try{
    if(remove)PanelImage.remove(this);
    else next=uri==null?PanelImage.load(this):PanelImage.save(this,uri);
   }catch(IOException|RuntimeException|OutOfMemoryError ex){failed=true;}
   Bitmap image=next;boolean error=failed;
   runOnUiThread(()->{
    if(isDestroyed()||token!=photoToken)return;
    if(error)toast("Unable to load wallpaper. Try another image.");
    else{
     wallpaper.setImageBitmap(image);hasImage=image!=null;
     if(uri!=null||remove)closeSettings();
     updatePanel();
    }
    choosePhoto.setEnabled(true);clearPhoto.setEnabled(true);
    choosePhoto.setText(hasImage?"Change image":"Choose image");
    clearPhoto.setVisibility(hasImage?VISIBLE:GONE);
   });
  });
 }
 // Keep the top of the photo fixed as the frame changes height.
 class WallpaperView extends ImageView {
  final Matrix transform=new Matrix();
  WallpaperView(){super(Home.this);setScaleType(ScaleType.MATRIX);}
  @Override public void setImageBitmap(Bitmap image){
   super.setImageBitmap(image);
   fitTop();
  }
  @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
   super.onSizeChanged(w,h,oldW,oldH);
   fitTop();
  }
  void fitTop(){
   Drawable image=getDrawable();
   if(image==null||getWidth()==0||getHeight()==0)return;
   int w=image.getIntrinsicWidth(),h=image.getIntrinsicHeight();
   if(w<=0||h<=0)return;
   float scale=PanelState.coverScale(w,h,getWidth(),getHeight());
   transform.setScale(scale,scale);
   transform.postTranslate((getWidth()-w*scale)/2f,0);
   setImageMatrix(transform);
  }
 }
 void saveFrame(){
  prefs.edit().putFloat("wallTop",topGap).putFloat("wallBottom",bottomGap).apply();
 }
 void finishResize(){
  if(!resizing)return;
  resizing=false;saveFrame();
  resizeTools.setVisibility(GONE);results.setVisibility(VISIBLE);
 }
 void addHandle(boolean top){
  FrameLayout handle=new FrameLayout(this);
  handle.setContentDescription(top?"Drag top edge":"Drag bottom edge");
  View grip=new View(this);
  GradientDrawable pill=shape(WHITE,5);pill.setStroke(dp(2),0xff252930);
  grip.setBackground(pill);
  handle.addView(grip,new FrameLayout.LayoutParams(dp(68),dp(9),CENTER));
  resizeTools.addView(handle,new FrameLayout.LayoutParams(-1,dp(48),top?TOP:BOTTOM));
  handle.setOnTouchListener(new View.OnTouchListener(){
   float startY,initial;
   public boolean onTouch(View v,MotionEvent e){
    switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:
      startY=e.getRawY();initial=top?topGap:bottomGap;break;
     case MotionEvent.ACTION_MOVE:
     case MotionEvent.ACTION_UP:
      float value=PanelState.drag(initial,top?bottomGap:topGap,e.getRawY()-startY,resizeRoom,top);
      if(top)topGap=value;else bottomGap=value;
      root.requestLayout();
      if(e.getActionMasked()==MotionEvent.ACTION_UP)saveFrame();
      break;
     case MotionEvent.ACTION_CANCEL:
      if(top)topGap=initial;else bottomGap=initial;
      root.requestLayout();break;
    }
    return true;
   }
  });
 }
 void updatePanel(){
  boolean showImage=PanelState.wallpaper(hasImage,search,edit,shown.isEmpty());
  if(!showImage)finishResize();
  wallpaper.setVisibility(showImage?VISIBLE:GONE);
  header.setBackground(showImage?shape(0xe6101318,14):null);
  int inset=showImage?dp(8):0;header.setPadding(inset,0,inset,0);
 }
 void openSettings(){
  if(edit)pick(letter);
  settingsPage.scrollTo(0,0);
  settingsPage.setVisibility(VISIBLE);
  root.setVisibility(GONE);
 }
 void closeSettings(){settingsPage.setVisibility(GONE);root.setVisibility(VISIBLE);safe.requestApplyInsets();}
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
    float font=Math.min(dp(19),Math.min(spec.size*.5f,spec.keyHeight*.58f));
    if(key.getTextSize()!=font)key.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,font);
    key.measure(MeasureSpec.makeMeasureSpec(spec.width(i),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(spec.heightAt(i),MeasureSpec.EXACTLY));
   }
   setMeasuredDimension(MeasureSpec.getSize(ws),spec.padHeight(lettersVisible));
  }
  protected void onLayout(boolean changed,int l,int t,int r,int b){
   for(int i=0;i<buttons.length;i++){
    if(getChildAt(i).getVisibility()==GONE)continue;
    int x=spec.x(i),y=lettersVisible?spec.y(i):0;
    getChildAt(i).layout(x,y,x+spec.width(i),y+spec.heightAt(i));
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
   if(pos==GridSpec.SEARCH){
    p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
    p.setTextSize(18);
    float start=24-(p.measureText("Search")+29)/2;
    p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.6f);
    c.drawCircle(start+9,22,7.5f,p);c.drawLine(start+14.5f,27.5f,start+20,33,p);
    p.setStyle(Paint.Style.FILL);
    c.drawText("Search",start+29,24-(p.ascent()+p.descent())/2,p);
   }else if(mode==0){
    for(int x=14;x<35;x+=12)for(int y=14;y<35;y+=12)c.drawRoundRect(x,y,x+8,y+8,2,2,p);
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
 void addClockItem(TextView v,int alignment,int color,int maxSize,int weight){
  v.setSingleLine(true);v.setEllipsize(TextUtils.TruncateAt.END);v.setIncludeFontPadding(false);
  v.setGravity(CENTER_VERTICAL|alignment);v.setTextColor(color);
  v.setAutoSizeTextTypeUniformWithConfiguration(dp(10),Math.max(dp(10)+1,dp(maxSize)),1,android.util.TypedValue.COMPLEX_UNIT_PX);
  clock.addView(v,new LinearLayout.LayoutParams(0,-1,weight));
 }
 TextView battery;
 final BatteryIcon batteryIcon=new BatteryIcon();
 class BatteryIcon extends Drawable {
  Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
  int percent=-1;
  public void draw(Canvas canvas){
   canvas.save();canvas.scale(getBounds().width()/22f,getBounds().height()/12f);
   pen.setColor(MUTED);pen.setStrokeWidth(1.4f);pen.setStyle(Paint.Style.STROKE);
   canvas.drawRoundRect(1,1,19,11,2,2,pen);
   pen.setStyle(Paint.Style.FILL);canvas.drawRoundRect(20,4,22,8,1,1,pen);
   pen.setColor(percent<=15?0xffffa499:0xffb8edac);
   if(percent>0)canvas.drawRoundRect(3,3,3+14*percent/100f,9,1,1,pen);
   canvas.restore();
  }
  public void setAlpha(int a){pen.setAlpha(a);}
  public void setColorFilter(ColorFilter f){pen.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 final BroadcastReceiver charge=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){
   int n=BatteryLevel.percent(i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),i.getIntExtra(BatteryManager.EXTRA_SCALE,-1));
   batteryIcon.percent=n;batteryIcon.invalidateSelf();
   battery.setText(n<0?"—":n+"%");
   battery.setContentDescription(n<0?"Battery unavailable":"Battery "+n+" percent");
  }
 };
 protected void onStart(){
  super.onStart();
  registerReceiver(charge,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
 }
 protected void onStop(){unregisterReceiver(charge);super.onStop();}
 protected void onResume(){super.onResume();load();}
 protected void onNewIntent(Intent i){super.onNewIntent(i);if(i.hasCategory(Intent.CATEGORY_HOME)){closeSettings();setLettersVisible(false);}}
 protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
 void load(){
  int token=++generation;
  worker.execute(()->{
   ArrayList<Entry> next=new ArrayList<>();Set<String> ids=new HashSet<>();PackageManager pm=getPackageManager();
   for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
    ActivityInfo a=r.activityInfo;if(a.packageName.equals(getPackageName()))continue;
    ComponentName cn=new ComponentName(a.packageName,a.name);
    if(ids.add(cn.flattenToString()))next.add(new Entry(r.loadLabel(pm).toString(),"",cn));
   }
   if(allowed())try(Cursor c=getContentResolver().query(Phone.CONTENT_URI,new String[]{Phone.DISPLAY_NAME,Phone.NUMBER},null,null,null)){
    while(c!=null&&c.moveToNext()){
     String n=c.getString(0),p=c.getString(1);if(TextUtils.isEmpty(p))continue;
     if(ids.add(p))next.add(new Entry(TextUtils.isEmpty(n)?p:n,p,null));
    }
   }catch(RuntimeException e){runOnUiThread(()->toast("Contacts could not be loaded"));}
   Collections.sort(next,(a,b)->a.norm.compareTo(b.norm));
   runOnUiThread(()->{if(token==generation&&!isDestroyed()){all=next;ready=true;refresh();anchorBest();}});
  });
 }
 void pick(int l){
  finishResize();
  list.keepPlace=false;letter=l;selected=null;edit=search=false;
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(field.getWindowToken(),0);
  field.setText("");field.clearFocus();refresh();list.setSelection(0);
 }
 void anchorBest(){
  if(search&&!list.keepPlace&&!shown.isEmpty())list.setSelection(shown.size()-1);
 }
 void updateGlobe(){
  boolean active=!query.isEmpty();
  globe.setEnabled(active);globe.setAlpha(active?1f:.42f);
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
 void startSearch(){
  field.setHint(mode==0?"Search apps":"Search contacts or numbers");
  list.keepPlace=false;edit=false;search=true;selected=null;refresh();anchorBest();focusSearch();
 }
 void focusSearch(){
  field.requestFocus();
  field.post(()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(field,InputMethodManager.SHOW_IMPLICIT));
 }
 public void onBackPressed(){if(resizing){finishResize();return;}if(settingsPage.getVisibility()==VISIBLE){closeSettings();return;}if(selected!=null){selected=null;refresh();}else if(edit||search)pick(letter);else if(letter>=0)pick(-1);else if(lettersVisible)setLettersVisible(false);}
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
  dialog.show();
 }
 void saveName(Entry app,String value){
  String name=SearchOrder.displayName(app.original,value);
  String key="rename:"+app.id;
  if(name.equals(app.original))prefs.edit().remove(key).apply();
  else prefs.edit().putString(key,name).apply();
  selected=null;
  if(!search&&app.star())letter=PanelState.initial(name,fold(name));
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
 void open(Entry e){
  if(edit){star(e);return;}
  if(e.app!=null){
   if(selected!=null){selected=null;refresh();}
   openApp(e);return;
  }
  selected=selected==e?null:e;refresh();
 }
 void star(Entry e){prefs.edit().putBoolean(e.id,!e.star()).putBoolean("usedFavorites",true).apply();selected=null;refresh();}
 void refresh(){
  accent=mode==0?0xffb8edac:0xffb1caff;tint=mode==0?0xff36553e:0xff354e75;
  boolean[] dots=new boolean[GridSpec.HASH+1];shown.clear();
  String q=fold(query),digits=mode==1&&query.matches("[+0-9(). -]+")?query.replaceAll("[^0-9]",""):"";
  for(Entry e:all){
   if(e.type!=mode)continue;
   boolean favorite=e.star();if(favorite&&e.initial>=0&&e.initial<dots.length)dots[e.initial]=true;
   if(search){
    e.rank=SearchOrder.rank(mode,e.type,e.norm,e.phoneDigits,q,digits);
    if(e.rank>=0)shown.add(e);
   }else if(PanelState.matches(letter,e.initial,edit,favorite))shown.add(e);
  }
  if(search&&!q.isEmpty())Collections.sort(shown,(a,b)->Integer.compare(a.rank,b.rank));
  // Reloading packages creates new entries. Drop selections that disappeared.
  if(selected!=null&&!shown.contains(selected)){
   String id=selected.id;selected=null;
   for(Entry item:shown)if(item.id.equals(id)){selected=item;break;}
  }
  if(shown.isEmpty())list.keepPlace=false;
  list.restorePending=list.keepPlace;
  list.setStackFromBottom(search);
  for(int i=0;i<GridSpec.COUNT;i++){
   Key k=(Key)buttons[i];k.dot=i<dots.length&&dots[i];
   k.setVisibility(lettersVisible||i==GridSpec.SEARCH?VISIBLE:GONE);
   boolean active=i==GridSpec.TOGGLE;
   boolean bright=i==GridSpec.SEARCH||i==letter;
   bg(k,active?tint:bright?accent:TILE,7);
   k.setTextColor(active?accent:bright?0xff121616:k.dot?WHITE:0xffe8ebf0);
   k.setSelected(i==letter);
   k.setContentDescription(i==GridSpec.TOGGLE?(mode==0?"Apps active. Switch to Contacts":"Contacts active. Switch to Apps"):
     i==GridSpec.SEARCH?(mode==0?"Search apps":"Search contacts"):(i==GridSpec.HASH?"Numbers and symbols":k.getText())+(k.dot?", has favorites":""));
   k.invalidate();
  }
  header.removeAllViews();actions.removeAllViews();
  boolean need=mode==1&&!allowed();
  boolean displayHeader=(lettersVisible||search)&&PanelState.header(search,edit,need,letter,prefs.getBoolean("usedFavorites",false));
  header.setVisibility(displayHeader?VISIBLE:GONE);
  if(displayHeader){
   String title=need?"Contacts":search?(mode==0?"Apps":"Contacts"):edit?"Choose favorites":"Choose a letter";
   String sub=!ready?"Loading…":need?"Allow access to choose contacts":search?(shown.isEmpty()?"No matches":query.isEmpty()?"All "+(mode==0?"apps":"contacts")+" · "+shown.size():shown.size()+(shown.size()==1?" match":" matches")):edit?(shown.isEmpty()?"No matches for this letter":""):"Tap a letter or hold it to edit favorites";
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
   TextView wa=action("WhatsApp",v->launch(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/"+international)).setPackage("com.whatsapp")));wa.setTextColor(0xff61dc93);shortcutButton(wa);
  }
  actions.setVisibility(selected==null?GONE:VISIBLE);bar.setVisibility(search?VISIBLE:GONE);keys.setVisibility(search?GONE:VISIBLE);root.requestLayout();adapter.notifyDataSetChanged();
 }
 BaseAdapter adapter=new BaseAdapter(){
  public int getCount(){return shown.size();}
  public Entry getItem(int i){return shown.get(SearchOrder.index(search,shown.size(),i));}
  public long getItemId(int i){return i;}
  public View getView(int i,View old,ViewGroup parent){
   Entry e=getItem(i);LinearLayout r=box(false);r.setTag(e);r.setPadding(dp(10),dp(6),dp(4),dp(6));r.setLayoutParams(new AbsListView.LayoutParams(-1,dp(62)));bg(r,e==selected?tint:ROW,15);
   if(e.type==0){
    ImageView icon=new ImageView(Home.this);icon.setTag(e.id);icon.setImageDrawable(icons.get(e.id));r.addView(icon,dp(40),dp(40));
    if(!icons.containsKey(e.id)&&loading.add(e.id)&&!worker.isShutdown())worker.execute(()->{
     Drawable img;try{img=getPackageManager().getActivityIcon(e.app);}catch(Exception ex){img=getPackageManager().getDefaultActivityIcon();}
     Drawable result=img;runOnUiThread(()->{if(!isDestroyed()){icons.put(e.id,result);loading.remove(e.id);
      // Avoid detaching a row in the middle of a tap when an icon arrives.
      ImageView visibleIcon=list.findViewWithTag(e.id);
      if(visibleIcon!=null)visibleIcon.setImageDrawable(result);}});
    });
   }else{
    TextView avatar=text(e.name.isEmpty()?"?":e.name.substring(0,e.name.offsetByCodePoints(0,1)),18,accent);avatar.setGravity(CENTER);avatar.setBackground(shape(tint,22));r.addView(avatar,dp(40),dp(40));
   }
   LinearLayout lines=box(true);lines.setGravity(CENTER_VERTICAL);lines.setPadding(dp(12),0,0,0);lines.addView(text(e.name,16,WHITE),-1,dp(24));if(e.type==1)lines.addView(text(e.num,13,MUTED),-1,dp(20));grow(r,lines);
   if(edit){
    boolean favorite=e.star();
    TextView star=action(favorite?"★":"☆",v->star(e));
    star.setTextSize(23);star.setTextColor(favorite?accent:MUTED);star.setBackground(null);
    star.setContentDescription((favorite?"Remove favorite ":"Favorite ")+e.name);
    r.addView(star,dp(48),dp(48));
   }
   r.setOnClickListener(v->open(e));
   if(e.app!=null&&!edit)r.setOnLongClickListener(v->{
    if(search)list.keepPlace=true;
    selected=selected==e?null:e;
    refresh();
    if(!search&&selected!=null)list.post(()->{
     if(selected==e&&i>=list.getLastVisiblePosition())list.setSelectionFromTop(i,Math.max(0,list.getHeight()-dp(62)));
    });
    return true;
   });
   return r;
  }
 };
}
