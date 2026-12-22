from PIL import Image
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
c=Image.open(B+'palm_leaves.png').convert('RGBA')
cs=sorted([c.getpixel((x,y))[:3] for x in range(16) for y in range(16) if c.getpixel((x,y))[3]],key=lum)
q=lambda f: cs[int(f*(len(cs)-1))]
P={'O':q(0),'d':q(.15),'m':q(.4),'b':q(.65),'l':q(.88),'L':q(1)}
im=Image.new('RGBA',(16,16))
for y in range(16):
    for x in range(16):
        best=None
        for cc in (0,8):
            u=(y-x-cc)%16
            if u>8: u-=16          # distanza (diagonale) dalla nervatura, con segno
            if best is None or abs(u)<abs(best): best=u
        u=best; a=abs(u); s=(x+y+16)%16
        if u==0: ch='L' if s%4 else 'l'
        elif a<=3:
            # foglioline: strisce inclinate che partono dalla nervatura, buco ogni 3
            k=(s+ (a if u>0 else -a))%3
            if k==0: ch=None if a>=2 else 'O'
            elif a==1: ch='l' if u<0 else 'b'
            elif a==2: ch='b' if u<0 else 'm'
            else: ch='m' if k==1 else 'd'
            if ch and k==2 and u>0: ch='d' if ch=='m' else ch
        else: ch=None
        if ch: im.putpixel((x,y),P[ch]+(255,))
im.save('/tmp/mano/B_palm_leaves.png')
