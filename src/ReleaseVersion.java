package app.bolo.urdumix;

final class ReleaseVersion {
 static boolean valid(String version){return version.matches("[0-9]{1,6}(\\.[0-9]{1,6}){1,3}");}
 static boolean newer(String candidate,String current){
  if(!valid(candidate)||!valid(current))return false;
  String[] offered=candidate.split("\\."),installed=current.split("\\.");
  for(int i=0;i<Math.max(offered.length,installed.length);i++){
   int a=i<offered.length?Integer.parseInt(offered[i]):0;
   int b=i<installed.length?Integer.parseInt(installed[i]):0;
   if(a!=b)return a>b;
  }
  return false;
 }
 static String asset(String version){return "Bolo-Access-"+version+".apk";}
}
