package com.jayflyhigh.indexlauncher;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;
public class ShadeService extends AccessibilityService {
 private static ShadeService current;
 public void onServiceConnected(){current=this;}
 public boolean onUnbind(Intent i){if(current==this)current=null;return super.onUnbind(i);}
 public void onDestroy(){if(current==this)current=null;super.onDestroy();}
 public void onAccessibilityEvent(AccessibilityEvent event){}
 public void onInterrupt(){}
 static boolean connected(){return current!=null;}
 static boolean expand(){return current!=null&&current.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);}
}
