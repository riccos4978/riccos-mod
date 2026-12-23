exec(open('/tmp/geo/cristalli.py').read().split('# stadi:')[0])
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
RR={'zaffiro':R_ZAF,'citrino':R_CIT,'quarzo_rosa':R_QUA}
GR={'small':'small_amethyst_bud','medium':'medium_amethyst_bud','large':'large_amethyst_bud','cluster':'amethyst_cluster','block':'amethyst_block','budding':'budding_amethyst'}
for g,R in RR.items():
    idx={c:i for i,c in enumerate(R)}
    for st,gr in GR.items():
        src=f'B_{g}_{st}.png' if st in ('block','budding') else f'C_{g}_{st}.png'
        im=Image.open(src).convert('RGBA'); ref=Image.open(V+gr+'.png').convert('RGBA').crop((0,0,16,16))
        # grana: luminosità dell'ametista (anche se il pixel lì è trasparente, uso il blocco d'ametista)
        blk=Image.open(V+'amethyst_block.png').convert('RGB')
        L=[lum(blk.getpixel((x,y))) for y in range(16) for x in range(16)]; m=sum(L)/len(L); sd=(sum((l-m)**2 for l in L)/len(L))**0.5
        out=im.copy()
        for y in range(16):
            for x in range(16):
                c=im.getpixel((x,y))
                if not c[3] or c[:3] not in idx: continue
                i=idx[c[:3]]
                if i<=1 or i==8: continue
                z=(lum(blk.getpixel(((x+3)%16,(y+5)%16)))-m)/sd
                j=i+(1 if z>0.9 else (-1 if z<-0.9 else 0))
                out.putpixel((x,y),R[max(2,min(7,j))]+(255,))
        out.save(f'G_{g}_{st}.png')
