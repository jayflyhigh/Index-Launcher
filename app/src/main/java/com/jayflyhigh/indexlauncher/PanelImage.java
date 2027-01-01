package com.jayflyhigh.indexlauncher;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.Toast;

/** Open a real modal editor on Home; no activity/task transition is required. */
final class PanelImage {
 static void choose(Home home){
  if(home.wallpaperSession!=null)return;
  Dialog dialog=new Dialog(home,android.R.style.Theme_Material_NoActionBar);
  dialog.setCanceledOnTouchOutside(false);
  try{
   int w=home.safe.getWidth(),h=home.safe.getHeight();
   WallpaperEditor.Session session=new WallpaperEditor.Session(home,dialog,w,h,null,null,null);
   home.wallpaperSession=session;
   dialog.setOnDismissListener(d->{
    session.destroy();
    if(home.wallpaperSession==session)home.wallpaperSession=null;
   });
   // Show the editor first, then add the current launcher's controls on a transparent layer.
   home.safe.post(()->{if(home.wallpaperSession==session)session.overlay(capture(home,w,h));});
  }catch(RuntimeException|OutOfMemoryError error){
   android.util.Log.e("IndexWallpaper","Unable to open wallpaper editor",error);
   if(dialog.isShowing())dialog.dismiss();
   Toast.makeText(home,"Opening Android wallpaper picker",Toast.LENGTH_SHORT).show();
   try{home.startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));}
   catch(android.content.ActivityNotFoundException|SecurityException e){Toast.makeText(home,"Choose a wallpaper in Android Settings",Toast.LENGTH_LONG).show();}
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
   int dockHeight=home.controls.getPaddingTop()+home.keys.getHeight()+gap+home.bar.getHeight()+home.controls.getPaddingBottom();
   int top=bottom-dockHeight;
   Drawable shell=home.surfaceDrawable(home.theme.dex()?home.theme.shellColor():0xff202329,22);
   shell.setBounds(left,top,right,bottom);shell.draw(c);
   int dx=left+home.controls.getPaddingLeft(),dy=top+home.controls.getPaddingTop();
   draw(c,home.keys,dx,dy);draw(c,home.bar,dx,dy+home.keys.getHeight()+gap);
   if(home.clock.getWidth()>0&&home.clock.getHeight()>0)
    draw(c,home.clock,left,home.safe.getPaddingTop()+home.dp(8));
   return overlay;
  }catch(RuntimeException|OutOfMemoryError error){if(overlay!=null)overlay.recycle();return null;}
 }
 private static void draw(Canvas c,View v,int x,int y){
  if(v.getWidth()<=0||v.getHeight()<=0)return;
  c.save();c.translate(x,y);v.draw(c);c.restore();
 }
}
