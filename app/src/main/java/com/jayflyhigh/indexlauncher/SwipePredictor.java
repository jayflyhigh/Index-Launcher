package com.jayflyhigh.indexlauncher;

import java.text.Normalizer;
import java.util.*;

/** Offline gesture recognition using the actual alphabet-key geometry. */
final class SwipePredictor {
 private static final int SAMPLES=32,MAX_POINTS=512;
 private static final java.util.regex.Pattern MARKS=java.util.regex.Pattern.compile("\\p{M}+");
 private static final java.util.regex.Pattern NONLETTERS=java.util.regex.Pattern.compile("[^a-z]+");
 static final class Trace {
  final float[] xy=new float[MAX_POINTS*2];
  int count;
  void clear(){count=0;}
  void add(float x,float y){
   if(count>0&&Math.hypot(x-xy[2*count-2],y-xy[2*count-1])<2)return;
   if(count==MAX_POINTS){
    for(int i=1;i<MAX_POINTS/2;i++){
     xy[2*i]=xy[4*i];xy[2*i+1]=xy[4*i+1];
    }
    count=MAX_POINTS/2;
   }
   xy[count*2]=x;xy[count*2+1]=y;count++;
  }
 }
 static final class Word {
  final String text,letters;
  final boolean local;
  Word(String text,String letters,boolean local){this.text=text;this.letters=letters;this.local=local;}
 }
 static final class Dictionary {
  final Map<Integer,List<Word>> byEnds=new HashMap<>();
  final Set<String> words=new HashSet<>();
  void add(String label,boolean local){
   if(label==null)return;
   String normalized=NONLETTERS.matcher(MARKS.matcher(Normalizer.normalize(label,Normalizer.Form.NFD)).replaceAll("").toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
   if(normalized.isEmpty())return;
   addWord(normalized,local);
   if(normalized.indexOf(' ')>=0)for(String part:normalized.split(" +"))addWord(part,local);
  }
  private void addWord(String value,boolean local){
   String letters=value.replace(" ","");
   if(letters.length()<2||letters.length()>40||!words.add(value))return;
   int key=ends(letters.charAt(0)-'a',letters.charAt(letters.length()-1)-'a');
   byEnds.computeIfAbsent(key,k->new ArrayList<>()).add(new Word(value,letters,local));
  }
  // Generated input is already normalized, unique and ASCII. Skip the
  // duplicate set and regular-expression allocations for the large lexicon.
  void addPlain(String word){
   if(word.length()<2||word.length()>40)return;
   int first=word.charAt(0)-'a',last=word.charAt(word.length()-1)-'a';
   if(first<0||first>=26||last<0||last>=26)return;
   byEnds.computeIfAbsent(ends(first,last),k->new ArrayList<>()).add(new Word(word,word,false));
  }
  List<Word> get(int first,int last){return byEnds.getOrDefault(ends(first,last),Collections.emptyList());}
 }
 static int ends(int first,int last){return first*26+last;}
 // A small offline general vocabulary complements the user's installed app,
 // contact and Lookup dictionary. No contact names leave the device.
 static final String COMMON=
  "a about account action add address after again airport alarm all android another answer any app apps apple are art auto back bank bar baseball basketball best bike book books browser build bus business buy call camera car card cars cat chat cheap check children city clean close coffee color computer contact contacts cooking cool cost country credits date day delivery directions dog download drive email enter events family fast favorite find flight flights food football free friend game games gas google great guide gym happy help history home hotel hotels hours house how image images information internet iphone job jobs keyboard kids language laptop latest library light list local location login look lookup mail map maps market math meal message movies music name near nearby news next night now number office online open order park parking password pay phone photo photos pizza place places play podcast price prices quick read recipe recipes reddit restaurant restaurants review reviews route safe school search service settings shop shopping short show software song songs sports start stock store stores street support take team tech text things time today tomorrow tools top train travel trip tv update video videos view walmart watch weather web website websites weekend where which wifi work world yahoo year youtube gmail chrome firefox safari spotify facebook instagram whatsapp amazon netflix disney tiktok twitch discord calendar calculator terminal calculator hello testing swipe typing gesture keyboard index launcher happy birthday good morning good night thank thanks please yes no love information jacksonville florida seahawks football schedule score scores tickets movie theater cinema dinner lunch breakfast bestest new latest online help reset change password sign in out sign up user name com org net http https the and you that was for are with they have this from one had word but not what were when your can said there use each which she their will other out many then them these some her would make like him into time has look two more write see way could people my than first been who its now find long down did get come made may part over know good take only well think where much before through just around old man woman same tell does set three want air also play small end put read hand large spell add even land here must big high such follow act why ask went men change light kind off need house picture try us again point mother father children world near build self earth head stand own page should country found answer plant still learn cover food sun four state keep eye never last let thought tree city close every hard start might story under together left both few life always those show form help between sound school real next really something right little different thing without because another family leave while once today yesterday tomorrow thanks thank hi hey goodbye welcome sorry okay great nice fine happy beautiful amazing sure maybe please morning evening night ready wait later better best easy difficult important problem work working worked make making made give giving given go going gone come coming came see seeing seen say saying said feel feeling felt talk talking talked walk walking walked run running ran eat eating ate drink drinking drank write writing wrote read reading love loving loved want wanting wanted able believe possible understand remember forget enjoy enjoyments cool fun friend friends people person place places week month year hour minute second money water phone text message typing swipe gesture word words keyboard";
 static void addCommon(Dictionary dictionary){for(String word:COMMON.split(" +"))dictionary.add(word,false);}
 static final class Match {
  final Word word;final float coarse,prior,lengthCost,endpoint;
  float cost;
  Match(Word word,float coarse,float prior,float lengthCost,float endpoint){
   this.word=word;this.coarse=coarse;this.prior=prior;this.lengthCost=lengthCost;this.endpoint=endpoint;
  }
 }
 static String predict(GridSpec grid,Trace trace,int first,int last,Dictionary... dictionaries){
  List<String> matches=suggest(grid,trace,first,last,dictionaries);
  return matches.isEmpty()?"":matches.get(0);
 }
 // Coarse shape matching limits expensive elastic alignment to the strongest
 // candidates. Endpoints may be slightly off-center; they are soft evidence.
 static List<String> suggest(GridSpec grid,Trace trace,int first,int last,Dictionary... dictionaries){
  if(grid==null||trace.count<2||first<0||first>=26||last<0||last>=26)return Collections.emptyList();
  float unit=(grid.width(0)+grid.gap+grid.width(8)+grid.gap)/2f;
  if(unit<=0)return Collections.emptyList();
  float[] sample=new float[SAMPLES*2],template=new float[SAMPLES*2],points=new float[80];
  float[] centers=new float[52],startCost=new float[26],endCost=new float[26];
  float length=resample(trace.xy,trace.count,sample,unit);
  if(length<.28f)return Collections.emptyList();
  for(int key=0;key<26;key++){
   centers[2*key]=grid.x(key)+grid.width(key)/2f;
   centers[2*key+1]=grid.y(key)+grid.keyHeight/2f;
   startCost[key]=distance(centers[2*key]/unit-sample[0],centers[2*key+1]/unit-sample[1]);
   endCost[key]=distance(centers[2*key]/unit-sample[2*SAMPLES-2],centers[2*key+1]/unit-sample[2*SAMPLES-1]);
  }
  PriorityQueue<Match> shortlist=new PriorityQueue<>(36,(a,b)->Float.compare(b.coarse,a.coarse));
  // First pass exact start/end. Only broaden when the exact path is imperfect.
  for(int pass=0;pass<2;pass++){
   if(pass==1&&!shortlist.isEmpty()){
    float best=Float.POSITIVE_INFINITY;
    for(Match m:shortlist)best=Math.min(best,m.coarse);
    if(best<.38f)break;
   }
   for(int a=0;a<26;a++){
    if(pass==0&&a!=first||pass==1&&startCost[a]>1.18f)continue;
    for(int b=0;b<26;b++){
     if(pass==0&&b!=last||pass==1&&(endCost[b]>1.18f||a==first&&b==last))continue;
     float endpoint=.12f*(startCost[a]+endCost[b])+(a==first?0:.13f)+(b==last?0:.13f);
     for(int d=0;d<dictionaries.length;d++){
      Dictionary dictionary=dictionaries[d];if(dictionary==null)continue;
      for(Word word:dictionary.get(a,b)){
       int n=geometry(word,centers,points);if(n<2)continue;
       float expected=pathLength(points,n)/unit;
       if(expected<length*.42f||expected>length*2.05f)continue;
       float lengthCost=.35f*(float)Math.abs(Math.log((expected+.2f)/(length+.2f)));
       float prior=word.local?0:d==1?.07f:.15f;
       if(shortlist.size()>=36&&lengthCost+endpoint+prior>=shortlist.peek().coarse)continue;
       resample(points,n,template,unit);
       float error=0;
       for(int j=0;j<sample.length;j++){float delta=sample[j]-template[j];error+=delta*delta;}
       float coarse=(float)Math.sqrt(error/SAMPLES)+lengthCost+endpoint+prior;
       if(shortlist.size()<36||coarse<shortlist.peek().coarse){
        if(shortlist.size()==36)shortlist.poll();
        shortlist.add(new Match(word,coarse,prior,lengthCost,endpoint));
       }
      }
     }
    }
   }
  }
  ArrayList<Match> ranked=new ArrayList<>(shortlist);
  float[] previous=new float[SAMPLES+1],current=new float[SAMPLES+1];
  for(Match m:ranked){
   int n=geometry(m.word,centers,points);
   resample(points,n,template,unit);
   float elastic=elasticDistance(sample,template,previous,current);
   // Elastic matching tolerates rounded corners and unevenly spaced turns.
   m.cost=.35f*(m.coarse-m.prior-m.lengthCost-m.endpoint)+.65f*elastic+m.prior+m.lengthCost+m.endpoint;
  }
  ranked.sort(Comparator.comparingDouble(m->m.cost));
  ArrayList<String> result=new ArrayList<>(3);
  for(Match m:ranked){
   if(m.cost>1.26f||!result.isEmpty()&&m.cost>ranked.get(0).cost+.55f)break;
   if(!result.contains(m.word.text))result.add(m.word.text);
   if(result.size()>=3)break;
  }
  return result;
 }
 private static int geometry(Word word,float[] centers,float[] points){
  int n=0,prev=-1;
  for(int i=0;i<word.letters.length();i++){
   int key=word.letters.charAt(i)-'a';if(key==prev)continue;prev=key;
   points[2*n]=centers[2*key];points[2*n+1]=centers[2*key+1];n++;
  }
  return n;
 }
 private static float distance(float x,float y){return (float)Math.sqrt(x*x+y*y);}
 private static float pathLength(float[] points,int n){
  float length=0;for(int i=1;i<n;i++)length+=distance(points[2*i]-points[2*i-2],points[2*i+1]-points[2*i-1]);return length;
 }
 private static float elasticDistance(float[] a,float[] b,float[] previous,float[] current){
  Arrays.fill(previous,Float.POSITIVE_INFINITY);previous[0]=0;
  for(int i=1;i<=SAMPLES;i++){
   Arrays.fill(current,Float.POSITIVE_INFINITY);
   for(int j=Math.max(1,i-5);j<=Math.min(SAMPLES,i+5);j++){
    float dx=a[2*i-2]-b[2*j-2],dy=a[2*i-1]-b[2*j-1];
    float step=Math.min(previous[j-1],Math.min(previous[j]+.035f,current[j-1]+.035f));
    current[j]=step+dx*dx+dy*dy;
   }
   float[] swap=previous;previous=current;current=swap;
  }
  return (float)Math.sqrt(previous[SAMPLES]/SAMPLES);
 }
 // Fixed-distance samples make recognition insensitive to swipe speed.
 static float resample(float[] points,int count,float[] out,float unit){
  float total=0;
  for(int i=1;i<count;i++)total+=distance(points[2*i]-points[2*i-2],points[2*i+1]-points[2*i-1]);
  int seg=1;float covered=0;
  for(int j=0;j<SAMPLES;j++){
   float target=total*j/(SAMPLES-1f);
   while(seg<count-1){
    float part=distance(points[2*seg]-points[2*seg-2],points[2*seg+1]-points[2*seg-1]);
    if(covered+part>=target)break;
    covered+=part;seg++;
   }
   float dx=points[2*seg]-points[2*seg-2],dy=points[2*seg+1]-points[2*seg-1];
   float part=distance(dx,dy);
   float f=part==0?0:Math.max(0,Math.min(1,(target-covered)/part));
   out[2*j]=(points[2*seg-2]+f*dx)/unit;
   out[2*j+1]=(points[2*seg-1]+f*dy)/unit;
  }
  return total/unit;
 }
}
