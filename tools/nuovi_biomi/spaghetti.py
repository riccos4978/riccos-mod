from PIL import Image, ImageDraw, ImageFont
from disegni import img
V='/home/claude/jar264/assets/minecraft/textures/item/'
bowl=Image.open(V+'bowl.png').convert('RGBA')
# pasta: fili chiari (Q/P) e solchi tra i fili (p/o); ricci arancioni (a/A); prezzemolo (g)
S={'o':(150,104,40),'p':(196,150,62),'P':(232,192,104),'Q':(250,226,160),'a':(200,96,26),'A':(242,148,50),'g':(70,116,48),
   'f':(90,92,100),'F':(150,154,164),'W':(205,208,216)}
def piatto(righe,dx=0):
    im=bowl.copy(); im.alpha_composite(img(righe,S),(dx,0)); return im
# A: mucchio di fili che si avvolgono, a strisce curve
A=piatto([
"","","",".....pPQQP","...pQPpoPQPp","..pPoQQPpoQPp","..QpPpaAPQpoP.",".pQPoPQPpAaPQp",
".PpQPpoQPpPoQP","..oPQPpPQPoP","","","","","","",],0)
# B: il nido avvolto con la forchetta piantata, come un piatto servito
B=piatto([
"","..........F","..........WF","..........FW",".....pPQQPFfQ","...pQPpoPQfPpP","..pPoQQaApoQPp","..QpPpoPQPpoP.",
".pQPoPQPpPaAQp",".PpQPpoQPpPoQP","..oPQPpPQPoP","","","","","",],0)
# C: fili che scendono oltre il bordo della ciotola
C=piatto([
"","","","....pPQQPp","...QPpoPQPpQ","..PpQaAPoQPpQ","..pQPpPQPpAaP","..QPoPQPpPQpP",
"..PQ.pQPp..PQ","..pP..Pp...Qp","...Q...P...p","...p.......","","","","",],0)
for im,dots in ((A,((7,6),)),(B,((8,9),)),(C,((9,5),))):
    for x,y in dots: im.putpixel((x,y),S['g']+(255,))
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
vecchio=Image.open('sea_urchin_pasta.png').convert('RGBA')
v=(('prima','scartata',vecchio),('A','mucchio di fili',A),('B','con la forchetta',B),('C','fili oltre il bordo',C))
out=Image.new('RGB',(4*(W+80)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(v):
    if n!='prima': im.save(f'spaghetti_{n}.png')
    x=15+i*(W+80); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    s=im.resize((32,32),0); out.paste(s,(x+W+8,8+W-32),s)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/spaghetti.png')
