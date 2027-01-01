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
  text("Downloads from GitHub · Wi-Fi recommended",13);
  card(first);
  card(first==ModelPack.TINY?ModelPack.SMALL:ModelPack.TINY);
  dialog.show();
 }
 static File folder(android.content.Context c){return new File(c.getNoBackupFilesDir(),"speech-v1");}
 private TextView text(String value,int size){
  TextView t=new TextView(host);t.setText(value);t.setTextSize(size);t.setTextColor(0xffe6dcff);
  t.setPadding(0,panel.dp(5),0,panel.dp(4));body.addView(t,-1,-2);return t;
 }
 private void card(ModelPack pack){
  Ui.heading(text(pack.title+"  ·  "+ModelPack.mb(pack.total),18));
  ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);
  body.addView(bar,-1,-2);
  bar.setContentDescription(pack.title+" download progress");
  TextView info=text("Checking files…",14);
  LinearLayout row=new Ui.Actions(host);body.addView(row,-1,-2);
  Button action=panel.button(row,"Download",true,()->{
   if(pack.removing)return;
   if(pack.running){pack.pause=true;return;}
   if(pack.ready(dir)){engines.check(pack.id);dialog.dismiss();return;}
   pack.start(dir);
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
       if(pack==ModelPack.SMALL&&LocalSpeech.model!=null){
        LocalSpeech.model.release();LocalSpeech.model=null;
       }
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
    info.setTextColor(failed||state.startsWith("Could not")?Ui.ERROR:Ui.MUTED);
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
    info.postDelayed(this,450);
   }
  });
 }
}
