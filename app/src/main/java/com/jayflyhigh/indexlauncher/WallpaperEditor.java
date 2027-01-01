package com.jayflyhigh.indexlauncher;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Android image share target. Launcher Settings opens the same editor as an embedded page. */
public final class WallpaperEditor extends Activity {
 private Session session;
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  Uri incoming=null;
  if(Intent.ACTION_SEND.equals(getIntent().getAction())){
   incoming=getIntent().getParcelableExtra(Intent.EXTRA_STREAM);
   if(incoming==null&&getIntent().getClipData()!=null&&getIntent().getClipData().getItemCount()>0)incoming=getIntent().getClipData().getItemAt(0).getUri();
  }
  session=new Session(this,0,0,null,state,incoming);
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==Session.PICK&&session!=null)session.picked(result,data);
 }
 @Override public void onBackPressed(){if(session==null||!session.isApplying())super.onBackPressed();}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);if(session!=null)session.save(b);}
 @Override protected void onDestroy(){if(session!=null)session.destroy();super.onDestroy();}

 static final class Session {
 static final int PICK=83;
 private static final int MATTE=0xff17191e, MAX_IMAGE=4096;
 private final Activity host;
 private final boolean embedded;
 private View page;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final WallpaperCrop crop=new WallpaperCrop();
 private Bitmap image,overlay;
 private Uri source;
 private Preview preview;
 private TextView choose,fit,fill,apply,reset,hint;
 private SeekBar zoom;
 private LauncherTheme theme;
 private int targetW,targetH,request;
 private boolean loading,applying,settingZoom;
 private volatile boolean dead;
 private int fg,muted,background;
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private int dp(float v){return Math.round(v*host.getResources().getDisplayMetrics().density);}
 Session(Activity host,int width,int height,Bitmap overlay,Bundle state,Uri incoming){
  this.host=host;this.embedded=host instanceof Home;this.overlay=overlay;
  theme=LauncherTheme.from(host.getSharedPreferences("index",0).getString(LauncherTheme.KEY,"default"));
  fg=theme.foreground(0xfff4f5f7);muted=theme.foreground(0xffc6cbd3);background=theme.surface(0xff0a0b0d);
  android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();
  host.getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
  targetW=Math.max(1,width>0?width:metrics.widthPixels);
  targetH=Math.max(1,height>0?height:metrics.heightPixels);
  float limit=Math.min(1f,MAX_IMAGE/(float)Math.max(targetW,targetH));
  targetW=Math.max(1,Math.round(targetW*limit));targetH=Math.max(1,Math.round(targetH*limit));
  build();
  if(state!=null){
   crop.fill=state.getBoolean("fill",true);crop.zoom(state.getFloat("zoom",1));crop.x=state.getFloat("x");crop.y=state.getFloat("y");
   String saved=state.getString("source");
   if(saved!=null)load(Uri.parse(saved),false);
  }else if(incoming!=null)load(incoming,true);
  update();
 }
 void overlay(Bitmap picture){if(dead){if(picture!=null)picture.recycle();return;}if(overlay!=null)overlay.recycle();overlay=picture;preview.invalidate();}
 boolean isApplying(){return applying;}
 void close(boolean applied){
  if(embedded){
   Home home=(Home)host;
   if(page!=null&&page.getParent()==home.safe)home.safe.removeView(page);
   if(home.wallpaperSession==this)home.wallpaperSession=null;
   home.root.setVisibility(View.VISIBLE);
   home.root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
   destroy();
   boolean reopenPicker=home.pickerAfterWallpaper&&applied&&home.theme==LauncherTheme.DEFAULT;
   home.pickerAfterWallpaper=false;
   if(reopenPicker)home.setSettingsVisible(false);else if(applied)home.closeSettings();
   home.updatePanel();
   home.safe.requestApplyInsets();
   if(applied)home.wallpaperPaletteChanged();
   if(home.adaptiveRefreshPending)home.adaptiveWallpaperChanged();
   else if(reopenPicker)home.safe.post(()->WallpaperColorsPage.show(home));
  }else{
   if(applied)host.setResult(Activity.RESULT_OK);
   host.finish();
  }
 }
 View content(){return page;}
 private LinearLayout box(boolean vertical){LinearLayout l=new LinearLayout(host);l.setOrientation(vertical?1:0);if(!vertical)l.setBaselineAligned(false);return l;}
 private LinearLayout.LayoutParams params(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 private Drawable surface(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(theme.surface(color));d.setCornerRadius(dp(theme.radius(radius)));
  if(theme.bordered(color))d.setStroke(dp(Math.max(1,theme.strokeWidth())),theme.borderColor());
  return d;
 }
 private TextView button(String text,boolean primary,View.OnClickListener click){
  TextView t=new TextView(host);t.setText(text);t.setGravity(Gravity.CENTER);t.setTextSize(15);t.setTypeface(Typeface.DEFAULT_BOLD);t.setTextColor(fg);
  t.setPadding(dp(8),0,dp(8),0);t.setMaxLines(2);
  t.setBackground(new RippleDrawable(ColorStateList.valueOf(theme.light()?0x22000000:0x44ffffff),surface(primary?0xff20543d:0xff2b3037,16),null));
  t.setOnClickListener(click);return t;
 }
 private void addEqual(LinearLayout row,TextView button){
  // All mode buttons use a single centered line regardless of font scale.
  button.setSingleLine(true);button.setHorizontallyScrolling(false);
  button.setIncludeFontPadding(false);
  button.setAutoSizeTextTypeUniformWithConfiguration(10,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  button.setPadding(dp(4),dp(4),dp(4),dp(4));
  row.setBaselineAligned(false);row.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);
  if(row.getChildCount()>0)p.leftMargin=dp(8);
  row.addView(button,p);
 }
 private TextView label(String text,int size,int color){
  TextView t=new TextView(host);t.setText(text);t.setTextSize(size);t.setTextColor(color);return t;
 }
 private void build(){
  if(!embedded){host.getWindow().setStatusBarColor(background);host.getWindow().setNavigationBarColor(background);}
  LinearLayout root=box(true);root.setBackgroundColor(background);
  root.setPadding(dp(embedded?4:16),dp(12),dp(embedded?4:16),dp(12));
  if(!embedded&&Build.VERSION.SDK_INT>=30){
   host.getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,insets)->{
    Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
    v.setPadding(i.left+dp(16),i.top+dp(12),i.right+dp(16),i.bottom+dp(12));
    return WindowInsets.CONSUMED;
   });
   if(host.getWindow().getInsetsController()!=null)host.getWindow().getInsetsController().setSystemBarsAppearance(theme.light()?WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS:0,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
  }
  LinearLayout top=box(false);top.setGravity(Gravity.CENTER_VERTICAL);
  TextView back=button("‹",false,v->{if(!applying)close(false);});back.setContentDescription("Back without applying wallpaper");top.addView(back,dp(44),dp(44));
  TextView title=label("Change wallpaper",22,fg);title.setTypeface(Typeface.DEFAULT_BOLD);title.setPadding(dp(12),0,0,0);
  top.addView(title,new LinearLayout.LayoutParams(0,-2,1));root.addView(top,-1,dp(48));
  choose=button("Choose image",true,v->pick());
  root.addView(choose,-1,dp(48));
  preview=new Preview();preview.setContentDescription("Home screen wallpaper preview. Drag to position or pinch to zoom.");
  int available=embedded?Math.max(0,((Home)host).safe.getHeight()-((Home)host).safe.getPaddingTop()-((Home)host).safe.getPaddingBottom()):host.getResources().getDisplayMetrics().heightPixels-dp(48);
  int previewHeight=Math.max(dp(180),available-dp(320));
  LinearLayout.LayoutParams screen=new LinearLayout.LayoutParams(-1,previewHeight);screen.topMargin=dp(12);screen.bottomMargin=dp(8);root.addView(preview,screen);
  hint=label("Choose an image to preview",13,muted);hint.setGravity(Gravity.CENTER);hint.setPadding(0,dp(4),0,dp(8));root.addView(hint,-1,-2);
  LinearLayout modes=box(false);
  fill=button("Fill",false,v->{crop.reset(true);update();});
  fit=button("Fit",false,v->{crop.reset(false);update();});
  reset=button("Reset",false,v->{crop.reset(crop.fill);update();});
  fill.setContentDescription("Fill screen");fit.setContentDescription("Fit entire image");reset.setContentDescription("Reset wallpaper adjustments");
  addEqual(modes,fill);addEqual(modes,fit);addEqual(modes,reset);root.addView(modes,-1,-2);
  LinearLayout scale=box(false);scale.setGravity(Gravity.CENTER_VERTICAL);
  TextView z=label("Zoom",14,fg);scale.addView(z,dp(56),-2);
  zoom=new SeekBar(host);zoom.setMax(300);zoom.setContentDescription("Wallpaper zoom");zoom.setProgressTintList(ColorStateList.valueOf(theme.foreground(0xff91edba)));zoom.setThumbTintList(ColorStateList.valueOf(theme.foreground(0xff91edba)));
  scale.addView(zoom,new LinearLayout.LayoutParams(0,dp(44),1));root.addView(scale,-1,-2);
  zoom.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar bar,int p,boolean user){if(!settingZoom){crop.zoom(1+p/100f);preview.invalidate();}}
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){}
  });
  apply=button("Apply wallpaper",true,v->apply());root.addView(apply,-1,dp(48));
  ScrollView scroller=new ScrollView(host);scroller.setFillViewport(true);scroller.setBackgroundColor(background);scroller.setVerticalScrollBarEnabled(true);
  scroller.setFocusableInTouchMode(true);scroller.setClickable(true);
  scroller.addView(root,-1,-2);
  page=scroller;
  if(embedded){
   Home home=(Home)host;
   home.safe.addView(scroller,new android.widget.FrameLayout.LayoutParams(-1,-1));
   scroller.bringToFront();
   home.root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
   home.root.setVisibility(View.INVISIBLE);
   scroller.requestFocus();
  }else host.setContentView(scroller);
 }
 private void pick(){
  Intent intent=new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
  try{host.startActivityForResult(Intent.createChooser(intent,"Choose wallpaper from"),PICK);}
  catch(ActivityNotFoundException|SecurityException e){toast("No image picker is available");}
 }
 void picked(int result,Intent data){
  if(!dead&&result==Activity.RESULT_OK&&data!=null&&data.getData()!=null)load(data.getData(),true);
 }
 private Bitmap decode(Uri uri)throws IOException{
  if(Build.VERSION.SDK_INT>=28){
   return ImageDecoder.decodeBitmap(ImageDecoder.createSource(host.getContentResolver(),uri),(d,info,s)->{
    int w=info.getSize().getWidth(),h=info.getSize().getHeight();
    float ratio=Math.min(1f,MAX_IMAGE/(float)Math.max(w,h));
    d.setTargetSize(Math.max(1,Math.round(w*ratio)),Math.max(1,Math.round(h*ratio)));
    d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
   });
  }
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  try(InputStream in=host.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
  if(o.outWidth<=0||o.outHeight<=0)throw new IOException("Invalid image");
  o.inSampleSize=1;
  while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>MAX_IMAGE)o.inSampleSize*=2;
  o.inJustDecodeBounds=false;
  Bitmap bmp;
  try(InputStream in=host.getContentResolver().openInputStream(uri)){bmp=BitmapFactory.decodeStream(in,null,o);}
  if(bmp==null)throw new IOException("Invalid image");
  // Respect the orientation metadata on Android 8 as well.
  try(InputStream in=host.getContentResolver().openInputStream(uri)){
   android.media.ExifInterface exif=new android.media.ExifInterface(in);
   int orient=exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);
   Matrix m=new Matrix();
   switch(orient){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:m.setRotate(90);m.postScale(-1,1);break;case 6:m.setRotate(90);break;case 7:m.setRotate(-90);m.postScale(-1,1);break;case 8:m.setRotate(-90);break;}
   if(!m.isIdentity()){Bitmap rotated=Bitmap.createBitmap(bmp,0,0,bmp.getWidth(),bmp.getHeight(),m,true);if(rotated!=bmp)bmp.recycle();bmp=rotated;}
  }catch(IOException|RuntimeException ignored){}
  return bmp;
 }
 private void load(Uri uri,boolean resetCrop){
  if(!"content".equals(uri.getScheme())){toast("Choose an image from an Android app");return;}
  int id=++request;loading=true;update();
  worker.execute(()->{
   try{
    Bitmap next=decode(uri);
    host.runOnUiThread(()->{
     if(dead||id!=request){next.recycle();return;}
     if(image!=null)image.recycle();
     image=next;source=uri;if(resetCrop)crop.reset(true);loading=false;update();
    });
   }catch(IOException|RuntimeException|OutOfMemoryError e){host.runOnUiThread(()->{if(!dead&&id==request){loading=false;update();toast("Could not open that image");}});}
  });
 }
 private void update(){
  if(preview==null)return;
  boolean ready=image!=null&&!loading&&!applying;
  for(View v:new View[]{fill,fit,reset,zoom,apply}){v.setEnabled(ready);v.setAlpha(ready?1f:.45f);}
  choose.setEnabled(!loading&&!applying);choose.setAlpha(choose.isEnabled()?1f:.45f);
  fill.setSelected(crop.fill);fit.setSelected(!crop.fill);
  fill.setBackground(surface(crop.fill?0xff20543d:0xff2b3037,14));
  fit.setBackground(surface(crop.fill?0xff2b3037:0xff20543d,14));
  fill.setText(crop.fill?"✓ Fill":"Fill");fit.setText(crop.fill?"Fit":"✓ Fit");
  settingZoom=true;zoom.setProgress(Math.round((crop.zoom-1)*100));settingZoom=false;
  hint.setText(applying?"Applying wallpaper…":loading?"Loading image…":image==null?"Choose an image to preview":"Drag to position · Pinch or slide to zoom");
  preview.invalidate();
 }
 private void apply(){
  if(image==null||loading||applying)return;
  WallpaperManager manager=WallpaperManager.getInstance(host);
  if(!manager.isWallpaperSupported()||!manager.isSetWallpaperAllowed()){toast("This device does not allow wallpaper changes");return;}
  applying=true;update();
  final Bitmap original=image;
  final float[] r=crop.rect(original.getWidth(),original.getHeight(),targetW,targetH);
  worker.execute(()->{
   Bitmap result=null;boolean success=false;
   try{
    result=Bitmap.createBitmap(targetW,targetH,Bitmap.Config.ARGB_8888);
    Canvas c=new Canvas(result);c.drawColor(MATTE);c.drawBitmap(original,null,new RectF(r[0],r[1],r[2],r[3]),new Paint(Paint.FILTER_BITMAP_FLAG));
    manager.setBitmap(result,null,true,WallpaperManager.FLAG_SYSTEM);success=true;WallpaperColorSource.remember(host,result);
   }catch(IOException|RuntimeException|OutOfMemoryError ignored){}finally{if(result!=null)result.recycle();}
   final boolean ok=success;
   host.runOnUiThread(()->{if(dead)return;applying=false;if(ok){toast("Home wallpaper applied");close(true);}else{update();toast("Wallpaper could not be applied");}});
  });
 }
 void save(Bundle b){if(source!=null)b.putString("source",source.toString());b.putBoolean("fill",crop.fill);b.putFloat("zoom",crop.zoom);b.putFloat("x",crop.x);b.putFloat("y",crop.y);}
 void destroy(){if(dead)return;dead=true;request++;worker.shutdown();if(!applying&&image!=null)image.recycle();if(overlay!=null)overlay.recycle();}
 private void toast(String s){Toast.makeText(host,s,Toast.LENGTH_SHORT).show();}
 private final class Preview extends View {
  final RectF screen=new RectF();
  final ScaleGestureDetector pinch;
  float lastX,lastY;int active=-1;
  Preview(){super(host);
   pinch=new ScaleGestureDetector(host,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
    @Override public boolean onScale(ScaleGestureDetector detector){
     if(image!=null&&!applying&&!loading){crop.zoom(crop.zoom*detector.getScaleFactor());update();}
     return true;
    }
   });
  }
  @Override protected void onDraw(Canvas c){
   super.onDraw(c);
   float scale=Math.min((getWidth()-dp(8))/(float)targetW,(getHeight()-dp(8))/(float)targetH);
   if(scale<=0)return;
   float w=targetW*scale,h=targetH*scale;
   screen.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);
   paint.setColor(theme.foreground(0xffc6cbd3));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1.5f));c.drawRoundRect(screen,dp(16),dp(16),paint);paint.setStyle(Paint.Style.FILL);
   Path path=new Path();path.addRoundRect(screen,dp(15),dp(15),Path.Direction.CW);
   c.save();c.clipPath(path);paint.setColor(MATTE);c.drawRect(screen,paint);
   if(image!=null){
    float[] r=crop.rect(image.getWidth(),image.getHeight(),w,h);
    c.drawBitmap(image,null,new RectF(screen.left+r[0],screen.top+r[1],screen.left+r[2],screen.top+r[3]),paint);
   }
   if(overlay!=null)c.drawBitmap(overlay,null,screen,paint);
   else drawPlaceholder(c);
   c.restore();
  }
  private void drawPlaceholder(Canvas c){
   // For images shared from another app, show the active theme's A–Z dock.
   float w=screen.width(),h=screen.height(),left=screen.left+w*.04f,right=screen.right-w*.04f;
   float dockH=w*.49f,top=screen.bottom-h*.045f-dockH,bottom=top+dockH;
   paint.setColor(theme.shellColor());c.drawRoundRect(left,top,right,bottom,w*.055f,w*.055f,paint);
   float gap=w*.012f,cell=(right-left-10*gap)/9f,keyH=cell*1.15f;
   paint.setTypeface(Typeface.DEFAULT);paint.setTextAlign(Paint.Align.CENTER);
   for(int i=0;i<27;i++){
    float x=left+gap+(i%9)*(cell+gap),y=top+gap+(i/9)*(keyH+gap);
    paint.setColor(theme.surface(0xff383c43));c.drawRoundRect(x,y,x+cell,y+keyH,cell*.23f,cell*.23f,paint);
    paint.setColor(fg);paint.setTextSize(cell*.48f);c.drawText(i==26?"#":String.valueOf((char)('A'+i)),x+cell/2,y+keyH/2-(paint.ascent()+paint.descent())/2,paint);
   }
   float y=top+gap+3*(keyH+gap);paint.setColor(theme.surface(0xff393d43));c.drawRoundRect(left+gap,y,right-gap,bottom-gap,w*.055f,w*.055f,paint);
   paint.setColor(fg);paint.setTextAlign(Paint.Align.LEFT);paint.setTextSize(w*.041f);c.drawText("Start Searching",left+gap*3,y+(bottom-gap-y)/2-(paint.ascent()+paint.descent())/2,paint);
  }
  @Override public boolean onTouchEvent(android.view.MotionEvent event){
   if(image==null||loading||applying)return false;
   int action=event.getActionMasked();
   if(action==MotionEvent.ACTION_DOWN){if(!screen.contains(event.getX(),event.getY()))return false;active=event.getPointerId(0);lastX=event.getX();lastY=event.getY();getParent().requestDisallowInterceptTouchEvent(true);}
   pinch.onTouchEvent(event);
   if(action==MotionEvent.ACTION_POINTER_UP){
    int index=event.getActionIndex();
    if(event.getPointerId(index)==active){int next=index==0?1:0;active=event.getPointerId(next);lastX=event.getX(next);lastY=event.getY(next);}
   }else if(action==MotionEvent.ACTION_MOVE){
    int index=event.findPointerIndex(active);
    if(index>=0){float x=event.getX(index),y=event.getY(index);if(!pinch.isInProgress()&&event.getPointerCount()==1){crop.drag(x-lastX,y-lastY,image.getWidth(),image.getHeight(),screen.width(),screen.height());invalidate();}lastX=x;lastY=y;}
   }else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){active=-1;getParent().requestDisallowInterceptTouchEvent(false);if(action==MotionEvent.ACTION_UP)performClick();}
   return true;
  }
  @Override public boolean performClick(){super.performClick();return true;}
 }
}

}
