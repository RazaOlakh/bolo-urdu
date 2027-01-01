package app.bolo.urdumix;
import java.util.*;
import java.util.regex.*;

public final class Mix {
 static final String L="(?<![\\p{L}\\p{M}\\p{N}_])",R="(?![\\p{L}\\p{M}\\p{N}_])";
 static Map<String,String> parse(String rules){
  Map<String,String> words=new LinkedHashMap<>();
  for(String row:rules.split("\n")){
   int i=row.indexOf('=');
   if(i>0 && !row.substring(0,i).trim().isEmpty())words.put(row.substring(0,i).trim(),row.substring(i+1).trim());
  }
  return words;
 }
 static String clean(String input,String rules){
  String t=input;
  for(int n=0;n<10;n++) t=t.replace((char)(0x6f0+n),(char)('0'+n)).replace((char)(0x660+n),(char)('0'+n));
  Map<String,String> words=parse(rules);
  List<String> keys=new ArrayList<>(words.keySet());
  keys.sort((a,b)->b.length()-a.length());
  if(!keys.isEmpty()){
   StringJoiner choices=new StringJoiner("|");
   for(String k:keys) choices.add(Pattern.quote(k));
   Matcher m=Pattern.compile(L+"(?:"+choices+")"+R).matcher(t);
   StringBuffer out=new StringBuffer();
   while(m.find())m.appendReplacement(out,Matcher.quoteReplacement(words.get(m.group())));
   t=m.appendTail(out).toString();
  }
  return t.trim();
 }
}
