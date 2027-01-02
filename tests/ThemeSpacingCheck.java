package com.jayflyhigh.indexlauncher;
class ThemeSpacingCheck {
 public static void main(String[] args){
  int cases=0;
  for(LauncherTheme theme:LauncherTheme.values()){
   if(theme==LauncherTheme.DEFAULT)continue;
   for(int width:new int[]{280,320,360,393,412,480,600,720,844})
   for(int height:new int[]{280,320,400,568,640,720,800,844,915,1024})
   for(float density:new float[]{1,1.5f,2,2.625f,3,3.5f}){
    int border=Math.round(theme.strokeWidth()*density);
    int shadow=theme.neo()?Math.round(2*density):0;
    int w=Math.round(width*density)-2*Math.round(26*density)-(theme.neo()?Math.round(3*density):0);
    int room=Math.max(0,Math.round((height-100-58-10-20)*density));
    int reserve=Math.min(Math.round(184*density),room/2);
    GridSpec grid=new GridSpec(w,room-reserve,Math.round(4*density),Math.round(56*density));
    assert grid.height<=room-reserve;
    for(int i=0;i<GridSpec.COUNT;i++){
     int face=ThemeSpacing.face(grid.keyHeight,shadow);
     int icon=ThemeSpacing.shortcutSize(grid.width(i),grid.keyHeight,border,shadow);
     assert icon>=0;
     if(icon>0){
      assert icon+2*border+shadow<=grid.width(i);
      assert icon+2*border+shadow<=grid.keyHeight;
      assert Math.round(icon*.04f)+Math.round(icon*.81f)<=icon;
     }
     float radius=ThemeSpacing.dotRadius(grid.width(i),grid.keyHeight,border,shadow)*1.18f;
     float upper=ThemeSpacing.dotY(grid.keyHeight,shadow,border,radius,true);
     float lower=ThemeSpacing.dotY(grid.keyHeight,shadow,border,radius,false);
     float size=ThemeSpacing.keyFont(grid.width(i),grid.keyHeight,border,shadow,19*density);
     assert size>=1&&size<=19*density;
     assert radius>=0;
     assert upper-radius>=0&&lower+radius<=face+.01f;
     assert upper<=lower;
     assert grid.x(i)+grid.width(i)<=w;
     if(radius>0&&face>2*border+2*radius+1){
      assert upper-radius>=border;
      assert lower+radius<=face-border+.01f;
     }
    }
    cases++;
   }
  }
  assert ThemeSpacing.pickerRowHeight(1f)==84;
  assert ThemeSpacing.pickerRowHeight(1.5f)==126;
  assert (ThemeSpacing.pickerRowHeight(1f)+6)*3+4<=600;
  assert LauncherTheme.collectionChoices().length==8;
  int glassHeight=(ThemeSpacing.pickerRowHeight(1f)+6)*LauncherTheme.glassChoices().length+4;
  assert ThemeSpacing.pickerScrollHeight(800,108,glassHeight)==692;
  // All 12 glass rows remain inside a weighted viewport even if the
  // system constrains the dialog height. The final row has clearance.
  for(int available:new int[]{200,280,360,480,640,800,915,1024})
   for(float scale:new float[]{1,1.25f,1.6f,2f})
   for(int count:new int[]{3,5,8,12}){
    int row=ThemeSpacing.pickerRowHeight(scale);
    int content=4+count*(row+6)+12;
    int dialog=ThemeSpacing.pickerDialogHeight(available,24,76,content);
    assert dialog<=available-24;
    int viewport=dialog-76;
    assert viewport>0;
    int maxScroll=Math.max(0,content-viewport);
    int lastBottom=content-12;
    assert lastBottom-maxScroll<=viewport-12;
    if(content<=viewport)assert maxScroll==0;
   }
  assert ThemeSpacing.pickerPreviewWidth(288,100,62)==72;
  assert ThemeSpacing.pickerPreviewWidth(420,100,62)==100;
  assert ThemeSpacing.pickerScrollHeight(320,108,468)==212;
  assert ThemeSpacing.pickerScrollHeight(800,108,468)==468;
  assert ThemeSpacing.settingsRowHeight(.9f)==58;
  assert ThemeSpacing.settingsRowHeight(1.25f)==73;
  assert ThemeSpacing.settingsRowHeight(2f)==78;
  assert ThemeSpacing.stackBackupButtons(360,1f);
  assert !ThemeSpacing.stackBackupButtons(412,1f);
  assert ThemeSpacing.stackBackupButtons(412,1.3f);
  System.out.println(cases+" themed layout cases passed");
 }
}
