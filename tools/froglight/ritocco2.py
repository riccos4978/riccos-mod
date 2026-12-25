"""Luci di rana dei colori scuri rifatte come quelle vanilla: bordo colorato e centro quasi bianco, così sembrano luci."""
import sys; sys.path.insert(0,'.')
import bordeaux as B, froglight as F
from PIL import Image, ImageDraw, ImageFont
ALTRE={'coral':((218,88,66),(255,232,222)),'sage':((100,132,80),(240,248,228)),'ochre':((196,128,30),(255,240,206)),
       'aquamarine':((36,166,146),(226,252,244)),'cream':((196,156,96),(255,250,234))}
NUOVE={'bordeaux':((150,28,60),(255,222,230)),'lilac':((138,98,200),(246,236,255)),'forest':((30,92,52),(222,244,222)),
       'teal':((14,128,132),(218,250,246)),'mauve':((150,78,120),(252,228,240))}
IT={'coral':'corallo','sage':'salvia','ochre':'ocra scura','aquamarine':'acqua marina','cream':'crema','bordeaux':'bordeaux','lilac':'lilla','forest':'verde bosco','teal':'turchese','mauve':'malva'}
if __name__=='__main__':
    NUOVE=ALTRE
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
    S=64; W=2*S+40; out=Image.new('RGB',(150+2*W,len(NUOVE)*(S+40)+50),(30,30,36)); d=ImageDraw.Draw(out)
    d.text((150,8),'adesso',font=f,fill=(200,200,200)); d.text((150+W,8),'ritoccata',font=f,fill=(200,200,200))
    for r,(c,v) in enumerate(NUOVE.items()):
        y=30+r*(S+40); d.text((10,y+S//2-8),f'{r+6} {IT[c]}',font=f,fill=(255,220,120))
        for j,l in enumerate(('side','top')):
            out.paste(Image.open(F.M+f'{c}_froglight_{l}.png').convert('RGB').resize((S,S),0),(150+j*(S+4),y))
            im=B.ricolora2(F.FONTE['bordeaux'].format(l),*v); im.save(f'/tmp/rit_{c}_{l}.png')
            out.paste(im.convert('RGB').resize((S,S),0),(150+W+j*(S+4),y))
    out.save('/mnt/user-data/outputs/luci_di_rana.png')
