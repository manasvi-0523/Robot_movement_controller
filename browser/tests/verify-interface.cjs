const fs=require('fs'),vm=require('vm'),assert=require('assert/strict'),{spawn}=require('child_process');
const path=require('path');
const root=path.resolve(__dirname,'..');
const source=fs.readFileSync(path.join(root,'index.html'),'utf8');
const js=source.match(/<script>([\s\S]*?)<\/script>/)[1];
const ids=[...source.matchAll(/\bid="([^"]+)"/g)].map(m=>m[1]);
class Element {
  constructor(id){this.id=id;this.value='';this.checked=false;this.hidden=false;this.disabled=false;
    this.open=false;this.style={};this.attributes={};this.events={};this.children=[];this.textContent='';this.className='';this.dataset={};}
  addEventListener(name,cb){this.events[name]=cb}
  removeAttribute(key){delete this.attributes[key]}
  setAttribute(k,v){this.attributes[k]=v}
  focus(){this.focused=true}
  contains(){return false}
  append(...children){this.children.push(...children)}
  replaceChildren(...children){this.children=children}
  querySelector(){return new Element('summary')}
  reset(){for(const id of ['id','name','dist','battery']) elements[id].value='';elements.wheeled.checked=true;elements.flying.checked=false;}
  fire(name,data={}){return this.events[name]?.({preventDefault(){},...data})}
}
const elements=Object.fromEntries(ids.map(id=>[id,new Element(id)]));
elements.wheeled.checked=true;
const examples=[0,1,2].map(i=>Object.assign(new Element('example'+i),{dataset:{example:String(i)}}));
const document={getElementById:id=>elements[id],querySelectorAll:()=>examples,addEventListener(){},createElement:tag=>new Element(tag)};
const server=spawn('java',['-jar',path.join(root,'Robotics_Browser_Demo.jar'),'8765','--no-open'],{stdio:['ignore','pipe','pipe']});
const base='http://127.0.0.1:8765';
const context={document,console,URLSearchParams,AbortController,navigator:{clipboard:{writeText:async()=>{}}},fetch:(url,opts)=>fetch(base+url,opts)};
const results=[];
async function test(name,fn){await fn();results.push(name+' — PASS');console.log(results.at(-1))}
(async()=>{
 try{
  for(let i=0;i<30;i++){try{let r=await fetch(base);assert.equal(r.status,200);assert.match(await r.text(),/Energy assessment/);break}catch(e){if(i===29)throw e;await new Promise(r=>setTimeout(r,100))}}
  vm.runInNewContext(js,context);
  await test('Local typography assets served without internet',async()=>{
    for(const file of ['IBMPlexSans_400Regular.ttf','IBMPlexSans_700Bold.ttf']){
      const r=await fetch(base+'/fonts/'+file);
      assert.equal(r.status,200);assert.equal(r.headers.get('content-type'),'font/ttf');
      const bytes=Buffer.from(await r.arrayBuffer());assert.ok(bytes.length>100000);
    }
  });
  await test('Load valid example without automatic execution',async()=>{
    examples[0].fire('click');assert.equal(elements.id.value,'101');assert.equal(elements['result'].hidden,true);assert.equal(elements.examples.open,false);
  });
  await test('Wheeled movement through Java HTTP backend',async()=>{
    await elements['movement-form'].fire('submit');
    assert.equal(elements.status.textContent,'FEASIBLE');assert.equal(elements.required.textContent,'50.00 Wh');
    assert.equal(elements.remaining.textContent,'30.00 Wh');assert.equal(elements['remaining-row'].hidden,false);
    assert.equal(elements.technical.open,false);
  });
  await test('Compare flying alternative using same Java backend',async()=>{
    await elements.compare.fire('click');assert.equal(elements.comparison.hidden,false);
    const rows=elements['comparison-content'].children;
    assert.equal(rows[0].children[1].textContent,'50.00 Wh');
    assert.equal(rows[1].children[1].textContent,'150.00 Wh');
    assert.equal(rows[1].children[2].textContent,'NOT_FEASIBLE');
  });
  await test('Comparison collapses on demand',async()=>{
    await elements.compare.fire('click');assert.equal(elements.comparison.hidden,true);
  });
  await test('Invalid distance displays actual backend exception',async()=>{
    examples[1].fire('click');await elements['movement-form'].fire('submit');
    assert.equal(elements.status.textContent,'Invalid input');
    assert.equal(elements.error.textContent,'InvalidRobotOperationException: Distance must be positive.');
    assert.equal(elements.dist.attributes['aria-invalid'],'true');assert.equal(elements['valid-result'].hidden,true);
  });
  await test('Insufficient battery is a normal outcome, not an exception',async()=>{
    examples[2].fire('click');await elements['movement-form'].fire('submit');
    assert.equal(elements.status.textContent,'NOT_FEASIBLE');assert.equal(elements.required.textContent,'150.00 Wh');
    assert.equal(elements['remaining-row'].hidden,true);assert.equal(elements.deficit.hidden,false);
  });
  await test('Compare wheeled fallback for insufficient flying battery',async()=>{
    await elements.compare.fire('click');
    assert.equal(elements['comparison-content'].children[1].children[2].textContent,'FEASIBLE');
    assert.match(elements['compare-note'].textContent,/Wheeled movement is feasible/);
  });
  await test('Input changes hide outdated assessment',async()=>{
    elements.dist.value='30';elements['movement-form'].fire('input');
    assert.equal(elements.result.hidden,true);assert.equal(elements.comparison.hidden,true);
  });
  await test('Clear returns to fresh form',async()=>{
    elements.clear.fire('click');assert.equal(elements.id.value,'');assert.equal(elements.dist.value,'');assert.equal(elements.wheeled.checked,true);assert.equal(elements.result.hidden,true);
  });
  fs.writeFileSync(path.join(root,'INTERFACE_Test_Results.txt'),'Interface event-logic tests (Node DOM stubs + real Java HTTP server; not a visual browser test)\n\n'+results.join('\n')+'\n');
 }catch(e){console.error(e);process.exitCode=1}finally{server.kill()}
})();
