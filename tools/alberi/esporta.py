exec(open('forme7.py').read().split("\nlista=[")[0])
import json, os
OUT='/home/claude/riccos-mod/src/main/resources/data/riccos/alberi/'
os.makedirs(OUT,exist_ok=True)
def asse(v,p):
    x,y,z=p
    if v.get((x,y+1,z))=='log' or v.get((x,y-1,z))=='log': return 'y'
    if v.get((x+1,y,z))=='log' or v.get((x-1,y,z))=='log': return 'x'
    if v.get((x,y,z+1))=='log' or v.get((x,y,z-1))=='log': return 'z'
    return 'y'
def salva(n,v):
    righe=[]
    for p,t in sorted(v.items()):
        k={'log':'L'+asse(v,p),'leaves':'F','fiori':'G'}[t]
        righe.append([p[0],p[1],p[2],k])
    json.dump(righe,open(OUT+n+'.json','w'),separators=(',',':'))
    return len(righe)
tot={}
for k in range(4): tot[f'jacaranda_{k}']=salva(f'jacaranda_{k}',jacaranda(k))
tot['beech_0']=salva('beech_0',faggio3(0)); tot['beech_1']=salva('beech_1',faggio3(1)); tot['beech_2']=salva('beech_2',faggio4(0))
for k in range(4): tot[f'palo_verde_{k}']=salva(f'palo_verde_{k}',misto(paloverde2(k),random.Random(70+k)))
print(tot)
