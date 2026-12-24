"""Tutte le piante che la mod aggiunge già (arboscelli esclusi), divise per tipo."""
import json,os,re
from PIL import Image, ImageDraw, ImageFont
os.chdir('/home/claude/riccos-mod/src/main/resources/assets/riccos')
lang=json.load(open('lang/it_it.json'))
def modelli(n):
    s=open(f'blockstates/{n}.json').read(); return re.findall(r'"model":\s*"([^"]+)"',s)
def textures(m,prof=0):
    ns,p=m.split(':') if ':' in m else ('minecraft',m)
    if ns!='riccos' or prof>6: return {}
    f=f'models/{p}.json'
    if not os.path.exists(f): return {}
    o=json.load(open(f)); t={}
    if o.get('parent','').startswith('riccos:'): t.update(textures(o['parent'],prof+1))
    t.update(o.get('textures',{})); return t
def immagine(n):
    # prima l'icona dell'oggetto (come la vedi nell'inventario), poi la texture del blocco
    try:
        it=json.load(open(f'items/{n}.json'))['model']; m=re.search(r'"model":\s*"([^"]+)"',json.dumps(it)).group(1)
        t=textures(m)
        for k in ('layer0','cross','flowerbed','crop','plant','texture','all','wool','particle'):
            if k in t and not t[k].startswith('#'): return carica(t[k])
    except Exception: pass
    for m in modelli(n)[-1:]+modelli(n)[:1]:
        t=textures(m)
        for k in ('cross','flowerbed','crop','plant','texture','all','wool','top','particle'):
            if k in t and not t[k].startswith('#'): return carica(t[k])
        v=[x for x in t.values() if not x.startswith('#')]
        if v: return carica(v[0])
    return None
def carica(ref):
    if ref.startswith('#'): return None
    ns,p=ref.split(':') if ':' in ref else ('minecraft',ref)
    base='textures/' if ns=='riccos' else '/home/claude/jar264/assets/minecraft/textures/'
    return Image.open(base+p+'.png').convert('RGBA').crop((0,0,16,16))
def nome(n): return lang.get('block.riccos.'+n, n)
G=[
('Fiori',"chamomile cyclamen edelweiss iris lavender tall_lavender rhododendron rockrose onion_flower pink_orchid white_orchid yellow_orchid orange_desert_flower pink_desert_flower white_desert_flower yellow_cactus_flower ocotillo flowering_agave wisteria flowering_vines flowering_lily_pad end_bellflower void_eye"),
('Petali a terra',"red_flowers orange_flowers purple_flowers magenta_flowers light_blue_flowers"),
('Erbe, arbusti e tappeti',"agave prickly_pear cattail clovers orange_shrub yellow_shrub blueberry_bush willow_fronds orange_moss_carpet red_moss_carpet yellow_moss_carpet green_dry_leaves yellow_dry_leaves orange_dry_leaves red_dry_leaves pink_dry_leaves"),
('Nether ed End',"soul_grass tall_soul_grass void_grass void_vines end_lichen starry_moss_carpet"),
('Funghi',"brown_mushroom_colony red_mushroom_colony porcini chanterelle green_russula saffron_milk_cap brown_mushroom_carpet red_mushroom_carpet porcini_carpet chanterelle_carpet cremini_carpet st_georges_mushroom_carpet pale_shelf_mushroom oak_shelf_fungus birch_shelf_fungus banded_shelf_fungus golden_shelf_fungus"),
('Ortaggi selvatici e coltivati',"wild_carrots wild_potatoes wild_beetroots wild_cabbages wild_onions wild_onion_patch wild_lettuce_patch wild_tomatoes wild_tomato_patch wild_rice rice_plant lettuces onions tomato_plant tomatoes_on_rope strawberry_bush baobab_fruit hanging_coconut"),
('Mare',"green_coral lime_coral orange_coral light_blue_coral turquoise_coral green_coral_fan lime_coral_fan orange_coral_fan light_blue_coral_fan turquoise_coral_fan yellow_sea_sponge orange_sea_sponge red_sea_sponge purple_sea_sponge light_blue_sea_sponge pink_sea_sponge lime_sea_sponge dead_sea_sponge"),
]
S=64; CW=S+46; cols=10
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',10); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
righe=sum(1+(len(v.split())+cols-1)//cols for _,v in G)
out=Image.new('RGB',(cols*CW+30,righe*(S+30)+20),(40,38,48)); d=ImageDraw.Draw(out); y=10; manca=[]
for titolo,lista in G:
    n=lista.split(); d.text((15,y+8),f'{titolo} ({len(n)})',fill=(255,255,255),font=fb); y+=34
    for i,b in enumerate(n):
        if not os.path.exists(f'blockstates/{b}.json'): manca.append(b); continue
        im=immagine(b); x=15+(i%cols)*CW; yy=y+(i//cols)*(S+30)
        if im: out.paste(im.resize((S,S),0),(x,yy),im.resize((S,S),0))
        else: manca.append(b)
        nm=nome(b); d.text((x,yy+S+2),nm if len(nm)<=19 else nm[:18]+'…',fill=(225,225,230),font=f)
    y+=((len(n)+cols-1)//cols)*(S+30)
out=out.crop((0,0,out.width,y+10)); out.save('/home/claude/doc_img/piante_della_mod.png'); print('manca',manca, sum(len(v.split()) for _,v in G))
