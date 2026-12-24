from PIL import Image, ImageDraw, ImageFont
from spugne import rampa, img
# buchi: tono 'd' (non nero), di forme diverse; bordo bitorzoluto
P=rampa((200,150,80))
C1=[  # tondeggiante bitorzoluta, buchi irregolari
"","","","......lb.lb","....lLLblLbm","...lLbmbLbbmd","..lLbdbbbmdbmd","..Lbbdmbbbbbmd",
".lLbbbbbdmbbmd",".lbmdbbbbdbbmmd","..bbdmbmbbbmdd","..lbbbbdmbmmdO","...bmbbbbmmdO","...OdmdmmddO","....OOddOOO","",]
C2=[  # a cuscinetto, buchi grandi e piccoli
"","","","","...lb..lLb","..lLLbLLLbm",".lLbbdbbmbbmd",".lbdmbbbbbdmd",
".Lbbbbmdbbbmd",".lbbdbbdmbbmdd","..bmbbbbbbdmd","..lbbdmbbmmddO","...bbbbmmmddO","...OddmmdddO","....OOOOOOO","",]
C3=[  # strappata dalla spugna a tubi: due bocche in cima
"","","","....lL...lL","...lhhb.lhhb","...lbbm.lbbm","..lLbbmbLbbmd","..lbbdbbbdbmd",
".lLbbbbmbbbmd",".lbdmbbbbdbmd",".lbbbbdbbbmdd","..bbmbbbbmmdd","..lbbbdbmmddO","...OdmmdmddO","....OOddOO","",]
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(W+50)+20,W+56),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,r) in enumerate((('C1','bitorzoluta',C1),('C2','cuscinetto',C2),('C3','con le bocche',C3))):
    im=img(r,P); im.save(f'spugna_pulizia_{n}.png')
    x=15+i*(W+50); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/spugna_pulizia.png')
