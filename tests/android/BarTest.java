package com.jayflyhigh.indexlauncher;
import android.view.View;
import android.widget.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.junit.runner.RunWith;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class BarTest {
 @Test public void lookupFollowsSearchState(){
  Home h=Robolectric.buildActivity(Home.class).get();
  h.prompt=new TextView(h);h.field=new EditText(h);h.bar=h.box(false);
  h.clear=new TextView(h);h.globe=new View(h);h.done=new TextView(h);
  h.aliasButton=h.new LookupButton();h.send=new ImageButton(h);
  for(int state=0;state<3;state++){
   h.aliasMode=state==2;h.mode=state==1?1:0;
   h.styleSearchBar();assertEquals(View.VISIBLE,h.aliasButton.getVisibility());
   h.search=true;h.styleSearchBar();assertEquals(View.GONE,h.aliasButton.getVisibility());
   h.field.setText("hello");h.styleSearchBar();assertEquals(View.GONE,h.aliasButton.getVisibility());
   assertEquals(View.VISIBLE,h.clear.getVisibility());assertEquals(View.VISIBLE,h.globe.getVisibility());
   h.field.setText("");h.search=false;h.styleSearchBar();assertEquals(View.VISIBLE,h.aliasButton.getVisibility());
  }
  h.edit=true;h.styleSearchBar();assertEquals(View.GONE,h.aliasButton.getVisibility());
 }
}
