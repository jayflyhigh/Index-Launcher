// Optional Android 15 integration test. Run with JUnit 4.13.2 and Robolectric 4.14.1.
package com.jayflyhigh.indexlauncher;

import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class SearchSubmitTest {
 public static class TestHome extends Home {
  String web;
  Entry opened;
  boolean aliasSubmitted;
  @Override void searchBrowser(String term){web=term;}
  @Override void open(Entry entry){opened=entry;}
  @Override void submitAlias(){aliasSubmitted=true;}
 }
 TestHome h;
 @Before public void init(){
  h=Robolectric.buildActivity(TestHome.class).get();
  h.ready=true;h.search=true;h.query="weather in Jacksonville";
 }
 @Test public void noResultsSearchesBrowser(){
  h.submitSearch();
  assertEquals(h.query,h.web);
 }
 @Test public void contactsAndLookupAlsoFallBack(){
  h.mode=1;h.submitSearch();assertEquals(h.query,h.web);
  h.web=null;h.aliasMode=true;h.submitSearch();assertEquals(h.query,h.web);
 }
 @Test public void matchTakesPriority(){
  Home.Entry first=h.new Entry("Alice","1234567890",null);
  h.shown.add(first);h.shown.add(h.new Entry("Bob","1234567891",null));
  h.submitSearch();assertSame(first,h.opened);assertNull(h.web);
 }
 @Test public void websiteTakesPriorityOverAppSuggestions(){
  h.query="google.com";
  h.shown.add(h.new Entry("Google","1234567890",null));
  h.submitSearch();
  assertEquals("google.com",h.web);assertNull(h.opened);
 }
 @Test public void websiteCanOpenWhileAppsAreLoading(){
  h.query="https://example.com/page";
  h.ready=false;
  h.submitSearch();
  assertEquals(h.query,h.web);
 }
 @Test public void blankOrLoadingNeverSearchesWeb(){
  h.ready=false;h.submitSearch();assertNull(h.web);
  h.ready=true;h.query="";h.submitSearch();assertNull(h.web);
  h.query="weather";h.search=false;h.submitSearch();assertNull(h.web);
 }
 @Test public void scopedLookupRetainsPriority(){
  h.alias=h.new Entry("Alice","1234567890",null);
  h.submitSearch();assertTrue(h.aliasSubmitted);assertNull(h.web);
 }
 public static class BrowserHome extends Home{
  android.content.Intent launched;
  @Override void launch(android.content.Intent intent){launched=intent;}
  @Override android.content.Intent inBrowser(android.content.Intent request){return request;}
 }
 @Test public void browserUsesAddressOrGoogleQuery(){
  BrowserHome b=Robolectric.buildActivity(BrowserHome.class).get();
  b.searchBrowser("example.com/path?a=1");
  assertEquals("https://example.com/path?a=1",b.launched.getDataString());
  b.searchBrowser("weather in Jacksonville");
  assertEquals("www.google.com",b.launched.getData().getHost());
  assertEquals("weather in Jacksonville",b.launched.getData().getQueryParameter("q"));
 }

}
