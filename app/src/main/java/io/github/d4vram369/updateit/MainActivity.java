package io.github.d4vram369.updateit;

import android.net.Uri;
import android.Manifest;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.os.*;
import android.text.format.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Screen {
    final List<JSONObject> apps = new ArrayList<>();
    private final String[] tabs = {"Apps","Backup","Ajustes","About Dev"};
    private final int[] icons = {R.drawable.ic_apps,R.drawable.ic_backup,R.drawable.ic_gear,R.drawable.ic_dev};
    private final String[] methods = {"auto","files","system"};
    private final String[] names = {"Automático","Files de Google","Gestor de archivos del sistema"};
    private int page, filter, step;
    private JSONObject selected;
    private String query = "";
    private ScrollView scroll;
    private boolean syncing, downloading;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("prefs",MODE_PRIVATE);
        apps.addAll(Sync.catalog(this));
        if(state!=null){
            filter=state.getInt("filter");
            query=state.getString("query","");
            select(state.getString("repo"));
            page=state.getInt("page");
            step=state.getInt("step");
        } else {
            select(getIntent().getStringExtra("repo"));
            // Un aviso abre su ficha. La presentación espera a la siguiente apertura.
            if(page==0 && !prefs.getBoolean("welcomed:2",false))page=8;
        }
        Sync.schedule(this);
        check(false);
    }

    private void select(String repo){
        for(JSONObject app:apps) if(app.optString("repo").equals(repo)){
            selected=app;
            page=4;
            break;
        }
    }

    @Override protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        select(intent.getStringExtra("repo"));
        refreshPage();
    }
    @Override protected void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);
        state.putInt("page",page);
        state.putInt("step",step);
        state.putInt("filter",filter);
        state.putString("query",query);
        if(selected!=null) state.putString("repo",selected.optString("repo"));
    }
    // Android termina de instalar después de cerrar su confirmación, cuando onResume ya ha pasado.
    private final BroadcastReceiver packages=new BroadcastReceiver(){
        @Override public void onReceive(Context context,Intent intent){
            Uri changed=intent.getData();
            if(changed==null)return;
            for(JSONObject app:apps)
                if(app.optString("packageName").equals(changed.getSchemeSpecificPart())){ refreshPage(); return; }
        }
    };
    @Override protected void onStart(){
        super.onStart();
        IntentFilter changes=new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        changes.addAction(Intent.ACTION_PACKAGE_REMOVED);
        changes.addDataScheme("package");
        registerReceiver(packages,changes);
    }
    @Override protected void onStop(){
        unregisterReceiver(packages);
        super.onStop();
    }
    @Override protected void onResume(){
        super.onResume();
        refreshPage();
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        Backup.result(this,request,result,data);
    }
    void welcome(int next){
        step=next;
        if(step>=0 && step<Welcome.STEPS){ go(8); return; }
        step=0;
        prefs.edit().putBoolean("welcomed:2",true).apply();
        go(0);
    }
    @Override public void onBackPressed(){
        if(page==8){ welcome(step-1); return; }
        if(page==0){
            if(!query.isEmpty() || filter!=0){ query="";filter=0;go(0); }
            else super.onBackPressed();
        } else go(page==5 ? 2 : page==6 ? 3 : 0);
    }
    void go(int target){
        page=target;
        scroll=null;
        refreshPage();
    }
    private void check(boolean force){
        if(syncing)return;
        // El autor necesita comprobar lo que acaba de publicar.
        if(force && !Publisher.enabled(this)){
            if(getSystemService(android.net.ConnectivityManager.class).getActiveNetwork()==null){ toast("Sin conexión a Internet."); return; }
            String log=prefs.getString("checks","");
            long now=System.currentTimeMillis();
            if(Quota.left(log,now)==0){
                toast("Has llegado a las "+Quota.MAX+" comprobaciones diarias. Podrás repetir a las "
                    +DateFormat.format("HH:mm",Quota.next(log))+".");
                return;
            }
            prefs.edit().putString("checks",Quota.use(log,now)).apply();
        }
        syncing=true;
        if(force)refreshPage();
        Sync.refresh(this,force,()->{
            syncing=false;
            apps.clear();
            apps.addAll(Sync.catalog(this));
            refreshPage();
        });
    }

    private ImageView icon(Item item,int size){
        ImageView view=image(item.icon,size,0);
        if(!item.app.has("icon")){
            android.graphics.Bitmap own=android.graphics.BitmapFactory.decodeFile(Sync.icon(this,item.repo).getPath());
            if(own!=null)view.setImageBitmap(own);
        }
        return view;
    }

    void alerts(boolean wanted){
        prefs.edit().putBoolean("bell",wanted).putBoolean("asked",true).apply();
        if(wanted)requestAlerts();
        welcome(step+1);
    }

    void refreshPage(){
        if(isFinishing() || isDestroyed())return;
        int offset=scroll==null ? 0 : scroll.getScrollY();
        palette();
        LinearLayout root=box(false);
        root.setBackgroundColor(bg);
        LinearLayout bar=box(true);
        pad(bar,14,9);
        if(page==0){
            ImageView avatar=image(R.drawable.avatar,36,0);
            avatar.setContentDescription("About Dev");
            click(avatar,()->go(3));
            bar.addView(avatar);
        } else bar.addView(tool(R.drawable.ic_back,"Volver",this::onBackPressed));
        String[] titles={"Mis apps","Backup","Ajustes","About Dev","Detalle","Instalación","Guía de donación","Actualizaciones","Cómo funciona"};
        TextView title=text(titles[page],21,ink,true);
        title.setAccessibilityHeading(true);
        pad(title,10,4);
        stretch(bar,title);
        if(page==0){
            bar.addView(tool(R.drawable.ic_search,"Buscar",this::search));
            bar.addView(tool(R.drawable.ic_sync,"Comprobar",()->check(true)));
        }
        root.addView(bar);
        if(syncing){
            ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
            progress.setIndeterminate(true);
            root.addView(progress,-1,dp(4));
        }
        scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        body=box(false);
        body.setPadding(dp(16),dp(6),dp(16),dp(24));
        scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        switch(page){
            case 0 -> home(false);
            case 1 -> Backup.show(this);
            case 2 -> settings();
            case 3 -> About.show(this);
            case 4 -> detail();
            case 5 -> methodPicker();
            case 6 -> About.guide(this);
            case 7 -> home(true);
            case 8 -> Welcome.show(this,step);
        }
        LinearLayout nav=box(true);
        pad(nav,0,9);
        nav.setBackgroundColor(panel);
        int active=page==5?2:page==6?3:page>=4?0:page;
        for(int i=0;i<tabs.length;i++){
            int tab=i, color=active==i?lavender:muted;
            LinearLayout b=box(false);
            b.setGravity(Gravity.CENTER);
            ImageView icon=image(icons[i],40,color);
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(54),dp(34)));
            pad(icon,6,6);
            if(i==active)icon.setBackground(shape(soft,20));
            b.addView(icon);
            b.addView(text(tabs[i],12,color,true),-2,-2);
            b.setSelected(i==active);
            click(b,()->go(tab));
            stretch(nav,b);
        }
        root.addView(nav);
        setContentView(root);
        ScrollView current=scroll;
        current.post(()->current.scrollTo(0,offset));
    }

    private void search(){
        EditText value=new EditText(this);
        value.setSingleLine();
        value.setText(query);
        value.setHint("Nombre de la app");
        new AlertDialog.Builder(this).setTitle("Buscar aplicaciones").setView(value)
            .setPositiveButton("Buscar",(d,w)->{query=value.getText().toString().trim();filter=0;go(0);})
            .setNeutralButton("Limpiar",(d,w)->{query="";go(0);}).show();
    }

    private final class Item {
        final JSONObject app, latest;
        final String repo, name, local, tag, error, labels;
        final JSONArray history;
        final int icon;
        final boolean pending, ready, missing;
        final Integer comparison;
        Item(JSONObject info){
            app=info;
            repo=app.optString("repo");
            name=app.optString("name");
            icon=switch(app.optString("icon")){
                case "feedvault" -> R.drawable.feedvault;
                case "pillmate" -> R.drawable.pillmate;
                case "ahorrapp" -> R.drawable.ahorrapp;
                case "threadsvault" -> R.drawable.threadsvault;
                case "taptranslate" -> R.drawable.taptranslate;
                case "psychologger" -> R.drawable.psychologger;
                case "allowanceprivacy" -> R.drawable.allowanceprivacy;
                case "fumitracking" -> R.drawable.fumitracking;
                case "bloqueo400" -> R.drawable.bloqueo400;
                case "whatsmicfix_lsposed" -> R.drawable.whatsmicfix_lsposed;
                case "sendwithmirlo_for_x_twitter" -> R.drawable.sendwithmirlo_for_x_twitter;
                case "sinapsis" -> R.drawable.sinapsis;
                default -> R.drawable.updateit;
            };
            history=Sync.releases(MainActivity.this,repo);
            latest=history.optJSONObject(0);
            tag=latest==null?"":latest.optString("tag");
            error=Sync.status(MainActivity.this,repo);
            labels=Sync.labels(MainActivity.this,repo);
            String version=null;
            try {
                PackageInfo installed=getPackageManager().getPackageInfo(app.optString("packageName"),0);
                version=installed.versionName==null?"?":installed.versionName;
            } catch(PackageManager.NameNotFoundException absent){ /* App pendiente de instalar. */ }
            local=version;
            missing=local==null;
            comparison=missing?null:Versions.compare(tag,local);
            pending=comparison!=null && comparison>0;
            ready=latest!=null && !latest.optString("url").isEmpty() && (missing||pending);
        }
        String status(){
            if(latest==null)return !error.isEmpty()?error:syncing?"Consultando GitHub…":Sync.onlyBeta(MainActivity.this,repo)?"Solo hay versiones beta · Actívalas en Ajustes":"Sin versiones publicadas";
            if(missing)return "Sin instalar · "+tag;
            if(comparison==null)return local+" · Revisar "+tag;
            if(pending)return local+"   →   "+tag;
            return local+(comparison==0?" · Al día":" · Versión local superior");
        }
    }

    private void home(boolean queue){
        List<Item> all=new ArrayList<>();
        int count=0,errors=0;
        for(JSONObject app:apps){
            Item item=new Item(app);
            all.add(item);
            if(item.pending) count++;
            if(!item.error.isEmpty())errors++;
        }
        if(queue){
            section("Cola · "+Installer.methodName(this,method()));
            paragraph(count==0?"No quedan actualizaciones pendientes.":
                "Confirma cada APK por separado. Al volver, se comprobará la versión instalada.");
        }else{
            LinearLayout hero=box(false);
            hero.setBackgroundResource(R.drawable.sky);
            hero.setMinimumHeight(0);
            hero.setMinimumWidth(0);
            hero.setClipToOutline(true);
            hero.setOutlineProvider(new ViewOutlineProvider(){
                public void getOutline(View view,android.graphics.Outline outline){
                    outline.setRoundRect(0,0,view.getWidth(),view.getHeight(),dp(23));
                }
            });
            pad(hero,18,18);
            hero.addView(text(count==0?"Mis aplicaciones":count==1?"1 actualización":count+" actualizaciones",23,Color.WHITE,true));
            long last=Sync.lastCheck(this);
            String since=last==0?"Sin comprobación completa":"Revisado "+DateFormat.format("dd/MM · HH:mm",last);
            TextView subtitle=text(syncing?"Consultando GitHub…":since,13,0xffeeeaff,false);
            subtitle.setPadding(0,dp(6),0,dp(15));
            hero.addView(subtitle);
            boolean hasUpdates=count>0;
            hero.addView(primary(hasUpdates?"Actualizar todo":"Comprobar",()->{if(hasUpdates)go(7);else check(true);}),-2,-2);
            body.addView(hero,-1,-2);
            if(errors>0)body.addView(text(errors+" consultas pendientes · "+all.stream().filter(i->!i.error.isEmpty()).findFirst().get().error,13,lavender,false));
            if(notificationsMissing() && prefs.getBoolean("bell",true) && !prefs.contains("asked"))
                entry(body,R.drawable.ic_bell,"Activar avisos","Recibe nuevas versiones de GitHub",this::requestAlerts);
            HorizontalScrollView filters=new HorizontalScrollView(this);
            filters.setHorizontalScrollBarEnabled(false);
            LinearLayout chips=box(true);
            pad(chips,0,12);
            String[] options={"Todas","Pendientes · "+count,"Sin instalar"};
            for(int i=0;i<options.length;i++){
                int index=i;
                TextView chip=text(options[i],13,filter==i?lavender:ink,true);
                chip.setBackground(shape(i==filter?soft:panel,24));
                pad(chip,13,11);
                click(chip,()->{filter=index;go(0);});
                chips.addView(chip);
                ((LinearLayout.LayoutParams)chip.getLayoutParams()).rightMargin=dp(6);
            }
            filters.addView(chips);
            body.addView(filters);
            if(!query.isEmpty())entry(body,R.drawable.ic_search,query,"Borrar búsqueda",()->{query="";go(0);});
        }
        all.sort((a,b)->Boolean.compare(b.pending,a.pending));
        int shown=0;
        for(Item item:all){
            if(queue?!item.pending:(filter==1&&!item.pending || filter==2&&!item.missing ||
                !item.name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))))continue;
            shown++;
            LinearLayout line=box(true);
            pad(line,0,12);
            line.addView(icon(item,48));
            LinearLayout words=box(false);
            pad(words,12,0);
            words.addView(text(item.name,16,ink,true));
            words.addView(text(item.status(),13,item.pending?mint:muted,false));
            if(!item.labels.isEmpty())words.addView(text(item.labels,12,lavender,true));
            stretch(line,words);
            click(line,()->{selected=item.app;go(4);});
            if(item.ready)line.addView(tool(R.drawable.ic_download,"Descargar "+item.name,()->install(item)));
            else line.addView(image(Integer.valueOf(0).equals(item.comparison)?R.drawable.ic_check:R.drawable.ic_next,40,mint));
            body.addView(line);
            View divider=new View(this);
            divider.setBackgroundColor(panel);
            body.addView(divider,-1,dp(1));
        }
        if(shown==0&&!queue)paragraph("Sin resultados en esta selección.");
    }

    // Las versiones hasta la 1.0.3 guardaban "native", que ya no existe.
    private String method(){
        String saved=prefs.getString("method","auto");
        return "native".equals(saved)?"auto":saved;
    }
    private void install(Item item){
        if(downloading)return;
        downloading=true;
        Installer.start(this,item.repo,item.app.optString("packageName"),item.app.optString("sha256"),
            item.latest.optString("url"),method(),prefs.getBoolean("wifi",true),()->downloading=false);
    }

    private void detail(){
        Item item=new Item(selected);
        LinearLayout header=box(false);
        header.setGravity(Gravity.CENTER);
        pad(header,0,10);
        header.addView(icon(item,82));
        header.addView(text(item.name,23,ink,true),-2,-2);
        header.addView(text("D4vRAM369 · "+(prefs.getBoolean("flask",false)?"Incluye beta":"Canal estable"),13,muted,false),-2,-2);
        if(!item.labels.isEmpty())header.addView(text(item.labels,13,lavender,true),-2,-2);
        body.addView(header);
        LinearLayout versions=box(true);
        pad(versions,14,15);
        versions.setBackground(shape(panel,18));
        stretch(versions,text("Instalada\n"+(item.missing?"Ninguna":item.local),14,ink,true));
        versions.addView(image(R.drawable.ic_next,40,muted));
        versions.addView(text("Disponible\n"+(item.tag.isEmpty()?"—":item.tag),14,mint,true));
        body.addView(versions);
        if(!item.error.isEmpty())paragraph(item.error+" · Datos guardados");
        if(item.ready){
            String size=Formatter.formatShortFileSize(this,item.latest.optLong("size"));
            TextView install=primary((item.missing?"Instalar ":"Actualizar a ")+item.tag+" · "+size,()->install(item));
            body.addView(install);
            ((LinearLayout.LayoutParams)install.getLayoutParams()).topMargin=dp(12);
        }else if(item.latest!=null && item.latest.optString("url").isEmpty())paragraph("Sin APK único compatible");
        else paragraph(item.status());
        if(!item.labels.isEmpty()){
            section("Estado del proyecto");
            LinearLayout state=card();
            boolean[] chosen=Labels.chosen(item.labels);
            for(int i=0;i<chosen.length;i++)if(chosen[i])entry(state,0,Labels.ALL[i],Labels.MEANINGS[i],null);
            entry(state,0,"Ver todas las etiquetas","",this::labelGuide);
        }
        section("Seguimiento");
        LinearLayout follow=card();
        toggle(follow,"notify:"+item.repo,R.drawable.ic_bell,"Avisar de novedades","",true);
        if(Publisher.enabled(this))
            entry(follow,R.drawable.ic_apps,"Etiquetas",item.labels.isEmpty()?"Las verán todos los usuarios":item.labels,()->editLabels(item));
        section("Historial de cambios"+(item.pending?" · desde "+item.local:""));
        if(item.latest==null)paragraph("Sin notas disponibles en este canal.");
        for(int i=0;i<item.history.length();i++){
            JSONObject release=item.history.optJSONObject(i);
            String tag=release.optString("tag");
            LinearLayout c=card();
            LinearLayout notes=box(false);
            // Cada nota se dibuja al abrirla: algunas apps tienen decenas de versiones.
            Runnable fill=()->{ if(notes.getChildCount()==1)notes.addView(notes(release),0); };
            entry(notes,R.drawable.ic_git,"Ver publicación","",()->open(release.optString("page")));
            notes.setVisibility(i==0?View.VISIBLE:View.GONE);
            if(i==0)fill.run();
            boolean installed=!item.missing&&Integer.valueOf(0).equals(Versions.compare(tag,item.local));
            entry(c,R.drawable.ic_clock,tag+(installed?" · Instalada":""),release.optString("date"),
                ()->{ fill.run(); notes.setVisibility(notes.getVisibility()==View.GONE?View.VISIBLE:View.GONE); });
            c.addView(notes);
            body.addView(new View(this),-1,dp(8));
        }
        entry(body,R.drawable.ic_git,"Repositorio",item.repo,()->open("https://github.com/D4vRAM369/"+item.repo));
    }

    private View notes(JSONObject release){
        String html=release.optString("html").trim();
        if(html.isEmpty()){
            // Datos guardados por una versión anterior de la app.
            String plain=Notes.plain(release.optString("body"));
            TextView content=text(plain.isEmpty()?"Sin notas de versión.":plain,14,ink,false);
            content.setTextIsSelectable(true);
            return content;
        }
        android.webkit.WebView web=new android.webkit.WebView(this);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.setBackgroundColor(Color.TRANSPARENT);
        web.setWebViewClient(new android.webkit.WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(android.webkit.WebView view,android.webkit.WebResourceRequest request){
                if("https".equals(request.getUrl().getScheme()))open(request.getUrl().toString());
                return true;
            }
        });
        web.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(View view){}
            public void onViewDetachedFromWindow(View view){ web.post(web::destroy); }
        });
        // Sin JavaScript y con una política que solo admite imágenes seguras y este estilo.
        String page="<!doctype html><meta name='viewport' content='width=device-width'>"
            +"<meta http-equiv='Content-Security-Policy' content=\"default-src 'none';img-src https:;style-src 'unsafe-inline'\">"
            +"<style>body{margin:0;font:15px/1.5 sans-serif;overflow-wrap:anywhere;color:"+css(ink)+"}a{color:"+css(lavender)+"}"
            +"h1{font-size:21px}h2{font-size:19px}h3,h4,h5,h6{font-size:16px}h1,h2,h3,h4{line-height:1.3;margin:18px 0 8px}"
            +"img{max-width:100%;height:auto;border-radius:8px}ul,ol{padding-left:22px}li{margin:4px 0}"
            +"code,pre{background:"+css(soft)+";border-radius:5px;font-size:13px}code{padding:1px 4px}pre{padding:10px;overflow-x:auto}pre code{padding:0}"
            +"blockquote{margin:10px 0;padding-left:12px;border-left:3px solid "+css(lavender)+";color:"+css(muted)+"}"
            +"table{display:block;overflow-x:auto;border-collapse:collapse;overflow-wrap:normal}th,td{border:1px solid "+css(soft)+";padding:6px 9px;text-align:left}"
            +"hr{border:0;border-top:1px solid "+css(soft)+";margin:16px 0}</style>";
        web.loadDataWithBaseURL("https://github.com/",page+Notes.html(html),"text/html","utf-8",null);
        return web;
    }
    private static String css(int color){ return String.format(Locale.ROOT,"#%06x",color&0xffffff); }

    void labelGuide(){
        StringBuilder all=new StringBuilder();
        for(int i=0;i<Labels.ALL.length;i++)
            all.append("<b>").append(Labels.ALL[i]).append("</b><br>").append(Labels.MEANINGS[i]).append("<br><br>");
        all.append("Pueden combinarse. Solo informan: no borran, bloquean ni actualizan ninguna app.");
        new AlertDialog.Builder(this).setTitle("Qué significa cada etiqueta")
            .setMessage(android.text.Html.fromHtml(all.toString(),android.text.Html.FROM_HTML_MODE_LEGACY))
            .setPositiveButton("Entendido",null).show();
    }

    private void editLabels(Item item){
        boolean[] chosen=Labels.chosen(item.labels);
        new AlertDialog.Builder(this).setTitle("Etiquetas de "+item.name)
            .setMultiChoiceItems(Labels.ALL,chosen,(d,index,on)->chosen[index]=on)
            .setPositiveButton("Publicar",(d,w)->{
                toast("Publicando…");
                Publisher.publish(getApplicationContext(),item.repo,Labels.join(chosen),error->{
                    toast(error==null?"Etiquetas publicadas para todos.":error);
                    refreshPage();
                });
            })
            .setNegativeButton("Cancelar",null).show();
    }

    private void labelsKey(){
        EditText value=new EditText(this);
        value.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        value.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        value.setHint("github_pat_…");
        AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("Publicar etiquetas")
            .setMessage("Pega el token de GitHub con permiso de escritura solo en "+Publisher.REPO
                +". Se guarda cifrado en este móvil y no se incluye en la copia de seguridad.")
            .setView(value)
            .setPositiveButton("Comprobar y guardar",(d,w)->{
                toast("Comprobando la clave…");
                Publisher.save(getApplicationContext(),value.getText().toString().trim(),error->{
                    toast(error==null?"Ya puedes publicar etiquetas desde cada ficha.":error);
                    refreshPage();
                });
            })
            .setNegativeButton("Cancelar",null);
        if(Publisher.enabled(this))dialog.setNeutralButton("Quitar clave",(d,w)->{Publisher.forget(this);refreshPage();});
        AlertDialog shown=dialog.create();
        shown.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        shown.show();
    }

    private boolean notificationsMissing(){
        return Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED;
    }
    private void requestAlerts(){
        if(!notificationsMissing())return;
        prefs.edit().putBoolean("asked",true).apply();
        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},1);
    }
    private void toggle(LinearLayout parent,String key,int icon,String title,String subtitle,boolean fallback){
        LinearLayout line=entry(parent,icon,title,subtitle,null);
        Switch control=new Switch(this);
        control.setContentDescription(title);
        control.setChecked(prefs.getBoolean(key,fallback));
        control.getThumbDrawable().setTint(control.isChecked()?mint:muted);
        control.setOnCheckedChangeListener((b,on)->{
            prefs.edit().putBoolean(key,on).apply();
            if(on&&key.equals("bell"))requestAlerts();
            refreshPage();
        });
        line.addView(control);
        click(line,control::toggle);
    }
    private void settings(){
        section("Actualizaciones");
        LinearLayout c=card();
        int hours=prefs.getInt("interval",24);
        entry(c,R.drawable.ic_clock,"Comprobar cada",hours+" h",()->
            new AlertDialog.Builder(this).setTitle("Intervalo").setItems(new String[]{"6 h","12 h","24 h"},(d,i)->{
                prefs.edit().putInt("interval",6<<i).apply();
                Sync.schedule(this);
                refreshPage();
            }).show());
        toggle(c,"bell",R.drawable.ic_bell,"Notificaciones","Apps, versiones y etiquetas nuevas",true);
        if(!getSystemService(android.app.NotificationManager.class).areNotificationsEnabled())
            entry(c,R.drawable.ic_open,"Permiso de notificaciones","Abrir ajustes de Android",()->
                startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName())));
        toggle(c,"wifi",R.drawable.ic_wifi,"Solo con Wi-Fi","Para descargar los APK",true);
        toggle(c,"flask",R.drawable.ic_flask,"Versiones beta","Incluir versiones preliminares",false);
        section("Preferencias");
        c=card();
        int index=Math.max(0,java.util.Arrays.asList(methods).indexOf(method()));
        entry(c,R.drawable.ic_download,"Método de instalación",names[index],()->go(5));
        toggle(c,"light",R.drawable.ic_moon,"Tema claro","",false);
        entry(c,R.drawable.ic_backup,"Copia de seguridad","Guardar o restaurar ajustes",()->go(1));
        section("Administración");
        entry(card(),R.drawable.ic_apps,"Publicar etiquetas",
            Publisher.enabled(this)?"Activado en este móvil":"Solo para el autor del catálogo",this::labelsKey);
        section("Acerca de");
        c=card();
        entry(c,R.drawable.ic_heart,"Cómo funciona","Instalación, etiquetas y catálogo",()->welcome(0));
        entry(c,R.drawable.ic_apps,"Etiquetas de estado","Qué significa cada una",this::labelGuide);
        entry(c,R.drawable.ic_dev,"About Dev","D4vRAM · Contacto y apoyo",()->go(3));
    }

    private void methodPicker(){
        section("Método de instalación");
        LinearLayout c=card();
        String[] descriptions={"Files de Google y, si no está, el gestor del sistema.",
            "Buscas el APK siguiendo unos pasos.","Busca el APK en Descargas → D4vRAM-Updater."};
        for(int i=0;i<methods.length;i++){
            String id=methods[i];
            boolean active=method().equals(id);
            LinearLayout row=entry(c,active?R.drawable.ic_check:0,names[i],descriptions[i],()->{
                prefs.edit().putString("method",id).apply();
                refreshPage();
            });
            row.setSelected(active);
        }
        section("En este dispositivo");
        paragraph(Installer.methodName(this,method()));
        body.addView(primary("Volver a Ajustes",()->go(2)));
    }
}
