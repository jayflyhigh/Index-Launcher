package com.jayflyhigh.indexlauncher;

import android.app.*;
import android.content.ComponentName;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import java.time.Duration;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class DashboardTest {
 @Test public void recoversOnlyStillActiveKeys(){
  GlanceService service=Robolectric.setupService(GlanceService.class);
  var listener=shadowOf(service);
  String key=listener.addActiveNotification("com.reddit.frontpage",9,new Notification());
  StatusBarNotification[] incomplete={};
  String[] ranked={key,key};
  assertEquals(key,service.reconcile(incomplete,ranked)[0].getKey());
  service.onNotificationPosted(service.getActiveNotifications()[0]);
  assertEquals(1,service.reconcile(incomplete,null).length);
  assertEquals(1,service.reconcile(service.getActiveNotifications(),ranked).length);
  service.cancelNotification(key);
  assertEquals(0,service.reconcile(incomplete,ranked).length);
 }
 @Test public void mirrorsActiveNotificationsAndLiveChanges(){
  var controller=Robolectric.buildActivity(Home.class);
  Home home=controller.get();
  home.settingsAccess=home.box(true);
  home.root=home.box(true);
  home.clock=home.box(true);
  Glance dashboard=new Glance(home);
  home.setContentView(dashboard.panel);
  controller.visible();
  shadowOf(home.getSystemService(NotificationManager.class))
    .setNotificationListenerAccessGranted(new ComponentName(home,GlanceService.class),true);
  GlanceService service=Robolectric.setupService(GlanceService.class);
  var listener=shadowOf(service);
  Notification summary=new Notification.Builder(home,"chat").setGroup("messages")
    .setGroupSummary(true).setContentTitle("Messages").build();
  Notification ongoing=new Notification.Builder(home,"chat").setOngoing(true).build();
  listener.addActiveNotification("chat",1,summary);
  String key=listener.addActiveNotification("chat",2,ongoing);
  service.onListenerConnected();
  try{
   dashboard.resume();
   dashboard.open();
   assertEquals(2,dashboard.getCount());
   listener.addActiveNotification("chat",3,new Notification.Builder(home,"chat").setGroup("messages").build());
   StatusBarNotification arrival=service.getActiveNotifications()[2];
   service.onNotificationPosted(arrival);
   shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(150));
   assertEquals(3,dashboard.getCount());
   service.cancelNotification(key);
   service.onNotificationRemoved(null);
   shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(150));
   assertEquals(2,dashboard.getCount());
   listener.addActiveNotification("com.reddit.frontpage",9,new Notification.Builder(home,"reddit").setContentTitle("Reply").build());
   dashboard.focusReturned();
   shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(150));
   assertEquals(3,dashboard.getCount());
   dashboard.jumpTo("com.reddit.frontpage");
   dashboard.close(false);
   dashboard.open();
   assertEquals(3,dashboard.getCount());
  }finally{dashboard.pause();service.onListenerDisconnected();}
 }
}
