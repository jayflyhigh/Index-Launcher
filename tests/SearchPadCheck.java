package com.jayflyhigh.indexlauncher;
import java.util.*;
final class SearchPadCheck {
 public static void main(String[] args){
  for(int i=0;i<26;i++){
   assert SearchPad.label(i,false).equals(""+(char)('A'+i));
   assert SearchPad.input(i,false,false).equals(""+(char)('a'+i));
   assert SearchPad.input(i,false,true).equals(""+(char)('A'+i));
  }
  assert SearchPad.input(26,false,false).equals("#");
  Set<String> symbols=new HashSet<>();
  for(int i=0;i<GridSpec.COUNT;i++)assert symbols.add(SearchPad.input(i,true,false));
  for(String key:new String[]{"0","1","2","3","4","5","6","7","8","9",".","/",":","?","&","=","-","_","+","@","#","%"})assert symbols.contains(key);
  String example="A🎉B";
  assert SearchPad.backspaceStart(example,example.length())==3;
  assert SearchPad.backspaceStart(example,3)==1;
  assert SearchPad.backspaceStart(example,1)==0;
  assert SearchPad.backspaceStart(example,0)==0;
  System.out.println("Built-in alphabet, symbols and safe deletion checks passed");
 }
}
