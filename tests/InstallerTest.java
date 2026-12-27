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
   System.out.println("13 checks passed");
 }
 static void check(String url, boolean redirect, boolean expected){
   if(Installer.trusted(URI.create(url),"FeedVault",redirect)!=expected)throw new AssertionError(url);
 }
}
