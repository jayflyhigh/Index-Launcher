package com.jayflyhigh.indexlauncher;
import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

final class PanelImage {
 static void choose(Activity home){
  try{home.startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));}
  catch(android.content.ActivityNotFoundException|SecurityException e){
   Toast.makeText(home,"Choose a wallpaper in Android Settings",Toast.LENGTH_LONG).show();
  }
 }
}
