from PIL import Image, ImageDraw, ImageFont
from disegni import img
from spugne import rampa
FER=rampa((176,180,186)); LEG=rampa((150,104,60))
P={k:v for k,v in FER.items()}; P.update({k.upper()+'_':v for k,v in LEG.items()})
P2={}; P2.update({k:v for k,v in FER.items()}); 
for k,v in LEG.items(): P2[{'O':'1','h':'2','d':'3','m':'4','b':'5','l':'6','L':'7'}[k]]=v
# A: cazzuola da muratore (lama a goccia + manico di legno), in diagonale come gli attrezzi vanilla
A=img([
"","..........OO","........OObLO","......OObLLLO","....OOblLLLmO","...OblLLLLmdO","..OblLLLLmdO","..ObLLLmmdO",
"..OblLmmdO","...OmddOO1","....OOO161","........1651","........15451","........13441","..........1331","...........11",],P2)
# B: sacca di cuoio con tre blocchi colorati che spuntano
SAC=rampa((140,96,56))
for k,v in SAC.items(): P2[{'O':'a','h':'s','d':'c','m':'e','b':'f','l':'g','L':'i'}[k]]=v
P2.update({'r':(170,60,50),'R':(210,96,80),'v':(70,120,60),'V':(110,160,90),'z':(60,90,150),'Z':(100,130,190)})
B=img([
"","","....RRZZ.VV","...RrrZzzVvv","...RrrZzzVvv","...rrrzzzvvv","..aaaaaaaaaa","..aggiigggfca",
"..agiifffeca",".agiffffeecca",".agffffeeeca",".agfffeeecca",".afffeeeccca","..acceccccaa","...aaaaaaaa","",],P2)
# C: cazzuola con un dado al posto del manico
P2.update({'w':(236,232,222),'W':(255,252,244),'x':(150,146,140),'k':(30,28,34)})
C=img([
"","..........OO","........OObLO","......OObLLLO","....OOblLLLmO","...OblLLLLmdO","..OblLLLLmdO","..ObLLLmmdO",
"..OblLmmdO","...OmddOO","....OOO.WWWW",".......WwkwwWx",".......WwwwkWx",".......WkwwwWx",".......xxxxxxx","",],P2)
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(W+60)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate((('A','cazzuola',A),('B','sacca dei blocchi',B),('C','cazzuola col dado',C))):
    im.save(f'randomizzatore_{n}.png')
    x=15+i*(W+60); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/randomizzatore.png')
