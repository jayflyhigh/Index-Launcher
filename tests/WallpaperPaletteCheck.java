package com.jayflyhigh.indexlauncher;
import java.io.*;
import java.util.*;
final class WallpaperPaletteCheck {
 public static void main(String[] args)throws Exception{
  int[] sample={0xffee3322,0xff1234ce,0xffbada55,0xffffffff,0xff000000,0xff79552b,0xfff400e2,0xff16cdbb};
  int[] tokens={0xff0a0b0d,0xf5111418,0xff202329,0xff383c43,0xff393d43,0xff393f49,0xff494f59,0xff242631,0xff24272e,0xff2b3037,0xff30343b,0xff34413b,0xff293b33,0xeb192522,0xf529433a,0xff35413e,0xff53605c,0xff20543d,0xff36553e,0xff264f78,0xff583780,0xff48335f,0xff635080,0xff49365d,0xff472830};
  int cases=0;
  for(LauncherTheme theme:LauncherTheme.values())for(int tone=0;tone<3;tone++)for(int style=0;style<4;style++)for(int strength:new int[]{1,25,70,100})for(int index=0;index<sample.length;index++){
   WallpaperPalette palette=new WallpaperPalette(1,style,tone,strength,index,sample);
   LauncherTheme.configure(theme,palette);
   boolean light=theme.light();
   int fg=theme.foreground(0xfff4f5f7),hint=theme.foreground(0xffd7dbe2);
   for(int token:tokens){
    int mapped=theme.surface(token);
    int[] stops=theme.glass()&&(mapped>>>24)<255?theme.glassGradient(mapped):new int[]{mapped};
    for(int fill:stops)for(int background:new int[]{0xff000000,0xffffffff}){
     int composed=WallpaperPalette.over(fill,background);
     assert WallpaperPalette.contrast(fg,composed)>=4.5:theme+" "+tone+" "+style+" "+strength+" "+Integer.toHexString(token)+" text "+Integer.toHexString(composed);
     assert WallpaperPalette.contrast(hint,composed)>=4.5:theme+" "+tone+" "+style+" "+strength+" "+Integer.toHexString(token)+" hint "+Integer.toHexString(composed);
    }
   }
   for(int original:new int[]{0xff91edba,0xff72deff,0xffd8acff}){
    int selected=theme.surface(theme.selectedKey(theme.foreground(original)));
    assert WallpaperPalette.contrast(theme.selectedText(),selected)>=4.5:theme+" selected "+Integer.toHexString(selected);
   }
   assert WallpaperPalette.decode(palette.encode()).encode().equals(palette.encode());
   cases++;
  }
  LauncherTheme.configure(LauncherTheme.DEFAULT,WallpaperPalette.off());
  assert LauncherTheme.DEFAULT.surface(0xff383c43)==0xff383c43;
  assert new WallpaperPalette(1,0,0,70,0,new int[]{0xffffffff}).light(false);
  assert !new WallpaperPalette(1,0,0,70,0,new int[]{0xff000000}).light(true);
  assert WallpaperPalette.decode("2,5,0,100,0,ffaaaabb")==null;
  assert WallpaperPalette.decode("2,0,0,101,0,ffaaaabb")==null;
  assert WallpaperPalette.decode("2,0,0,100,0,nothex")==null;
  int[] pixels=new int[256];Arrays.fill(pixels,0,200,0xff226688);Arrays.fill(pixels,200,240,0xffcc7722);Arrays.fill(pixels,240,256,0xffddee55);
  int[] colors=WallpaperPalette.dominant(pixels);assert colors.length==3&&colors[0]==0xff226688;
  WallpaperPalette p=new WallpaperPalette(2,1,0,85,1,sample);
  Map<String,Object> map=new HashMap<>();map.put(WallpaperPalette.KEY,p.encode());
  assert LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(map))).get(WallpaperPalette.KEY).equals(p.encode());
  System.out.println(cases+" wallpaper palette contrast, selection and persistence cases passed");
 }
}
