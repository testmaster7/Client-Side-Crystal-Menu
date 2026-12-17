import zipfile,sys,re,os
os.chdir(sys.argv[1])
classes={};members={}
for l in zipfile.ZipFile('i.jar').read('mappings/mappings.tiny').decode().splitlines():
 a=l.strip().split('\t')
 if a[0]=='c': owner=a[1]; classes[owner]=a[2]
 elif a[0] in ['f','m']:members[owner,a[2],a[1]]=a[3]
lines=open('map').read().splitlines()
names={a.split(' -> ')[0]:a.split(' -> ')[1][:-1] for a in lines if not a.startswith((' ','#'))}
def desc(n):
 if n.endswith('[]'):return '['+desc(n[:-2])
 return dict(zip('void int double float byte short long boolean char'.split(),'VIDFBSJZC')).get(n,'L'+names.get(n,n.replace('.','/'))+';')
with open('map.tiny','w') as f:
 def put(*a):print(*a,sep='\t',file=f)
 put('tiny',2,0,'official','named','intermediary')
 for l in lines:
  if l.startswith('#'):continue
  if not l.startswith(' '):
   n=l.split(' ')[0];owner=names[n];put('c',owner,n.replace('.','/'),classes.get(owner,owner));continue
  left,ob=l.strip().split(' -> ');ty,x=re.sub(r'^\d+:\d+:','',left).split(' ')
  if '(' in x:
   m,params=x[:-1].split('(');d='('+''.join(desc(p) for p in params.split(',') if p)+')'+desc(ty);k='m'
  else:m=x;d=desc(ty);k='f'
  put('',k,d,ob,m,members.get((owner,ob,d),ob))
