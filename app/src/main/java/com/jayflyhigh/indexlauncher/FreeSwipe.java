package com.jayflyhigh.indexlauncher;

/** Explicit dwell spelling plus a geometry-only fallback for novel words. */
final class FreeSwipe {
 static final long DWELL=170;
 private final StringBuilder anchors=new StringBuilder();
 private int current=-1,first=-1;
 private long since;
 private boolean confirmed,departed,explicit;
 private int pauses;
 void start(int key,long time){
  anchors.setLength(0);first=current=key;since=time;confirmed=departed=explicit=false;pauses=0;
  if(key>=0&&key<26)anchors.append((char)('a'+key));
 }
 void clear(){anchors.setLength(0);first=current=-1;confirmed=departed=explicit=false;pauses=0;}
 private void confirm(long time){
  if(confirmed||current<0||current>=26||time-since<DWELL)return;
  confirmed=true;
  if(!departed&&current==first){explicit=true;return;}
  anchors.append((char)('a'+current));pauses++;
 }
 void visit(int key,long time){
  confirm(time);
  if(key==current)return;
  if(current==first)departed=true;
  current=key;since=time;confirmed=false;
 }
 boolean explicit(){return explicit;}
 int pauses(){return pauses;}
 String finish(int last,long time){
  visit(last,time);
  if(last>=0&&last<26&&!confirmed&&(anchors.length()==0||anchors.charAt(anchors.length()-1)!='a'+last))
   anchors.append((char)('a'+last));
  return anchors.toString();
 }
 static String corners(GridSpec grid,SwipePredictor.Trace trace,int first,int last){
  if(trace.count<2||first<0||first>=26||last<0||last>=26)return "";
  boolean[] keep=new boolean[trace.count];keep[0]=keep[trace.count-1]=true;
  float pitch=(grid.width(0)+grid.gap+grid.width(8)+grid.gap)/2f;
  simplify(trace.xy,0,trace.count-1,pitch*.32f,keep);
  StringBuilder out=new StringBuilder();out.append((char)('a'+first));
  for(int i=1;i<trace.count-1;i++)if(keep[i]){
   int key=SearchGlide.keyAt(grid,trace.xy[2*i],trace.xy[2*i+1],false);
   if(key>=0&&key<26&&out.charAt(out.length()-1)!='a'+key)out.append((char)('a'+key));
  }
  if(out.charAt(out.length()-1)!='a'+last)out.append((char)('a'+last));
  return out.toString();
 }
 private static void simplify(float[] xy,int start,int end,float tolerance,boolean[] keep){
  if(end-start<2)return;
  float ax=xy[2*start],ay=xy[2*start+1],dx=xy[2*end]-ax,dy=xy[2*end+1]-ay;
  float length=dx*dx+dy*dy,max=0;int far=-1;
  for(int i=start+1;i<end;i++){
   float x=xy[2*i]-ax,y=xy[2*i+1]-ay;
   float t=length==0?0:Math.max(0,Math.min(1,(x*dx+y*dy)/length));
   float ex=x-t*dx,ey=y-t*dy,d=ex*ex+ey*ey;
   if(d>max){max=d;far=i;}
  }
  if(far>=0&&max>tolerance*tolerance){
   keep[far]=true;simplify(xy,start,far,tolerance,keep);simplify(xy,far,end,tolerance,keep);
  }
 }
}
