package com.jayflyhigh.indexlauncher;

import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Attach the wallpaper page directly to the same root container as Lookup Settings. */
final class PanelImage {
 static void choose(Home home){
  if(home.wallpaperSession!=null)return;
  Bitmap overlay=null;
  int originalChildren=home.safe.getChildCount();
  try{
   int w=home.safe.getWidth(),h=home.safe.getHeight();
   overlay=capture(home,w,h);
   home.wallpaperSession=new WallpaperEditor.Session(home,w,h,overlay,null,null);
   home.updatePanel();
  }catch(RuntimeException|OutOfMemoryError error){
   android.util.Log.e("IndexWallpaper","Unable to open wallpaper editor",error);
   if(home.wallpaperSession!=null)home.wallpaperSession.close(false);
   else{
    if(overlay!=null&&!overlay.isRecycled())overlay.recycle();
    while(home.safe.getChildCount()>originalChildren)home.safe.removeViewAt(home.safe.getChildCount()-1);
    home.root.setVisibility(View.VISIBLE);
    home.root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
   }
   // Do not silently route to the system wallpaper menu.
   home.showDialogWindow(new AlertDialog.Builder(home)
    .setTitle("Wallpaper editor could not open")
    .setMessage("Please try again. Error: "+error.getClass().getSimpleName())
    .setPositiveButton("OK",null).create());
  }
 }
 private static Bitmap capture(Home home,int w,int h){
  if(w<=0||h<=0)return null;
  float factor=Math.min(1f,2048f/Math.max(w,h));
  Bitmap overlay=null;
  try{
   overlay=Bitmap.createBitmap(Math.max(1,Math.round(w*factor)),Math.max(1,Math.round(h*factor)),Bitmap.Config.ARGB_8888);
   Canvas c=new Canvas(overlay);c.scale(factor,factor);
   int left=home.safe.getPaddingLeft(),right=w-home.safe.getPaddingRight();
   int bottom=h-home.safe.getPaddingBottom();
   int gap=((android.widget.LinearLayout.LayoutParams)home.keys.getLayoutParams()).bottomMargin;
   int keyHeight=home.keys.getVisibility()==View.VISIBLE?home.keys.getHeight():0;
   int handleHeight=home.keyboardHandle.getVisibility()==View.VISIBLE?home.keyboardHandle.getHeight():0;
   int dockHeight=home.controls.getPaddingTop()+handleHeight+keyHeight+gap+home.bar.getHeight()+home.controls.getPaddingBottom();
   int top=bottom-dockHeight;
   Drawable shell=home.dockSurface();
   shell.setBounds(left,top,right,bottom);shell.draw(c);
   int dx=left+home.controls.getPaddingLeft(),dy=top+home.controls.getPaddingTop();
   if(keyHeight>0)draw(c,home.keys,dx,dy);
   if(handleHeight>0)draw(c,home.keyboardHandle,left+home.keyboardHandle.getLeft(),dy+keyHeight+gap);
   draw(c,home.bar,dx,dy+handleHeight+keyHeight+gap);
   if(home.clock.getWidth()>0&&home.clock.getHeight()>0)
    draw(c,home.clock,left,home.safe.getPaddingTop()+home.dp(8));
   return overlay;
  }catch(RuntimeException|OutOfMemoryError error){if(overlay!=null)overlay.recycle();return null;}
 }
 private static void draw(Canvas c,View v,int x,int y){
  if(v.getWidth()<=0||v.getHeight()<=0)return;
  c.save();c.translate(x,y);c.clipRect(0,0,v.getWidth(),v.getHeight());v.draw(c);c.restore();
 }
}
