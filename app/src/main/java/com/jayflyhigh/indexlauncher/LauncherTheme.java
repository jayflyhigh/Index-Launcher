package com.jayflyhigh.indexlauncher;

/** Persisted theme IDs are independent of the display names. */
enum LauncherTheme {
 DEFAULT("default","Default","Original dark design"),
 INK("ink","Ink","Black & white"),
 NEO_BRUTALISM("neo-brutalism","Neo Brutalism","Bold outlines & color"),
 POCKET_PDA("pocket-pda","Pocket PDA","Retro olive LCD");
 static final String KEY="theme";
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
 boolean light(){return ink()||neo()||pda();}
 int radius(int original){return pda()?Math.min(original,original<=8?4:9):neo()?Math.min(original,original<=8?4:10):original;}
 int strokeWidth(){return neo()?2:1;}
 int foreground(int color){
  if(pda())switch(color){
   case 0xfff4f5f7:case 0xffffffff:return 0xff26311b;
   case 0xffc6cbd3:case 0xffd7dbe2:case 0xffdce1e2:return 0xff465438;
   case 0xffb8edac:case 0xff91edba:case 0xff92f5be:case 0xff61dc93:return 0xff34492a;
   case 0xff72deff:return 0xff2b4540;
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
 int divider(int color){return pda()?0xff596644:neo()?0xff202020:ink()?0xff999994:color;}
 int dotColor(int color,boolean selected){return pda()?(selected?0xffe1e8b7:0xff26311b):neo()?0xff000000:ink()?(selected?0xffffffff:0xff000000):color;}
 int selectedKey(int accent){return pda()?0xff39472a:neo()?(accent==foreground(0xff72deff)?0xffb9e1fa:accent==foreground(0xffd8acff)?0xffd9b9ff:0xffffdc55):ink()?0xff202020:accent;}
 int selectedText(){return pda()?0xffe1e8b7:ink()?0xffffffff:0xff121616;}
 int outline(int color){return pda()&&color!=0?0xff596644:light()&&color!=0?0xff202020:color;}
 int borderColor(){return pda()?0xff596644:0xff202020;}
 // LCD surfaces have a subtle raised rim; dark selected controls remain dark.
 int[] bevel(int color){
  return new int[]{mix(color,0xffeef3cc,16),color,mix(color,0xff25311c,17)};
 }
 private static int mix(int a,int b,int percent){
  int r=((a>>16&255)*(100-percent)+(b>>16&255)*percent)/100;
  int g=((a>>8&255)*(100-percent)+(b>>8&255)*percent)/100;
  int bl=((a&255)*(100-percent)+(b&255)*percent)/100;
  return 0xff000000|r<<16|g<<8|bl;
 }
 boolean bordered(int original){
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
