# Prepara porto_end.nbt e nave_da_porto.nbt (file originali di Riccardo) per la generazione.
import nbtlib, sys
from nbtlib import Compound, List, Int, Double, String, Byte
D='/home/claude/riccos-mod/tools/strutture_da_fare/'; OUT='/home/claude/riccos-mod/src/main/resources/data/riccos/structure/end_harbor/'
LOOT='riccos:chests/end_harbor'
# la cassa del capitano nella nave (sotto il vecchio blocco DATA "Chest"): 0,1% di elitre
LOOT_CAPITANO='riccos:chests/end_harbor_captain'; CAPITANO=('nave_da_porto.nbt',6,3,6)

def stato(pal,i): return str(pal[i]['id'])
def indice(pal,nome,props=None):
    for i,p in enumerate(pal):
        if str(p['id'])==nome and dict((k,str(v)) for k,v in p.get('properties',{}).items())==(props or {}): return i
    c=Compound({'id':String(nome)})
    if props: c['properties']=Compound({k:String(v) for k,v in props.items()})
    pal.append(c); return len(pal)-1

def shulker(x,y,z):
    return Compound({'blockPos':List[Int]([Int(x),Int(y),Int(z)]),'pos':List[Double]([Double(x+.5),Double(y),Double(z+.5)]),
        'nbt':Compound({'id':String('minecraft:shulker'),'PersistenceRequired':Byte(1),'AttachFace':Byte(0)})})

def jigsaw_nbt(name,pool,target,final):
    return Compound({'id':String('minecraft:jigsaw'),'name':String(name),'pool':String(pool),'target':String(target),'final_state':String(final),
        'joint':String('rollable'),'placement_priority':Int(0),'selection_priority':Int(0),'components':Compound({})})

def prepara(src,dst,taglia_y,max_z,aria,sentry,jig,quanti_shulker):
    n=nbtlib.load(D+src); pal=n['palette']; ARIA=indice(pal,'minecraft:air')
    nuovi=[]; shulk=[]
    for b in n['blocks']:
        x,y,z=map(int,b['pos']); y-=taglia_y
        if y<0 or z>max_z: continue
        nome=stato(pal,int(b['state']))
        b['pos']=List[Int]([Int(x),Int(y),Int(z)])
        if (x,y+taglia_y,z) in aria or (nome=='minecraft:structure_block' and (x,y+taglia_y,z) not in sentry):
            b['state']=Int(ARIA); b.pop('nbt',None)
        elif (x,y+taglia_y,z) in sentry:
            b['state']=Int(ARIA); b.pop('nbt',None); shulk.append(shulker(x,y,z))
        elif nome in ('minecraft:chest','minecraft:barrel'):
            t=b['nbt']; t.pop('Items',None); t['LootTable']=String(LOOT_CAPITANO if (src,x,y+taglia_y,z)==CAPITANO else LOOT)
        if nome=='minecraft:lantern':
            pr=dict((k,str(v)) for k,v in pal[int(b['state'])].get('properties',{}).items()); pr['muro']='false'; pr['hanging']='false'
            b['state']=Int(indice(pal,'minecraft:lantern',pr))
        if (x,y+taglia_y,z)==jig[0]:
            b['state']=Int(indice(pal,'minecraft:jigsaw',{'orientation':jig[1]})); b['nbt']=jigsaw_nbt(*jig[2:])
        nuovi.append(b)
    sx,sy,sz=map(int,n['size'])
    n['size']=List[Int]([Int(sx),Int(sy-taglia_y),Int(min(sz,max_z+1))])
    # shulker extra sui tetti: aria con sotto un blocco pieno, il più in alto possibile
    if quanti_shulker:
        g={tuple(map(int,b['pos'])):stato(pal,int(b['state'])) for b in nuovi}
        pieni=('purpur_block','end_stone_bricks','purpur_pillar','end_stone')
        cand=[(y,x,z) for (x,y,z),nm in g.items() if nm=='minecraft:air' and g.get((x,y-1,z),'').split(':')[-1] in pieni and g.get((x,y+1,z),'minecraft:air')=='minecraft:air']
        cand.sort(reverse=True); scelti=[]
        for y,x,z in cand:
            if all(abs(x-a)+abs(z-c)>8 for _,a,c in scelti): scelti.append((y,x,z))
            if len(scelti)==quanti_shulker: break
        for y,x,z in scelti: shulk.append(shulker(x,y,z)); print('  shulker sul tetto',(x,y,z))
    n['blocks']=List[Compound](nuovi); n['entities']=List[Compound](shulk)
    n.save(OUT+dst); print(dst,n['size'],'blocchi',len(nuovi),'shulker',len(shulk))

# porto: via i 9 strati di end stone (y 0..8) e le righe vuote dopo il molo (z>22)
prepara('porto_end.nbt','harbor.nbt',9,22,aria={(x,y,z) for x in range(19) for y in range(10,13) for z in range(0,2)},sentry=set(),
        jig=((2,9,22),'south_up','minecraft:empty','riccos:end_harbor/ship','riccos:end_harbor/dock','minecraft:end_stone_bricks'),quanti_shulker=3)
# nave: via gli structure block (LOAD, SAVE, DATA Chest), Sentry -> shulker, jigsaw sulla punta della prua
prepara('nave_da_porto.nbt','ship.nbt',0,27,aria={(0,2,z) for z in range(5)},sentry={(7,3,7),(5,10,26)},
        jig=((7,6,0),'north_up','riccos:end_harbor/dock','minecraft:empty','minecraft:empty','minecraft:purpur_block'),quanti_shulker=0)
