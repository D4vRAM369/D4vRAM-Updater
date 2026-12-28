const paths = {
  apps:'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
  gear:'M9 3l1-2h4l1 3 3 1 3 0 2 4-2 2v3l2 2-2 4-3-1-3 2-1 2h-4l-1-3-3-1-3 1-2-4 2-2v-4L1 8l2-4 3 1z M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0',
  backup:'M7 18a5 5 0 1 1-1-10 7 7 0 0 1 13 2 4 4 0 0 1-2 8 M12 21V10m-4 4 4-4 4 4',
  dev:'M8 6l-6 6 6 6m8-12 6 6-6 6M14 3l-4 18',
  next:'M9 6l6 6-6 6',back:'M21 12H3m8-8-8 8 8 8',open:'M6 18 18 6M6 6h12v12',
  download:'M12 3v12m-5-5 5 5 5-5M4 16v5h16v-5',check:'M4 12l5 5 11-11',
  search:'M18 10a8 8 0 1 1-16 0 8 8 0 1 1 16 0M16 16l6 6',
  sync:'M21 10a9 9 0 0 0-16-4L3 9m0-6v6h6M3 14a9 9 0 0 0 16 4l2-3m0 6v-6h-6',
  bell:'M3 18h18l-2-4V9a7 7 0 0 0-14 0v5zM10 21q2 2 4 0',
  moon:'M21 14A9 9 0 0 1 10 3a9 9 0 1 0 11 11',
  wifi:'M2 8q10-8 20 0M5 12q7-6 14 0M8 16q4-4 8 0M12 20h.1',
  clock:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M12 6v6l4 2',
  flask:'M9 3h6m-5 0v7L3 20q0 1 2 1h14q2 0 2-1l-7-10V3M7 15h10',
  copy:'M8 8h13v13H8zM15 5V3H3v12h2',heart:'M12 21 3 12C-3 3 7 0 12 7c5-7 15-4 9 5z',
  send:'M2 11 22 3l-5 18-6-5-4 3 1-6 9-6-7 8',
  cup:'M4 7h14v8a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5zM18 8q8 3 0 7M7 3h8',
  wallet:'M20 8H5a2 2 0 0 1 0-4h13v4M3 6v12a2 2 0 0 0 2 2h15V8M21 12h-6v4h6z',
  git:'M9 22v-4c-4 1-4-2-6-2m12 6v-4l-1-2c7-1 8-7 5-10l-.2-4L15 4H9L5 2v4c-3 3-2 9 5 10l-1 2'
}
const icon = name => `<svg aria-hidden="true" viewBox="0 0 24 24"><path d="${paths[name]}"/></svg>`
const github = 'https://github.com/D4vRAM369'
const tabs = ['Apps','Backup','Ajustes','About Dev']
const symbols = ['apps','backup','gear','dev']
// La versión local es ficticia. Un valor vacío representa una app sin instalar.
const catalog = [
  ['FeedVault','2.0.4','2.0.2'], ['PillMate','2.1.1','2.1.0'], ['AhorrApp','1.3.0','1.2.0'],
  ['ThreadsVault','1.0.0','1.0.0'], ['TapTranslate','1.0','1.0'], ['PsychoLogger','1.4','1.4'],
  ['AllowancePrivacy','0.2.0','0.2.0'], ['Fumitracking','2.1.0','2.1.0'], ['Bloqueo400','1.2','1.2'],
  ['WhatsMicFix-LSPosed','1.4',''], ['sendwithmirlo-for-x-twitter','0.1.0','']
].map(([repo,version,local],id)=>({
  id,repo,version,local,name: id===10?'Send With Mirlo':repo.split('-')[0],
  image:`<img alt="" src="icons/${repo}.${[4,10].includes(id)?'svg':'png'}">`
}))
const installed = catalog.map(a=>a.local)
const pending = a => installed[a.id] && installed[a.id]!==a.version
const prefs = {bell:true,wifi:true,flask:false,interval:12,method:"auto"}
let backup, light=false
const button = (action,html,style='',label='') => `<button data-action="${action}" class="${style}" ${label?`aria-label="${label}"`:''}>${html}</button>`
const line = (symbol,title,sub='') => `<i>${icon(symbol)}</i><span class="grow"><b>${title}</b><small>${sub}</small></span>`
const row = (action,...args)=>button(action,line(...args)+icon('next'),'row')
const link = (url,...args)=>`<a class="row" target="_blank" rel="noopener noreferrer" href="${url}">${line(...args)}${icon('open')}</a>`
const toggle = (key,symbol,title,sub='',value=prefs[key])=>button('toggle:'+key,line(symbol,title,sub)+`<span class="switch ${value?'yes':''}"></span>`,'row',title+(value?', activado':', desactivado'))
function home(v){
  const n=catalog.filter(pending).length
  return `<div class="hero"><h1>${n?n+' '+(n===1?'actualización':'actualizaciones'):'Todo al día'}</h1>
    <p>Revisado ${v.now?'ahora':'hace 5 min'} · GitHub</p>
    ${button(n?'queue':'sync',icon(n?'download':'sync')+(n?'Actualizar todo':'Comprobar'),'primary')}</div>
    <div class="filters">${['Todas',`Pendientes · ${n}`,'Sin instalar'].map((t,i)=>button('filter:'+i,t,'chip '+(i===v.filter?'on':''))).join('')}</div>
    ${v.search?'<input type="search" placeholder="Buscar app" aria-label="Buscar app">':''}
    <div class="list">${list(v)}</div>`
}
function list(v,query=''){
  return catalog.filter(a=>(!v.filter||(v.filter===1?pending(a):!installed[a.id]))&&a.name.toLowerCase().includes(query.toLowerCase())).map(a=>{
    const local=installed[a.id]
    const sub=pending(a)?`${local}　→　<em>${a.version}</em>`:local?local+' · Al día':'Sin instalar'
    return button('app:'+a.id,`${a.image}<span class="grow"><b>${a.name}</b><small>${sub}</small>${badge(a.id)}</span>${local&&!pending(a)?'<em>'+icon('check')+'</em>':'<span class="round">'+icon('download')+'</span>'}`,'row')
  }).join('')||'<p>Sin resultados en esta selección.</p>'
}
function detail(v){
  const a=catalog[v.id],local=installed[a.id]
  return `<div class="center">${a.image}<h1>${a.name}</h1><p>D4vRAM369 · Canal estable</p>${badge(a.id)}</div>
    <div class="panel line" style="margin-top:14px;padding:14px 20px"><div><small>Instalada</small><b>${local||'Ninguna'}</b></div>${icon('next')}<div><small>Disponible</small><b><em>${a.version}</em></b></div></div>
    ${local===a.version?'<p class="center"><em>Estás al día</em></p>':button('queue:'+a.id,icon('download')+(local?'Actualizar':'Instalar')+' a '+a.version,'primary full')}
    ${historyView(a,local)}
    <h2>Seguimiento</h2><div class="panel">${toggle('app'+a.id,'bell','Avisar de nuevas versiones',prefs.bell?'':'Avisos globales desactivados',prefs['app'+a.id]!==false)}</div>
    ${button('edit','Editar etiquetas · Demo admin','chip full')}`
}
const methods={
  auto:['Automático','Prioriza Files, después el instalador nativo y por último el gestor del sistema.'],
  files:['Files de Google','Abre el APK desde Descargas en Files.'],
  native:['Instalador nativo','Confirma directamente en Android, sin buscar el archivo.'],
  system:['Gestor de archivos del sistema','Busca el APK en Descargas → D4vRAM-Updater.']
}
// La disponibilidad representa al dispositivo de prueba y no forma parte del backup.
const devices=[
  ['Todos disponibles','files','native','system'],
  ['Sin Files de Google','native','system'],
  ['Solo gestor del sistema','system']
]
let device=0
function resolveMethod(){
  const available=devices[device].slice(1)
  if(prefs.method==='auto')return available[0]
  return available.includes(prefs.method)?prefs.method:null
}
function methodPicker(){
  const route=resolveMethod()
  return `<h2>Método de instalación</h2><div class="panel">
    ${Object.entries(methods).map(([id,[name,description]])=>
      `<button class="row" data-action="method:${id}" aria-pressed="${prefs.method===id}">
        <span class="grow"><b>${name}</b><small>${description}</small></span>
        ${prefs.method===id?'<em>'+icon('check')+'</em>':''}</button>`).join('')}</div>
    <h2>Simular dispositivo</h2><div class="panel">
    <select class="full" aria-label="Disponibilidad de la demo">${devices.map(([name],i)=>`<option value="${i}" ${device===i?'selected':''}>${name}</option>`).join('')}</select>
    <p>${route?'Se usará <em>'+methods[route][0]+'</em>.':'Método no disponible. Elige otro o usa Automático.'}</p></div>
    ${button('back','Volver a Ajustes','primary full')}`
}
function settings(){
  return `<h2>Actualizaciones</h2><div class="panel">
    <div class="row">${line('clock','Comprobar cada')}<select aria-label="Intervalo">${[6,12,24].map(h=>`<option value="${h}" ${prefs.interval===h?'selected':''}>${h} h</option>`).join('')}</select></div>
    ${toggle('bell','bell','Notificaciones','Nuevas versiones en GitHub')}
    ${toggle('wifi','wifi','Solo con Wi-Fi','Para descargar los APK')}
    ${toggle('flask','flask','Versiones beta','Incluir versiones preliminares')}</div>
    <h2>Preferencias</h2><div class="panel">${row('methods','download','Método de instalación',methods[prefs.method][0])}
    ${row('theme','moon','Apariencia',light?'Tema claro':'Tema oscuro')}
    ${row('tab:1','backup','Copia de seguridad','Guardar o restaurar ajustes')}</div>
    <h2>Acerca de</h2><div class="panel">${row('tab:3','dev','About Dev','D4vRAM · Contacto y apoyo')}</div>`
}
function backups(){
  return `<div class="center"><i style="margin:22px auto">${icon('backup')}</i><h1>Copia de seguridad</h1><p>${backup?'Copia de prueba disponible':'Aún no hay copias'}</p></div>
  <h2>Contenido</h2><div class="panel"><p>Método de instalación, tema, preferencias y avisos de tus ${catalog.length} apps. Se excluyen APK, credenciales y datos de las aplicaciones.</p></div>
  ${button('save','Crear copia de prueba','primary full')}
  ${backup?button('restore','Restaurar copia','chip full'):''}
  <p class="center"><small>Simulación en memoria. Al recargar se pierde la copia.</small></p>`
}
const main=document.querySelector('main')
// Cada teléfono conserva su navegación y comparte preferencias y versiones.
const views=[0,4,2].map(page=>({page,id:0,filter:0,el:main.appendChild(document.createElement('article'))}))
function render(v){
  const y=v.el.querySelector('.scroll')?.scrollTop||0
  const p=v.page,title=[...tabs,'Detalle','Confirmación','Guía de donación','Etiquetas','Instalación'][p]
  const bar=p===0?`${button('tab:3','<img src="icons/avatar.png" alt="About Dev">')}<b>Mis apps</b>${button('search',icon('search'),'','Buscar')}${button('sync',icon('sync'),'','Comprobar')}`:
    button('back',icon('back'),'','Volver')+title
  v.el.innerHTML=`<div class="phone"><div class="status">9:41<svg viewBox="0 0 53 15"><path fill="currentColor" d="M1 12 12 2v10zM17 4q6-5 12 0l-6 8zM35 4h13v7H35zM51 6v3"/></svg></div>
    <div class="bar">${bar}</div><div class="scroll">${[home,backups,settings,about,detail,confirmView,guide,editLabels,methodPicker][p](v)}</div>
    <nav>${tabs.map((t,i)=>button('tab:'+i,'<i>'+icon(symbols[i])+'</i>'+t,(p===8?2:p===6?3:p===4?0:p)===i?'active':'')).join('')}</nav></div>
    <footer><b>0${views.indexOf(v)+1}</b> ${p===0?'Mis aplicaciones':title}</footer>`
  v.el.querySelector('.scroll').scrollTop=y
}
function confirmView(v){
  if(v.queue==='restore')return `<h2>Restaurar preferencias</h2><p>Se reemplazarán el tema, los avisos y los ajustes actuales. Intervalo de ${backup.interval} horas. Método guardado · ${methods[backup.method][0]}.</p>${button('apply','Restaurar','primary full')}${button('back','Cancelar','full')}`
  const files=v.queue.map(i=>{
    const a=catalog[i]
    return `<div class="row">${a.image}<div class="grow"><b>${a.name}</b><small>${a.repo}-${a.version}.apk</small></div></div>`
  }).join('')
  const method=v.method
  const native=method==='native'
  const source=native?'D4vRAM-Updater':methods[method][0]
  const stages=[
    ['Preparar actualizaciones',native?'Tras verificar el APK, Android te pedirá confirmar la instalación.':'Guardaremos cada APK verificado en Descargas → D4vRAM-Updater.','download','Descargar y verificar','download']
  ]
  if(!native)stages.push(['Listo para instalar','Entra en Descargas → D4vRAM-Updater y toca cada APK.','files',method==='files'?'Abrir Files de Google':'Abrir gestor del sistema','open'])
  stages.push(['Confirmación de Android','Simula la confirmación del primer APK de la lista. Si cancelas, las aplicaciones restantes seguirán pendientes.','install','Confirmar '+catalog[v.queue[0]].name,'check'])
  const [title,description,action,label,symbol]=stages[v.stage]
  return `<h2>Simulación · Paso ${v.stage+1} de ${stages.length}</h2><h1>${title}</h1>
    <small><em>${v.auto?'Automático → ':''}${methods[method][0]}</em></small>
    <p style="margin:14px 0">${description}</p><div class="panel">${files}</div>
    <p class="center"><small>Android puede pedir permiso para instalar desde ${source}. Play Protect puede analizar o bloquear el APK.</small></p>
    ${button(action,icon(symbol)+label,'primary full')}
    ${button('back','Cancelar','full')}`
}
function refresh(){
  document.body.classList.toggle('light',light)
  document.querySelector('#theme').textContent=light?'Tema oscuro':'Tema claro'
  views.forEach(render)
}
function toast(v,text){
  const msg=document.createElement('div')
  msg.className='toast'
  msg.role='status'
  msg.textContent=text
  v.el.querySelector('.phone').append(msg)
  setTimeout(()=>msg.remove(),2400)
}
document.querySelector('#theme').onclick=()=>{light=!light;refresh()}
document.querySelector('#reset').onclick=()=>location.reload()
views.forEach(v=>{
  v.el.oninput=e=>{
    if(e.target.type==='search')v.el.querySelector('.list').innerHTML=list(v,e.target.value)
    else if(v.page===8){
      device=Number(e.target.value)
      refresh()
    }else if(e.target.tagName==='SELECT')prefs.interval=Number(e.target.value)
  }
  v.el.onclick=async e=>{
    const action=e.target.closest('button')?.dataset.action
    if(!action)return
    const [key,arg]=action.split(':'),old=v.page
    switch(key){
      case 'tab':v.page=Number(arg);break
      case 'methods':v.page=8;break
      case 'method':prefs.method=arg;break
      case 'back':v.page=old===8?2:old===7?4:old===6?3:old===5?v.origin:0;break
      case 'app':v.id=Number(arg);v.page=4;break
      case 'filter':v.filter=Number(arg);break
      case 'theme':light=!light;break
      case 'toggle':prefs[arg]=!(prefs[arg]??true);break
      case 'sync':v.now=true;break
      case 'search':v.search=!v.search;break
      case 'save':backup={...prefs,light};break
      case 'restore':v.queue='restore';v.origin=1;v.page=5;break
      case 'edit':v.page=7;break
      case 'publish':{
        const chosen=[...v.el.querySelectorAll('.choices input:checked')].map(c=>labels[c.value])
        if(chosen.includes('Activa')&&chosen.some(t=>['Archivada','En pausa','Mantenimiento inactivo','Reemplazada'].includes(t))){
          toast(v,'Desmarca Activa antes de marcar una app inactiva')
          return
        }
        tags[v.id]=chosen
        v.page=4
        break
      }
      case 'guide':v.page=6;break
      case 'copy':
        try{await navigator.clipboard.writeText(coins[arg][2]);toast(v,'Dirección copiada · '+coins[arg][0])}
        catch{toast(v,'Selecciona la dirección para copiarla manualmente')}
        return
      case 'queue':
        // La elección queda fijada para todo el lote, incluso si cambia otra vista.
        v.method=resolveMethod()
        if(!v.method){v.page=8;break}
        v.auto=prefs.method==='auto'
        v.stage=0
        v.queue=arg?[Number(arg)]:catalog.filter(pending).map(a=>a.id)
        v.origin=old;v.page=5;break
      case 'download':v.stage=1;break
      case 'files':v.stage=2;break
      case 'install':{
        // La descarga y la apertura del gestor no confirman la instalación.
        const id=v.queue[0]
        installed[id]=catalog[id].version
        for(const other of views) if(other.page===5&&other.queue!=='restore'){
          other.queue=other.queue.filter(i=>i!==id)
          if(!other.queue.length){other.page=other.origin;other.filter=0}
        }
        break
      }
      case 'apply':
        light=backup.light
        for(const k in prefs)delete prefs[k]
        Object.assign(prefs,backup)
        v.page=v.origin;v.filter=0;break
    }
    refresh()
    if(old!==v.page||['download','files','install'].includes(key))v.el.querySelector('.scroll').scrollTop=0
    if(key==='search')v.el.querySelector('input')?.focus()
    if(key==='sync')toast(v,'Comprobación simulada · 11 apps')
    if(key==='apply')toast(v,'Simulación completada')
  }
})
