package app.bolo.urdumix;

// Each recognizer instance may deliver separate segments or a cumulative final.
final class Dictation {
 private String saved,parts="",pending="";
 private boolean listening=true;
 private final String initial;
 Dictation(String existing){initial=saved=existing;}
 String spoken(){String all=current();return initial.isEmpty()?all:all.startsWith(initial+" ")?all.substring(initial.length()+1):"";}
 boolean active(){return listening;}
 void stop(){listening=false;}
 static String join(String a,String b){return a.isEmpty()?b:b.isEmpty()?a:a+" "+b;}
 static String merge(String a,String b){
  if(a.isEmpty()||b.isEmpty())return join(a,b);
  if(a.equals(b)||a.endsWith(" "+b))return a;
  if(b.startsWith(a+" "))return b;
  for(int i=0;i<a.length();i++){
   if(i>0&&a.charAt(i-1)!=' ')continue;
   String suffix=a.substring(i);
   if(b.startsWith(suffix+" "))return a.substring(0,i)+b;
  }
  return join(a,b);
 }
 void partial(String text){pending=text;}
 void segment(String text){
  parts=join(parts,text);
  if(pending.startsWith(text+" "))pending=pending.substring(text.length()+1);
  else pending="";
 }
 String current(){return join(saved,merge(parts,pending));}
 void finishPart(String result){
  String last=merge(parts,result);
  String tentative=merge(parts,pending);
  if(result.isEmpty()||tentative.startsWith(last+" "))last=tentative;
  saved=join(saved,last);parts="";pending="";
 }
}
