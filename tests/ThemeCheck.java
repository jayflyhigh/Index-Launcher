package com.jayflyhigh.indexlauncher;
import java.io.*;
import java.util.*;
class ThemeCheck {
 public static void main(String[] args)throws IOException{
  LauncherTheme normal=LauncherTheme.DEFAULT,ink=LauncherTheme.INK;
  assert LauncherTheme.from(null)==normal;
  assert LauncherTheme.from("future-theme")==normal;
  assert LauncherTheme.from("ink")==ink;
  assert normal.surface(0xff383c43)==0xff383c43;
  assert normal.foreground(0xfff4f5f7)==0xfff4f5f7;
  assert ink.surface(0xff383c43)==0xfffafaf7;
  assert ink.foreground(0xfff4f5f7)==0xff151515;
  assert ink.selectedKey(0xff91edba)==0xff202020&&ink.selectedText()==0xffffffff;
  for(int original:new int[]{0xff91edba,0xff72deff,0xffd8acff}){
   assert ink.dotColor(original,false)==0xff000000;
   assert ink.dotColor(original,true)==0xffffffff;
   assert normal.dotColor(original,false)==original&&normal.dotColor(original,true)==original;
  }
  assert ink.bordered(0xff383c43)&&!normal.bordered(0xff383c43);
  LauncherTheme neo=LauncherTheme.NEO_BRUTALISM;
  assert LauncherTheme.from("neo-brutalism")==neo&&neo.light()&&!neo.ink();
  assert neo.surface(0xff383c43)==0xfffff7e6;
  assert neo.surface(0xff20543d)==0xffffdc55;
  assert neo.surface(0xff264f78)==0xffb9e1fa;
  assert neo.selectedKey(neo.foreground(0xff91edba))==0xffffdc55;
  assert neo.dotColor(0xff91edba,true)==0xff000000;
  assert neo.strokeWidth()==2&&neo.radius(22)==10;
  Map<String,Object> settings=new HashMap<>();
  settings.put(LauncherTheme.KEY,"ink");
  settings.put("app:org.example/.Main",true);
  Map<String,Object> restored=LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(settings)));
  assert restored.get(LauncherTheme.KEY).equals("ink");
  assert restored.get("app:org.example/.Main").equals(true);
  assert !LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(Collections.emptyMap()))).containsKey(LauncherTheme.KEY);
  settings.put(LauncherTheme.KEY,neo.id);
  assert LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(settings))).get(LauncherTheme.KEY).equals(neo.id);
  System.out.println("Theme checks passed");
 }
}
