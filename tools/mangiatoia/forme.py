"""Abbeveratoio e mangiatoia collegabili in 4 direzioni (dritti, a L, a T, a croce).
Ogni stato è fatto di pezzi disegnati verso nord e girati dal blockstate (y 0/90/180/270):
centro, braccio (lato collegato), parete (lato chiuso), angolo. I pezzi non si sovrappongono mai sulla stessa faccia."""
import json,os,glob,math
R=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../src/main/resources')
A=R+'/assets/riccos'
def w(p,o):
    os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w'),indent=1)
def el(f,t,tex,rot=None):
    e={'from':[round(v,3) for v in f],'to':[round(v,3) for v in t],'faces':{}}
    for n in ('north','south','east','west','up','down'):
        tx=tex.get(n) if isinstance(tex,dict) else tex
        if tx: e['faces'][n]={'texture':tx}
    if rot: e['rotation']=rot
    return e
def gira(e,k):
    """quarto di giro in senso orario visto dall'alto, k volte (come y:90 del blockstate)"""
    e=json.loads(json.dumps(e))
    for _ in range(k):
        (x0,y0,z0),(x1,y1,z1)=e['from'],e['to']
        e['from']=[16-z1,y0,x0]; e['to']=[16-z0,y1,x1]
        mp={'north':'east','east':'south','south':'west','west':'north','up':'up','down':'down'}
        e['faces']={mp[n]:f for n,f in e['faces'].items()}
        if 'rotation' in e:
            r=e['rotation']; ox,oy,oz=r['origin']; r['origin']=[16-oz,oy,ox]
            if r['axis']=='x': r['axis']='z'
            elif r['axis']=='z': r['axis']='x'; r['angle']=-r['angle']
    return e
DIR=[('north',0,'west'),('east',90,'north'),('south',180,'east'),('west',270,'south')]  # lato, giro, lato alla sua sinistra (angolo)
# ---------------- abbeveratoio (pareti dritte) ----------------
L={'north':'#lato','south':'#lato','east':'#lato','west':'#lato','up':'#bordo','down':'#fondo'}
B='#bordo'
ABB={
 'centro':[el((1,0,1),(15,1,15),{'north':'#fondo','south':'#fondo','east':'#fondo','west':'#fondo','up':'#fondo','down':'#fondo'}),el((3,1,3),(13,2,13),{'up':'#fondo'})],
 'braccio':[el((1,0,0),(15,1,1),{'east':'#fondo','west':'#fondo','up':'#fondo','down':'#fondo'}),el((3,1,0),(13,2,3),{'up':'#fondo'}),
            el((1.5,1,0),(3,9,1.5),L),el((13,1,0),(14.5,9,1.5),L),el((1,9,0),(3.5,10.5,1),B),el((12.5,9,0),(15,10.5,1),B)],
 'parete':[el((1.5,1,1.5),(13,9,3),L),el((1,9,1),(12.5,10.5,3.5),B)],
 'angolo':[el((1.5,1,1.5),(3,9,3),L),el((1,9,1),(3.5,10.5,3.5),B)],
 'acqua_centro':[el((3,8,3),(13,8,13),{'up':'#c'})],
 'acqua_braccio':[el((3,8,0),(13,8,3),{'up':'#c'})],
}
TA={'lato':'minecraft:block/stone_bricks','bordo':'minecraft:block/smooth_stone','fondo':'minecraft:block/stone','particle':'minecraft:block/stone_bricks'}
TW={'c':'riccos:block/vasi2_acqua','particle':'riccos:block/vasi2_acqua'}
for f in glob.glob(A+'/models/block/fattoria/abbeveratoio_*.json'): os.remove(f)
for n,els in ABB.items(): w(f'{A}/models/block/fattoria/abbeveratoio_{n}.json',{'textures':TW if n.startswith('acqua') else TA,'elements':els})
mp=[{'apply':{'model':'riccos:block/fattoria/abbeveratoio_centro'}},{'when':{'contenuto':'acqua'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_acqua_centro'}}]
for lato,y,sx in DIR:
    mp.append({'when':{lato:'true'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_braccio','y':y}})
    mp.append({'when':{lato:'false'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_parete','y':y}})
    mp.append({'when':{lato:'true'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_angolo','y':y}})
    mp.append({'when':{lato:'true','contenuto':'acqua'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_acqua_braccio','y':y}})
w(f'{A}/blockstates/abbeveratoio.json',{'multipart':mp})
w(f'{A}/models/item/abbeveratoio.json',{'parent':'minecraft:block/block','textures':TA,'elements':ABB['centro']+sum(([gira(e,k) for e in ABB['parete']] for k in range(4)),[])})
# ---------------- mangiatoia (pareti inclinate a V) ----------------
ANG=15
A_={'north':'#assi','south':'#assi','east':'#assi','west':'#assi','up':'#assi','down':'#assi'}
MAN={
 'centro':[el((5,5,5),(11,6,11),A_)],
 'braccio':[el((5,5,0),(11,6,5),{'up':'#assi','down':'#assi'}),
            el((4,5,0),(5,12,4),{'east':'#assi','west':'#assi','up':'#assi','down':'#assi'},rot={'angle':ANG,'axis':'z','origin':[5,5,8]}),
            el((11,5,0),(12,12,4),{'east':'#assi','west':'#assi','up':'#assi','down':'#assi'},rot={'angle':-ANG,'axis':'z','origin':[11,5,8]})],
 'parete':[el((4,5,4),(12,12,5),A_,rot={'angle':-ANG,'axis':'x','origin':[8,5,5]})],
 'angolo':[el((3,0,3),(5,12.5,5),'#palo')],
}
CIBI=['grano','semi','carote','patate','barbabietole','mele']
TEXC={'grano':'minecraft:block/hay_block_top'}; TEXC.update({k:f'riccos:block/mangiatoia/cibo_{k}' for k in CIBI if k!='grano'})
def alto(q): return round(6+q*1.35,2)
C={'north':'#c','south':'#c','east':'#c','west':'#c','up':'#c'}
for f in glob.glob(A+'/models/block/fattoria/mangiatoia_*.json'): os.remove(f)
for k in CIBI:
    for q in (1,2,3,4):
        T={'c':TEXC[k],'particle':TEXC[k]}
        w(f'{A}/models/block/fattoria/mangiatoia_cibo_{k}_{q}_centro.json',{'textures':T,'elements':[el((5,6,5),(11,alto(q),11),C)]})
        w(f'{A}/models/block/fattoria/mangiatoia_cibo_{k}_{q}_braccio.json',{'textures':T,'elements':[el((5,6,0),(11,alto(q),5),C)]})
LEGNI=["oak","spruce","birch","jungle","acacia","dark_oak","mangrove","cherry","pale_oak","bamboo","crimson","warped","poplar","willow","baobab","palm","olive"]
for l in LEGNI:
    ns='riccos' if l in ('willow','baobab','palm','olive') else 'minecraft'
    palo={'crimson':'crimson_stem','warped':'warped_stem','bamboo':'bamboo_block'}.get(l,l+'_log')
    T={'assi':f'{ns}:block/{l}_planks','palo':f'{ns}:block/{palo}','particle':f'{ns}:block/{l}_planks'}
    for n,els in MAN.items(): w(f'{A}/models/block/fattoria/mangiatoia_{l}_{n}.json',{'textures':T,'elements':els})
    w(f'{A}/models/item/mangiatoia_{l}.json',{'parent':'minecraft:block/block','textures':T,'elements':MAN['centro']+sum(([gira(e,k) for e in MAN['parete']+MAN['angolo']] for k in range(4)),[])})
    mp=[{'apply':{'model':f'riccos:block/fattoria/mangiatoia_{l}_centro'}}]
    for k in CIBI:
        for q in (1,2,3,4): mp.append({'when':{'cibo':k,'livello':str(q)},'apply':{'model':f'riccos:block/fattoria/mangiatoia_cibo_{k}_{q}_centro'}})
    for lato,y,sx in DIR:
        mp.append({'when':{lato:'true'},'apply':{'model':f'riccos:block/fattoria/mangiatoia_{l}_braccio','y':y}})
        mp.append({'when':{lato:'false'},'apply':{'model':f'riccos:block/fattoria/mangiatoia_{l}_parete','y':y}})
        # palo d'angolo dove le due pareti si incontrano di traverso (angolo esterno o interno)
        mp.append({'when':{'OR':[{lato:'true',sx:'true'},{lato:'false',sx:'false'}]},'apply':{'model':f'riccos:block/fattoria/mangiatoia_{l}_angolo','y':y}})
        for k in CIBI:
            for q in (1,2,3,4): mp.append({'when':{lato:'true','cibo':k,'livello':str(q)},'apply':{'model':f'riccos:block/fattoria/mangiatoia_cibo_{k}_{q}_braccio','y':y}})
    w(f'{A}/blockstates/mangiatoia_{l}.json',{'multipart':mp})
print('ok')
