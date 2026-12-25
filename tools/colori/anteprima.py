import sys,os,json,re
sys.path.insert(0,'.')
from ricolora import trasforma, NUOVI
from PIL import Image, ImageDraw, ImageFont
src=open('/tmp/tutti.py').read(); exec(src[:src.index("voci=[]")])
def tutte_texture(ref):
    t={}; m=carica(ref); n=0
    while m and n<8:
        for k,v in m.get('textures',{}).items(): t.setdefault(k,v['sprite'] if isinstance(v,dict) else v)
        m=carica(m['parent']) if 'parent' in m else None; n+=1
    return [v for v in t.values() if isinstance(v,str) and not v.startswith('#')]
def icona(nome_item):
    f=A+'riccos/items/'+nome_item+'.json'
    if not os.path.exists(f): f=V+'minecraft/items/'+nome_item+'.json'
    if not os.path.exists(f): return None
    m=trova_model(json.load(open(f))); tex,l1=textures(m) if m else (None,None)
    colore=nome_item.split('_')[0]
    # se la texture scelta non è quella colorata (candelabri, lampadari, vetri), si cerca tra le altre del modello
    if m and tex and colore not in tex:
        alt=[t for t in tutte_texture(m) if colore in t]
        if alt: tex=alt[0]; l1=None
    im=img(tex) if tex else None
    if im is not None and l1:
        i2=img(l1); im.alpha_composite(i2) if i2 else None
    return im
MOD=['bricks','brick_stairs','brick_slab','brick_wall','mud_bricks','mud_brick_stairs','mud_brick_slab','mud_brick_wall',
     'terracotta_bricks','terracotta_brick_stairs','terracotta_brick_slab','terracotta_brick_wall','terracotta_shingles','terracotta_shingle_stairs','terracotta_shingle_slab','terracotta_shingle_wall',
     'terracotta_stairs','terracotta_slab','terracotta_wall','terracotta_panels','concrete_wall','stained_gridded_glass','stained_gridded_glass_pane',
     'flower_pot','farm_pot','planter','vase','candelabra','chandelier','canvas_sign','hanging_canvas_sign','item_frame','glow_item_frame','paintbrush']
VAN=['wool','carpet','concrete','concrete_powder','terracotta','stained_glass','stained_glass_pane','candle']
RIF={'bordeaux':'red','coral':'red','sage':'green','ochre':'yellow'}
NOMI={'bordeaux':'bordeaux','coral':'corallo','sage':'salvia','ochre':'ocra'}
tipi=[('v',t) for t in VAN]+[('m',t) for t in MOD]
C=6; CW=212; CH=62
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',10); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
righe=(len(tipi)+C-1)//C
out=Image.new('RGB',(C*CW+20,righe*CH+60),(40,38,48)); d=ImageDraw.Draw(out)
d.text((10,8),'Colori nuovi su tutti i blocchi colorati: in ogni casella bordeaux, corallo, salvia, ocra (prima il rosso o verde o giallo da cui partono)',fill=(255,220,120),font=fb)
lang=json.load(open(A+'riccos/lang/it_it.json')); vl={}
for i,(k,t) in enumerate(tipi):
    x=10+(i%C)*CW; y=40+(i//C)*CH
    nome=lang.get(f'block.riccos.red_{t}') or lang.get(f'item.riccos.red_{t}') or t.replace('_',' ')
    nome=re.sub(r'\b(rossi|rosse|rosso|rossa)\b','',nome).strip()
    d.text((x,y+44),f'{i+1} {nome}'[:34],fill=(230,230,230),font=f)
    base=icona(f'red_{t}')
    for j,c in enumerate(['bordeaux','coral','sage','ochre']):
        ref=icona(f'{RIF[c]}_{t}')
        if ref is None: continue
        im=trasforma(ref,c).resize((40,40),0)
        # vetri e cose trasparenti si vedono su un fondo chiaro a scacchi, come in un editor di immagini
        bg=Image.new('RGBA',(40,40),(40,38,48,255))
        if 'glass' in t:
            for yy in range(0,40,8):
                for xx in range(0,40,8): bg.paste((200,200,200,255) if (xx+yy)//8%2 else (150,150,150,255),(xx,yy,xx+8,yy+8))
        bg.alpha_composite(im)
        out.paste(bg.convert('RGB'),(x+j*46,y))
out.save('/home/claude/doc_img/colori_tutti_blocchi.png')
