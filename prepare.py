"""Prepare official game clients, development mappings and compile classpath."""
import concurrent.futures, hashlib, json, subprocess, zipfile, sys
from pathlib import Path
root=Path('deps')
def download(url,p,sha=None):
 p=Path(p)
 p.parent.mkdir(parents=True,exist_ok=True)
 if not p.exists() or (sha and hashlib.sha1(p.read_bytes()).hexdigest()!=sha):
  tmp=p.with_suffix(p.suffix+'.tmp')
  subprocess.run(['curl','-fsSL','--retry','3',url,'-o',tmp],check=True)
  if sha and hashlib.sha1(tmp.read_bytes()).hexdigest()!=sha: raise RuntimeError('Checksum mismatch for '+url)
  tmp.replace(p)
 return p

def official(obj,p): return download(obj['url'],p,obj['sha1'])
def prepare(v):
 d=root/v
 info=json.loads(official(index[v],d/'v.json').read_text())
 official(info['downloads']['client'],d/'mc.jar')
 if v.startswith('1.'):
  official(info['downloads']['client_mappings'],d/'map')
  download(f'https://maven.fabricmc.net/net/fabricmc/intermediary/{v}/intermediary-{v}-v2.jar',d/'i.jar')
  if not (d/'named.jar').exists(): subprocess.run(['bash','remap.sh',d],check=True)

if __name__=='__main__':
 index={m['id']:m for m in json.loads(download('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json',root/'manifest.json').read_text())['versions']}
 download('https://maven.fabricmc.net/net/fabricmc/tiny-remapper/0.12.2/tiny-remapper-0.12.2-fat.jar',root/'tr.jar')
 lib=root/'lib'
 for key,url in json.load(open('libraries.json')).items():download(url,lib/(key+'.jar'))
 with zipfile.ZipFile(lib/'loader.jar') as z:
  (lib/'extras.jar').write_bytes(z.read(next(n for n in z.namelist() if 'mixinextras-fabric-' in n)))
 with concurrent.futures.ThreadPoolExecutor(2) as pool:list(pool.map(prepare,sys.argv[1:]))
