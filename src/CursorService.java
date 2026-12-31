package app.bolo.urdumix;
import android.accessibilityservice.*;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.EditorInfo;
import android.os.Build;
import static android.text.InputType.*;

public final class CursorService extends AccessibilityService {
 private static CursorService active;
 protected void onServiceConnected(){active=this;}
 public void onDestroy(){if(active==this)active=null;super.onDestroy();}
 public void onAccessibilityEvent(AccessibilityEvent event){}
 public void onInterrupt(){}
 static boolean enabled(){
  return active!=null && Build.VERSION.SDK_INT>=33 &&
    active.getSharedPreferences("words",0).getBoolean("cursorConsentV1",false);
 }
 static EditorInfo editor(){
  if(!enabled())return null;
  InputMethod im=active.getInputMethod();
  return im!=null&&im.getCurrentInputStarted()?im.getCurrentInputEditorInfo():null;
 }
 static boolean password(EditorInfo e){
  if(e==null)return false;
  int type=e.inputType&TYPE_MASK_CLASS, v=e.inputType&TYPE_MASK_VARIATION;
  return (type==TYPE_CLASS_TEXT&&(v==TYPE_TEXT_VARIATION_PASSWORD||
   v==TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||v==TYPE_TEXT_VARIATION_WEB_PASSWORD))
   ||(type==TYPE_CLASS_NUMBER&&v==TYPE_NUMBER_VARIATION_PASSWORD);
 }
 static boolean insert(EditorInfo target,String text){
  if(target==null||target!=editor()||password(target)||target.inputType==TYPE_NULL)return false;
  InputMethod.AccessibilityInputConnection connection=active.getInputMethod().getCurrentInputConnection();
  if(connection==null||target!=editor())return false;
  connection.commitText(text,1,null);
  return true;
 }
}
