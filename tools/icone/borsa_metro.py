"""Borsa da cantiere e metro: due strade ciascuno."""
import sys; sys.path.insert(0,'.')
from base import disegna, rampa
from lotto4 import ombre, sfuma
from vanilla import apri, R
from PIL import Image, ImageDraw, ImageFont
import colorsys
OUT={}
# borsa 1: quella di adesso, stessa forma, solo ombre e sfumature in più
OUT['1 borsa con più ombre']=ombre(apri(R+'item/builders_bag.png'),1.0)
# borsa 2: cuoio con la patta e la fibbia, con più toni e contorno meno duro
CUOIO=rampa(0.07,9,0.82,0.48,0.20,0.76,caldo=0.02); TRACOLLA=rampa(0.065,9,0.70,0.40,0.20,0.62); OTTONE=rampa(0.12,9,0.95,0.40,0.38,1.0)
OUT['2 borsa di cuoio']=disegna([
"................",
".....AAAAAA.....",
"....ADFFFFDA....",
"...AD......DA...",
"...AC......CA...",
"..aabbbbbbbbaa..",
".ahhiihhhhhggfa.",
".ahhhggggggfffa.",
".adeefa01aeeedb.",
".acdda1752addcb.",
".ahhhga441gggfa.",
".ahhgggaagggffa.",
".ahggggggggfffa.",
".agfffffffffeda.",
".adddeddddddcca.",
"..aaaaaaaaaaaa.."],[CUOIO,TRACOLLA,OTTONE],sporco=0.08,seme=11)
# metro 1: pieghevole di legno a Z, con le facce chiare sopra, l'ombra sotto, tacche e cerniere d'ottone
LEGNO=rampa(0.115,9,0.85,0.32,0.30,0.98)
OUT['3 metro pieghevole']=disegna([
"................",
"................",
"..aaaaaaaaaaa...",
".aihhihhihhhh7a.",
".ahg1hgghg1gg5a.",
".adddddddddeffa.",
"..aaaaaaaaaghea.",
"..........ahfda.",
".........ahfda..",
"........ahfdaa..",
".......ahfda....",
"....aaa7fdaaaa..",
"...7hihhihhihha.",
"...ahg1gghg1gfa.",
"...addddddddcca.",
"....aaaaaaaaaa.."],[LEGNO,LEGNO,OTTONE],sporco=0.06,seme=12)
# metro 2: asta di legno grossa (due pixel) in diagonale, puntali d'ottone, tacche nere e una tacca rossa ogni tanto
def asta():
    G=[['.']*16 for _ in range(16)]
    for i in range(12):
        x,y=2+i,13-i
        G[y][x]='h' if i%2 else 'g'; G[y][x+1]='e'; G[y+1][x]='d'
        if y-1>=0: G[y-1][x]='a' if G[y-1][x]=='.' else G[y-1][x]
        if x+2<16: G[y][x+2]='a' if G[y][x+2]=='.' else G[y][x+2]
        if y+2<16: G[y+2][x]='a' if G[y+2][x]=='.' else G[y+2][x]
        if x-1>=0 and G[y+1][x-1]=='.': G[y+1][x-1]='a'
        if i%2==1 and 1<i<11: G[y][x]='0' if i%4==1 else 'E'; G[y+1][x]='a' if i%4==1 else 'C'
    for (x,y,c) in [(2,13,'7'),(3,13,'5'),(2,14,'4'),(13,2,'7'),(14,2,'5'),(13,3,'4')]: G[y][x]=c
    return [''.join(r) for r in G]
OUT['4 asta con le tacche']=disegna([r.replace('0','a') for r in asta()],[LEGNO,rampa(0.0,9,0.95,0.65,0.30,0.95),OTTONE],sporco=0.04,seme=15)
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=112; out=Image.new('RGB',(20+6*(S+70),S+70),(46,46,52)); d=ImageDraw.Draw(out)
    voci=[('borsa adesso',apri(R+'item/builders_bag.png'))]+list(OUT.items())[:2]+[('metro adesso',apri(R+'item/measuring_rod.png'))]+list(OUT.items())[2:]
    for i,(n,im) in enumerate(voci):
        x=20+i*(S+70); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
        out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120) if n[0].isdigit() else (190,190,190))
        if n[0].isdigit(): im.save(f'/tmp/bm_{n[0]}.png')
    out.save('/mnt/user-data/outputs/borsa_metro.png')
