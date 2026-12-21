import json, os, shutil, glob, sys
sys.path.insert(0,'/tmp/q7'); import modello3d as M
from PIL import Image, ImageDraw
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
T=R+'textures/block/zz_prova/'; Md=R+'models/block/zz_prova/'
os.makedirs(T,exist_ok=True); os.makedirs(Md,exist_ok=True)
for f in glob.glob('/tmp/funghi2/*.png'): shutil.copy(f,T+os.path.basename(f))
POS={1:[(2,3,True),(5,6,False)],2:[(3,11,False),(5,13,True),(1,14,False)],3:[(11,10,True),(14,13,False)],4:[(10,5,False),(13,2,True)]}
def fungo(x,z,grande,tipo):
    h={'gambesecche':3,'coprino':1,'ametista':2}[tipo]+(0 if grande else -1); h=max(1,h); c=1 if grande else 0.5
    if tipo=='gambesecche': c=0.5 if grande else 0
    el=[{"from":[x,0,z],"to":[x+1,h,z+1],"faces":{f:{"uv":[7,7,8,7+h],"texture":"#gambo"} for f in ("north","south","east","west")}}]
    a,b=x-c,x+1+c; e,g=z-c,z+1+c; w=b-a; ch=2 if tipo=='coprino' else 1
    el.append({"from":[a,h,e],"to":[b,h+ch,g],"faces":{"up":{"uv":[2,2,2+w,2+w],"texture":"#cappello"},"down":{"uv":[4,4,4+w,4+w],"texture":"#sotto"},
        **{f:{"uv":[2,6,2+w,6+ch],"texture":"#cappello"} for f in ("north","south","east","west")}}})
    return el
for t in ['gambesecche','coprino','ametista']:
    json.dump({"textures":{"cappello":f"riccos:block/zz_prova/{t}_cappello","sotto":f"riccos:block/zz_prova/{t}_sotto","gambo":f"riccos:block/zz_prova/{t}_gambo"},
               "elements":[e for k in range(1,5) for (x,z,gr) in POS[k] for e in fungo(x,z,gr,t)]},open(Md+f'{t}.json','w'))
m3=json.load(open(R+'models/block/fungo_mensola_3.json'))
for t in ['coda_tacchino','sulfureo','orecchione']:
    d=dict(m3); d['textures']={"t":f"riccos:block/zz_prova/{t}","particle":f"riccos:block/zz_prova/{t}"}; json.dump(d,open(Md+f'{t}.json','w'))
voci=[('1 Porcini','porcino','x'),('2 Amethyst Deceiver','ametista','x'),('3 Puffball','vescia','x'),
      ('4 Fairy Ring Carpet','gambesecche','m'),('5 Ink Cap Carpet','coprino','m'),('6 Amethyst Carpet','ametista','m'),
      ('7 Turkey Tail Shelf','coda_tacchino','m'),('8 Sulphur Shelf','sulfureo','m'),('9 Oyster Shelf','orecchione','m')]
c=Image.new('RGB',(3*320+20,3*330+10),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,ref,k) in enumerate(voci):
    cx,cy=10+(i%3)*320, 10+(i//3)*330
    if k=='x': r=Image.open(T+ref+'.png').convert('RGBA'); r=r.crop(r.getbbox())
    else: r=M.render('riccos:block/zz_prova/'+ref,yaw=-30 if i<6 else 145,pitch=30,S=60,W=60,H=48,ox=30,oy=34); r=r.crop(r.getbbox())
    s=min(280/r.size[0],270/r.size[1],18); r=r.resize((max(1,int(r.size[0]*s)),max(1,int(r.size[1]*s))),Image.NEAREST)
    c.paste(r,(cx+(300-r.size[0])//2,cy+(280-r.size[1])//2),r); d.text((cx,cy+295),n,fill='white')
c.save('/tmp/Funghi nuovi 2.png')
shutil.rmtree(T); shutil.rmtree(Md)
