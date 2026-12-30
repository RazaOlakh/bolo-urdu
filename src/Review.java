package app.bolo.urdumix;
import java.util.*;
import java.util.regex.*;

final class Review {
 final String raw;
 String input,proposal="",state="AI off",output;
 long readyMs;
 Review(String text){raw=input=output=text;}
 static List<String> words(String s){
  Matcher m=Pattern.compile("[\\p{L}\\p{M}\\p{N}]+").matcher(s);
  List<String> tokens=new ArrayList<>();
  while(m.find())tokens.add(m.group().toLowerCase(Locale.ROOT));
  return tokens;
 }
 static boolean preserves(String a,String b){
  List<String> x=words(a),y=words(b);
  // Preserve the order and multiplicity of existing Latin tokens.
  // Allow additional transliterations, but never silently overwrite an English word.
  int next=0;
  for(String token:x){
   if(!token.matches(".*[a-z].*"))continue;
   while(next<y.size()&&!token.equals(y.get(next)))next++;
   if(next==y.size())return false;
   next++;
  }
  if(x.equals(y))return true;
  if(!b.matches("(?s).*[a-zA-Z].*"))return false;
  // A conversion to a Latin name may replace a span, not remove surrounding Urdu.
  int i=0,j=0;
  while(i<x.size()&&j<y.size()){
   if(x.get(i).equals(y.get(j))){i++;j++;continue;}
   if(!y.get(j).matches("[a-z0-9]+"))return false;
   int start=j;
   while(j<y.size()&&y.get(j).matches("[a-z0-9]+"))j++;
   int limit=Math.min(x.size(),i+3*(j-start));
   do{i++;}while(i<limit&&(j==y.size()||!x.get(i).equals(y.get(j))));
  }
  return i==x.size()&&j==y.size();
 }
 void consider(String result){
  proposal=result;
  boolean ok=Polish.safe(input,result)&&preserves(input,result);
  state=ok?"AI applied":"AI rejected · original kept";
  output=Polish.fallback(ok?result:input);
 }
 String report(String finalText){
  return "1 · Whisper ("+readyMs+" ms mic startup)\n"+raw+
   (input.equals(raw)?"":"\n\nBefore AI\n"+input)+
   "\n\n2 · "+state+"\n"+(proposal.isEmpty()?"—":proposal)+
   "\n\n3 · After local rules\n"+output+"\n\n4 · Final draft\n"+finalText;
 }
}

