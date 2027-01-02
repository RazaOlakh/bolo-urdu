package app.bolo.urdumix;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

// Serves one verified cache file through a temporary, read-only URI grant.
public final class UpdateFile extends ContentProvider {
 private static final String NAME="Bolo-update.apk";
 static final String TYPE="application/vnd.android.package-archive";
 static File apk(Context context){return new File(context.getCacheDir(),NAME);}
 static Uri uri(Context context){
  return new Uri.Builder().scheme("content")
   .authority(context.getPackageName()+".update").appendPath(NAME).build();
 }
 private File requireApk(Uri uri){
  File file=apk(getContext());
  if(!uri(getContext()).equals(uri)||!file.isFile())throw new IllegalArgumentException("Invalid update URI");
  return file;
 }
 @Override public boolean onCreate(){return true;}
 @Override public String getType(Uri uri){requireApk(uri);return TYPE;}
 @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  if(!"r".equals(mode))throw new FileNotFoundException("Read only");
  return ParcelFileDescriptor.open(requireApk(uri),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 @Override public Cursor query(Uri uri,String[] columns,String selection,String[] args,String sort){
  File file=requireApk(uri);
  if(columns==null)columns=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
  MatrixCursor cursor=new MatrixCursor(columns);
  Object[] row=new Object[columns.length];
  for(int i=0;i<columns.length;i++){
   if(OpenableColumns.SIZE.equals(columns[i]))row[i]=file.length();
   else if(OpenableColumns.DISPLAY_NAME.equals(columns[i]))row[i]=NAME;
  }
  cursor.addRow(row);
  return cursor;
 }
 @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException();}
 @Override public int update(Uri uri,ContentValues values,String selection,String[] args){throw new UnsupportedOperationException();}
 @Override public int delete(Uri uri,String selection,String[] args){throw new UnsupportedOperationException();}
}
