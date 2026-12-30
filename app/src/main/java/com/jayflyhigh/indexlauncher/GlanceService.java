package com.jayflyhigh.indexlauncher;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

// Android delivers these callbacks on the main thread on all supported versions.
// Keep no notification history. Only the resumed launcher requests a snapshot.
public final class GlanceService extends NotificationListenerService {
 private static GlanceService connected;
 private static Runnable observer;
 static void observe(Runnable callback){observer=callback;}
 static void detach(Runnable callback){if(observer==callback)observer=null;}
 private static void changed(){if(observer!=null)observer.run();}
 @Override public void onListenerConnected(){connected=this;changed();}
 @Override public void onListenerDisconnected(){
  if(connected==this){connected=null;changed();}
 }
 @Override public void onDestroy(){onListenerDisconnected();super.onDestroy();}
 @Override public void onNotificationPosted(StatusBarNotification item){changed();}
 @Override public void onNotificationRemoved(StatusBarNotification item){changed();}
 static StatusBarNotification[] current(){
  if(connected==null)return null;
  try{return connected.getActiveNotifications();}
  catch(SecurityException|IllegalStateException unavailable){return null;}
 }
 static boolean dismiss(String key){
  if(connected==null)return false;
  try{connected.cancelNotification(key);return true;}
  catch(SecurityException|IllegalStateException unavailable){return false;}
 }
}
