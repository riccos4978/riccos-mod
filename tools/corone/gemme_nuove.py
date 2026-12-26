"""Corone: aggiunge citrino, zaffiro e quarzo rosa alle gemme che c'erano già (ametista, diamante, lapislazzuli,
quarzo, rubino, smeraldo). Si parte dalla gemma d'ametista e la si ricolora con la palette del trim del cristallo,
tono per tono (dal più chiaro al più scuro), così la forma resta identica."""
import json, os
from PIL import Image, ImageDraw, ImageFont
A='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
D='/home/claude/riccos-mod/src/main/resources/data/riccos/recipe/'
METALLI={'rame':('copper','minecraft:copper_helmet','copper'),'ferro':('iron','minecraft:iron_helmet','iron'),'oro':('golden','minecraft:golden_helmet','gold'),
         'diamante':('diamond','minecraft:diamond_helmet','diamond'),'netherite':('netherite','minecraft:netherite_helmet','netherite')}
NUOVE={'citrino':('citrine','riccos:citrine_shard'),'zaffiro':('sapphire','riccos:sapphire_shard'),'quarzo_rosa':('rose_quartz','riccos:rose_quartz_shard')}
VECCHIE=['ametista','diamante','lapislazzuli','quarzo','rubino','smeraldo']
def pal(c): im=Image.open(A+f'textures/palettes/trim/{c}.png').convert('RGB'); return [im.getpixel((x,0)) for x in range(im.width)]
def lum(p): return 0.3*p[0]+0.59*p[1]+0.11*p[2]
def ricolora_gemma(im, mask, p):
    """i pixel della gemma (mask) prendono il tono della palette nella stessa posizione di luminosità dell'ametista"""
    im=im.copy(); vals=sorted({im.getpixel(q)[:3] for q in mask},key=lum,reverse=True)
    idx={v:round(i*(len(p)-2)/max(1,len(vals)-1)) for i,v in enumerate(vals)}   # l'ultimo tono (quasi nero) si lascia stare
    for q in mask:
        a=im.getpixel(q); im.putpixel(q,p[idx[a[:3]]]+(a[3],))
    return im
def maschera(con,senza):
    return [(x,y) for y in range(con.height) for x in range(con.width) if con.getpixel((x,y))!=senza.getpixel((x,y)) and con.getpixel((x,y))[3]>0]
def genera(scrivi=True):
    ov=Image.open(A+'textures/item/gemma_ametista.png').convert('RGBA'); mo=[(x,y) for y in range(16) for x in range(16) if ov.getpixel((x,y))[3]>0]
    out={}
    for g,(c,item) in NUOVE.items():
        p=pal(c); icona=ricolora_gemma(ov,mo,p); out[('icona',g)]=icona
        if scrivi: icona.save(A+f'textures/item/gemma_{g}.png')
        for m,(en,elmo,_) in METALLI.items():
            base=Image.open(A+f'textures/entity/equipment/humanoid/{en}_crown.png').convert('RGBA')
            am=Image.open(A+f'textures/entity/equipment/humanoid/corona_{m}_ametista.png').convert('RGBA')
            t=ricolora_gemma(am,maschera(am,base),p); out[(m,g)]=t
            if not scrivi: continue
            t.save(A+f'textures/entity/equipment/humanoid/corona_{m}_{g}.png')
            json.dump({"layers":{"humanoid":[{"texture":f"riccos:corona_{m}_{g}"}]}},open(A+f'equipment/corona_{m}_{g}.json','w'),indent=1)
            json.dump({"parent":"minecraft:item/generated","textures":{"layer0":f"riccos:item/corona_{m}","layer1":f"riccos:item/gemma_{g}"}},open(A+f'models/item/corona_{m}_{g}.json','w'),indent=1)
            r=json.load(open(D+f'corona_{m}_ametista.json'))
            r['addition']=item; r['result']['components']['minecraft:custom_model_data']['strings']=[g]
            r['result']['components']['minecraft:equippable']['asset_id']=f'riccos:corona_{m}_{g}'
            json.dump(r,open(D+f'corona_{m}_{g}.json','w'),indent=1)
            f=A+f'items/{en}_crown.json'; d=json.load(open(f)); cs=d['model']['cases']
            if not any(x['when']==g for x in cs): cs.append({"when":g,"model":{"type":"minecraft:model","model":f"riccos:item/corona_{m}_{g}"}})
            json.dump(d,open(f,'w'),indent=1)
    return out
if __name__=='__main__':
    import sys
    o=genera(scrivi='--scrivi' in sys.argv)
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11)
    S=56; cols=VECCHIE+list(NUOVE)
    out=Image.new('RGB',(110+len(cols)*(S+14),len(METALLI)*(S+14)+40),(46,46,52)); d=ImageDraw.Draw(out)
    for j,g in enumerate(cols): d.text((110+j*(S+14),8),f'{j+1} {g.replace("_"," ")}',font=f,fill=(255,220,120) if g in NUOVE else (210,210,210))
    for i,m in enumerate(METALLI):
        y=28+i*(S+14); d.text((10,y+S//2-6),'corona '+m,font=f,fill=(240,240,240))
        for j,g in enumerate(cols):
            ic=Image.open(A+f'textures/item/corona_{m}.png').convert('RGBA')
            ov=o[('icona',g)] if g in NUOVE else Image.open(A+f'textures/item/gemma_{g}.png').convert('RGBA')
            ic.alpha_composite(ov); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(ic)
            out.paste(bg.convert('RGB').resize((S,S),0),(110+j*(S+14),y))
    out.save('/mnt/user-data/outputs/corone_gemme.png')
