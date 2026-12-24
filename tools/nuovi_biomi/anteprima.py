from PIL import Image, ImageDraw, ImageFont
V='/home/claude/jar264/assets/minecraft/textures/block/'
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
S=7;W=112
voci=[('A','riccio di mare\n(blocco)','v2_4B.png','sand','acqua'),('B','spugna di mare\n(blocco)','3.png','sand','acqua'),
('C','rododendro\n(blocco)','v2_6B.png','grass_block_side',None),('D','rododendro\nnel vaso','vaso',None,None),
('E','polpa di riccio\n(oggetto)','sea_urchin_roe.png',None,None),('F','spaghetti ai ricci\n(oggetto)','sea_urchin_pasta.png',None,None)]
out=Image.new('RGB',(6*(W+40)+20,3*W+60),(40,38,48)); d=ImageDraw.Draw(out)
vaso=Image.open(V+'flower_pot.png').convert('RGBA'); dirt=Image.open(V+'dirt.png').convert('RGBA')
for k,(n,nome,file,sotto,acq) in enumerate(voci):
    x=15+k*(W+40); y=8
    if file=='vaso':
        # vista di lato del vaso vanilla: piantina ridotta sopra il vaso
        p=Image.open('v2_6B.png').convert('RGBA').resize((W,W),0)
        pot=Image.new('RGBA',(16,16)); pot.paste(vaso.crop((5,10,11,16)),(5,10)); pot.paste(dirt.crop((6,9,10,10)),(6,9))
        out.paste(p,(x,y+W+W//4),p); pp=pot.resize((W,W),0); out.paste(pp,(x,y+W+W//2+8),pp)
    else:
        t=Image.open(file).convert('RGBA').resize((W,W),0)
        if sotto:
            out.paste(t,(x,y+W),t); out.paste(Image.open(V+sotto+'.png').convert('RGBA').resize((W,W),0),(x,y+2*W))
            if acq: a=Image.new('RGBA',(W,2*W),(40,80,190,95)); out.paste(a,(x,y),a)
        else: out.paste(t,(x,y+W),t)
    d.text((x,y+3*W+4),n,fill=(255,220,120),font=f); d.text((x,y+3*W+20),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/texture_mare_monti.png')
