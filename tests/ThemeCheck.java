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
 private static int onWhite(int color){
  int alpha=color>>>24,r=0xff000000;
  for(int shift:new int[]{16,8,0})r|=(((color>>shift&255)*alpha+255*(255-alpha))/255)<<shift;
  return r;
 }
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
  assert neo.dotColor(0xff91edba,true)==0xff17452c;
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
  // Only Pocket PDA used olive for both categories: preserve its original
  // Apps colors, but make Contacts distinctly blue on every relevant surface.
  int pdaAppKey=pda.selectedKey(pda.foreground(0xff91edba));
  int pdaContactKey=pda.selectedKey(pda.foreground(0xff72deff));
  assert pdaAppKey==0xff39472a&&pdaContactKey==0xff294963;
  assert pda.surface(0xff20543d)==0xffd0d9a3&&pda.surface(0xff264f78)==0xffb7cdd8;
  assert pda.dotColor(0xff72deff,false)==0xff183d70;
  assert pda.dotColor(0xff72deff,true)==0xffa9dfff;
  assert pda.foreground(0xff72deff)==0xff183d70;
  assert pda.bordered(pdaContactKey)&&pda.bordered(pda.surface(0xff264f78));
  assert contrast(pda.selectedText(),pdaContactKey)>=4.5;
  assert contrast(pda.foreground(0xffd7dbe2),pda.surface(0xff264f78))>=4.5;
  for(int token:new int[]{0xff91edba,0xff72deff}){
   for(int bg:pda.bevel(pda.surface(0xff383c43)))assert contrast(pda.dotColor(token,false),bg)>=3;
   for(int selected:new int[]{pdaAppKey,pdaContactKey})
    for(int bg:pda.bevel(selected))assert contrast(pda.dotColor(token,true),bg)>=3;
  }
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
  assert LauncherTheme.glassChoices().length==12;
  assert LauncherTheme.collectionChoices().length==8;
  Set<LauncherTheme> categorized=EnumSet.of(normal);
  for(LauncherTheme glass:LauncherTheme.glassChoices()){
   assert glass.glass()&&!glass.light()&&categorized.add(glass);
   assert LauncherTheme.from(glass.id)==glass;
   assert (glass.shellColor()>>>24)<255;
   assert glass.glassGradient(glass.shellColor()).length==3;
   assert glass.surface(glass.shellColor())==glass.shellColor();
   assert glass.surface(0xffffffff)==0xffffffff;
   assert contrast(glass.selectedText(),glass.selectedKey(0xff91edba))>=4.5;
   settings.put(LauncherTheme.KEY,glass.id);
   assert LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(settings))).get(LauncherTheme.KEY).equals(glass.id);
  }
  for(LauncherTheme collection:LauncherTheme.collectionChoices())assert !collection.glass()&&categorized.add(collection);
  assert categorized.equals(EnumSet.allOf(LauncherTheme.class));
  int before=LauncherTheme.ADAPTIVE_GLASS.shellColor();
  LauncherTheme.adaptiveWallpaper(0xffffb040);
  assert before!=LauncherTheme.ADAPTIVE_GLASS.shellColor();
  for(LauncherTheme t:LauncherTheme.values()){
   int fill=t.surface(t.lookupSearchSurface());
   int[] backgrounds=t.glass()?t.glassGradient(fill):new int[]{fill};
   for(int bg:backgrounds){
    assert contrast(t.lookupSearchText(),onWhite(bg))>=4.5:t.label+" Lookup text";
    assert contrast(t.lookupSearchHint(),onWhite(bg))>=4.5:t.label+" Lookup hint";
   }
   if(!t.light()&&!t.device()){
    assert t.lookupSearchText()==0xfff4f5f7&&t.lookupSearchHint()==0xffd7dbe2;
   }
  }
  // Exercise the actual color paths used by Home and the theme previews,
  // including selected dots and result-card borders, not just the base palette.
  for(LauncherTheme t:LauncherTheme.values()){
   if(t.ink())continue; // intentional monochrome design
   int app=0xff91edba,contact=0xff72deff;
   int appKey=t.surface(t.selectedKey(t.foreground(app)));
   int contactKey=t.surface(t.selectedKey(t.foreground(contact)));
   assert appKey!=contactKey:t+" selected letter";
   assert t.dotColor(app,false)!=t.dotColor(contact,false):t+" idle dots";
   assert t.dotColor(app,true)!=t.dotColor(contact,true):t+" selected dots";
   assert t.outline(app)!=t.outline(contact):t+" result borders";
   assert t.surface(0xff20543d)!=t.surface(0xff264f78):t+" search";
   for(int key:new int[]{appKey,contactKey}){
    assert contrast(t.selectedText(),key)>=4.5:t+" selected text";
    if(t!=normal)for(int dot:new int[]{app,contact})
     assert contrast(t.dotColor(dot,true),key)>=3:t+" selected dot contrast";
   }
  }
  // Verify each new collection's native appearance and readability (not just
  // the optional palette paths used by the existing theme infrastructure).
  for(LauncherTheme t:new LauncherTheme[]{LauncherTheme.RETRO_CALCULATOR,LauncherTheme.SPACE_CONSOLE,LauncherTheme.TERMINAL}){
   assert t.device()&&!t.glass();
   assert LauncherTheme.from(t.id)==t;
   assert Arrays.asList(LauncherTheme.collectionChoices()).contains(t);
   for(int token:new int[]{0xff0a0b0d,0xff202329,0xf5111418,0xff383c43,0xff393d43,0xff393f49,0xff24272e,0xff2b3037,0xff20543d,0xff264f78,0xff583780}){
    int face=t.surface(token);
    int[] fills=t.beveled()?t.bevel(face):new int[]{face};
    for(int fill:fills){
     assert contrast(t.foreground(0xfff4f5f7),fill)>=4.5:t+" native text "+Integer.toHexString(token);
     assert contrast(t.foreground(0xffc6cbd3),fill)>=4.5:t+" native hint "+Integer.toHexString(token);
    }
   }
   for(int color:new int[]{0xff91edba,0xff72deff,0xffd8acff}){
    int selected=t.selectedKey(t.foreground(color));
    assert contrast(t.dotColor(color,false),t.surface(0xff383c43))>=3:t+" favorite dots";
    assert contrast(t.selectedText(),selected)>=4.5:t+" selected letter";
    assert t.bordered(0xff383c43)&&t.bordered(selected);
   }
   settings.put(LauncherTheme.KEY,t.id);
   assert LauncherBackup.read(new ByteArrayInputStream(LauncherBackup.encode(settings))).get(LauncherTheme.KEY).equals(t.id);
  }
  // The Glass category colors must stay opaque and visibly blue/green
  // independently of wallpaper tint, even after alternating categories.
  for(int wallpaper:new int[]{0xff00ff00,0xff025035,0xff0000ff,0xffffffff,0xff000000,0xffffaa00}){
   LauncherTheme.adaptiveWallpaper(wallpaper);
   for(LauncherTheme glass:LauncherTheme.glassChoices()){
    int green=0xff91edba,blue=LauncherTheme.GLASS_CONTACT_BLUE;
    for(int i=0;i<4;i++){
     int token=i%2==0?green:0xff72deff;
     int expected=i%2==0?green:blue;
     int key=glass.surface(glass.selectedKey(glass.foreground(token)));
     int bar=glass.surface(i%2==0?0xff20543d:0xff264f78);
     assert key==expected:glass+" selected color";
     assert glass.dotColor(token,false)==expected:glass+" dots";
     assert glass.outline(token)==expected:glass+" result border";
     assert bar==(i%2==0?0xff20543d:LauncherTheme.GLASS_CONTACT_SURFACE):glass+" search bar";
     assert (key>>>24)==255&&(bar>>>24)==255;
     assert contrast(glass.foreground(0xfff4f5f7),bar)>=4.5;
     assert contrast(glass.selectedText(),key)>=4.5;
     assert java.util.Arrays.equals(glass.glassGradient(key),new int[]{key,key});
     assert java.util.Arrays.equals(glass.glassGradient(bar),new int[]{bar,bar});
    }
    assert (blue&255)>(blue>>8&255)+50&&(blue&255)>(blue>>16&255)+50;
   }
  }
  System.out.println("Theme checks passed");
 }
}
