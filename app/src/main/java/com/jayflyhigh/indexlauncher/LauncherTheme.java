package com.jayflyhigh.indexlauncher;

/** Persisted theme IDs are independent of the display names. */
enum LauncherTheme {
 DEFAULT("default","Default","Original dark design"),
 INK("ink","Ink","Black & white"),
 NEO_BRUTALISM("neo-brutalism","Neo Brutalism","Bold outlines & color"),
 POCKET_PDA("pocket-pda","Pocket PDA","Retro olive LCD"),
 POKEDEX("pokedex","Pokedex","Red handheld, green LCD & blue controls"),
 MATERIAL_EXPRESSIVE("material-expressive","Material 3 Expressive","Tonal color & playful shapes"),
 RETRO_CALCULATOR("retro-calculator","Retro Calculator","Ivory keys and olive LCD"),
 SPACE_CONSOLE("space-console","Space Console","Midnight navy and cyan controls"),
 TERMINAL("terminal","Terminal","Black and phosphor green"),
 LIQUID_GLASS("liquid-glass","Liquid Glass","Glossy light reflections",0x263d58,0xb4,0xffa6d4ef,38),
 FROSTED_GLASS("frosted-glass","Frosted Glass","Soft, misty translucency",0x424f63,0xc8,0xffb5c1ce,12),
 SMOKED_GLASS("smoked-glass","Smoked Glass","Dark, understated glass",0x20262e,0xd6,0xff777e89,8),
 CRYSTAL("crystal","Crystal","Bright faceted edges",0x173653,0xb0,0xffc1edff,49),
 OBSIDIAN("obsidian","Obsidian","Deep polished black glass",0x10131c,0xeb,0xff747d90,22),
 AURORA_GLASS("aurora-glass","Aurora Glass","Teal and violet reflections",0x22494b,0xb4,0xff8ed7cb,32),
 AERO_GLASS("aero-glass","Aero Glass","Glossy blue desktop glass",0x1b4260,0xc0,0xff83c8f0,42),
 ICE_GLASS("ice-glass","Ice Glass","Cool icy blue haze",0x344c62,0xc8,0xffb0e7f7,21),
 AMBER_GLASS("amber-glass","Amber Glass","Warm golden reflections",0x4c3823,0xbf,0xffe7c18a,34),
 HOLOGRAPHIC_GLASS("holographic-glass","Holographic Glass","Pink and cyan shimmer",0x382f58,0xb4,0xffdb9df6,36),
 ADAPTIVE_GLASS("adaptive-glass","Adaptive Glass","Tint follows your wallpaper",0x353c57,0xb8,0xffb0b9d6,24),
 CLEAR_GLASS("clear-glass","Clear Glass","Minimal translucent outlines",0x18253b,0xa0,0xffd4e0f0,3);
 static final String KEY="theme";
 // Blue is deliberately cooler than cyan: it must remain visibly blue even
 // with green/teal wallpapers or Aurora/Adaptive Glass tints.
 static final int GLASS_CONTACT_BLUE=0xff72aaff;
 static final int GLASS_CONTACT_SURFACE=0xff254b91;
 // Keep Material near the top, independent of persisted theme IDs.
 static LauncherTheme[] pickerOrder(){
  LauncherTheme[] choices=values();
  for(int i=1;i<choices.length;i++)if(choices[i]==MATERIAL_EXPRESSIVE){
   System.arraycopy(choices,1,choices,2,i-1);choices[1]=MATERIAL_EXPRESSIVE;break;
  }
  return choices;
 }
 final String id,label,description;
 private final int glassTint,glassAlpha,glassRim,glassGloss;
 private static LauncherTheme paletteTheme;
 static WallpaperPalette palette=WallpaperPalette.off();
 static void configure(LauncherTheme theme,WallpaperPalette value){paletteTheme=theme;palette=value==null?WallpaperPalette.off():value;}
 boolean wallpaperColors(){return paletteTheme==this&&palette.enabled();}
 boolean exactPicker(){return this==DEFAULT&&wallpaperColors()&&palette.exactPicker();}
 private static int adaptiveTint=0xff353c57;
 LauncherTheme(String id,String label,String description){this(id,label,description,0,0,0,0);}
 LauncherTheme(String id,String label,String description,int tint,int alpha,int rim,int gloss){
  this.id=id;this.label=label;this.description=description;
  glassTint=tint;glassAlpha=alpha;glassRim=rim;glassGloss=gloss;
 }
 boolean glass(){return glassAlpha!=0;}
 static LauncherTheme[] glassChoices(){return java.util.Arrays.stream(values()).filter(LauncherTheme::glass).toArray(LauncherTheme[]::new);}
 static LauncherTheme[] collectionChoices(){return java.util.Arrays.stream(pickerOrder()).filter(t->t!=DEFAULT&&!t.glass()).toArray(LauncherTheme[]::new);}
 static boolean adaptiveWallpaper(int color){
  int updated=mix(0xff17202e,color,30);
  if(adaptiveTint==updated)return false;
  adaptiveTint=updated;return true;
 }
 int glassEdge(){int original=this==ADAPTIVE_GLASS?mix(adaptiveTint,0xffd8e5ff,55):glassRim;return wallpaperColors()?palette.edge(original,light()):original;}
 private int glassSurface(int color){
  if(color==0xff264f78)return GLASS_CONTACT_SURFACE;
  int base=this==ADAPTIVE_GLASS?adaptiveTint:0xff000000|glassTint;
  int alpha=glassAlpha;
  switch(color){
   case 0xf5111418:case 0xff202329:break;
   case 0xff383c43:case 0xff393f49:case 0xff494f59:case 0xff393d43:
    base=mix(base,0xff8496ac,19);alpha=Math.max(170,alpha);break;
   case 0xff242631: // Scoped glass Lookup: dim the tint for readable hint text.
    base=mix(base,0xff000000,45);alpha=Math.max(235,alpha);break;
   case 0xff24272e:case 0xff2b3037:case 0xff30343b:
    base=mix(base,0xff000000,12);alpha=Math.max(205,alpha);break;
   case 0xbb101318:case 0xf41b2224:
    alpha=Math.max(215,alpha);break;
   default:return color;
  }
  return (alpha<<24)|(base&0xffffff);
 }
 int[] glassGradient(int mapped){
  // Preserve explicit opaque selection/accent colors.
  if((mapped>>>24)==255)return new int[]{mapped,mapped};
  int alpha=mapped>>>24;
  int top=mix(mapped,glassEdge(),glassGloss/3);
  int bottom=mix(mapped,0xff08101b,glassGloss/3);
  if(this==AURORA_GLASS)bottom=mix(mapped,0xff53477e,35);
  if(this==HOLOGRAPHIC_GLASS)bottom=mix(mapped,0xff23667a,35);
  if(wallpaperColors()){
   int toward=light()?0xffffffff:0xff000000;
   int backdrop=light()?0xff000000:0xffffffff;
   int[] stops={top,mapped,bottom};
   for(int i=0;i<stops.length;i++){
    int stop=stops[i];for(int j=0;j<20&&WallpaperPalette.contrast(palette.muted(light()),WallpaperPalette.over(alpha<<24|(stop&0xffffff),backdrop))<4.5;j++)stop=WallpaperPalette.blend(stop,toward,.15);
    stops[i]=alpha<<24|(stop&0xffffff);
   }return stops;
  }
  return new int[]{alpha<<24|(top&0xffffff),mapped,alpha<<24|(bottom&0xffffff)};
 }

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
 boolean calculator(){return this==RETRO_CALCULATOR;}
 boolean spaceConsole(){return this==SPACE_CONSOLE;}
 boolean terminal(){return this==TERMINAL;}
 boolean device(){return calculator()||spaceConsole()||terminal();}
 boolean mono(){return calculator()||terminal();}
 boolean beveled(){return pda()||dex()||calculator();}
 private int deviceColor(int calculator,int space,int terminal){return calculator()?calculator:spaceConsole()?space:terminal;}
 boolean nativeLight(){return ink()||neo()||pda()||dex()||expressive()||calculator();}
 boolean light(){return wallpaperColors()?palette.light(nativeLight()):nativeLight();}

 // A scoped Lookup field should retain its theme, not force a white input surface.
 int lookupSearchSurface(){return glass()?0xff242631:0xff583780;}
 int lookupSearchText(){return foreground(0xfff4f5f7);}
 int lookupSearchHint(){return foreground(0xffd7dbe2);}
 int shellColor(){return dex()&&!wallpaperColors()?0xffc92e3e:surface(0xff202329);}
 int radius(int original){if(device())return Math.min(original,original<=8?(terminal()?3:4):terminal()?7:12);return expressive()?(original<=8?12:original+8):dex()?Math.min(original,original<=8?5:13):pda()?Math.min(original,original<=8?4:9):neo()?Math.min(original,original<=8?4:10):original;}
 int strokeWidth(){return expressive()?0:neo()||dex()||calculator()?2:1;}
 int foreground(int color){
  if(wallpaperColors())switch(color){
   case 0xfff4f5f7:case 0xffffffff:return palette.text(light());
   case 0xffc6cbd3:case 0xffd7dbe2:case 0xffdce1e2:return palette.muted(light());
   case 0xffb8edac:case 0xff91edba:case 0xff92f5be:case 0xff61dc93:case 0xff72deff:case 0xffd8acff:return palette.accent(color,light());
   case 0xffffb8bc:return light()?0xff8a2331:color;
   default:return color;
  }

  if(device())switch(color){
   case 0xfff4f5f7:case 0xffffffff:return deviceColor(0xff24291c,0xff9cecff,0xff54fa7c);
   case 0xffc6cbd3:case 0xffd7dbe2:case 0xffdce1e2:return deviceColor(0xff343c28,0xffb6d4e3,0xffa1d9aa);
   case 0xff91edba:case 0xffb8edac:case 0xff92f5be:case 0xff61dc93:return deviceColor(0xff24552b,0xff9cffae,0xff72ff9a);
   case 0xff72deff:return deviceColor(0xff1c497b,0xff8bc6ff,0xff80caff);
   case 0xffd8acff:return deviceColor(0xff623b77,0xffe1b5ff,0xffdfb1ff);
   case 0xffffb8bc:return deviceColor(0xff823535,0xffffb8bc,0xffffb8bc);
   default:return color;
  }
  if(glass()&&color==0xff72deff)return GLASS_CONTACT_BLUE;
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
   case 0xff72deff:return 0xff183d70;
   case 0xffd8acff:return 0xff493f30;
   case 0xffffb8bc:return 0xff783c2c;
   default:return color;
  }
  if(!nativeLight())return color;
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
  int original=nativeSurface(color);
  if(!wallpaperColors())return original;
  if(this==DEFAULT&&(color==0xff20543d||color==0xff264f78))return palette.categorySurface(color,light());
  if(exactPicker()&&color==0xff583780)return light()?0xffe6d8f8:0xff50336f;
  int role;
  switch(color){
   case 0xff0a0b0d:role=0;break;
   case 0xf5111418:case 0xff202329:case 0xbb101318:case 0xf41b2224:role=1;break;
   case 0xff383c43:case 0xff393d43:case 0xff393f49:case 0xff494f59:role=2;break;
   case 0xff242631:case 0xff24272e:case 0xff2b3037:case 0xff30343b:case 0xff34413b:
   case 0xff293b33:case 0xeb192522:case 0xf529433a:case 0xff35413e:case 0xff53605c:
   case 0xff20543d:case 0xff36553e:case 0xff264f78:case 0xff583780:case 0xff48335f:
   case 0xff635080:case 0xff49365d:case 0xff472830:role=3;break;
   default:return original;
  }
  return palette.surface(original,role,light(),glass()&&role!=0);
 }
 int nativeSurface(int color){
  if(glass())return glassSurface(color);
  if(device())switch(color){
   case 0xff0a0b0d:return deviceColor(0xffeee3cc,0xff050d19,0xff020803);
   case 0xff202329:return deviceColor(0xffd7c3a0,0xff081725,0xff06110a);
   case 0xf5111418:return deviceColor(0xffe4d2af,0xff0d2235,0xff06190d);
   case 0xff383c43:return deviceColor(0xffebdbb9,0xff0a2131,0xff030d07);
   case 0xff393d43:return deviceColor(0xffe5d2ae,0xff102739,0xff071e10);
   case 0xff393f49:case 0xff494f59:case 0xbb101318:case 0xf41b2224:
    return deviceColor(0xffa7b48c,0xff071c2d,0xff04160a);
   case 0xff242631:case 0xff24272e:return deviceColor(0xffcdbc96,0xff102b3e,0xff092315);
   case 0xff2b3037:case 0xff30343b:return deviceColor(0xffe0d0ad,0xff102436,0xff0a1d11);
   case 0xff34413b:case 0xff293b33:case 0xeb192522:case 0xf529433a:case 0xff35413e:case 0xff53605c:
    return deviceColor(0xffc6d2ac,0xff153448,0xff0b2716);
   case 0xff20543d:case 0xff36553e:return deviceColor(0xffb9d6a4,0xff133c29,0xff0d2a17);
   case 0xff264f78:return deviceColor(0xffbad5ea,0xff162e50,0xff0b2338);
   case 0xff583780:case 0xff48335f:case 0xff635080:case 0xff49365d:return deviceColor(0xffddcbe9,0xff33243e,0xff281734);
   case 0xff472830:return deviceColor(0xfff2c6be,0xff46252e,0xff352026);
   default:return color;
  }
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
   case 0xff264f78:return 0xffb7cdd8;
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
 int divider(int color){return exactPicker()?palette.controlEdge(light()):device()?borderColor():expressive()?0xffa59aaf:dex()?0xff61202d:pda()?0xff596644:neo()?0xff202020:ink()?0xff999994:color;}
 // Keep the two categories recognizable even on a selected key. Ink's
 // explicitly monochrome indicators and Lookup's purple/neutral marks stay unchanged.
 private static int categoryDot(int color,boolean darkInk){
  return color==0xff72deff?(darkInk?0xff153d76:0xffa9dfff):(darkInk?0xff17452c:0xffbcf3c7);
 }
 int dotColor(int color,boolean selected){
  boolean category=color==0xff91edba||color==0xff72deff;
  if(exactPicker()&&!selected){
   // Keep green/blue/purple category marks even on a similarly colored pick.
   // The renderer supplies a contrasting rim on the exact solid face.
   return category?categoryDot(color,light()):light()?0xff583780:color;
  }
  if(wallpaperColors())return selected?(this==DEFAULT&&category?categoryDot(color,!light()):selectedText()):palette.accent(color,light());
  if(device())return category?categoryDot(color,calculator()||selected):(calculator()||selected?0xff593170:0xffdfb1ff);
  if(glass())return selected?(category?categoryDot(color,true):0xff172229):color==0xff72deff?GLASS_CONTACT_BLUE:color;
  if(expressive())return selected?(category?categoryDot(color,false):0xfff8f5ff):color==0xff72deff?0xff30567a:color==0xffd8acff?0xff65438d:0xff205746;
  if(dex())return selected?(category?categoryDot(color,false):0xffe6f8ff):color==0xff72deff?0xff17588b:color==0xffd8acff?0xff654090:0xff275b36;
  if(pda())return color==0xff72deff?(selected?0xffa9dfff:0xff183d70):(selected?0xffe1e8b7:0xff26311b);
  if(neo())return category?categoryDot(color,true):0xff000000;
  if(ink())return selected?0xffffffff:0xff000000;
  return color;
 }
 int selectedKey(int accent){if(wallpaperColors())return light()?(accent==foreground(0xff72deff)?0xff17577b:accent==foreground(0xffd8acff)?0xff50336f:0xff205c3b):(accent==foreground(0xff72deff)?0xff72deff:accent==foreground(0xffd8acff)?0xffd8acff:0xff91edba);if(device())return accent==foreground(0xff72deff)?0xffa5d4ff:accent==foreground(0xffd8acff)?0xffe5c6ff:deviceColor(0xffa8e57d,0xff98f7a4,0xff55fa74);return glass()?(accent==0xff72deff||accent==GLASS_CONTACT_BLUE?GLASS_CONTACT_BLUE:accent):expressive()?(accent==foreground(0xff72deff)?0xff30567a:accent==foreground(0xffd8acff)?0xff65438d:0xff205746):dex()?(accent==foreground(0xff91edba)?0xff275b36:0xff244f65):pda()?(accent==foreground(0xff72deff)?0xff294963:0xff39472a):neo()?(accent==foreground(0xff72deff)?0xffb9e1fa:accent==foreground(0xffd8acff)?0xffd9b9ff:0xffffdc55):ink()?0xff202020:accent;}
 boolean expressiveSelected(int color){return expressive()&&(color==0xff30567a||color==0xff65438d||color==0xff205746);}
 int selectedText(){if(wallpaperColors())return light()?0xffffffff:0xff121616;return device()?0xff142215:expressive()?0xfff8f5ff:dex()?0xffeef8ff:pda()?0xffe1e8b7:ink()?0xffffffff:0xff121616;}
 int outline(int color){
  if(color==0)return 0;
  boolean category=color==0xff91edba||color==0xff72deff;
  if(category){
   if(device())return foreground(color);
   if(glass()&&!wallpaperColors())return color==0xff72deff?GLASS_CONTACT_BLUE:color;
   if(this==DEFAULT&&wallpaperColors())return palette.accent(color,light());
   if(expressive()||dex()||pda()||neo())return categoryDot(color,true);
  }
  return expressive()?0xff9d88bd:dex()?0xff344e4d:pda()?0xff596644:light()?0xff202020:color;
 }
 // Custom colors are a Default-only feature. Keep the original theme and all
 // other themes untouched; only this recolored keyboard gains adaptive rims.
 boolean colorPickerOutline(){return this==DEFAULT&&wallpaperColors();}
 boolean colorPickerOutlineToken(int token){
  if(!colorPickerOutline())return false;
  switch(token){case 0xff202329:case 0xff383c43:case 0xff393d43:case 0xff24272e:return true;default:break;}
  if(exactPicker())switch(token){
   case 0xf5111418:case 0xbb101318:case 0xf41b2224:
   case 0xff393f49:case 0xff494f59:case 0xff242631:case 0xff2b3037:case 0xff30343b:
   case 0xff34413b:case 0xff293b33:case 0xeb192522:case 0xf529433a:case 0xff35413e:case 0xff53605c:
   case 0xff36553e:case 0xff48335f:case 0xff635080:case 0xff49365d:case 0xff472830:return true;
  }
  return false;
 }
 int colorPickerEdge(int mapped){return palette.controlEdgeFor(mapped,light());}
 int borderColor(){if(wallpaperColors()&&!glass())return palette.edge(light()?0xff30343b:0xff9ca9b7,light());return device()?deviceColor(0xff8a7958,0xff36bbde,0xff32c85d):glass()?glassEdge():expressive()?0xffa59aaf:dex()?0xff354346:pda()?0xff596644:0xff202020;}
 // LCD surfaces have a subtle raised rim; dark selected controls remain dark.
 int[] bevel(int color){
  if(wallpaperColors()){
   int towards=light()?0xff000000:0xffffffff;
   int highlight=WallpaperPalette.blend(color,towards,.04);
   return new int[]{highlight,color,color};
  }
  if(calculator())return new int[]{mix(color,0xffffffff,18),color,mix(color,0xff816c44,14)};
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
  if(glass())return (glassSurface(original)>>>24)<255&&glassSurface(original)!=original;
  if(device()){
   if(nativeSurface(original)!=original)return true;
   if(original==0xffa5d4ff||original==0xffe5c6ff||original==0xffa8e57d||original==0xff98f7a4||original==0xff55fa74)return true;
   return original==nativeSurface(0xff202329)||original==nativeSurface(0xff383c43)||original==nativeSurface(0xff393d43)||
     original==nativeSurface(0xff393f49)||original==nativeSurface(0xff24272e);
  }
  if(expressive())return false;
  if(dex()&&((original==0xff244f65)||(original==0xff275b36)||(original==0xffc92e3e)||(original==0xffb8db99)||(original==0xffd5e7b7)||(original==0xff85cef0)||(original==0xffe9ece2)||(original==0xff2b3037)||(original==0xff34413b)||(original==0xff36553e)))return true;
  if(pda())switch(original){
   case 0xffb9c48b:case 0xffb2be82:case 0xffa0ac73:case 0xffa9b47c:
   case 0xffd0d9a3:case 0xffb7cdd8:case 0xffc6c49a:case 0xff39472a:case 0xff294963:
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
  if(!nativeLight())return false;
  switch(original){
   case 0xf5111418:case 0xff202329:case 0xff383c43:case 0xff393d43:
   case 0xff393f49:case 0xff24272e:case 0xff20543d:case 0xff264f78:
   case 0xff583780:case 0xfffafaf7:case 0xffdededa:case 0xf41b2224:
   case 0xffffffff:case 0xff202020:return true;
   default:return false;
  }
 }
}
