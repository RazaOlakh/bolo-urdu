package app.bolo.urdumix;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;
import java.util.concurrent.*;

final class Lexicon extends SQLiteOpenHelper {
 private static Lexicon instance;
 static synchronized Lexicon get(Context c){
  if(instance==null)instance=new Lexicon(c.getApplicationContext());
  return instance;
 }
 final ExecutorService io=Executors.newSingleThreadExecutor();
 private final SharedPreferences legacy;
 private volatile String snapshot;
 private Lexicon(Context app){
  super(app,"dictionary.db",null,1);
  legacy=app.getSharedPreferences("words",0);
  io.execute(()->{
   try{read();}catch(SQLiteException ignored){ /* Retry on first use. */ }
  });
 }
 private String original(){return legacy.getString("list",Mix.DEFAULTS);}
 // SQLiteOpenHelper wraps creation and the one-time import in a transaction.
 public void onCreate(SQLiteDatabase db){
  db.execSQL("CREATE TABLE words (spoken TEXT PRIMARY KEY NOT NULL, written TEXT NOT NULL)");
  for(Map.Entry<String,String> entry:Mix.parse(original()).entrySet())
   db.insertOrThrow("words",null,values(entry.getKey(),entry.getValue()));
 }
 public void onUpgrade(SQLiteDatabase db,int before,int after){
  throw new SQLiteException("Unknown dictionary version");
 }
 private ContentValues values(String from,String to){
  ContentValues v=new ContentValues();
  v.put("spoken",from);v.put("written",to);return v;
 }
 synchronized Map<String,String> read(){
  Map<String,String> entries=new LinkedHashMap<>();
  StringJoiner rules=new StringJoiner("\n");
  try(Cursor c=getReadableDatabase().rawQuery("SELECT spoken,written FROM words ORDER BY rowid DESC",null)){
   while(c.moveToNext()){
    String key=c.getString(0), value=c.getString(1);
    entries.put(key,value);rules.add(key+"="+value);
   }
  }
  snapshot=rules.toString();
  return entries;
 }
 String rules(){
  if(snapshot==null){
   try{read();}catch(SQLiteException e){return original();}
  }
  return snapshot;
 }
 synchronized Map<String,String> change(String old,String from,String to){
  SQLiteDatabase db=getWritableDatabase();
  if(old==null)db.insertOrThrow("words",null,values(from,to));
  else{
   String[] args={old};
   int n=from==null?db.delete("words","spoken=?",args):
     db.update("words",values(from,to),"spoken=?",args);
   if(n!=1)throw new SQLiteException("Missing entry");
  }
  snapshot=null;
  return read();
 }
}
