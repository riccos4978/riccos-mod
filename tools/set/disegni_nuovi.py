"""Disegni nuovi, a mano: ametista levigata e colonna d'ametista, ambra levigata e colonna d'ambra.
Luce da in alto a sinistra: bordo alto e sinistro chiaro, basso e destro scuro e più saturo."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
def rampa(h,v0,v1,s0,s1,n=7):
    return [tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,s0+(s1-s0)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
AME=dict(zip('OdmblLW',rampa(0.77,0.20,0.95,0.92,0.38)))
AMB=dict(zip('OdmblLW',rampa(0.06,0.32,0.98,1.0,0.62)))
AMB['k']=(70,34,12)   # pezzetti scuri intrappolati nell'ambra
def img(righe,pal):
    im=Image.new('RGB',(16,16))
    for y,r in enumerate(righe):
        assert len(r)==16,(y,r)
        for x,c in enumerate(r): im.putpixel((x,y),pal[c])
    return im
# ametista levigata: lastra liscia con il bordo smussato e qualche riflesso di cristallo
lev_ame=img([
"WLLLLLLLLLLLLLLl",
"LlbbbbbbbbbbbbbO",
"LbmbbbbbbbbbbbmO",
"LbbbbLbbbbbbbbmO",
"LbbbLWLbbbbbbbmO",
"LbbbbLbbbbbbbbmO",
"Lbbbbbbbbbbbbbm0".replace('0','O'),
"LbbbbbbbbbbLbbmO",
"LbbbbbbbbbLWLbmO",
"LbbbbbbbbbbLbbmO",
"LbbbbbbbbbbbbbmO",
"LbbbbbbbbbbbbbmO",
"LbmbbbbbbbbbbmmO",
"LmmmmmmmmmmmmmdO",
"lOOOOOOOOOOOOOOO",
"lOOOOOOOOOOOOOOO".replace('lOOOOOOOOOOOOOOO','dddddddddddddddO'),],AME)
# colonna d'ametista: scanalature verticali, fasce in alto e in basso
col_ame=img([
"WLLLLLLLLLLLLLLl",
"LbbbbbbbbbbbbbmO",
"dmmmmmmmmmmmmmdO",
"LldLbldLbldLbmdO",
"LbdLbmdLbmdLbmdO",
"LbdLbmdLbmdLbmdO",
"LbdLbmdLbmdLbmdO",
"LbdLbmdLbmdLbmdO",
"LbdLbmdLbmdLbmdO",
"LbdLbmdLbmdLbmdO",
"LbdLbmdLbmdLbmdO",
"LbdLbmdLbmdLbmdO",
"LldLbldLbldLbmdO",
"dmmmmmmmmmmmmmdO",
"LbbbbbbbbbbbbbmO",
"lOOOOOOOOOOOOOOO",],AME)
top_ame=img([
"WLLLLLLLLLLLLLLl",
"LbbbbbbbbbbbbbmO",
"LbdddddddddddbmO",
"LbdLLLLLLLLlmbmO",
"LbdLbbbbbbbmdbmO",
"LbdLbmmmmmbmdbmO",
"LbdLbmLWlmbmdbmO",
"LbdLbmWLbmbmdbmO",
"LbdLbmlbOmbmdbmO",
"LbdLbmmmmmbmdbmO",
"LbdLbbbbbbbmdbmO",
"LbdlmmmmmmmmdbmO",
"LbbdddddddddbbmO",
"LbbbbbbbbbbbbbmO",
"LmmmmmmmmmmmmmdO",
"lOOOOOOOOOOOOOOO",],AME)
# ambra levigata: superficie lucida color miele, più chiara in alto a sinistra, con due pezzetti intrappolati
lev_amb=img([
"WLLLLLLLLLLLLLLl",
"LWLllllllllllbmO",
"LLllllllllllbbmO",
"LllllllbllllbbmO",
"LlllllbkblllbbmO",
"LlllllbbllbbbbmO",
"LllllllllbbbbbmO",
"LlllllllbbbbbbmO",
"LllllllbbbbbbbmO",
"LlllllbbbbbkbbmO",
"LlllllbbbbbbbbmO",
"LllllbbbbbbbbmmO",
"LllbbbbbbbbbmmmO",
"LbbbbbbbbbbmmmdO",
"LmmmmmmmmmmmmmdO",
"lOOOOOOOOOOOOOOO",],AMB)
# colonna d'ambra: anelli in alto e in basso, il corpo con venature verticali come resina colata
col_amb=img([
"WLLLLLLLLLLLLLLl",
"LlllllllllllllmO",
"dmmmmmmmmmmmmmdO",
"LWlllbllllbbbmdO",
"LLlllbllllbbbmdO",
"LlllbblllbbbbmdO",
"LlllbbllbbbbbmdO",
"LllllbllbbkbbmdO",
"LllllbllbbbbbmdO",
"LlllbblllbbbbmdO",
"LlllbbllllbbbmdO",
"LllllbllllbbbmdO",
"LllllbbllbbbbmdO",
"dmmmmmmmmmmmmmdO",
"LlllllllllllllmO",
"lOOOOOOOOOOOOOOO",],AMB)
top_amb=img([
"WLLLLLLLLLLLLLLl",
"LlllllllllllllmO",
"LldddddddddddlmO",
"LldLLLLLLLLlmlmO",
"LldLlllllllmdlmO",
"LldLlbbbbblmdlmO",
"LldLlbLWlblmdlmO",
"LldLlbWLbblmdlmO",
"LldLlblbkblmdlmO",
"LldLlbbbbblmdlmO",
"LldLlllllllmdlmO",
"LldlmmmmmmmmdlmO",
"LllddddddddddlmO",
"LlllllllllllllmO",
"LmmmmmmmmmmmmmdO",
"lOOOOOOOOOOOOOOO",],AMB)
fatti={'polished_amethyst':lev_ame,'amethyst_pillar_side':col_ame,'amethyst_pillar_top':top_ame,'polished_amber':lev_amb,'amber_pillar_side':col_amb,'amber_pillar_top':top_amb}
for n,im in fatti.items(): im.save(n+'.png')
mattA=Image.open('/home/claude/riccos-mod/tools/ametista/A_deepslate_bricks.png').convert('RGB')
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
righe=[('ametista',[('levigata',lev_ame),('mattoni (A)',mattA),('colonna',col_ame),('colonna sopra',top_ame)]),
       ('ambra',[('levigata',lev_amb),('mattoni',Image.open(T+'ambra/amber_bricks.png').convert('RGB')),('colonna',col_amb),('colonna sopra',top_amb)])]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(100+4*(W+14)+3*36+20,len(righe)*(W+34)+10),(40,38,48)); d=ImageDraw.Draw(out)
for r,(mat,v) in enumerate(righe):
    y=8+r*(W+34); d.text((10,y+W//2-8),mat,fill=(255,255,255),font=fb)
    for i,(n,im) in enumerate(v):
        x=100+i*(W+14); out.paste(im.resize((W,W),0),(x,y)); d.text((x,y+W+6),n,fill=(230,230,230),font=f)
    # tre levigati vicini, per vedere come stanno in un pavimento
    x=100+4*(W+14)+10
    for k in range(3): out.paste(v[0][1].resize((36,36),0),(x+k*36,y+W-36))
out.save('/home/claude/doc_img/ametista_ambra.png')
