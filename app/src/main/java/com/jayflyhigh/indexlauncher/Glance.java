package com.jayflyhigh.indexlauncher;

import android.app.*;
import android.animation.ValueAnimator;
import android.os.BatteryManager;
import android.text.format.DateFormat;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.service.notification.NotificationListenerService;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import java.util.*;
import static android.view.View.*;

final class Glance extends BaseAdapter {
 private static final int MINT=0xff92f5be;
 private final Home h;
 final LinearLayout panel;
 private final TextView count,setting,empty,alarm,chargeTime;
 private final ImageButton bell;
 boolean opened;
 float reveal;
 private ValueAnimator slide;
 private final ListView cards;
 private final ArrayList<StatusBarNotification> items=new ArrayList<>();
 private final LruCache<String,AppInfo> appInfo=new LruCache<>(32);
 private boolean pending;
 private final Runnable update=()->{pending=false;render(true);};
 private final Runnable refreshTime=()->{updateInfo();render(false);};
 private final Runnable changed=this::schedule;
 private boolean active,access;
 private String expanded,animateKey;
 private int dp(int n){return h.dp(n);}
 private boolean themed(){return h.spacedTheme();}
 private boolean settingsOpen(){return h.settingsPage!=null&&h.settingsPage.getVisibility()==VISIBLE;}
 private void addCardAction(LinearLayout actions,TextView button){
  if(!themed()){h.grow(actions,button);return;}
  LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,-1,1);
  if(actions.getChildCount()>0)cell.leftMargin=dp(6);
  actions.addView(button,cell);
 }
 private TextView button(String label,OnClickListener click){
  TextView b=h.action(label,click);b.setTextColor(h.theme.foreground(MINT));b.setTextSize(13);
  h.bg(b,0xeb192522,20);
  if(themed()){
   b.setTypeface(Typeface.DEFAULT);
   b.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   b.setPadding(dp(6),dp(2),dp(6)+h.themeShadow(20),dp(2)+h.themeShadow(20));
  }else b.setPadding(dp(12),0,dp(12),0);
  return b;
 }
 Glance(Home home){
  h=home;
  panel=h.box(true);panel.setVisibility(GONE);panel.setClickable(true);
  if(android.os.Build.VERSION.SDK_INT>=28)panel.setAccessibilityPaneTitle("At a glance");
  LinearLayout info=h.box(false);
  alarm=h.text("No alarm set",14,h.MUTED);
  Drawable alarmIcon=new AlarmIcon();
  alarmIcon.setBounds(0,0,dp(15),dp(15));
  alarm.setCompoundDrawablesRelative(alarmIcon,null,null,null);alarm.setCompoundDrawablePadding(dp(4));
  TextClock year=new TextClock(h);year.setFormat12Hour("yyyy");year.setFormat24Hour("yyyy");
  chargeTime=h.text("Not charging",14,h.MUTED);
  detail(info,alarm,32);h.addClockDivider(info);
  detail(info,year,36);h.addClockDivider(info);
  detail(info,chargeTime,32);
  panel.addView(info,-1,dp(32));
  View line=new View(h);line.setBackgroundColor(h.theme.foreground(h.MUTED));line.setAlpha(.3f);
  LinearLayout.LayoutParams divider=h.lp(-1,Math.max(1,dp(1)));divider.topMargin=dp(8);
  panel.addView(line,divider);
  LinearLayout row=h.box(false);
  TextView title=h.text("Notifications",themed()?17:18,h.WHITE);
  title.setTypeface(Typeface.DEFAULT_BOLD);
  title.setAutoSizeTextTypeUniformWithConfiguration(themed()?11:12,themed()?17:19,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  if(themed()){title.setSingleLine(false);title.setMaxLines(2);}
  title.setPadding(dp(5),0,0,0);
  h.grow(row,title);
  count=h.text("",themed()?12:13,MINT);count.setGravity(Gravity.CENTER);
  if(themed())count.setTypeface(Typeface.DEFAULT_BOLD);
  count.setBackground(h.shape(0xf529433a,16));count.setPadding(dp(themed()?8:9),0,dp(themed()?8:9),0);
  count.setOnClickListener(v->showSources());
  title.setOnClickListener(v->showSources());
  row.addView(count,-2,dp(themed()?30:28));
  LinearLayout.LayoutParams lp;
  bell=new ImageButton(h){
   final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
   final Path outline=new Path();
   {ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(1.8f);ink.setStrokeCap(Paint.Cap.ROUND);
    ink.setStrokeJoin(Paint.Join.ROUND);ink.setColor(h.theme.foreground(Color.WHITE));
    outline.moveTo(4,17);outline.lineTo(20,17);outline.quadTo(18,14,18,10);
    outline.cubicTo(18,1,6,1,6,10);outline.quadTo(6,14,4,17);
    outline.moveTo(10,20);outline.quadTo(12,22,14,20);}
   protected void onDraw(Canvas c){
    super.onDraw(c);c.save();c.translate(getWidth()/2f,getHeight()/2f);
    float scale=dp(22)/24f;c.scale(scale,scale);c.translate(-12,-12);
    c.drawPath(outline,ink);c.restore();
   }
  };
  bell.setColorFilter(h.theme.foreground(Color.WHITE));bell.setContentDescription("Open notification shade");
  h.bg(bell,0xeb192522,24);bell.setPadding(dp(11),dp(11),dp(11),dp(11));
  bell.setOnClickListener(v->h.openShade());
  lp=h.lp(dp(44),dp(44));lp.leftMargin=dp(6);row.addView(bell,lp);
  cards=new ListView(h);
  // Keep short lists against the footer. Follow arrivals only at the newest end.
  cards.setStackFromBottom(true);
  cards.setTranscriptMode(AbsListView.TRANSCRIPT_MODE_NORMAL);
  cards.setDivider(new ColorDrawable(Color.TRANSPARENT));cards.setDividerHeight(dp(themed()?10:7));
  cards.setSelector(new ColorDrawable(Color.TRANSPARENT));cards.setAdapter(this);
  cards.setVerticalScrollBarEnabled(true);
  FrameLayout body=new FrameLayout(h);
  body.addView(cards,-1,-1);
  empty=h.text("No Notifications",16,h.MUTED);empty.setGravity(Gravity.CENTER);
  empty.setAutoSizeTextTypeUniformWithConfiguration(11,16,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  empty.setOnClickListener(v->{if(!access)manage();});
  body.addView(empty,-1,-1);
  body.setPadding(0,dp(6),0,dp(4));
  h.grow(panel,body);
  panel.addView(row,-1,dp(52));
  panel.setPadding(0,0,0,dp(4));
  setting=h.settingsRow(h.settingsAccess,"At a glance",Home.SETTINGS_GLANCE,v->manage());
  h.settingsNote(h.settingsAccess,"Swipe down anywhere on Home to open the dashboard. Swipe up or tap empty space to close it. Tap A–Z in the search bar to show or hide the letters. Enable notification access to see current and incoming notifications. Tap Notifications to find an app. Swipe to dismiss from Android’s panel. Protected alerts stay visible in both places.");
 }
 private void detail(LinearLayout row,TextView label,int weight){
  label.setGravity(Gravity.CENTER);label.setTextColor(h.theme.foreground(h.MUTED));
  label.setSingleLine(false);label.setMaxLines(2);label.setIncludeFontPadding(false);
  label.setAutoSizeTextTypeUniformWithConfiguration(9,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  row.addView(label,new LinearLayout.LayoutParams(0,-1,weight));
 }
 void updateInfo(){
  if(!opened)return;
  AlarmManager.AlarmClockInfo next=h.getSystemService(AlarmManager.class).getNextAlarmClock();
  String time=next==null?"No alarm set":DateFormat.getTimeFormat(h).format(new Date(next.getTriggerTime()));
  alarm.setText(time);alarm.setContentDescription(next==null?time:"Next alarm "+time);
  long estimate=-1;
  if(h.batteryIcon.charging&&android.os.Build.VERSION.SDK_INT>=28){
   try{estimate=h.getSystemService(BatteryManager.class).computeChargeTimeRemaining();}
   catch(RuntimeException unavailable){estimate=-1;}
  }
  chargeTime.setText(BatteryLevel.untilFull(h.batteryIcon.full,h.batteryIcon.charging,estimate));
 }
 private final class AlarmIcon extends Drawable {
  private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
  AlarmIcon(){
   ink.setColor(h.theme.foreground(h.MUTED));ink.setStrokeWidth(1.8f);
   ink.setStyle(Paint.Style.STROKE);ink.setStrokeCap(Paint.Cap.ROUND);
  }
  @Override public void draw(Canvas c){
   c.save();c.translate(getBounds().left,getBounds().top);
   c.scale(getBounds().width()/24f,getBounds().height()/24f);
   c.drawCircle(12,13,8,ink);
   c.drawLine(12,8.5f,12,13,ink);c.drawLine(12,13,15,15,ink);
   c.drawLine(2.5f,6,6.5f,2.5f,ink);c.drawLine(17.5f,2.5f,21.5f,6,ink);
   c.drawLine(7,19.5f,5.5f,22,ink);c.drawLine(17,19.5f,18.5f,22,ink);
   c.restore();
  }
  @Override public void setAlpha(int a){ink.setAlpha(a);invalidateSelf();}
  @Override public void setColorFilter(ColorFilter f){ink.setColorFilter(f);invalidateSelf();}
  @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 private final int[] location=new int[2];
 boolean onCard(int x,int y){
  if(!h.hit(cards,x,y))return false;
  cards.getLocationOnScreen(location);
  return cards.pointToPosition(x-location[0],y-location[1])!=AdapterView.INVALID_POSITION;
 }
 boolean canScrollUpward(){return cards.canScrollVertically(1);}
 boolean backgroundAt(int x,int y){
  if(h.hit((View)bell.getParent(),x,y))return false;
  for(int i=0;i<h.clockRow.getChildCount();i++){
   View child=h.clockRow.getChildAt(i);
   if(child.isClickable()&&h.hit(child,x,y))return false;
  }
  return true;
 }
 private void animate(boolean show){
  if(slide!=null){slide.cancel();slide=null;}
  float target=show?1:0;
  if(!ValueAnimator.areAnimatorsEnabled()||reveal==target){
   reveal=target;panel.setTranslationY(0);panel.setClipBounds(null);if(!show)hide();else h.clock.requestLayout();return;
  }
  slide=ValueAnimator.ofFloat(reveal,target);
  slide.setDuration(show?270:195);
  slide.setInterpolator(new android.view.animation.PathInterpolator(.2f,.7f,.2f,1f));
  slide.addUpdateListener(a->{
   reveal=(Float)a.getAnimatedValue();
   panel.setAlpha(Math.min(1f,reveal*2));
   panel.setTranslationY(-dp(18)*(1f-reveal));
   panel.setClipBounds(reveal==1f?null:new Rect(0,Math.round(-panel.getTranslationY()),panel.getWidth(),panel.getHeight()));
   h.clock.requestLayout();
   if(!opened&&reveal==0){slide=null;hide();}
  });
  slide.start();
 }
 void open(){
  if(opened||!active||settingsOpen()||h.root.getVisibility()!=VISIBLE)return;
  opened=true;access=granted();panel.setVisibility(VISIBLE);panel.setAlpha(1);
  updateInfo();render(false);
  if(opened){
   if(!items.isEmpty())cards.setSelection(items.size()-1);
   animate(true);
  }
 }
 void close(boolean smooth){
  if(panel.getVisibility()==GONE)return;
  opened=false;
  if(smooth)animate(false);else hide();
 }
 private ComponentName component(){return new ComponentName(h,GlanceService.class);}
 private boolean granted(){
  if(android.os.Build.VERSION.SDK_INT>=27)
   return h.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(component());
  String enabled=Settings.Secure.getString(h.getContentResolver(),"enabled_notification_listeners");
  if(enabled!=null)for(String value:enabled.split(":"))
   if(component().equals(ComponentName.unflattenFromString(value)))return true;
  return false;
 }
 private void manage(){
  if(android.os.Build.VERSION.SDK_INT>=30){
   Intent detail=new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
    .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,component().flattenToString());
   try{h.startActivity(detail);return;}
   catch(ActivityNotFoundException|SecurityException ignored){}
  }
  h.launch(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
 }
 void resume(){
  active=true;access=granted();appInfo.evictAll();
  setting.setText(access?"Notification access · On":"Enable notification access");
  GlanceService.observe(changed);
  sync();
 }
 void pause(){
  active=false;GlanceService.detach(changed);panel.removeCallbacks(update);
  hide();
 }
 private void schedule(){
  if(active&&opened&&!pending){pending=true;panel.postDelayed(update,100);}
 }
 private void hide(){
  panel.removeCallbacks(refreshTime);
  panel.removeCallbacks(update);pending=false;
  if(slide!=null){slide.cancel();slide=null;}
  opened=false;reveal=0;expanded=animateKey=null;
  panel.setVisibility(GONE);
  items.clear();notifyDataSetInvalidated();
 }
 void focusReturned(){
  sync();
  if(opened){access=granted();schedule();}
 }
 private void showSources(){
  access=granted();
  if(!access){manage();return;}
  render(false);
  if(!opened||items.isEmpty())return;
  Map<String,Integer> totals=new LinkedHashMap<>();
  for(StatusBarNotification item:items)totals.merge(item.getPackageName(),1,Integer::sum);
  ArrayList<String> packages=new ArrayList<>(totals.keySet());
  packages.sort((a,b)->app(a).label.compareToIgnoreCase(app(b).label));
  String[] labels=new String[packages.size()];
  for(int i=0;i<labels.length;i++){
   String pkg=packages.get(i);
   labels[i]=app(pkg).label+"  ·  "+totals.get(pkg);
  }
  h.showDialogWindow(new AlertDialog.Builder(h).setTitle("Notifications by app")
    .setItems(labels,(dialog,index)->jumpTo(packages.get(index)))
    .setNeutralButton("Notification access",(dialog,index)->manage()).create());
 }
 void jumpTo(String pkg){
  if(!opened)return;
  for(int i=items.size()-1;i>=0;i--)if(pkg.equals(items.get(i).getPackageName())){
   expanded=items.get(i).getKey();
   notifyDataSetChanged();
   cards.setSelectionFromTop(i,0);
   return;
  }
  h.toast("Notification no longer available");
 }
 void sync(){
  if(!opened)return;
  if(!active||h.root.getVisibility()!=VISIBLE||settingsOpen()||
     !GlancePolicy.atHome(h.letter,h.edit,h.search,h.aliasMode,h.alias!=null))hide();
 }
 boolean back(){
  if(!opened)return false;
  if(expanded!=null){expanded=null;notifyDataSetChanged();return true;}
  close(true);return true;
 }
 private void render(boolean incoming){
  if(!opened)return;
  if(!active||h.root.getVisibility()!=VISIBLE||settingsOpen()||
     !GlancePolicy.atHome(h.letter,h.edit,h.search,h.aliasMode,h.alias!=null)||
     h.getSystemService(KeyguardManager.class).isKeyguardLocked()){
   hide();return;
  }
  panel.removeCallbacks(refreshTime);
  StatusBarNotification[] snapshot=access?GlanceService.current():null;
  if(access&&snapshot==null){
   try{NotificationListenerService.requestRebind(component());}
   catch(SecurityException unavailable){access=granted();}
  }
  empty.setText(!access?"Tap to enable notification access":snapshot==null?"Connecting to notifications…":"No Notifications");
  empty.setClickable(!access);
  boolean follow=incoming&&!cards.canScrollVertically(1);
  Set<String> previous=new HashSet<>();
  if(follow)for(StatusBarNotification item:items)previous.add(item.getKey());
  items.clear();
  // Android decides which profiles and notifications the listener may see.
  if(snapshot!=null)for(StatusBarNotification item:snapshot){
   if(item==null)continue;
   items.add(item);
  }
  items.sort(Comparator.comparingLong(StatusBarNotification::getPostTime));
  panel.postDelayed(refreshTime,60000);
  String newest=items.isEmpty()?null:items.get(items.size()-1).getKey();
  animateKey=follow&&!previous.contains(newest)?newest:null;
  boolean found=false;
  for(StatusBarNotification item:items)if(item.getKey().equals(expanded))found=true;
  if(!found)expanded=null;
  count.setText(String.valueOf(items.size())+" ▾");
  count.setContentDescription(items.size()+" notifications. Find by app");
  count.setVisibility(items.isEmpty()?GONE:VISIBLE);
  empty.setVisibility(items.isEmpty()?VISIBLE:GONE);
  cards.setVisibility(items.isEmpty()?GONE:VISIBLE);
  notifyDataSetChanged();
 }
 @Override public int getCount(){return items.size();}
 @Override public StatusBarNotification getItem(int i){return items.get(i);}
 @Override public long getItemId(int i){return i;}
 private String content(Notification n,String field){
  if(n.extras==null)return "";
  CharSequence value=n.extras.getCharSequence(field);
  return value==null?"":value.subSequence(0,Math.min(value.length(),1500)).toString().trim();
 }
 private boolean unlocked(StatusBarNotification item){
  if(item.getUser().equals(android.os.Process.myUserHandle()))return true;
  try{return h.getSystemService(android.os.UserManager.class).isUserUnlocked(item.getUser());}
  catch(SecurityException|IllegalArgumentException unavailable){return false;}
 }
 private void dismiss(String key){
  for(StatusBarNotification item:items)if(key.equals(item.getKey())){
   if(!GlanceService.dismiss(Collections.singletonList(item)))h.toast("Could not dismiss notification");
   break;
  }
  schedule();
 }
 private void clear(){
  Set<String> keys=new HashSet<>();
  for(StatusBarNotification item:items)keys.add(item.getKey());
  if(keys.isEmpty())return;
  h.showDialogWindow(new AlertDialog.Builder(h).setTitle("Clear all notifications?")
   .setMessage("Clear "+keys.size()+" notifications from Index and Android’s notification panel? Protected alerts may stay in both places.")
   .setNegativeButton("Cancel",null).setPositiveButton("Clear all",(d,w)->{
    StatusBarNotification[] current=GlanceService.current();
    ArrayList<StatusBarNotification> targets=new ArrayList<>();
    if(current!=null)for(StatusBarNotification item:current)
     if(item!=null&&keys.contains(item.getKey()))targets.add(item);
    if(current==null||!GlanceService.dismiss(targets))h.toast("Could not clear notifications");
    schedule();
   }).create());
 }
 private void open(PendingIntent intent){
  // Only the user's Open tap on a focused launcher may contribute launch privileges.
  if(!h.hasWindowFocus()||h.isFinishing()||h.isDestroyed())return;
  try{
   if(android.os.Build.VERSION.SDK_INT>=34&&intent.isActivity()){
    ActivityOptions options=ActivityOptions.makeBasic();
    // API 36 MODE_BACKGROUND_ACTIVITY_START_ALLOW_IF_VISIBLE (compile SDK 35).
    final int allowIfVisible=4;
    options.setPendingIntentBackgroundActivityStartMode(android.os.Build.VERSION.SDK_INT>=36
      ?allowIfVisible:ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
    intent.send(h,0,null,null,null,null,options.toBundle());
   }else intent.send();
  }catch(PendingIntent.CanceledException|SecurityException e){
   h.toast("Notification no longer available");schedule();
  }
 }
 private final class AppInfo {
  String label;
  Drawable.ConstantState icon;
  AppInfo(String pkg){
   label=pkg;
   PackageManager pm=h.getPackageManager();
   try{
    android.content.pm.ApplicationInfo info=pm.getApplicationInfo(pkg,0);
    label=info.loadLabel(pm).toString();
    Drawable image=info.loadIcon(pm);
    if(image!=null)icon=image.getConstantState();
   }catch(PackageManager.NameNotFoundException|RuntimeException ignored){}
  }
 }
 private AppInfo app(String pkg){
  AppInfo info=appInfo.get(pkg);
  if(info==null){info=new AppInfo(pkg);appInfo.put(pkg,info);}
  return info;
 }
 @Override public View getView(int pos,View recycled,ViewGroup parent){
  StatusBarNotification item=getItem(pos);
  String key=item.getKey(),pkg=item.getPackageName();
  Notification n=item.getNotification();
  boolean full=key.equals(expanded);
  boolean show=GlancePolicy.showContent(n.visibility==Notification.VISIBILITY_SECRET,unlocked(item));
  LinearLayout card=h.box(true);h.bg(card,0xf41b2224,20);
  card.setLayoutParams(new AbsListView.LayoutParams(-1,-2));
  LinearLayout row=h.box(false);
  if(themed())row.setPadding(dp(12)+h.themeBorder(),dp(12)+h.themeBorder(),dp(12)+h.themeBorder()+h.themeShadow(20),dp(12)+h.themeBorder()+h.themeShadow(20));
  else row.setPadding(dp(14),dp(12),dp(14),dp(12));
  ImageView icon=new ImageView(h);
  AppInfo info=app(pkg);
  String app=info.label;
  if(info.icon!=null)icon.setImageDrawable(info.icon.newDrawable(h.getResources()));
  else icon.setImageResource(android.R.drawable.ic_dialog_info);
  row.addView(icon,dp(themed()?38:42),dp(themed()?38:42));row.addView(new Space(h),dp(themed()?10:12),1);
  LinearLayout copy=h.box(true);
  LinearLayout meta=h.box(false);
  TextView label=h.text(app,(h.theme.pda()||h.theme.expressive())?12:themed()?11:12,h.MUTED);
  if(themed()){label.setTypeface(Typeface.DEFAULT);meta.addView(label,new LinearLayout.LayoutParams(0,-2,1));}
  else h.grow(meta,label);
  long minutes=Math.max(0,System.currentTimeMillis()-item.getPostTime())/60000;
  String elapsed=minutes==0?"now":minutes<60?minutes+"m":minutes<1440?(minutes/60)+"h":(minutes/1440)+"d";
  TextView age=h.text(elapsed,(h.theme.pda()||h.theme.expressive())?12:themed()?11:12,h.MUTED);
  if(themed()){age.setTypeface(Typeface.DEFAULT);age.setPadding(dp(6),0,0,0);}
  meta.addView(age,-2,themed()?-2:-1);
  View dot=new View(h);dot.setBackground(h.shape(h.theme.expressive()?h.theme.foreground(MINT):MINT,4));
  LinearLayout.LayoutParams dotLayout=h.lp(dp(6),dp(6));dotLayout.leftMargin=dp(7);meta.addView(dot,dotLayout);
  copy.addView(meta,-1,themed()?-2:dp(20));
  String title=show?content(n,Notification.EXTRA_TITLE):"Content hidden";
  String msg=show?content(n,Notification.EXTRA_TEXT):"";
  if(show){
   if(title.isEmpty())title=content(n,Notification.EXTRA_TITLE_BIG);
   if(full||msg.isEmpty()){
    String big=content(n,Notification.EXTRA_BIG_TEXT);
    if(!big.isEmpty())msg=big;
   }
   if(msg.isEmpty())msg=content(n,Notification.EXTRA_SUB_TEXT);
   if(msg.isEmpty())msg=content(n,Notification.EXTRA_SUMMARY_TEXT);
   if(title.isEmpty()&&msg.isEmpty())title="Notification";
  }
  TextView name=h.text(title.isEmpty()?app:title,(h.theme.pda()||h.theme.expressive())?16:themed()?15:16,h.WHITE);name.setTypeface(Typeface.DEFAULT_BOLD);
  if(full||themed()){name.setSingleLine(false);name.setMaxLines(full?3:2);}
  LinearLayout.LayoutParams nameLayout=h.lp(-1,-2);
  if(themed()){nameLayout.topMargin=dp(4);name.setLineSpacing(dp(1),1f);}
  copy.addView(name,nameLayout);
  if(!msg.isEmpty()){
   TextView text=h.text(msg,(h.theme.pda()||h.theme.expressive())?14:themed()?13:14,0xffdce1e2);
   if(full||themed()){text.setSingleLine(false);text.setMaxLines(full?10:2);}
   LinearLayout.LayoutParams msgLayout=h.lp(-1,-2);
   if(themed()){text.setTypeface(Typeface.DEFAULT);text.setLineSpacing(dp(2),1f);msgLayout.topMargin=dp(3);}
   copy.addView(text,msgLayout);
  }
  row.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
  card.addView(row,-1,-2);
  if(full){
   LinearLayout actions=h.box(false);
   if(themed())actions.setPadding(dp(12),dp(2),dp(12)+h.themeShadow(20),dp(10)+h.themeShadow(20));
   if(n.contentIntent!=null)addCardAction(actions,button("Open",v->open(n.contentIntent)));
   addCardAction(actions,button("Dismiss",v->dismiss(key)));
   if(items.size()>1)addCardAction(actions,button("Clear all",v->clear()));
   if(actions.getChildCount()>0)card.addView(actions,-1,dp(themed()?60:46));
  }
  card.setOnClickListener(v->{expanded=full?null:key;notifyDataSetChanged();cards.post(()->cards.smoothScrollToPosition(pos));});
  card.setOnTouchListener(new Swipe(key));
  if(key.equals(animateKey)){
   card.addOnAttachStateChangeListener(new OnAttachStateChangeListener(){
    public void onViewAttachedToWindow(View v){
     v.removeOnAttachStateChangeListener(this);
     if(!key.equals(animateKey))return;
     animateKey=null;v.setAlpha(.3f);v.setTranslationY(dp(12));
     v.animate().alpha(1).translationY(0).setDuration(240).start();
    }
    public void onViewDetachedFromWindow(View v){}
   });
  }
  return card;
 }
 private final class Swipe implements OnTouchListener {
  final String key;
  float x,y;
  boolean sliding;
  Swipe(String key){this.key=key;}
  public boolean onTouch(View v,MotionEvent event){
   float dx=event.getRawX()-x;
   switch(event.getActionMasked()){
    case MotionEvent.ACTION_DOWN:
     x=event.getRawX();y=event.getRawY();sliding=false;return false;
    case MotionEvent.ACTION_MOVE:
     if(!sliding&&Math.abs(dx)>ViewConfiguration.get(h).getScaledTouchSlop()&&Math.abs(dx)>Math.abs(event.getRawY()-y)){
      sliding=true;v.getParent().requestDisallowInterceptTouchEvent(true);v.setPressed(false);v.cancelLongPress();
     }
     if(sliding){v.setTranslationX(dx);v.setAlpha(Math.max(.2f,1-Math.abs(dx)/v.getWidth()));}
     return sliding;
    case MotionEvent.ACTION_UP:
    case MotionEvent.ACTION_CANCEL:
     if(!sliding)return false;
     sliding=false;v.getParent().requestDisallowInterceptTouchEvent(false);
     if(event.getActionMasked()==MotionEvent.ACTION_UP&&GlancePolicy.dismiss(dx,v.getWidth())){
      v.animate().translationX(Math.copySign(v.getWidth(),dx)).alpha(0).setDuration(140).start();
      dismiss(key);
     }else v.animate().translationX(0).alpha(1).setDuration(150).start();
     return true;
    default:return false;
   }
  }
 }
}
