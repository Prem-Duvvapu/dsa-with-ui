from pathlib import Path
import hashlib,itertools,json,math,random,subprocess,tempfile,datetime

ROOT=Path('/home/prem/dsa-p8');OUT=Path(__file__).parent
def oracle(source,target):
    # Count source position combinations directly, never the prefix recurrence.
    return sum(''.join(source[i] for i in indices)==target
               for indices in itertools.combinations(range(len(source)),len(target)))

small=[''.join(p) for n in range(5) for p in itertools.product('ab',repeat=n)]
pairs={(a,b) for a in small for b in small}
rng=random.Random(1151207)
for _ in range(180):
    pairs.add((''.join(rng.choice('abc') for _ in range(rng.randint(0,12))),
               ''.join(rng.choice('abc') for _ in range(rng.randint(0,10)))))
pairs.update([('ababa','aba'),('aaaaaa','aaa'),('rabbbit','rabbit'),('babgbag','bag'),
              ('a'*6,'a'*10),('a'*10,'a'*9),('a'*12,'a'*6),('a'*12,'a'*10),
              ('b'*12,'a'*10),('',''),('abc',''),('','abc')])
expected={pair:oracle(*pair) for pair in pairs}
reports=[]
for form in ['recursion','memoization','canonical']:
    source_path=ROOT/('backend/src/main/resources/solutions/dp/distinct-subsequences.java' if form=='canonical'
        else f'backend/src/main/resources/solutions/dp-approaches/distinct-subsequences/{form}.java')
    raw=source_path.read_bytes();digest=hashlib.sha256(raw).hexdigest()
    # Complete exact source: comments retained; no helper, enclosing-class or method injection.
    selected=sorted(pair for pair in pairs if form!='recursion' or len(pair[0])<=10)
    stress=[]
    if form!='recursion':
        stress=[('a'*50,'a'*25,math.comb(50,25)),('a'*60,'a'*30,math.comb(60,30)),
                ('a'*66,'a'*33,math.comb(66,33))]
    rows=[(a,b,expected[a,b]) for a,b in selected]+stress
    with tempfile.TemporaryDirectory(prefix='distinct-independent-') as temp:
        folder=Path(temp);(folder/'Solution.java').write_bytes(raw)
        (folder/'cases.tsv').write_text(''.join(f'{a}\t{b}\t{answer}\n' for a,b,answer in rows))
        (folder/'Probe.java').write_text('''import java.nio.file.*;
public class Probe {
  public static void main(String[] args) throws Exception {
    if (Solution.class.getMethod("solve",String.class,String.class).getReturnType()!=long.class)
      throw new AssertionError("Public count contract must remain long");
    Solution solution=new Solution(); int count=0;
    for (String line:Files.readAllLines(Path.of(args[0]))) {
      String[] fields=line.split("\\t",-1);long expected=Long.parseLong(fields[2]);
      long actual=solution.solve(fields[0],fields[1]);
      if (actual!=expected) throw new AssertionError(fields[0]+"/"+fields[1]+": "+actual+" expected "+expected);
      count++;
    }
    System.out.println(count+" exact source cases passed");
  }
}''')
        compile=subprocess.run(['javac','--release','17','-classpath',str(folder),'-d',str(folder),
                    str(folder/'Solution.java'),str(folder/'Probe.java')],capture_output=True,text=True)
        (OUT/f'source-{form}-compile.log').write_text(compile.stdout+compile.stderr)
        assert compile.returncode==0,compile.stderr
        result=subprocess.run(['java','-cp',str(folder),'Probe',str(folder/'cases.tsv')],capture_output=True,text=True)
        (OUT/f'source-{form}-run.log').write_text(result.stdout+result.stderr)
        assert result.returncode==0,result.stderr
    assert hashlib.sha256(source_path.read_bytes()).hexdigest()==digest,'Source changed during proof'
    reports.append({'form':form,'sourcePath':str(source_path.relative_to(ROOT)),'sha256':digest,
                    'context':'Exact complete public Solution resource, Java17, no project helper or class injection',
                    'combinationOracleCases':len(selected),'arithmeticStressCases':len(stress),
                    'includesEmptySourceAndTarget':True,'publicReturnType':'long','result':result.stdout.strip(),
                    'scope':'Position-combination oracle; extra binomial stress is outside UI and official signed32 final-answer domain, not an input-limit or arbitrary1000-character certification.'})
    print(form,result.stdout.strip(),flush=True)
(OUT/'independent-source-proof.json').write_text(json.dumps({'generated':datetime.datetime.now(datetime.timezone.utc).isoformat(),
    'oracle':'Direct enumeration of fixed-length source position combinations; selected repeated-a stress uses exact Python math.comb',
    'reports':reports},indent=2)+'\n')
