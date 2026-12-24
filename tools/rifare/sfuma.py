exec(open("amano2.py").read().split("\nD=[")[0])
def gradiente(T, solchi_x):
    out=[r[:] for r in T]
    for y in range(16):
        fx=sorted(x%16 for x in solchi_x[y] if x is not None)
        if not fx: continue
        for x in range(16):
            if T[y][x] in (0,1): continue
            sin=max([f for f in fx if f<x] or [fx[-1]-16]); des=min([f for f in fx if f>x] or [fx[0]+16])
            t=(x-sin)/max(1,des-sin)
            out[y][x]=max(2,min(8,T[y][x]+(1 if t<0.35 else -1 if t>0.7 else 0)))
    return out
SOL=[[2,2,2,3,3,3,None,2,2,2,1,1,1,2,2,2],[6,6,7,7,7,7,7,6,6,None,None,6,6,6,6,6],
   [10,10,10,None,11,11,11,11,10,10,10,10,9,9,10,10],[14,14,13,13,13,None,14,14,14,14,15,15,15,14,14,14]]
perriga=[[s[y] for s in SOL] for y in range(16)]
def scala(T, scuri=(0,1), deriva=(0,0,1,1,1,0,0,-1,-1,0,0,1,1,0,-1,-1)):
    """Ombre a scalare intorno ai segni scuri, più una deriva lenta lungo il tronco messa a mano riga per riga."""
    out=[r[:] for r in T]
    for y in range(16):
        for x in range(16):
            if T[y][x] in scuri: continue
            d1=any(T[(y+b)%16][(x+a)%16] in scuri for a,b in ((1,0),(-1,0),(0,1),(0,-1)))
            d2=any(T[(y+b)%16][(x+a)%16] in scuri for a,b in ((2,0),(-2,0),(1,1),(-1,1),(1,-1),(-1,-1)))
            luce=T[y][(x-1)%16] in scuri or T[(y-1)%16][x] in scuri
            v=T[y][x]
            if d1: v += 1 if luce else -1
            elif d2 and (x+y)%2==0 and not luce: v -= 1
            if (x//4+y)%3==0: v += deriva[y]
            out[y][x]=max(2,min(8,v))
    return out
D=[
('1D','corteccia jacaranda','più sfumature',tinta(scala(gradiente(JA,perriga)),J,1,0.07)),
('2D','corteccia faggio','più sfumature',tinta(scala(faggio(),(1,)),FAG,3,0.05)),
('3D','corteccia palo verde','più sfumature',tinta(scala(palo(),(1,2,3)),PV,5,0.06)),
('4D','corteccia anime','più sfumature',tinta(scala(ANI,(1,)),AN,7,0.05,accendi([(4,3),(11,8),(8,6),(15,9)],CY))),
('5D','corteccia End','più sfumature',tinta(scala(end()),EN,10,0.07,accendi([(2,4),(11,5),(6,11),(14,12)],(206,160,240)))),
]
V='/home/claude/jar264/assets/minecraft/textures/block/'
vic={'1D':'oak_log','2D':'birch_log','3D':'jungle_log','4D':'crimson_stem','5D':'warped_stem'}
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(5*(3*W+34)+10,W*2+52),(40,38,48)); d=ImageDraw.Draw(out)
prima={'1D':'m1C','2D':'m2C','3D':'m3C','4D':'m4C','5D':'m5C'}
for k,(n,nome,sub,im) in enumerate(D):
    x=10+k*(3*W+34); b=Image.open(V+vic[n]+'.png').convert('RGBA').crop((0,0,16,16)); p=Image.open(prima[n]+'.png').convert('RGBA')
    for j,ii in enumerate((p,im,b)):
        t=Image.new('RGBA',(16,32)); t.paste(ii,(0,0)); t.paste(ii,(0,16))
        out.paste(t.resize((W,2*W),Image.NEAREST),(x+j*(W+4),5))
    d.text((x,2*W+10),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,2*W+26),'prima  |  ora  |  '+vic[n].replace('_',' '),fill=(185,185,195),font=f)
    im.save('m'+n+'.png')
out.save('/home/claude/doc_img/cortecce.png')
