from pathlib import Path
import json,math
OUT=Path('/home/prem/validation/dsa-edit-distance-preflight-nov19')
def calls(m,n):
    c=[[1]*(n+1) for _ in range(m+1)]
    for i in range(1,m+1):
        for j in range(1,n+1):c[i][j]=1+c[i-1][j]+c[i][j-1]+c[i-1][j-1]
    return c[m][n]
def string_cost(s):
    if s is None:return 4
    total=0
    for c in str(s):
        code=ord(c)
        if c in '"\\\b\f\n\r\t':total+=2
        elif code<32:total+=6
        elif code<=127:total+=1
        else:total+=6 if code<=65535 else 12
    return total
def upper(m,n):
    c=3*m*n+1;e=3*c+m*n+2
    variables={'event':'cache-hit','state':f'i={m},j={n}','calls':str(c),'cacheHits':str(c),'stateEvaluations':str((m+1)*(n+1)),'computedStates':str((m+1)*(n+1)),'callId':str(c),'value':str(max(m,n)),'answer':str(max(m,n))}
    var=sum(string_cost(k)+string_cost(v)+8 for k,v in variables.items())
    labels=sum(string_cost('i='+str(i))+4 for i in range(m+1))+sum(string_cost('j='+str(j))+4 for j in range(n+1))
    table=36+labels+2*(m+1)+34*(m+1)*(n+1)+16
    frame=f'edit(i={m},j={n}) #{c}'
    stack=(m+n)*(string_cost(frame)+4)
    per=240+512+var+table+stack
    return {'memoCallsBound':c,'memoEventsBound':e,'cells':(m+1)*(n+1),'upperPerStepEstimate':per,'upperAllEventsEstimate':per*e,'under2MB':per*e<2_000_000}
def model(m,n, memo):
    a='a'*m;b='b'*n;cache={};stack=[];counts={'calls':0,'hits':0,'evals':0};computed=set();steps=[]
    rows=['i='+str(i) for i in range(m+1)];cols=['j='+str(j) for j in range(n+1)]
    def emit(event,i,j,call=-1,value=None,desc=''):
        variables={'event':event,'state':f'i={i},j={j}','calls':str(counts['calls']),'cacheHits':str(counts['hits']),'stateEvaluations':str(counts['evals']),'computedStates':str(len(computed))}
        if call>=0:variables['callId']=str(call)
        if value is not None:variables['value']=str(value)
        if event=='done':variables['answer']=str(value)
        cost=240+string_cost(desc)+sum(string_cost(k)+string_cost(v)+8 for k,v in variables.items())
        cost+=sum(string_cost(f)+4 for f in stack)
        if memo:
            cost+=36+sum(string_cost(v)+4 for v in rows+cols)+2*(m+1)+16
            for r in range(m+1):
                for c in range(n+1):
                    val=cache.get((r,c));state='void' if val is None else 'read' if (r,c)==(i,j) and event=='cache-hit' else 'probe' if (r,c)==(i,j) and event in ('base','store') else 'known'
                    cost+=24+string_cost('·' if val is None else str(val))+string_cost(state)
        assert len(desc)<=256 and all(32<=ord(c)<127 for c in desc)
        steps.append(cost)
    def go(i,j):
        counts['calls']+=1;call=counts['calls'];state=f'i={i},j={j}';stack.append(f'edit({state}) #{call}')
        emit('enter',i,j,call,desc=f'Enter call {call}: {state}.')
        if memo and (i,j) in cache:
            value=cache[i,j];counts['hits']+=1;anchor='hit'
            emit('cache-hit',i,j,call,value,f'Reuse cached {state} = {value}; no children are expanded.')
        else:
            if i>0 and j>0:emit('branch',i,j,call,desc='Different final characters: evaluate replace, delete, and insert; add one to the minimum.')
            value=j if i==0 else i if j==0 else 1+min(go(i-1,j-1),go(i-1,j),go(i,j-1))
            counts['evals']+=1;computed.add((i,j))
            if memo:cache[i,j]=value
            base=i==0 or j==0;anchor='base' if base else 'combine';event='base' if base else 'store' if memo else 'combine'
            desc=('Base case: ' if base else 'Combine returned dependencies: ')+f'{state} = {value}'+('. Store this known value, including zero.' if memo else '. No result is cached.')
            emit(event,i,j,call,value,desc)
        stack.pop();emit('return',i,j,call,value,f'Call {call} returns {value}; its frame has left the stack.')
        return value
    emit('start',m,n,desc='Find the edit distance between these prefixes; empty prefixes cost their remaining length.')
    answer=go(m,n);emit('done',m,n,value=answer,desc=f'All calls returned. Answer = {answer}.')
    return {'answer':answer,'calls':counts['calls'],'hits':counts['hits'],'evaluations':counts['evals'],'events':len(steps),'estimatedBytes':sum(steps),'maxStepEstimate':max(steps),'underEmitterBudget':sum(steps)<=2_000_000}
rows=[]
for m,n in [(1,1),(2,2),(3,3),(4,4),(5,3),(5,5),(7,7),(8,8),(9,9)]:
    c=calls(m,n);inner=(c-1)//3;rec={'calls':c,'branchEvents':inner,'events':3*c+inner+2}
    row={'m':m,'n':n,'allMismatchRecursion':rec,'allMismatchMemo':model(m,n,True),'conservativeMemo':upper(m,n)}
    if max(m,n)<=5:row['recursionEstimate']=model(m,n,False)
    rows.append(row)
(OUT/'arithmetic.json').write_text(json.dumps({'basis':'Independent proposed-shape arithmetic and StepEmitter accounting model; no production tracer, HTTP or JVM execution','childOrder':'replace diagonal, delete from source, insert into source','function':'edit; state i=/j=; no extra variables or structures','boundsNarration':'Conservative upper bound permits256printableASCIIcharacters, charging512JSON-content bytes; model uses exact stated printableASCII sentences','rows':rows},indent=2)+'\n')
for r in rows:print(r['m'],r['n'],'rec',r['allMismatchRecursion']['calls'],r['allMismatchRecursion']['events'],'memo',r['allMismatchMemo']['calls'],r['allMismatchMemo']['events'],'modelbytes',r['allMismatchMemo']['estimatedBytes'],'upper',r['conservativeMemo']['upperAllEventsEstimate'])
