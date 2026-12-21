import ascii, guida as G, sfumature as S
from PIL import Image, ImageDraw
out={}
for c,(fp,fv) in G.PIANTE.items():
    for pre,P in (('',S.pal8(G.BASE[c])),('dead_',S.pal8m(G.BASE[c]))):
        out[pre+c+'_coral']=S.colora(fp(),P,c+'p'); out[pre+c+'_coral_fan']=S.colora(fv(),P,c+'v')
import os; os.makedirs('fin2',exist_ok=True)
for k,im in out.items(): im.save('fin2/'+k+'.png')
W=82; cv=Image.new('RGBA',(150+4*W,40+5*W),(34,62,100,255)); d=ImageDraw.Draw(cv)
for i,t in enumerate(['corallo','ventaglio','corallo morto','ventaglio morto']): d.text((150+i*W,12),t,fill='white')
for r_,col in enumerate(G.PIANTE):
    d.text((8,40+r_*W+28),f"{r_+1}. {col.replace('_',' ')}",fill='white')
    for i,k in enumerate(['_coral','_coral_fan','dead_'+col+'_coral','dead_'+col+'_coral_fan']):
        key=k if k.startswith('dead') else col+k
        cv.alpha_composite(out[key].resize((64,64),Image.NEAREST),(150+i*W,40+r_*W))
cv.save('/tmp/Coralli e ventagli v3.png')
