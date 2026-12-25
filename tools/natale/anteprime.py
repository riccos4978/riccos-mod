import sys; sys.path.insert(0,'.')
import regali
from PIL import Image, ImageDraw, ImageFont
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',18)
ch=regali.chest_regali(); sh=regali.shulker_regali()
S=4
vis=[('rif. Natale vanilla',Image.open(regali.C+'christmas.png'))]+[(n,ch['christmas_'+k]) for n,k in [('1 Rame','copper'),('2 Rame esposto','copper_exposed'),('3 Rame corroso','copper_weathered'),('4 Rame ossidato','copper_oxidized'),('5 Ender chest','ender')]]
out=Image.new('RGB',(3*(64*S+30)+30,2*(52*S+50)+30),(40,40,46)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(vis):
    x=30+(i%3)*(64*S+30); y=20+(i//3)*(52*S+50)
    t=im.convert('RGBA').crop((0,0,64,52)).resize((64*S,52*S),Image.NEAREST); bg=Image.new('RGBA',t.size,(60,60,68,255)); bg.alpha_composite(t); out.paste(bg,(x,y+30))
    d.text((x,y),n,font=f,fill=(240,240,240))
out.save('/mnt/user-data/outputs/regali_chest.png')
S=3; nomi=list(sh.items())
cols=6; out=Image.new('RGB',(cols*(64*S+20)+20,((len(nomi)+cols-1)//cols)*(52*S+44)+20),(40,40,46)); d=ImageDraw.Draw(out)
fs=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
for i,(n,im) in enumerate(nomi):
    x=20+(i%cols)*(64*S+20); y=10+(i//cols)*(52*S+44)
    t=im.convert('RGBA').crop((0,0,64,52)).resize((64*S,52*S),Image.NEAREST); bg=Image.new('RGBA',t.size,(60,60,68,255)); bg.alpha_composite(t); out.paste(bg,(x,y+22))
    nome=n.replace('shulker_gift','').strip('_') or 'senza colore'
    d.text((x,y),f'{i+1} {nome}',font=fs,fill=(240,240,240))
out.save('/mnt/user-data/outputs/regali_shulker.png')
