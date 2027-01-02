package com.jayflyhigh.indexlauncher;

import java.util.*;

/** Immutable, bounded wallpaper palette; independent of Android and safe to persist. */
final class WallpaperPalette {
 static final String KEY="wallpaperColors";
 static final int OFF=0, MANUAL=1, AUTOMATIC=2;
 static final String[] STYLES={"Balanced","Vibrant","Muted","Monochrome"};
 static final String[] TONES={"Auto","Light","Dark"};
 final int mode,style,tone,intensity,index;
 final int[] colors;
 private int cachedLightControlEdge,cachedDarkControlEdge;
 WallpaperPalette(int mode,int style,int tone,int intensity,int index,int[] colors){
  this.mode=clamp(mode,0,2);this.style=clamp(style,0,3);this.tone=clamp(tone,0,2);
  this.intensity=clamp(intensity,0,100);
  this.colors=filter(colors);
  this.index=clamp(index,0,Math.max(0,this.colors.length-1));
 }
 static WallpaperPalette off(){return new WallpaperPalette(OFF,0,0,70,0,new int[0]);}
 boolean enabled(){return mode!=OFF&&colors.length>0&&intensity>0;}
 // The eyedropper has always saved this single-color profile. Recognize
 // existing saved picks too, without changing their backup format.
 boolean exactPicker(){return mode==MANUAL&&style==1&&tone==0&&intensity==100&&colors.length==1;}
 boolean light(boolean base){
  if(exactPicker())return contrast(0xff000000,seed())>=contrast(0xffffffff,seed());
  if(tone!=0)return tone==1;
  if(colors.length==0)return base;
  double brightness=luminance(seed());
  // Auto follows clearly light/dark wallpapers, but preserves theme identity for mid-tones.
  return brightness>.58||brightness>=.16&&base;
 }
 WallpaperPalette withColors(int[] next){return new WallpaperPalette(mode,style,tone,intensity,index,next);}
 String encode(){
  StringBuilder s=new StringBuilder().append(mode).append(',').append(style).append(',').append(tone).append(',').append(intensity).append(',').append(index);
  for(int color:colors)s.append(',').append(Integer.toHexString(color));return s.toString();
 }
 static WallpaperPalette decode(String value){
  if(value==null||value.length()>160)return null;
  try{
   String[] a=value.split(",",-1);if(a.length<5||a.length>13)return null;
   int[] first=new int[5];for(int i=0;i<5;i++)first[i]=Integer.parseInt(a[i]);
   if(first[0]<0||first[0]>2||first[1]<0||first[1]>3||first[2]<0||first[2]>2||first[3]<0||first[3]>100||first[4]<0||first[4]>Math.max(0,a.length-6))return null;
   int[] colors=new int[a.length-5];
   for(int i=0;i<colors.length;i++){if(!a[i+5].matches("[fF]{2}[0-9a-fA-F]{6}"))return null;colors[i]=(int)Long.parseLong(a[i+5],16);}
   return new WallpaperPalette(first[0],first[1],first[2],first[3],first[4],colors);
  }catch(RuntimeException e){return null;}
 }
 static WallpaperPalette read(String value){WallpaperPalette p=decode(value);return p==null?off():p;}
 static int clamp(int v,int lo,int hi){return Math.max(lo,Math.min(hi,v));}
 static int blend(int a,int b,double amount){
  int r=0xff000000;
  for(int shift:new int[]{16,8,0})r|=(int)Math.round(((a>>shift&255)*(1-amount)+(b>>shift&255)*amount))<<shift;
  return r;
 }
 static double luminance(int c){
  double total=0;double[] w={.2126,.7152,.0722};
  for(int i=0;i<3;i++){double v=(c>>(16-i*8)&255)/255.;total+=w[i]*(v<=.04045?v/12.92:Math.pow((v+.055)/1.055,2.4));}return total;
 }
 static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
 static int over(int color,int background){return blend(background,color,(color>>>24)/255.);}
 static int ensure(int color,int against,boolean lightText){
  int toward=lightText?0xffffffff:0xff111111;
  for(int i=0;i<20&&contrast(color,against)<4.5;i++)color=blend(color,toward,.16);
  return color;
 }
 static int[] filter(int[] input){
  if(input==null)return new int[0];
  ArrayList<Integer> distinct=new ArrayList<>();
  for(int value:input){
   int c=value|0xff000000;boolean close=false;
   for(int d:distinct){int r=(c>>16&255)-(d>>16&255),g=(c>>8&255)-(d>>8&255),b=(c&255)-(d&255);if(r*r+g*g+b*b<1800){close=true;break;}}
   if(!close)distinct.add(c);if(distinct.size()==8)break;
  }
  int[] r=new int[distinct.size()];for(int i=0;i<r.length;i++)r[i]=distinct.get(i);return r;
 }
 /** Quantize the actual crop, rank by frequency and prefer useful chroma over near-black/white. */
 static int[] dominant(int[] pixels){
  int[] counts=new int[4096];long[] rs=new long[4096],gs=new long[4096],bs=new long[4096];
  for(int c:pixels){if((c>>>24)<128)continue;int r=c>>16&255,g=c>>8&255,b=c&255,k=(r>>4)*256+(g>>4)*16+(b>>4);counts[k]++;rs[k]+=r;gs[k]+=g;bs[k]+=b;}
  ArrayList<Integer> bins=new ArrayList<>();for(int i=0;i<counts.length;i++)if(counts[i]>0)bins.add(i);
  bins.sort((a,b)->Double.compare(score(b,counts),score(a,counts)));
  int[] ranked=new int[bins.size()];for(int i=0;i<ranked.length;i++){int k=bins.get(i),n=counts[k];ranked[i]=0xff000000|(int)(rs[k]/n)<<16|(int)(gs[k]/n)<<8|(int)(bs[k]/n);}
  return filter(ranked);
 }
 private static double score(int k,int[] count){
  int r=k>>8,g=k>>4&15,b=k&15,max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
  return count[k]*(max<2||min>13?.65:1+Math.min(10,max-min)*.035);
 }
 int seed(){
  int color=colors.length==0?0xff687b91:colors[index];
  if(exactPicker())return color;
  int avg=((color>>16&255)+(color>>8&255)+(color&255))/3;
  int neutral=0xff000000|avg<<16|avg<<8|avg;
  if(style==3)return neutral;
  // Limit saturation even in Vibrant; soften weak/dirty colors using their own gray.
  return blend(color,neutral,style==1?.12:style==2?.68:.38);
 }
 int text(boolean light){return exactPicker()?(light?0xff000000:0xffffffff):light?0xff17191e:0xfff4f5f7;}
 int muted(boolean light){
  int muted=light?0xff41454d:0xffd7dbe2;
  // Adjust the foreground, never the picked background.
  if(exactPicker()&&contrast(muted,seed())<4.5)return text(light);
  return muted;
 }
 int accent(int original,boolean light){
  int c=original;
  if(light){if(original==0xff72deff)c=0xff17577b;else if(original==0xffd8acff)c=0xff583780;else c=0xff205c3b;}
  if(exactPicker()){
   int toward=text(light);
   for(int i=0;i<32&&contrast(c,seed())<4.5;i++)c=blend(c,toward,.18);
   if(contrast(c,seed())<4.5)c=toward;
  }
  return c;
 }
 // Category surfaces retain a distinct green/blue hue at full picker
 // strength. Wallpaper tint affects the surrounding UI, not category identity.
 int categorySurface(int token,boolean light){
  int base=light?(token==0xff264f78?0xffcfe5fa:0xffcdebdc):(token==0xff264f78?0xff264f78:0xff20543d);
  int mixed=exactPicker()?base:blend(base,seed(),.12*intensity/100.);
  int toward=light?0xffffffff:0xff000000;
  for(int i=0;i<30&&contrast(muted(light),mixed)<5.6;i++)mixed=blend(mixed,toward,.12);
  return mixed;
 }
 // Role-specific lightness keeps clock, shell, dock, keys and search visually distinct.
 int surface(int base,int role,boolean light,boolean glass){
  // Opaque, unmodified RGB on every recolored UI face. No tint, darken,
  // saturation adjustment or wallpaper-dependent alpha is applied.
  if(exactPicker())return seed();
  int neutral=light?(role==0?0xfff1f2f5:role==1?0xffd9dee7:role==2?0xfffafafa:0xffe5e9ef):
    (role==0?0xff10141c:role==1?0xff161c27:role==2?0xff343e4d:0xff252f3e);
  int target=blend(neutral,seed(),light?.16:style==1?.42:.30);
  // Intensity mixes native color with the harmonized role, unless a different tone was chosen.
  int mixed=blend(base,target,intensity/100.);
  if((luminance(base)>.35)!=light)mixed=blend(neutral,target,intensity/100.);
  int alpha=glass?Math.max(base>>>24,light?237:222):255;
  if(!glass&&(base>>>24)<255)alpha=Math.max(base>>>24,238);
  // Check text and muted text against worst-case underlying wallpaper and highlight.
  int against=light?0xff000000:0xffffffff;
  int fg=muted(light);
  int solid=light?0xffffffff:0xff000000;
  for(int i=0;i<30;i++){
   int actual=over(alpha<<24|(mixed&0xffffff),against);
   if(contrast(fg,actual)>=5.6&&contrast(text(light),actual)>=5.6)break;
   mixed=blend(mixed,solid,.12);
  }
  return alpha<<24|(mixed&0xffffff);
 }
 /**
  * A shared dock outline, harmonized with the chosen color but never allowed
  * to disappear into either the panel or its normal controls.
  */
 int controlEdge(boolean light){
  if(exactPicker())return text(light);
  int cached=light?cachedLightControlEdge:cachedDarkControlEdge;
  if(cached!=0)return cached;
  int[] faces={
   surface(0xff202329,1,light,false),
   surface(0xff383c43,2,light,false),
   surface(0xff393d43,2,light,false),
   surface(0xff24272e,3,light,false),
   categorySurface(0xff20543d,light),
   categorySurface(0xff264f78,light),
   surface(0xff583780,3,light,false)
  };
  int candidate=blend(seed(),light?0xff20252d:0xffa8b5c8,.55);
  int toward=light?0xff000000:0xffffffff;
  for(int i=0;i<32;i++){
   boolean visible=true;
   for(int face:faces)if(contrast(candidate,face)<3.1){visible=false;break;}
   if(visible)break;
   candidate=blend(candidate,toward,.16);
  }
  if(light)cachedLightControlEdge=candidate;else cachedDarkControlEdge=candidate;
  return candidate;
 }
 // A selected key may invert its face. Keep the outline distinct from that face as well.
 int controlEdgeFor(int face,boolean light){
  int panel=surface(0xff202329,1,light,false);
  int actual=over(face,panel);
  int line=controlEdge(light);
  if(contrast(line,actual)>=3.0)return line;
  int dark=0xff000000,bright=0xffffffff;
  int toward=contrast(dark,actual)>=contrast(bright,actual)?dark:bright;
  for(int i=0;i<32&&contrast(line,actual)<3.1;i++)line=blend(line,toward,.16);
  return line;
 }
 int edge(int original,boolean light){return exactPicker()?controlEdge(light):blend(original,blend(seed(),light?0xff20242b:0xffe2e5ed,.48),intensity/100.);}
}
