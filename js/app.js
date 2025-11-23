
// CONCEPT frontend app.js - handles products, cart (localStorage), auth and wallet
const PRODUCTS = [
  {id:1,name:'Camiseta Branca Simples',price:79.90,img:'img/pngwing.com.png',desc:'Camiseta básica branca, 100% algodão.'},
  {id:2,name:'Moletom Preto',price:199.90,img:'img/pngwing.com (1).png',desc:'Moletom preto premium com capuz.'},
  {id:3,name:'Camiseta Nike',price:149.90,img:'img/pngwing.com (2).png',desc:'Camiseta estilo esportivo com logo.'},
  {id:4,name:'Camiseta Ajax',price:249.90,img:'img/pngwing.com (3).png',desc:'Camiseta oficial do Ajax, design clássico.'}
];

function formatPrice(v){ return 'R$ ' + v.toFixed(2).replace('.',',') }
function getCart(){ return JSON.parse(localStorage.getItem('concet_cart')||'[]') }
function setCart(c){ localStorage.setItem('concet_cart', JSON.stringify(c)); updateCartCount(); }
function updateCartCount(){ document.querySelectorAll('#cart-count').forEach(e=>e.innerText=getCart().reduce((s,i)=>s+i.qty,0)) }

function renderGrid(target, items){
  const root = document.getElementById(target);
  if(!root) return;
  root.innerHTML='';
  items.forEach(p=>{
    const el=document.createElement('article'); el.className='card';
    el.innerHTML = `
      <img class="product-image" src="${p.img}" alt="${p.name}" onerror="this.style.objectFit='contain'"/>
      <div><h3>${p.name}</h3><p>${p.desc}</p></div>
      <div class="price-row"><strong>${formatPrice(p.price)}</strong><div><a class="btn ghost" href="product.html?id=${p.id}">Ver</a><button class="btn primary" onclick="addToCart(${p.id})">Adicionar</button></div></div>`;
    root.appendChild(el);
  });
}

function addToCart(id){
  const p=PRODUCTS.find(x=>x.id===id); if(!p) return;
  const cart=getCart(); const it=cart.find(x=>x.id===id); if(it) it.qty++; else cart.push({id:p.id,name:p.name,price:p.price,img:p.img,qty:1}); setCart(cart); showToast('Adicionado: '+p.name);
}

function renderProductDetail(){
  const params=new URLSearchParams(location.search); const id=Number(params.get('id')||0); const p=PRODUCTS.find(x=>x.id===id);
  const root=document.getElementById('product-detail'); if(!root) return;
  if(!p){ root.innerHTML='<div>Produto não encontrado.</div>'; return; }
  root.innerHTML = `<div style="display:grid;grid-template-columns:420px 1fr;gap:24px"><img src="${p.img}" style="width:100%;border-radius:12px" onerror="this.style.objectFit='contain'"/><div><h1 style="margin-top:0">${p.name}</h1><p style="color:#9aa0a6">${p.desc}</p><div style="margin-top:18px"><strong>${formatPrice(p.price)}</strong></div><div style="margin-top:18px"><button class="btn primary" onclick="addToCart(${p.id})">Adicionar ao carrinho</button></div></div></div>`;
}

function renderCart(){
  const root=document.getElementById('cart-root'); if(!root) return;
  const cart=getCart(); if(!cart.length){ root.innerHTML='<div class="empty">Seu carrinho está vazio.</div>'; return; }
  root.innerHTML=''; let total=0;
  cart.forEach(item=>{ total+=item.price*item.qty; const d=document.createElement('div'); d.className='cart-item'; d.innerHTML=`<img src="${item.img}" style="width:84px;height:84px;object-fit:cover;border-radius:8px"/><div style="flex:1"><strong>${item.name}</strong><div style="color:#9aa0a6">${formatPrice(item.price)} x ${item.qty}</div></div><div style="display:flex;gap:6px;align-items:center"><button class='btn ghost' onclick='changeQty(${item.id},-1)'>-</button><button class='btn ghost' onclick='changeQty(${item.id},1)'>+</button></div>`; root.appendChild(d); });
  const footer=document.createElement('div'); footer.style.marginTop='12px'; footer.innerHTML=`<div style="display:flex;justify-content:space-between;align-items:center"><strong>Total</strong><strong>${formatPrice(total)}</strong><div><button class="btn primary" id="checkout-btn">Pagar com Carteira</button></div></div>`; root.appendChild(footer);
  setTimeout(()=>{ const btn=document.getElementById('checkout-btn'); if(btn) btn.addEventListener('click', doWalletCheckout); },100);
}

function changeQty(id,delta){ const cart=getCart(); const it=cart.find(x=>x.id==id); if(!it) return; it.qty+=delta; if(it.qty<=0){ const idx=cart.findIndex(x=>x.id==id); cart.splice(idx,1);} setCart(cart); renderCart(); }

// simple auth + wallet
function getUsers(){ return JSON.parse(localStorage.getItem('concet_users')||'[]') }
function saveUsers(u){ localStorage.setItem('concet_users', JSON.stringify(u)) }
function getAuth(){ return JSON.parse(localStorage.getItem('concet_auth')||'null') }
function loginUser(email,pass){ const u=getUsers().find(x=>x.email===email && x.pass===pass); if(u){ localStorage.setItem('concet_auth', JSON.stringify({email:email})); return true } return false }
function registerUser(name,email,pass){ const users=getUsers(); if(users.find(x=>x.email===email)) return false; users.push({name:name,email:email,pass:pass,balance:0}); saveUsers(users); return true }
function getMe(){ const auth=getAuth(); if(!auth) return null; return getUsers().find(x=>x.email===auth.email) }

function doWalletCheckout(){ const me=getMe(); if(!me){ alert('Faça login para finalizar'); return; } const cart=getCart(); const total=cart.reduce((s,i)=>s+i.price*i.qty,0); if((me.balance||0) < total){ alert('Saldo insuficiente'); return; } me.balance = (me.balance||0) - total; const users=getUsers().map(u=>u.email===me.email?me:u); saveUsers(users); localStorage.removeItem('concet_cart'); updateCartCount(); renderCart(); alert('Compra realizada com sucesso'); }

function renderWallet(){ const box=document.getElementById('wallet-box'); if(!box) return; const me=getMe(); if(!me){ box.innerHTML='<p>Faça login para ver sua carteira.</p><a class="btn" href="login.html">Entrar</a>'; return; } box.innerHTML=`<p>Usuário: ${me.name||me.email}</p><p>Saldo: ${formatPrice(me.balance||0)}</p><input id='add-amount' placeholder='Valor (ex: 50.00)'/><button class='btn primary' id='add-fund'>Adicionar</button>`; document.getElementById('add-fund').addEventListener('click', ()=>{ const v=parseFloat(document.getElementById('add-amount').value.replace(',','.'))||0; if(v<=0) return alert('Valor inválido'); me.balance=(me.balance||0)+v; const users=getUsers().map(u=>u.email===me.email?me:u); saveUsers(users); renderWallet(); alert('Saldo adicionado'); }); }

function renderProfile(){ const box=document.getElementById('profile-box'); if(!box) return; const me=getMe(); if(!me){ box.innerHTML='<p>Faça login para ver seu perfil.</p><a class="btn" href="login.html">Entrar</a>'; return; } box.innerHTML=`<p><strong>${me.name||me.email}</strong></p><p>Email: ${me.email}</p><p>Saldo: ${formatPrice(me.balance||0)}</p><div style='margin-top:12px'><button class='btn ghost' onclick='localStorage.removeItem("concet_auth");location.href="index.html"'>Sair</button></div>` }

// small toast
function showToast(msg){ const t=document.createElement('div'); t.textContent=msg; t.style.position='fixed'; t.style.right='20px'; t.style.bottom='20px'; t.style.background='#ffd166'; t.style.color='#000'; t.style.padding='10px 14px'; t.style.borderRadius='8px'; document.body.appendChild(t); setTimeout(()=>t.remove(),2200); }

document.addEventListener('DOMContentLoaded', ()=>{ updateCartCount(); const page=window.location.pathname.replace(/.*\//,''); if(page==''||page=='index.html'){ renderGrid('featured-grid',PRODUCTS.slice(0,3)) } if(page=='products.html'){ renderGrid('products-grid',PRODUCTS) } if(page=='product.html'){ renderProductDetail() } if(page=='cart.html'){ renderCart() } if(page=='wallet.html'){ renderWallet() } if(page=='profile.html'){ renderProfile() } if(page=='login.html'){ const f=document.getElementById('login-form'); if(f) f.addEventListener('submit', (e)=>{ e.preventDefault(); const email=document.getElementById('login-email').value; const pass=document.getElementById('login-pass').value; if(loginUser(email,pass)){ alert('Logado'); location.href='index.html'; } else alert('Credenciais inválidas'); }); } if(page=='register.html'){ const f=document.getElementById('reg-form'); if(f) f.addEventListener('submit',(e)=>{ e.preventDefault(); const name=document.getElementById('reg-name').value; const email=document.getElementById('reg-email').value; const pass=document.getElementById('reg-pass').value; if(registerUser(name,email,pass)){ alert('Conta criada'); location.href='login.html'; } else alert('Email já usado'); }); } });
