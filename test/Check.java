package app.bolo.urdumix;
class Check {
 static void check(String a,String b){String c=Mix.clean(a,Mix.DEFAULTS);if(!c.equals(b)) throw new AssertionError(c);}
 public static void main(String[] args){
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
 System.out.println("Bubble positioning, locked taps, cancellation and repeat taps passed");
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
 check("آج میں نے سامسنگ گلیکسی اے 18 کی قیمت کارفور اور امیزون سے چیک کی ہے جو کہ تقریباً 208 یورو ہے۔","آج میں نے Samsung Galaxy A18 کی قیمت Carrefour اور Amazon سے چیک کی ہے جو کہ تقریباً 208 یورو ہے۔");
 check("سامسونگ گلیکسی اے ایٹین کی قیمت دوسو آٹھ یورو","Samsung Galaxy A18 کی قیمت 208 یورو");
 check("اے ۱۷ فائیو جی ۱۲۸ جی بی","A17 5G 128GB");
 check("مجھے WhatsApp پر لکھیں۔","مجھے WhatsApp پر لکھیں۔");
 check("اسامسنگ ٤ جی","اسامسنگ 4G");
 check("آج میں گھر پر ہوں","آج میں گھر پر ہوں");
 check("میں نے شام شاہ Galaxy A18 کی قیمت کار فور اور Amazon کی ایپ سے چیک کی","میں نے Samsung Galaxy A18 کی قیمت Carrefour اور Amazon کی ایپ سے چیک کی");
 check("شام شاہ گلیکسی اے ۱۸ اور سام سنگ Galaxy A17","Samsung Galaxy A18 اور Samsung Galaxy A17");
 check("شام شاہ کے گھر گئے","شام شاہ کے گھر گئے");
 check("وشپر فلو اور گوگل وائس ٹائپنگ","Wispr Flow اور Google Voice Typing");
 check("گروک کی اے پی آئی","Grok کی API");
 check("آپ بولو، میں سن رہا ہوں","آپ بولو، میں سن رہا ہوں");
 check("میں نے آج سامسانگلکشی ا18 کی کتی ہے کیمت Carrefour اور Amazon سے چیک کی ہے","میں نے آج Samsung Galaxy A18 کی کتی ہے قیمت Carrefour اور Amazon سے چیک کی ہے");
 check("سامسنگگلیکسی ا۱۷ کی کیمت","Samsung Galaxy A17 کی قیمت");
 check("ا18 اور 200 اور 600","ا18 اور 200 اور 600");
 check("سامشنگ لیکسی ا18 5G کاری فور دو سو چھ یورو","Samsung Galaxy A18 5G Carrefour 206 یورو");
 byte[] h=Groq.header(16000);
 java.nio.ByteBuffer buf=java.nio.ByteBuffer.wrap(h).order(java.nio.ByteOrder.LITTLE_ENDIAN);
 if(h.length!=44||buf.getInt(4)!=32036||buf.getInt(24)!=16000||buf.getInt(40)!=32000)throw new AssertionError();
 String body=new String(Groq.prefix("xyz"),java.nio.charset.StandardCharsets.UTF_8);
 if(!body.contains("whisper-large-v3")||!body.contains("\r\n\r\nur\r\n")||!body.endsWith("audio/wav\r\n\r\n"))throw new AssertionError();
 if(Polish.safe("199.55 یورو","19955 یورو")||Polish.safe("A17","A70")||
    Polish.safe("اے سیونٹی","A17")||Polish.safe("فون نہیں","فون")||
    !Polish.safe("یہ 206 یورو ہے","یہ 206 یورو ہے۔")||
    !Polish.prepare("گوگل پکسل ایٹ اے").equals("Google Pixel 8a"))throw new AssertionError();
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
 System.out.println("16 text checks and Groq WAV/multipart checks passed");
 }
}





