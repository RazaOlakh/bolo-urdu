#include <jni.h>
#include <android/asset_manager_jni.h>
#include <string.h>
#include "tinyasr.h"

JNIEXPORT jboolean JNICALL Java_app_bolo_urdumix_Tiny_run(
 JNIEnv *env, jobject self, jobject assets, jshortArray pcm, jint size, jobject job) {
 if (size <= 0 || size > (*env)->GetArrayLength(env, pcm)) return JNI_FALSE;
 jmethodID append = (*env)->GetMethodID(env, (*env)->GetObjectClass(env, self), "append", "([B)V");
 if (!append) return JNI_FALSE;
 jfieldID cancel = (*env)->GetFieldID(env, (*env)->GetObjectClass(env, job), "cancel", "Z");
 if (!cancel) return JNI_FALSE;
 AAssetManager *am = AAssetManager_fromJava(env, assets);
 if (!am) return JNI_FALSE;
 AAsset *asr = AAssetManager_open(am, "hi-mr-ur.tzf", AASSET_MODE_BUFFER);
 AAsset *vad = AAssetManager_open(am, "silero_vad.onnx", AASSET_MODE_BUFFER);
 tinyasr_models *model = NULL;
 if (asr && vad && AAsset_getBuffer(asr) && AAsset_getBuffer(vad))
  model = tinyasr_load(AAsset_getBuffer(asr), AAsset_getLength(asr),
                       AAsset_getBuffer(vad), AAsset_getLength(vad), NULL, 0);
 if (asr) AAsset_close(asr);
 if (vad) AAsset_close(vad);
 if (!model) return JNI_FALSE;
 tinyasr_set_threads(model, 4);
 tinyasr_file *file = tinyasr_file_new(model, "ur", 0, NULL, 0);
 jboolean ok = JNI_FALSE;
 if (!file) goto done;
 jshort samples[4096];
 float floats[4096];
 for (int pos = 0; ; ) {
  if ((*env)->GetBooleanField(env, job, cancel)) goto done;
  int n = size - pos;
  if (n > 4096) n = 4096;
  if (n) {
   (*env)->GetShortArrayRegion(env, pcm, pos, n, samples);
   if ((*env)->ExceptionCheck(env)) goto done;
   for (int i = 0; i < n; i++) floats[i] = samples[i] / 32768.f;
   tinyasr_file_push(file, floats, n);
   pos += n;
  } else tinyasr_file_finish(file);
  const char *json;
  while ((json = tinyasr_file_next(file))) {
   jsize len = (jsize)strlen(json);
   jbyteArray bytes = (*env)->NewByteArray(env, len);
   if (!bytes) goto done;
   (*env)->SetByteArrayRegion(env, bytes, 0, len, (const jbyte *)json);
   (*env)->CallVoidMethod(env, self, append, bytes);
   (*env)->DeleteLocalRef(env, bytes);
   if ((*env)->ExceptionCheck(env)) goto done;
  }
  if (!n) break;
 }
 ok = JNI_TRUE;
done:
 tinyasr_file_free(file);
 tinyasr_free(model);
 return ok;
}
