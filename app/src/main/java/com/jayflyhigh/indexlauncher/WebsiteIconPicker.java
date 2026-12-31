package com.jayflyhigh.indexlauncher;

import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import static android.view.View.*;

/** A local, progressive picker: no browser or intermediate downloaded file. */
final class WebsiteIconPicker {
 private final Home home;
 private final String page,current,label;
 private final Consumer<String> selected;
 private final Runnable upload;
 private final List<WebsiteIconChoice> choices=new ArrayList<>();
 private final Map<String,Bitmap> previews=new HashMap<>();
 private final ExecutorService workers=Executors.newFixedThreadPool(4);
 private final TextView status,retry;
 private final GridView grid;
 private final BaseAdapter adapter;
 private AlertDialog dialog;
 private int attempt,pending;
 private boolean closed;
 private int dp(int n){return home.dp(n);}
 WebsiteIconPicker(Home home,String page,String label,String current,Consumer<String> selected,Runnable upload){
  this.home=home;this.page=page;this.current=current;this.label=label;this.selected=selected;this.upload=upload;
  LinearLayout content=home.box(true);
  content.setPadding(dp(16),dp(8),dp(16),dp(4));
  TextView site=home.text(label,16,home.WHITE);site.setGravity(Gravity.CENTER);
  content.addView(site,-1,dp(30));
  status=home.text("Searching for icons…",13,home.MUTED);
  status.setGravity(Gravity.CENTER);content.addView(status,-1,dp(34));
  grid=new GridView(home);
  grid.setNumColumns(2);grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
  grid.setHorizontalSpacing(dp(8));grid.setVerticalSpacing(dp(8));
  grid.setClipToPadding(false);grid.setPadding(dp(2),dp(4),dp(2),dp(4));
  grid.setSelector(home.shape(0x22d8acff,12));
  adapter=new BaseAdapter(){
   public int getCount(){return choices.size();}
   public Object getItem(int position){return choices.get(position);}
   public long getItemId(int position){return choices.get(position).encoded.hashCode();}
   public View getView(int position,View old,ViewGroup parent){return tile(choices.get(position));}
  };
  grid.setAdapter(adapter);
  grid.setOnItemClickListener((parent,view,position,id)->{
   if(closed||!(view.getTag() instanceof String))return;
   String chosen=(String)view.getTag();
   dialog.dismiss();selected.accept(chosen);
  });
  int screenHeight=home.safe.getHeight()>0?home.safe.getHeight():home.getResources().getDisplayMetrics().heightPixels;
  content.addView(grid,-1,Math.max(dp(150),Math.min(dp(350),Math.round(screenHeight*.43f))));
  LinearLayout buttons=home.box(false);buttons.setPadding(0,dp(10),0,0);
  retry=home.action("Search more",v->search());styleAction(retry);
  TextView chooseFile=home.action("Upload icon",v->{dialog.dismiss();upload.run();});styleAction(chooseFile);
  home.grow(buttons,retry);buttons.addView(new Space(home),dp(8),1);home.grow(buttons,chooseFile);
  content.addView(buttons,-1,dp(58));
  dialog=new AlertDialog.Builder(home).setTitle("Search for icon").setView(content)
   .setNegativeButton("Cancel",null).create();
  WebsiteIconChoice existing=WebsiteLookup.choice(current,"Current");
  if(existing!=null)WebsiteIconChoice.merge(choices,existing);
  home.showDialogWindow(dialog);
  dialog.setOnDismissListener(d->{
   closed=true;attempt++;workers.shutdownNow();previews.clear();home.dialogs.remove(dialog);
  });
  search();
 }
 private void styleAction(TextView view){
  home.bg(view,0xff48335f,12);view.setTextColor(Home.PURPLE);
  view.setAutoSizeTextTypeUniformWithConfiguration(11,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
 }
 private void search(){
  if(closed||pending>0)return;
  int token=++attempt;
  List<String> providers=WebsiteIconCandidate.pickerUrls(page);
  boolean commons=!providers.isEmpty()&&!WebsiteIconCandidate.brandQuery(label).isEmpty();
  pending=1+providers.size()+(commons?1:0);
  retry.setEnabled(false);retry.setAlpha(.5f);updateStatus();
  // Search actual logo collections immediately, alongside direct site metadata
  // and cached favicons. Repeat searches page forward rather than returning
  // only the same few results.
  run(token,emit->new WebsiteLookup().siteChoices(page,emit));
  if(commons){
   int offset=(token-1)*12;
   run(token,emit->new WebsiteLookup().commonsChoices(page,label,offset,emit));
  }
  for(int n=0;n<providers.size();n++){
   final int provider=n;
   run(token,emit->new WebsiteLookup().providerChoice(page,provider,emit));
  }
 }
 private interface Discovery {void run(Consumer<WebsiteIconChoice> emit);}
 private void run(int token,Discovery discovery){
  workers.execute(()->{
   try{
    discovery.run(choice->home.runOnUiThread(()->{
     if(closed||token!=attempt||home.isDestroyed())return;
     if(WebsiteIconChoice.merge(choices,choice)){
      Set<String> retained=new HashSet<>();
      for(WebsiteIconChoice item:choices)retained.add(item.encoded);
      previews.keySet().retainAll(retained);
      adapter.notifyDataSetChanged();
     }
     updateStatus();
    }));
   }finally{
    home.runOnUiThread(()->{
     if(closed||token!=attempt||home.isDestroyed())return;
     pending--;updateStatus();
     if(pending==0){retry.setEnabled(true);retry.setAlpha(1f);}
    });
   }
  });
 }
 private void updateStatus(){
  int count=choices.size();
  if(pending>0)status.setText(count==0?"Searching for icons…":count+" found · searching…");
  else status.setText(count==0?"No icons found. Try Upload icon.":count+(count==1?" icon available":" icons available")+" · best first");
 }
 private View tile(WebsiteIconChoice choice){
  boolean active=choice.encoded.equals(current);
  LinearLayout card=home.box(true);
  card.setTag(choice.encoded);
  card.setGravity(Gravity.CENTER);card.setPadding(dp(8),dp(8),dp(8),dp(6));
  card.setLayoutParams(new AbsListView.LayoutParams(-1,dp(116)));
  GradientDrawable background=home.shape(active?0xff49365d:0xff30343b,12);
  if(active)background.setStroke(dp(2),Home.PURPLE);
  card.setBackground(background);
  FrameLayout preview=new FrameLayout(home);preview.setBackground(new Checker());
  preview.setClipToOutline(true);
  ImageView icon=new ImageView(home);
  icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
  Bitmap bitmap=previews.get(choice.encoded);
  if(bitmap==null){bitmap=WebsiteLookup.bitmap(choice.encoded);if(bitmap!=null)previews.put(choice.encoded,bitmap);}
  icon.setImageBitmap(bitmap);
  FrameLayout.LayoutParams imageParams=new FrameLayout.LayoutParams(dp(54),dp(54),Gravity.CENTER);
  preview.addView(icon,imageParams);card.addView(preview,dp(68),dp(68));
  TextView resolution=home.text(choice.resolution()+(choice.score>=WebsiteIconCandidate.HD_MIN?" · HD":""),12,active?Home.PURPLE:home.WHITE);
  resolution.setGravity(Gravity.CENTER);card.addView(resolution,-1,dp(22));
  TextView tag=home.text(active?"Current":choice.source,11,Home.PURPLE);
  tag.setGravity(Gravity.CENTER);card.addView(tag,-1,dp(12));
  card.setContentDescription(choice.resolution()+", "+choice.source+(active?", current icon":choice.score>=WebsiteIconCandidate.HD_MIN?", HD":""));
  card.setSelected(active);
  // Accessibility can activate the GridView item, not individual decorative children.
  icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  return card;
 }
 private final class Checker extends android.graphics.drawable.Drawable{
  final Paint paint=new Paint();
  public void draw(Canvas canvas){
   Rect bounds=getBounds();int size=Math.max(1,dp(8));
   for(int y=bounds.top;y<bounds.bottom;y+=size)for(int x=bounds.left;x<bounds.right;x+=size){
    paint.setColor((((x-bounds.left)/size+(y-bounds.top)/size)&1)==0?0xff464a52:0xff333740);
    canvas.drawRect(x,y,Math.min(x+size,bounds.right),Math.min(y+size,bounds.bottom),paint);
   }
  }
  public void setAlpha(int alpha){paint.setAlpha(alpha);}
  public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);}
  public int getOpacity(){return PixelFormat.OPAQUE;}
 }
}
