package app.bolo.urdumix;

import android.app.*;
import android.database.sqlite.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class DictionaryView {
 private final Main host;
 private final Panel p;
 private final Lexicon store;
 private final EditText search;
 private final TextView count;
 private final Button add,archive;
 private final ListView list;
 private final AlertDialog dialog;
 private Map<String,String> entries=Collections.emptyMap();
 private final ArrayList<String> keys=new ArrayList<>();
 private boolean saving;

 DictionaryView(Main activity){
  host=activity;p=host.p;store=Lexicon.get(host);
  LinearLayout body=column();
  search=field(body,"Search · لفظ تلاش کریں","");
  archive=new Button(host);Ui.style(archive,false);archive.setText("Previous words · پرانے الفاظ");
  archive.setVisibility(View.GONE);body.addView(archive,-1,-2);
  archive.setOnClickListener(v->new AlertDialog.Builder(host).setTitle("Previous words")
   .setMessage("These entries matched the old built-in list on this phone. Restore missing words without replacing edits, or permanently delete the archived list.\n\nپرانی فہرست واپس لائیں یا حذف کریں۔ موجودہ الفاظ محفوظ رہیں گے۔")
   .setNegativeButton("Cancel",null).setNeutralButton("Delete archive",(d,w)->resolve(false))
   .setPositiveButton("Restore",(d,w)->resolve(true)).show());
  count=label(body,"Loading…");Ui.live(count);
  list=new ListView(host);
  list.setDividerHeight(p.dp(5));list.setDrawSelectorOnTop(true);
  body.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  list.setAdapter(new BaseAdapter(){
   public int getCount(){return keys.size();}
   public String getItem(int i){return keys.get(i);}
   public long getItemId(int i){return i;}
   public View getView(int i,View recycled,ViewGroup parent){
    LinearLayout row=(LinearLayout)recycled;
    if(row==null){
     row=column();row.setMinimumHeight(p.dp(56));
     row.setBackground(Panel.bg(Ui.TONAL,p.dp(14)));
     row.setScreenReaderFocusable(true);
     label(row,"").setTextSize(17);
     TextView result=label(row,"");
     result.setTextSize(18);result.setTextColor(0xff83ecd6);
    }
    String key=getItem(i);
    ((TextView)row.getChildAt(0)).setText(key);
    ((TextView)row.getChildAt(1)).setText(entries.get(key).isEmpty()?"(Remove word)":entries.get(key));
    row.setContentDescription("Edit "+key+" · "+((TextView)row.getChildAt(1)).getText());
    return row;
   }
  });
  list.setOnItemClickListener((v,row,i,id)->edit(keys.get(i)));
  search.addTextChangedListener(new TextWatcher(){
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable s){filter();}
  });
  dialog=new AlertDialog.Builder(host).setTitle("Dictionary · اپنی لغت")
   .setView(body).setNegativeButton("Close",null).setPositiveButton("+ Add word",null).create();
  dialog.show();
  Window window=dialog.getWindow();
  Ui.fitDialog(dialog,host);
  window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
  add=dialog.getButton(-1);add.setEnabled(false);
  load();
 }
 private void load(){
  search.setEnabled(false);add.setEnabled(false);count.setTextColor(Ui.MUTED);
  count.setText("Loading dictionary…");
  store.io.execute(()->{
   try{
    Map<String,String> data=store.read();
    host.runOnUiThread(()->{if(active()){entries=data;filter();search.setEnabled(true);add.setText("+ Add word");add.setOnClickListener(v->edit(null));add.setEnabled(true);}});
   }catch(SQLiteException e){host.runOnUiThread(()->{if(active()){
     count.setTextColor(Ui.ERROR);count.setText("Could not open dictionary. Check storage.");
     add.setText("Retry");add.setOnClickListener(v->load());add.setEnabled(true);
    }});}
  });
 }
 private void resolve(boolean restore){
  if(saving)return;
  saving=true;
  store.io.execute(()->{
   try{
    Map<String,String> data=store.resolveArchive(restore);
    host.runOnUiThread(()->{saving=false;if(active()){entries=data;search.setText("");filter();}});
   }catch(SQLiteException e){host.runOnUiThread(()->{saving=false;if(active())count.setText("Could not update. Retry.");});}
  });
 }
 private boolean active(){return dialog.isShowing()&&!host.isFinishing()&&!host.isDestroyed();}
 private LinearLayout column(){
  LinearLayout view=new LinearLayout(host);view.setOrientation(1);
  view.setPadding(p.dp(16),p.dp(8),p.dp(16),p.dp(8));return view;
 }
 private TextView label(LinearLayout view,String text){
  TextView v=new TextView(host);v.setText(text);v.setTextColor(0xffd5caff);
  v.setPadding(0,p.dp(2),0,p.dp(4));view.addView(v,-1,-2);return v;
 }
 private EditText field(LinearLayout view,String hint,String value){
  EditText input=new EditText(host);input.setSingleLine(true);input.setHint(hint);
  input.setText(value);input.setMinHeight(p.dp(48));input.setSaveEnabled(false);
  view.addView(input,-1,-2);return input;
 }
 private void filter(){
  count.setTextColor(Ui.MUTED);
  String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
  keys.clear();
  for(Map.Entry<String,String> e:entries.entrySet())
   if(e.getKey().toLowerCase(Locale.ROOT).contains(q)||e.getValue().toLowerCase(Locale.ROOT).contains(q))keys.add(e.getKey());
  archive.setVisibility(store.hasArchive?View.VISIBLE:View.GONE);
  count.setText(entries.isEmpty()?"Tap + Add word to start · نیا لفظ شامل کریں":keys.isEmpty()?"No matches · Try another spelling":keys.size()+" / "+entries.size()+"   ·   تبدیلی کے لیے لفظ دبائیں");
  ((BaseAdapter)list.getAdapter()).notifyDataSetChanged();
 }
 private void edit(String old){
  if(saving)return;
  LinearLayout body=column();
  TextView original=label(body,"What Bolo heard · جو لکھا گیا");
  EditText from=field(body,"Original",old==null?search.getText().toString().trim():old);
  Ui.bind(original,from);
  TextView replacement=label(body,"Preferred spelling · درست لفظ");
  EditText to=field(body,"Replacement",old==null?"":entries.get(old));
  Ui.bind(replacement,to);
  TextView message=label(body,"");Ui.live(message);
  AlertDialog.Builder b=new AlertDialog.Builder(host).setTitle(old==null?"Add word · نیا لفظ":"Edit word · تبدیلی")
   .setView(Ui.scroll(body)).setNegativeButton("Cancel",null).setPositiveButton("Save",null);
  if(old!=null)b.setNeutralButton("Delete",null);
  AlertDialog editor=b.show();
  if(old!=null)editor.getButton(-3).setOnClickListener(v->
   new AlertDialog.Builder(host).setTitle("Delete this word?").setMessage(old)
    .setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->save(editor,message,old,null,null)).show());
  editor.getButton(-1).setOnClickListener(v->{
   String key=from.getText().toString().trim(),value=to.getText().toString().trim();
   if(key.isEmpty()||key.contains("=")||key.contains("\n")||key.contains("\r")){
    from.setError("ایک لفظ یا فقرہ لکھیں، = کے بغیر");return;
   }
   if(value.isEmpty()||value.contains("\n")||value.contains("\r")){
    to.setError("درست لفظ یا فقرہ لکھیں");return;
   }
   if(!key.equals(old)&&entries.containsKey(key)){from.setError("یہ لفظ پہلے سے موجود ہے");return;}
   save(editor,message,old,key,value);
  });
 }
 private void save(AlertDialog editor,TextView message,String old,String key,String value){
  if(saving)return;
  saving=true;editor.setCancelable(false);
  for(int id:new int[]{-1,-2,-3})if(editor.getButton(id)!=null)editor.getButton(id).setEnabled(false);
  message.setTextColor(Ui.MUTED);message.setText("Saving…");
  store.io.execute(()->{
   try{
    Map<String,String> data=store.change(old,key,value);
    host.runOnUiThread(()->{
     saving=false;
     if(!active())return;
     entries=data;editor.dismiss();search.setText("");filter();
     if(key!=null)list.setSelection(Math.max(0,keys.indexOf(key)));
     Toast.makeText(host,key==null?"لفظ حذف ہو گیا":"لفظ محفوظ ہو گیا",0).show();
    });
   }catch(SQLiteException e){
    host.runOnUiThread(()->{
     saving=false;
     if(!active())return;
     editor.setCancelable(true);
     for(int id:new int[]{-1,-2,-3})if(editor.getButton(id)!=null)editor.getButton(id).setEnabled(true);
     message.setTextColor(Ui.ERROR);message.setText("Could not save. Check storage and retry.");
    });
   }
  });
 }
}
