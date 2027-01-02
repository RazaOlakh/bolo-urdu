package app.bolo.urdumix;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
public final class Append extends Activity {
 Panel panel;
 @Override public void onCreate(Bundle b){
  Ui.theme(this);
  super.onCreate(b);
  Intent intent=getIntent();
  CharSequence original=intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
  if(!Intent.ACTION_PROCESS_TEXT.equals(intent.getAction())||original==null||original.length()==0||
     original.length()>20000||intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY,true)){
   Toast.makeText(this,"Select a word in an editable field",1).show();finish();return;
  }
  String prefix=original.toString();
  panel=new Panel(this,null);
  panel.setPadding(0,0,0,0);
  panel.line("Append after selection",20,Ui.colors(this).ready);
  panel.line("منتخب لفظ برقرار رہے گا۔ صرف نئی آواز منتخب کردہ سروس کو جائے گی۔",16,Ui.colors(this).title);
  panel.accept.setText("Append");
  panel.accept.setOnClickListener(v->{
   if(panel.busy||panel.draft.isEmpty())return;
   String space=Character.isWhitespace(prefix.charAt(prefix.length()-1))?"":" ";
   setResult(RESULT_OK,new Intent().putExtra(Intent.EXTRA_PROCESS_TEXT,prefix+space+panel.draft));
   finish();
  });
  panel.button(panel.row(),"Cancel",false,this::finish);
  setContentView(Ui.page(panel));
 }
 @Override protected void onPause(){if(panel!=null)panel.end();super.onPause();}
}
