package app.bolo.urdumix;

import android.app.AlertDialog;
import android.database.sqlite.SQLiteException;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

final class HistoryView {
 private final Main host;
 private final Lexicon store;
 private final ListView list;
 private final TextView status;
 private final Button clear;
 final LinearLayout view;
 private final List<Lexicon.Entry> entries=new ArrayList<>();
 private boolean loading;

 HistoryView(Main activity){
  host=activity;
  store=Lexicon.get(host);
  view=new LinearLayout(host);
  view.setOrientation(LinearLayout.VERTICAL);
  int pad=host.p.dp(16);
  view.setPadding(pad,host.p.dp(4),pad,pad);
  CheckBox enabled=new CheckBox(host);
  enabled.setMinHeight(host.p.dp(48));
  enabled.setText("Save on this phone");
  enabled.setChecked(store.tracking());
  view.addView(enabled);
  enabled.setOnCheckedChangeListener((button,on)->{
   host.p.prefs.edit().putBoolean("keepHistory",on).apply();
   if(!loading&&entries.isEmpty())emptyState();
  });

  status=new TextView(host);Ui.live(status);
  status.setPadding(0,pad,0,pad);view.addView(status);
  list=new ListView(host);
  view.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  list.setAdapter(new BaseAdapter(){
   public int getCount(){return entries.size();}
   public Lexicon.Entry getItem(int position){return entries.get(position);}
   public long getItemId(int position){return position;}
   public View getView(int position,View recycled,ViewGroup parent){
    LinearLayout row;
    if(recycled==null){
     row=new LinearLayout(host);row.setOrientation(LinearLayout.VERTICAL);
     row.setPadding(0,host.p.dp(10),0,host.p.dp(10));row.setMinimumHeight(host.p.dp(56));
     TextView preview=new TextView(host);
     preview.setTextSize(17);preview.setTextColor(Ui.colors(host).title);
     preview.setMaxLines(2);preview.setEllipsize(TextUtils.TruncateAt.END);
     preview.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
     row.addView(preview,-1,-2);
     TextView date=new TextView(host);
     date.setTextSize(13);date.setTextColor(Ui.colors(host).muted);
     row.addView(date,-1,-2);
    }else row=(LinearLayout)recycled;
    Lexicon.Entry item=getItem(position);
    ((TextView)row.getChildAt(0)).setText(item.body);
    TextView date=(TextView)row.getChildAt(1);
    date.setVisibility(item.created==0?View.GONE:View.VISIBLE);
    if(item.created!=0)date.setText(java.text.DateFormat.getDateTimeInstance().format(new Date(item.created)));
    return row;
   }
  });
  list.setOnItemClickListener((parent,row,position,id)->{
   Lexicon.Entry entry=entries.get(position);
   TextView text=new TextView(host);
   text.setText(entry.body);text.setTextColor(Ui.colors(host).title);text.setTextSize(21);
   text.setPadding(pad,pad,pad,pad);text.setTextIsSelectable(true);
   new AlertDialog.Builder(host).setTitle("Saved dictation").setView(Ui.scroll(text))
    .setNegativeButton("Close",null).setPositiveButton("Use in Dictate",(d,w)->host.useDraft(entry.body)).show();
  });
  LinearLayout actions=new Ui.Actions(host);
  view.addView(actions,-1,-2);
  clear=host.p.button(actions,"Clear history",false,this::confirmClear);
  load(false);
 }
 void reload(){if(!loading)load(false);}
 private void emptyState(){status.setText(store.tracking()?"Your next dictation will appear here.":"History is off");}
 private void confirmClear(){
  new AlertDialog.Builder(host).setTitle("Delete all history?")
   .setMessage("Delete all saved dictations from this phone?")
   .setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->load(true)).show();
 }
 private void load(boolean delete){
  loading=true;
  status.setTextColor(Ui.colors(host).muted);
  status.setText(delete?"Clearing…":"Loading history…");
  clear.setEnabled(false);
  store.io.execute(()->{
   try{
    List<Lexicon.Entry> rows=store.history(delete);
    host.runOnUiThread(()->{
     if(host.isDestroyed())return;
     loading=false;entries.clear();entries.addAll(rows);
     ((BaseAdapter)list.getAdapter()).notifyDataSetChanged();
     if(entries.isEmpty())emptyState();else status.setText("Newest first");
     clear.setText("Clear history");clear.setOnClickListener(v->confirmClear());
     clear.setEnabled(!entries.isEmpty());
    });
   }catch(SQLiteException e){host.runOnUiThread(()->{
    if(host.isDestroyed())return;
    loading=false;
    status.setTextColor(Ui.colors(host).error);
    status.setText("Could not load history");
    clear.setText("Retry");clear.setEnabled(true);clear.setOnClickListener(v->load(false));
   });}
  });
 }
}
