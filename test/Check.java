package app.bolo.urdumix;
class Check {
 static void check(String a,String b){String c=Mix.clean(a,"");if(!c.equals(b)) throw new AssertionError(c);}
 public static void main(String[] args){
 for(int width:new int[]{320,360,411,600,840,1200}){
  for(float density:new float[]{1f,2.625f,3f}){
   int px=Math.round(width*density);
   int room=px-2*LayoutRules.gutter(px,density);
   if(room>Math.round(680*density)||room<Math.round(288*density))throw new AssertionError("page bounds");
  }
 }
 if(!LayoutRules.stack(272,112,3)||LayoutRules.stack(336,112,3)||
    LayoutRules.stack(272,70,3)||LayoutRules.stack(272,350,1)||
    !LayoutRules.stack(296,166,2))throw new AssertionError("action layout");
 System.out.println("Page widths, density and action wrapping passed");
 String legacy=" کارفور = old\r\ninvalid\n=skip\nکارفور=Carrefour\nخالی=\nقیمت=2=2";
 java.util.Map<String,String> parsed=Mix.parse(legacy);
 if(parsed.size()!=3||!"Carrefour".equals(parsed.get("کارفور"))||!"".equals(parsed.get("خالی"))||
    !"2=2".equals(parsed.get("قیمت"))||!Mix.parse("").isEmpty())throw new AssertionError("dictionary migration");
 java.util.StringJoiner saved=new java.util.StringJoiner("\n");
 parsed.forEach((k,v)->saved.add(k+"="+v));
 if(!Mix.parse(saved.toString()).equals(parsed))throw new AssertionError("dictionary round trip");
 System.out.println("Legacy dictionary parsing and round trip passed");
 TouchGuide touch=new TouchGuide();
 touch.down(true,8,72);
 if(touch.move(22)||!touch.tap(22))throw new AssertionError("locked tremor");
 touch.down(true,8,72);
 touch.move(45);
 if(touch.tap(0))throw new AssertionError("slide away");
 touch.down(false,8,48);
 if(!touch.move(10)||!touch.dragged()||touch.tap(0))throw new AssertionError("drag");
 touch.down(false,8,48);touch.cancel();
 if(touch.move(18)||touch.tap(0))throw new AssertionError("cancel");
 touch.down(false,8,48);
 if(!touch.tap(4))throw new AssertionError("normal tap");
 if(!touch.accept(100,true,true)||touch.accept(549,false,true)||
    !touch.accept(550,false,true)||!touch.accept(101,false,false))throw new AssertionError("tap guard");
 for(int i=0;i<9;i++){
  if(TouchGuide.offset(200,i%3)!=200-100*(i%3)||TouchGuide.offset(400,i/3)!=400-200*(i/3))
    throw new AssertionError("position "+i);
 }
 touch.down(false,8,48);
 if(!touch.hold()||touch.tap(0)||touch.hold())throw new AssertionError("holding must consume the tap");
 touch.down(false,8,48);
 touch.move(12);
 if(touch.hold()||!touch.dragged())throw new AssertionError("drag must not open the language menu");
 touch.cancel();
 System.out.println("Bubble taps, holds, drag and cancellation passed");
 for(String result:new String[]{"اوقات اوکے","آج اوقات اوکے","","آج"}){
  Dictation d=new Dictation("");
  d.segment("آج");d.partial("اوقات اوکے");d.stop();d.finishPart(result);
  if(d.active()||!d.current().equals("آج اوقات اوکے"))throw new AssertionError(d.current());
 }
 Dictation d=new Dictation("");
 d.partial("آج اوقات اوکے");d.segment("آج");d.finishPart("");
 for(int i=0;i<30;i++)d.finishPart("");
 if(!d.active()||!d.current().equals("آج اوقات اوکے"))throw new AssertionError(d.current());
 d.finishPart("مزید بات");d.stop();
 if(d.active()||!d.current().endsWith("اوکے مزید بات"))throw new AssertionError();
 System.out.println("Manual stop, silence and trailing words passed");
 check("سامسنگ کارفور ۱۷","سامسنگ کارفور 17");
 if(!OldDefaults.matches("کارفور","Carrefour")||OldDefaults.matches("کارفور","New"))throw new AssertionError("migration");
 if(!Mix.clean("لفظ","لفظ=one").equals("one")||!Mix.clean("لفظ","لفظ=two").equals("two"))throw new AssertionError("local rules");
 check("لفظ","لفظ");
 Dictation entry=new Dictation("earlier text");
 if(!entry.spoken().isEmpty())throw new AssertionError();
 entry.segment("new");
 if(!entry.spoken().equals("new"))throw new AssertionError();
 entry.finishPart("");entry.finishPart("words");
 if(!entry.spoken().equals("new words"))throw new AssertionError();
 byte[] h=Groq.header(16000);
 java.nio.ByteBuffer buf=java.nio.ByteBuffer.wrap(h).order(java.nio.ByteOrder.LITTLE_ENDIAN);
 if(h.length!=44||buf.getInt(4)!=32036||buf.getInt(24)!=16000||buf.getInt(40)!=32000)throw new AssertionError();
 String body=new String(Groq.prefix("xyz"),java.nio.charset.StandardCharsets.UTF_8);
 if(!body.contains("whisper-large-v3")||!body.contains("\r\n\r\nur\r\n")||!body.endsWith("audio/wav\r\n\r\n"))throw new AssertionError();
 String englishBody=new String(Groq.prefix("xyz",LanguageMode.ENGLISH),java.nio.charset.StandardCharsets.UTF_8);
 if(!englishBody.contains("\r\n\r\nen\r\n")||!LanguageMode.ENGLISH.accepts("Meeting at 3.")
    ||LanguageMode.ENGLISH.accepts("Meeting کل")||LanguageMode.fromKey("old")!=LanguageMode.MIXED)
  throw new AssertionError("English routing or migration");
 if(!LanguageMode.MIXED.format("Meeting کل ۳ بجے ہے۔","").equals("Meeting کل 3 بجے ہے۔")
    ||!LanguageMode.ROMAN.format("آپ کیسے ہیں؟","").equals("aap kaise hain?")
    ||!LanguageMode.ROMAN.format("سلام USB","").equals("salaam USB")
    ||!LanguageMode.URDU.format("GPS ۵","").equals("جی پی ایس 5"))
  throw new AssertionError("output scripts");
 if(!ReleaseVersion.newer("1.10","1.9")||!ReleaseVersion.newer("2.0","1.99")
    ||ReleaseVersion.newer("1.9","1.10")||ReleaseVersion.newer("1.9.0","1.9")
    ||ReleaseVersion.newer("../9.0","1.0")||!ReleaseVersion.asset("1.28").equals("Bolo-Access-1.28.apk"))
  throw new AssertionError("release version ordering");
 System.out.println("Language routing, script formatting and release version checks passed");
 if(Polish.safe("199.55 یورو","19955 یورو")||Polish.safe("A17","A70")||
    Polish.safe("اے سیونٹی","A17")||Polish.safe("فون نہیں","فون")||
    !Polish.safe("یہ 206 یورو ہے","یہ 206 یورو ہے۔")||
    !Polish.prepare("گوگل پکسل ایٹ اے").equals("گوگل پکسل ایٹ اے"))throw new AssertionError();
 for(String[] pair:new String[][]{
  {"کیا Save کا بٹن ہے","کیا Shut کا بٹن ہے"},
  {"کیا Send کا بٹن ہے","کیا Save کا بٹن ہے"},
  {"میں نے Pixel خریدا","میں نے Galaxy خریدا"},
  {"اب Google Maps دیکھو","اب Google دیکھو"},
  {"اب Apple اور Nike","اب Nike اور Apple"},
  {"اب OK OK","اب OK"},
  {"اب میں گھر ہوں","میں گھر ہوں"},
  {"میں نے USB لگائی","میں نے HDMI لگائی"}}){
   if(Review.preserves(pair[0],pair[1]))throw new AssertionError(pair[0]);
 }
 for(String[] pair:new String[][]{
  {"آج Nike دیکھا","آج Nike دیکھا۔"},
  {"میں نے گوگل میپس کھولا","میں نے Google Maps کھولا۔"},
  {"کیا Amazon پر نائیکی ہے","کیا Amazon پر Nike ہے؟"},
  {"یہ samsung ہے","یہ Samsung ہے۔"}}){
   if(!Review.preserves(pair[0],pair[1]))throw new AssertionError(pair[0]);
 }
 System.out.println("12 mixed-script preservation checks passed");
 String said="اب مجھے یاد نہیں رہنے دو";
 for(String token:new String[]{"سیو","شیو","Save"}){
  Review save=new Review("یہ اے آئی دوبارہ آن کرنے کے بعد کوئی "+token+" کا بٹن بھی ہے کہ یہ خود ہی آن ہو جاتی ہے۔");
  save.input=Polish.prepare(save.raw);
  if(!save.input.contains("Save کا بٹن"))throw new AssertionError(save.input);
  String good=save.input.replace("اے آئی","AI");
  save.consider(good.replace("Save","shut"));
  if(!save.output.equals(save.input))throw new AssertionError(save.output);
  save.consider(good);
  if(!save.output.equals(good))throw new AssertionError(save.output);
 }
 for(String plain:new String[]{"Shut down کا بٹن","شٹ ڈاؤن کا بٹن","شیو کرنے کے بعد","سیو کا بٹنوں"}){
  if(!Polish.prepare(plain).equals(plain))throw new AssertionError(plain);
 }
 System.out.println("Save context and AI substitution checks passed");
 for(String bad:new String[]{"مجھے جات نہیں رہنے دو۔","مجھے یاد نہیں رہنے دو","اب مجھے جات نہیں رہنے دو","اب مجھے یاد نہیں رہنے"}){
  Review r=new Review(said);r.consider(bad);
  if(!r.output.equals(said)||!r.proposal.equals(bad))throw new AssertionError(r.state);
 }
 Review r=new Review(said);r.consider("اب مجھے یاد نہیں، رہنے دو۔");
 if(!r.output.endsWith("دو۔")||!Review.preserves("میں نے نائیکی سے لیا","میں نے Nike سے لیا۔"))throw new AssertionError();
 check(said,said);
 check("مجھے جات نہیں رہنے دو۔","مجھے جات نہیں رہنے دو۔");
 System.out.println("6 correction checks and Urdu word loss tests passed");
 System.out.println("Personal dictionary checks and Groq WAV/multipart checks passed");
 }
}





