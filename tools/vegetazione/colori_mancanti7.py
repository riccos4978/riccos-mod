"""Settimo giro: lunaria che si apre di notte (come l'eyeblossom), fiori vanilla pallidi, orchidea ciano, verde."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
exec(open('colori_mancanti6.py').read().split('\nvoci=[]\n')[0])
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def ricolora_file(path, fiore, foglie=None):
    im=Image.open(path).convert('RGBA').crop((0,0,16,16)); px=im.load(); grp={'f':[],'v':[]}
    for y in range(16):
        for x in range(16):
            c=px[x,y]
            if not c[3]: continue
            h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]])
            grp['v' if (0.17<h<0.5 and s>0.2) else 'f'].append((x,y))
    for g,r in (('f',fiore),('v',foglie)):
        if not r or not grp[g]: continue
        ls=[sum(px[p][:3]) for p in grp[g]]; lo,hi=min(ls),max(ls)
        for p,l in zip(grp[g],ls): px[p]=r[round((l-lo)/max(1,hi-lo)*(len(r)-1))]+(255,)
    return im
LUN=dict(PAL,w=(176,178,180),W=(210,212,214),X=(236,238,240),q=(140,142,146),k=(96,92,100),c=(120,122,124),C=(150,152,154),o=(230,120,30),O2=(250,170,60),Y=(255,214,110))
LUN['T']=(250,170,60)
base=["....m..m","...lLlmm.lLl","..lbLbmmLbLbl","...dbbmmmbbd","....OdmmdO"]
# di giorno: i dischi sono chiusi, sottili e grigio scuro, girati di taglio
giorno=img([
"....c........c","....C........C","....c..c.....c","...m...C....m","...m...c...m",".c..m..m...m..c",
".C..m..m..m...C",".c..m.m...m...c","..m..mm..m...m","...m.m..m...m","....mm.m..mm","....mmmm.m",]+base[1:],LUN)
# di notte: i dischi si aprono a moneta d'argento e dentro si vedono i pistilli arancioni
notte=img([
"...WX.......WX","..wXTq.....wXTq","..qWw..WX..qWw","...m..wXTq..m","...m..qWw...m","WX..m..m...m.WX",
"XTq.m..m..m.wXT","Ww..m.m...m.qWw",".m...mm..m...m","..m..m..m...m","...m.m.m..mm","....mmmm.m",]+base[1:],LUN)
voci=[('grigio|2 lunaria, di giorno',ombreggia(giorno)),('grigio|2 lunaria, di notte',ombreggia(notte))]
# luce dei pistilli di notte (come la texture "emissive" dell'eyeblossom): solo i pixel arancioni
em=Image.new('RGBA',(16,16)); 
for y in range(16):
    for x in range(16):
        if notte.getpixel((x,y))[:3]==LUN['T']: em.putpixel((x,y),LUN['T']+(255,))
em.save('lunaria_notte_luce.png')
PALL=[(64,66,66),(98,100,100),(140,140,142),(184,184,186),(222,222,224)]
voci.append(('grigio|1A papavero pallido',ricolora_vanilla('poppy',PALL,STELO_PALLIDO)))
voci.append(('grigio|1B mughetto pallido',ricolora_vanilla('lily_of_the_valley',PALL,STELO_PALLIDO)))
CIA=[(8,70,86),(16,112,128),(36,160,176),(110,210,220),(200,244,246)]
voci.append(('ciano|2 orchidea ciano',ricolora_file(R+'white_orchid.png',CIA)))
VER=[(20,60,30),(40,100,40),(70,140,56),(120,186,90),(190,230,150)]
FOG_SCURE=[(10,30,36),(20,52,56),(32,76,76),(48,100,96),(70,126,116)]
voci.append(('verde|2A torcia verde',ricolora_vanilla('torchflower',VER,FOG_SCURE)))
voci.append(('verde|2B orchidea verde',ricolora_file(R+'white_orchid.png',VER,FOG_SCURE)))
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
pale=Image.open(VB+'block/pale_moss_block.png').convert('RGBA').resize((W,W),0)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
cols=4; RH=2*W+56
out=Image.new('RGB',(cols*(W+70)+20,2*RH+10),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(voci):
    c,nome=k.split('|'); x=15+(i%cols)*(W+70); y=10+(i//cols)*RH
    notturno='notte' in nome
    if notturno: d.rectangle((x-6,y-6,x+W+6,y+2*W+6),fill=(16,18,34))
    t=im.resize((W,W),0)
    if notturno:   # luce arancione intorno ai pistilli
        g=em.resize((W,W),0); 
        from PIL import ImageFilter
        alone=g.filter(ImageFilter.GaussianBlur(6)); out.paste(alone,(x,y),alone)
    out.paste(t,(x,y),t); out.paste(pale if c=='grigio' else grass,(x,y+W))
    d.text((x,y+2*W+10),c,fill=(170,170,180),font=f); d.text((x,y+2*W+26),nome,fill=(255,220,120),font=f)
    im.save(f"colore7_{c}_{nome.split(' ')[0].replace(',','')}{'_notte' if notturno else ''}.png")
out.save('/home/claude/doc_img/colori_mancanti_7.png')
