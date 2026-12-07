from pathlib import Path
import gzip,hashlib,json,sys

OUT=Path(__file__).parent
BEFORE=Path('/home/prem/validation/dsa-long-tracing-dec01/before')
AFTER=OUT/'after'
old=json.loads((BEFORE/'manifest.json').read_text())
new=json.loads((AFTER/'manifest.json').read_text())
assert old['canonicalOwners']==new['canonicalOwners']==431
assert old['availableApproaches']==485 and new['availableApproaches']==487
assert new['executions']==974
def read(folder,key,meta):
    raw=gzip.decompress((folder/(key+'.json.gz')).read_bytes())
    assert len(raw)==meta['normalizedBytes'] and hashlib.sha256(raw).hexdigest()==meta['sha256'],key
    return json.loads(raw)
expected_additions={f'distinct-subsequences__{form}__{kind}__{encoding}'
    for form in ('recursion','memoization') for kind in ('default','alternate') for encoding in ('full','delta')}
assert set(new['records'])-set(old['records'])==expected_additions
assert not set(old['records'])-set(new['records'])
unchanged=[];intended=[]
for key,meta in old['records'].items():
    a=read(BEFORE,key,meta);b=read(AFTER,key,new['records'][key])
    if not key.startswith('distinct-subsequences__'):
        assert meta==new['records'][key] and a==b,key
        unchanged.append(key);continue
    assert a['annotatedSource']==b['annotatedSource'],key
    assert set(a)==set(b) and set(a['response'])==set(b['response']) and set(a['summary'])==set(b['summary'])
    response_changes={name for name in a['response'] if a['response'][name]!=b['response'][name]}
    summary_changes={name for name in a['summary'] if a['summary'][name]!=b['summary'][name]}
    assert response_changes=={'approachLabel','complexity'},(key,response_changes)
    assert summary_changes=={'label','summary','teaching','complexity'},(key,summary_changes)
    assert b['response']['approachLabel']==b['summary']['label']=='Tabulation'
    assert b['summary']['teaching'] and b['summary']['complexity']['timeComplexity']=='O(M * N)'
    assert b['summary']['complexity']['spaceComplexity']=='O(M * N)'
    intended.append({'key':key,'responseChanges':sorted(response_changes),'summaryChanges':sorted(summary_changes),
        'canonicalStepsCodeInputAnchorsSpecExamplesAndAnnotatedSourceUnchanged':True})
for key in expected_additions:
    d=read(AFTER,key,new['records'][key]);assert d['response']['truncated'] is False
    assert d['response']['stepCount']>0 and new['records'][key]['normalizedBytes']<2_000_000
assert len(unchanged)==1936 and len(intended)==4 and len(new['records'])==1948
report={'passed':True,'baseline':'Merged #244; its captured before/after1,940 payloads were identical',
    'beforeManifestSha256':hashlib.sha256((BEFORE/'manifest.json').read_bytes()).hexdigest(),
    'afterManifestSha256':hashlib.sha256((AFTER/'manifest.json').read_bytes()).hexdigest(),
    'cataloguedOwners':431,'beforeApproaches':485,'afterApproaches':487,
    'beforePayloads':1940,'afterPayloads':1948,'unrelatedPayloadsByteIdentical':len(unchanged),
    'intendedCanonicalPresentationChanges':intended,'newAlternativePayloads':sorted(expected_additions),
    'scope':'Canonical runtime/source/spec/examples/anchors preserved; corrected metadata and new teaching/Tabulation label expected. Authored statement constraint is separate from this summaryView snapshot and tested at detail HTTP boundary.'}
(OUT/'registry-preservation.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps({k:v for k,v in report.items() if k not in ('intendedCanonicalPresentationChanges','newAlternativePayloads')},indent=2))
