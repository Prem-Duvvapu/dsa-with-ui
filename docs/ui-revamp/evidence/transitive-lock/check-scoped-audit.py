import json,sys
from pathlib import Path
report=json.loads(Path(sys.argv[1]).read_text())
assert report['auditReportVersion']==2 and isinstance(report['vulnerabilities'],dict)
targets={'cross-spawn','nanoid','source-map-js','ws'}
remaining=sorted(targets.intersection(report['vulnerabilities']))
print(json.dumps({'targetedFindings':remaining,'wholeGraphRemaining':report['metadata']['vulnerabilities'],
                 'scope':'Only four targeted dependency entries; other findings remain release work'},indent=2))
raise SystemExit(1 if remaining else 0)
