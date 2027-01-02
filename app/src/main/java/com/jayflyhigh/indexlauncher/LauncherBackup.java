package com.jayflyhigh.indexlauncher;

import java.io.*;
import java.util.*;
import java.util.zip.CRC32;

final class LauncherBackup {
 private static final int MAGIC=0x494E4458, VERSION=1, LIMIT=4*1024*1024;
 private static final List<String> FLAGS=Arrays.asList("showStatus","toggleLeft","usedFavorites");
 private static void require(boolean ok)throws IOException{
  if(!ok)throw new IOException("Invalid Index Launcher backup");
 }

 // Only export launcher options and active favorites, never previously unstarred numbers.
 static Map<String,Object> snapshot(Map<String,?> prefs){
  Map<String,Object> data=new TreeMap<>();
  data.put("mode",prefs.containsKey("mode")?prefs.get("mode"):0);
  for(String key:FLAGS)data.put(key,prefs.containsKey(key)?prefs.get(key):key.equals("showStatus"));
  Object theme=prefs.get(LauncherTheme.KEY);
  if(theme instanceof String&&LauncherTheme.valid((String)theme))data.put(LauncherTheme.KEY,theme);
  Object palette=prefs.get(WallpaperPalette.KEY);
  if(palette instanceof String&&WallpaperPalette.decode((String)palette)!=null)data.put(WallpaperPalette.KEY,palette);
  for(Map.Entry<String,?> entry:prefs.entrySet()){
   String key=entry.getKey();
   if(key.matches("hold:[A-Z#]")||key.startsWith(WebsiteAlias.PREFIX)||key.startsWith("alias:app:")||key.startsWith("rename:app:")||((key.startsWith("app:")||key.startsWith("tel:"))&&Boolean.TRUE.equals(entry.getValue())))
    data.put(key,entry.getValue());
  }
  return data;
 }

 static byte[] encode(Map<String,?> prefs)throws IOException{
  Map<String,Object> data=snapshot(prefs);
  ByteArrayOutputStream bytes=new ByteArrayOutputStream();
  DataOutputStream out=new DataOutputStream(bytes);
  out.writeInt(MAGIC);out.writeInt(VERSION);out.writeInt(data.size());
  for(Map.Entry<String,Object> entry:data.entrySet()){
   out.writeUTF(entry.getKey());
   out.writeUTF(entry.getValue().toString());
   require(bytes.size()<=LIMIT);
  }
  byte[] payload=bytes.toByteArray();
  CRC32 crc=new CRC32();crc.update(payload);
  out.writeInt((int)crc.getValue());
  return bytes.toByteArray();
 }

 static Map<String,Object> read(InputStream stream)throws IOException{
  ByteArrayOutputStream bytes=new ByteArrayOutputStream();
  byte[] chunk=new byte[8192];
  for(int n;(n=stream.read(chunk))!=-1;){
   require(n>0&&bytes.size()+n<=LIMIT+4);
   bytes.write(chunk,0,n);
  }
  byte[] raw=bytes.toByteArray();
  require(raw.length>=16);
  CRC32 crc=new CRC32();crc.update(raw,0,raw.length-4);
  DataInputStream in=new DataInputStream(new ByteArrayInputStream(raw));
  require(in.readInt()==MAGIC&&in.readInt()==VERSION);
  int count=in.readInt();
  require(count>=4&&count<=raw.length/4);
  Map<String,Object> data=new HashMap<>();
  for(int i=0;i<count;i++){
   String key=in.readUTF(),value=in.readUTF();
   require(!data.containsKey(key)&&key.indexOf(0)<0&&value.indexOf(0)<0);
   if(key.equals("mode")){
    require(value.equals("0")||value.equals("1"));
    data.put(key,Integer.valueOf(value));
   }else if(key.equals(LauncherTheme.KEY)){
    require(LauncherTheme.valid(value));data.put(key,value);
   }else if(key.equals(WallpaperPalette.KEY)){
    require(WallpaperPalette.decode(value)!=null);data.put(key,value);
   }else if(key.startsWith(WebsiteAlias.PREFIX)){
    require(key.length()>WebsiteAlias.PREFIX.length()&&WebsiteAlias.decode(value)!=null);
    data.put(key,value);
   }else if(key.startsWith("alias:app:")){
    require(key.length()>10&&AliasSearch.valid(value));
    data.put(key,value);
   }else if(key.matches("hold:[A-Z#]")){
    require(value.matches("app:[^/\\s]+/[^/\\s]+"));
    data.put(key,value);
   }else if(key.startsWith("rename:app:")){
    require(key.length()>11&&!value.trim().isEmpty());
    data.put(key,value);
   }else{
    boolean favorite=(key.startsWith("app:")||key.startsWith("tel:"))&&key.length()>4;
    require(FLAGS.contains(key)||favorite);
    require(value.equals("true")||(!favorite&&value.equals("false")));
    data.put(key,Boolean.valueOf(value));
   }
  }
  require(data.containsKey("mode")&&data.keySet().containsAll(FLAGS));
  require(in.readInt()==(int)crc.getValue()&&in.read()==-1);
  return data;
 }
}
