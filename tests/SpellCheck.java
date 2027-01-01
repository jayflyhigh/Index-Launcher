package com.jayflyhigh.indexlauncher;
final class SpellCheck {
 public static void main(String[] args){
  for(int letter=0;letter<GridSpec.COUNT;letter++)for(int mode=0;mode<2;mode++){
   assert SpellFilter.available(letter,false,false,false,false);
   assert !SpellFilter.available(letter,true,false,false,false);
   assert !SpellFilter.available(letter,false,true,false,false);
   assert !SpellFilter.available(letter,false,false,true,false);
   assert !SpellFilter.available(letter,false,false,false,true);
   SpellFilter filter=new SpellFilter(letter,mode);
   assert filter.matches(letter,mode,true,"any");
   assert !filter.matches(letter,mode,false,"any");
   assert !filter.matches(letter,1-mode,true,"any");
   assert !filter.matches((letter+1)%GridSpec.COUNT,mode,true,"any");
   filter.press(4);filter.press(4);
   assert filter.hasInput();
   filter.press(GridSpec.HASH);filter.press(GridSpec.HASH);filter.press(GridSpec.HASH);
   assert !filter.hasInput();
  }
  for(int flags=0;flags<16;flags++){
   boolean active=(flags&1)!=0,ready=(flags&2)!=0,need=(flags&4)!=0,empty=(flags&8)!=0;
   assert SpellFilter.showEmpty(active,ready,need,empty)==(flags==11);
  }
  assert SpellFilter.emptyMessage(0).equals("No matching apps");
  assert SpellFilter.emptyMessage(1).equals("No matching contacts");
  assert !SpellFilter.available(-1,false,false,false,false);
  SpellFilter p=new SpellFilter('p'-'a',0);
  assert p.display().equals("");
  p.press('t'-'a');p.press('e'-'a');p.press('r'-'a');
  assert p.display().equals("TER");
  assert p.matches('p'-'a',0,true,"pinterest");
  assert !p.matches('p'-'a',0,true,"paypal");
  assert !p.matches('p'-'a',1,true,"pinterest");
  p.press(GridSpec.HASH);assert p.display().equals("TE");
  assert p.matches('p'-'a',0,true,"pinterest");
  p.clear();assert p.display().equals("");
  p.press('n'-'a');p.press('i'-'a');p.press('p'-'a');
  assert !p.matches('p'-'a',0,true,"pinterest");
  p.clear();p.press('p'-'a');p.press('n'-'a');
  assert !p.matches('p'-'a',0,true,"pinterest"); // no skipped letters
  p.clear();p.press('e'-'a');p.press('e'-'a');
  assert !p.matches('p'-'a',0,true,"pinterest");
  assert p.matches('p'-'a',0,true,"peek");
  p.press(GridSpec.HASH);assert p.matches('p'-'a',0,true,"pet");
  SpellFilter a=new SpellFilter(0,1);
  a.press('m'-'a');a.press('a'-'a');a.press('r'-'a');
  assert a.matches(0,1,true,"ann-marie");
  assert !a.matches(0,1,true,"anna");
  SpellFilter hash=new SpellFilter(GridSpec.HASH,0);
  hash.press('u'-'a');hash.press('s'-'a');
  assert hash.matches(GridSpec.HASH,0,true,"123music");
  assert !hash.matches('m'-'a',0,true,"music");
  for(LauncherTheme theme:LauncherTheme.values()){
   LauncherTheme.configure(theme,WallpaperPalette.off());
   int green=theme.surface(theme.spellKeyColor(0)),blue=theme.surface(theme.spellKeyColor(1));
   assert green!=blue:theme.label;
   assert (green>>8&255)>(green>>16&255)&&(green>>8&255)>(green&255):theme.label+" green";
   assert (blue&255)>(blue>>8&255)&&(blue&255)>(blue>>16&255):theme.label+" blue";
   assert WallpaperPalette.contrast(theme.spellKeyText(),green)>=4.5:theme.label;
   assert WallpaperPalette.contrast(theme.spellKeyText(),blue)>=4.5:theme.label;
  }
  System.out.println("Spell Mode ordered substring, repeated letters, scope, deletion and theme color checks passed");
 }
}
