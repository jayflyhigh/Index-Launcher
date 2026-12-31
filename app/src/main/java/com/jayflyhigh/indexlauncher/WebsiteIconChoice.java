package com.jayflyhigh.indexlauncher;

import java.util.*;

/** A bounded, deduplicated list of real, stored icon previews. */
final class WebsiteIconChoice {
 static final int SAMPLE=16, LIMIT=36;
 final String encoded,source;
 final int width,height,score;
 final int[] sample;
 WebsiteIconChoice(String encoded,int width,int height,int[] sample){
  this(encoded,width,height,sample,"Website");
 }
 WebsiteIconChoice(String encoded,int width,int height,int[] sample,String source){
  this.encoded=encoded;this.width=width;this.height=height;this.sample=sample;this.source=source;
  score=WebsiteIconCandidate.quality(width,height);
 }
 String resolution(){return width+" × "+height;}
 boolean sameArt(WebsiteIconChoice other){
  if(encoded.equals(other.encoded))return true;
  if(sample.length!=SAMPLE*SAMPLE||other.sample.length!=sample.length)return false;
  if(Math.abs((double)width/height-(double)other.width/other.height)>.12)return false;
  long difference=0;int visible=0;
  for(int i=0;i<sample.length;i++){
   int a=sample[i],b=other.sample[i],aa=a>>>24,ba=b>>>24;
   if(Math.max(aa,ba)<12)continue;
   visible++;
   difference+=Math.abs(aa-ba);
   // Compare premultiplied colors so invisible RGB values do not count.
   for(int shift=0;shift<=16;shift+=8)
    difference+=Math.abs(((a>>>shift)&255)*aa/255-((b>>>shift)&255)*ba/255);
  }
  return visible>0&&difference<=visible*24L;
 }
 static boolean merge(List<WebsiteIconChoice> choices,WebsiteIconChoice incoming){
  if(incoming==null||incoming.encoded.isEmpty()||incoming.score<=0)return false;
  for(int n=0;n<choices.size();n++){
   WebsiteIconChoice existing=choices.get(n);
   if(existing.sameArt(incoming)){
    if(existing.score>=incoming.score)return false;
    choices.remove(n);break;
   }
  }
  choices.add(incoming);
  choices.sort((a,b)->Integer.compare(b.score,a.score));
  if(choices.size()>LIMIT)choices.subList(LIMIT,choices.size()).clear();
  return choices.contains(incoming);
 }
}
