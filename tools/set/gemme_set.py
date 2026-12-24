"""Set delle altre gemme (citrino, quarzo rosa, zaffiro): levigata come quella d'ametista (calcite con il bordo smussato)
e mattoni sulla struttura dei mattoni di fango. Più i mattoni d'ametista e d'ambra risaturati, con la stessa forma."""
from PIL import Image, ImageDraw, ImageFont
src=open('levigate_mix.py').read()
exec(src.split("# A: tutte e sette")[0]); exec("def colora"+src.split("def colora")[1].split("W=96")[0])
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
GEM={'citrino':(rampa(0.125,9,0.88,0.42,0.30,0.98,caldo=-0.035),'citrine'),
     'quarzo rosa':(rampa(0.955,9,0.72,0.24,0.34,1.00,caldo=-0.02),'rose_quartz'),
     'zaffiro':(rampa(0.625,9,0.92,0.42,0.18,0.96,caldo=0.02),'sapphire')}
Bm=equalizza(media(lev,[1,1,1,1,1,1,4])); cal=equalizza(mappa('calcite'))
bordo=lambda x,y: x in (0,15) or y in (0,15)
levig=[[Bm[y][x] if bordo(x,y) else 0.15+0.75*cal[y][x] for x in range(16)] for y in range(16)]
def strutt(path):
    im=Image.open(path).convert('RGB').crop((0,0,16,16)); return equalizza([[L(im.getpixel((x,y))) for x in range(16)] for y in range(16)])
fango=strutt(V+'mud_bricks.png')
righe=[]
for nm,(R,id_) in GEM.items():
    l=colora(levig,R); l.save(f'polished_{id_}.png'); m=colora(fango,R); m.save(f'{id_}_bricks.png')
    righe.append((nm,[('grezzo (c\'è già)',Image.open(T+id_+'_block.png').convert('RGB').crop((0,0,16,16)),0),('levigato',l,1),('mattoni',m,1)]))
# ametista e ambra: mattoni risaturati, stessa forma
am=colora(strutt(V+'deepslate_bricks.png'),AME); am.save('amethyst_bricks.png')
ab=colora(strutt(T+'ambra/amber_bricks.png'),AMB); ab.save('amber_bricks.png')
righe.append(('ametista',[('mattoni prima',Image.open('/home/claude/riccos-mod/tools/ametista/A_deepslate_bricks.png').convert('RGB'),0),('mattoni sistemati',am,1),('colonna (per confronto)',Image.open('col_ametista_1.png').convert('RGB'),0)]))
righe.append(('ambra',[('mattoni prima',Image.open(T+'ambra/amber_bricks.png').convert('RGB').crop((0,0,16,16)),0),('mattoni sistemati',ab,1),('levigata (per confronto)',Image.open('levmix_ambra_C.png').convert('RGB'),0)]))
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(130+3*(W+60)+3*(W//3)*3,len(righe)*(W+40)+20),(40,38,48)); d=ImageDraw.Draw(out); n=1
for r,(nm,v) in enumerate(righe):
    y=12+r*(W+40); d.text((10,y+W//2-8),nm,fill=(255,255,255),font=fb)
    for i,(lab,im,k) in enumerate(v):
        x=130+i*(W+60)
        if k: d.rectangle((x-3,y-3,x+W+2,y+W+2),outline=(255,220,120),width=2)
        out.paste(im.resize((W,W),0),(x,y)); d.text((x,y+W+6),(f'{n} ' if k else '')+lab,fill=(255,220,120) if k else (180,180,180),font=f); n+=k
    # muro 3x3 dei mattoni nuovi
    t=v[1 if r>=3 else 2][1].resize((W//3,W//3),0); x2=130+3*(W+60)
    for a in range(3):
        for b in range(3): out.paste(t,(x2+a*(W//3),y+b*(W//3)))
out.save('/home/claude/doc_img/gemme_set.png')
