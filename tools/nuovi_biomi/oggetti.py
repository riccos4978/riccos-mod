from PIL import Image, ImageDraw, ImageFont
from disegni import img, RIC
V='/home/claude/jar264/assets/minecraft/textures/'
# 1: riccio aperto (polpa): guscio viola scuro, dentro la polpa arancione a stella
P=dict(RIC); P.update({'o':(150,62,14),'a':(206,104,30),'A':(240,150,52),'Y':(252,200,110)})
roe=img([
"","","","","..l..l...l..l","...b.lb.lb.b","..lmbmbmbmbml.",".lbmdoaoaodmbl",
"..bmoaAYAaomb.","lbmdaAYAYAadmbl",".bmdoaAYAaodmb.","..dmdoaoaodmd","..OdmdmdmdmdO","...OOdmdmdOO",".....OOOO","",],P)
# 2: spaghetti ai ricci nella ciotola vanilla
bowl=Image.open(V+'item/bowl.png').convert('RGBA')
pasta=bowl.copy()
S={'p':(196,152,64),'P':(230,190,98),'Q':(248,222,150),'a':(206,104,30),'A':(240,150,52),'g':(78,120,52)}
sopra=img([
"","","......QP","....PQpPQ","...QpPaApQ","..PpQAPpQpP","..pQpPpQaPp","...pPQpPpQ","","","","","","","","",],S)
pasta.alpha_composite(sopra,(1,0))
# prezzemolo: un pixel su dieci circa, come lo sporco della guida
for x,y in ((9,4),): pasta.putpixel((x,y),S['g']+(255,))
roe.save('sea_urchin_roe.png'); pasta.save('sea_urchin_pasta.png')
