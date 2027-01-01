package com.jayflyhigh.indexlauncher;
import android.app.WallpaperManager;
import android.app.WallpaperColors;
import android.content.*;
import android.graphics.*;
import android.os.Build;
import java.util.ArrayList;
import java.io.*;
import android.util.AtomicFile;
import android.os.ParcelFileDescriptor;

/** No storage permission needed; modern Android exposes only a few colors for other apps' wallpaper. */
final class WallpaperColorSource {
 private static final String CACHE="indexWallpaperPaletteCache";
 private static AtomicFile sampleFile(Context context){return new AtomicFile(new File(context.getFilesDir(),"wallpaper-sample.png"));}
 /** On recent Android the wallpaper bitmap is private to the system. Only use a matching
  * private copy of the user-selected crop, or a system wallpaper file if Android permits it.
  */
 static Bitmap loadSample(Context context){
  try{
   WallpaperManager wm=WallpaperManager.getInstance(context);
   int id=wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM);
   SharedPreferences cache=context.getSharedPreferences(CACHE,0);
   if(id>0&&cache.getInt("sample-id",-1)==id){
    try(FileInputStream file=sampleFile(context).openRead()){
     Bitmap bitmap=BitmapFactory.decodeStream(file);
     if(bitmap!=null&&id==wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM))return bitmap;
     if(bitmap!=null)bitmap.recycle();
    }catch(IOException ignored){}
   }
   if(Build.VERSION.SDK_INT<33){
    try(ParcelFileDescriptor fd=wm.getWallpaperFile(WallpaperManager.FLAG_SYSTEM)){
     if(fd!=null){
      Bitmap bitmap=BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor());
      if(bitmap!=null&&id==wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM))return bitmap;
      if(bitmap!=null)bitmap.recycle();
     }
    }
   }
  }catch(IOException|RuntimeException|OutOfMemoryError ignored){}
  return null;
 }
 private static void rememberSample(Context context,Bitmap crop,int id){
  SharedPreferences cache=context.getSharedPreferences(CACHE,0);
  cache.edit().remove("sample-id").commit();
  AtomicFile file=sampleFile(context);
  FileOutputStream output=null;
  try{
   if(id<=0)return;
   output=file.startWrite();
   if(!crop.compress(Bitmap.CompressFormat.PNG,100,output))throw new IOException("Unable to cache wallpaper");
   file.finishWrite(output);output=null;
   if(id==WallpaperManager.getInstance(context).getWallpaperId(WallpaperManager.FLAG_SYSTEM))cache.edit().putInt("sample-id",id).commit();
  }catch(IOException|RuntimeException|OutOfMemoryError ignored){if(output!=null)file.failWrite(output);}
 }

 static int[] scan(Context context){
  try{
   WallpaperManager wm=WallpaperManager.getInstance(context);
   SharedPreferences cache=context.getSharedPreferences(CACHE,0);
   if(cache.getInt("id",-1)>0&&cache.getInt("id",-1)==wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM)){
    WallpaperPalette cached=WallpaperPalette.decode(cache.getString("palette",""));
    if(cached!=null&&cached.colors.length>0)return cached.colors;
   }
   if(Build.VERSION.SDK_INT>=27)return colors(wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM));
  }catch(RuntimeException ignored){}
  return new int[0];
 }
 static int[] colors(WallpaperColors colors){
  if(colors==null)return new int[0];
  ArrayList<Integer> found=new ArrayList<>();
  if(colors.getPrimaryColor()!=null)found.add(colors.getPrimaryColor().toArgb());
  if(colors.getSecondaryColor()!=null)found.add(colors.getSecondaryColor().toArgb());
  if(colors.getTertiaryColor()!=null)found.add(colors.getTertiaryColor().toArgb());
  int[] result=new int[found.size()];for(int i=0;i<result.length;i++)result[i]=found.get(i);
  return WallpaperPalette.filter(result);
 }
 static void remember(Context context,Bitmap crop){
  try{
   Bitmap tiny=Bitmap.createScaledBitmap(crop,64,64,true);
   int[] pixels=new int[64*64];tiny.getPixels(pixels,0,64,0,0,64,64);
   if(tiny!=crop)tiny.recycle();
   int[] colors=WallpaperPalette.dominant(pixels);
   int id=WallpaperManager.getInstance(context).getWallpaperId(WallpaperManager.FLAG_SYSTEM);
   rememberSample(context,crop,id);
   if(id>0&&colors.length>0)context.getSharedPreferences(CACHE,0).edit().putInt("id",id).putString("palette",new WallpaperPalette(1,0,0,70,0,colors).encode()).apply();
  }catch(RuntimeException|OutOfMemoryError ignored){}
 }
}
