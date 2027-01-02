package com.jayflyhigh.indexlauncher;
final class QwertyCheck {
 public static void main(String[] args){
  String[] rows={"QWERTYUIOP","ASDFGHJKL","ZXCVBNM"};
  int cases=0;
  // Match the home alphabet rather than independently stretching search.
  for(int phoneWidth:new int[]{320,360,393,412,450,720}){
   GridSpec home=new GridSpec(phoneWidth-48,300,3,56,false);
   GridSpec search=new GridSpec(phoneWidth-10,260,2,true,home);
   GridSpec symbols=new GridSpec(phoneWidth-10,260,3,false,home);
   assert search.keyHeight==home.keyHeight&&symbols.keyHeight==home.keyHeight;
   assert !search.largeKeys&&!symbols.largeKeys;
   for(int i=0;i<26;i++){
    assert search.width(i)<=home.width(i)+1;
    assert search.x(i)>=0&&search.x(i)+search.width(i)<=phoneWidth-10;
    if(phoneWidth<=450)assert Math.abs(search.width(i)-home.width(i))<=1;
    assert symbols.width(i)==home.width(i);
    assert SearchGlide.keyAt(search,search.x(i)+search.width(i)/2f,search.y(i)+search.keyHeight/2f,true)==i;
   }
   assert symbols.visible(GridSpec.HASH);
  }
  for(int room:new int[]{0,20,70,120,250,650}){
   GridSpec home=new AlphabetDock(312,room,8,24,3,56,184,true,1).grid;
   AlphabetDock compact=new AlphabetDock(350,Math.max(0,room-40),8,24,2,56,184,true,1,true,false,home);
   assert compact.grid.height<=Math.max(0,room-40-24-8);
  }
  SwipePredictor.Dictionary local=new SwipePredictor.Dictionary(),common=new SwipePredictor.Dictionary();
  for(String name:new String[]{"Chrome","YouTube","Spotify","WhatsApp","Jamie","James","Camera","Calendar","Google Maps"})local.add(name,true);
  SwipePredictor.addCommon(common);
  for(int width:new int[]{240,270,320,360,393,450,540,720,840})
   for(int spacing:new int[]{3,4,8}){
    GridSpec g=new GridSpec(width,240,spacing,56,true);
    GridSpec home=new GridSpec(width,240,spacing,56,false);
    assert !g.sameGeometry(home)&&!g.visible(GridSpec.HASH)&&home.visible(GridSpec.HASH);
    for(int row=0;row<3;row++){
     int first=rows[row].charAt(0)-'A',last=rows[row].charAt(rows[row].length()-1)-'A';
     assert Math.abs(g.x(first)-(width-g.x(last)-g.width(last)))<=1;
     if(row==0)assert g.x(first)==0&&g.x(last)+g.width(last)==width;
     else assert g.x(first)>0&&g.x(last)+g.width(last)<width;
     int previous=-1;
     for(char letter:rows[row].toCharArray()){
      int key=letter-'A';
      assert g.row(key)==row&&g.visible(key);
      assert SearchGlide.keyAt(g,g.x(key)+g.width(key)/2f,g.y(key)+g.keyHeight/2f,true)==key;
      assert SearchPad.input(key,false,false).equals(""+Character.toLowerCase(letter));
      if(previous>=0)assert g.x(key)==g.x(previous)+g.width(previous)+g.gap;
      previous=key;
     }
     if(row>0)assert SearchGlide.keyAt(g,0,g.y(first)+g.keyHeight/2f,false)==-1;
    }
    assert SearchPad.input(GridSpec.HASH,true,false).equals("~");
    AlphabetDock opened=new AlphabetDock(width,400,8,24,spacing,56,184,true,1,true);
    AlphabetDock closed=new AlphabetDock(width,400,8,24,spacing,56,184,true,0,true);
    assert opened.grid.sameGeometry(closed.grid)&&closed.visibleKeys==0&&opened.visibleKeys==opened.grid.height;
    for(String word:new String[]{"chrome","youtube","spotify","whatsapp","jamie","james","camera","calendar","google maps","weather","hello"}){
     String predicted=SwipePredictor.predict(g,SwipePredictorCheck.path(g,word,8,.8f),word.charAt(0)-'a',word.charAt(word.length()-1)-'a',local,common);
     assert word.equals(predicted):word+" -> "+predicted;
    }
    cases++;
   }
  System.out.println(cases+" QWERTY geometry, blank-area, symbol access and predictive gesture cases passed");
 }
}
