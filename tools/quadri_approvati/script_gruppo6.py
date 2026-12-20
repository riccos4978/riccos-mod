import sys; sys.path.insert(0,'/tmp/q4'); sys.path.insert(0,'/tmp/q7'); sys.path.insert(0,'/tmp/q6')
from base import *
import random
from PIL import Image, ImageFilter
import modello3d as M3
from q import misto
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lavanda_alta():
    random.seed(4242); w,h=16,32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(196,150,196)),(0.5,(244,196,176)),(1,(250,222,190))],0,20*K)
    E(d,9,13,15,19,(255,232,196))
    d.polygon([(0,19*K),(8*K,17.6*K),(16*K,18.6*K),(16*K,21*K),(0,21*K)],fill=(130,138,150))
    R(d,0,20,16,32,(84,104,56))
    for r in range(4):
        y=20+r*1.6
        for x in [i*1.3+random.uniform(0,0.6) for i in range(13)]: E(d,x,y,x+1.2,y+0.9+r*0.25,random.choice([(150,110,210),(126,86,186)]))
    im=finisci(B,w,h,4,0.6).convert('RGBA')
    piccola=Image.open(T+'lavanda.png').convert('RGBA')
    alta=Image.new('RGBA',(16,32)); alta.alpha_composite(Image.open(T+'lavanda_alta_sopra.png').convert('RGBA'),(0,0)); alta.alpha_composite(Image.open(T+'lavanda_alta_sotto.png').convert('RGBA'),(0,16))
    # dietro: due lavande piccole più scure, davanti: la lavanda alta vera
    sc=piccola.point(lambda v:int(v*0.8)) ; sc.putalpha(piccola.getchannel('A'))
    im.alpha_composite(sc,(-7,15)); im.alpha_composite(sc,(8,16))
    im.alpha_composite(alta,(0,2))
    return misto(cornice(im.convert('RGB')),0.15)

def candelabro_spento():
    random.seed(9191); w,h=16,32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(40,38,44)),(1,(52,48,50))])
    for y in range(0,24,3):
        off=(y//3)%2*2
        for x in range(-2+off,16,4): R(d,x+0.25,y+0.25,x+3.75,y+2.75,random.choice([(56,52,58),(62,58,62),(50,46,52)]))
    R(d,3,3,13,14,(70,52,36)); R(d,3.8,3.8,12.2,13.2,(34,46,82)); R(d,7.7,3.8,8.3,13.2,(70,52,36)); R(d,3.8,8.3,12.2,8.9,(70,52,36))
    E(d,9,5,11,7,(220,226,236))
    R(d,0,24,16,32,(98,70,48)); R(d,0,24,16,24.8,(124,92,62))
    B=bagliore(B,8,14,8,(150,170,220),0.35)   # luce fredda della luna
    sf=finisci(B,w,h,4,0.5).convert('RGBA')
    r=M3.render('riccos:block/candelabro',yaw=-25,pitch=18)
    u=0.85; rr=M3.in_quadro(r,u); sf.alpha_composite(rr,(8-int(24*u),26-int(31*u)))
    im=sf.convert('RGB')

    return misto(cornice(im),0.2)

lavanda_alta().save('/tmp/q6/lavanda_alta2.png'); candelabro_spento().save('/tmp/q7/candelabro_spento.png')
from PIL import ImageDraw
L=[('1 camomilla','/tmp/q6/camomilla.png'),('2 lavanda_alta','/tmp/q6/lavanda_alta2.png'),('3 rampicanti','/tmp/q6/rampicanti.png'),('4 candelabra prima','/home/claude/riccos-mod/tools/quadri_approvati/candelabra.png'),('5 candelabra spento','/tmp/q7/candelabro_spento.png')]
s=8; x=10; c=Image.new('RGB',(5*(16*s+30)+10,32*s+50),(58,54,48)); dd=ImageDraw.Draw(c)
for n,p in L:
    i=Image.open(p).convert('RGB'); c.paste(i.resize((i.size[0]*s,i.size[1]*s),Image.NEAREST),(x,10)); dd.text((x,32*s+22),n,fill='white'); x+=16*s+30
c.save('/tmp/ultimi.png')
