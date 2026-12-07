const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const {gunzipSync}=require('node:zlib');
const {pathToFileURL}=require('node:url');
const {createHash}=require('node:crypto');
const ROOT='/home/prem/dsa-p8', OUT=__dirname, BASE='http://127.0.0.1:5180';
const {chromium}=require('/home/prem/.npm/_npx/e41f203b7505f1fb/node_modules/playwright');
const WebSocket=require(path.join(ROOT,'frontend/node_modules/ws'));
const version=JSON.parse(fs.readFileSync(path.join(ROOT,'frontend/node_modules/ws/package.json'))).version;
const record=JSON.parse(gunzipSync(fs.readFileSync('/home/prem/validation/dsa-distinct-subsequences-dec07/after/distinct-subsequences__recursion__default__full.json.gz')));
const canonicalRecord=JSON.parse(gunzipSync(fs.readFileSync('/home/prem/validation/dsa-distinct-subsequences-dec07/after/distinct-subsequences__canonical__default__full.json.gz')));
const encoded=Buffer.from(JSON.stringify(record.response.resolvedInput)).toString('base64url');
const query=new URLSearchParams({approach:'recursion',input:encoded,view:'code',step:'3'});
const data={started:new Date().toISOString(),status:'running',scope:'Chromium dev smoke only; preview compatibility is separate',
  websocketLibraryVersion:version,libraryExecutions:[],workspaceExecutions:[],consoleErrors:[],pageErrors:[]};
function requests(page,list){
 const rows=new Map();
 page.on('request',r=>{const u=new URL(r.url());if(/^\/api\/problems\/[^/]+\/execute$/.test(u.pathname)){
  const row={id:list.length+1,method:r.method(),path:u.pathname+u.search,body:r.postData(),started:new Date().toISOString()};rows.set(r,row);list.push(row);
 }});
 page.on('response',async response=>{const row=rows.get(response.request());if(!row)return;row.status=response.status();
  try{const body=await response.json();Object.assign(row,{bodyProblemId:body.problemId,bodyApproachId:body.approachId,resolvedInput:body.resolvedInput,
   stepCount:body.stepCount,truncated:body.truncated,answer:body.steps?.at(-1)?.variables?.answer,
   sourceSha256:createHash('sha256').update(body.code).digest('hex'),bodyRead:true});}
  catch(error){row.bodyReadError=error.message;}
 });
 page.on('requestfinished',request=>{const row=rows.get(request);if(row){row.finished=true;row.finishedAt=new Date().toISOString();}});
 page.on('requestfailed',request=>{const row=rows.get(request);if(row){row.failed=request.failure()?.errorText??'Unknown request failure';row.failedAt=new Date().toISOString();}});
}
async function settleRequests(rows){
 const end=Date.now()+10000;
 while(Date.now()<end&&!rows.every(row=>row.failed||(row.finished&&row.bodyRead)))await new Promise(resolve=>setTimeout(resolve,20));
 assert(rows.every(row=>row.failed||(row.finished&&row.bodyRead)),'An execution request did not settle');
}
async function safe(page){assert(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth),'Page-wide overflow');}
async function init(context,theme){await context.addInitScript(theme=>{localStorage.setItem('dsa-ui:seenWelcome','true');localStorage.setItem('dsa-ui:theme',JSON.stringify(theme));},theme);}
function errors(page){page.on('pageerror',e=>data.pageErrors.push(e.message));page.on('console',m=>{if(m.type()==='error')data.consoleErrors.push(m.text());});}
async function ping(url){
 return new Promise((resolve,reject)=>{
  const socket=new WebSocket(url,'vite-hmr',{origin:BASE});
  const timer=setTimeout(()=>{socket.terminate();reject(Error('Dev WebSocket ping/pong deadline exceeded'));},10000);
  socket.once('error',e=>{clearTimeout(timer);socket.terminate();reject(e);});
  socket.once('open',()=>socket.ping('lock-package-smoke'));
  socket.once('pong',payload=>{try{assert.equal(payload.toString(),'lock-package-smoke');clearTimeout(timer);socket.close();resolve(true);}catch(e){clearTimeout(timer);socket.terminate();reject(e);}});
 });
}
(async()=>{
 assert.equal(version,'8.23.1');
 const browser=await chromium.launch();
 try{
  data.browserVersion=browser.version();
  const library=await browser.newContext({viewport:{width:1366,height:768},colorScheme:'light'});await init(library,'light');
  const page=await library.newPage();errors(page);requests(page,data.libraryExecutions);
  let hmrUrl=null,connected=false;
  page.on('websocket',socket=>{if(!hmrUrl)hmrUrl=socket.url();socket.on('framereceived',event=>{try{if(JSON.parse(event.payload).type==='connected')connected=true;}catch{}});});
  await page.goto(BASE+'/');
  const search=page.getByRole('textbox',{name:'Search algorithms',exact:true});await search.waitFor();
  const text='longest substring';await search.pressSequentially(text,{delay:0});
  await page.waitForFunction(text=>new URL(location.href).searchParams.get('q')===text,text);
  assert.equal(await search.inputValue(),text);assert(await page.locator('a[href="/problem/longest-substring-without-repeating"]').first().isVisible());
  assert.equal(data.libraryExecutions.length,0);await safe(page);
  const deadline=Date.now()+10000;while(!connected&&Date.now()<deadline)await new Promise(r=>setTimeout(r,50));
  assert(connected&&hmrUrl,'Vite HMR browser connection missing');
  data.devHmr={browserConnected:true,endpoint:{protocol:new URL(hmrUrl).protocol,host:new URL(hmrUrl).host,path:new URL(hmrUrl).pathname,queryRedacted:true},installedWsPingPong:await ping(hmrUrl),
   scope:'Browser connection/connected message and installed client control ping/pong only; no source-file update or hot replacement cycle was performed.'};
  data.library={query:text,inputRetained:true,urlRetained:true,matchingResultVisible:true,noExecution:true,noPageOverflow:true};
  await library.close();
  const workspace=await browser.newContext({viewport:{width:320,height:568},colorScheme:'dark'});await init(workspace,'dark');
  const problem=await workspace.newPage();errors(problem);requests(problem,data.workspaceExecutions);
  await require(path.join(ROOT,'docs/ui-revamp/evidence/pace-executions.cjs'))()(problem);
  const pending=problem.waitForResponse(r=>r.request().method()==='POST'&&new URL(r.url()).pathname==='/api/problems/distinct-subsequences/execute');
  await problem.goto(BASE+'/problem/distinct-subsequences?'+query.toString());
  const response=await pending;assert.equal(response.status(),200);const run=await response.json();
  const {decodeTrace}=await import(pathToFileURL(path.join(ROOT,'frontend/src/trace/decodeTrace.js')));
  const steps=decodeTrace(run);assert.equal(run.problemId,'distinct-subsequences');assert.equal(run.approachId,'recursion');assert.equal(run.truncated,false);
  assert.deepEqual(run.resolvedInput,record.response.resolvedInput);assert.equal(run.code,record.response.code);assert.equal(steps.at(-1).variables.answer,'4');
  const picker=problem.getByRole('combobox',{name:'Solution approach',exact:true});await picker.waitFor();await problem.waitForFunction(e=>!e.disabled,await picker.elementHandle());
  const slider=problem.getByRole('slider',{name:'Seek to step',exact:true});await problem.waitForFunction(e=>e.value==='2',await slider.elementHandle());
  await slider.fill(String(steps.length-1));await settleRequests(data.workspaceExecutions);
  for(const row of data.workspaceExecutions){
   const url=new URL(row.path,BASE);assert.equal(url.pathname,'/api/problems/distinct-subsequences/execute');
   assert(['GET','POST'].includes(row.method),'Unexpected execution method');
   if(row.method==='GET')assert([null,'canonical'].includes(url.searchParams.get('approach')),'Canonical GET selected a different approach');
   else assert.equal(url.searchParams.get('approach'),'recursion');
  }
  const gets=data.workspaceExecutions.filter(row=>row.method==='GET');
  const posts=data.workspaceExecutions.filter(row=>row.method==='POST');
  assert.equal(data.workspaceExecutions.length,gets.length+posts.length);
  assert(gets.length>=1&&gets.length<=2,'Unexpected canonical GET replay count');assert.equal(posts.length,1,'Restoration POST duplicated');
  const completedGets=gets.filter(row=>row.finished&&!row.failed);assert.equal(completedGets.length,1,'Exactly one canonical GET must finish');
  for(const row of [...completedGets,...posts]){
   assert.equal(row.status,200);assert.equal(row.finished,true);assert(!row.failed);assert.equal(row.bodyProblemId,'distinct-subsequences');assert.equal(row.truncated,false);
  }
  assert.equal(completedGets[0].bodyApproachId,'canonical');assert.equal(posts[0].bodyApproachId,'recursion');
  assert.deepEqual(completedGets[0].resolvedInput,canonicalRecord.response.resolvedInput);assert.equal(completedGets[0].answer,'3');
  assert.equal(completedGets[0].sourceSha256,createHash('sha256').update(canonicalRecord.response.code).digest('hex'));
  assert.deepEqual(JSON.parse(posts[0].body),record.response.resolvedInput);assert.equal(posts[0].answer,'4');
  assert.deepEqual(posts[0].resolvedInput,record.response.resolvedInput);assert.equal(posts[0].sourceSha256,createHash('sha256').update(run.code).digest('hex'));
  if(gets.length===2){const replay=gets.find(row=>row!==completedGets[0]);assert(replay.failed,'The extra StrictMode GET must fail/abort rather than also finish');assert(/abort|cancel/i.test(replay.failed),'The extra GET must be aborted/cancelled, not a generic network failure');assert(!replay.finished);}
  data.devReplayAccounting={canonicalGetAttempts:gets.length,completedCanonicalGets:1,restorationPosts:1,extraGetFailed:gets.length===2};
  const before=data.workspaceExecutions.length;
  await problem.getByRole('tab',{name:'Code walkthrough',exact:true}).click();
  const sourceButton=problem.getByRole('button',{name:'Source',exact:true});if(await sourceButton.isVisible())await sourceButton.click();
  const source=problem.getByRole('region',{name:'Java source',exact:true});await source.waitFor();
  const shown=await source.locator(':scope > div').evaluateAll(nodes=>nodes.map(n=>n.lastElementChild.textContent).join('\n'));assert.equal(shown,run.code);
  const font=await source.locator(':scope > div').first().evaluate(n=>getComputedStyle(n.lastElementChild).fontSize);assert.equal(font,'14px');
  await problem.getByRole('tab',{name:'Analysis',exact:true}).click();
  const answer=problem.getByRole('region',{name:'Variables'}).locator('dt').filter({hasText:/^answer$/}).locator('..').locator('dd');assert.equal(await answer.textContent(),'4');
  await problem.getByRole('tab',{name:'Playground',exact:true}).click();assert.equal(await slider.inputValue(),String(steps.length-1));
  assert.equal(data.workspaceExecutions.length,before);assert.equal(await problem.locator('[data-recursion-diagram]').count(),1);await safe(problem);
  data.workspace={problemId:run.problemId,approachId:run.approachId,input:run.resolvedInput,answer:'4',stepCount:steps.length,
   restoredRequestedStep3:true,sourceMatches:true,sourceFont:font,codeAnalysisPlaygroundKeepStep:true,viewsDoNotExecute:true,onePrimaryCanvas:true,noPageOverflow:true};
  await workspace.close();assert.equal(data.workspaceExecutions.length,before,'Closing the workspace exposed a late execution');
  data.workspace.noLateExecutionAfterClose=true;assert.deepEqual(data.pageErrors,[]);assert.deepEqual(data.consoleErrors,[]);
  data.status='passed';data.exitCode=0;
 }catch(e){data.status='failed';data.exitCode=1;data.error=e.stack;throw e;}
 finally{await browser.close();data.finished=new Date().toISOString();fs.writeFileSync(path.join(OUT,'dev-smoke.json'),JSON.stringify(data,null,2)+'\n');}
})().catch(e=>{console.error(e);process.exitCode=1;});
