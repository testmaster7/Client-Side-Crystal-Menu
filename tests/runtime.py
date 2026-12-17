from prepare import download as get
import os,json,concurrent.futures as cf
import sys
get("https://meta.fabricmc.net/v2/versions/loader/1.21.11/0.19.3/profile/json","deps/loader-profile.json")
urls={}
for a in json.load(open('deps/loader-profile.json'))['libraries']:
 g,n,v=a['name'].split(':');urls[n+'.jar']=a['url']+g.replace('.','/')+'/'+n+'/'+v+'/'+n+'-'+v+'.jar'
os.makedirs('deps/run',exist_ok=True)
with cf.ThreadPoolExecutor(10) as t:
 jobs=[t.submit(get,u,'deps/run/'+k) for k,u in urls.items()]
 for v in sys.argv[1:]:
  os.makedirs('deps/'+v+'/libs',exist_ok=True)
  for a in json.load(open('deps/'+v+'/v.json'))['libraries']:
   if 'native' in a['name'] and not a['name'].endswith('natives-linux'):continue
   d=a['downloads']['artifact'];jobs.append(t.submit(get,d['url'],'deps/'+v+'/libs/'+d['path'].split('/')[-1]))
 for f in cf.as_completed(jobs):
  if f.exception():print(f.exception())
