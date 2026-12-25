from PIL import Image, ImageDraw, ImageFont
import numpy as np
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
top=np.array(Image.open(B+'void_door_top.png').convert('RGBA'))[:16]
bot=np.array(Image.open(B+'void_door_bottom.png').convert('RGBA'))[:16]
a=top[0,0].copy(); b=top[1,0].copy(); f=top[1,15].copy(); g=top[15,2].copy()
def cornice(im):
    im=im.copy()
    im[0,:]=top[0,:]; im[0,15]=f        # bordo in alto chiaro come la porta, angolo destro scuro
    im[15,:]=top[15,:]                   # bordo in basso scuro
    im[:,0]=np.where(np.arange(16)[:,None]%3==1,b,a)  # sinistra chiara
    im[:,15]=f; im[0,0]=a
    return im
o1=cornice(top)
o2=cornice(bot)
o3=bot.copy(); o3[5:11]=top[4:10]; o3[11:15]=bot[8:12]; o3=cornice(o3)
opz=[('attuale',np.array(Image.open(B+'void_trapdoor.png').convert('RGBA'))[:16]),('1 Occhio (come la porta in alto)',o1),('2 Rombi (come la porta in basso)',o2),('3 Rombi e occhio',o3)]
if __name__=='__main__':
    S=180; fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
    out=Image.new('RGB',(len(opz)*(S+30)+30,S+120),(40,40,46)); d=ImageDraw.Draw(out)
    for i,(n,arr) in enumerate(opz):
        im=Image.fromarray(arr.astype(np.uint8),'RGBA').resize((S,S),Image.NEAREST)
        x=30+i*(S+30); bg=Image.new('RGBA',(S,S),(150,170,200,255)); bg.alpha_composite(im); out.paste(bg,(x,50))
        d.text((x,15),n if i==0 else n.split(' (')[0],font=fo,fill=(240,240,240))
        if '(' in n: d.text((x,S+60),'('+n.split(' (')[1],font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13),fill=(200,200,200))
    out.save('/mnt/user-data/outputs/botola_vuoto.png')
