package com.jayflyhigh.indexlauncher;

/** One transform shared by both the preview and the bitmap written to Android. */
final class WallpaperCrop {
 static final float MAX_ZOOM=4f;
 boolean fill=true;
 float zoom=1f,x=0f,y=0f;
 void reset(boolean fill){this.fill=fill;zoom=1f;x=y=0f;}
 void zoom(float value){zoom=clamp(value,1f,MAX_ZOOM);}
 static float clamp(float v,float lo,float hi){return Math.max(lo,Math.min(hi,v));}
 float[] rect(float iw,float ih,float w,float h){
  if(iw<=0||ih<=0||w<=0||h<=0)return new float[]{0,0,0,0};
  float scale=(fill?Math.max(w/iw,h/ih):Math.min(w/iw,h/ih))*zoom;
  float dw=iw*scale,dh=ih*scale;
  float left=(w-dw)*.5f+x*Math.max(0,(dw-w)*.5f);
  float top=(h-dh)*.5f+y*Math.max(0,(dh-h)*.5f);
  return new float[]{left,top,left+dw,top+dh};
 }
 void drag(float dx,float dy,float iw,float ih,float w,float h){
  float[] r=rect(iw,ih,w,h);
  float hx=Math.max(0,(r[2]-r[0]-w)*.5f),hy=Math.max(0,(r[3]-r[1]-h)*.5f);
  x=hx>0?clamp(x+dx/hx,-1,1):0;
  y=hy>0?clamp(y+dy/hy,-1,1):0;
 }
}
