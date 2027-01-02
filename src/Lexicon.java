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
  super(app,"dictionary.db",null,3);
  legacy=app.getSharedPreferences("words",0);
  io.execute(()->{
   try{read();}catch(SQLiteException ignored){ /* Retry on first use. */ }
  });
 }
 volatile boolean hasArchive;
 private void extra(SQLiteDatabase db){
  db.execSQL("CREATE TABLE archived (spoken TEXT PRIMARY KEY NOT NULL, written TEXT NOT NULL)");
  db.execSQL("CREATE TABLE history (id INTEGER PRIMARY KEY, body TEXT NOT NULL, created INTEGER NOT NULL DEFAULT 0)");
 }
 public void onOpen(SQLiteDatabase db){
  super.onOpen(db);
  if(!db.isReadOnly()&&legacy.contains("list"))legacy.edit().remove("list").apply();
 }
 // SQLiteOpenHelper wraps creation and the one-time import in a transaction.
 public void onCreate(SQLiteDatabase db){
  db.execSQL("CREATE TABLE words (spoken TEXT PRIMARY KEY NOT NULL, written TEXT NOT NULL)");
  extra(db);
  for(Map.Entry<String,String> entry:Mix.parse(legacy.getString("list","")).entrySet())
   db.insertOrThrow(OldDefaults.matches(entry.getKey(),entry.getValue())?"archived":"words",null,values(entry.getKey(),entry.getValue()));
 }
 public void onUpgrade(SQLiteDatabase db,int before,int after){
  if(after!=3||before<1||before>2)throw new SQLiteException("Unknown dictionary version");
  if(before==2){db.execSQL("ALTER TABLE history ADD COLUMN created INTEGER NOT NULL DEFAULT 0");return;}
  extra(db);
  ArrayList<String> moved=new ArrayList<>();
  try(Cursor c=db.query("words",new String[]{"spoken","written"},null,null,null,null,null)){
   while(c.moveToNext()){
    String key=c.getString(0),value=c.getString(1);
    if(OldDefaults.matches(key,value)){
     db.insertOrThrow("archived",null,values(key,value));
     moved.add(key);
    }
   }
  }
  for(String key:moved)db.delete("words","spoken=?",new String[]{key});
 }
 synchronized Map<String,String> resolveArchive(boolean restore){
  SQLiteDatabase db=getWritableDatabase();
  db.beginTransaction();
  try{
   if(restore)db.execSQL("INSERT OR IGNORE INTO words SELECT spoken,written FROM archived");
   db.execSQL("DELETE FROM archived");
   db.setTransactionSuccessful();
  }finally{db.endTransaction();}
  snapshot=null;
  return read();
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
  hasArchive=android.database.DatabaseUtils.queryNumEntries(getReadableDatabase(),"archived")>0;
  snapshot=rules.toString();
  return entries;
 }
 synchronized String rules(){
  if(snapshot==null){
   try{read();}catch(SQLiteException e){return "";}
  }
  return snapshot;
 }
 boolean tracking(){return legacy.getBoolean("keepHistory",false);}
 void remember(String text){
  if(text.isEmpty()||!tracking())return;
  io.execute(()->{
   if(!tracking())return;
   try{
    SQLiteDatabase db=getWritableDatabase();
    db.beginTransaction();
    try{
     ContentValues v=new ContentValues();v.put("body",text);v.put("created",System.currentTimeMillis());
     db.insertOrThrow("history",null,v);
     db.execSQL("DELETE FROM history WHERE id NOT IN (SELECT id FROM history ORDER BY id DESC LIMIT 50)");
     db.setTransactionSuccessful();
    }finally{db.endTransaction();}
   }catch(SQLiteException ignored){ /* Storage failure must never block typing. */ }
  });
 }
 static final class Entry {
  final String body;
  final long created;
  Entry(String body,long created){this.body=body;this.created=created;}
 }
 List<Entry> history(boolean clear){
  SQLiteDatabase db=getWritableDatabase();
  if(clear)db.execSQL("DELETE FROM history");
  List<Entry> rows=new ArrayList<>();
  try(Cursor c=db.rawQuery("SELECT body,created FROM history ORDER BY id DESC",null)){
   while(c.moveToNext())rows.add(new Entry(c.getString(0),c.getLong(1)));
  }
  return rows;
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
