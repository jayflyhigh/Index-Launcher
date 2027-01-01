package com.jayflyhigh.indexlauncher;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import java.util.*;
import static android.view.View.*;

final class Glance extends BaseAdapter {
 private static final int MINT=0xff92f5be;
 private final Home h;
 final LinearLayout panel;
 private final TextView count,more,setting;
 private final ListView cards;
 private final ArrayList<StatusBarNotification> items=new ArrayList<>();
 private final LruCache<String,AppInfo> appInfo=new LruCache<>(32);
 private boolean pending;
 private final Runnable update=()->{pending=false;render(true);};
 private final Runnable refreshTime=()->render(false);
 private final Runnable changed=this::schedule;
 private boolean active,all,access;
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
  panel=new StackPanel();panel.setVisibility(GONE);
  LinearLayout row=h.box(false);
  TextView title=h.text("At a glance",themed()?17:19,h.WHITE);
  title.setTypeface(Typeface.DEFAULT_BOLD);if(h.theme.light())title.setTextColor(Color.WHITE);title.setShadowLayer(dp(5),0,1,Color.BLACK);
  title.setAutoSizeTextTypeUniformWithConfiguration(themed()?11:12,themed()?17:19,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  if(themed()){title.setSingleLine(false);title.setMaxLines(2);}
  title.setPadding(dp(5),0,0,0);
  h.grow(row,title);
  count=h.text("",themed()?12:13,MINT);count.setGravity(Gravity.CENTER);
  if(themed())count.setTypeface(Typeface.DEFAULT_BOLD);
  count.setBackground(h.shape(0xf529433a,16));count.setPadding(dp(themed()?8:9),0,dp(themed()?8:9),0);
  row.addView(count,-2,dp(themed()?30:28));
  more=button("↑ Expand",v->toggleList());
  LinearLayout.LayoutParams lp=h.lp(themed()?dp(92):-2,dp(40));lp.leftMargin=dp(6);
  row.addView(more,lp);
  ImageButton bell=new ImageButton(h){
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
  panel.addView(row,-1,dp(themed()?56:54));
  cards=new ListView(h);
  cards.setDivider(new ColorDrawable(Color.TRANSPARENT));cards.setDividerHeight(dp(themed()?10:7));
  cards.setSelector(new ColorDrawable(Color.TRANSPARENT));cards.setAdapter(this);
  cards.setVerticalScrollBarEnabled(true);
  panel.addView(cards,-1,-2);
  setting=h.settingsRow(h.settingsAccess,"At a glance",Home.SETTINGS_GLANCE,v->manage());
 h.settingsNote(h.settingsAccess,"Notification access lets Index read alerts. Protected alerts may remain in Android’s shade. Turn access off to disable previews.");
 }
 // The results container is bottom aligned, so adding rows grows the list upward.
 private final class StackPanel extends LinearLayout {
  private float startX,startY;
  private boolean tracking,header,consumed;
  private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  StackPanel(){
   super(h);
   setOrientation(VERTICAL);
   setClickable(true);
  }
  @Override protected void dispatchDraw(Canvas canvas){
   int layers=GlancePolicy.layers(items.size(),all);
   for(int i=layers;i>0;i--){
    int inset=dp(12*i),top=cards.getTop()-dp(7*i);
    paint.setColor(h.theme.surface(i==2?0xff35413e:0xff53605c));
    canvas.drawRoundRect(inset,top,getWidth()-inset,top+dp(38),dp(18),dp(18),paint);
   }
   super.dispatchDraw(canvas);
  }
  @Override public boolean dispatchTouchEvent(MotionEvent event){
   int action=event.getActionMasked();
   if(action==MotionEvent.ACTION_DOWN){
    consumed=false;
    header=event.getY()<cards.getTop();
    tracking=items.size()>1&&(header||(!all&&expanded==null));
    startX=event.getX();startY=event.getY();
   }
   if(consumed)return true;
   if(event.getPointerCount()!=1||action==MotionEvent.ACTION_CANCEL)tracking=false;
   if(tracking&&(action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_UP)){
    float dx=event.getX()-startX,dy=event.getY()-startY;
    if(Math.abs(dx)>ViewConfiguration.get(h).getScaledTouchSlop()&&Math.abs(dx)>Math.abs(dy))tracking=false;
    if(tracking&&GlancePolicy.toggleStack(all,header,items.size(),dx,dy,dp(36))){
     consumed=true;tracking=false;
     MotionEvent cancel=MotionEvent.obtain(event);
     cancel.setAction(MotionEvent.ACTION_CANCEL);
     super.dispatchTouchEvent(cancel);cancel.recycle();
     toggleList();return true;
    }
   }
   return super.dispatchTouchEvent(event);
  }
 }
 private void toggleList(){
  if(items.size()<2)return;
  all=!all;expanded=null;
  updateStack();
  cardsToTop();
 }
 private void updateStack(){
  count.setText(String.valueOf(items.size()));
  more.setVisibility(items.size()>1?VISIBLE:GONE);
  more.setText(all?"↓ Collapse":"↑ Expand");
  more.setContentDescription(all?"Collapse notifications":"Expand notifications");
  LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)cards.getLayoutParams();
  int offset=dp(ThemeSpacing.glanceTopMargin(GlancePolicy.layers(items.size(),all),themed()));
  if(lp.topMargin!=offset){lp.topMargin=offset;cards.setLayoutParams(lp);}
  notifyDataSetChanged();
  panel.invalidate();
 }
 private void cardsToTop(){cards.setSelection(0);}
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
  setting.setText(access?"At a glance · Enabled":"At a glance · Enable");
  GlanceService.observe(changed);
  render(false);
 }
 void pause(){
  active=false;GlanceService.detach(changed);panel.removeCallbacks(update);
  hide();
 }
 private void schedule(){
  if(active&&!pending){pending=true;panel.postDelayed(update,100);}
 }
 private void hide(){
  panel.removeCallbacks(refreshTime);
  panel.removeCallbacks(update);pending=false;
  all=false;expanded=animateKey=null;
  panel.setVisibility(GONE);
  items.clear();
  if(cards.getCount()!=0)notifyDataSetInvalidated();
 }
 void sync(){
  if(!active||!access||h.root.getVisibility()!=VISIBLE||settingsOpen()||
     !GlancePolicy.atHome(h.letter,h.edit,h.search,h.aliasMode,h.alias!=null)){
   hide();return;
  }
  if(panel.getVisibility()!=VISIBLE)render(false);
  else h.header.setVisibility(GONE);
 }
 boolean back(){
  if(panel.getVisibility()!=VISIBLE)return false;
  if(expanded!=null){expanded=null;notifyDataSetChanged();return true;}
  if(!all)return false;
  toggleList();return true;
 }
 private void render(boolean incoming){
  if(!active||!access||h.root.getVisibility()!=VISIBLE||settingsOpen()||
     !GlancePolicy.atHome(h.letter,h.edit,h.search,h.aliasMode,h.alias!=null)||
     h.getSystemService(KeyguardManager.class).isKeyguardLocked()){
   hide();return;
  }
  panel.removeCallbacks(refreshTime);
  StatusBarNotification[] snapshot=GlanceService.current();
  String previous=items.isEmpty()?null:items.get(0).getKey();
  items.clear();
  // Android decides which profiles and notifications the listener may see.
  if(snapshot!=null)for(StatusBarNotification item:snapshot){
   if(item==null||summary(item))continue;
   items.add(item);
  }
  if(getCount()==0){
   hide();
   if(!h.prefs.getBoolean("usedFavorites",false))h.header.setVisibility(VISIBLE);
   return;
  }
  items.sort((a,b)->Long.compare(b.getPostTime(),a.getPostTime()));
  panel.postDelayed(refreshTime,60000);
  if(items.size()<=1)all=false;
  String first=items.get(0).getKey();
  animateKey=incoming&&!Objects.equals(first,previous)?first:null;
  boolean found=false;
  for(int i=0;i<getCount();i++)if(getItem(i).getKey().equals(expanded))found=true;
  if(!found)expanded=null;
  panel.setVisibility(VISIBLE);h.header.setVisibility(GONE);
  updateStack();
  if(animateKey!=null&&!all)cardsToTop();
 }
 @Override public int getCount(){return GlancePolicy.count(items.size(),all);}
 @Override public StatusBarNotification getItem(int i){return items.get(i);}
 @Override public long getItemId(int i){return i;}
 private String content(Notification n,String field){
  if(n.extras==null)return "";
  CharSequence value=n.extras.getCharSequence(field);
  return value==null?"":value.subSequence(0,Math.min(value.length(),1500)).toString().trim();
 }
 private boolean summary(StatusBarNotification item){
  return (item.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)!=0;
 }
 private boolean unlocked(StatusBarNotification item){
  if(item.getUser().equals(android.os.Process.myUserHandle()))return true;
  try{return h.getSystemService(android.os.UserManager.class).isUserUnlocked(item.getUser());}
  catch(SecurityException|IllegalArgumentException unavailable){return false;}
 }
 private void dismiss(String key){
  for(StatusBarNotification item:items)if(key.equals(item.getKey())){
   if(!GlanceService.dismiss(key))h.toast("Notification no longer available");
   break;
  }
  schedule();
 }
 private void clear(){
  Set<String> keys=new HashSet<>();
  for(StatusBarNotification item:items)keys.add(item.getKey());
  if(keys.isEmpty())return;
  h.showDialogWindow(new AlertDialog.Builder(h).setTitle("Clear all notifications?")
   .setMessage("This removes "+keys.size()+" notifications from Index. Android may keep protected alerts in its notification shade.")
   .setNegativeButton("Cancel",null).setPositiveButton("Clear all",(d,w)->{
    StatusBarNotification[] current=GlanceService.current();
    if(current!=null)for(StatusBarNotification item:current)
     if(item!=null&&keys.contains(item.getKey()))GlanceService.dismiss(item.getKey());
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
  AppInfo info=appInfo.get(pkg);
  if(info==null){info=new AppInfo(pkg);appInfo.put(pkg,info);}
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
   if(all&&items.size()>1)addCardAction(actions,button("Clear all",v->clear()));
   if(actions.getChildCount()>0)card.addView(actions,-1,dp(themed()?60:46));
  }
  card.setOnClickListener(v->{expanded=full?null:key;notifyDataSetChanged();cards.post(()->cards.smoothScrollToPosition(pos));});
  card.setOnTouchListener(new Swipe(key));
  if(key.equals(animateKey)){
   card.addOnAttachStateChangeListener(new OnAttachStateChangeListener(){
    public void onViewAttachedToWindow(View v){
     v.removeOnAttachStateChangeListener(this);
     if(!key.equals(animateKey))return;
     animateKey=null;v.setAlpha(.3f);v.setTranslationY(-dp(12));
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
