const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = process.env.DP_INVENTORY_BASELINE === '1'
  ? require('node:child_process').execFileSync('git',['show','HEAD:docs/ui-revamp/dp-approaches/refresh-inventory.cjs'],{cwd:__dirname,encoding:'utf8'})
  : fs.readFileSync(path.join(__dirname,'refresh-inventory.cjs'),'utf8');
const script = source.split('(async () => {')[0];
function documents() {
  const docs={'comparison-results.json':{realBackend:true,servedBuild:{assets:['/assets/real.js','/assets/real.css']},
    rows:['chromium','firefox'].flatMap(engine=>[[390,'dark'],[1366,'light']].map(([width,theme])=>({
      problemId:'test-problem',engine,width,theme,passed:true,noUnsolicitedExecution:true,
      sameCommittedInput:true,nativeKeyboardActivation:true,independentSliders:true,mainDraftStepAndLinkRetained:true
    })))}};
  for(const [name,engine,zoom,sizes] of [
    ['chromium-standard-zoom1','chromium',1,[[320,568],[390,844],[768,1024],[1366,768],[1440,900]]],
    ['firefox-standard-zoom1','firefox',1,[[390,844],[1366,768]]],
    ['chromium-standard-zoom2','chromium',2,[[640,1136],[1366,768]]],
    ['chromium-maximum-zoom1','chromium',1,[[320,568],[1366,768]]],
    ['firefox-maximum-zoom1','firefox',1,[[320,568],[1366,768]]]
  ]) docs[name+'.json']={realBackend:true,buildMode:'production-preview',engine,
    servedBuild:{assets:['/assets/real.js','/assets/real.css']},
    rows:sizes.flatMap(([width,height])=>['light','dark'].flatMap(theme=>(name.includes('maximum')?['recursion','memoization']:['recursion']).map(initial=>({
      problemId:'test-problem',width,height,theme,initial,nativeZoom:zoom,noOverflowOrErrors:true,
      allCallsRenderedAndRootVisible:true,memoCellsRendered:true,allThreeExecuted:true,
      inputAndStepRestored:true,viewsDoNotExecute:true,refusalPreservesRunAndDraft:true
    }))))};
  return docs;
}
function verified(docs, folder='linear-grid', problemId='test-problem') {
  const exists=file=>path.dirname(file)===path.join(__dirname,folder)&&Object.hasOwn(docs,path.basename(file));
  const context={__dirname,process:{env:{}},require:name=>name==='fs'?{
    existsSync:exists,
    readFileSync:file=>{assert(exists(file),'Wrong evidence folder');return JSON.stringify(docs[path.basename(file)]);}
  }:require(name)};
  vm.runInNewContext(script+`\nresult = linearGridCandidateUiVerified(${JSON.stringify(problemId)}, ${JSON.stringify(folder)});`,context);
  return context.result;
}
test('only a complete per-problem same-build matrix can advance a DP candidate',()=>assert.equal(verified(documents()),true));
test('missing or incomplete manifests cannot certify a candidate',()=>{
  const missing=documents();delete missing['firefox-maximum-zoom1.json'];assert.equal(verified(missing),false);
  const partial=documents();partial['chromium-standard-zoom1.json'].rows.pop();assert.equal(verified(partial),false);
  const noComparison=documents();delete noComparison['comparison-results.json'];assert.equal(verified(noComparison),false);
});
test('circular/activity/obstacles use the same complete per-problem gate',()=>{
  const docs=documents();
  for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='house-robber-2';row.rootCount=2;row.allStateCoordinatesVisible=true;}
  const check=()=>verified(docs,'circular-activity-obstacles','house-robber-2');
  assert.equal(check(),true);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=1;assert.equal(check(),false);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=2;
  docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=false;assert.equal(check(),false);
  docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=true;
  docs['firefox-maximum-zoom1.json'].rows.pop();assert.equal(check(),false);
});
test('independent circular, schedule and obstacle references include zero and endpoint controls',()=>{
  const {cases,oracle}=require('./circular-activity-obstacles-cases.cjs');
  for(const c of cases){assert.equal(String(oracle(c.id,c.input)),c.answer);assert.equal(oracle(c.id,c.zero),0);}
  assert.equal(oracle('house-robber-2',{nums:[2,7]}),7);
  assert.equal(oracle('house-robber-2',{nums:[9,1,1,9]}),10);
  assert.equal(oracle('ninjas-training',{points:[[1,0,0],[1,0,0]]}),1);
  assert.equal(oracle('unique-paths-2',{grid:[[0]]}),1);
  assert.equal(oracle('unique-paths-2',{grid:[[0,0],[0,1]]}),0);
  assert.throws(()=>oracle('unwritten-problem',{}),/No independent reference/);
});
test('an unknown evidence profile is refused instead of borrowing another family',()=>{
  const result=require('node:child_process').spawnSync(process.execPath,['-e','require("./dp-audit-profile.cjs")'],
    {cwd:__dirname,env:{...process.env,DP_AUDIT_FAMILY:'unknown-family'},encoding:'utf8'});
  assert.notEqual(result.status,0);assert.match(result.stderr,/Unknown DP evidence profile/);
});
test('authored matrix comparison edits materially change the independent answer',()=>{
  for(const family of ['circular-activity-obstacles','falling-triangle']){
  const {cases,oracle}=require(`./${family}-cases.cjs`);
  for(const c of cases.filter(c=>c.input.points||c.input.grid||c.field)){
    const edited=structuredClone(c.input),key=c.field??(c.input.points?'points':'grid');
    const [row,col]=c.draftCell??[0,0];edited[key][row][col]++;
    assert.notEqual(String(oracle(c.id,edited)),c.answer);
  }
  }
});
test('signed path references preserve rectangular depth, negatives, zero and default answers',()=>{
  const {cases,oracle,maximum}=require('./falling-triangle-cases.cjs');
  for(const c of cases){assert.equal(String(oracle(c.id,c.input)),c.answer);assert.equal(oracle(c.id,c.zero),0);assert.equal(oracle(c.id,c.negative),-4);}
  assert.equal(oracle(cases[0].id,maximum(cases[0].id,'recursion')),-400);
  assert.equal(oracle(cases[1].id,maximum(cases[1].id,'recursion')),-700);
  for(const input of Object.values(cases[1].extra))assert.equal(oracle(cases[1].id,input),5);
  assert.throws(()=>oracle('unwritten',{}),/No independent reference/);
});
test('falling-path evidence requires every real endpoint root for each advertised size',()=>{
  const docs=documents();
  for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='minimum-falling-path-sum';row.rootCount=row.initial==='memoization'?8:6;row.allStateCoordinatesVisible=true;}
  const check=()=>verified(docs,'falling-triangle','minimum-falling-path-sum');
  assert.equal(check(),true);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=1;assert.equal(check(),false);
});
test('another problem, duplicate axes and a different production build cannot be borrowed',()=>{
  for(const mutate of [
    doc=>{doc.rows[0].problemId='other-problem';},
    doc=>{doc.rows[0]={...doc.rows[1]};},
    doc=>{doc.servedBuild.assets=['/assets/other.js','/assets/other.css'];}
  ]) {const docs=documents();mutate(docs['firefox-maximum-zoom1.json']);assert.equal(verified(docs),false);}
});
test('subset evidence requires actual roots and visible state coordinates',()=>{
  const docs=documents();
  for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='subset-sum-equal-target';row.rootCount=1;row.allStateCoordinatesVisible=true;}
  const check=()=>verified(docs,'subset-family','subset-sum-equal-target');
  assert.equal(check(),true);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=0;assert.equal(check(),false);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=1;
  docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=false;assert.equal(check(),false);
});
test('capacity evidence cannot certify absent roots or truncated state labels',()=>{
  for(const id of ['knapsack-01','unbounded-knapsack','rod-cutting-problem']){
    const docs=documents();
    for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId=id;row.rootCount=1;row.allStateCoordinatesVisible=true;}
    const check=()=>verified(docs,'capacity-family',id);
    assert.equal(check(),true);
    docs['firefox-maximum-zoom1.json'].rows[0].rootCount=0;assert.equal(check(),false);
    docs['firefox-maximum-zoom1.json'].rows[0].rootCount=1;
    docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=false;assert.equal(check(),false);
  }
});
test('incorrect zoom, missing proof and an incorrect engine are refused',()=>{
  for(const mutate of [
    doc=>{doc.rows[0].nativeZoom=1;},
    doc=>{doc.rows[0].refusalPreservesRunAndDraft=false;},
    doc=>{doc.engine='firefox';}
  ]) {const docs=documents();mutate(docs['chromium-standard-zoom2.json']);assert.equal(verified(docs),false);}
});
test('coin evidence cannot certify absent roots or clipped state coordinates',()=>{
  for(const id of ['minimum-coins-dp','coin-change-2']){
    const docs=documents();
    for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId=id;row.rootCount=1;row.allStateCoordinatesVisible=true;}
    const check=()=>verified(docs,'coin-family',id);
    assert.equal(check(),true);
    docs['firefox-maximum-zoom1.json'].rows[0].rootCount=0;assert.equal(check(),false);
    docs['firefox-maximum-zoom1.json'].rows[0].rootCount=1;
    docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=false;assert.equal(check(),false);
  }
});
function lcsDocuments(){
  const docs=documents();
  for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='longest-common-subsequence';row.rootCount=1;row.allStateCoordinatesVisible=true;}
  Object.assign(docs,require('./lcs-evidence-fixture.cjs')());
  return docs;
}
test('LCS evidence cannot certify missing roots or clipped prefix coordinates',()=>{
  const docs=lcsDocuments();
  const check=()=>verified(docs,'lcs','longest-common-subsequence');
  assert.equal(check(),true);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=0;assert.equal(check(),false);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=1;
  docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=false;assert.equal(check(),false);
});
test('LCS needs its own default restoration and long-string recovery evidence',()=>{
  const docs=lcsDocuments(),check=()=>verified(docs,'lcs','longest-common-subsequence');
  assert.equal(check(),true);
  docs['input-recovery-results.json'].rows[0].bareRecursiveLinkUsesOwnDefaults=false;assert.equal(check(),false);
  docs['input-recovery-results.json'].rows[0].bareRecursiveLinkUsesOwnDefaults=true;
  docs['input-recovery-results.json'].rows[0].longRetainedStringWarning=false;assert.equal(check(),false);
  docs['input-recovery-results.json'].rows[0].longRetainedStringWarning=true;
  delete docs['input-recovery-results.json'];assert.equal(check(),false);
});
test('LCS cannot advance without matching actual sampler/source/artifact proof',()=>{
  for(const mutate of [
    docs=>{delete docs['sampler-api-results.json'];},
    docs=>{docs['sampler-api-results.json'].rows[0].fullDeltaEqual=false;},
    docs=>{docs['sampler-api-results.json'].rows[0].expected=999;},
    docs=>{docs['input-recovery-results.json'].rows[0].sourceHash='f'.repeat(64);},
    docs=>{docs['input-recovery-results.json'].localPackage={...docs['input-recovery-results.json'].localPackage,sha256:'f'.repeat(64)};}
  ]){const docs=lcsDocuments();mutate(docs);assert.equal(verified(docs,'lcs','longest-common-subsequence'),false);}
});
test('LPS cannot borrow a complete generic matrix without its own API and string evidence',()=>{
  const docs=documents();
  for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='longest-palindromic-subsequence';row.rootCount=1;row.allStateCoordinatesVisible=true;}
  assert.equal(verified(docs,'lps','longest-palindromic-subsequence'),false);
});
test('LPS admits its complete one-field proof and still requires real roots and own navigation',()=>{
  const docs=documents();
  for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='longest-palindromic-subsequence';row.rootCount=1;row.allStateCoordinatesVisible=true;}
  Object.assign(docs,require('./lps-evidence-fixture.cjs')());
  const check=()=>verified(docs,'lps','longest-palindromic-subsequence');
  assert.equal(check(),true);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=0;assert.equal(check(),false);
  docs['firefox-maximum-zoom1.json'].rows[0].rootCount=1;
  docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=false;assert.equal(check(),false);
  docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=true;
  delete docs['navigation-results.json'];assert.equal(check(),false);
});
test('LCS cannot advance without its independently reviewed late-summary navigation proof',()=>{
  for(const mutate of [
    docs=>{delete docs['navigation-results.json'];},
    docs=>{docs['navigation-results.json'].rows[0].coldCanonicalSummaryCannotSupplyUnknownRecursiveEditor=false;},
    docs=>{docs['navigation-results.json'].rows[0].coldNoInputResetRetiresOldDraftBeforeLateEdits=false;},
    docs=>{docs['navigation-results.json'].screenshots[0].inspected=false;},
    docs=>{docs['navigation-results.json'].servedBuild.assets=['/assets/old.js','/assets/old.css'];}
  ]){
    const docs=lcsDocuments();assert.equal(verified(docs,'lcs','longest-common-subsequence'),true);
    mutate(docs);assert.equal(verified(docs,'lcs','longest-common-subsequence'),false);
  }
});
test('independent references match authored examples and zero/base/boundary controls',()=>{
  const {cases,oracle}=require('./linear-grid-cases.cjs');
  for(const c of cases)assert.equal(String(oracle(c.id,c.input)),c.answer);
  assert.equal(oracle('grid-unique-paths',{rows:1,cols:8}),1);
  assert.equal(oracle('grid-unique-paths',{rows:8,cols:8}),3432);
  assert.equal(oracle('max-sum-non-adjacent',{nums:[0,0,0]}),0);
  assert.equal(oracle('max-sum-non-adjacent',{nums:[5,1,5]}),10);
  assert.equal(oracle('frog-jump-k-distance',{heights:[0,999,0],k:2}),0);
  assert.equal(oracle('frog-jump-k-distance',{heights:[0,999,0],k:1}),1998);
});
test('Edit Distance cannot borrow a complete generic matrix without its own API and string evidence',()=>{
  const docs=documents();
  for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='edit-distance';row.rootCount=1;row.allStateCoordinatesVisible=true;}
  assert.equal(verified(docs,'edit-distance','edit-distance'),false);
});
test('Edit Distance admits only its complete same-build own proof with real roots and navigation',()=>{
  const complete=()=>{
    const docs=documents();
    for(const doc of Object.values(docs))for(const row of doc.rows){row.problemId='edit-distance';row.rootCount=1;row.allStateCoordinatesVisible=true;}
    Object.assign(docs,require('./edit-distance-evidence-fixture.cjs')());return docs;
  };
  const check=docs=>verified(docs,'edit-distance','edit-distance');
  assert.equal(check(complete()),true);
  for(const mutate of [
    docs=>{delete docs['navigation-results.json'];},
    docs=>{delete docs['sampler-api-results.json'];},
    docs=>{delete docs['api-results.json'];},
    docs=>{delete docs['input-recovery-results.json'];},
    docs=>{docs['firefox-maximum-zoom1.json'].rows[0].rootCount=0;},
    docs=>{docs['firefox-maximum-zoom1.json'].rows[0].allStateCoordinatesVisible=false;},
    docs=>{docs['navigation-results.json'].rows[0].reverseCanonicalEmptyMapResetsDirtyDraft=false;},
    docs=>{docs['input-recovery-results.json'].rows[0].canonicalAlternateRetainedWhenMemoSelected=false;}
  ]) {const docs=complete();mutate(docs);assert.equal(check(docs),false);}
});
function mandatoryOwners(){
  return ['lcs','lps','edit-distance'].flatMap(folder=>require(`./${folder}-cases.cjs`).cases.map(candidate=>({id:candidate.id,folder})));
}
function writtenStatus(problemId,{legacy=false,own=false,pilot=false,teaching=false}={}){
  const context={__dirname,process:{env:{}},require};
  vm.runInNewContext(script,context);
  const legacyCalls=[],ownCalls=[],profile=mandatoryOwners().find(candidate=>candidate.id===problemId);
  Object.assign(context,{detail:{approaches:[{},{}]},problem:{id:problemId},verifiedPilot:pilot,
    verifiedTeachingComparison:teaching,reviewed:new Map([[problemId,{plannedForms:['recursion','memoization','tabulation']}]]),
    candidateUiVerified:id=>{legacyCalls.push(['legacy',id]);return legacy;},
    requestedCandidateUiVerified:id=>{legacyCalls.push(['requested',id]);return legacy;},
    linearGridCandidateUiVerified:(id,folder)=>{ownCalls.push([id,folder]);return Boolean(profile&&id===profile.id&&folder===profile.folder&&own);}});
  const start=source.indexOf('alternativeStatus:')+'alternativeStatus:'.length;
  const end=source.indexOf(',\n      alternativeSafetyBounds:',start);
  assert(start>0&&end>start);
  vm.runInNewContext('result='+source.slice(start,end),context);
  return {status:context.result,legacyCalls,ownCalls};
}
test('Edit Distance status writer actually invokes its own completed-proof gate',()=>{
  const result=writtenStatus('edit-distance',{own:true});
  assert.equal(result.status,'backend-and-UI-candidate-verified; family rollout pending');
  assert(result.ownCalls.some(([id,folder])=>id==='edit-distance'&&folder==='edit-distance'));
});
for(const {id,folder} of mandatoryOwners()){
  test(`${folder} mandatory own proof cannot be bypassed by a successful legacy gate`,()=>{
    const result=writtenStatus(id,{legacy:true,own:false});
    assert.equal(result.status,'backend-pilot; UI pending');
    assert.deepEqual(result.legacyCalls,[]);
    assert.deepEqual(result.ownCalls,[[id,folder]]);
  });
  test(`${folder} complete own proof admits without consulting legacy gates`,()=>{
    const result=writtenStatus(id,{legacy:true,own:true});
    assert.equal(result.status,'backend-and-UI-candidate-verified; family rollout pending');
    assert.deepEqual(result.legacyCalls,[]);
    assert.deepEqual(result.ownCalls,[[id,folder]]);
  });
}
test('unrelated owners retain their existing generic fallback behavior',()=>{
  assert.equal(writtenStatus('frog-jump',{legacy:true}).status,'backend-and-UI-candidate-verified; family rollout pending');
  assert.equal(writtenStatus('frog-jump').status,'backend-pilot; UI pending');
});
test('the existing climbing-stairs pilot branches retain precedence',()=>{
  const teaching=writtenStatus('climbing-stairs',{pilot:true,teaching:true});
  assert.equal(teaching.status,'backend-and-UI-teaching-comparison-pilot-verified; family rollout pending');
  assert.deepEqual(teaching.legacyCalls,[]);assert.deepEqual(teaching.ownCalls,[]);
  assert.equal(writtenStatus('climbing-stairs',{pilot:true}).status,'backend-and-UI-pilot-verified; family rollout pending');
});
