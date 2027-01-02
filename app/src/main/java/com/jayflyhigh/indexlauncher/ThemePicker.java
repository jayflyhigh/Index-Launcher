package com.jayflyhigh.indexlauncher;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Compact theme chooser with static previews, no changes to wallpaper or settings until selected. */
final class ThemePicker {
 private static final int DARK=0xff202329, LIGHT=0xfff0f0eb;
 private ThemePicker(){}

 static void show(Home h){show(h,0);}
 // Root: Default, Glass, Collection. Submenus only display their own choices.
 private static void show(Home h,int page){
  boolean ink=h.theme.light();
  boolean neo=h.theme.neo();
  boolean pda=h.theme.pda()||h.theme.dex()||h.theme.device();
  boolean expressive=h.theme.expressive();
  int screen=h.getResources().getDisplayMetrics().widthPixels;
  int dialogWidth=Math.min(h.dp(420),Math.max(1,screen-h.dp(32)));
  float fontScale=h.getResources().getConfiguration().fontScale;
  int rowHeight=h.dp(ThemeSpacing.pickerRowHeight(fontScale));
  int previewWidth=ThemeSpacing.pickerPreviewWidth(dialogWidth,h.dp(78),h.dp(62));
  int previewHeight=Math.round(previewWidth*.78f);
  // Account for the actual usable screen rather than the full wallpaper
  // area, which includes status/navigation bars and display cutouts.
  int usableHeight=h.safe.getHeight()>0
    ?h.safe.getHeight()-h.safe.getPaddingTop()-h.safe.getPaddingBottom()
    :h.getResources().getDisplayMetrics().heightPixels;
  Rect visible=new Rect();
  h.getWindow().getDecorView().getWindowVisibleDisplayFrame(visible);
  if(visible.height()>0)usableHeight=Math.min(usableHeight,visible.height());
  LauncherTheme[] choices=page==1?LauncherTheme.glassChoices():page==2?LauncherTheme.collectionChoices():new LauncherTheme[]{LauncherTheme.DEFAULT,LauncherTheme.LIQUID_GLASS,LauncherTheme.MATERIAL_EXPRESSIVE};
  int optionsHeight=h.dp(4)+choices.length*(rowHeight+h.dp(6))+h.dp(12);
  int fixedHeight=h.dp(12)+h.dp(48)+h.dp(16);
  int dialogHeight=ThemeSpacing.pickerDialogHeight(usableHeight,h.dp(24),fixedHeight,optionsHeight);
  int foreground=h.WHITE,muted=h.MUTED,highlight=expressive?0xff65438d:ink?0xff202020:0xff91edba;
  LinearLayout panel=h.box(true);
  panel.setPadding(h.dp(16),h.dp(12),h.dp(16),h.dp(16));
  panel.setBackground(round(h.theme.surface(DARK),h.dp(neo||pda?10:24),neo||pda?h.theme.borderColor():0,neo||pda?h.dp(2):0));

  AlertDialog dialog=new AlertDialog.Builder(h).create();
  LinearLayout header=h.box(false);
  if(page!=0){
   TextView back=h.text("‹",28,foreground);back.setGravity(Gravity.CENTER);back.setContentDescription("Back to Themes");
   h.bg(back,0xff393d43,14);
   back.setOnClickListener(v->{dialog.dismiss();show(h,0);});
   LinearLayout.LayoutParams backLp=h.lp(h.dp(44),h.dp(44));backLp.rightMargin=h.dp(10);header.addView(back,backLp);
   dialog.setOnKeyListener((d,key,event)->{
    if(key==KeyEvent.KEYCODE_BACK&&event.getAction()==KeyEvent.ACTION_UP){dialog.dismiss();show(h,0);return true;}
    return key==KeyEvent.KEYCODE_BACK;
   });
  }
  TextView title=h.text(page==1?"Glass":page==2?"Collection":"Themes",21,foreground);
  title.setTypeface(Typeface.DEFAULT_BOLD);
  h.grow(header,title);
  TextView close=h.text("×",26,foreground);
  close.setGravity(Gravity.CENTER);
  close.setContentDescription("Close themes");
  h.bg(close,0xff393d43,14);
  close.setOnClickListener(v->dialog.dismiss());
  header.addView(close,h.dp(44),h.dp(44));
  panel.addView(header,-1,h.dp(48));

  ScrollView scroll=new ScrollView(h);
  scroll.setFillViewport(false);
  scroll.setVerticalScrollBarEnabled(true);
  scroll.setScrollbarFadingEnabled(false);
  LinearLayout options=h.box(true);
  options.setPadding(0,h.dp(4),0,h.dp(12));
  scroll.addView(options,-1,-2);
  // Let the framework measure scrolling space after the dialog decor and
  // header. A fixed scroll height can extend below a clipped dialog.
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
  for(LauncherTheme choice:choices){
   int category=page==0?(choice==LauncherTheme.LIQUID_GLASS?1:choice==LauncherTheme.MATERIAL_EXPRESSIVE?2:0):0;
   boolean selected=category==1?h.theme.glass():category==2?h.theme!=LauncherTheme.DEFAULT&&!h.theme.glass():choice==h.theme;
   LauncherTheme sample=category!=0&&selected?h.theme:choice;
   String label=category==1?"Glass":category==2?"Collection":choice.label;
   String subtitle=category==0?choice.description:selected?h.theme.label+" · "+(category==1?LauncherTheme.glassChoices().length:LauncherTheme.collectionChoices().length)+" themes":(category==1?LauncherTheme.glassChoices().length:LauncherTheme.collectionChoices().length)+" themes";
   LinearLayout row=h.box(false);
   row.setPadding(h.dp(10),h.dp(6),h.dp(10),h.dp(6));
   int card=h.theme.surface(ink?0xff393f49:0xff30343b);
   if(neo&&selected)card=0xffffdc55;
   if(expressive&&selected)card=0xffd9caf6;
   int border=neo?Color.BLACK:pda?h.theme.borderColor():selected?highlight:ink?0xffc4c4be:0xff454a53;
   row.setBackground(new RippleDrawable(ColorStateList.valueOf(ink?0x22000000:0x33ffffff),
    round(card,h.dp(expressive?24:neo||pda?8:17),border,h.dp(expressive&&!selected?0:neo||selected?2:1)),null));
   row.setFocusable(true);
   row.setClickable(true);
   row.setSelected(selected);
   row.setContentDescription(label+", "+subtitle+(selected?", current":""));
   row.setOnClickListener(v->{
    dialog.dismiss();
    if(category!=0){show(h,category);return;}
    if(choice==h.theme)return;
    h.prefs.edit().putString(LauncherTheme.KEY,choice.id).apply();
    h.recreate();
   });
   Preview preview=new Preview(h,sample);
   row.addView(preview,previewWidth,previewHeight);
   LinearLayout text=h.box(true);
   text.setGravity(Gravity.CENTER_VERTICAL);
   text.setPadding(h.dp(9),0,h.dp(5),0);
   TextView name=h.text(label,16,foreground);
   name.setTypeface(Typeface.DEFAULT_BOLD);name.setSingleLine(false);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
   text.addView(name,-1,-2);
   TextView description=h.text(subtitle,13,muted);
   description.setSingleLine(false);description.setMaxLines(2);description.setEllipsize(android.text.TextUtils.TruncateAt.END);
   LinearLayout.LayoutParams sub=h.lp(-1,-2);sub.topMargin=h.dp(3);
   text.addView(description,sub);
   h.grow(row,text);
   View indicator;
   if(category!=0){
    TextView chevron=h.text("›",26,selected?highlight:muted);chevron.setGravity(Gravity.CENTER);indicator=chevron;
   }else indicator=new Selection(h,selected,highlight,ink?0xff777777:0xff98a0aa);
   row.addView(indicator,h.dp(26),h.dp(26));
   // The whole card is a single accessible selection target.
   for(int i=0;i<row.getChildCount();i++)
    row.getChildAt(i).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
   LinearLayout.LayoutParams item=h.lp(-1,rowHeight);item.topMargin=h.dp(6);
   options.addView(row,item);
  }
  dialog.setView(panel,0,0,0,0);
  h.showDialogWindow(dialog);
  Window window=dialog.getWindow();
  if(window!=null){
   window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
   window.setLayout(dialogWidth,dialogHeight);
  }
 }

 private static GradientDrawable round(int fill,int radius,int border,int stroke){
  GradientDrawable bg=new GradientDrawable();
  bg.setColor(fill);bg.setCornerRadius(radius);
  if(stroke>0)bg.setStroke(stroke,border);
  return bg;
 }
 private static final class Selection extends View {
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final boolean selected;
  private final int active,inactive;
  Selection(Home h,boolean selected,int active,int inactive){
   super(h);this.selected=selected;this.active=active;this.inactive=inactive;
  }
  @Override protected void onDraw(Canvas c){
   float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.76f;
   p.setColor(selected?active:inactive);p.setStyle(selected?Paint.Style.FILL:Paint.Style.STROKE);
   p.setStrokeWidth(Math.max(1,r*.14f));c.drawCircle(x,y,r,p);
   if(selected){
    p.setColor(active==0xff202020?Color.WHITE:0xff18221c);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.20f);
    p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    Path path=new Path();path.moveTo(x-r*.46f,y);path.lineTo(x-r*.10f,y+r*.34f);path.lineTo(x+r*.48f,y-r*.34f);
    c.drawPath(path,p);
   }
  }
 }

 /** A tiny live-drawn sample of the real alphabet layout and search control. */
 private static final class Preview extends View {
  private final LauncherTheme theme;
  private final Home home;
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  Preview(Home h,LauncherTheme theme){super(h);this.home=h;this.theme=theme;}
  void rect(Canvas c,float l,float t,float r,float b,float radius,int fill,boolean border){
   p.setStyle(Paint.Style.FILL);p.setColor(fill);if(theme.glass()&&(fill>>>24)<255){p.setAlpha(255);p.setShader(new LinearGradient(l,t,l,b,theme.glassGradient(fill),null,Shader.TileMode.CLAMP));}else if(theme.beveled()&&border)p.setShader(new LinearGradient(l,t,l,b,theme.bevel(fill),null,Shader.TileMode.CLAMP));c.drawRoundRect(l,t,r,b,radius,radius,p);p.setShader(null);
   if(border||theme.glass()&&(fill>>>24)<255){p.setColor(theme.borderColor());p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(theme.neo()?1.3f:.7f);c.drawRoundRect(l,t,r,b,radius,radius,p);}
   p.setStyle(Paint.Style.FILL);
  }
  void label(Canvas c,String text,float x,float y,float size,int color){
   p.setStyle(Paint.Style.FILL);p.setColor(color);p.setTextSize(size);p.setTypeface(theme.mono()?Typeface.MONOSPACE:(theme.pda()||theme.dex())?home.pocketTypeface():Typeface.create(theme.neo()?"sans-serif-black":"sans-serif-medium",Typeface.NORMAL));
   p.setTextAlign(Paint.Align.CENTER);c.drawText(text,x,y-(p.ascent()+p.descent())/2f,p);
  }
  @Override protected void onDraw(Canvas c){
   c.save();c.scale(getWidth()/100f,getHeight()/78f);
   boolean ink=(theme.light()&&!theme.expressive())||theme.device();
   int fg=theme.foreground(0xfff4f5f7);
   if(theme.glass()){
    p.setShader(new LinearGradient(0,0,100,78,new int[]{0xff233a70,0xffb6758b,0xff142a50},null,Shader.TileMode.CLAMP));
    c.drawRoundRect(.5f,.5f,99.5f,77.5f,8,8,p);p.setShader(null);
   }else rect(c,.5f,.5f,99.5f,77.5f,8,theme.device()?theme.surface(0xff0a0b0d):theme.expressive()?0xffdcd1ed:theme.dex()?0xffd9c9c2:theme.pda()?0xff879367:theme.neo()?0xffe8cfa4:ink?0xffd6d6d0:0xff171a20,ink);
   if(theme.dex())rect(c,4,4,96,18,5,theme.shellColor(),true);
   rect(c,theme.dex()?7:5,5,theme.dex()?93:95,17,5,theme.surface(0xf5111418),ink);
   label(c,"10:24  |  Thu  |  84%",50,11,6.5f,fg);
   rect(c,5,21,95,73,6,theme.shellColor(),ink);
   if(theme.device()){
    rect(c,7,23,93,33,3,theme.surface(0xff393f49),true);
    label(c,"Maps",50,28,6,fg);
   }
   float width=8.6f,gap=.9f;
   for(int i=0;i<27;i++){
    int row=i/9,col=i%9;
    float x=7+col*(width+gap),y=theme.device()?35+row*7.5f:23+row*11;
    float keyH=theme.device()?7:10;
    boolean selected=i==2;
    int fill=selected?theme.selectedKey(theme.foreground(0xff91edba)):theme.surface(0xff383c43);
    int label=selected?theme.selectedText():fg;
    rect(c,x,y,x+width,y+keyH,theme.expressive()?(selected?5:3):theme.neo()?1:1.8f,fill,ink);
    label(c,i==26?"#":String.valueOf((char)('A'+i)),x+width/2,y+keyH/2,theme.device()?5:5.8f,label);
    if(i==0||i==2||i==6||i==12||i==18){
     p.setColor(theme.dotColor(0xff91edba,selected));c.drawCircle(x+width/2,y+1.5f,.8f,p);
    }
    if(i==2||i==6||i==9||i==12){
     p.setColor(theme.dotColor(0xff72deff,selected));c.drawCircle(x+width/2,y+keyH-1.4f,.8f,p);
    }
   }
   if(theme.device()){p.setColor(theme.borderColor());c.drawRect(7,58,93,59,p);}
   rect(c,7,theme.device()?60:57,93,70,5,theme.surface(0xff393d43),ink);
   label(c,theme.device()?"Apps":"Search",25,theme.device()?65:63.5f,6,fg);
   rect(c,65,theme.device()?61:59,91,69,4,theme.surface(0xff24272e),ink);
   label(c,theme.device()?"Edit Mode":"Lookup",78,theme.device()?65:63.5f,theme.device()?4.6f:5.4f,fg);
   c.restore();
  }
 }
}
