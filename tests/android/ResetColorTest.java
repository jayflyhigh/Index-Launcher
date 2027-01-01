package com.jayflyhigh.indexlauncher;
import org.junit.*;
import static org.junit.Assert.*;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.junit.runner.RunWith;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class ResetColorTest {
 public static class TestHome extends Home {
  boolean recreated;
  @Override public void recreate(){recreated=true;}
  @Override void toast(String s){}
 }
 @Test public void resetsOnlyCustomDefaultColor(){
  TestHome h=Robolectric.buildActivity(TestHome.class).get();
  h.prefs=h.getSharedPreferences("index",0);
  h.theme=LauncherTheme.DEFAULT;
  h.wallpaperPalette=ColorPickerMath.palette(0xff185aff);
  h.prefs.edit().putString(WallpaperPalette.KEY,h.wallpaperPalette.encode()).putString(LauncherTheme.KEY,"default").putBoolean("app:example/.Main",true).apply();
  h.resetWallpaperColor();
  assertFalse(h.prefs.contains(WallpaperPalette.KEY));
  assertTrue(h.prefs.getBoolean("app:example/.Main",false));
  assertEquals("default",h.prefs.getString(LauncherTheme.KEY,""));
  assertFalse(h.wallpaperPalette.enabled());
  assertTrue(h.recreated);
 }
 @Test public void otherThemesCannotResetSavedDefaultColor(){
  TestHome h=Robolectric.buildActivity(TestHome.class).get();
  h.prefs=h.getSharedPreferences("index",0);
  h.theme=LauncherTheme.INK;
  h.prefs.edit().putString(WallpaperPalette.KEY,ColorPickerMath.palette(0xff185aff).encode()).apply();
  h.resetWallpaperColor();
  assertTrue(h.prefs.contains(WallpaperPalette.KEY));
  assertFalse(h.recreated);
 }
}
