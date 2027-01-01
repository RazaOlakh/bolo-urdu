package app.bolo.urdumix;

import android.app.*;
import android.database.sqlite.SQLiteException;
import android.view.*;
import android.widget.*;
import java.util.List;

final class HistoryView {
 private final Main host;
 private final Lexicon store;
 private final ListView list;
 private final TextView status;
 private final AlertDialog dialog;
 HistoryView(Main activity){
  host=activity;store=Lexicon.get(host);
  LinearLayout body=new LinearLayout(host);body.setOrientation(LinearLayout.VERTICAL);
  int pad=host.p.dp(16);body.setPadding(pad,pad,pad,pad);
  CheckBox enabled=new CheckBox(host);
  enabled.setMinHeight(host.p.dp(48));
  enabled.setText("Save on this phone · ہسٹری محفوظ کریں");
  enabled.setChecked(store.tracking());

  body.addView(enabled);
  TextView info=new TextView(host);
  info.setText("Last 50 dictations, text only. Turning off stops new saves. Clear to delete saved text.\nصرف آخری 50 تحریریں۔ پرانی ہسٹری مٹانے کے لیے Clear دبائیں۔");
  body.addView(info);
  status=new TextView(host);Ui.live(status);
  status.setPadding(0,pad,0,pad);body.addView(status);
  list=new ListView(host);list.addHeaderView(body,null,false);list.setItemsCanFocus(true);
  list.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_list_item_1,new java.util.ArrayList<>()));
  dialog=new AlertDialog.Builder(host).setTitle("History · ہسٹری").setView(list)
   .setNegativeButton("Close",null).setPositiveButton("Clear",null).create();
  dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  dialog.show();Ui.fitDialog(dialog,host);
  enabled.setOnCheckedChangeListener((v,on)->{
   host.p.prefs.edit().putBoolean("keepHistory",on).apply();
   if(empty)emptyState();
  });
  load(false);
 }
 private boolean empty;
 private void emptyState(){
  status.setText(store.tracking()?"Your next dictation will appear here.":"History is off · ہسٹری بند ہے");
 }
 private void clearButton(){
  dialog.getButton(-1).setText("Clear");
  dialog.getButton(-1).setOnClickListener(v->new AlertDialog.Builder(host)
   .setTitle("Delete all history?").setMessage("تمام محفوظ تحریریں حذف کریں؟")
   .setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->load(true)).show());
 }
 private void load(boolean clear){
  empty=false;
  status.setTextColor(Ui.MUTED);
  status.setText(clear?"Clearing…":"Loading history…");
  dialog.getButton(-1).setEnabled(false);
  store.io.execute(()->{
   try{
    List<String> rows=store.history(clear);
    host.runOnUiThread(()->{
     if(!dialog.isShowing()||host.isDestroyed())return;
     empty=rows.isEmpty();
     if(empty)emptyState();else status.setText(rows.size()+" / 50   ·   Newest first");
     clearButton();
     list.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_list_item_1,rows));
     dialog.getButton(-1).setEnabled(!rows.isEmpty());
    });
   }catch(SQLiteException e){host.runOnUiThread(()->{
    if(!dialog.isShowing()||host.isDestroyed())return;
    status.setTextColor(Ui.ERROR);
    status.setText(clear?"Could not clear history. Reload to check.":"Could not read history. Check storage.");
    Button retry=dialog.getButton(-1);retry.setText("Reload");retry.setEnabled(true);
    retry.setOnClickListener(v->load(false));
   });}
  });
 }
}
