from PIL import Image, ImageDraw, ImageFont
from disegni import img, SPU
import colorsys
def rampa(c):
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c])
    return {k:tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,min(1,s*a),min(1,v*b))) for k,a,b in
        (('O',1.25,0.38),('h',1.3,0.28),('d',1.2,0.58),('m',1.05,0.8),('b',0.92,1.0),('l',0.7,1.1),('L',0.45,1.18))}
G=rampa((222,170,40)); R=rampa((178,70,44)); Vi=rampa((150,80,160))
D={}
# A: tubi a canna d'organo, bocche scure in cima
D['A tubi']=img([
"","","....lL","....hh....Lb","...lbbm...hh","...lbmm..lbm",".Lb.lbm..lbmd",".hh.lbmd.bmmd",
".lbmlbmd.bmd.Lb",".lbmbbmd.bmdhh","..bmbmmdlbmdbm","..bmbmdmbmd.bmd","..dmbmdmbmddmd","...OdmdmdmdmdO","....OddOdddOO","",],G)
# B: a barile, larga in basso, bocca grande in alto
D['B barile']=img([
"","","","","...LlbbbbmO","..lhhhhhhhdO","..lbmhhhhmdd","..lbmmbmbmmd",
".lbmbmmbmmdmd",".lbmbmbmmbmdd",".lbbmbmmbmdmd",".lbmbmbmdmdmd","..bmdmbmdmddO","..OdmdmdmddO","...OOddddOO","",],R)
# C: a dita, rami che si piegano
D['C dita']=img([
"","..Lb.......Lb","..lb...Lb..lm","..lbm..lb.lbm","...bm..lbm.bm","...lm..bm.lbm",".Lb.bm.bmlbm",".lbm.bmbmbmd",
"..bm.lbmbmd","...bmlbmbmd..Lb","....bmbmmd.lbm","....lbmbmdlbmd","....lbmmbmbmd","....OdmdmdmdO",".....OddddOO","",],G)
# D: a vaso viola, bordo frastagliato
D['D vaso']=img([
"","","","..L.L..L.L..L","..lhhhhhhhhhd","..lbhhhhhhhmd","...lbmhhhhmd","...lbmbmbmmd",
"....lbmbmmd","....lbmbmmd","....lbmbmdd","...lbmbmdmd","...lbmbmmdd","...OdmdmddO","....OOddOO","",],Vi)
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
sab=Image.open('/home/claude/jar264/assets/minecraft/textures/block/sand.png').convert('RGBA')
vecchia=Image.open('3.png').convert('RGBA')
voci=[('3','prima (scartata)',vecchia)]+[(k.split()[0],k.split()[1],v) for k,v in D.items()]
out=Image.new('RGB',(len(voci)*(W+40)+20,3*W+50),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(voci):
    x=15+i*(W+40); t=im.resize((W,W),0)
    out.paste(t,(x,8+W),t); out.paste(sab.resize((W,W),0),(x,8+2*W))
    a=Image.new('RGBA',(W,2*W),(40,80,190,95)); out.paste(a,(x,8),a)
    d.text((x,8+3*W+4),n,fill=(255,220,120),font=f); d.text((x,8+3*W+20),nome,fill=(230,230,230),font=f)
    if n!='3': im.save('spugna_'+n+'.png')
out.save('/home/claude/doc_img/spugne.png')
