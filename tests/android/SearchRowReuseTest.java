package com.jayflyhigh.indexlauncher;

import android.view.View;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class SearchRowReuseTest {
 @Test public void searchCardsReuseViewsAndUpdateTheirBoundEntry(){
  Home h=Robolectric.buildActivity(Home.class).get();
  h.search=true;h.mode=1;
  Home.Entry a=h.new Entry("Alice","5550101",null);
  Home.Entry b=h.new Entry("Bob","5550102",null);
  a.formatted="555-0101";b.formatted="555-0102";
  h.display.add(a);h.display.add(b);
  Home.SearchRow first=(Home.SearchRow)h.adapter.getView(0,null,null);
  assertSame(a,first.getTag());assertEquals("Alice",first.name.getText().toString());
  View recycled=h.adapter.getView(1,first,null);
  assertSame(first,recycled);assertSame(b,first.getTag());
  assertEquals("Bob",first.name.getText().toString());
  assertEquals("555-0102",first.number.getText().toString());
  h.selected=b;
  assertSame(first,h.adapter.getView(1,first,null));
  assertEquals(0xff264f78,first.renderedFill);
 }
}
