"""Marroni nuovi: cardo dei lanaioli (teste spinose secche), fritillaria bruna (campanella a scacchi), elenio bronzo (margherita con i petali piegati in giù)."""
from PIL import Image, ImageDraw, ImageFont
exec(open('fiori_nuovi.py').read().split('\nD={}\n')[0])
TEA=dict(VERDE,O=(50,36,22),d=(80,58,34),m=(112,84,50),b=(146,112,70),l=(178,142,96),L=(206,174,128),c=(92,62,34),C=(130,92,52),E=(170,128,78),F=(200,160,104))
FRB=dict(VERDE,c=(70,40,26),C=(110,66,40),E=(150,98,62),F=(190,140,100))
ELE=dict(VERDE,c=(80,36,18),C=(130,64,26),E=(176,98,36),F=(210,138,60),k=(40,24,14),K=(70,44,24))
D={}
# cardo dei lanaioli: steli dritti e secchi, in cima teste ovali spinose con il collare di brattee
D['1 cardo dei lanaioli']=img([
"...F......F","..FCF....FCF","..CEC....CEC","..ECE.F..ECE","..CEC.FCF.CEC","l.FCF.CEC.FCF.l",".lb.b.ECE.b.lb","...b..CEC..b",
"...m.lFCFl.m","...m...b...m","...m...m..m","..lm...m..m.l","..lbm..m.m.lb","...bdlmmmlbd","....dbmmmbd","....OdmmdO",],TEA)
# fritillaria bruna: stelo dritto che si piega solo in cima, campanella a scacchi chiari e scuri che pende
D['2 fritillaria bruna']=img([
"","..mm",".m..m",".m...m....mm",".m...FE..m..m",".m...EC..m...m",".m...FE..m...FE",".m...Cc..m...EC",
".m........m..FE",".m.......m...Cc","..m.....m","..lm...m...l","...bl.m...lb","...dblmmm.lbd","....dbmmmbd","....OdmmdO",],FRB)
# elenio bronzo: margherite con i petali piegati in giù intorno a un cuore bruno a cupola
D['3 elenio bronzo']=img([
"","","...kK.......kK","..KkkK.....KkkK",".FEkkEF...FEkkEF",".ECEECE...ECEECE"[:16],".C.CC.C...C.CC.C","....m.......m",
"....m...kK..m","....m..KkkK.m","..l.m.FEkkEFm.l","..lbm.ECEECE.lb","...bl.C.CC.C.lb","...dbl.mm..bd","....dbmmmbd","....OdmmdO",],ELE)
S=8; W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13)
V='/home/claude/jar264/assets/minecraft/textures/block/'
g=Image.open(V+'grass_block_side.png').convert('RGBA').resize((W,W),0)
out=Image.new('RGB',(3*(W+80)+20,2*W+50),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(D.items()):
    im=ombreggia(im); im.save('marrone_'+k.split()[0]+'.png'); x=15+i*(W+80)
    out.paste(im.resize((W,W),0),(x,8),im.resize((W,W),0)); out.paste(g,(x,8+W))
    s=im.resize((32,32),0); out.paste(s,(x+W+8,8+W-32),s); d.text((x,2*W+16),k,fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/marroni.png')
