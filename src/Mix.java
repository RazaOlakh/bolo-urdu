package app.bolo.urdumix;
import java.util.*;
import java.util.regex.*;

public final class Mix {
 static final String DEFAULTS=String.join("\n",
 "وشپر فلو=Wispr Flow","وش پر فلو=Wispr Flow","وسپر=Wispr","وشپر=Wispr","سپر وسپر=Superwhisper","سپر ویسپر=Superwhisper",
 "کلپ بورڈ=clipboard","کی بورڈ=keyboard","گوگل وائس ٹائپنگ=Google Voice Typing","اے پی آئی=API","یو ایس بی=USB","آٹو بلاکر=Auto Blocker",
 "ایڈوانس پروٹیکشن=Advanced Protection","آف لائن=offline","کلاؤڈ=cloud","گروک=Grok","سیم سنگ=Samsung","ایمیزون=Amazon",
 "سامسنگ=Samsung","سامسونگ=Samsung","سیمسنگ=Samsung","گلیکسی=Galaxy","گیلیکسی=Galaxy","گلیکشی=Galaxy",
 "اے ایٹین=A18","اے ایٹین کی=A18 کی","اے سیونٹین=A17","اے سیمٹین=A17","ایس ٹوئنٹی فور الٹرا=S24 Ultra",
 "فائیو جی=5G","فور جی=4G","فائیو جی بی=5GB","جی پی ایس=GPS","جی بی=GB",
 "امیزون=Amazon","ایمازون=Amazon","امازون=Amazon","ایمیزون=Amazon","کارفور=Carrefour","کریفور=Carrefour","کیریفور=Carrefour",
 "جیو ویلو=Geovelo","جیوویلو=Geovelo","جیو ویلیو=Geovelo","آرگینک میپس=Organic Maps","گوگل میپس=Google Maps","گوگل میپ=Google Maps",
 "واٹس ایپ=WhatsApp","واٹس اپ=WhatsApp","وائبر=Viber","وائپر فلو=Wispr Flow","وسپر فلو=Wispr Flow","ویسپر فلو=Wispr Flow",
 "گلووو=Glovo","گلوو=Glovo","ڈیلیوری=delivery","نیویگیشن=navigation","بیٹری=battery","چیٹ جی پی ٹی=ChatGPT",
 "دو سو چھ=206","دوسو چھ=206","کاری فور=Carrefour","دلیوری=delivery","نویگیشن=navigation","دو سو آٹھ=208","دوسو آٹھ=208","ایک سو ننانوے=199","دو سو=200");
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
  String t=input.replaceAll(L+"سامشنگ لیکسی"+R,"Samsung Galaxy");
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
  return t.replaceAll(L+"(?:سامسانگ|سامسنگ|سامسونگ|سیمسنگ)\\s*(?:لکشی|لکسی|گلیکشی|گلیکسی|گیلیکسی)"+R,"Samsung Galaxy")
   .replaceAll(L+"(?:شام شاہ|سام سنگ)(?=\\s+Galaxy"+R+")","Samsung")
   .replaceAll(L+"Galaxy\\s+ا(?:ے)?\\s*([0-9]{2})"+R,"Galaxy A$1")
   .replaceAll(L+"کیمت"+R,"قیمت")
   .replaceAll(L+"اپلکیشن"+R,"application")
   .replaceAll(L+"کار فور"+R,"Carrefour")
   .replaceAll(L+"اے\\s+([0-9]{2})"+R,"A$1")
   .replaceAll(L+"([45])\\s*جی"+R,"$1G")
   .replaceAll(L+"([0-9]+)\\s*GB"+R,"$1GB").trim();
 }
}

