from base import *
from PIL import Image, ImageDraw, ImageFont
import colorsys
def disegna_pal(G,P):
    assert len(G)==16 and all(len(r)==16 for r in G), [len(r) for r in G]
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            if G[y][x]!='.': im.putpixel((x,y),P[G[y][x]]+(255,))
    return im
TORTA={'a':(213,200,172),'b':(245,230,198),'c':(255,248,226),'d':(255,253,254),'i':(111,50,24),'j':(151,73,26),'k':(61,29,11),'l':(141,67,36),
       'm':(167,83,32),'n':(184,93,39),'o':(199,97,36),'p':(175,88,35),
       'R':(232,53,53),'r':(176,33,50),'s':(255,226,120),'v':(96,156,62),'V':(52,104,40),
       'u':(112,72,172),'U':(154,114,212),'x':(58,28,98),'B':(36,38,116),'w':(206,206,255),'P':(242,162,182),'Q':(214,116,148)}
FONDO=["ibccccccbcbbbbai","ijbcccccbbbbbaik","ilmbcccbbbcbmlik","ijnnmbmnmlblmmik",".ijonononppmmlk.","..iinooonomlkk..","....kkkkkkkk...."]
OUT={}
OUT['torta fragole']=disegna_pal(["................","....aaaaaaaa....","..aabccccccbaa..",
".abdvvdddddvvba.","abdRsRddcdRsRdba","acdrRrdvvdrRrdca","abddrdRsRddrdcba","abccddrRrdddcbba",
"ibcccccdrcbbbbai","ijbcccccbbbbbaik","ilmbcccbbbcbmlik","iPPQPPQPPPQPPPik",".ijonononppmmlk.","..iinooonomlkk..","....kkkkkkkk....","................"],TORTA)
OUT['torta mirtilli']=disegna_pal(["................","....xxxxxxxx....","..xxuUUUUUUuxx..",
".xuUUBwUUUBwUux.","xuUBBBUUUBBBUUux","xuUUBUUBwUUBUUux","xuUUUUBBBUUUUuux","xuuUUUUBUUUUuuux",
"iuuuuuuuuuuuuuui","ijuubcuubbuubaik","ilmucccbbucbmlik","ijnnmbmnmlblmmik",".ijonononppmmlk.","..iinooonomlkk..","....kkkkkkkk....","................"],TORTA)
ROSA={**TORTA,'a':(206,120,140),'b':(236,160,178),'c':(248,190,204),'d':(255,214,224)}
OUT['torta bacche']=disegna_pal(["................","....aaaaaaaa....","..aabccccccbaa..",
".abdRRddvdRRdba.","abdRrRdvdddRrRba","acddrddRRdddrdca","abdvddRrRddvdcba","abccdddrddddcbba",
"ibccccccbcbbbbai","ijbcccccbbbbbaik","ilmbcccbbbcbmlik","ijnnmbmnmlblmmik",".ijonononppmmlk.","..iinooonomlkk..","....kkkkkkkk....","................"],ROSA)
# borsa da cantiere: cuoio con la patta, fibbia d'ottone, tracolla
CUOIO=rampa(0.07,9,0.80,0.40,0.18,0.80); TRACOLLA=rampa(0.06,9,0.75,0.45,0.14,0.55); OTTONE=rampa(0.12,9,0.95,0.40,0.35,1.0)
OUT['borsa']=disegna([
"................",
".....AAAAAA.....",
"....ACEEEECA....",
"...AC......CA...",
"...AD......DA...",
"..aaaaaaaaaaaa..",
".ahhhhhhhhhggfa.",
".ahgggggggggffa.",
".adfffa00affeda.",
".acdeea7400eedca".replace('0','0'),
".ahhhga4410ggfa.",
".ahgggga00gggfa.",
".ahggggggggggea.",
".agffffffffffda.",
".adddddddddddca.",
"..aaaaaaaaaaaa.."],[CUOIO,TRACOLLA,OTTONE],seme=11)
# metro pieghevole di legno, mezzo aperto a zig-zag, con le tacche nere e le cerniere d'ottone
LEGNO=rampa(0.11,9,0.85,0.35,0.28,0.98)
OUT['metro']=disegna([
"................",
"................",
"..aaaaaaaaaaa...",
".ahhihhihhihh7a.",
".agfagfagfaggfa.",
"..aaaaaaaaaghga.",
"..........ahgfa.",
".........ahgfa..",
"........ahgaa...",
".......ahgfa....",
"......ahgfa.....",
"....aaa7gaaaaa..",
"...7hhihhihhiha.",
"...agfagfagfgfa.",
"....aaaaaaaaaa..",
"................"],[LEGNO,LEGNO,OTTONE],seme=12)
# fico d'India: pale ovali con le spine, fichi rossi sul bordo in alto
VERDEF=rampa(0.27,9,0.80,0.40,0.18,0.70,caldo=-0.03); FICO=rampa(0.02,9,0.90,0.55,0.32,0.98); SPINE=rampa(0.14,9,0.30,0.05,0.55,1.0)
OUT['fico d\'India']=disegna([
"................",
"...AA......AA...",
"..AHIA....AHIA..",
"..aGHa.aa.aGHa..",
".ahgfda8gaahfda.",
".agf8dahgfagfda.",
".afgfdagf8afedca",
"..adcbahgfdbcca.",
"...aaahgf8eaaa..",
"....ahgfgfeda...",
"...ahgf8ffedda..",
"...agfffeeddca..",
"...af8feedd8ca..",
"....adeddccba...",
".....aaaaaaa....",
"................"],[VERDEF,FICO,SPINE],seme=13)
# ricettario: libro con la copertina rossa, il cucchiaio e la forchetta disegnati sopra e il nastrino
COPERTA=rampa(0.99,9,0.85,0.45,0.20,0.72); PAGINE=rampa(0.12,9,0.25,0.05,0.55,1.0)
OUT['ricettario']=disegna([
"................",
"................",
"...aaaaaaaaaa...",
"..ahhhhhhhhgga..",
"..ahg8hgg8gffa..",
"..ahg8hgg8gffa..",
"..ahg8hg888ffa..",
"..ah888g8g8ffa..",
"..ahg8hg8gfffa..",
"..ahg8hg8gffea..",
"..ahgggggfffea..",
"..adddddddddda..",
"..aIIIIIIIIIHa..",
"..aHHHGHHHGGFa..",
"...aaaaaaaaaaB..",
"............BB.."],[COPERTA,PAGINE,OTTONE],seme=14)
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    VEC={'borsa':'builders_bag','metro':'measuring_rod','fico d\'India':'prickly_pear','ricettario':'ricettario','torta fragole':'torta_fragole','torta mirtilli':'torta_mirtilli','torta bacche':'torta_bacche'}
    I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
    S=96; out=Image.new('RGB',(len(OUT)*(S+24)+100,2*S+60),(46,46,52)); d=ImageDraw.Draw(out)
    d.text((10,S//2),'adesso',font=f,fill=(200,200,200)); d.text((10,S+30+S//2),'nuova',font=f,fill=(255,220,120))
    for i,(n,im) in enumerate(OUT.items()):
        x=100+i*(S+24)
        for j,t in enumerate([Image.open(I+VEC[n]+'.png').convert('RGBA').crop((0,0,16,16)),im]):
            bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(t); out.paste(bg.convert('RGB').resize((S,S),0),(x,10+j*(S+20)))
        d.text((x,2*S+36),n,font=f,fill=(230,230,230)); im.save(f'/tmp/nuova_{VEC[n]}.png')
    out.save('/tmp/lotto2.png')
