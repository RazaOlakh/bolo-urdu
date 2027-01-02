package app.bolo.urdumix;

import android.app.AlertDialog;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.widget.Toast;
import java.io.*;
import java.lang.ref.WeakReference;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

final class AppUpdate {
 private static final String ROOT="https://github.com/RazaOlakh/bolo-urdu";
 private static final String API="https://api.github.com/repos/RazaOlakh/bolo-urdu/releases/latest";
 private static final long MAX_BYTES=35_000_000;
 private static final ExecutorService worker=Executors.newSingleThreadExecutor();
 private static final Handler ui=new Handler(Looper.getMainLooper());
 private static WeakReference<Main> screen=new WeakReference<>(null);
 private static Release available;
 private static boolean busy,ready;
 private static long checked;
 private static String label="Check for updates";
 private static final class Release {
  final String version,url,digest;
  final long length;
  Release(String version,String url,String digest,long length){
   this.version=version;this.url=url;this.digest=digest;this.length=length;
  }
 }
 static boolean supported(Context context){return "app.bolo.urdumix.access".equals(context.getPackageName());}
 static void show(Main main){
  screen=new WeakReference<>(main);
  render();
  if(!busy&&available==null&&(checked==0||Panel.now()-checked>900_000))check(main.getApplicationContext());
 }
 private static void render(){
  Main main=screen.get();
  if(main!=null&&!main.isDestroyed())main.renderUpdate(label,!busy);
 }
 private static void state(String name,boolean running){
  label=name;busy=running;render();
 }
 static void action(Main main){
  if(busy)return;
  if(ready){install(main);return;}
  if(available==null){check(main.getApplicationContext());return;}
  Release release=available;
  new AlertDialog.Builder(main).setTitle("Download Bolo "+release.version+"?")
   .setMessage(ModelPack.mb(release.length)+" from GitHub. Android will ask you to confirm installation.")
   .setNegativeButton("Cancel",null).setPositiveButton("Download",(d,w)->download(main.getApplicationContext(),release)).show();
 }
 private static void check(Context context){
  if(busy)return;
  checked=Panel.now();state("Checking for updates…",true);
  worker.execute(()->{
   try{
    PackageInfo installed=installed(context);
    Release release=find(installed.versionName);
    File cached=UpdateFile.apk(context);
    boolean saved=false;
    if(release!=null&&cached.isFile()){
     try{
      saved=cached.length()==release.length&&digest(cached).equals(release.digest);
      if(saved)verify(context,cached,release);
     }catch(Exception e){saved=false;}
    }
    boolean cachedUpdate=saved;
    ui.post(()->{
     available=release;ready=cachedUpdate;
     state(release==null?"Up to date · Check again":(ready?"Install Bolo ":"Download Bolo ")+release.version,false);
    });
   }catch(Exception e){ui.post(()->state("Update check failed · Retry",false));}
  });
 }
 private static Release find(String installed)throws Exception{
  HttpsURLConnection http=connect(new URL(API),false);
  try(InputStream input=http.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){
   transfer(input,data,2_000_000,null);
   JSONObject json=new JSONObject(data.toString(StandardCharsets.UTF_8.name()));
   String tag=json.getString("tag_name");
   if(json.optBoolean("draft")||json.optBoolean("prerelease")||!tag.startsWith("v"))return null;
   String version=tag.substring(1);
   if(!ReleaseVersion.newer(version,installed))return null;
   String filename=ReleaseVersion.asset(version);
   String url=ROOT+"/releases/download/"+tag+"/"+filename;
   JSONArray assets=json.getJSONArray("assets");
   for(int i=0;i<assets.length();i++){
    JSONObject asset=assets.getJSONObject(i);
    if(!filename.equals(asset.optString("name")))continue;
    long size=asset.optLong("size");
    String digest=asset.optString("digest");
    if(!"uploaded".equals(asset.optString("state"))||!url.equals(asset.optString("browser_download_url"))||
      size<=0||size>MAX_BYTES||!digest.matches("sha256:[0-9a-f]{64}"))throw new IOException("Invalid APK metadata");
    return new Release(version,url,digest.substring(7),size);
   }
   throw new IOException("Release APK missing");
  }finally{http.disconnect();}
 }
 private static void download(Context context,Release release){
  if(busy)return;
  state("Downloading Bolo…",true);
  worker.execute(()->{
   File staged=null;
   try{
    staged=File.createTempFile("update-",".apk",context.getCacheDir());
    HttpsURLConnection http=connect(new URL(release.url),true);
    long received;
    try(InputStream input=http.getInputStream();OutputStream output=new FileOutputStream(staged)){
     received=transfer(input,output,release.length,
      percent->ui.post(()->state("Downloading Bolo · "+percent+"%",true)));
    }finally{http.disconnect();}
    ui.post(()->state("Verifying update…",true));
    if(received!=release.length||!digest(staged).equals(release.digest))throw new IOException("APK integrity check failed");
    verify(context,staged,release);
    android.system.Os.rename(staged.getAbsolutePath(),UpdateFile.apk(context).getAbsolutePath());
    ui.post(()->{ready=true;state("Install Bolo "+release.version,false);});
   }catch(Exception e){ui.post(()->state("Download failed · Retry",false));}
   finally{if(staged!=null)staged.delete();}
  });
 }
 private static HttpsURLConnection connect(URL url,boolean asset)throws IOException{
  for(int hop=0;hop<5;hop++){
   String host=url.getHost();
   boolean allowed=asset?("github.com".equals(host)||"release-assets.githubusercontent.com".equals(host)||"objects.githubusercontent.com".equals(host)):
    host.equals("api.github.com");
   if(!allowed||!"https".equals(url.getProtocol())||url.getUserInfo()!=null||
      (url.getPort()!=-1&&url.getPort()!=443))throw new IOException("Unexpected update host");
   HttpsURLConnection http=(HttpsURLConnection)url.openConnection();
   http.setConnectTimeout(12000);http.setReadTimeout(25000);
   http.setInstanceFollowRedirects(false);
   if(!asset)http.setRequestProperty("Accept","application/vnd.github+json");
   try{
    int status=http.getResponseCode();
    if(status==200)return http;
    String next=http.getHeaderField("Location");
    if(status<300||status>=400||next==null)throw new IOException("Update unavailable");
    url=new URL(url,next);
   }catch(IOException e){http.disconnect();throw e;}
   http.disconnect();
  }
  throw new IOException("Too many redirects");
 }
 private static long transfer(InputStream input,OutputStream output,long limit,
                              java.util.function.IntConsumer progress)throws IOException{
  long count=0;int last=-1,read;
  byte[] buffer=new byte[65536];
  while((read=input.read(buffer))!=-1){
   count+=read;
   if(count>limit)throw new IOException("Update too large");
   output.write(buffer,0,read);
   int percent=(int)(count*100/limit);
   if(progress!=null&&percent!=last&&percent%5==0){progress.accept(percent);last=percent;}
  }
  return count;
 }
 private static String digest(File file)throws Exception{
  MessageDigest hash=MessageDigest.getInstance("SHA-256");
  try(InputStream input=new FileInputStream(file)){
   byte[] buffer=new byte[65536];int n;
   while((n=input.read(buffer))!=-1)hash.update(buffer,0,n);
  }
  StringBuilder hex=new StringBuilder(64);
  for(byte value:hash.digest())hex.append(String.format(Locale.ROOT,"%02x",value&255));
  return hex.toString();
 }
 private static PackageInfo installed(Context context)throws PackageManager.NameNotFoundException{
  return context.getPackageManager().getPackageInfo(context.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES);
 }
 private static void verify(Context context,File file,Release release)throws Exception{
  PackageInfo original=installed(context);
  PackageInfo update=context.getPackageManager().getPackageArchiveInfo(
    file.getAbsolutePath(),PackageManager.GET_SIGNING_CERTIFICATES);
  if(update==null||update.signingInfo==null||original.signingInfo==null||
    !original.packageName.equals(update.packageName)||!release.version.equals(update.versionName)||
    update.getLongVersionCode()<=original.getLongVersionCode()||
    !Arrays.equals(original.signingInfo.getApkContentsSigners(),update.signingInfo.getApkContentsSigners()))
   throw new SecurityException("Update package or signing certificate does not match");
 }
 private static void install(Main main){
  File file=UpdateFile.apk(main);
  if(!file.isFile()){
   ready=false;state("Download Bolo "+available.version,false);return;
  }
  android.net.Uri uri=UpdateFile.uri(main);
  Intent install=new Intent(Intent.ACTION_VIEW).setDataAndType(uri,UpdateFile.TYPE)
    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
  install.setClipData(ClipData.newRawUri("Bolo update",uri));
  try{main.startActivity(install);}
  catch(ActivityNotFoundException|SecurityException e){message("Android could not open the installer");}
 }
 private static void message(String value){
  Main main=screen.get();
  if(main!=null&&!main.isDestroyed())Toast.makeText(main,value,Toast.LENGTH_SHORT).show();
 }
}
