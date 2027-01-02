package com.jayflyhigh.indexlauncher;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

// Android delivers these callbacks on the main thread on all supported versions.
public final class GlanceService extends NotificationListenerService {
 private static GlanceService connected;
 private static Runnable observer;
 // Retain only keys until removal or disconnect. Never cache notification text.
 private final LinkedHashSet<String> posted=new LinkedHashSet<>();
 static void observe(Runnable callback){observer=callback;}
 static void detach(Runnable callback){if(observer==callback)observer=null;}
 private static void changed(){if(observer!=null)observer.run();}
 @Override public void onListenerConnected(){connected=this;changed();}
 @Override public void onListenerDisconnected(){
  posted.clear();
  if(connected==this){connected=null;changed();}
 }
 @Override public void onDestroy(){onListenerDisconnected();super.onDestroy();}
 @Override public void onNotificationPosted(StatusBarNotification item){
  if(item!=null)posted.add(item.getKey());
  changed();
 }
 @Override public void onNotificationRankingUpdate(RankingMap ranking){changed();}
 @Override public void onNotificationRemoved(StatusBarNotification item){
  if(item!=null)posted.remove(item.getKey());
  changed();
 }
 static StatusBarNotification[] current(){
  GlanceService listener=connected;
  if(listener==null)return null;
  StatusBarNotification[] active;
  try{active=listener.getActiveNotifications();}
  catch(SecurityException|IllegalStateException unavailable){return null;}
  try{
   RankingMap ranking=listener.getCurrentRanking();
   return listener.reconcile(active,ranking==null?null:ranking.getOrderedKeys());
  }catch(SecurityException|IllegalStateException unavailable){return active;}
 }
 StatusBarNotification[] reconcile(StatusBarNotification[] active,String[] ranked){
  LinkedHashMap<String,StatusBarNotification> found=new LinkedHashMap<>();
  if(active!=null)for(StatusBarNotification n:active)if(n!=null)found.put(n.getKey(),n);
  LinkedHashSet<String> missing=new LinkedHashSet<>(posted);
  if(ranked!=null)for(String key:ranked)if(key!=null)missing.add(key);
  missing.removeAll(found.keySet());
  // Ask Android to confirm each missing key. Never restore removed cards from stale events.
  if(!missing.isEmpty()){
   StatusBarNotification[] extra=getActiveNotifications(missing.toArray(new String[0]));
   if(extra!=null)for(StatusBarNotification n:extra)
    if(n!=null&&missing.contains(n.getKey()))found.put(n.getKey(),n);
  }
  return active==null&&found.isEmpty()?null:found.values().toArray(new StatusBarNotification[0]);
 }
 static boolean dismiss(Collection<StatusBarNotification> items){
  if(items.isEmpty())return true;
  GlanceService listener=connected;
  if(listener==null)return false;
  String[] keys=new String[items.size()];
  int i=0;
  for(StatusBarNotification item:items)keys[i++]=item.getKey();
  try{
   if(keys.length==1)listener.cancelNotification(keys[0]);
   else listener.cancelNotifications(keys);
  }catch(SecurityException|IllegalStateException unavailable){return false;}
  changed();
  return true;
 }
}
