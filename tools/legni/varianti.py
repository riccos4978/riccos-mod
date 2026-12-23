"""3 versioni per: corteccia faggio, porta End, foglie e alberelli dei 5 legni. Palette prese dal vanilla."""
import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from disegni2 import *
from PIL import ImageOps
VO='/tmp/varianti/'; os.makedirs(VO,exist_ok=True)
def vt(n): return carica(n)
def palette(src,tinta=None,sat=1.0,val=1.0,filtro=None):
    """colori di una texture vanilla in ordine di luminosità, spostati sulla tinta voluta (tenendo gli scarti di tinta del vanilla)"""
    t=vt(src) if isinstance(src,str) else src
    cs=sorted({c[:3] for c in t.getdata() if c[3]>0 and (filtro is None or filtro(c))},key=lum)
    if tinta is None: return [tuple(min(255,int(q*val)) for q in c) for c in cs]
    hs=sorted(colorsys.rgb_to_hsv(*[q/255 for q in c])[0] for c in cs); med=hs[len(hs)//2]
    out=[]
    for c in cs:
        h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c])
        out.append(tuple(int(q*255) for q in colorsys.hsv_to_rgb((h-med+tinta/360)%1,min(1,s*sat),min(1,v*val))))
    return out
def rimappa(t,classe,seed=0):
    """classe(x,y,c) -> palette; ogni gruppo rimappato per rango"""
    return mappa(t,classe,seed)
def specchio(t): return ImageOps.mirror(t)
def sposta(t,dx,dy):
    o=Image.new('RGBA',t.size)
    for y in range(t.size[1]):
        for x in range(t.size[0]): o.putpixel(((x+dx)%t.size[0],(y+dy)%t.size[1]),t.getpixel((x,y)))
    return o
def unisci(a,b,maschera):
    """prende b dove maschera(x,y) è vera, altrimenti a"""
    o=a.copy()
    for y in range(16):
        for x in range(16):
            if maschera(x,y): o.putpixel((x,y),b.getpixel((x,y)))
    return o
def put(im,pts,col):
    for x,y in pts: im.putpixel((x%16,y%16),col+(255,))
def verde(c):
    h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]]); return 60/360<h<170/360 and s>0.15
def rosa(c):
    h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]]); return (h>280/360 or h<20/360) and s>0.12
def bruno(c):
    h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]]); return (10/360<=h<=55/360 and s>0.12) or s<0.10
R={}
# palette di riferimento (tutte dal vanilla)
P_LILLA=palette('cherry_leaves',275,1.15,0.98)                 # fiori di jacaranda
P_FOGLIA=palette('azalea_leaves')                               # verde vanilla
P_FAGGIOF=palette('azalea_leaves',100,1.05,1.05)                # verde tenero del faggio
P_LIMEF=palette('azalea_leaves',80,1.15,1.10)                   # foglioline lime
P_GIALLOF=palette('flowering_azalea_leaves',52,1.3,1.15,rosa)   # fiori gialli
P_ANIME=palette('warped_wart_block',188,0.9,1.25)               # fiamme azzurre (verruca distorta, già turchese)
P_ENDF=palette('warped_wart_block',228,1.0,0.95)                # blu notte
P_ARGENTO=palette('pale_oak_log',210,0.45,1.25)   # corteccia del faggio: i grigi della quercia pallida, schiariti e raffreddati
P_SCURO_FAGGIO=palette('pale_oak_log',210,0.6,0.75)[:4]
P_TRONCO_J=palette('cherry_log'); P_TRONCO_P=palette('acacia_log',95,1.0,1.1); P_TRONCO_A=palette('warped_stem',205,0.45,0.85); P_TRONCO_E=palette('warped_stem',245,0.8,0.55)
P_LEGNO_E=palette('warped_planks',230,0.9,0.75)

# ================= FOGLIE =================
def foglie_var(n):
    if n=='jacaranda':
        a=rimappa(specchio(sposta(vt('cherry_leaves'),5,3)),lambda x,y,c:P_LILLA,1)                       # 1: ciliegio specchiato
        b=rimappa(vt('flowering_azalea_leaves'),lambda x,y,c:P_LILLA if rosa(c) else palette('azalea_leaves',95,0.7,0.8),2)  # 2: fiori lilla tra foglie verde scuro
        c=colora_foglie(foglie2(n),n)                                                                     # 3: a mano coi colori vanilla
        c=rimappa(c,lambda x,y,q:P_LILLA,3)
    if n=='beech':
        a=rimappa(unisci(vt('azalea_leaves'),specchio(vt('azalea_leaves')),lambda x,y:(x//4+y//4)%2==0),lambda x,y,c:P_FAGGIOF,4)
        b=rimappa(sposta(specchio(vt('mangrove_leaves')),3,7),lambda x,y,c:P_FAGGIOF,5)
        c=rimappa(colora_foglie(foglie2(n),n),lambda x,y,q:P_FAGGIOF,6)
    if n=='palo_verde':
        base=specchio(vt('acacia_leaves'))
        a=rimappa(base,lambda x,y,c:P_LIMEF,7); put(a,[(2,3),(10,1),(6,8),(13,10),(3,13),(9,14)],P_GIALLOF[-1]); put(a,[(2,4),(10,2),(6,9),(13,11),(3,14),(9,15)],P_GIALLOF[1])
        b=rimappa(vt('flowering_azalea_leaves'),lambda x,y,c:P_GIALLOF if rosa(c) else P_LIMEF,8)
        c=rimappa(colora_foglie(foglie2(n),n),lambda x,y,q:P_GIALLOF if (q[0]>q[2]+60 and q[0]>150 and q[1]<q[0]+20) else P_LIMEF,9)
    if n=='soul':
        a=rimappa(vt('warped_wart_block'),lambda x,y,c:P_ANIME,10)
        a=unisci(a,specchio(a),lambda x,y:y>=8)
        b=rimappa(sposta(vt('nether_wart_block'),4,0),lambda x,y,c:P_ANIME,11); put(b,[(3,3),(11,5),(6,10),(13,13)],NUCLEO)
        c=rimappa(colora_foglie(foglie2(n),n),lambda x,y,q:P_ANIME,12); put(c,[(2,2),(7,2),(12,2),(3,7),(9,8)],NUCLEO)
    if n=='end':
        a=rimappa(vt('warped_wart_block'),lambda x,y,c:P_ENDF,13); put(a,[(3,2),(12,4),(6,9),(14,12),(2,13)],STELLA)
        b=rimappa(sposta(specchio(vt('azalea_leaves')),6,2),lambda x,y,c:P_ENDF,14); put(b,[(4,4),(11,7),(7,13)],STELLA)
        c=rimappa(colora_foglie(foglie2(n),n),lambda x,y,q:P_ENDF,15); put(c,[(2,2),(9,1),(14,4),(5,6),(11,8)],STELLA)
    return a,b,c
# ================= ALBERELLI =================
def alberello_var(n):
    tr={'jacaranda':P_TRONCO_J,'beech':P_SCURO_FAGGIO+P_ARGENTO[:3],'palo_verde':P_TRONCO_P,'soul':P_TRONCO_A,'end':P_TRONCO_E}[n]
    fo={'jacaranda':P_LILLA,'beech':P_FAGGIOF,'palo_verde':P_LIMEF,'soul':P_ANIME,'end':P_ENDF}[n]
    basi={'jacaranda':('cherry_sapling','acacia_sapling'),'beech':('oak_sapling','birch_sapling'),'palo_verde':('acacia_sapling','jungle_sapling'),'soul':('warped_fungus','warped_roots'),'end':('spruce_sapling','dark_oak_sapling')}[n]
    out=[]
    for i,b in enumerate(basi):
        t=vt(b)
        if i==1: t=specchio(t)
        im=rimappa(t,lambda x,y,c:tr if bruno(c) else fo,20+i)
        if n=='palo_verde': put(im,[(3,3),(12,2),(9,5)] if i==0 else [(4,2),(11,4),(6,6)],P_GIALLOF[-1])
        if n=='soul': put(im,[(7,4),(8,4)] if i==0 else [(7,3),(9,6)],NUCLEO)
        if n=='end': put(im,[(7,2),(4,5)] if i==0 else [(8,3),(5,6)],STELLA)
        out.append(im)
    c=da_testo(ALB[n],n)
    c=rimappa(c,lambda x,y,q:tr if (abs(q[0]-q[1])<40 and abs(q[1]-q[2])<40 and lum(q)<110) or bruno(q) else fo,22)
    if n=='soul': put(c,[(7,4),(6,5),(7,5),(8,5),(7,6)],NUCLEO)
    if n=='end': put(c,[(7,2),(7,3)],STELLA)
    out.append(c); return out
# ================= CORTECCIA FAGGIO =================
def faggio_var():
    # 1: struttura della betulla, ma le macchie nere diventano gli "occhi" grigio scuro del faggio
    t=vt('birch_log'); a=rimappa(t,lambda x,y,c:P_ARGENTO if lum(c[:3])>90 else P_SCURO_FAGGIO,30)
    # 2: struttura della quercia pallida (corteccia fine), sui grigi argento
    b=rimappa(specchio(vt('pale_oak_log')),lambda x,y,c:P_ARGENTO,31)
    put(b,[(4,6),(5,7),(6,7),(7,6)],P_SCURO_FAGGIO[1]); put(b,[(11,12),(12,13),(13,12)],P_SCURO_FAGGIO[1])
    # 3: la mia a chiazze, coi grigi della betulla
    c=rimappa(faggio_corteccia(),lambda x,y,q:P_ARGENTO if lum(q)>95 else P_SCURO_FAGGIO,32)
    return a,b,c
# ================= PORTA END =================
def porta_end_var():
    def doppia(top,bot): p=Image.new('RGBA',(16,32)); p.paste(top,(0,0)); p.paste(bot,(0,16)); return p
    # 1: porta distorta specchiata, con l'occhio di ender al posto della finestra
    a=doppia(rimappa(specchio(vt('warped_door_top')),lambda x,y,c:P_LEGNO_E,40),rimappa(specchio(vt('warped_door_bottom')),lambda x,y,c:P_LEGNO_E,41))
    for y,(x0,x1) in {4:(6,9),5:(5,10),6:(5,10),7:(6,9)}.items():
        for x in range(x0,x1+1): a.putpixel((x,y),(0,0,0,0))
    for x,y in [(7,5),(8,5),(7,6),(8,6)]: a.putpixel((x,y),STELLA+(255,))
    # 2: porta di ferro (sagoma a pannelli) rifatta in legno dell'End, con le stelle sui pannelli
    b=doppia(rimappa(vt('iron_door_top'),lambda x,y,c:P_LEGNO_E,42),rimappa(vt('iron_door_bottom'),lambda x,y,c:P_LEGNO_E,43))
    for x,y in [(4,4),(11,6),(5,20),(10,25)]: b.putpixel((x,y),STELLA+(255,))
    # 3: la mia (occhio + ramo di chorus) coi colori del legno distorto
    c=rimappa(colora(porta_end2(),'end'),lambda x,y,q:P_LEGNO_E if q!=STELLA else [STELLA],44)
    return a,b,c
if __name__=='__main__':
    for n in LEGNI:
        for i,im in enumerate(foglie_var(n)): im.save(f'{VO}{n}_foglie_{i+1}.png')
        for i,im in enumerate(alberello_var(n)): im.save(f'{VO}{n}_alberello_{i+1}.png')
    for i,im in enumerate(faggio_var()): im.save(f'{VO}beech_tronco_{i+1}.png')
    for i,im in enumerate(porta_end_var()): im.save(f'{VO}end_porta_{i+1}.png')
