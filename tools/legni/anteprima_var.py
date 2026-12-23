from PIL import Image, ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
F2=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
VO='/tmp/varianti/'
NOMI=[('jacaranda','A. Jacaranda'),('beech','B. Faggio'),('palo_verde','C. Palo verde'),('soul','D. Anime'),('end','E. End')]
S=96;G=14
righe=[]
for k,nome in NOMI: righe.append((f'{nome}: foglie',[f'{VO}{k}_foglie_{i}.png' for i in (1,2,3)],'tile'))
for k,nome in NOMI: righe.append((f'{nome}: alberello',[f'{VO}{k}_alberello_{i}.png' for i in (1,2,3)],'one'))
righe.append(('B. Faggio: tronco',[f'{VO}beech_tronco_{i}.png' for i in (1,2,3)],'tile'))
righe.append(('E. End: porta',[f'{VO}end_porta_{i}.png' for i in (1,2,3)],'door'))
# due colonne di righe per stare in pagina
col_w=230+3*(S+G)+20
H_r=lambda t: (2*S if t=='door' else S)+30
meta=(len(righe)+1)//2
W=Image.new('RGB',(2*col_w+10, 20+max(sum(H_r(r[2]) for r in righe[:meta]),sum(H_r(r[2]) for r in righe[meta:]))+20),(40,40,46)); d=ImageDraw.Draw(W)
n=0
for c,blocco in enumerate((righe[:meta],righe[meta:])):
    y=14; x0=10+c*col_w
    for nome,files,tipo in blocco:
        n+=1; d.text((x0,y+S//2-8),f'{n}. {nome}',fill=(255,255,255),font=F2)
        for j,f in enumerate(files):
            x=x0+230+j*(S+G); d.text((x,y-2),f'{n}.{j+1}',fill=(200,200,200),font=fo)
            t=Image.open(f).convert('RGBA')
            if tipo=='tile':
                tl=Image.new('RGBA',(32,32))
                for a in (0,16):
                    for b in (0,16): tl.paste(t,(a,b))
                im=tl.resize((S,S),Image.NEAREST)
            elif tipo=='door': im=t.resize((S//2*1,S*2),Image.NEAREST) if False else t.resize((S,S*2),Image.NEAREST)
            else: im=t.resize((S,S),Image.NEAREST)
            W.paste(im,(x,y+14),im)
        y+=H_r(tipo)+4
W.save('/mnt/user-data/outputs/legni_varianti.png')
