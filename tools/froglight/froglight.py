"""Luci di rana nei colori nuovi: dalla luce di rana più vicina (della mod o vanilla), con la tinta spostata sul colore nuovo.
Sposta tinta, saturazione e luminosità medie dei pixel colorati, così restano le ombre e le venature della texture."""
import colorsys, numpy as np
from PIL import Image
M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/froglight/'
V='/home/claude/jar264/assets/minecraft/textures/block/'
FONTE={'bordeaux':M+'red_froglight_{}.png','coral':M+'red_froglight_{}.png','sage':V+'verdant_froglight_{}.png',
       'ochre':V+'ochre_froglight_{}.png','lilac':V+'pearlescent_froglight_{}.png','aquamarine':M+'cyan_froglight_{}.png'}
# colore della luce di rana (più chiaro del colorante: è un blocco che fa luce)
OBIETTIVO={'bordeaux':(150,28,62),'coral':(248,124,96),'sage':(128,170,100),'ochre':(214,160,62),'lilac':(150,100,214),'aquamarine':(128,226,206)}
def ricolora(src,target):
    a=np.array(Image.open(src).convert('RGBA')).astype(float)/255
    hsv=np.array([[colorsys.rgb_to_hsv(*p[:3]) for p in riga] for riga in a])
    col=(hsv[:,:,1]>0.12)&(a[:,:,3]>0)
    tutti=(a[:,:,3]>0)
    import math
    h0=math.atan2(np.sin(hsv[col][:,0]*2*math.pi).mean(),np.cos(hsv[col][:,0]*2*math.pi).mean())/(2*math.pi)%1
    s0=hsv[col][:,1].mean(); v0=hsv[col][:,2].mean()
    ht,st,vt=colorsys.rgb_to_hsv(*[c/255 for c in target])
    out=a.copy()
    for y in range(a.shape[0]):
        for x in range(a.shape[1]):
            if not tutti[y,x]: continue
            h,s,v=hsv[y,x]
            if not col[y,x]:
                # centro chiaro: prende appena la tinta del colore nuovo, come il centro pallido delle luci vanilla
                out[y,x,:3]=colorsys.hsv_to_rgb(ht,min(0.22,st*0.3),v); continue
            out[y,x,:3]=colorsys.hsv_to_rgb((h-h0+ht)%1,min(st*1.15,s*st/max(s0,.01)),min(1,v*vt/max(v0,.01)))
    return Image.fromarray((out*255).astype(np.uint8),'RGBA')
def tutte():
    return {(c,lato):ricolora(FONTE[c].format(lato),OBIETTIVO[c]) for c in FONTE for lato in ('side','top')}
if __name__=='__main__':
    from PIL import ImageDraw, ImageFont
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
    t=tutte(); nomi={'bordeaux':'1 bordeaux','coral':'2 corallo','sage':'3 salvia','ochre':'4 ocra','lilac':'5 lilla','aquamarine':'6 acqua marina'}
    S=96; out=Image.new('RGB',(6*(2*S+40)+30,S+70),(40,40,46)); d=ImageDraw.Draw(out)
    for i,c in enumerate(FONTE):
        x=30+i*(2*S+40); d.text((x,10),nomi[c],font=f,fill=(240,240,240))
        for j,l in enumerate(('side','top')):
            out.paste(t[(c,l)].convert('RGB').resize((S,S),0),(x+j*(S+4),36))
    out.save('/mnt/user-data/outputs/luci_di_rana.png')
