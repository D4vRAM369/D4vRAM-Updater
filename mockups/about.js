const coins=[
  ['BTC','Bitcoin','bc1pfkhac9lr0s5hzkqzl8ttqp7h52lrzanzjkdjpnkvmh07y0zxgucshq95ea','<circle cx="12" cy="12" r="12" fill="#ff961b"/><text x="12" y="18" text-anchor="middle" fill="white" font-size="17" font-weight="bold" transform="rotate(13 12 12)">₿</text>'],
  ['SOL','Solana','CsggDz7S2FFfHW9hTGfMvHRJYQzv6GcAZXy5148CpqwB','<path fill="#26efb3" d="M5 3h18l-4 4H1z"/><path fill="#52aafc" d="M1 10h18l4 4H5z"/><path fill="#ad67ff" d="M5 17h18l-4 4H1z"/>'],
  ['ETH','Ethereum Mainnet','0x94A0aD5b63d21ac800E4d8D1B8820083401Cd355','<path fill="#829afa" d="M12 0 4 12l8 5 8-5zM4 14l8 10 8-10-8 5z"/><path fill="#445fce" d="M12 0v17l8-5zM12 19v5l8-10z"/>']
]
function about(){
  return `<div class="center"><img src="icons/avatar.png" alt=""><h1>D4vRAM</h1><p>Android · Python · Linux</p></div>
  <p>Soy autodidacta y aprendo recurriendo a la práctica con IA. Cuando algo me complica el día, suelo acabar creando un script o una app. Comparto lo que construyo en GitHub.</p>
  <h2>Contacto y proyectos</h2><div class="panel">
  ${link(github,'git','GitHub · D4vRAM369')}
  ${link(github+'/D4vRAM-UpdateIt','dev','Repositorio de UpdateIt-D4vRAM')}
  ${link('https://t.me/D4vRAM369','send','Telegram · @D4vRAM369')}</div>
  <h2>Apoya mi trabajo</h2><div class="panel">
  ${link('https://www.buymeacoffee.com/D4vRAM369','cup','Buy Me a Coffee')}
  ${link('https://ko-fi.com/d4vram369','heart','Ko-fi')}</div>
  <h2>Donar con criptomonedas</h2><div class="panel">
  ${row('guide','dev','¿Cómo donar o comprar criptomonedas?')}
  ${coins.map(([symbol,network,address,logo],i)=>`<div class="row"><svg style="stroke:none;width:28px;height:28px" viewBox="0 0 24 24" aria-hidden="true">${logo}</svg><div class="grow"><b>${symbol} · ${network}</b><small style="font:12px/1.5 monospace;user-select:all">${address}</small></div>${button('copy:'+i,icon('copy'),'round','Copiar '+symbol)}</div>`).join('')}</div>
  <p class="center"><small>Direcciones públicas reales. Comprueba la red y la dirección completa antes de enviar.</small></p>`
}
function guide(){
  return `<h1>¿Cómo donar o comprar criptomonedas?</h1>
  <div class="panel" style="margin-top:16px"><p>Donar es opcional. Si prefieres evitar las criptomonedas, puedes usar Ko-fi o Buy Me a Coffee.</p></div>
  <h2>1. Elige una cartera</h2><p>Una cartera te permite gestionar y enviar tus monedas. Descárgala desde su página oficial.</p>
  <div class="panel" style="margin-top:12px">
  ${link('https://cakewallet.com/','wallet','Cake Wallet','Bitcoin · BTC')}
  ${link('https://phantom.com/download','wallet','Phantom','Solana · SOL')}
  ${link('https://metamask.io/download/','wallet','MetaMask','Ethereum · ETH')}</div>
  <h2>2. Si necesitas comprar</h2><p>Comprueba que el proveedor esté autorizado en tu país y permita retirar a la red elegida. En «Comprar», elige moneda e importe. Revisa el cambio, las comisiones y el mínimo de retirada antes de aceptar. El precio puede variar y puedes perder dinero.</p>
  <h2>3. Copia la dirección</h2><p>En About Dev, pulsa el icono de copia junto a la moneda. En tu cartera, elige «Enviar» y pega la dirección. Usa BTC en Bitcoin, SOL en Solana o ETH en Ethereum Mainnet. Si la red o el formato de dirección no son compatibles, detente.</p>
  <h2>4. Revisa antes de enviar</h2><p>Compara la dirección completa con la publicada en mi perfil de Buy Me a Coffee. Comprueba importe y coste de red. En donaciones pequeñas, especialmente con ETH, la comisión podría superar la donación. Solo confirma si todo coincide.</p>
  <div class="panel" style="margin-top:14px"><p>Los envíos confirmados suelen ser irreversibles. Nunca compartas claves privadas ni palabras de recuperación. UpdateIt-D4vRAM nunca te las pedirá.</p>
  ${link('https://www.buymeacoffee.com/D4vRAM369','cup','Contrastar direcciones')}
  ${link('https://ethereum.org/es/security/','check','Seguridad de la cartera')}</div>
  ${button('back','Volver a About Dev','primary full')}`
}
refresh()
