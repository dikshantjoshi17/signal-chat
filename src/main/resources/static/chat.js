const el = id => document.getElementById(id);
const posts = new Map();
let client, displayName;
function show(post) {
  posts.set(post.id,post);
  const list=[...posts.values()].sort((a,b)=>a.id-b.id);
  while(list.length>100) posts.delete(list.shift().id);
  const feed=el('feed');
  feed.replaceChildren(...list.map(p=>{
    const card=document.createElement('article');
    const meta=document.createElement('small');
    meta.textContent=p.author+' · '+new Date(p.sent).toLocaleTimeString([], {hour:'2-digit',minute:'2-digit'});
    card.append(meta,document.createTextNode(p.body));
    if(p.author===displayName)card.className='mine';
    return card;
  }));
  feed.scrollTop=feed.scrollHeight;
}
function connect(){
  el('status').textContent='Connecting…';
  client=Stomp.over(new WebSocket((location.protocol==='https:'?'wss':'ws')+'://'+location.host+'/socket'));
  client.debug=null;
  client.connect({},()=>{
    client.subscribe('/topic/posts',m=>show(JSON.parse(m.body)));
    client.subscribe('/topic/people',m=>{
      const names=JSON.parse(m.body);
      el('people').textContent=names.length+' online · '+names.join(', ');
    });
    send('join',displayName);
    el('status').textContent='Connected';
    el('compose').hidden=false;
    el('message').focus();
    fetch('/history').then(r=>r.json()).then(rows=>rows.forEach(show)).catch(()=>el('status').textContent='History unavailable');
  },()=>{
    el('status').textContent='Reconnecting…';
    el('compose').hidden=true;
    setTimeout(connect,2500);
  });
}
function send(path,text){
  client.send('/app/'+path,{'content-type':'application/json'},JSON.stringify({text}));
}
el('join').onsubmit=e=>{
  e.preventDefault();
  displayName=el('person').value.trim();
  if(displayName.length<2)return;
  el('join').hidden=true;
  connect();
};
el('compose').onsubmit=e=>{
  e.preventDefault();
  const input=el('message');
  if(client.connected&&input.value.trim()){send('post',input.value);input.value='';}
};
