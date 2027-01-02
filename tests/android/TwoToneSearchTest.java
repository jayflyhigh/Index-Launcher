package com.jayflyhigh.indexlauncher;

import android.view.View;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class TwoToneSearchTest {
 public static class TestHome extends Home {
  int refreshes,anchors,ticks;
  @Override void refresh(){refreshes++;}
  @Override void anchorBest(){anchors++;}
  @Override void tick(){ticks++;}
 }
 TestHome h;
 @Before public void init(){
  LauncherTheme.configure(LauncherTheme.DEFAULT,WallpaperPalette.off());
  h=Robolectric.buildActivity(TestHome.class).get();
  h.results=h.box(true);
  h.buildSearchModes();
  h.list=h.new ResultList();
  h.search=true;h.mode=0;h.query="cam";h.searchPadCollapsed=false;h.updateSearchModeAvailability();
 }
 @Test public void tabsSwitchCategoryWithoutClearingQuery(){
  h.updateSearchModes(SearchHeader.create(0,false,true,false,3,true,false,false),3,false,false);
  assertEquals(View.VISIBLE,h.searchModes.getVisibility());
  assertTrue(h.appsTab.isSelected());assertFalse(h.contactsTab.isSelected());
  assertEquals("3 matches",h.searchCount.getText().toString());
  assertEquals(View.GONE,h.searchEmpty.getVisibility());
  h.selected=h.new Entry("Cameron","9045550116",null);
  h.list.keepPlace=true;
  assertTrue(h.contactsTab.performClick());
  assertEquals(1,h.mode);assertEquals("cam",h.query);
  assertNull(h.selected);assertFalse(h.list.keepPlace);
  assertEquals(1,h.refreshes);assertEquals(1,h.anchors);assertEquals(1,h.ticks);
  h.contactsTab.performClick();assertEquals(1,h.refreshes);
  h.updateSearchModes(SearchHeader.create(1,false,true,false,1,true,false,false),1,false,false);
  assertTrue(h.contactsTab.isSelected());assertFalse(h.appsTab.isSelected());
  assertEquals("1 match",h.searchCount.getText().toString());
 }
 @Test public void closedKeyboardDisablesBothCategoryTabsUntilReopened(){
  h.updateSearchModes(SearchHeader.create(0,false,true,false,3,true,false,false),3,false,false);
  h.searchPadCollapsed=true;h.updateSearchModeAvailability();
  assertFalse(h.appsTab.isEnabled());assertFalse(h.contactsTab.isEnabled());
  h.selectSearchCategory(1);assertEquals(0,h.mode);assertEquals("cam",h.query);
  h.searchPadCollapsed=false;h.updateSearchModeAvailability();
  assertTrue(h.appsTab.isEnabled());assertTrue(h.contactsTab.isEnabled());
  h.selectSearchCategory(1);assertEquals(1,h.mode);assertEquals("cam",h.query);
 }
 @Test public void noResultsKeepsBothTabsAndWebHint(){
  h.updateSearchModes(SearchHeader.create(0,false,true,false,0,true,false,true),0,false,false);
  assertEquals(View.VISIBLE,h.searchModes.getVisibility());
  assertEquals(View.VISIBLE,h.searchEmpty.getVisibility());
  assertEquals("No matching apps",h.searchEmptyTitle.getText().toString());
  assertEquals("Press Enter to search the web",h.searchEmptyDetail.getText().toString());
  assertEquals(View.GONE,h.searchAllow.getVisibility());
  h.aliasMode=true;
  h.updateSearchModes(null,0,false,false);
  assertEquals(View.GONE,h.searchModes.getVisibility());
  assertEquals(View.GONE,h.searchEmpty.getVisibility());
 }
 @Test public void categoryStripFitsCompactDisplay(){
  h.updateSearchModes(SearchHeader.create(0,false,true,false,20,true,false,false),20,false,false);
  int w=h.dp(248),height=h.dp(48);
  h.searchModes.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),
    View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
  h.searchModes.layout(0,0,w,height);
  assertTrue(h.appsTab.getRight()<h.contactsTab.getLeft());
  assertTrue(h.contactsTab.getRight()<h.searchCount.getLeft());
  assertTrue(h.searchCount.getRight()<=w);
  assertEquals(height,h.appsTab.getHeight());
  assertEquals(height,h.contactsTab.getHeight());
 }
}
