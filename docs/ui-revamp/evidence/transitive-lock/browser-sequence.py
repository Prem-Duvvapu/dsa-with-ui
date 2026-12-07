from pathlib import Path
from datetime import datetime,timezone
import json,hashlib,subprocess,socket,time,urllib.request,os,signal,sys
ROOT=Path('/home/prem/dsa-p8');OUT=Path(__file__).parent
JAR=ROOT/'backend/target/dsa-backend-1.0.0.jar';JAR_SHA='7ae5cc0a590d10773cc0cdfdcc37dad96d6fcc1dcbe3f1650f1bf6ceb95b5a51'
freeze=json.loads((OUT/'browser-freeze.json').read_text());processes={};child=None
state={'started':None,'pid':os.getpid(),'current':None,'phases':[],'services':{},'cleanup':[]}
def now():return datetime.now(timezone.utc).isoformat()
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def identities():return {n:digest(Path(n)) for n in freeze['files']}
def save():(OUT/'browser-sequence-status.json').write_text(json.dumps(state,indent=2)+'\n')
def interrupted(signum,frame):state['signal']={'number':signum,'at':now()};save();raise SystemExit(128+signum)
signal.signal(signal.SIGTERM,interrupted);signal.signal(signal.SIGINT,interrupted)
def free(port):
 with socket.socket() as probe:probe.settimeout(.2);return probe.connect_ex(('127.0.0.1',port))!=0
def start(name,cmd,cwd,port):
 assert free(port),f'Port{port} occupied; inspect owner'
 with (OUT/(name+'-server.log')).open('xb',buffering=0) as log:p=subprocess.Popen(cmd,cwd=cwd,stdout=log,stderr=subprocess.STDOUT,start_new_session=True)
 processes[name]=p;state['services'][name]={'pid':p.pid,'command':cmd,'cwd':str(cwd),'port':port,'started':now()};save()
 for attempt in range(120):
  assert p.poll() is None,f'{name} exited'
  try:
   url=f'http://127.0.0.1:{port}/api/problems/stats' if name=='backend' else f'http://127.0.0.1:{port}/'
   with urllib.request.urlopen(url,timeout=2) as response:raw=response.read();assert response.status==200
   if name=='backend':
    stats=json.loads(raw);assert stats['catalogued']==stats['traced']==431 and stats['untraced']==0 and not stats['duplicateIds'] and not stats['orphanedTracerIds'];state['stats']=stats
   state['services'][name]['ready']=now();save();return
  except Exception:
   if attempt==119:raise
   time.sleep(.25)
def stop(name):
 p=processes[name];s=state['services'][name]
 if p.poll() is None:
  proc=Path('/proc')/str(p.pid);cmd=(proc/'cmdline').read_bytes().replace(b'\0',b' ').decode();cwd=os.readlink(proc/'cwd')
  assert os.getpgid(p.pid)==p.pid and cwd==s['cwd'] and all(part in cmd for part in s['command']),(name,cmd,cwd)
  os.killpg(p.pid,signal.SIGTERM)
  try:p.wait(timeout=15)
  except subprocess.TimeoutExpired:os.killpg(p.pid,signal.SIGKILL);p.wait(timeout=5)
  state['cleanup'].append({'name':name,'pid':p.pid,'commandVerified':cmd.strip(),'cwdVerified':cwd,'exit':p.returncode,'stopped':now()})
 else:state['cleanup'].append({'name':name,'pid':p.pid,'alreadyTerminalExit':p.returncode})
 save()
 for attempt in range(40):
  if free(s['port']):return
  time.sleep(.1)
 raise AssertionError(f'Owned{name} port not free after stop')
def phase(name,cmd,env):
 global child
 assert identities()==freeze['files'] and digest(JAR)==JAR_SHA
 entry={'name':name,'command':cmd,'started':now()};state['current']=name;state['phases'].append(entry);save()
 with (OUT/(name+'.log')).open('xb',buffering=0) as log:
  child=subprocess.Popen(cmd,cwd=ROOT,env=env,stdout=log,stderr=subprocess.STDOUT,start_new_session=True);entry['pid']=child.pid;save()
  code=child.wait();child=None
 entry.update({'finished':now(),'exit':code,'jarUnchanged':digest(JAR)==JAR_SHA,'sourcesUnchanged':identities()==freeze['files']});save()
 assert code==0 and entry['jarUnchanged'] and entry['sourcesUnchanged'],f'{name} failed; preserve first receipt'
assert not (OUT/'browser-sequence-status.json').exists(),'Do not overwrite a prior sequence'
try:
 state['started']=now();assert identities()==freeze['files'] and digest(JAR)==JAR_SHA
 front=json.loads((OUT/'frontend-status-attempt2.json').read_text());assert front['testExit']==front['buildExit']==0 and front['sourceUnchanged'] and 'receivedSignal' not in front
 start('backend',['java','-jar','backend/target/dsa-backend-1.0.0.jar'],ROOT,8923)
 start('dev',['node','node_modules/vite/bin/vite.js','--host','127.0.0.1','--port','5180','--strictPort'],ROOT/'frontend',5180)
 phase('dev-smoke',['node',str(OUT/'dev-smoke.cjs')],dict(os.environ))
 stop('dev')
 start('preview',['node','node_modules/vite/bin/vite.js','preview','--host','127.0.0.1','--port','5180','--strictPort'],ROOT/'frontend',5180)
 env={**os.environ,'AUDIT_BASELINE_DIR':'/home/prem/validation/dsa-distinct-subsequences-dec07/after','AUDIT_REGISTRY_CLASSES':str(OUT/'registry-classes.json'),
      'AUDIT_JAR_PATH':str(JAR),'AUDIT_OUTPUT_DIR':str(OUT/'browser'),'PLAYWRIGHT_MODULE':'/home/prem/.npm/_npx/e41f203b7505f1fb/node_modules/playwright'}
 phase('preview-compatibility',['node','docs/ui-revamp/dp-approaches/long-tracing-compatibility.cjs'],env)
 state['status']='passed'
finally:
 if child is not None and child.poll() is None:
  assert os.getpgid(child.pid)==child.pid;os.killpg(child.pid,signal.SIGTERM)
  try:child.wait(timeout=15)
  except subprocess.TimeoutExpired:os.killpg(child.pid,signal.SIGKILL);child.wait(timeout=5)
 for name in reversed(list(processes)):
  if not any(x['name']==name for x in state['cleanup']):stop(name)
 state.update({'finished':now(),'current':None,'jarAfter':digest(JAR),'sourcesAfter':identities(),'portsFree':{str(p):free(p) for p in [8923,5180]}})
 state['passed']=state.get('status')=='passed' and 'signal' not in state and state['jarAfter']==JAR_SHA and state['sourcesAfter']==freeze['files'] and all(state['portsFree'].values());save()
 if not state['passed']:sys.exit(1)
print(json.dumps({'passed':state['passed'],'phases':state['phases'],'portsFree':state['portsFree']},indent=2))
