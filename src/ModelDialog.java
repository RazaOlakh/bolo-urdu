package app.bolo.urdumix;

import android.app.*;
import android.widget.*;
import java.io.*;

final class ModelDialog {
 private final Main host;
 private final Panel panel;
 private final File dir;
 private final RadioGroup engines;
 private final LinearLayout body;
 private final AlertDialog dialog;

 ModelDialog(Main host,RadioGroup engines,ModelPack first){
  this.host=host;this.engines=engines;panel=host.p;
  dir=folder(host);
  body=new LinearLayout(host);body.setOrientation(1);
  int space=panel.dp(16);body.setPadding(space,space,space,space);
  ScrollView scroll=new ScrollView(host);scroll.addView(body);
  dialog=new AlertDialog.Builder(host).setTitle("Offline models")
    .setView(scroll).setPositiveButton("Close",null).create();
  text("صرف ضرورت کا ماڈل ڈاؤن لوڈ کریں۔ فون اور Groq کے لیے یہ ضروری نہیں۔",15);
  text("اردو میں غلطی کی شرح جتنی کم ہو، اتنا بہتر۔",16);
  text("Urdu word error rate · Lower is better. Desktop test on 13 read clips (284 words). Results may differ on your phone or with mixed English.",14);
  text("GitHub and Hugging Face · Wi-Fi recommended",13);
  comparison();
  card(first);
  for(ModelPack pack:OfflineCatalog.ALL)if(pack!=first)card(pack);
  dialog.show();
 }
 static File folder(android.content.Context c){return new File(c.getNoBackupFilesDir(),"speech-v1");}
 private void comparison(){
  Button toggle=new Button(host);
  Ui.style(toggle,false);
  toggle.setText("Compare all models");
  body.addView(toggle,-1,-2);
  LinearLayout table=new LinearLayout(host);
  table.setOrientation(LinearLayout.VERTICAL);
  table.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_LTR);
  table.setVisibility(android.view.View.GONE);
  body.addView(table,-1,-2);
  comparisonRow(table,null);
  for(ModelPack pack:OfflineCatalog.ALL)comparisonRow(table,pack);
  toggle.setOnClickListener(v->{
   boolean show=table.getVisibility()!=android.view.View.VISIBLE;
   table.setVisibility(show?android.view.View.VISIBLE:android.view.View.GONE);
   toggle.setText(show?"Hide comparison":"Compare all models");
  });
 }
 private void comparisonRow(LinearLayout table,ModelPack pack){
  LinearLayout row=new LinearLayout(host);
  row.setGravity(android.view.Gravity.CENTER_VERTICAL);
  boolean header=pack==null;
  String[] cells=header?new String[]{"Model","MB","Error"}:
   new String[]{pack.title,ModelPack.mb(pack.total).replace(" MB",""),pack.errorRate()};
  if(header||table.getChildCount()%2==0)row.setBackgroundColor(Ui.colors(host).card);
  for(int i=0;i<cells.length;i++){
   TextView t=new TextView(host);
   t.setText(cells[i]);t.setTextSize(14);t.setTextColor(header?Ui.colors(host).accent:Ui.colors(host).title);
   t.setPadding(panel.dp(4),panel.dp(8),panel.dp(4),panel.dp(8));
   t.setGravity(i==0?android.view.Gravity.LEFT:android.view.Gravity.RIGHT);
   t.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   row.addView(t,new LinearLayout.LayoutParams(0,-2,i==0?1.6f:1f));
  }
  row.setScreenReaderFocusable(true);
  row.setAccessibilityHeading(header);
  row.setContentDescription(header?"Model, download size, Urdu word error rate":
   pack.title+", "+ModelPack.mb(pack.total)+", Urdu word error rate "+pack.errorRate());
  table.addView(row,-1,-2);
 }
 private TextView text(String value,int size){
  TextView t=new TextView(host);t.setText(value);t.setTextSize(size);t.setTextColor(Ui.colors(host).title);
  t.setPadding(0,panel.dp(5),0,panel.dp(4));body.addView(t,-1,-2);return t;
 }
 private void card(ModelPack pack){
  TextView title=text(pack.title+"  ·  "+ModelPack.mb(pack.total),18);
  title.setPadding(0,panel.dp(20),0,panel.dp(2));
  Ui.heading(title);
  text("Urdu word error rate   "+pack.errorRate(),16);
  if(pack.large())text("High memory use · زیادہ ریم درکار ہے",14);
  ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);
  body.addView(bar,-1,-2);
  bar.setContentDescription(pack.title+" download progress");
  TextView info=text("Checking files…",14);
  LinearLayout row=new Ui.Actions(host);body.addView(row,-1,-2);
  Button action=panel.button(row,"Download",true,()->{
   if(pack.removing)return;
   if(pack.running){pack.pause=true;return;}
   if(pack.ready(dir)){engines.check(pack.id);dialog.dismiss();return;}
   if(pack.large()&&pack.bytes(dir)==0){
    new AlertDialog.Builder(host).setTitle("Download "+pack.title+"?")
     .setMessage(ModelPack.mb(pack.total)+" download. This model may run slowly or close the app on low-memory or 32-bit phones. Try TinyASR first on those devices.\n\nکم ریم والے فون پر ایپ بند ہو سکتی ہے۔")
     .setNegativeButton("Cancel",null).setPositiveButton("Download",(d,w)->pack.start(dir)).show();
   }else pack.start(dir);
  });
  Button remove=panel.button(row,"Remove",false,()->{
   if(pack.running||pack.removing)return;
   new AlertDialog.Builder(host).setTitle("Remove "+pack.title+"?")
    .setMessage("Remove only the model files. Your dictionary stays. To dictate offline again, download this model or choose another voice.")
    .setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{
     if(pack.running||pack.removing)return;
     pack.removing=true;
     LocalSpeech.worker.execute(()->{
      try{
       if(LocalSpeech.loaded==pack)LocalSpeech.unload();
       pack.clear(dir);pack.status="";
      }catch(IOException|RuntimeException e){pack.status="Could not remove · retry";}
      finally{pack.removing=false;}
     });
    }).show();
  });
  action.setContentDescription("Download "+pack.title);
  remove.setContentDescription("Remove "+pack.title);
  action.setEnabled(false);remove.setVisibility(android.view.View.GONE);
  info.post(new Runnable(){
   String previous="";
   public void run(){
    if(!dialog.isShowing()||host.isDestroyed())return;
    boolean busy=pack.running,ready=pack.ready(dir);
    long bytes=pack.bytes(dir);
    bar.setProgress((int)(100*bytes/pack.total));
    bar.setVisibility(busy||bytes>0&&!ready?0:8);
    String state=pack.removing?"Removing…":ready?"Ready":pack.status;
    boolean failed=!busy&&!ready&&(state.contains("failed")||state.startsWith("Free up"));
    String message=state.isEmpty()?(bytes>0?"Paused":"Not installed"):state;
    if(busy||!ready&&bytes>0)message+="  "+ModelPack.mb(bytes)+" / "+ModelPack.mb(pack.total);
    if(!message.contentEquals(info.getText()))info.setText(message);
    info.setTextColor(failed||state.startsWith("Could not")?Ui.colors(host).error:Ui.colors(host).muted);
    if(!previous.equals(state)){
     if(!previous.isEmpty()&&!state.isEmpty())info.announceForAccessibility(pack.title+" "+state);
     previous=state;
    }
    String caption=failed?"Retry":busy?(pack.pause?"Pausing…":"Pause"):ready?
     (engines.getCheckedRadioButtonId()==pack.id?"Selected":"Use model"):bytes>0?"Resume":"Download";
    if(!caption.contentEquals(action.getText())){
     action.setText(caption);
     action.setContentDescription(caption+" "+pack.title);
    }
    action.setEnabled(!pack.removing&&!(busy&&pack.pause));
    remove.setVisibility(!busy&&!pack.removing&&bytes>0?0:8);
    info.postDelayed(this,busy||pack.removing?450:1250);
   }
  });
 }
}
