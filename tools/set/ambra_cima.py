"""Cime alternative per la colonna d'ambra (colonna 2): strutture vanilla ricolorate con la rampa dell'ambra."""
from PIL import Image, ImageDraw, ImageFont
src=open('levigate_mix.py').read()
exec(src.split("# A: tutte e sette")[0]); exec("def colora"+src.split("def colora")[1].split("W=96")[0])
def strutt(p):
    im=Image.open(p).convert('RGB').crop((0,0,16,16)); return equalizza([[L(im.getpixel((x,y))) for x in range(16)] for y in range(16)])
opz=[('1 purpur','purpur_pillar_top'),('2 quarzo','quartz_pillar_top'),('3 basalto','polished_basalt_top'),('4 legno scortecciato','stripped_oak_log_top'),('5 ossa','bone_block_top')]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(20+(len(opz)+1)*(W+50),2*W+50),(40,38,48)); d=ImageDraw.Draw(out)
lato=Image.open('col_ambra_2.png').convert('RGB')
out.paste(lato.resize((W,W),0),(10,10)); d.text((10,W+16),'colonna 2 (lato)',fill=(180,180,180),font=f)
for i,(lab,n) in enumerate(opz):
    im=colora(strutt(V+n+'.png'),AMB); im.save(f'ambra_cima_{i+1}.png'); x=10+(i+1)*(W+50)
    out.paste(im.resize((W,W),0),(x,10)); d.text((x,W+16),lab,fill=(255,220,120),font=f)
    # come sta in cima: un blocchetto visto in assonometria semplice (sopra schiacciato + lato)
    s=im.resize((W//2,W//4),0); l=lato.resize((W//2,W//2),0)
    out.paste(s,(x+W//4,W+40)); out.paste(l,(x+W//4,W+40+W//4))
out.save('/home/claude/doc_img/ambra_cima.png')
