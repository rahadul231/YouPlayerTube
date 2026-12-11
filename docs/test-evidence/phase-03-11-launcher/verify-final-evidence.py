"""Recheck saved execution evidence; never executes app tests or treats compilation as execution."""
from pathlib import Path
import re,subprocess,tempfile,xml.etree.ElementTree as E
root=Path(__file__).resolve().parent
repo=root.parents[2]
for api,artifact in [('28','ci75-api28-artifact'),('36','ci75-api36-artifact'),('37.0','ci74-api37-artifact')]:
    raw=root/f'final-api-{api}-device-tests.txt'
    with tempfile.TemporaryDirectory()as folder:
        xml=Path(folder)/'result.xml'
        subprocess.run(['python',str(repo/'scripts/instrumentation-report.py'),str(raw),str(xml)],check=True)
        r=E.parse(xml).getroot()
        assert {k:int(r.get(k,0))for k in ['tests','failures','errors','skipped']}==dict(tests=64,failures=0,errors=0,skipped=0)
        assert sum(c.get('classname','').endswith('.LauncherIconAndroidTest')for c in r)==3
    for name in ['baseline-prepare.txt','baseline-verify.txt','prepare.txt','verify.txt']:
        p=list((root/artifact).rglob(name));assert len(p)==1 and 'OK (1 test)'in p[0].read_text()
    traces=(root/f'final-api-{api}-checkpoints-traces.txt').read_text()
    for line in ['PASS: saved task restored Library after real background process termination','PASS: fresh launch after force-stop starts at Home']:assert line in traces
    text=raw.read_text();assert text.count('LAUNCHER_ICON:')==3
    if api=='28':assert 'themed-icon platform support N/A on API28' in text
    else:assert 'native API33+ monochrome loaded' in text
for group in ['control-v13','current-v14']:
    for n in [1,2,3]:
        path=list((root/'ci75-api36-artifact').rglob(f'{group}-{n}.txt'));assert len(path)==1
        with tempfile.TemporaryDirectory()as folder:
            xml=Path(folder)/'result.xml'
            subprocess.run(['python',str(repo/'scripts/instrumentation-report.py'),str(path[0]),str(xml)],check=True)
            r=E.parse(xml).getroot();assert {k:int(r.get(k,0))for k in ['tests','failures','errors','skipped']}==dict(tests=1,failures=0,errors=0,skipped=0)
print('Saved final evidence verified:64cases/platform +4upgrade+2restart;3current repetitions;3separate baseline controls.')
