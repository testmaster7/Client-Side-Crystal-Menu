from prepare import download as get
import json,concurrent.futures as cf,os,sys
import zipfile,glob
data=json.load(open(get('https://api.modrinth.com/v2/project/modmenu/version','deps/menu-versions.json')))
def download(v):
 os.makedirs('work/'+v+'/run/mods',exist_ok=True)
 a=[m for m in data if v in m['game_versions']]
 m=next((m for m in a if m['version_type']=='release'),a[0])
 p='deps/'+v+'/modmenu.jar';get(m['files'][0]['url'],p)
 with zipfile.ZipFile(p) as z,zipfile.ZipFile('work/'+v+'/run/mods/check.jar','w') as dest:
  dest.writestr('fabric.mod.json',json.dumps(dict(schemaVersion=1,id='menucheck',version='1.0.0',name='Test')))
  for f in z.namelist():
   if f.startswith('com/terraformersmc/modmenu/') and f.endswith('.class'):dest.writestr(f,z.read(f))
with cf.ThreadPoolExecutor(8) as t:list(t.map(download,sys.argv[1:]))
