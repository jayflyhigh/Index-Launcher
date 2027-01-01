package com.jayflyhigh.indexlauncher;

import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import java.io.*;

/** Capture only the real launcher controls on transparency, not the user's wallpaper. */
final class PanelImage {
 static final int REQUEST=84;
 static final String OVERLAY="wallpaper-preview-overlay.png";
 static void choose(Home home){
  Intent intent=new Intent(home,WallpaperEditor.class);
  int w=home.safe.getWidth(),h=home.safe.getHeight();
  if(w>0&&h>0){
   intent.putExtra("screenWidth",w);intent.putExtra("screenHeight",h);
   float factor=Math.min(1f,2048f/Math.max(w,h));
   Bitmap overlay=null;
   try{
    overlay=Bitmap.createBitmap(Math.max(1,Math.round(w*factor)),Math.max(1,Math.round(h*factor)),Bitmap.Config.ARGB_8888);
    Canvas c=new Canvas(overlay);c.scale(factor,factor);
    int left=home.safe.getPaddingLeft(),right=w-home.safe.getPaddingRight();
    int bottom=h-home.safe.getPaddingBottom();
    int dockHeight=home.controls.getPaddingTop()+home.keys.getHeight()+
     ((android.widget.LinearLayout.LayoutParams)home.keys.getLayoutParams()).bottomMargin+
     home.bar.getHeight()+home.controls.getPaddingBottom();
    int top=bottom-dockHeight;
    Drawable shell=home.surfaceDrawable(home.theme.dex()?home.theme.shellColor():0xff202329,22);
    shell.setBounds(left,top,right,bottom);shell.draw(c);
    int dx=left+home.controls.getPaddingLeft(),dy=top+home.controls.getPaddingTop();
    draw(c,home.keys,dx,dy);
    draw(c,home.bar,dx,dy+home.keys.getHeight()+((android.widget.LinearLayout.LayoutParams)home.keys.getLayoutParams()).bottomMargin);
    if(home.clock.getWidth()>0&&home.clock.getHeight()>0)
     draw(c,home.clock,left,home.safe.getPaddingTop()+home.dp(8));
    try(OutputStream out=new FileOutputStream(new File(home.getCacheDir(),OVERLAY))){
     if(overlay.compress(Bitmap.CompressFormat.PNG,100,out))intent.putExtra("overlay",true);
    }
   }catch(IOException|RuntimeException|OutOfMemoryError ignored){
    // The editor can still show the wallpaper without the controls.
   }finally{if(overlay!=null)overlay.recycle();}
  }
  home.startActivityForResult(intent,REQUEST);
 }
 private static void draw(Canvas c,View v,int x,int y){
  if(v.getWidth()<=0||v.getHeight()<=0)return;
  c.save();c.translate(x,y);v.draw(c);c.restore();
 }
}
