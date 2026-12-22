// Self-contained Telegram HTML widget. No network access inside the widget.
export function getPriceWidgetHtml() {
  return `<div class="panel">
  <style>
    .panel{font-family:system-ui,sans-serif;color:var(--tg-theme-text-color);direction:rtl}
    .head{display:flex;align-items:center;justify-content:space-between;margin:0 0 10px}
    .title{font-size:1.15em;font-weight:800}
    .source{font-size:.76em;color:var(--tg-theme-hint-color)}
    .row{padding:9px 2px;border-bottom:1px solid var(--tg-theme-section-separator-color)}
    .main{display:flex;justify-content:space-between;align-items:center;gap:8px}
    .name{font-weight:650}
    .value{font-weight:800;font-variant-numeric:tabular-nums;direction:ltr}
    .meta{display:flex;justify-content:space-between;margin-top:4px;font-size:.78em;color:var(--tg-theme-hint-color)}
    .change{font-weight:650}
    .time{direction:ltr}
    .actions{display:flex;justify-content:center;margin-top:12px}
    #refresh{border:0;border-radius:10px;padding:9px 18px;background:var(--tg-theme-button-color);color:var(--tg-theme-button-text-color);font:inherit;font-weight:700}
    #refresh:disabled{opacity:.55}
    #status{text-align:center;min-height:1.3em;margin-top:6px;font-size:.75em;color:var(--tg-theme-hint-color)}
  </style>
  <div class="head"><div class="title">📊 قیمت‌های بازار</div><div class="source">منبع: TGJU</div></div>
  <div id="rows"></div>
  <div class="actions"><button id="refresh">↻ بروزرسانی</button></div>
  <div id="status"></div>
</div>
<script>
(function(){
  const W=TelegramWidget, rows=document.getElementById('rows');
  const button=document.getElementById('refresh'), status=document.getElementById('status');
  function draw(data){
    while(rows.firstChild) rows.removeChild(rows.firstChild);
    let items=[];
    try{items=JSON.parse(data||'[]')}catch(e){}
    for(const item of items){
      const row=document.createElement('div');row.className='row';
      const main=document.createElement('div');main.className='main';
      const name=document.createElement('span');name.className='name';name.textContent=item.label;
      const value=document.createElement('span');value.className='value';value.textContent=item.price;
      main.appendChild(name);main.appendChild(value);
      const meta=document.createElement('div');meta.className='meta';
      const change=document.createElement('span');change.className='change';change.textContent=item.change;
      const time=document.createElement('span');time.className='time';time.textContent='⏱ '+item.time;
      meta.appendChild(change);meta.appendChild(time);row.appendChild(main);row.appendChild(meta);rows.appendChild(row);
    }
  }
  draw(W.chatData);
  W.onEvent('chatDataChanged',()=>draw(W.chatData));
  button.addEventListener('click',async()=>{
    button.disabled=true;status.textContent='در حال دریافت قیمت‌ها…';
    try{
      const answer=await W.request('refresh');
      if(answer&&answer.result){
        const result=JSON.parse(answer.result);
        if(result.error)throw new Error(result.error);
        draw(answer.result);
      }
      status.textContent='قیمت‌ها بروزرسانی شدند.';
    }catch(error){
      status.textContent='بروزرسانی ناموفق بود: '+(error.message||'خطا');
    }finally{button.disabled=false;}
  });
  W.ready();
})();
</script>`;
}
