package com.jayflyhigh.indexlauncher;

public class AlphabetDockCheck {
 public static void main(String[] args){
  int cases=0;
  for(int width:new int[]{240,320,400,540,720})
   for(int available:new int[]{0,48,150,240,360,640,960})
    for(int spacing:new int[]{8,10}){
     AlphabetDock full=new AlphabetDock(width,available,spacing,24,4,56,184,true,1);
     AlphabetDock closed=new AlphabetDock(width,available,spacing,24,4,56,184,true,0);
     assert full.grip==24 && closed.grip==24;
     assert closed.visibleKeys==0 && closed.gap==0;
     assert full.visibleKeys==full.grid.height && full.gap==spacing;
     int lastHeight=0;
     for(int step=0;step<=20;step++){
      AlphabetDock frame=new AlphabetDock(width,available,spacing,24,4,56,184,true,step/20f);
      assert frame.grid.sameGeometry(full.grid);
      assert frame.grid.height==full.grid.height;
      assert frame.grid.keyHeight==full.grid.keyHeight;
      int height=frame.visibleKeys+frame.gap+frame.grip;
      assert height>=lastHeight;
      lastHeight=height;
      // A height reduction releases room above the fixed search bar, not below it.
      if(available>=spacing+24)assert frame.room+frame.gap+frame.grip==available;
      cases++;
     }
     AlphabetDock search=new AlphabetDock(width,available,spacing,24,4,56,184,false,1);
     assert search.grip==0 && search.gap==0 && search.visibleKeys==0;
    }
  System.out.println(cases+" alphabet dock animation/layout cases passed");
 }
}
