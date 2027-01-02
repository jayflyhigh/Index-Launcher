package com.jayflyhigh.indexlauncher;
import java.io.*;
import java.util.*;
final class ColorPickerCheck {
 public static void main(String[] args)throws Exception{
  assert ColorPickerMath.coordinate(0,0,100,1000)==0;
  assert ColorPickerMath.coordinate(50,0,100,1000)==500;
  assert ColorPickerMath.coordinate(100,0,100,1000)==999;
  assert ColorPickerMath.coordinate(-10,0,100,1000)==0;
  assert ColorPickerMath.coordinate(50,-50,200,1000)==500;
  assert ColorPickerMath.hex(0xff0a10ee).equals("#0A10EE");
  assert ColorPickerMath.name(0xff000000).equals("Black");
  assert ColorPickerMath.name(0xffffffff).equals("White");
  assert ColorPickerMath.name(0xffff0000).equals("Red");
  assert ColorPickerMath.name(0xff00ff00).equals("Green");
  assert ColorPickerMath.name(0xff0000ff).contains("Blue");
  assert ColorPickerMath.name(0xffff00ff).contains("Purple");
  assert !ColorPickerMath.showReset(LauncherTheme.DEFAULT,WallpaperPalette.off());
  assert ColorPickerMath.showReset(LauncherTheme.DEFAULT,ColorPickerMath.palette(0xff185aff));
  assert !ColorPickerMath.showReset(LauncherTheme.INK,ColorPickerMath.palette(0xff185aff));
  assert !ColorPickerMath.showReset(LauncherTheme.DEFAULT,new WallpaperPalette(1,0,0,0,0,new int[]{0xff185aff}));
  ColorPickerMath.Drag drag=new ColorPickerMath.Drag();
  drag.begin(150,120,20,30);
  assert !drag.move(22,32,8,300,600);
  assert drag.x==150&&drag.y==120&&!drag.dragging;
  assert drag.move(40,45,8,300,600);
  assert drag.x==170&&drag.y==135&&drag.dragging;
  // Keep the initial offset: the finger is still far away from the marker.
  assert drag.x-40==130&&drag.y-45==90;
  drag.move(290,580,8,300,600);
  assert drag.x==299&&drag.y==599;
  drag.move(287,576,8,300,600);
  assert drag.x==296&&drag.y==595;
  // A new gesture starts from the current marker, not the touch location.
  drag.begin(drag.x,drag.y,250,500);
  assert drag.move(50,300,8,300,600);
  assert drag.x==96&&drag.y==395;
  // Direct dragging on the marker remains supported.
  drag.begin(100,100,100,100);
  assert drag.move(120,140,8,300,600)&&drag.x==120&&drag.y==140;
  drag.move(-100,-200,8,300,600);
  assert drag.x==0&&drag.y==0;
  drag.move(-95,-193,8,300,600);
  assert drag.x==5&&drag.y==7;
  int cases=0;
  for(int r=0;r<256;r+=17)for(int g=0;g<256;g+=17)for(int b=0;b<256;b+=17){
   int color=0xff000000|r<<16|g<<8|b;
   WallpaperPalette palette=ColorPickerMath.palette(color);
   assert palette.mode==WallpaperPalette.MANUAL&&palette.colors.length==1&&palette.colors[0]==color;
   // Existing saved one-color profiles must keep the exact RGB on reload.
   WallpaperPalette saved=WallpaperPalette.decode(palette.encode());
   assert saved.colors[0]==color&&saved.exactPicker()&&saved.seed()==color;
   LauncherTheme.configure(LauncherTheme.DEFAULT,saved);
   for(int token:new int[]{0xff0a0b0d,0xf5111418,0xff202329,0xff383c43,0xff393d43,0xff24272e,
     0xff393f49,0xff494f59,0xff2b3037,0xff30343b,0xff34413b,0xbb101318,0xf41b2224,
     0xff293b33,0xeb192522,0xf529433a,0xff35413e,0xff53605c,0xff36553e,0xff472830}){

    int bg=LauncherTheme.DEFAULT.surface(token);
    assert bg==color:"unmodified opaque surface "+ColorPickerMath.hex(color)+" token "+Integer.toHexString(token);
    int fg=LauncherTheme.DEFAULT.foreground(0xfff4f5f7);
    int hint=LauncherTheme.DEFAULT.foreground(0xffd7dbe2);
    for(int behind:new int[]{0xff000000,0xffffffff}){
     int composed=WallpaperPalette.over(bg,behind);
     assert composed==color;
     assert WallpaperPalette.contrast(fg,composed)>=4.5;
     assert WallpaperPalette.contrast(hint,composed)>=4.5;
    }
   }
   LauncherTheme d=LauncherTheme.DEFAULT;
   int panel=d.surface(0xff202329);
   for(int token:new int[]{0xff202329,0xff383c43,0xff393d43,0xff24272e}){
    assert d.colorPickerOutlineToken(token);
    int face=d.surface(token),stroke=d.colorPickerEdge(face);
    assert WallpaperPalette.contrast(stroke,face)>=3.0:"stroke vs face "+ColorPickerMath.hex(color);
    assert WallpaperPalette.contrast(stroke,panel)>=3.0:"stroke vs panel "+ColorPickerMath.hex(color);
   }
   for(int token:new int[]{0xff20543d,0xff264f78,0xff583780}){
    int face=d.surface(token),stroke=d.colorPickerEdge(face);
    assert WallpaperPalette.contrast(stroke,face)>=3.0;
    assert WallpaperPalette.contrast(stroke,panel)>=3.0;
   }
   for(int accent:new int[]{0xff91edba,0xff72deff,0xffd8acff}){
    int chosen=d.surface(d.selectedKey(d.foreground(accent)));
    assert WallpaperPalette.contrast(d.colorPickerEdge(chosen),chosen)>=3.0;
   }
   assert d.surface(0xff20543d)!=d.surface(0xff264f78):"category search surfaces";
   assert d.surface(0xff583780)!=d.surface(0xff20543d):"purple Lookup surface";
   assert d.selectedKey(d.foreground(0xff91edba))!=d.selectedKey(d.foreground(0xff72deff));
   assert d.selectedKey(d.foreground(0xff91edba))!=d.selectedKey(d.foreground(0xffd8acff));
   assert d.dotColor(0xff91edba,false)!=d.dotColor(0xff72deff,false);
   assert d.dotColor(0xff91edba,true)!=d.dotColor(0xff72deff,true);
   assert d.outline(0xff91edba)!=d.outline(0xff72deff);
   for(int accent:new int[]{0xff91edba,0xff72deff}){
    int chosen=d.surface(d.selectedKey(d.foreground(accent)));
    for(int dot:new int[]{0xff91edba,0xff72deff})assert WallpaperPalette.contrast(d.dotColor(dot,true),chosen)>=3;
   }
   assert LauncherTheme.INK.surface(0xff383c43)==0xfffafaf7;
   assert !LauncherTheme.INK.colorPickerOutline();
   cases++;
  }
  LauncherTheme.configure(LauncherTheme.DEFAULT,WallpaperPalette.read(null));
  assert LauncherTheme.DEFAULT.surface(0xff383c43)==0xff383c43;
  assert LauncherTheme.DEFAULT.foreground(0xfff4f5f7)==0xfff4f5f7;
  assert !WallpaperPalette.read(null).enabled();
  assert !LauncherTheme.DEFAULT.colorPickerOutlineToken(0xff383c43);
  System.out.println(cases+" exact color picker, boundary contrast and theme isolation cases passed");
 }
}
