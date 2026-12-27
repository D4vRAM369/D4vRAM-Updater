// Las etiquetas del prototipo son ejemplos editoriales, sin acceso de escritura a GitHub.
const labels=['Activa','Vieja','Mantenimiento inactivo','En pausa','Experimental','Solo correcciones','Reemplazada','Archivada']
const tags=catalog.map(a=>a.id===0?['Activa']:[])
const badge=id=>tags[id].map(t=>`<span class="badge ${t==='Activa'?'current':''}">${t}</span>`).join(' ')
const feedNotes=[
  ['2.0.4','Grupo de Telegram','Puedes unirte a D4vRAM Apps desde Ajustes o posponer la invitación.'],
  ['2.0.3','Guardado de Reddit','Se corrige el guardado de publicaciones que antes podían quedar solo con el título.']
]
function historyView(a,local){
  const origin=github+'/'+a.repo+'/releases'
  const entries=a.id===0?feedNotes:[[a.version,'Notas de la versión','En esta demo solo se incluyen los cambios detallados de FeedVault.']]
  const notes=entries.map(([version,title,body],i)=>`<details ${i?'':'open'}>
    <summary>v${version} ${version===local?'· Instalada':''}<small>${title}</small></summary>
    <p>${body}</p>${link(origin+'/tag/v'+version,'git','Ver publicación')}</details>`).join('')
  return `<h2>Historial de cambios${local&&local!==a.version?' · desde '+local:''}</h2><div class="panel">${notes}</div>`
}
function editLabels(v){
  const a=catalog[v.id]
  return `<h2>Administración · Simulación</h2><div class="row">${a.image}<b>${a.name}</b></div>
    <p>Elige las etiquetas que verán los usuarios en la lista y el detalle. Solo se guardan en esta demo.</p>
    <div class="choices">${labels.map((t,i)=>`<label><input type="checkbox" value="${i}" ${tags[v.id].includes(t)?'checked':''}>${t}</label>`).join('')}</div>
    ${button('publish','Aplicar en la demo','primary full')}${button('back','Cancelar','full')}`
}
