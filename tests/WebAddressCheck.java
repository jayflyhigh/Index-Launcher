package com.jayflyhigh.indexlauncher;
final class WebAddressCheck {
 public static void main(String[] args){
  String[][] valid={
   {"google.com","https://google.com"},
   {"www.youtube.com","https://www.youtube.com"},
   {"example.com/path?a=b&c=d#anchor","https://example.com/path?a=b&c=d#anchor"},
   {"HTTP://Example.COM:8080/a","http://example.com:8080/a"},
   {"https://example.com/a%20b","https://example.com/a%20b"},
   {"münchen.de","https://xn--mnchen-3ya.de"},
   {"example.com/日本","https://example.com/%E6%97%A5%E6%9C%AC"},
   {"localhost:8080","https://localhost:8080"},
   {"http://192.168.1.10:8000","http://192.168.1.10:8000"},
   {"192.168.1.10","https://192.168.1.10"},
   {"http://[::1]:8080","http://[::1]:8080"},
   {"  openai.com  ","https://openai.com"}
  };
  for(String[] pair:valid)assert WebAddress.normalize(pair[0]).equals(pair[1]):pair[0]+" => "+WebAddress.normalize(pair[0]);
  for(String term:new String[]{"","Google","weather in Jacksonville","email@example.com","version 3.34","3.34","10.0.0.999",
   "foo..com","example.com:0","example.com:99999","https://example.com:abc","https://foo.com@evil.com",
   "javascript:alert(1)","file:///sdcard/test","ftp://example.com","intent://example.com","//example.com",
   "example.com other words","https://","example.c","https://-example.com","http://256.1.1.1"}){
   assert !WebAddress.recognized(term):term;
  }
  SearchHeader empty=SearchHeader.create(0,false,true,false,0,true,false,true,true);
  assert empty.detail.equals("Press Enter to open website");
  SearchHeader matches=SearchHeader.create(0,false,true,false,2,true,true,true,true);
  assert SearchHeader.status(matches,2,true,false).equals("Enter opens website");
  System.out.println("Website recognition, safe browser addresses and web prompts passed");
 }
}
