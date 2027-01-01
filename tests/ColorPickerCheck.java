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
  int cases=0;
  for(int r=0;r<256;r+=17)for(int g=0;g<256;g+=17)for(int b=0;b<256;b+=17){
   int color=0xff000000|r<<16|g<<8|b;
   WallpaperPalette palette=ColorPickerMath.palette(color);
   assert palette.mode==WallpaperPalette.MANUAL&&palette.colors.length==1&&palette.colors[0]==color;
   assert WallpaperPalette.decode(palette.encode()).colors[0]==color;
   LauncherTheme.configure(LauncherTheme.DEFAULT,palette);
   for(int token:new int[]{0xf5111418,0xff202329,0xff383c43,0xff393d43,0xff24272e}){
    int bg=LauncherTheme.DEFAULT.surface(token);
    int fg=LauncherTheme.DEFAULT.foreground(0xfff4f5f7);
    for(int behind:new int[]{0xff000000,0xffffffff})assert WallpaperPalette.contrast(fg,WallpaperPalette.over(bg,behind))>=4.5;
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
