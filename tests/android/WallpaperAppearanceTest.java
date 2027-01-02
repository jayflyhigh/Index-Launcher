package com.jayflyhigh.indexlauncher;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class WallpaperAppearanceTest {
 @After public void clearPalette(){
  LauncherTheme.configure(LauncherTheme.DEFAULT,WallpaperPalette.off());
 }
 @Test public void homeNeverAddsWallpaperScrim(){
  Home h=Robolectric.buildActivity(Home.class).get();
  h.prefs=h.getSharedPreferences("index",0);
  h.safe=new FrameLayout(h);h.root=h.box(true);
  h.header=h.box(false);h.results=h.box(true);h.actions=h.box(false);
  h.clock=h.box(false);h.bar=h.box(false);h.keys=h.new Pad();h.alphabetButton=h.new AlphabetButton();
  h.settingsPage=new FrameLayout(h);h.settingsAccess=new LinearLayout(h);
  h.glance=new Glance(h);h.setup=new LauncherSetup(h);
  h.wallpaperPalette=ColorPickerMath.palette(0xffed174c);
  LauncherTheme.configure(h.theme,h.wallpaperPalette);

  assertEquals(0xffed174c,h.shape(0xff383c43,8).getColor().getDefaultColor());
  assertEquals(0xffed174c,h.shape(0xf5111418,24).getColor().getDefaultColor());
  for(int state=0;state<5;state++){
   h.letter=state==1?0:-1;
   h.search=state==2;h.edit=state==3;h.aliasMode=state==4;
   h.updatePanel();
   assertTrue(h.safe.getBackground()==null||
     h.safe.getBackground() instanceof ColorDrawable&&((ColorDrawable)h.safe.getBackground()).getColor()==Color.TRANSPARENT);
   assertNotNull(h.header.getBackground());
  }
 }
}
