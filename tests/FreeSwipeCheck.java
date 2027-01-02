package com.jayflyhigh.indexlauncher;
import java.nio.file.*;
final class FreeSwipeCheck {
 public static void main(String[] args)throws Exception{
  SwipePredictor.Dictionary english=new SwipePredictor.Dictionary();
  int count=0;
  try(java.io.BufferedReader r=Files.newBufferedReader(Path.of("app/src/main/res/raw/swipe_english.txt"))){
   String word;while((word=r.readLine())!=null){english.addPlain(word);count++;}
  }
  assert count>100000:count;
  GridSpec grid=new GridSpec(360,240,4,56);
  for(String word:new String[]{"extraordinary","photosynthesis","unprecedented","refrigerator","onomatopoeia","cooperation","running","better","clouds"}){
   String result=SwipePredictor.predict(grid,SwipePredictorCheck.path(grid,word,8,0),word.charAt(0)-'a',word.charAt(word.length()-1)-'a',english);
   assert result.equals(word):word+" -> "+result;
  }
  SwipePredictor.Dictionary common=new SwipePredictor.Dictionary(),local=new SwipePredictor.Dictionary();
  SwipePredictor.addCommon(common);
  for(String name:new String[]{"Chrome","YouTube","Spotify","Camera","Calendar","WhatsApp"})local.add(name,true);
  for(String name:new String[]{"chrome","youtube","spotify","camera","calendar","whatsapp","weather","photosynthesis"}){
   SwipePredictor.Trace raw=SwipePredictorCheck.path(grid,name,12,2.5f),rounded=new SwipePredictor.Trace();
   for(int i=0;i<raw.count;i++){
    float x=0,y=0;int sampleCount=0;
    for(int j=Math.max(0,i-2);j<=Math.min(raw.count-1,i+2);j++){x+=raw.xy[2*j];y+=raw.xy[2*j+1];sampleCount++;}
    rounded.add(x/sampleCount+3,y/sampleCount-2);
   }
   java.util.List<String> matches=SwipePredictor.suggest(grid,rounded,name.charAt(0)-'a',name.charAt(name.length()-1)-'a',local,common,english);
   assert matches.contains(name):name+" rounded -> "+matches;
  }
  java.util.List<String> fuzzy=SwipePredictor.suggest(grid,SwipePredictorCheck.path(grid,"chrome",8,0),1,4,local,common,english);
  assert fuzzy.contains("chrome"):"off-center start -> "+fuzzy;
  assert fuzzy.size()<=3&&new java.util.HashSet<>(fuzzy).size()==fuzzy.size();
  FreeSwipe free=new FreeSwipe();
  free.start(16,0);free.visit(-1,200);free.visit(25,230);free.visit(-1,430);
  free.visit(23,455);free.visit(-1,655);free.visit(1,680);
  assert free.explicit();assert free.finish(1,720).equals("qzxb");
  free.clear();free.start(0,0);free.visit(1,200);free.visit(-1,410);free.visit(1,440);free.visit(-1,640);free.visit(2,670);
  assert free.finish(2,700).equals("abbc");
  free.clear();free.start(0,0);free.visit(-1,20);free.visit(1,40);free.visit(-1,65);free.visit(2,80);
  assert !free.explicit();assert free.finish(2,90).equals("ac");
  // X is collinear with Z and V: only a deliberate pause can distinguish it.
  assert FreeSwipe.corners(grid,SwipePredictorCheck.path(grid,"qzxv",10,0),16,21).equals("qzv");
  assert FreeSwipe.corners(grid,SwipePredictorCheck.path(grid,"qzav",10,0),16,21).equals("qzav");
  System.out.println(count+" offline words, unrestricted dwell spelling, repeated letters and unknown-path fallback passed");
 }
}
