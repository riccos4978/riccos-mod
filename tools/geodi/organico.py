from PIL import Image
import colorsys, random
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def pal(f,filtro=lambda c:True,tinta=None):
    t=Image.open(V+f).convert('RGBA'); cs=[t.getpixel((x,y))[:3] for y in range(t.height) for x in range(t.width) if t.getpixel((x,y))[3] and filtro(t.getpixel((x,y))[:3])]
    if tinta:
        cs=[tuple(int(q*255) for q in colorsys.hsv_to_rgb((tinta[0]+0.02*(1-colorsys.rgb_to_hsv(*[v/255 for v in c])[2]))%1, colorsys.rgb_to_hsv(*[v/255 for v in c])[1]*tinta[1], min(1,colorsys.rgb_to_hsv(*[v/255 for v in c])[2]*tinta[2]))) for c in cs]
    return sorted(cs,key=lum)
def organico(forma,grana,P,k=0.40,seed=0):
    f=Image.open(forma).convert('RGBA'); g=Image.open(V+grana).convert('RGBA').crop((0,0,16,16))
    px=[(x,y) for y in range(16) for x in range(16) if f.getpixel((x,y))[3]]
    rf={p:i/len(px) for i,p in enumerate(sorted(px,key=lambda p:lum(f.getpixel(p)[:3])))}
    gp=[p for p in px if g.getpixel(p)[3]] or px
    gl={p:lum(g.getpixel(p)[:3]) if g.getpixel(p)[3] else 128 for p in px}
    rg={p:i/len(px) for i,p in enumerate(sorted(px,key=lambda p:gl[p]))}
    rnd=random.Random(seed)
    sc={p:(1-k)*rf[p]+k*rg[p]+rnd.uniform(-0.03,0.03) for p in px}
    out=Image.new('RGBA',(16,16))
    for i,p in enumerate(sorted(px,key=lambda p:sc[p])): out.putpixel(p,P[min(len(P)-1,int(i/len(px)*len(P)))]+(255,))
    return out
GEM={'zaffiro':pal('lapis_block.png',tinta=(0.62,1.0,1.45)),'citrino':pal('raw_gold_block.png'),'quarzo_rosa':pal('amethyst_block.png',tinta=(0.95,0.55,1.12))}
GR={'small':'small_amethyst_bud.png','medium':'medium_amethyst_bud.png','large':'large_amethyst_bud.png','cluster':'amethyst_cluster.png','block':'amethyst_block.png','budding':'budding_amethyst.png'}
for g,P in GEM.items():
    for st,gr in GR.items():
        src=f'B_{g}_{st}.png' if st in ('block','budding') else f'C_{g}_{st}.png'
        organico(src,gr,P,k=0.22 if st in ('block','budding') else 0.16,seed=len(st)).save(f'O_{g}_{st}.png')
