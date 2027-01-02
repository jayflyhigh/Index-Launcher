package com.jayflyhigh.indexlauncher;
final class SwipePredictorCheck {
 static SwipePredictor.Trace path(GridSpec grid,String word,int samples,float noise){
  SwipePredictor.Trace trace=new SwipePredictor.Trace();
  float px=0,py=0;boolean first=true;
  for(char c:word.toCharArray()){
   if(c==' ')continue;
   int k=c-'a';float x=grid.x(k)+grid.width(k)/2f,y=grid.y(k)+grid.keyHeight/2f;
   if(first){trace.add(x,y);first=false;}
   else for(int i=1;i<=samples;i++){
    float t=i/(float)samples;trace.add(px+(x-px)*t+noise*(float)Math.sin(i*2.7),py+(y-py)*t+noise*(float)Math.cos(i*2.7));
   }
   px=x;py=y;
  }
  trace.add(px,py);return trace;
 }
 public static void main(String[] args){
  SwipePredictor.Dictionary local=new SwipePredictor.Dictionary(),common=new SwipePredictor.Dictionary();
  for(String w:new String[]{"Chrome","Chat","Cat","Gmail","Google Maps","Jamie","James","Cameron","Camera","Spotify","Hello","Zoe","Zach"})local.add(w,true);
  SwipePredictor.addCommon(common);
  for(int width:new int[]{270,360,450,720}){
   GridSpec g=new GridSpec(width,240,4,56);
   for(String word:new String[]{"chrome","chat","cat","gmail","google maps","jamie","james","cameron","camera","spotify","hello","zoe","zach","weather","youtube","search"}){
    for(int samples:new int[]{1,5,12}){
     String actual=SwipePredictor.predict(g,path(g,word,samples,1),word.charAt(0)-'a',word.charAt(word.length()-1)-'a',local,common);
     assert actual.equals(word):word+" -> "+actual+" width="+width;
    }
   }
   assert SwipePredictor.predict(g,path(g,"qz",5,0),16,25,local,common).isEmpty();
  }
  System.out.println("Swipe prediction: app/contact names, web vocabulary, repeated letters, path sampling and unknown gestures passed");
 }
}
