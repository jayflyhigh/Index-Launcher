package com.jayflyhigh.indexlauncher;

import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Default theme's direct wallpaper eyedropper. The draft never affects preferences until Save. */
final class WallpaperColorsPage {
 final Home h;
 final Bitmap wallpaper;
 final FrameLayout page;
 final PickerView picker;
 final Marker marker;
 final LinearLayout saveRow;
 final TextView name,hex;
 final View swatch;
 WallpaperPalette draft;
 int color;
 float x,y;
 boolean initialized,closed;
 private static final int PANEL=0xff202329,FG=0xfff4f5f7;
 static void show(Home h){
  if(h.theme!=LauncherTheme.DEFAULT||h.colorsPage!=null||h.wallpaperSession!=null)return;
  AlertDialog loading=h.busyDialog("Opening Color Picker…");
  h.worker.execute(()->{
   Bitmap picture=WallpaperColorSource.loadSample(h);
   h.runOnUiThread(()->{
    if(h.isFinishing()||h.isDestroyed()||!loading.isShowing()){
     if(picture!=null)picture.recycle();return;
    }
    loading.dismiss();
    if(h.theme!=LauncherTheme.DEFAULT||h.colorsPage!=null||h.wallpaperSession!=null){
     if(picture!=null)picture.recycle();return;
    }
    if(picture==null){
     h.showDialogWindow(new AlertDialog.Builder(h)
      .setTitle("Choose your wallpaper")
      .setMessage("Android hasn't made the current wallpaper image available. Choose and apply your wallpaper once in Index to enable exact color picking. Your wallpaper won't change until you press Apply wallpaper.")
      .setNegativeButton("Cancel",null)
      .setPositiveButton("Choose wallpaper",(d,w)->{h.pickerAfterWallpaper=true;PanelImage.choose(h);}).create());
     return;
    }
    h.setSettingsVisible(false);
    h.colorsPage=new WallpaperColorsPage(h,picture);
    h.root.setVisibility(View.INVISIBLE);
    h.root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    h.safe.addView(h.colorsPage.page,-1,-1);
    h.safe.setBackgroundColor(Color.TRANSPARENT);
   });
  });
 }
 WallpaperColorsPage(Home home,Bitmap bitmap){
  h=home;wallpaper=bitmap;draft=h.wallpaperPalette;
  page=new FrameLayout(h){
   @Override protected void onMeasure(int w,int height){
    int width=View.MeasureSpec.getSize(w),available=View.MeasureSpec.getSize(height);
    if(saveRow!=null){
     FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)saveRow.getLayoutParams();
     Dock layout=new Dock(width,available);
     lp.bottomMargin=layout.dockHeight+dp(6);
     lp.height=layout.saveHeight;
    }
    super.onMeasure(w,height);
   }
  };
  page.setClickable(true);
  picker=new PickerView();
  page.addView(picker,-1,-1);
  saveRow=h.box(false);
  saveRow.setPadding(dp(8),dp(3),dp(4),dp(3));
  saveRow.setBackground(round(PANEL,18,0));
  swatch=new View(h);swatch.setBackground(round(0xff777777,10,0xffffffff));
  saveRow.addView(swatch,dp(34),dp(34));
  LinearLayout text=h.box(true);text.setGravity(Gravity.CENTER_VERTICAL);
  text.setPadding(dp(8),0,dp(6),0);
  name=label("Color Picker",15,FG,true);
  hex=label("Drag anywhere to move",11,0xffc6cbd3,false);
  text.addView(name,-1,0);((LinearLayout.LayoutParams)name.getLayoutParams()).weight=1;
  text.addView(hex,-1,0);((LinearLayout.LayoutParams)hex.getLayoutParams()).weight=1;
  h.grow(saveRow,text);
  TextView save=label("Save",16,FG,true);save.setGravity(Gravity.CENTER);
  save.setBackground(round(0xff245840,14,0));save.setFocusable(true);
  save.setContentDescription("Save selected wallpaper color");
  save.setOnClickListener(v->{if(initialized)close(true);});
  saveRow.addView(save,dp(88),-1);
  FrameLayout.LayoutParams row=new FrameLayout.LayoutParams(-1,dp(52),Gravity.BOTTOM);
  page.addView(saveRow,row);
  // Marker draws above the save card too, without intercepting any touches.
  marker=new Marker();marker.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  page.addView(marker,-1,-1);
 }
 private int dp(float value){return h.dp(value);}
 private GradientDrawable round(int color,int radius,int outline){
  GradientDrawable result=new GradientDrawable();result.setColor(color);result.setCornerRadius(dp(radius));
  if(outline!=0)result.setStroke(Math.max(1,dp(1.5f)),outline);return result;
 }
 private TextView label(String value,int size,int color,boolean bold){
  TextView t=new TextView(h);t.setText(value);t.setTextColor(color);t.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
  t.setSingleLine(false);t.setHorizontallyScrolling(false);t.setMaxLines(1);t.setGravity(Gravity.CENTER_VERTICAL);t.setIncludeFontPadding(false);
  t.setAutoSizeTextTypeUniformWithConfiguration(dp(9),Math.max(dp(10),dp(size)),1,android.util.TypedValue.COMPLEX_UNIT_PX);return t;
 }
 private final class Dock {
  final int pad,barHeight,gap,saveHeight,dockHeight,top,clockHeight;
  final GridSpec grid;
  Dock(int width,int height){
   pad=Math.min(dp(8),Math.max(1,width/25));
   gap=Math.max(1,Math.min(dp(8),height/30));
   clockHeight=Math.max(1,Math.min(dp(48),height/8));
   saveHeight=Math.max(1,Math.min(dp(52),height/7));
   barHeight=Math.max(1,Math.min(dp(52),height/7));
   int room=Math.max(0,height-clockHeight-saveHeight-barHeight-4*gap-2*pad);
   grid=new GridSpec(Math.max(0,width-2*pad),room,dp(3),dp(56));
   dockHeight=2*pad+grid.height+gap+barHeight;
   top=height-dockHeight;
  }
 }
 private RectF wallpaperBounds(int width,int height){
  // The applied crop covers the whole home window, including the launcher's side padding.
  float left=-h.safe.getPaddingLeft(),top=-h.safe.getPaddingTop();
  float right=width+h.safe.getPaddingRight(),bottom=height+h.safe.getPaddingBottom();
  // Use the same center-crop rectangle for rendering and sampling, including rotation.
  float widthAvail=right-left,heightAvail=bottom-top;
  float scale=Math.max(widthAvail/wallpaper.getWidth(),heightAvail/wallpaper.getHeight());
  float imageW=wallpaper.getWidth()*scale,imageH=wallpaper.getHeight()*scale;
  float l=left+(widthAvail-imageW)/2,t=top+(heightAvail-imageH)/2;
  return new RectF(l,t,l+imageW,t+imageH);
 }
 private void choose(float px,float py){
  if(closed||wallpaper.isRecycled()||picker.getWidth()<=0||picker.getHeight()<=0)return;
  x=Math.max(0,Math.min(picker.getWidth()-1,px));y=Math.max(0,Math.min(picker.getHeight()-1,py));
  RectF bounds=wallpaperBounds(picker.getWidth(),picker.getHeight());
  int sx=ColorPickerMath.coordinate(x,bounds.left,bounds.width(),wallpaper.getWidth());
  int sy=ColorPickerMath.coordinate(y,bounds.top,bounds.height(),wallpaper.getHeight());
  int sampled=wallpaper.getPixel(sx,sy)|0xff000000;
  if(!initialized||sampled!=color){
   color=sampled;draft=ColorPickerMath.palette(color);
   name.setText(ColorPickerMath.name(color));hex.setText(ColorPickerMath.hex(color));swatch.setBackground(round(color,10,0xffffffff));
   picker.invalidate();
  }
  initialized=true;marker.invalidate();
 }
 void close(boolean save){
  if(closed)return;
  h.safe.removeView(page);h.colorsPage=null;
  h.root.setVisibility(View.VISIBLE);
  h.root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
  h.updatePanel();h.safe.requestApplyInsets();
  if(save&&initialized){
   h.prefs.edit().putString(WallpaperPalette.KEY,draft.encode()).apply();destroy();h.recreate();
  }else{
   destroy();if(h.adaptiveRefreshPending)h.adaptiveWallpaperChanged();
  }
 }
 void destroy(){if(closed)return;closed=true;if(!wallpaper.isRecycled())wallpaper.recycle();}
 final class PickerView extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  final ColorPickerMath.Drag drag=new ColorPickerMath.Drag();
  int activePointer=-1;
  PickerView(){super(h);setFocusable(true);setClickable(true);setContentDescription("Wallpaper color picker. Drag anywhere to move the circle without covering it, or tap to select a color. Use arrow keys for precise movement.");}
  @Override protected void onSizeChanged(int w,int height,int oldW,int oldH){
   super.onSizeChanged(w,height,oldW,oldH);
   if(w>0&&height>0)choose(oldW>0?x*w/oldW:w/2f,oldH>0?y*height/oldH:height*.34f);
  }
  void movePicker(float touchX,float touchY){
   if(drag.move(touchX,touchY,ViewConfiguration.get(h).getScaledTouchSlop(),getWidth(),getHeight()))
    choose(drag.x,drag.y);
  }
  void endGesture(){
   activePointer=-1;
   if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
  }
  @Override public boolean onTouchEvent(MotionEvent e){
   switch(e.getActionMasked()){
    case MotionEvent.ACTION_DOWN:
     getParent().requestDisallowInterceptTouchEvent(true);
     activePointer=e.getPointerId(0);
     // Do not move on down: a distant finger can move the existing marker
     // without obscuring it. A quick tap still selects an absolute point.
     drag.begin(x,y,e.getX(),e.getY());return true;
    case MotionEvent.ACTION_MOVE:{
     int i=e.findPointerIndex(activePointer);
     if(i>=0)movePicker(e.getX(i),e.getY(i));
     return true;
    }
    case MotionEvent.ACTION_POINTER_UP:
     if(e.getPointerId(e.getActionIndex())==activePointer)endGesture();
     return true;
    case MotionEvent.ACTION_UP:{
     int i=e.findPointerIndex(activePointer);
     if(i>=0){
      movePicker(e.getX(i),e.getY(i));
      if(!drag.dragging){choose(e.getX(i),e.getY(i));performClick();}
     }
     endGesture();return true;
    }
    case MotionEvent.ACTION_CANCEL:endGesture();return true;
    default:return true;
   }
  }
  @Override public boolean performClick(){super.performClick();return true;}
  @Override public boolean onKeyDown(int code,KeyEvent event){
   float step=dp(5);
   switch(code){
    case KeyEvent.KEYCODE_DPAD_LEFT:choose(x-step,y);return true;
    case KeyEvent.KEYCODE_DPAD_RIGHT:choose(x+step,y);return true;
    case KeyEvent.KEYCODE_DPAD_UP:choose(x,y-step);return true;
    case KeyEvent.KEYCODE_DPAD_DOWN:choose(x,y+step);return true;
    default:return super.onKeyDown(code,event);
   }
  }
  void rect(Canvas c,float l,float t,float r,float b,int radius,int token){
   int face=h.theme.surface(token);
   p.setStyle(Paint.Style.FILL);p.setColor(face);
   c.drawRoundRect(l,t,r,b,dp(radius),dp(radius),p);
   if(h.theme.colorPickerOutlineToken(token)){
    float line=Math.max(1,dp(1)),half=line/2f;
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(line);p.setColor(h.theme.colorPickerEdge(face));
    c.drawRoundRect(l+half,t+half,r-half,b-half,Math.max(0,dp(radius)-half),Math.max(0,dp(radius)-half),p);
    p.setStyle(Paint.Style.FILL);
   }
  }
  void dot(Canvas c,float x,float y,float radius,int token){
   if(h.theme.exactPicker()){
    p.setColor(h.theme.colorPickerEdge(h.theme.surface(0xff383c43)));c.drawCircle(x,y,radius*1.45f,p);
   }
   p.setColor(h.theme.dotColor(token,false));c.drawCircle(x,y,radius,p);
  }
  void text(Canvas c,String s,float x,float y,float size,float maxWidth,int fg,boolean bold){
   p.setColor(fg);p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);
   float wide=p.measureText(s);if(wide>maxWidth&&wide>0)p.setTextSize(size*maxWidth/wide);
   c.drawText(s,x,y-(p.ascent()+p.descent())/2,p);
  }
  @Override protected void onDraw(Canvas c){
   super.onDraw(c);
   if(closed||wallpaper.isRecycled()||getWidth()<=0||getHeight()<=0)return;
   int w=getWidth(),height=getHeight();Dock d=new Dock(w,height);
   p.setColor(Color.WHITE);p.setAlpha(255);c.drawBitmap(wallpaper,null,wallpaperBounds(w,height),p);
   LauncherTheme.configure(h.theme,draft);
   try{
    int fg=h.theme.foreground(0xfff4f5f7);
    float clockTop=dp(6),clockBottom=clockTop+d.clockHeight;
    rect(c,0,clockTop,w,clockBottom,24,0xf5111418);
    String now=new SimpleDateFormat(android.text.format.DateFormat.is24HourFormat(h)?"HH:mm":"h:mm a",Locale.getDefault()).format(new Date());
    String date=new SimpleDateFormat("EEE, MMM d",Locale.getDefault()).format(new Date());
    float clockY=(clockTop+clockBottom)/2;
    text(c,now,w*.17f,clockY,dp(19),w*.30f,fg,true);
    text(c,"|",w*.33f,clockY,dp(16),dp(10),fg,false);
    text(c,date,w*.50f,clockY,dp(15),w*.30f,fg,false);
    text(c,"|",w*.67f,clockY,dp(16),dp(10),fg,false);
    float batteryX=w*.76f,batteryW=Math.min(dp(24),w*.075f);
    p.setColor(fg);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.5f));c.drawRoundRect(batteryX-batteryW/2,clockY-dp(6),batteryX+batteryW/2,clockY+dp(6),dp(2),dp(2),p);p.setStyle(Paint.Style.FILL);
    c.drawRect(batteryX+batteryW/2,clockY-dp(2),batteryX+batteryW/2+dp(3),clockY+dp(2),p);
    text(c,h.battery==null?"—":h.battery.getText().toString(),w*.89f,clockY,dp(16),w*.16f,fg,true);
    rect(c,0,d.top,w,height,22,0xff202329);
    for(int i=0;i<GridSpec.COUNT;i++){
     int left=d.pad+d.grid.x(i),top=d.top+d.pad+d.grid.y(i),kw=d.grid.width(i),kh=d.grid.keyHeight;
     rect(c,left,top,left+kw,top+kh,8,0xff383c43);
     float center=left+kw/2f;
     text(c,i==26?"#":String.valueOf((char)('A'+i)),center,top+kh/2f,Math.min(dp(19),kh*.49f),kw*.8f,fg,false);
     int dots=h.buttons[i] instanceof Home.Key?((Home.Key)h.buttons[i]).dots:0;
     float radius=Math.max(1,Math.min(kw,kh)*.052f);
     if((dots&PanelState.APP_DOT)!=0)dot(c,center,top+kh*.13f,radius,0xff91edba);
     if((dots&PanelState.ALIAS_DOT)!=0)dot(c,center,top+kh*.87f,radius*1.18f,0xffd8acff);
     if((dots&PanelState.CONTACT_DOT)!=0)dot(c,center,top+kh*.87f,radius,0xff72deff);
    }
    float barTop=d.top+d.pad+d.grid.height+d.gap,barBottom=barTop+d.barHeight;
    rect(c,d.pad,barTop,w-d.pad,barBottom,26,0xff393d43);
    int lookup=Math.min(dp(85),w/3);float lookupLeft=w-d.pad-lookup-dp(4),mid=(barTop+barBottom)/2;
    text(c,"Start Searching",(lookupLeft+d.pad)/2,mid,dp(17),Math.max(1,lookupLeft-d.pad-dp(12)),fg,false);
    rect(c,lookupLeft,barTop+dp(6),w-d.pad-dp(4),barBottom-dp(6),18,0xff24272e);
    p.setColor(fg);float icon=lookupLeft+dp(9);
    for(int ix=0;ix<2;ix++)for(int iy=0;iy<2;iy++)c.drawRoundRect(icon+ix*dp(6),mid-dp(5)+iy*dp(6),icon+ix*dp(6)+dp(4),mid-dp(1)+iy*dp(6),dp(1),dp(1),p);
    text(c,"Lookup",lookupLeft+lookup*.64f,mid,dp(13),lookup*.55f,fg,false);
   }finally{LauncherTheme.configure(h.theme,h.wallpaperPalette);}
  }
 }
 final class Marker extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  Marker(){super(h);setClickable(false);setFocusable(false);}
  @Override protected void onDraw(Canvas c){
   if(!initialized||closed)return;
   float r=dp(21);
   // The center remains the real sampled pixel even along screen edges.
   p.setStyle(Paint.Style.FILL);p.setColor(0x90000000);c.drawCircle(x,y,r+dp(3),p);
   p.setColor(color);c.drawCircle(x,y,r,p);
   p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));c.drawCircle(x,y,r,p);
   p.setColor(WallpaperPalette.luminance(color)>.4?Color.BLACK:Color.WHITE);p.setStrokeWidth(dp(1.3f));
   c.drawLine(x-dp(6),y,x+dp(6),y,p);c.drawLine(x,y-dp(6),x,y+dp(6),p);p.setStyle(Paint.Style.FILL);
  }
 }
}
