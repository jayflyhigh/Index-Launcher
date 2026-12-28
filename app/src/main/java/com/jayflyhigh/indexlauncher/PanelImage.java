package com.jayflyhigh.indexlauncher;
import android.content.*;
import android.graphics.*;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.util.AtomicFile;
import java.io.*;

final class PanelImage {
 private static AtomicFile file(Context c){return new AtomicFile(new File(c.getFilesDir(),"panel.png"));}
 static void remove(Context c){file(c).delete();}
 static Bitmap load(Context c)throws IOException{
  AtomicFile f=file(c);
  if(!f.getBaseFile().exists())return null;
  try(InputStream in=f.openRead()){return BitmapFactory.decodeStream(in);}
 }
 static Bitmap save(Context c,Uri uri)throws IOException{
  ContentResolver resolver=c.getContentResolver();
  Bitmap b;
  if(Build.VERSION.SDK_INT>=28){
   b=ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver,uri),(d,info,source)->{
    d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
    int w=info.getSize().getWidth(),h=info.getSize().getHeight();
    float ratio=Math.min(1f,2048f/Math.max(w,h));
    d.setTargetSize(Math.max(1,Math.round(w*ratio)),Math.max(1,Math.round(h*ratio)));
   });
  }else{
   BitmapFactory.Options opt=new BitmapFactory.Options();
   opt.inJustDecodeBounds=true;
   try(InputStream in=resolver.openInputStream(uri)){BitmapFactory.decodeStream(in,null,opt);}
   if(opt.outWidth<=0||opt.outHeight<=0)throw new IOException();
   opt.inJustDecodeBounds=false;opt.inSampleSize=1;
   while(Math.max(opt.outWidth,opt.outHeight)/opt.inSampleSize>2048)opt.inSampleSize*=2;
   try(InputStream in=resolver.openInputStream(uri)){b=BitmapFactory.decodeStream(in,null,opt);}
   if(b==null)throw new IOException();
   try(InputStream in=resolver.openInputStream(uri)){
    ExifInterface exif=new ExifInterface(in);
    Matrix m=new Matrix();
    switch(exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,1)){
     case 2:m.setScale(-1,1);break;
     case 3:m.setRotate(180);break;
     case 4:m.setScale(1,-1);break;
     case 5:m.setRotate(90);m.postScale(-1,1);break;
     case 6:m.setRotate(90);break;
     case 7:m.setRotate(-90);m.postScale(-1,1);break;
     case 8:m.setRotate(-90);break;
    }
    if(!m.isIdentity())b=Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);
   }catch(IOException ignored){}
  }
  AtomicFile f=file(c);
  FileOutputStream out=f.startWrite();
  try{
   if(!b.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException();
   f.finishWrite(out);
  }catch(IOException|RuntimeException|OutOfMemoryError e){f.failWrite(out);throw e;}
  return b;
 }
}
