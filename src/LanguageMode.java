package app.bolo.urdumix;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

enum LanguageMode {
 URDU("urdu","Urdu script"),
 ROMAN("roman","Roman Urdu"),
 MIXED("mixed","Urdu script + English"),
 ENGLISH("english","English only");

 static final String PREFERENCE="languageMode";
 final String key,label;
 LanguageMode(String key,String label){this.key=key;this.label=label;}
 static LanguageMode fromKey(String key){
  for(LanguageMode mode:values())if(mode.key.equals(key))return mode;
  return MIXED;
 }
 String language(){return this==ENGLISH?"en":"ur";}
 String locale(){return this==ENGLISH?"en-GB":"ur-PK";}
 String prompt(){
  if(this==ENGLISH)return "Transcribe my spoken English verbatim using English spelling.";
  if(this==URDU)return "پاکستانی اردو کی گفتگو اردو رسم الخط میں لکھی گئی ہے۔";
  return "پاکستانی اردو اور English میں گفتگو۔";
 }
 private static final Pattern WORDS=Pattern.compile("[\\p{sc=Arabic}&&[\\p{L}\\p{M}]]+");
 private static final Pattern LATIN=Pattern.compile("[\\p{sc=Latin}&&\\p{L}]+(?:['’][\\p{sc=Latin}&&\\p{L}]+)*");
 private static final Pattern OTHER_LETTERS=Pattern.compile("[\\p{L}&&[^\\p{sc=Latin}]]");
 boolean accepts(String text){return this!=ENGLISH||!OTHER_LETTERS.matcher(text).find();}
 String format(String raw,String rules){
  String text=Mix.clean(raw,rules);
  if(this==ROMAN)return replaceWords(WORDS,text,LanguageMode::romanize)
   .replace('،',',').replace('؟','?').replace('؛',';').replace('۔','.');
  if(this==URDU)return replaceWords(LATIN,text,LanguageMode::toUrdu);
  return text;
 }

 private static String replaceWords(Pattern pattern,String text,java.util.function.UnaryOperator<String> convert){
  Matcher matcher=pattern.matcher(text);
  StringBuffer result=new StringBuffer();
  while(matcher.find())matcher.appendReplacement(result,Matcher.quoteReplacement(convert.apply(matcher.group())));
  return matcher.appendTail(result).toString();
 }

 // Common function words resolve vowels that Urdu spelling omits.
 private static final Map<String,String> COMMON=new java.util.HashMap<>();
 static {
  COMMON.put("میں","main");
  COMMON.put("ہم","hum");
  COMMON.put("تم","tum");
  COMMON.put("آپ","aap");
  COMMON.put("یہ","yeh");
  COMMON.put("وہ","woh");
  COMMON.put("کیا","kya");
  COMMON.put("کیوں","kyun");
  COMMON.put("کیسے","kaise");
  COMMON.put("کہاں","kahan");
  COMMON.put("کب","kab");
  COMMON.put("ہے","hai");
  COMMON.put("ہیں","hain");
  COMMON.put("ہوں","hoon");
  COMMON.put("ہو","ho");
  COMMON.put("تھا","tha");
  COMMON.put("تھی","thi");
  COMMON.put("تھے","thay");
  COMMON.put("نہیں","nahin");
  COMMON.put("کہ","ke");
  COMMON.put("کے","ke");
  COMMON.put("کا","ka");
  COMMON.put("کی","ki");
  COMMON.put("کو","ko");
  COMMON.put("سے","se");
  COMMON.put("پر","par");
  COMMON.put("نے","ne");
  COMMON.put("اور","aur");
  COMMON.put("یا","ya");
  COMMON.put("بھی","bhi");
  COMMON.put("لیے","liye");
  COMMON.put("آج","aaj");
  COMMON.put("کل","kal");
  COMMON.put("اب","ab");
  COMMON.put("جب","jab");
  COMMON.put("مجھے","mujhe");
  COMMON.put("ہمیں","hamein");
  COMMON.put("وقت","waqt");
  COMMON.put("حال","haal");
  COMMON.put("سلام","salaam");
  COMMON.put("شکریہ","shukriya");
  COMMON.put("بہت","bohat");
  COMMON.put("اچھا","achha");
  COMMON.put("ٹھیک","theek");
  COMMON.put("چاہیے","chahiye");
  COMMON.put("کر","kar");
  COMMON.put("رہا","raha");
  COMMON.put("رہی","rahi");
  COMMON.put("بات","baat");
  COMMON.put("نام","naam");
  COMMON.put("پانی","paani");
 }
 private static final String URDU_LETTERS="اآبپتٹثجچحخدڈذرڑزژسشصضطظعغفقکگلمنںوہھییےئؤأإةك";
 private static final String[] ROMAN_LETTERS={
  "a","aa","b","p","t","t","s","j","ch","h","kh","d","d","z","r","r","z","zh",
  "s","sh","s","z","t","z","","gh","f","q","k","g","l","m","n","n","o","h","h",
  "i","i","e","y","u","a","i","h","k"
 };
 private static String romanize(String word){
  String plain=Normalizer.normalize(word,Normalizer.Form.NFKC).replaceAll("\\p{M}","");
  String common=COMMON.get(plain);
  if(common!=null)return common;
  StringBuilder out=new StringBuilder();
  for(int i=0;i<plain.length();i++){
   char ch=plain.charAt(i);
   int pos=URDU_LETTERS.indexOf(ch);
   if(ch=='ا'&&i>0)out.append("aa");
   else if(ch=='و'&&i==0&&plain.length()>1)out.append('w');
   else if((ch=='ی'||ch=='ي')&&i==0&&plain.length()>1)out.append('y');
   else if(pos>=0)out.append(ROMAN_LETTERS[pos]);
   else out.append(ch);
  }
  return out.length()==0?plain:out.toString();
 }

 // Phonetic spelling for Latin words returned by an Urdu recognizer.
 private static final String[] LATIN_PAIRS={"sh","ch","th","ph","kh","gh","zh","qu","oo","ee"};
 private static final String[] URDU_PAIRS={"ش","چ","تھ","ف","خ","غ","ژ","کو","و","ی"};
 private static final String LATIN_LETTERS="abcdefghijklmnopqrstuvwxyz";
 private static final String[] URDU_SOUNDS={"ا","ب","ک","د","ے","ف","گ","ہ","ی","ج","ک","ل","م",
  "ن","و","پ","ق","ر","س","ٹ","و","و","و","کس","ی","ز"};
 private static final String[] URDU_NAMES={"اے","بی","سی","ڈی","ای","ایف","جی","ایچ","آئی","جے","کے","ایل","ایم",
  "این","او","پی","کیو","آر","ایس","ٹی","یو","وی","ڈبلیو","ایکس","وائی","زی"};
 private static String toUrdu(String original){
  String word=Normalizer.normalize(original,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);
  boolean acronym=original.equals(original.toUpperCase(Locale.ROOT))&&original.length()<=5;
  StringBuilder out=new StringBuilder();
  for(int i=0;i<word.length();i++){
   char c=word.charAt(i);
   int letter=LATIN_LETTERS.indexOf(c);
   if(letter<0){if(c!='\''&&c!='’')out.append(c);continue;}
   if(acronym){if(i>0)out.append(' ');out.append(URDU_NAMES[letter]);continue;}
   int pair=0;
   while(pair<LATIN_PAIRS.length&&!word.startsWith(LATIN_PAIRS[pair],i))pair++;
   if(pair<LATIN_PAIRS.length){out.append(URDU_PAIRS[pair]);i++;}
   else if(c!='e'||i!=word.length()-1||word.length()<=2)out.append(URDU_SOUNDS[letter]);
  }
  return out.toString();
 }
}
