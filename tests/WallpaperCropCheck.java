package com.jayflyhigh.indexlauncher;
final class WallpaperCropCheck {
 static void near(float a,float b){assert Math.abs(a-b)<.02f:a+" != "+b;}
 public static void main(String[] args){
  WallpaperCrop c=new WallpaperCrop();
  for(int iw:new int[]{360,720,1080,1920,4096})for(int ih:new int[]{360,720,1920,4096})
  for(int w:new int[]{320,480,720,1080,1440})for(int h:new int[]{640,800,1920,2560}){
   c.reset(true);float[] r=c.rect(iw,ih,w,h);
   assert r[0]<=.01f&&r[1]<=.01f&&r[2]>=w-.01f&&r[3]>=h-.01f;
   c.drag(50000,-50000,iw,ih,w,h);r=c.rect(iw,ih,w,h);
   assert r[0]<=.01f&&r[1]<=.01f&&r[2]>=w-.01f&&r[3]>=h-.01f;
   c.zoom(10);assert c.zoom==4f;
   r=c.rect(iw,ih,w,h);float[] scaled=c.rect(iw,ih,w/2f,h/2f);
   for(int i=0;i<4;i++)near(r[i]/2,scaled[i]);
   c.reset(false);r=c.rect(iw,ih,w,h);
   assert r[0]>=-.01f&&r[1]>=-.01f&&r[2]<=w+.01f&&r[3]<=h+.01f;
   near((r[2]-r[0])/(r[3]-r[1]),iw/(float)ih);
  }
  System.out.println("Wallpaper crop checks passed");
 }
}
