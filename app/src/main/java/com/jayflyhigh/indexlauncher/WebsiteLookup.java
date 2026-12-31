package com.jayflyhigh.indexlauncher;

import android.graphics.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import java.util.function.Consumer;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

/** Runs only when the user adds or explicitly refreshes a website. */
final class WebsiteLookup {
 String template="",icon="";
 private long deadline=android.os.SystemClock.elapsedRealtime()+18000;
 private int requestTimeout=3200;
 private int remaining()throws IOException{
  long ms=deadline-android.os.SystemClock.elapsedRealtime();
  if(ms<=0||Thread.currentThread().isInterrupted())throw new InterruptedIOException();
  return (int)Math.min(ms,requestTimeout);
 }
 private String fetchedPage,sourceSize;
 private boolean placeholder;
 private byte[] fetch(String page,int limit,boolean asset)throws IOException{
  sourceSize=null;placeholder=false;
  for(int i=0;i<4;i++){
   if(!page.startsWith("https://"))throw new IOException();
   URL url=new URL(page);
   requirePublicHost(url.getHost());
   HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
   try{
    c.setConnectTimeout(remaining());c.setReadTimeout(remaining());
    c.setInstanceFollowRedirects(false);
    c.setRequestProperty("User-Agent","IndexLauncher/1.85 (Android; https://github.com/jayflyhigh/Index-Launcher; icon lookup)");
    int status=c.getResponseCode();
    if(status>=300&&status<400){
     String location=c.getHeaderField("Location");
     if(location==null)throw new IOException();
     page=asset?WebsiteIconCandidate.resolve(page,location):WebsiteAlias.resolve(page,location);continue;
    }
    if(status!=200)throw new IOException();
    fetchedPage=page;
    sourceSize=c.getHeaderField("X-Icon-Source-Size");
    placeholder="true".equalsIgnoreCase(c.getHeaderField("X-Icon-Fallback"))||
     "true".equalsIgnoreCase(c.getHeaderField("X-Icon-Stand-In"));
    try(InputStream in=c.getInputStream()){return read(in,limit);}
   }finally{c.disconnect();}
  }
  throw new IOException();
 }
 private static void requirePublicHost(String host)throws IOException{
  for(InetAddress ip:InetAddress.getAllByName(host)){
   byte[] a=ip.getAddress();
   if(ip.isAnyLocalAddress()||ip.isLoopbackAddress()||ip.isLinkLocalAddress()||
    ip.isSiteLocalAddress()||ip.isMulticastAddress()||
    (a.length==16&&(a[0]&254)==252)||
    (a.length==4&&(a[0]&255)==100&&(a[1]&192)==64))throw new IOException();
  }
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
 private static Bitmap raster(byte[] data){
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  BitmapFactory.decodeByteArray(data,0,data.length,o);
  if(o.outWidth<1||o.outHeight<1||o.outWidth>16384||o.outHeight>16384)return null;
  o.inSampleSize=1;
  while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>512)o.inSampleSize*=2;
  o.inJustDecodeBounds=false;
  o.inPreferredConfig=Bitmap.Config.ARGB_8888;
  return BitmapFactory.decodeByteArray(data,0,data.length,o);
 }
 private static long uint(byte[] data,int i){
  return (data[i]&255L)|((data[i+1]&255L)<<8)|((data[i+2]&255L)<<16)|((data[i+3]&255L)<<24);
 }
 static Bitmap decode(byte[] data){
  // Modern multi-resolution ICO files often embed a full 256px PNG.
  // Decode their individual images, rather than accepting a tiny first frame.
  Bitmap best=raster(data);
  if(data.length>=6&&data[0]==0&&data[1]==0&&data[2]==1&&data[3]==0){
   int count=(data[4]&255)|((data[5]&255)<<8);
   for(int i=0;i<Math.min(64,count)&&6+i*16+16<=data.length;i++){
    int entry=6+i*16;
    long length=uint(data,entry+8),offset=uint(data,entry+12);
    if(length<8||offset<6L+count*16L||offset+length>data.length)continue;
    if((data[(int)offset]&255)!=137||data[(int)offset+1]!=80||data[(int)offset+2]!=78||data[(int)offset+3]!=71)continue;
    Bitmap frame=raster(Arrays.copyOfRange(data,(int)offset,(int)(offset+length)));
    if(quality(frame)>quality(best)){if(best!=null)best.recycle();best=frame;}
    else if(frame!=null)frame.recycle();
   }
  }
  return best;
 }
 private static int quality(Bitmap bitmap){
  return bitmap==null?0:WebsiteIconCandidate.quality(bitmap.getWidth(),bitmap.getHeight());
 }
 static Bitmap bitmap(String icon){
  if(icon.isEmpty())return null;
  try{return decode(Base64.getDecoder().decode(icon));}catch(RuntimeException ignored){return null;}
 }
 static int quality(String icon){
  Bitmap b=bitmap(icon);int score=quality(b);if(b!=null)b.recycle();return score;
 }
 private static String encode(Bitmap source){
  if(source==null)return "";
  int w=source.getWidth(),h=source.getHeight();
  // Preserve transparency and as much real resolution as the existing backup
  // record permits. Never enlarge small icons or force them into a square.
  for(int size:new int[]{256,192,160,128,96}){
   float scale=Math.min(1f,(float)size/Math.max(w,h));
   Bitmap scaled=Bitmap.createScaledBitmap(source,Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),true);
   try{
    ByteArrayOutputStream out=new ByteArrayOutputStream();
    if(scaled.compress(Bitmap.CompressFormat.PNG,100,out)&&out.size()<=30000)
     return Base64.getEncoder().encodeToString(out.toByteArray());
    for(int q:new int[]{100,95,90}){
     out.reset();
     Bitmap.CompressFormat format=q==100&&android.os.Build.VERSION.SDK_INT>=30?
      Bitmap.CompressFormat.WEBP_LOSSLESS:Bitmap.CompressFormat.WEBP;
     if(scaled.compress(format,q,out)&&out.size()<=30000)
      return Base64.getEncoder().encodeToString(out.toByteArray());
    }
   }finally{if(scaled!=source)scaled.recycle();}
  }
  return "";
 }
 String uploaded(InputStream in)throws IOException{
  Bitmap source=decode(read(in,12*1024*1024));
  try{return encode(source);}finally{if(source!=null)source.recycle();}
 }
 // Accept only a user-selected raster image from Google Images, never a page or local file.
 String selectedImage(String address)throws IOException{
  if(address==null||address.isEmpty())return "";
  byte[] data;
  if(address.startsWith("data:image/")){
   int comma=address.indexOf(',');
   if(comma<0||comma>64||address.length()>12*1024*1024||
      !address.substring(0,comma).matches("data:image/(png|jpeg|jpg|webp|gif|bmp|x-icon|vnd\\.microsoft\\.icon);base64"))return "";
   data=Base64.getDecoder().decode(address.substring(comma+1));
  }else{
   String url=WebsiteAlias.normalize(address);
   if(!address.startsWith("https://")||!url.startsWith("https://"))return "";
   data=fetch(url,8*1024*1024,true);
  }
  Bitmap source=decode(data);
  try{return encode(source);}finally{if(source!=null)source.recycle();}
 }
 private Map<String,WebsiteIconCandidate> discover(String page,boolean searchTemplate){
  if(searchTemplate)template=WebsiteAlias.preset(page);
  String base=page.replaceFirst("^http:","https:");
  Map<String,WebsiteIconCandidate> icons=new LinkedHashMap<>();
  String descriptor="",manifest="";
  try{
   String html=new String(fetch(base,384*1024,false),StandardCharsets.UTF_8);
   base=fetchedPage;
   Matcher tags=Pattern.compile("(?is)<link\\b[^>]{1,4096}>").matcher(html);
   while(tags.find()){
    String tag=tags.group(),rel=WebsiteAlias.attr(tag,"rel").toLowerCase(Locale.ROOT);
    String href=WebsiteAlias.attr(tag,"href");
    if(href.isEmpty())continue;
    if(rel.equals("search")&&WebsiteAlias.attr(tag,"type").contains("opensearchdescription"))
     descriptor=WebsiteAlias.resolve(base,href);
    if(rel.equals("manifest")&&manifest.isEmpty())manifest=WebsiteIconCandidate.resolve(base,href);
    WebsiteIconCandidate.fromLink(icons,base,tag);
   }
   if(!searchTemplate)brandAssets(icons,base,html);
   if(searchTemplate&&template.isEmpty())template=WebsiteAlias.form(base,html);
   if(searchTemplate&&template.isEmpty()&&!descriptor.isEmpty())
    template=WebsiteAlias.openSearch(base,new String(fetch(descriptor,65536,false),StandardCharsets.UTF_8));
  }catch(IOException|RuntimeException ignored){}
  if(!manifest.isEmpty())try{
   JSONObject json=new JSONObject(new String(fetch(manifest,128*1024,true),StandardCharsets.UTF_8));
   String manifestBase=fetchedPage;
   JSONArray list=json.optJSONArray("icons");
   if(list!=null)for(int i=0;i<Math.min(40,list.length());i++){
    JSONObject item=list.optJSONObject(i);if(item==null)continue;
    String purpose=item.optString("purpose","any");
    List<String> purposes=Arrays.asList(purpose.split("\\s+"));
    if(!purposes.contains("any")&&(searchTemplate||!purposes.contains("maskable")))continue;
    WebsiteIconCandidate.add(icons,manifestBase,item.optString("src"),item.optString("sizes"),item.optString("type"),128);
   }
  }catch(IOException|RuntimeException|JSONException ignored){}
  WebsiteIconCandidate.add(icons,base,"/apple-touch-icon.png","","",144);
  WebsiteIconCandidate.add(icons,base,"/favicon.ico","","",16);
  if(!searchTemplate){
   WebsiteIconCandidate.add(icons,base,"/apple-touch-icon-precomposed.png","","",80);
   for(String path:new String[]{"/favicon.png","/favicon-32x32.png","/favicon-96x96.png",
    "/apple-touch-icon-180x180.png","/android-chrome-192x192.png","/android-chrome-512x512.png"})
    WebsiteIconCandidate.add(icons,base,path,"","",12);
  }
  return icons;
 }
 private void brandAssets(Map<String,WebsiteIconCandidate> icons,String base,String html){
  Matcher tags=Pattern.compile("(?is)<meta\\b[^>]{1,4096}>").matcher(html);
  while(tags.find()){
   String tag=tags.group(),key=WebsiteAlias.attr(tag,"property").toLowerCase(Locale.ROOT);
   if(key.isEmpty())key=WebsiteAlias.attr(tag,"name").toLowerCase(Locale.ROOT);
   String content=WebsiteAlias.attr(tag,"content");
   if(key.equals("og:logo")||key.equals("msapplication-tileimage")||
      (key.equals("og:image")||key.equals("twitter:image"))&&WebsiteIconCandidate.logoAsset(content))
    WebsiteIconCandidate.add(icons,base,content,"","",120);
  }
  Matcher scripts=Pattern.compile("(?is)<script\\b([^>]*)>(.{1,65536}?)</script\\s*>").matcher(html);
  int count=0;
  while(scripts.find()&&count<8){
   if(!WebsiteAlias.attr(scripts.group(1),"type").equalsIgnoreCase("application/ld+json"))continue;
   count++;
   try{jsonLogos(icons,base,new JSONTokener(scripts.group(2)).nextValue(),0);}
   catch(JSONException|RuntimeException ignored){}
  }
  Matcher images=Pattern.compile("(?is)<img\\b[^>]{1,4096}>").matcher(html);
  int accepted=0;
  while(images.find()&&accepted<8){
   String tag=images.group(),src=WebsiteAlias.attr(tag,"src");
   String alt=WebsiteAlias.attr(tag,"alt");
   if(!WebsiteIconCandidate.logoAsset(src)&&!WebsiteIconCandidate.logoAsset(alt))continue;
   if(!WebsiteIconCandidate.logoAsset(alt)&&!WebsiteIconCandidate.logoAsset(WebsiteAlias.attr(tag,"class"))&&
    !WebsiteIconCandidate.logoAsset(WebsiteAlias.attr(tag,"id")))continue;
   WebsiteIconCandidate.add(icons,base,src,"","",64);accepted++;
  }
 }
 private void jsonLogos(Map<String,WebsiteIconCandidate> icons,String base,Object item,int depth){
  if(depth>5||icons.size()>70)return;
  if(item instanceof JSONArray){
   JSONArray array=(JSONArray)item;
   for(int i=0;i<Math.min(20,array.length());i++)jsonLogos(icons,base,array.opt(i),depth+1);
  }else if(item instanceof JSONObject){
   JSONObject node=(JSONObject)item;
   Object logo=node.opt("logo");
   if(logo instanceof String)WebsiteIconCandidate.add(icons,base,(String)logo,"","",140);
   if(logo instanceof JSONObject){
    JSONObject image=(JSONObject)logo;
    String url=image.optString("url",image.optString("contentUrl"));
    WebsiteIconCandidate.add(icons,base,url,"","",140);
   }
   for(String key:new String[]{"@graph","publisher","organization","brand","provider"})
    jsonLogos(icons,base,node.opt(key),depth+1);
  }
 }
 void lookup(String page){
  Map<String,WebsiteIconCandidate> icons=discover(page,true);
  Bitmap best=null;
  int attempts=0;
  try{
   for(WebsiteIconCandidate candidate:WebsiteIconCandidate.ranked(icons)){
    if(attempts++>=10||quality(best)>=WebsiteIconCandidate.TARGET)break;
    try{
     remaining();
     Bitmap current=decode(fetch(candidate.url,2*1024*1024,true));
     if(quality(current)>quality(best)){if(best!=null)best.recycle();best=current;}
     else if(current!=null)current.recycle();
    }catch(IOException|RuntimeException ignored){}
   }
   icon=encode(best);
  }finally{if(best!=null)best.recycle();}
 }
 static WebsiteIconChoice choice(String encoded){return choice(encoded,"Website");}
 static WebsiteIconChoice choice(String encoded,String source){
  Bitmap bitmap=bitmap(encoded);
  if(bitmap==null)return null;
  Bitmap sample=null;
  try{
   int width=bitmap.getWidth(),height=bitmap.getHeight();
   sample=Bitmap.createScaledBitmap(bitmap,WebsiteIconChoice.SAMPLE,WebsiteIconChoice.SAMPLE,true);
   int[] pixels=new int[WebsiteIconChoice.SAMPLE*WebsiteIconChoice.SAMPLE];
   sample.getPixels(pixels,0,WebsiteIconChoice.SAMPLE,0,0,WebsiteIconChoice.SAMPLE,WebsiteIconChoice.SAMPLE);
   return new WebsiteIconChoice(encoded,width,height,pixels,source);
  }finally{if(sample!=null&&sample!=bitmap)sample.recycle();bitmap.recycle();}
 }
 // Emit previews as each site's actual image arrives, rather than stopping at the first HD result.
 void siteChoices(String page,Consumer<WebsiteIconChoice> emit){
  Map<String,WebsiteIconCandidate> icons=discover(page,false);
  int attempts=0;
  for(WebsiteIconCandidate candidate:WebsiteIconCandidate.ranked(icons)){
   if(attempts++>=20||Thread.currentThread().isInterrupted())break;
   Bitmap current=null;
   try{
    remaining();
    current=decode(fetch(candidate.url,2*1024*1024,true));
    if(current!=null&&!placeholder){
     WebsiteIconChoice found=choice(encode(current));
     if(found!=null)emit.accept(found);
    }
   }catch(IOException|RuntimeException ignored){}
   finally{if(current!=null)current.recycle();}
  }
 }
 private Bitmap providerImage(String url,int index)throws IOException{
  Bitmap candidate=decode(fetch(url,2*1024*1024,true));
  if(candidate==null)return null;
  if(placeholder){candidate.recycle();return null;}
  if(index==0){
   int nativeSize=WebsiteIconCandidate.sourceQuality(sourceSize);
   // A resized tiny favicon must not masquerade as a native HD image.
   if(nativeSize<=0){candidate.recycle();return null;}
   if(nativeSize<Math.min(candidate.getWidth(),candidate.getHeight())){
    float ratio=(float)nativeSize/Math.min(candidate.getWidth(),candidate.getHeight());
    Bitmap original=candidate;
    candidate=Bitmap.createScaledBitmap(original,Math.max(1,Math.round(original.getWidth()*ratio)),
     Math.max(1,Math.round(original.getHeight()*ratio)),true);
    if(original!=candidate)original.recycle();
   }
  }
  return candidate;
 }
 void providerChoice(String page,int index,Consumer<WebsiteIconChoice> emit){
  deadline=android.os.SystemClock.elapsedRealtime()+12000;requestTimeout=6500;
  List<String> urls=WebsiteIconCandidate.pickerUrls(page);
  if(index<0||index>=urls.size())return;
  Bitmap candidate=null;
  try{
   requirePublicHost(WebsiteIconCandidate.fallbackDomain(page));
   candidate=providerImage(urls.get(index),index);
   if(candidate!=null){WebsiteIconChoice found=choice(encode(candidate),WebsiteIconCandidate.pickerSource(index));if(found!=null)emit.accept(found);}
  }catch(IOException|RuntimeException ignored){}
  finally{if(candidate!=null)candidate.recycle();}
 }
 // Browse additional actual logo variants from Commons, not just mirrors of
 // a site's one favicon. Only public-domain/CC0 files are included because
 // icon records contain no licence attribution metadata.
 void commonsChoices(String page,String label,int offset,Consumer<WebsiteIconChoice> emit){
  deadline=android.os.SystemClock.elapsedRealtime()+22000;requestTimeout=5000;
  String domain=WebsiteIconCandidate.fallbackDomain(page);
  String brand=WebsiteIconCandidate.brandQuery(label);
  if(domain.isEmpty()||brand.isEmpty())return;
  try{
   requirePublicHost(domain);
   String query=WebsiteIconCandidate.commonsQuery(brand,offset);
   JSONObject result=new JSONObject(new String(fetch(query,384*1024,true),StandardCharsets.UTF_8));
   JSONObject data=result.optJSONObject("query");
   JSONArray pages=data==null?null:data.optJSONArray("pages");
   if(pages==null)return;
   List<JSONObject> candidates=new ArrayList<>();
   for(int i=0;i<Math.min(12,pages.length());i++){
    JSONObject file=pages.optJSONObject(i);if(file!=null)candidates.add(file);
   }
   candidates.sort((a,b)->Integer.compare(a.optInt("index",999),b.optInt("index",999)));
   for(JSONObject file:candidates){
    if(Thread.currentThread().isInterrupted())break;
    if(!WebsiteIconCandidate.logoTitle(file.optString("title"),brand))continue;
    JSONArray info=file.optJSONArray("imageinfo");
    JSONObject image=info==null?null:info.optJSONObject(0);
    if(image==null)continue;
    JSONObject meta=image.optJSONObject("extmetadata");
    JSONObject license=meta==null?null:meta.optJSONObject("LicenseShortName");
    JSONObject attribution=meta==null?null:meta.optJSONObject("AttributionRequired");
    if(license==null||!WebsiteIconCandidate.publicDomain(license.optString("value"))||
       attribution!=null&&"true".equalsIgnoreCase(attribution.optString("value")))continue;
    String thumb=image.optString("thumburl",image.optString("url"));
    if(!thumb.startsWith("https://upload.wikimedia.org/"))continue;
    Bitmap candidate=null;
    try{
     remaining();
     candidate=decode(fetch(thumb,2*1024*1024,true));
     if(candidate!=null){
      WebsiteIconChoice found=choice(encode(candidate),"Commons");
      if(found!=null)emit.accept(found);
     }
    }catch(IOException|RuntimeException ignored){}
    finally{if(candidate!=null)candidate.recycle();}
   }
  }catch(IOException|RuntimeException|JSONException ignored){}
 }
 /** Independent deadline: a slow site does not consume the fallback's budget. */
 String fallback(String page,int currentQuality){
  if(!WebsiteIconCandidate.needsFallback(currentQuality))return "";
  deadline=android.os.SystemClock.elapsedRealtime()+25000;requestTimeout=8000;
  List<String> urls=WebsiteIconCandidate.fallbackUrls(page);
  if(urls.isEmpty())return "";
  try{requirePublicHost(WebsiteIconCandidate.fallbackDomain(page));}
  catch(IOException|RuntimeException ignored){return "";}
  String best="";
  int score=currentQuality;
  for(int i=0;i<urls.size();i++){
   Bitmap candidate=null;
   try{
    candidate=providerImage(urls.get(i),i);
    if(quality(candidate)<=score)continue;
    String encoded=encode(candidate);
    int stored=quality(encoded);
    if(stored>score){best=encoded;score=stored;}
    if(!WebsiteIconCandidate.needsFallback(score))break;
   }catch(IOException|RuntimeException ignored){}
   finally{if(candidate!=null)candidate.recycle();}
  }
  return best;
 }
}
