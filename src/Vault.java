package app.bolo.urdumix;
import android.content.SharedPreferences;
import android.security.keystore.*;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import static java.nio.charset.StandardCharsets.UTF_8;

final class Vault {
 static final String ALIAS="bolo.groq.v1";
 static KeyStore store()throws Exception{
  KeyStore s=KeyStore.getInstance("AndroidKeyStore");s.load(null);return s;
 }
 static void save(SharedPreferences prefs,String key)throws Exception{
  KeyStore s=store();
  if(!s.containsAlias(ALIAS)){
   KeyGenerator generator=KeyGenerator.getInstance("AES","AndroidKeyStore");
   generator.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
    .setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());
   generator.generateKey();
  }
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
  cipher.init(Cipher.ENCRYPT_MODE,s.getKey(ALIAS,null));
  String value=Base64.encodeToString(cipher.doFinal(key.getBytes(UTF_8)),Base64.NO_WRAP);
  prefs.edit().putString("sealed",value).putString("iv",Base64.encodeToString(cipher.getIV(),Base64.NO_WRAP)).apply();
 }
 static String read(SharedPreferences prefs)throws Exception{
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
  cipher.init(Cipher.DECRYPT_MODE,store().getKey(ALIAS,null),new GCMParameterSpec(128,Base64.decode(prefs.getString("iv",""),0)));
  return new String(cipher.doFinal(Base64.decode(prefs.getString("sealed",""),0)),UTF_8);
 }
 static void remove(SharedPreferences prefs)throws Exception{
  store().deleteEntry(ALIAS);
  prefs.edit().remove("sealed").remove("iv").remove("groq").apply();
 }
}
