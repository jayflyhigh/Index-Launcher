package com.jayflyhigh.indexlauncher;
import java.io.*;
import java.util.*;
class ThemeCheck {
 private static double luminance(int c){
  double result=0;double[] weights={.2126,.7152,.0722};
  for(int i=0;i<3;i++){double x=((c>>(16-i*8))&255)/255.0;result+=weights[i]*(x<=.04045?x/12.92:Math.pow((x+.055)/1.055,2.4));}
  return result;
 }
 private static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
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
  LauncherTheme pda=LauncherTheme.POCKET_PDA;
  assert LauncherTheme.from("pocket-pda")==pda&&pda.light()&&pda.pda();
  assert pda.surface(0xff383c43)==0xffb2be82;
  assert pda.foreground(0xfff4f5f7)==0xff1e2815;
  assert pda.foreground(0xffc6cbd3)==0xff303c24;
  assert contrast(pda.foreground(0xffc6cbd3),pda.surface(0xff2b3037))>=4.5;
  assert contrast(pda.foreground(0xfff4f5f7),pda.surface(0xff383c43))>=4.5;
  assert contrast(pda.selectedText(),pda.selectedKey(0xff91edba))>=4.5;
  assert pda.selectedKey(0xff91edba)==0xff39472a&&pda.selectedText()==0xffe1e8b7;
  assert pda.dotColor(0xff91edba,false)==0xff26311b&&pda.dotColor(0xff91edba,true)==0xffe1e8b7;
  assert pda.bevel(0xffb2be82).length==3&&pda.bevel(0xffb2be82)[1]==0xffb2be82;
  settings.put(LauncherTheme.KEY,pda.id);
  assert LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(settings))).get(LauncherTheme.KEY).equals(pda.id);
  LauncherTheme dex=LauncherTheme.POKEDEX;
  assert LauncherTheme.from("pokedex")==dex&&dex.light()&&dex.dex();
  assert dex.shellColor()==0xffc92e3e;
  assert dex.surface(0xff383c43)==0xffb8db99;
  assert contrast(dex.foreground(0xfff4f5f7),dex.surface(0xff383c43))>=4.5;
  assert contrast(dex.foreground(0xffc6cbd3),dex.surface(0xff2b3037))>=4.5;
  assert contrast(dex.foreground(0xffffffff),dex.surface(0xff24272e))>=4.5;
  assert contrast(dex.selectedText(),dex.selectedKey(0xff91edba))>=4.5;
  assert contrast(0xffffffff,dex.shellColor())>=4.5;
  settings.put(LauncherTheme.KEY,dex.id);
  assert LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(settings))).get(LauncherTheme.KEY).equals(dex.id);
  LauncherTheme expressive=LauncherTheme.MATERIAL_EXPRESSIVE;
  assert LauncherTheme.from("material-expressive")==expressive&&expressive.light();
  assert !expressive.bordered(0xff383c43)&&expressive.strokeWidth()==0;
  assert expressive.radius(8)==12;
  assert contrast(expressive.foreground(0xfff4f5f7),expressive.surface(0xff383c43))>=4.5;
  assert contrast(expressive.foreground(0xffc6cbd3),expressive.surface(0xff2b3037))>=4.5;
  for(int original:new int[]{0xff91edba,0xff72deff,0xffd8acff}){
   int selected=expressive.selectedKey(expressive.foreground(original));
   assert expressive.expressiveSelected(selected);
   assert contrast(expressive.selectedText(),selected)>=4.5;
   assert contrast(expressive.dotColor(original,false),expressive.surface(0xff383c43))>=4.5;
  }
  settings.put(LauncherTheme.KEY,expressive.id);
  assert LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(settings))).get(LauncherTheme.KEY).equals(expressive.id);
  LauncherTheme[] menu=LauncherTheme.pickerOrder();
  assert menu.length==LauncherTheme.values().length;
  assert menu[0]==LauncherTheme.DEFAULT&&menu[1]==LauncherTheme.MATERIAL_EXPRESSIVE;
  assert new HashSet<>(Arrays.asList(menu)).equals(EnumSet.allOf(LauncherTheme.class));
  System.out.println("Theme checks passed");
 }
}
