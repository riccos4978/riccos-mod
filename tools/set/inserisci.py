"""Clona i file del set di giada (levigata, mattoni, colonna) per i set nuovi e copia le texture approvate."""
import os, re, shutil, json
R='/home/claude/riccos-mod/src/main/resources/'
S='/home/claude/riccos-mod/tools/set/'
# nome, blocco grezzo, pezzi da creare, texture
SET=[('amethyst','minecraft:amethyst_block',{'polished','brick','pillar'},
      {'pietre/polished_amethyst':'levcal_ametista_2','pietre/amethyst_bricks':'amethyst_bricks',
       'pilastri/amethyst_pillar_side':'col_ametista_1','pilastri/amethyst_pillar_top':'col_ametista_cima'}),
     ('amber','riccos:amber_block',{'polished','pillar'},
      {'pietre/polished_amber':'levmix_ambra_C','pilastri/amber_pillar_side':'col_ambra_2','pilastri/amber_pillar_top':'col_ambra_cima_mano'}),
     ('citrine','riccos:citrine_block',{'polished','brick'},{'pietre/polished_citrine':'polished_citrine','pietre/citrine_bricks':'citrine_bricks'}),
     ('rose_quartz','riccos:rose_quartz_block',{'polished','brick'},{'pietre/polished_rose_quartz':'polished_rose_quartz','pietre/rose_quartz_bricks':'rose_quartz_bricks'}),
     ('sapphire','riccos:sapphire_block',{'polished','brick'},{'pietre/polished_sapphire':'polished_sapphire','pietre/sapphire_bricks':'sapphire_bricks'}),
     ('olivine','riccos:olivine',{'polished'},{'pietre/polished_olivine':'polished_olivine'})]
def pezzo(path):
    """a quale pezzo del set appartiene un file, guardando il blocco che produce o descrive"""
    n=os.path.basename(path)
    if n.startswith('polished_jade'): return 'polished'
    if n.startswith('jade_brick'): return 'brick'
    if n.startswith('jade_pillar'): return 'pillar'
    return None
modelli=[]
for d,_,fs in os.walk(R):
    for f in fs:
        p=os.path.join(d,f)
        if 'lang' in p or not pezzo(p): continue
        if p.endswith('.png'): continue
        modelli.append(p)
creati=0
for nome,grezzo,pezzi,tex in SET:
    for p in modelli:
        pz=pezzo(p)
        if pz not in pezzi: continue
        t=open(p).read()
        # le ricette "dal levigato" o "dalla giada" esistono solo se quel pezzo esiste
        if 'from_polished_jade' in p and 'polished' not in pezzi: continue
        def tr(s):
            s=s.replace('polished_jade','§P').replace('jade_brick','§B').replace('jade_pillar','§C')
            s=s.replace('riccos:jade"','§G"').replace('jade',nome)
            return s.replace('§P','polished_'+nome).replace('§B',nome+'_brick').replace('§C',nome+'_pillar').replace('§G',grezzo)
        q=tr(p)
        if os.path.exists(q): continue
        t2=tr(t)
        # criterio di sblocco "has_<grezzo>": deve puntare al vero blocco grezzo
        os.makedirs(os.path.dirname(q),exist_ok=True); open(q,'w').write(t2); creati+=1
    for dst,src in tex.items():
        shutil.copy(S+src+'.png',R+'assets/riccos/textures/block/'+dst+'.png')
        if dst.startswith('pietre/'):
            shutil.copy(S+src+'.png',R+'assets/riccos/textures/block/doppie/'+dst[7:]+'_slab_side.png')
shutil.copy(S+'porphyry_pillar_top.png',R+'assets/riccos/textures/block/pilastri/porphyry_pillar_top.png')
print('file creati',creati)
# tag: piccone e muretti
def tag(p,nuovi):
    j=json.load(open(p)); v=j['values']
    for n in nuovi:
        if n not in v: v.append(n)
    json.dump(j,open(p,'w'),indent=2)
blocchi=[]; muri=[]
for nome,_,pezzi,_ in SET:
    if 'polished' in pezzi: b='polished_'+nome; blocchi+= [b,b+'_stairs',b+'_slab',b+'_wall']; muri.append(b+'_wall')
    if 'brick' in pezzi: b=nome+'_brick'; blocchi+=[nome+'_bricks',b+'_stairs',b+'_slab',b+'_wall']; muri.append(b+'_wall')
    if 'pillar' in pezzi: blocchi.append(nome+'_pillar')
tag(R+'data/minecraft/tags/block/mineable/pickaxe.json',['riccos:'+b for b in blocchi])
tag(R+'data/minecraft/tags/block/walls.json',['riccos:'+b for b in muri])
# nomi
IT={'amethyst':("d'ametista","ametista levigata",'f'),'amber':("d'ambra","ambra levigata",'f'),'citrine':('di citrino','citrino levigato','m'),
    'rose_quartz':('di quarzo rosa','quarzo rosa levigato','m'),'sapphire':('di zaffiro','zaffiro levigato','m'),'olivine':("d'olivina","olivina levigata",'f')}
EN={'amethyst':'Amethyst','amber':'Amber','citrine':'Citrine','rose_quartz':'Rose Quartz','sapphire':'Sapphire','olivine':'Olivine'}
for lang in ('it_it','en_us'):
    p=R+f'assets/riccos/lang/{lang}.json'; j=json.load(open(p))
    for nome,_,pezzi,_ in SET:
        di,lev,_=IT[nome]; E=EN[nome]
        def put(k,it,en): j.setdefault('block.riccos.'+k, it if lang=='it_it' else en)
        if 'polished' in pezzi:
            b='polished_'+nome; L=lev[0].upper()+lev[1:]
            put(b,L,'Polished '+E); put(b+'_stairs','Scale di '+lev,f'Polished {E} Stairs'); put(b+'_slab','Lastra di '+lev,f'Polished {E} Slab'); put(b+'_wall','Muretto di '+lev,f'Polished {E} Wall')
        if 'brick' in pezzi:
            put(nome+'_bricks','Mattoni '+di,E+' Bricks'); put(nome+'_brick_stairs','Scale di mattoni '+di,E+' Brick Stairs')
            put(nome+'_brick_slab','Lastra di mattoni '+di,E+' Brick Slab'); put(nome+'_brick_wall','Muretto di mattoni '+di,E+' Brick Wall')
        if 'pillar' in pezzi: put(nome+'_pillar','Colonna '+di,E+' Pillar')
    json.dump(j,open(p,'w'),indent=2,ensure_ascii=False)
