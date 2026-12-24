"""Sesto giro: grigi (allium pallido dalla sagoma vanilla, lunaria), ciano (fiordaliso ciano vanilla), verde (calla con foglie scure)."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
exec(open('colori_mancanti3.py').read().split('\nD={}\n')[0])
VB='/home/claude/jar264/assets/minecraft/textures/'
def ricolora_vanilla(nome, fiore, foglie=None):
    """Sagoma vanilla: il fiore prende la rampa 'fiore'; se 'foglie' c'è, anche il verde viene ricolorato."""
    im=Image.open(VB+'block/'+nome+'.png').convert('RGBA').crop((0,0,16,16)); px=im.load()
    grp={'f':[],'v':[]}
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
PALLIDE=[(64,66,66),(98,100,100),(140,140,142),(184,184,186),(222,222,224)]
STELO_PALLIDO=[(48,52,48),(70,76,70),(92,98,90),(116,122,112),(142,148,136)]
voci=[]
voci.append(('grigio|1 allium pallido',ricolora_vanilla('allium',PALLIDE,STELO_PALLIDO)))
LUN=dict(PAL,w=(176,178,180),W=(210,212,214),X=(236,238,240),q=(140,142,146),k=(96,92,100))
# lunaria: rametti con i dischetti d'argento traslucidi (i semi), come monete appese
voci.append(('grigio|2 lunaria',ombreggia(img([
"...WX.......WX",
"..wXWq.....wXWq",
"..qWw..WX..qWw",
"...m..wXWq..m",
"...m..qWw...m",
"WX..m..m...m.WX",
"XWq.m..m..m.wXW",
"Ww..m.m...m.qWw",
".m...mm..m...m",
"..m..m..m...m",
"...m.m.m..mm",
"....mmmm.m",
"...lLlmm.lLl",
"..lbLbmmLbLbl",
"...dbbmmmbbd",
"....OdmmdO",],LUN))))
voci.append(('ciano|2 fiordaliso ciano',ricolora_vanilla('cornflower',[(8,70,86),(16,112,128),(36,160,176),(110,210,220),(200,244,246)])))
CAL2=dict(O=(10,30,36),d=(20,52,56),m=(32,76,76),b=(48,100,96),l=(70,126,116),L=(96,150,136),g=(110,170,80),G=(150,206,110),H=(204,236,160),x=(70,124,56),y=(232,208,90))
voci.append(('verde|2 calla verde',ombreggia(img([
"","","........H","......HGHg",".....HGgyg",".....GgyGx",".....xGgGx","......xGx",
"......m","..L....m","..lL...m..L","..lbL..m.Ll","...lbL.mLbl","....dbLmbd","....OdmmdO","....OOdOO",],CAL2))))
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
pale=Image.open(VB+'block/pale_moss_block.png').convert('RGBA').resize((W,W),0)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
out=Image.new('RGB',(len(voci)*(W+60)+20,2*W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(voci):
    c,nome=k.split('|'); x=15+i*(W+60); y=10
    t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(pale if c=='grigio' else grass,(x,y+W))
    d.text((x,y+2*W+4),c,fill=(170,170,180),font=f); d.text((x,y+2*W+20),nome,fill=(255,220,120),font=f)
    im.save(f"colore6_{c}_{nome.split(' ')[0]}.png")
out.save('/home/claude/doc_img/colori_mancanti_6.png')
