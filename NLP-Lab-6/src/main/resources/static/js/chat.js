const $ = s => document.querySelector(s);
const field = $('textarea'), feed = $('section'), base = '/api/chats';
let chats = [], id = null, busy = false;
async function api(path='', method='GET', body) {
  const r = await fetch(base+path, {method, headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});
  if (r.status===204) return;
  const data = await r.json().catch(()=>null);
  if (!r.ok) throw Error(data?.content || data?.title || data?.error || 'HTTP '+r.status);
  return data;
}
function render(){
  $('#title').textContent=chats.find(c=>c.id===id)?.title || 'Новый чат';
  $('nav').replaceChildren(...chats.map(c=>{
    const btn=document.createElement('button');
    btn.textContent=btn.title=c.title;
    btn.classList.toggle('selected', c.id===id);
    btn.onclick=()=>run(()=>openChat(c.id));
    return btn;
  }));
  $('#edit').hidden=$('#remove').hidden=!id;
  document.querySelectorAll('button:not(#menu),textarea').forEach(el=>el.disabled=busy);
}
async function run(fn){
  if(busy)return;
  busy=true; render(); $('#status').textContent='';
  $('aside').classList.remove('open');
  try{await fn()}catch(e){$('#status').textContent='Ошибка: '+e.message}
  finally{busy=false;render();field.focus()}
}
function bubble(m){
  const el=document.createElement('article');
  el.className=m.role==='USER'?'user':'bot';
  el.textContent=m.content;
  feed.append(el);
}
function show(items){
  feed.replaceChildren();
  if(!items.length) feed.innerHTML='<h1>Чем могу помочь?</h1><p>Задайте вопрос или попросите прочитать страницу по ссылке.</p>';
  items.forEach(bubble);
  feed.scrollTop=feed.scrollHeight;
}
async function openChat(next){
  const items=next?await api('/'+next+'/messages'):[];
  id=next; field.value=''; resize(); show(items);
}
$('#create').onclick=()=>run(()=>openChat(null));
$('#menu').onclick=()=>$('aside').classList.toggle('open');
$('#edit').onclick=()=>run(async()=>{
  const title=prompt('Название чата',$('#title').textContent)?.trim();
  if(!title)return;
  await api('/'+id,'PATCH',{title});
  chats=await api();
});
$('#remove').onclick=()=>run(async()=>{
  if(!confirm('Удалить чат вместе с сообщениями?'))return;
  await api('/'+id,'DELETE');
  await openChat(null);
  chats=await api();
});
function resize(){field.style.height='auto';field.style.height=field.scrollHeight+'px'}
field.oninput=resize;
field.onkeydown=e=>{
  if(e.key==='Enter'&&!e.shiftKey&&!e.isComposing){
    e.preventDefault();$('form').requestSubmit();
  }
};
$('form').onsubmit=e=>{
  e.preventDefault();
  const content=field.value.trim();
  if(!content)return;
  run(async()=>{
    if(!id){
      const chat=await api('','POST',{title:Array.from(content.replace(/\s+/g,' ')).slice(0,54).join('')});
      id=chat.id;chats.unshift(chat);render();
    }
    const path='/'+id+'/messages';
    if($('h1'))feed.replaceChildren();
    bubble({role:'USER',content});
    const pending=document.createElement('p');
    pending.textContent='Qwen готовит ответ…';feed.append(pending);
    feed.scrollTop=feed.scrollHeight;
    field.value='';resize();
    try{
      const answer=await api(path,'POST',{content});
      bubble(answer);
      chats=[...chats.filter(c=>c.id===id),...chats.filter(c=>c.id!==id)];
    }catch(err){
      field.value=content;resize();
      try{show(await api(path))}catch{}
      throw err;
    }finally{pending.remove();feed.scrollTop=feed.scrollHeight}
  });
};
show([]);
run(async()=>{chats=await api()});
