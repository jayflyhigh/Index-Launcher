package com.jayflyhigh.indexlauncher;

/** Persisted theme IDs are independent of the display names. */
enum LauncherTheme {
 DEFAULT("default","Default","Original dark design"),
 INK("ink","Ink","Black & white"),
 NEO_BRUTALISM("neo-brutalism","Neo Brutalism","Bold outlines & color"),
 POCKET_PDA("pocket-pda","Pocket PDA","Retro olive LCD"),
 POKEDEX("pokedex","Pokedex","Red handheld, green LCD & blue controls"),
 MATERIAL_EXPRESSIVE("material-expressive","Material 3 Expressive","Tonal color & playful shapes");
 static final String KEY="theme";
 // Keep Material near the top, independent of persisted theme IDs.
 static LauncherTheme[] pickerOrder(){
  LauncherTheme[] choices=values();
  for(int i=1;i<choices.length;i++)if(choices[i]==MATERIAL_EXPRESSIVE){
   System.arraycopy(choices,1,choices,2,i-1);choices[1]=MATERIAL_EXPRESSIVE;break;
  }
  return choices;
 }
 final String id,label,description;
 LauncherTheme(String id,String label,String description){this.id=id;this.label=label;this.description=description;}
 static LauncherTheme from(String value){
  for(LauncherTheme theme:values())if(theme.id.equals(value))return theme;
  return DEFAULT;
 }
 static boolean valid(String value){return from(value).id.equals(value);}
 boolean ink(){return this==INK;}
 boolean neo(){return this==NEO_BRUTALISM;}
 boolean pda(){return this==POCKET_PDA;}
 boolean dex(){return this==POKEDEX;}
 boolean expressive(){return this==MATERIAL_EXPRESSIVE;}
 boolean light(){return ink()||neo()||pda()||dex()||expressive();}
 int shellColor(){return dex()?0xffc92e3e:surface(0xff202329);}
 int radius(int original){return expressive()?(original<=8?12:original+8):dex()?Math.min(original,original<=8?5:13):pda()?Math.min(original,original<=8?4:9):neo()?Math.min(original,original<=8?4:10):original;}
 int strokeWidth(){return expressive()?0:neo()||dex()?2:1;}
 int foreground(int color){
  if(expressive())switch(color){
   case 0xfff4f5f7:case 0xffffffff:return 0xff272238;
   case 0xffc6cbd3:case 0xffd7dbe2:case 0xffdce1e2:return 0xff50485c;
   case 0xffb8edac:case 0xff91edba:case 0xff92f5be:case 0xff61dc93:return 0xff205746;
   case 0xff72deff:return 0xff30567a;
   case 0xffd8acff:return 0xff65438d;
   case 0xffffb8bc:return 0xff8c3048;
   default:return color;
  }
  if(dex())switch(color){
   case 0xfff4f5f7:case 0xffffffff:return 0xff172923;
   case 0xffc6cbd3:case 0xffd7dbe2:case 0xffdce1e2:return 0xff334b40;
   case 0xffb8edac:case 0xff91edba:case 0xff92f5be:case 0xff61dc93:return 0xff1a4c35;
   case 0xff72deff:return 0xff174b66;
   case 0xffd8acff:return 0xff49316c;
   case 0xffffb8bc:return 0xff75232f;
   default:return color;
  }
  if(pda())switch(color){
   case 0xfff4f5f7:case 0xffffffff:return 0xff1e2815;
   case 0xffc6cbd3:case 0xffd7dbe2:case 0xffdce1e2:return 0xff303c24;
   case 0xffb8edac:case 0xff91edba:case 0xff92f5be:case 0xff61dc93:return 0xff293b20;
   case 0xff72deff:return 0xff243b35;
   case 0xffd8acff:return 0xff493f30;
   case 0xffffb8bc:return 0xff783c2c;
   default:return color;
  }
  if(!light())return color;
  switch(color){
   case 0xfff4f5f7:case 0xffffffff:return 0xff151515;
   case 0xffc6cbd3:case 0xffd7dbe2:case 0xffdce1e2:return 0xff535353;
   case 0xffb8edac:case 0xff91edba:case 0xff92f5be:case 0xff61dc93:return 0xff205c3b;
   case 0xff72deff:return 0xff17577b;
   case 0xffd8acff:return 0xff583780;
   case 0xffffb8bc:return 0xff8a2331;
   default:return color;
  }
 }
 int surface(int color){
  if(expressive())switch(color){
   case 0xff0a0b0d:return 0xfff8f5fb;
   case 0xf5111418:return 0xffe6dcf6;
   case 0xff383c43:return 0xffe0d8f5;
   case 0xff393d43:case 0xff393f49:case 0xff494f59:case 0xbb101318:
   case 0xf41b2224:return 0xfff0eaf6;
   case 0xff202329:return 0xfff8f3fa;
   case 0xff2b3037:case 0xff30343b:return 0xffede7f3;
   case 0xff24272e:case 0xff34413b:case 0xff293b33:
   case 0xeb192522:case 0xf529433a:case 0xff35413e:case 0xff53605c:return 0xffd9caf6;
   case 0xff20543d:case 0xff36553e:return 0xffcdebdc;
   case 0xff264f78:return 0xffcfe5fa;
   case 0xff583780:case 0xff48335f:case 0xff635080:case 0xff49365d:return 0xffe6d8f8;
   case 0xff472830:return 0xffffd9e1;
   case 0xffffffff:return 0xfff8f5fb;
   default:return color;
  }
  if(dex())switch(color){
   case 0xff0a0b0d:return 0xffe5ebd9;
   case 0xf5111418:case 0xff393d43:case 0xff393f49:case 0xff494f59:
   case 0xbb101318:case 0xf41b2224:return 0xffd5e7b7;
   case 0xff383c43:return 0xffb8db99;
   case 0xff202329:case 0xff2b3037:case 0xff30343b:return 0xffe9ece2;
   case 0xff24272e:case 0xff34413b:case 0xeb192522:case 0xf529433a:
   case 0xff293b33:case 0xff35413e:case 0xff53605c:return 0xff85cef0;
   case 0xff20543d:case 0xff36553e:return 0xffc5e8ad;
   case 0xff264f78:return 0xffb3e0f5;
   case 0xff583780:case 0xff48335f:case 0xff635080:case 0xff49365d:return 0xffd9c8f0;
   case 0xff472830:return 0xffffc3c5;
   case 0xffffffff:return 0xffeaf3d8;
   default:return color;
  }
  if(pda())switch(color){
   case 0xff0a0b0d:return 0xffc5ce9c;
   case 0xf5111418:case 0xff393d43:case 0xff393f49:case 0xff494f59:
   case 0xbb101318:case 0xf41b2224:return 0xffb9c48b;
   case 0xff383c43:return 0xffb2be82;
   case 0xff202329:case 0xff2b3037:case 0xff30343b:return 0xffa0ac73;
   case 0xff24272e:case 0xff34413b:case 0xff293b33:case 0xeb192522:
   case 0xf529433a:case 0xff35413e:case 0xff53605c:return 0xffa9b47c;
   case 0xff20543d:case 0xff36553e:return 0xffd0d9a3;
   case 0xff264f78:return 0xffb7c8a0;
   case 0xff583780:case 0xff48335f:case 0xff635080:case 0xff49365d:return 0xffc6c49a;
   case 0xff472830:return 0xffd9c5a0;
   case 0xffffffff:return 0xffd7dfa9;
   default:return color;
  }
  if(neo())switch(color){
   case 0xff0a0b0d:return 0xfffff3cd;
   case 0xf5111418:return 0xffffdc55;
   case 0xff383c43:case 0xff393f49:case 0xff494f59:case 0xbb101318:
   case 0xf41b2224:return 0xfffff7e6;
   case 0xff202329:case 0xff2b3037:case 0xff30343b:return 0xfff4dfb7;
   case 0xff393d43:return 0xfffff7e6;
   case 0xff24272e:return 0xffffdc55;
   case 0xff20543d:case 0xff36553e:case 0xff34413b:case 0xff293b33:
   case 0xeb192522:case 0xf529433a:case 0xff35413e:case 0xff53605c:return 0xffffdc55;
   case 0xff264f78:return 0xffb9e1fa;
   case 0xff583780:case 0xff48335f:case 0xff635080:case 0xff49365d:return 0xffd9b9ff;
   case 0xff472830:return 0xffffb9af;
   default:return color;
  }
  if(!ink())return color;
  switch(color){
   case 0xff0a0b0d:return 0xfff4f4f0;
   case 0xf5111418:case 0xff383c43:case 0xff393f49:case 0xff494f59:
   case 0xff393d43:case 0xbb101318:case 0xf41b2224:return 0xfffafaf7;
   case 0xff202329:case 0xff2b3037:case 0xff30343b:return 0xfff0f0eb;
   case 0xff24272e:case 0xff34413b:case 0xff293b33:case 0xeb192522:
   case 0xf529433a:case 0xff35413e:case 0xff53605c:return 0xffe1e1dc;
   case 0xff20543d:case 0xff264f78:case 0xff583780:case 0xff48335f:
   case 0xff635080:case 0xff49365d:case 0xff36553e:return 0xffdededa;
   case 0xff472830:return 0xffffe3e3;
   default:return color;
  }
 }
 int divider(int color){return expressive()?0xffa59aaf:dex()?0xff61202d:pda()?0xff596644:neo()?0xff202020:ink()?0xff999994:color;}
 int dotColor(int color,boolean selected){return expressive()?(selected?0xfff8f5ff:color==0xff72deff?0xff30567a:color==0xffd8acff?0xff65438d:0xff205746):dex()?(selected?0xffe6f8ff:color==0xff72deff?0xff17588b:color==0xffd8acff?0xff654090:0xff275b36):pda()?(selected?0xffe1e8b7:0xff26311b):neo()?0xff000000:ink()?(selected?0xffffffff:0xff000000):color;}
 int selectedKey(int accent){return expressive()?(accent==foreground(0xff72deff)?0xff30567a:accent==foreground(0xffd8acff)?0xff65438d:0xff205746):dex()?0xff244f65:pda()?0xff39472a:neo()?(accent==foreground(0xff72deff)?0xffb9e1fa:accent==foreground(0xffd8acff)?0xffd9b9ff:0xffffdc55):ink()?0xff202020:accent;}
 boolean expressiveSelected(int color){return expressive()&&(color==0xff30567a||color==0xff65438d||color==0xff205746);}
 int selectedText(){return expressive()?0xfff8f5ff:dex()?0xffeef8ff:pda()?0xffe1e8b7:ink()?0xffffffff:0xff121616;}
 int outline(int color){return expressive()&&color!=0?0xff9d88bd:dex()&&color!=0?0xff344e4d:pda()&&color!=0?0xff596644:light()&&color!=0?0xff202020:color;}
 int borderColor(){return expressive()?0xffa59aaf:dex()?0xff354346:pda()?0xff596644:0xff202020;}
 // LCD surfaces have a subtle raised rim; dark selected controls remain dark.
 int[] bevel(int color){
  if(dex())return new int[]{mix(color,0xffffffff,12),color,mix(color,0xff142b36,9)};
  return new int[]{mix(color,0xffeef3cc,16),color,mix(color,0xff25311c,17)};
 }
 private static int mix(int a,int b,int percent){
  int r=((a>>16&255)*(100-percent)+(b>>16&255)*percent)/100;
  int g=((a>>8&255)*(100-percent)+(b>>8&255)*percent)/100;
  int bl=((a&255)*(100-percent)+(b&255)*percent)/100;
  return 0xff000000|r<<16|g<<8|bl;
 }
 boolean bordered(int original){
  if(expressive())return false;
  if(dex()&&((original==0xff244f65)||(original==0xffc92e3e)||(original==0xffb8db99)||(original==0xffd5e7b7)||(original==0xff85cef0)||(original==0xffe9ece2)||(original==0xff2b3037)||(original==0xff34413b)||(original==0xff36553e)))return true;
  if(pda())switch(original){
   case 0xffb9c48b:case 0xffb2be82:case 0xffa0ac73:case 0xffa9b47c:
   case 0xffd0d9a3:case 0xffb7c8a0:case 0xffc6c49a:case 0xff39472a:
   case 0xffd7dfa9:case 0xbb101318:case 0xff2b3037:case 0xff34413b:return true;
   default:break;
  }
  if(neo()){
   switch(original){
    case 0xfff4dfb7:case 0xfffff7e6:case 0xffffdc55:case 0xffb9e1fa:
    case 0xffd9b9ff:case 0xff2b3037:case 0xff34413b:case 0xff36553e:
    case 0xbb101318:case 0xff30343b:return true;
    default:break;
   }
  }
  if(!light())return false;
  switch(original){
   case 0xf5111418:case 0xff202329:case 0xff383c43:case 0xff393d43:
   case 0xff393f49:case 0xff24272e:case 0xff20543d:case 0xff264f78:
   case 0xff583780:case 0xfffafaf7:case 0xffdededa:case 0xf41b2224:
   case 0xffffffff:case 0xff202020:return true;
   default:return false;
  }
 }
}
