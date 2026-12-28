package io.github.d4vram369.updateit;
import java.net.URI;
public class InstallerTest {
 public static void main(String[] args) {
   String base="https://github.com/D4vRAM369/FeedVault/releases/download/v2.0.4/";
   check(base+"a.apk",false,true);
   check(base+"a.apk?raw=1",false,true);
   check(base+"a.apk.zip",false,false);
   check(base+"../a.apk",false,false);
   check(base+"%2e%2e/a.apk",false,false);
   check(base.replace("FeedVault","SomeRepo")+"a.apk",false,false);
   check(base.replace("https:","http:")+"a.apk",false,false);
   check(base.replace("github.com","github.com.evil.example")+"a.apk",false,false);
   check(base.replace("github.com","evil.example@github.com")+"a.apk",false,false);
   check(base.replace("github.com","github.com:123")+"a.apk",false,false);
   check("https://release-assets.githubusercontent.com/path?download=1",true,true);
   check("https://release-assets.githubusercontent.com/path?download=1",false,false);
   check("https://other.example/path?download=1",true,false);
   // Orden de argumentos: preferencia, nativo, Files, gestor del sistema.
   route("native","auto",true,true,true);
   route("files","auto",false,true,true);
   route("system","auto",false,false,true);
   route("","auto",false,false,false);
   route("files","files",true,true,true);
   route("","files",true,false,true);
   route("system","system",true,true,true);
   String steps=Installer.steps("files","PillMate-20 (1).apk");
   for(String part:new String[]{"1.","Almacenamiento interno","Download","D4vRAM-Updater","PillMate-20 (1).apk","Instalar"})
     if(!steps.contains(part))throw new AssertionError("falta en los pasos: "+part);
   if(Installer.steps("system","a.apk").contains("Almacenamiento interno"))throw new AssertionError("pasos de Files en otro gestor");
   System.out.println("22 checks passed");
 }
 static void route(String expected,String preference,boolean nativeOk,boolean files,boolean system){
   String actual=Installer.route(preference,nativeOk,files,system);
   if(!actual.equals(expected))throw new AssertionError(preference+": "+actual+" en vez de "+expected);
 }
 static void check(String url, boolean redirect, boolean expected){
   if(Installer.trusted(URI.create(url),"FeedVault",redirect)!=expected)throw new AssertionError(url);
 }
}
