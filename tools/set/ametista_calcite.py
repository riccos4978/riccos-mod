"""Ametista levigata sulla struttura della calcite (che in vanilla avvolge già i geodi d'ametista)."""
from PIL import Image, ImageDraw, ImageFont
src=open('levigate_mix.py').read()
exec(src.split("# A: tutte e sette")[0])
exec("def colora"+src.split("def colora")[1].split("W=96")[0])
M['calcite']=mappa('calcite')
cal=M['calcite']
# 1 calcite sola; 2 calcite con il bordo smussato della levigata B; 3 calcite più scura, con meno chiari
B=equalizza(media(lev,[1,1,1,1,1,1,4]))
bordo=lambda x,y: x in (0,15) or y in (0,15)
v1=equalizza(cal)
v2=[[B[y][x] if bordo(x,y) else 0.15+0.75*v1[y][x] for x in range(16)] for y in range(16)]
v3=[[0.05+0.72*v1[y][x] for x in range(16)] for y in range(16)]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
mix=[('1 calcite',v1),('2 calcite con bordo',v2),('3 calcite più scura',v3)]
out=Image.new('RGB',(20+6*(W+14),W+70),(40,38,48)); d=ImageDraw.Draw(out)
d.text((10,6),'blocco singolo',fill=(255,220,120),font=fb); d.text((10+3*(W+14),6),'pavimento 3x3',fill=(255,220,120),font=fb)
for i,(lab,m) in enumerate(mix):
    im=colora(m,AME); im.save(f'levcal_ametista_{i+1}.png'); x=10+i*(W+14); y=30
    out.paste(im.resize((W,W),0),(x,y)); d.text((x,y+W+4),lab,fill=(230,230,230),font=f)
    t=im.resize((W//3,W//3),0); x2=10+(3+i)*(W+14)
    for a in range(3):
        for b in range(3): out.paste(t,(x2+a*(W//3),y+b*(W//3)))
    d.text((x2,y+W+4),str(i+1),fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/ametista_calcite.png')
