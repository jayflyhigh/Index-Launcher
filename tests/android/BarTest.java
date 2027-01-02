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
 public static class TestHome extends Home{
  @Override void refresh(){}
  @Override void tick(){}
 }
 private TestHome barHome(){
  TestHome h=Robolectric.buildActivity(TestHome.class).get();
  h.prompt=new TextView(h);h.field=new EditText(h);h.bar=h.box(false);
  h.clear=new TextView(h);h.done=new TextView(h);
  h.aliasButton=h.new LookupButton();h.send=new ImageButton(h);
  h.bar.addView(h.aliasButton,h.lookupWidth(),h.dp(48));
  h.list=h.new ResultList();
  h.aliasButton.setOnClickListener(v->h.openBarAction());
  return h;
 }
 @Test public void lookupFollowsSearchState(){
  Home h=barHome();
  for(int state=0;state<3;state++){
   h.aliasMode=state==2;h.mode=state==1?1:0;
   h.styleSearchBar();assertEquals(View.VISIBLE,h.aliasButton.getVisibility());
   h.search=true;h.styleSearchBar();assertEquals(View.VISIBLE,h.aliasButton.getVisibility());
   assertEquals("Web",h.aliasButton.label);assertFalse(h.aliasButton.isEnabled());
   h.field.setText("hello");h.styleSearchBar();assertEquals(View.VISIBLE,h.aliasButton.getVisibility());
   assertEquals(View.VISIBLE,h.clear.getVisibility());assertTrue(h.aliasButton.isEnabled());
   h.field.setText("");h.search=false;h.styleSearchBar();assertEquals(View.VISIBLE,h.aliasButton.getVisibility());
  }
  h.edit=true;h.styleSearchBar();assertEquals(View.GONE,h.aliasButton.getVisibility());
 }
 @Test public void selectedLetterEditsTheCurrentCategory(){
  TestHome h=barHome();
  for(int mode=0;mode<2;mode++){
   h.edit=false;h.mode=mode;h.letter=12;h.aliasMode=false;
   h.styleSearchBar();
   assertEquals(mode==0?"Apps":"Contacts",h.prompt.getText().toString());
   assertEquals("Edit Mode",h.aliasButton.label);
   assertTrue(h.aliasButton.performClick());
   assertTrue(h.edit);
   assertEquals(12,h.letter);assertEquals(mode,h.mode);
   assertEquals(12,h.origin.letter);assertEquals(mode,h.origin.mode);
   h.styleSearchBar();
   assertEquals(View.VISIBLE,h.done.getVisibility());
   assertEquals(View.GONE,h.aliasButton.getVisibility());
  }
  h.edit=false;h.aliasMode=true;h.styleSearchBar();
  assertEquals("Lookup",h.aliasButton.label);
 }

}
