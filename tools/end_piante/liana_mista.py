exec(open('disegna.py').read().split("# muschio e lichene")[0])
M={}
M['7C liane del vuoto, poche perline']=img([
"...dm.......dm",
"...mb......lmb",
"..lbm.......bd",
".lb.dm.....dm",
"....mb.....m.l",
"....bdl...dLgL",
"...lm.....mbl",
"..LbdL.....bdl",
"..LgL.m...lm.lb",
"...d.mbl...bd",
"...dm.lb...dm",
"..lmb......mb",
".lb.d.....lbd",
"....dm...lb.dm",
"....mb......mb",
"...dm.......dm",
],ERBA)
M['7D liane del vuoto, perline in punta']=img([
"...dm.......dm",
"...mb......lmb",
"..lbm.......bd",
".lb.dm.....dm",
"....mb.....mbl",
"....bdl...dm.lb",
"...lm.....mb",
"..lbd......bdl",
"....dm....lm.lb",
"....mbl....bd",
"...dm.lb...dm",
"..lmb......mb",
".lb.d.....lbd",
"....dm....L.dm",
"...LmbL..LgL.mb",
"..LgLm....L.dm",
],ERBA)
from PIL import ImageDraw, ImageFont
S=8;W=128
fnt=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14)
out=Image.new('RGB',(2*(W+50)+30,3*W+60),(40,38,48));d=ImageDraw.Draw(out)
lv=Image.open('/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/void_leaves.png').convert('RGBA').resize((W,W),Image.NEAREST)
for k,(n,im) in enumerate(M.items()):
    x=25+k*(W+50); t=im.resize((W,W),Image.NEAREST)
    out.paste(lv,(x,10),lv)
    for j in range(2): out.paste(t,(x,10+W*(j+1)),t)
    num,nome=n.split(' ',1)
    d.text((x,3*W+16),num+'  '+nome.split(', ')[0],fill=(240,240,240),font=fnt)
    d.text((x,3*W+34),nome.split(', ')[1],fill=(190,190,200),font=fnt)
    im.save(num+'.png')
out.save('/home/claude/doc_img/liane_miste.png')
