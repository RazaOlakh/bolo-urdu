package app.bolo.urdumix;
import android.widget.*;
final class Examples {
 static final String[][] tests={
 {"میں نے آج Carrefour اور Amazon پر Samsung Galaxy A18 5G کی قیمت چیک کی ہے جو تقریباً 206 یورو ہے۔ لیکن میں اسے صرف navigation اور delivery کے لیے خریدنا چاہتا ہوں۔","Carrefour","Amazon","Samsung Galaxy A18 5G","206 یورو","navigation","delivery"},
 {"کل میں ویلنسیا میں میڈیا مارکٹ گیا تھا جہاں گوگل پکسل ایٹ اے اور مٹرولا موٹو جی ففٹی سکس کی قیمتیں دیکھیں۔ لیکن مجھے Samsung Galaxy اے سیونٹی زیادہ پسند آیا۔","Valencia","MediaMarkt","Google Pixel 8a","Motorola Moto G56","اے سیونٹی"},
 {"مجھے واٹس ایپ پر پیغام بھیجیں۔","WhatsApp"},
 {"میں نے گوگل میپس کھولا۔","Google Maps"},
 {"یہ قیمت 199.55 یورو ہے۔","199.55 یورو"},
 {"کیا ایمازون پر 128GB والا فون ہے؟","Amazon","128GB"},
 {"میں آج میڈرڈ جا رہا ہوں۔","Madrid"},
 {"مجھے آئی فون 15 نہیں چاہیے۔","iPhone","15","نہیں"},
 {"ہم 17:30 پر نکلیں گے۔","17:30"},
 {"مجھے یوٹیوب پر ویڈیو ملی۔","YouTube"},
 {"میں نے مائیکروسافٹ کی ویب سائٹ دیکھی۔","Microsoft"},
 {"میرا بجٹ 200 یورو ہے، 250 یورو نہیں۔","200 یورو","250 یورو","نہیں"},
 {"مجھے ٹیلیگرام پر لکھو۔","Telegram"},
 {"میں نے لینووو کا کمپیوٹر خریدا۔","Lenovo"},
 {"کل میں لندن پہنچا۔","London"},
 {"مجھے انسٹاگرام کھولنا ہے۔","Instagram"}
 };
 static void run(Main a,Button button){
  if(!a.p.prefs.contains("sealed")){Toast.makeText(a,"Set Groq API key first",1).show();return;}
  button.setEnabled(false);button.setText("Testing…");
  new Thread(()->{
   String summary;
   try{
    String[] input=new String[tests.length];
    for(int i=0;i<input.length;i++)input[i]=Polish.prepare(tests[i][0]);
    String[] out=Polish.request(new Groq(),Vault.read(a.p.prefs),input);
    int ok=0,guards=0;
    String missed="";
    StringBuilder details=new StringBuilder();
    for(int i=0;i<input.length;i++){
     details.append(i+1).append(" · ").append(out[i]).append("\n");
     boolean safe=Polish.safe(input[i],out[i])&&Review.preserves(input[i],out[i]);
     if(safe)guards++;
     boolean pass=safe;
     for(int j=1;j<tests[i].length;j++)pass&=out[i].contains(tests[i][j]);
     if(pass)ok++;else missed+=" "+(i+1);
    }
    a.runOnUiThread(()->button.setOnLongClickListener(v->{new android.app.AlertDialog.Builder(a).setTitle("Sample results").setMessage(details.toString()).setPositiveButton("OK",null).show();return true;}));
    summary="Matches "+ok+"/16 · Safe "+guards+"/16"+(ok==16?"":" · Check"+missed);
   }catch(Exception e){
    String msg=e.getMessage();
    summary=msg!=null&&msg.matches("HTTP [0-9]{3}")?msg:"Check network or key";
   }
   String report=summary;
   a.runOnUiThread(()->{button.setText(report);button.setEnabled(true);});
  }).start();
 }
}








