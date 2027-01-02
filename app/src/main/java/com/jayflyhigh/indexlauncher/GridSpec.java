package com.jayflyhigh.indexlauncher;

final class GridSpec {
 static final int HASH=26, COUNT=27, COLUMNS=9;
 static final String QWERTY="QWERTYUIOPASDFGHJKLZXCVBNM";
 private static final int[] Q_POSITION=new int[26];
 static{for(int i=0;i<QWERTY.length();i++)Q_POSITION[QWERTY.charAt(i)-'A']=i;}
 static int nextMode(int mode){return mode==0?1:0;}
 final int gap,height,keyHeight;
 final boolean qwerty,largeKeys;
 private final int width,columns,contentWidth,offset;
 GridSpec(int width,int available,int desiredGap,int maxSize){this(width,available,desiredGap,maxSize,false);}
 GridSpec(int width,int available,int desiredGap,int maxSize,boolean qwerty){this(width,available,desiredGap,maxSize,qwerty,qwerty);}
 GridSpec(int width,int available,int desiredGap,int maxSize,boolean qwerty,boolean largeKeys){
  this.width=width;this.qwerty=qwerty;this.largeKeys=largeKeys;columns=qwerty?10:COLUMNS;
  contentWidth=width;offset=0;
  gap=Math.min(desiredGap,Math.min(width/(2*columns),available/5));
  int size=(width-(columns-1)*gap)/columns;
  // Search keys are rectangular, like a standard phone keyboard: reserve
  // a comfortable height even though ten letters must share screen width.
  int preferred=largeKeys?Math.max(Math.round(maxSize*.92f),Math.round(size*1.5f)):Math.round(size*1.15f);
  keyHeight=Math.min(Math.min(maxSize,preferred),(available-2*gap)/3);
  height=3*keyHeight+2*gap;
 }
 // Match the alphabet's actual key face dimensions. The wider search
 // dock supplies the tenth column; only narrow layouts shrink the key width.
 GridSpec(int width,int available,int desiredGap,boolean qwerty,GridSpec home){
  this.width=width;this.qwerty=qwerty;largeKeys=false;columns=qwerty?10:COLUMNS;
  gap=Math.min(desiredGap,Math.min(width/(2*columns),available/5));
  float homeKey=(home.contentWidth-(home.columns-1)*home.gap)/(float)home.columns;
  contentWidth=Math.max(0,Math.min(width,Math.round(homeKey*columns)+(columns-1)*gap));
  offset=(width-contentWidth)/2;
  keyHeight=Math.max(0,Math.min(home.keyHeight,(available-2*gap)/3));
  height=3*keyHeight+2*gap;
 }
 boolean sameGeometry(GridSpec other){return width==other.width&&contentWidth==other.contentWidth&&gap==other.gap&&keyHeight==other.keyHeight&&qwerty==other.qwerty&&largeKeys==other.largeKeys;}
 boolean visible(int key){return key>=0&&key<COUNT&&(!qwerty||key!=HASH);}
 static int visualKey(int position,boolean qwerty){return qwerty?QWERTY.charAt(position)-'A':position;}
 int row(int key){
  if(!visible(key))return -1;
  if(!qwerty)return key/COLUMNS;
  int pos=Q_POSITION[key];return pos<10?0:pos<19?1:2;
 }
 // Half-column coordinates center the nine-key and seven-key rows exactly.
 // Integer edge rounding distributes leftover pixels without gaps in alignment.
 private int halfColumn(int key){
  if(!qwerty)return 2*(key%COLUMNS);
  int pos=Q_POSITION[key];return pos<10?2*pos:pos<19?1+2*(pos-10):3+2*(pos-19);
 }
 private int edge(int halfCol){return offset+halfCol*(contentWidth+gap)/(2*columns);}
 int x(int i){return visible(i)?edge(halfColumn(i)):0;}
 int width(int i){return visible(i)?edge(halfColumn(i)+2)-gap-x(i):0;}
 int y(int i){return visible(i)?row(i)*(keyHeight+gap):0;}
}
