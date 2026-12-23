"""Texture dei 5 legni nuovi: struttura vanilla + rampe della guida (scuri più saturi, chiari meno)."""
from PIL import Image
import colorsys, random, os
V='/home/claude/jar264/assets/minecraft/textures/block/'
OUT='/tmp/legni/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def rampa(h,n,ss,sc,v0,v1,caldo):
    return [tuple(int(q*255) for q in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
def carica(src):
    t=Image.open(V+src+'.png').convert('RGBA'); return t.crop((0,0,16,16)) if t.size[1]>16 else t
def mappa(t, classi, seed=0):
    """classi: funzione (x,y,colore)->rampa. Ogni classe si rimappa per rango di luminosità sulla sua rampa."""
    gruppi={}
    for y in range(t.size[1]):
        for x in range(t.size[0]):
            c=t.getpixel((x,y))
            if c[3]==0: continue
            R=classi(x,y,c); gruppi.setdefault(id(R),(R,[]))[1].append((x,y))
    out=Image.new('RGBA',t.size); rnd=random.Random(seed)
    for R,px in gruppi.values():
        px.sort(key=lambda p:(lum(t.getpixel(p)[:3]),rnd.random()))
        for i,p in enumerate(px): out.putpixel(p,R[min(len(R)-1,int(i/len(px)*len(R)))]+(t.getpixel(p)[3],))
    return out
def tinta(c):
    h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]]); return h*360,s,v
def e_legno(c):    # marrone / beige della corteccia o del fusto nelle piantine vanilla
    h,s,v=tinta(c); return (10<=h<=50 and s>0.15) or s<0.12
LEGNI={
 'jacaranda':dict(assi=rampa(0.78,8,0.50,0.26,0.30,0.80,0.03), corteccia=rampa(0.95,8,0.32,0.14,0.18,0.55,0.02), foglie=rampa(0.765,8,0.62,0.30,0.36,0.92,0.03),
   base=dict(planks='cherry_planks',log='cherry_log',top='cherry_log_top',slog='stripped_cherry_log',stop='stripped_cherry_log_top',leaves='cherry_leaves',sapling='cherry_sapling',door_top='cherry_door_top',door_bottom='cherry_door_bottom',trapdoor='cherry_trapdoor')),
 'beech':dict(assi=rampa(0.075,8,0.20,0.08,0.30,0.72,0.02), corteccia=rampa(0.58,8,0.12,0.04,0.32,0.80,0.0), foglie=rampa(0.27,8,0.70,0.40,0.24,0.70,0.03),
   base=dict(planks='oak_planks',log='birch_log',top='birch_log_top',slog='stripped_pale_oak_log',stop='stripped_birch_log_top',leaves='oak_leaves',sapling='birch_sapling',door_top='dark_oak_door_top',door_bottom='dark_oak_door_bottom',trapdoor='dark_oak_trapdoor')),
 'palo_verde':dict(assi=rampa(0.19,8,0.52,0.28,0.40,0.86,0.03), corteccia=rampa(0.235,8,0.70,0.40,0.32,0.80,0.03), foglie=rampa(0.215,8,0.75,0.45,0.28,0.80,0.03),
   base=dict(planks='acacia_planks',log='acacia_log',top='acacia_log_top',slog='stripped_acacia_log',stop='stripped_acacia_log_top',leaves='acacia_leaves',sapling='acacia_sapling',door_top='acacia_door_top',door_bottom='acacia_door_bottom',trapdoor='acacia_trapdoor')),
 'soul':dict(assi=rampa(0.54,8,0.58,0.24,0.38,0.90,0.02), corteccia=rampa(0.58,8,0.36,0.12,0.20,0.60,0.0), foglie=rampa(0.52,8,0.85,0.35,0.36,0.98,0.02),
   base=dict(planks='crimson_planks',log='crimson_stem',top='crimson_stem_top',slog='stripped_spruce_log',stop='stripped_crimson_stem_top',leaves='nether_wart_block',sapling='crimson_fungus',door_top='crimson_door_top',door_bottom='crimson_door_bottom',trapdoor='crimson_trapdoor')),
 'end':dict(assi=rampa(0.64,8,0.70,0.34,0.22,0.68,0.02), corteccia=rampa(0.69,8,0.60,0.30,0.12,0.45,0.02), foglie=rampa(0.62,8,0.72,0.30,0.30,0.92,0.02),
   base=dict(planks='warped_planks',log='jungle_log',top='jungle_log_top',slog='stripped_jungle_log',stop='stripped_jungle_log_top',leaves='azalea_leaves',sapling='dark_oak_sapling',door_top='warped_door_top',door_bottom='warped_door_bottom',trapdoor='warped_trapdoor')),
}
def fai(nome):
    L=LEGNI[nome]; B=L['base']; A,C,F=L['assi'],L['corteccia'],L['foglie']
    chiara=A[2:]+[tuple(min(255,int(q*1.06)) for q in A[-1])]   # legno scortecciato: un filo più chiaro delle assi
    T={}
    T['planks']=mappa(carica(B['planks']),lambda x,y,c:A,1)
    T['log']=mappa(carica(B['log']),lambda x,y,c:C,2)
    T['log_top']=mappa(carica(B['top']),lambda x,y,c:C if x in(0,15) or y in(0,15) else A,3)
    T['stripped_log']=mappa(carica(B['slog']),lambda x,y,c:chiara,4)
    T['stripped_log_top']=mappa(carica(B['stop']),lambda x,y,c:chiara,5)
    T['leaves']=mappa(carica(B['leaves']),lambda x,y,c:F,6)
    T['sapling']=mappa(carica(B['sapling']),lambda x,y,c:C if e_legno(c) else F,7)
    T['door_top']=mappa(carica(B['door_top']),lambda x,y,c:A,8)
    T['door_bottom']=mappa(carica(B['door_bottom']),lambda x,y,c:A,9)
    T['trapdoor']=mappa(carica(B['trapdoor']),lambda x,y,c:A,10)
    os.makedirs(OUT+nome,exist_ok=True)
    for k,im in T.items(): im.save(f'{OUT}{nome}/{k}.png')
    return T
if __name__=='__main__':
    for n in LEGNI: fai(n)
