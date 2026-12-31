package com.jayflyhigh.indexlauncher;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

// Android delivers these callbacks on the main thread on all supported versions.
// Keep only session-local keys for dismissed active cards; no notification content or history.
public final class GlanceService extends NotificationListenerService {
 private static GlanceService connected;
 private static Runnable observer;
 private static final GlancePolicy.Dismissals dismissed=new GlancePolicy.Dismissals();
 static void observe(Runnable callback){observer=callback;}
 static void detach(Runnable callback){if(observer==callback)observer=null;}
 private static void changed(){if(observer!=null)observer.run();}
 @Override public void onListenerConnected(){connected=this;changed();}
 @Override public void onListenerDisconnected(){
  if(connected==this){connected=null;changed();}
 }
 @Override public void onDestroy(){onListenerDisconnected();super.onDestroy();}
 @Override public void onNotificationPosted(StatusBarNotification item){changed();}
 @Override public void onNotificationRemoved(StatusBarNotification item){
  if(item!=null)dismissed.removed(item.getKey());
  changed();
 }
 static StatusBarNotification[] current(){
  if(connected==null)return null;
  try{
   StatusBarNotification[] snapshot=connected.getActiveNotifications();
   if(snapshot==null)return null;
   Set<String> active=new HashSet<>();
   ArrayList<StatusBarNotification> visible=new ArrayList<>();
   for(StatusBarNotification item:snapshot){
    if(item==null)continue;
    String key=item.getKey();active.add(key);
    if(dismissed.visible(key))visible.add(item);
   }
   dismissed.retainActive(active);
   return visible.toArray(new StatusBarNotification[0]);
  }catch(SecurityException|IllegalStateException unavailable){return null;}
 }
 static boolean dismiss(String key){
  if(connected==null)return false;
  // A system-protected alert may refuse cancellation, so hide the Index card first.
  // Keep it hidden through active updates; removal makes a later notification visible.
  dismissed.hide(key);
  try{connected.cancelNotification(key);}
  catch(SecurityException|IllegalStateException unavailable){}
  changed();
  return true;
 }
}
