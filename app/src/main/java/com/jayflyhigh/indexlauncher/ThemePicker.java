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

 static void show(Home h){
  boolean ink=h.theme.light();
  boolean neo=h.theme.neo();
  boolean pda=h.theme.pda()||h.theme.dex();
  boolean expressive=h.theme.expressive();
  int screen=h.getResources().getDisplayMetrics().widthPixels;
  int dialogWidth=Math.min(h.dp(420),Math.max(1,screen-h.dp(32)));
  float fontScale=h.getResources().getConfiguration().fontScale;
  int rowHeight=h.dp(ThemeSpacing.pickerRowHeight(fontScale));
  int previewWidth=ThemeSpacing.pickerPreviewWidth(dialogWidth,h.dp(78),h.dp(62));
  int previewHeight=Math.round(previewWidth*.78f);
  int usableHeight=h.safe.getHeight()>0?h.safe.getHeight():h.getResources().getDisplayMetrics().heightPixels;
  LauncherTheme[] choices=LauncherTheme.pickerOrder();
  int optionsHeight=h.dp(4)+choices.length*(rowHeight+h.dp(6));
  int foreground=h.WHITE,muted=h.MUTED,highlight=expressive?0xff65438d:ink?0xff202020:0xff91edba;
  LinearLayout panel=h.box(true);
  panel.setPadding(h.dp(16),h.dp(12),h.dp(16),h.dp(16));
  panel.setBackground(round(h.theme.surface(DARK),h.dp(neo||pda?10:24),neo||pda?h.theme.borderColor():0,neo||pda?h.dp(2):0));

  AlertDialog dialog=new AlertDialog.Builder(h).create();
  LinearLayout header=h.box(false);
  TextView title=h.text("Themes",21,foreground);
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
  options.setPadding(0,h.dp(4),0,0);
  scroll.addView(options,-1,-2);
  panel.addView(scroll,-1,ThemeSpacing.pickerScrollHeight(usableHeight,h.dp(108),optionsHeight));
  for(LauncherTheme choice:choices){
   boolean selected=choice==h.theme;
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
   row.setContentDescription(choice.label+", "+choice.description+(selected?", selected":""));
   row.setOnClickListener(v->{
    dialog.dismiss();
    if(choice==h.theme)return;
    h.prefs.edit().putString(LauncherTheme.KEY,choice.id).apply();
    h.recreate();
   });
   Preview preview=new Preview(h,choice);
   row.addView(preview,previewWidth,previewHeight);
   LinearLayout text=h.box(true);
   text.setGravity(Gravity.CENTER_VERTICAL);
   text.setPadding(h.dp(9),0,h.dp(5),0);
   TextView name=h.text(choice.label,16,foreground);
   name.setTypeface(Typeface.DEFAULT_BOLD);name.setSingleLine(false);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
   text.addView(name,-1,-2);
   TextView description=h.text(choice.description,13,muted);
   description.setSingleLine(false);description.setMaxLines(2);description.setEllipsize(android.text.TextUtils.TruncateAt.END);
   LinearLayout.LayoutParams sub=h.lp(-1,-2);sub.topMargin=h.dp(3);
   text.addView(description,sub);
   h.grow(row,text);
   View indicator=new Selection(h,selected,highlight,ink?0xff777777:0xff98a0aa);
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
   window.setLayout(dialogWidth,WindowManager.LayoutParams.WRAP_CONTENT);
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
   p.setStyle(Paint.Style.FILL);p.setColor(fill);if((theme.pda()||theme.dex())&&border)p.setShader(new LinearGradient(l,t,l,b,theme.bevel(fill),null,Shader.TileMode.CLAMP));c.drawRoundRect(l,t,r,b,radius,radius,p);p.setShader(null);
   if(border){p.setColor(theme.borderColor());p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(theme.neo()?1.3f:.7f);c.drawRoundRect(l,t,r,b,radius,radius,p);}
   p.setStyle(Paint.Style.FILL);
  }
  void label(Canvas c,String text,float x,float y,float size,int color){
   p.setStyle(Paint.Style.FILL);p.setColor(color);p.setTextSize(size);p.setTypeface((theme.pda()||theme.dex())?home.pocketTypeface():Typeface.create(theme.neo()?"sans-serif-black":"sans-serif-medium",Typeface.NORMAL));
   p.setTextAlign(Paint.Align.CENTER);c.drawText(text,x,y-(p.ascent()+p.descent())/2f,p);
  }
  @Override protected void onDraw(Canvas c){
   c.save();c.scale(getWidth()/100f,getHeight()/78f);
   boolean ink=theme.light()&&!theme.expressive();
   int fg=theme.foreground(0xfff4f5f7);
   rect(c,.5f,.5f,99.5f,77.5f,8,theme.expressive()?0xffdcd1ed:theme.dex()?0xffd9c9c2:theme.pda()?0xff879367:theme.neo()?0xffe8cfa4:ink?0xffd6d6d0:0xff171a20,ink);
   if(theme.dex())rect(c,4,4,96,18,5,theme.shellColor(),true);
   rect(c,theme.dex()?7:5,5,theme.dex()?93:95,17,5,theme.surface(0xf5111418),ink);
   label(c,"10:24  |  Thu  |  84%",50,11,6.5f,fg);
   rect(c,5,21,95,73,6,theme.shellColor(),ink);
   float width=8.6f,gap=.9f;
   for(int i=0;i<27;i++){
    int row=i/9,col=i%9;
    float x=7+col*(width+gap),y=23+row*11;
    boolean selected=i==2;
    int fill=selected?theme.selectedKey(theme.foreground(0xff91edba)):theme.surface(0xff383c43);
    int label=selected?theme.selectedText():fg;
    rect(c,x,y,x+width,y+10,theme.expressive()?(selected?5:3):theme.neo()?1:1.8f,fill,ink);
    label(c,i==26?"#":String.valueOf((char)('A'+i)),x+width/2,y+5,5.8f,label);
    if(i==0||i==2||i==6||i==12||i==18){
     p.setColor(theme.dotColor(0xff91edba,selected));c.drawCircle(x+width/2,y+1.5f,.8f,p);
    }
    if(i==2||i==6||i==9||i==12){
     p.setColor(theme.dotColor(0xff72deff,selected));c.drawCircle(x+width/2,y+8.6f,.8f,p);
    }
   }
   rect(c,7,57,93,70,5,theme.surface(0xff393d43),ink);
   label(c,"Search",25,63.5f,6,fg);
   rect(c,65,59,91,68,4,theme.surface(0xff24272e),ink);
   label(c,"Lookup",78,63.5f,5.4f,fg);
   c.restore();
  }
 }
}
