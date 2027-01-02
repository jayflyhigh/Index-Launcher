package com.jayflyhigh.indexlauncher;
import java.io.*;
import java.util.*;
class BackupCheck {
 static Map<String,Object> decode(byte[] bytes)throws IOException{
  return LauncherBackup.read(new ByteArrayInputStream(bytes));
 }
 static void reject(byte[] bytes)throws IOException{
  try{decode(bytes);throw new AssertionError("Accepted invalid backup");}
  catch(IOException expected){}
 }
 public static void main(String[] args)throws IOException{
  Map<String,Object> prefs=new HashMap<>();
  Map<String,Object> defaults=decode(LauncherBackup.encode(prefs));
  assert defaults.size()==4&&defaults.get("mode").equals(0)&&defaults.get("showStatus").equals(true);
  assert defaults.get("toggleLeft").equals(false);
  prefs.put("mode",1);prefs.put("usedFavorites",true);prefs.put("toggleLeft",true);prefs.put("showStatus",false);
  prefs.put("app:org.example/.Main",true);prefs.put("tel:+1 904-555-0100",true);
  prefs.put("rename:app:org.example/.Main","Café ⚡");
  prefs.put("hold:Z","app:org.example/.Main");
  prefs.put("hold:#","app:org.example/.Other");
  Map<String,Object> original=new HashMap<>(prefs);
  prefs.put("tel:removed",false);prefs.put("unrelated",true);
  byte[] bytes=LauncherBackup.encode(prefs);
  assert decode(bytes).equals(original);
  for(int i=0;i<bytes.length;i++){
   reject(Arrays.copyOf(bytes,i));
   bytes[i]^=1;reject(bytes);bytes[i]^=1;
  }
  reject(Arrays.copyOf(bytes,bytes.length+1));
  reject(new byte[4*1024*1024+5]);
  prefs.put("mode",2);reject(LauncherBackup.encode(prefs));
  prefs.put("mode",0);prefs.put("showStatus","maybe");reject(LauncherBackup.encode(prefs));
  System.out.println("Backup checks passed");
 }
}
