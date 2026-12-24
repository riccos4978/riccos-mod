from PIL import Image, ImageDraw, ImageFont
import spugne
from spugne import rampa, img
forma=[
"","","....lL","....hh....Lb","...lbbm...hh","...lbmm..lbm",".Lb.lbm..lbmd",".hh.lbmd.bmmd",
".lbmlbmd.bmd.Lb",".lbmbbmd.bmdhh","..bmbmmdlbmdbm","..bmbmdmbmd.bmd","..dmbmdmbmddmd","...OdmdmdmdmdO","....OddOdddOO","",]
col=[('1','gialla',(200,170,90)),('2','arancione',(196,128,72)),('3','rossa',(160,78,66)),('4','viola',(128,90,138)),
     ('5','azzurra',(96,134,156)),('6','rosa',(190,130,140)),('7','verde lime',(140,160,88))]
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
sab=Image.open('/home/claude/jar264/assets/minecraft/textures/block/sand.png').convert('RGBA')
out=Image.new('RGB',(len(col)*(W+30)+20,3*W+50),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,c) in enumerate(col):
    im=img(forma,rampa(c)); im.save(f'spugna_tubi_{n}.png')
    x=15+i*(W+30); t=im.resize((W,W),0)
    out.paste(t,(x,8+W),t); out.paste(sab.resize((W,W),0),(x,8+2*W))
    a=Image.new('RGBA',(W,2*W),(40,80,190,60)); out.paste(a,(x,8),a)
    d.text((x,8+3*W+4),n,fill=(255,220,120),font=f); d.text((x,8+3*W+20),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/spugne.png')
