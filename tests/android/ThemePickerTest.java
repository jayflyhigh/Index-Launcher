package com.jayflyhigh.indexlauncher;
import android.app.AlertDialog;
import android.view.*;
import android.widget.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.junit.runner.RunWith;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class ThemePickerTest {
 private static View find(View v,String prefix){
  if(v.getContentDescription()!=null&&v.getContentDescription().toString().startsWith(prefix))return v;
  if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){
   View hit=find(((ViewGroup)v).getChildAt(i),prefix);if(hit!=null)return hit;
  }
  return null;
 }
 private static View content(Home h){
  for(AlertDialog dialog:h.dialogs)if(dialog.isShowing())return dialog.getWindow().getDecorView();
  throw new AssertionError("No theme dialog");
 }
 @Test public void opensCategoriesAndBack(){
  Home h=Robolectric.buildActivity(Home.class).get();
  h.safe=new FrameLayout(h);h.setContentView(h.safe);
  ThemePicker.show(h);
  View root=content(h);
  assertNotNull(find(root,"Default,"));
  assertNotNull(find(root,"Glass,"));
  assertNotNull(find(root,"Collection,"));
  find(root,"Glass,").performClick();
  View glass=content(h);
  for(LauncherTheme theme:LauncherTheme.glassChoices())assertNotNull(find(glass,theme.label+","));
  assertNull(find(glass,"Ink,"));
  find(glass,"Back to Themes").performClick();
  find(content(h),"Collection,").performClick();
  View collection=content(h);
  for(LauncherTheme theme:LauncherTheme.collectionChoices())assertNotNull(find(collection,theme.label+","));
  assertNull(find(collection,"Liquid Glass,"));
  h.dismissDialogs();
 }
}
