from pathlib import Path
import re,json,subprocess,xml.etree.ElementTree as E
root=Path(__file__).resolve().parent
repo=root.parents[2]
summary={}
for api in ['28','36','37.0']:
    raw=root/f'ci73-api-{api}-job.txt'
    s=re.sub(r'^\S+Z ','',raw.read_text(),flags=re.M)
    s=re.sub(r'\x1b\[[0-?]*[ -/]*[@-~]','',s)
    s=''.join(c for c in s if c in '\n\r\t' or ord(c)>=32)
    start=s.index('##[group]Run adb logcat -c')
    start=s.index('INSTRUMENTATION_STATUS:',start)
    end=s.index('\n',s.index('INSTRUMENTATION_CODE:',start))
    transcript=s[start:end+1]
    dest=root/f'ci73-api-{api}-device-tests.txt';dest.write_text(transcript)
    xml=root/f'TEST-ci73-api-{api}.xml'
    result=subprocess.run(['python',str(repo/'scripts/instrumentation-report.py'),str(dest),str(xml)],capture_output=True,text=True)
    r=E.parse(xml).getroot()
    summary[api]=dict(r.attrib)
    print(api,r.attrib)
    assert result.returncode==0,result.stderr
    assert {k:int(r.get(k,0))for k in ['tests','failures','errors','skipped']}==dict(tests=61,failures=0,errors=0,skipped=0)
    assert sum(c.get('classname','').endswith('.FullscreenOrientationTest')for c in r)==5
    for mode in [0,1]:assert transcript.count(f'FULLSCREEN_ORIENTATION: autoRotate={mode} completed; globalAutoStill={mode}')==5
    assert len(re.findall(r'^OK \(1 test\)$',s,re.M))==4,'Incomplete upgrade/replacement checks'
    for line in ['PASS: saved task restored Library after real background process termination','PASS: fresh launch after force-stop starts at Home']:assert line in s,line
    traces=[l for l in s.splitlines()if 'FULLSCREEN_ORIENTATION:' in l or 'SYSTEM_PIP_EXPAND:' in l or l.startswith('PASS:')or re.fullmatch(r'OK \(\d+ tests?\)',l)]
    (root/f'ci73-api-{api}-checkpoints-traces.txt').write_text('\n'.join(traces)+'\n')
    summary[api].update(upgrade_replacement_checkpoints=4,process_fresh_launch_outcomes=2,new_orientation_cases=5,rotation_setting_completed_loops=10)
(root/'ci73-execution-summary.json').write_text(json.dumps(summary,indent=2)+'\n')
print('All current Android gates passed strict raw-status/count/upgrade/restart/auto-rotate checks')
