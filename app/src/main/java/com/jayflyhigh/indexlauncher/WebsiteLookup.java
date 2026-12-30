package com.jayflyhigh.indexlauncher;

import android.graphics.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import javax.net.ssl.HttpsURLConnection;

/** Runs only when the user adds or explicitly refreshes a website. */
final class WebsiteLookup {
 String template="",icon="";
 private final long deadline=android.os.SystemClock.elapsedRealtime()+10000;
 private int remaining()throws IOException{
  long ms=deadline-android.os.SystemClock.elapsedRealtime();
  if(ms<=0||Thread.currentThread().isInterrupted())throw new InterruptedIOException();
  return (int)Math.min(ms,3200);
 }
 private byte[] fetch(String page,int limit)throws IOException{
  for(int i=0;i<4;i++){
   if(!page.startsWith("https://"))throw new IOException();
   URL url=new URL(page);
   for(InetAddress ip:InetAddress.getAllByName(url.getHost())){
    if(ip.isAnyLocalAddress()||ip.isLoopbackAddress()||ip.isLinkLocalAddress()||
     ip.isSiteLocalAddress()||ip.isMulticastAddress()||(ip.getAddress().length==16&&(ip.getAddress()[0]&254)==252))
     throw new IOException();
   }
   HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
   try{
    c.setConnectTimeout(remaining());c.setReadTimeout(remaining());
    c.setInstanceFollowRedirects(false);
    c.setRequestProperty("User-Agent","IndexLauncher/1.67 (Android; alias setup)");
    int status=c.getResponseCode();
    if(status>=300&&status<400){
     String location=c.getHeaderField("Location");
     if(location==null)throw new IOException();
     page=WebsiteAlias.resolve(page,location);continue;
    }
    if(status!=200)throw new IOException();
    try(InputStream in=c.getInputStream()){return read(in,limit);}
   }finally{c.disconnect();}
  }
  throw new IOException();
 }
 private byte[] read(InputStream in,int max)throws IOException{
  if(in==null)throw new IOException();
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  byte[] buffer=new byte[8192];
  while(out.size()<max){
   remaining();
   int n=in.read(buffer,0,Math.min(buffer.length,max-out.size()));
   if(n<=0)break;
   out.write(buffer,0,n);
  }
  return out.toByteArray();
 }
 static Bitmap decode(byte[] data){
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  BitmapFactory.decodeByteArray(data,0,data.length,o);
  if(o.outWidth<1||o.outHeight<1||o.outWidth>32768||o.outHeight>32768)return null;
  o.inSampleSize=1;
  while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>256)o.inSampleSize*=2;
  o.inJustDecodeBounds=false;
  return BitmapFactory.decodeByteArray(data,0,data.length,o);
 }
 static Bitmap bitmap(String icon){
  if(icon.isEmpty())return null;
  try{return decode(Base64.getDecoder().decode(icon));}catch(RuntimeException ignored){return null;}
 }
 private static String encode(byte[] data){
  Bitmap source=decode(data);
  if(source==null)return "";
  int w=source.getWidth(),h=source.getHeight();
  float scale=Math.min(1f,96f/Math.max(w,h));
  Bitmap small=Bitmap.createScaledBitmap(source,Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),true);
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  if(!small.compress(Bitmap.CompressFormat.WEBP,92,out)||out.size()>30000)return "";
  return Base64.getEncoder().encodeToString(out.toByteArray());
 }
 String uploaded(InputStream in)throws IOException{return encode(read(in,12*1024*1024));}
 void lookup(String page){
  template=WebsiteAlias.preset(page);
  String base=page.replaceFirst("^http:","https:");
  LinkedHashSet<String> icons=new LinkedHashSet<>();
  String descriptor="";
  try{
   String html=new String(fetch(base,384*1024),StandardCharsets.UTF_8);
   Matcher tags=Pattern.compile("(?is)<link\\b[^>]{1,4096}>").matcher(html);
   while(tags.find()){
    String tag=tags.group(),rel=WebsiteAlias.attr(tag,"rel").toLowerCase(Locale.ROOT);
    String href=WebsiteAlias.attr(tag,"href");
    if(href.isEmpty())continue;
    String url=WebsiteAlias.resolve(base,href);
    if(url.isEmpty())continue;
    if(rel.equals("search")&&WebsiteAlias.attr(tag,"type").contains("opensearchdescription"))descriptor=url;
    if((rel.equals("icon")||rel.equals("shortcut icon")||rel.equals("apple-touch-icon"))&&
       !url.endsWith(".svg")&&icons.size()<3)icons.add(url);
   }
   if(template.isEmpty())template=WebsiteAlias.form(base,html);
   if(template.isEmpty()&&!descriptor.isEmpty())
    template=WebsiteAlias.openSearch(base,new String(fetch(descriptor,65536),StandardCharsets.UTF_8));
  }catch(IOException|RuntimeException ignored){}
  icons.add(WebsiteAlias.resolve(base,"/favicon.ico"));
  icons.add(WebsiteAlias.resolve(base,"/apple-touch-icon.png"));
  for(String url:icons)try{
   icon=encode(fetch(url,512*1024));
   if(!icon.isEmpty())break;
  }catch(IOException|RuntimeException ignored){}
 }
}
