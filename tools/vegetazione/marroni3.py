"""Piante marroni del deserto: rosa di Gerico (palla di rametti secchi arricciati) e welwitschia (due foglie larghe e lunghissime, sfilacciate, con i coni)."""
from PIL import Image, ImageDraw, ImageFont
exec(open('fiori_nuovi.py').read().split('\nD={}\n')[0])
SEC=dict(O=(46,30,18),d=(76,52,30),m=(108,76,44),b=(140,104,62),l=(172,136,88),L=(204,170,120))
WEL=dict(O=(40,34,18),d=(70,60,30),m=(100,88,46),b=(132,116,64),l=(164,146,88),L=(196,178,120),c=(110,50,30),C=(160,80,44))
D={}
# rosa di Gerico: palla bassa di rametti secchi arricciati verso l'interno, con i buchi tra i rametti
D['1 rosa di Gerico']=img([
"","","","","","","","....LlL.lL","..lLbm.lbmLl",
".lbm.lLb.mbml",".bm.lbmlb..bm","lb.lbm.bmlb.mb",".mlbm.lbm.bmd.","..dmbmdmbmdmd","...dmdmdmdd","....OdOdO",],SEC)
# welwitschia: due foglie larghe stese sulla sabbia che si sfilacciano in punta, al centro i coni rossi
D['2 welwitschia']=img([
"","","","","","","","......CcC",
".....cCCcc","..lLlbCcmlLl",".lLblbmdmblbLl","lLbLbmdOdmbLbLl",".lbmbdOOdmdbmb.","l.bmd.OO.dmb.l",".lb.d....d.bl.","l..l......l..l",],WEL)
S=8; W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13)
V='/home/claude/jar264/assets/minecraft/textures/block/'
sab=Image.open(V+'sand.png').convert('RGBA').resize((W,W),0); g=Image.open(V+'grass_block_side.png').convert('RGBA').resize((W,W),0)
voci=[('elenio bronzo (approvato)',Image.open('marrone_3.png').convert('RGBA'),g)]+[(k,ombreggia(im),sab) for k,im in D.items()]
out=Image.new('RGB',(3*(W+80)+20,2*W+50),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im,sotto) in enumerate(voci):
    if k[0].isdigit(): im.save('marrone_deserto_'+k.split()[0]+'.png')
    x=15+i*(W+80); out.paste(im.resize((W,W),0),(x,8),im.resize((W,W),0)); out.paste(sotto,(x,8+W))
    s=im.resize((32,32),0); out.paste(s,(x+W+8,8+W-32),s); d.text((x,2*W+16),k,fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/marroni.png')
