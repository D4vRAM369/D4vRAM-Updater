package io.github.d4vram369.updateit;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Checks on Android's own JSON parser and views. Never requests installs or changes preferences. */
public final class DeviceChecks extends Instrumentation {
    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }

    private void expect(boolean pass, String label) {
        if (!pass) throw new AssertionError(label);
    }

    private boolean contains(View v, String label) {
        if (v instanceof TextView text && text.getText().toString().contains(label)) return true;
        if (v instanceof ViewGroup group) {
            for (int i=0; i<group.getChildCount(); i++)
                if (contains(group.getChildAt(i),label)) return true;
        }
        return false;
    }

    private void views(MainActivity a) {
        expect(a.apps.size()>=12,"catalog");
        String[] pages={"Todas","Copia de seguridad","Método de instalación","Ko-fi",
                "Historial de cambios","Automático","Phantom","Cola","1 de 5"};
        for (int i=0;i<pages.length;i++) {
            a.go(i);
            expect(contains(a.body,pages[i]),pages[i]);
        }
        a.go(0);
    }

    private void backups() throws Exception {
        Map<String,Object> fields=new LinkedHashMap<>();
        fields.put("schemaVersion",1);
        fields.put("interval",12);
        fields.put("method","auto");
        fields.put("wifi",true);
        String valid=new JSONObject(fields).toString();
        expect(fields.equals(Backup.read(bytes(valid),fields)),"backup round trip");
        String legacy=new JSONObject(fields).put("method",(Object)null).toString();
        expect(fields.equals(Backup.read(bytes(legacy),fields)),"missing method");
        expect(Boolean.FALSE.equals(Backup.read(bytes(new JSONObject(fields).put("notify:Nueva",false).toString()),fields)
                .get("notify:Nueva")),"unknown app in backup");
        String[] bad={new JSONObject(fields).put("notify:Nueva","x").toString(),valid.replace("auto","other"),valid.replace("true","1"),
            new JSONObject(fields).put("schemaVersion",2).toString(),
            new JSONObject(fields).put("interval",7).toString(),
            new JSONObject(fields).put("extra","value").toString(),
            valid.substring(0,valid.length()-1)+",\"wifi\":false}",valid+"{}","{",
            valid+new String(new char[65536]).replace('\0',' ')};
        for(String invalid:bad){
            try { Backup.read(bytes(invalid),fields); throw new AssertionError("invalid backup accepted"); }
            catch(IOException | IllegalStateException expected){ /* Input rejected before applying. */ }
        }
    }

    private ByteArrayInputStream bytes(String value) {
        return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
    }

    private void releases() throws Exception {
        JSONObject data=new JSONObject().put("tag_name","v1.0-beta").put("id",1)
                .put("published_at","2026-01-01T10:00:00Z");
        JSONArray assets=new JSONArray();
        data.put("assets",assets);
        String base="https://github.com/D4vRAM369/FeedVault/releases/download/v1.0-beta/";
        for(String file:new String[]{"arm.apk","x86.apk","universal.apk"}){
            assets.put(new JSONObject().put("name",file).put("browser_download_url",base+file));
            JSONObject item=Sync.normalize("FeedVault",data);
            expect(item.getBoolean("beta"),"beta suffix");
            String expected=assets.length()==2?"":base+file;
            expect(expected.equals(item.getString("url")),"variant "+file);
        }
        expect(Sync.normalize("PillMate",data).getString("url").isEmpty(),"wrong repository");
    }

    private void catalog() throws Exception {
        String sha=new String(new char[64]).replace('\0','A');
        java.util.List<JSONObject> apps=new java.util.ArrayList<>();
        Sync.add(apps,new JSONArray("[{'repo':'Uno','name':'Uno','packageName':'a.uno','sha256':'"+sha+"'}]"));
        Sync.add(apps,new JSONArray("[{'repo':'Uno','name':'Falsa','packageName':'a.otra','sha256':'"+sha+"'},"
            +"{'repo':'Otro','name':'Falsa','packageName':'a.uno','sha256':'"+sha+"'},"
            +"{'repo':'../x','name':'Mala','packageName':'a.mala','sha256':'"+sha+"'},"
            +"{'repo':'Corta','name':'Corta','packageName':'a.corta','sha256':'AA'},"
            +"{'repo':'Dos','name':'Dos','packageName':'a.dos','sha256':'"+sha+"'}]"));
        expect(apps.size()==2&&"Uno".equals(apps.get(0).optString("name"))
            &&"Dos".equals(apps.get(1).optString("name")),"catalog merge");
    }

    @Override public void onStart() {
        Bundle result=new Bundle();
        try {
            backups();
            releases();
            catalog();
            String secret=Publisher.encrypt("prueba");
            expect(!secret.contains("prueba")&&"prueba".equals(Publisher.decrypt(secret)),"key round trip");
            Intent open=new Intent(getTargetContext(),MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    .putExtra("repo","FeedVault");
            MainActivity a=(MainActivity)startActivitySync(open);
            // Capture assertion failures without crashing the main thread.
            Throwable[] problem=new Throwable[1];
            runOnMainSync(()->{
                try { views(a); } catch(Throwable failure){ problem[0]=failure; }
            });
            if(problem[0]!=null)throw problem[0];
            result.putString("stream","OK: backup, releases and nine pages");
            finish(Activity.RESULT_OK,result);
        } catch(Throwable failure){
            result.putString("stream","FAILED: "+failure);
            finish(Activity.RESULT_CANCELED,result);
        }
    }
}
