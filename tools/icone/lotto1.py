from base import *
from PIL import ImageDraw, ImageFont
OUT={}
# 2 carne secca: due strisce storte, fibre più chiare, bordi scuri
CARNE=rampa(0.015,9,0.80,0.42,0.16,0.74,caldo=0.02)
OUT['carne secca']=disegna([
"................",
"...........aab..",
"..........abfeb.",
".........abfgda.",
"........abfgcb..",
".......abfgdb...",
"......abfhdba...",
".....abfgdbaab..",
"....abfgcbaafeb.",
"...abfgdbaafgda.",
"..abfhdba.afhdb.",
".abegdba.afgcba.",
".adddba.aegdba..",
".aaaa..adddba...",
".......aaaa.....",
"................"],[CARNE],seme=2)
# 3 spugna da cucina: parte gialla bucherellata e strato verde abrasivo sopra
GIALLO=rampa(0.13,9,0.95,0.45,0.30,0.98,caldo=-0.04); VERDE=rampa(0.33,9,0.85,0.45,0.18,0.72)
OUT['spugna']=disegna([
"................",
"................",
"................",
"....AAAAAAAAAA..",
"...AFGFGFFGFGA..",
"..AGHGFGHGFGFA..",
"..ABBBBBBBBBBA..",
"..ahhghhhghgga..",
"..ahdhhghdhhga..",
"..ahhhghhhgdga..",
"..aghdhhghhhfa..",
"..ahhhhdhhgfea..",
"..agghhhggffea..",
"..adddddddddda..",
"...aaaaaaaaaa...",
"................"],[GIALLO,VERDE],seme=3)
# 4 citrino: due punte di cristallo prismatiche, facce chiare a sinistra
CIT=rampa(0.115,9,1.0,0.45,0.36,1.0,caldo=-0.06)
OUT['citrino']=disegna([
"................",
"...........a....",
"..........aia...",
".........aiga...",
"....a....ahfa...",
"...aia..aihfa...",
"...ahfa.ahgea...",
"..aihfeaahgea...",
"..ahgfeaagfda...",
".aihfedaagfda...",
".ahgfedcafeca...",
".agfedcbaedba...",
"..afdcbaadcba...",
"...abbaa.aaa....",
"....aa..........",
"................"],[CIT],seme=4)
# 5 quarzo rosa: pezzo massiccio e arrotondato, facce morbide (non è a punte come l'ametista)
ROSA=rampa(0.945,9,0.62,0.22,0.44,1.0,caldo=-0.03)
OUT['quarzo rosa']=disegna([
"................",
"................",
"......aaaa......",
"....aaiihha.....",
"...aiihhhgfa....",
"..aihhhhggffa...",
"..ahhhhgggfeea..",
".ahhhhhgggeeda..",
".ahgghhgffeddda.",
".agffgggfeedcca.",
".afffffeeedccba.",
"..affeeeeddcba..",
"...aaeeddccba...",
".....aaaaaaa....",
"................",
"................"],[ROSA],seme=5)
# 6 grembiule da cuoco: stoffa chiara, lacci, tasca davanti, pieghe in basso
TELA=rampa(0.60,9,0.22,0.02,0.42,1.0,caldo=0.0); LACCI=rampa(0.08,9,0.45,0.25,0.25,0.70)
OUT['grembiule']=disegna([
"................",
"......A..A......",
".....A....A.....",
".....aaaaaa.....",
".....ahiihga....",
".....ahhhhga....",
"..BA.ahhhhga.AB.",
"...BAahhhhgaAB..",
"....ahhhhhgfa...",
"...ahhhhhhgfga..",
"...ahhaaaaagfa..",
"...ahhagggagfa..",
"..ahhhaaaaagffa.",
"..ahhhhhhhggffa.",
"..ahgfhhgfhgfea.",
"..aaaaaaaaaaaaa."],[TELA,LACCI],seme=6)
# 7 cappello da cuoco: sbuffo pieghettato sopra, fascia dritta sotto
OUT['cappello chef']=disegna([
"................",
"....aaa..aaa....",
"...ahhhaahhha...",
"..ahiihhhiihga..",
".ahiihhhghhhhga.",
".ahhhhgfhhhggfa.",
".ahhhghhhhggffa.",
"..aghhhghhgffa..",
"...aggggfffffa..",
"...affffffeeea..",
"...ahhhhhhggea..",
"...ahhhhhhggda..",
"...ahhhhhgggda..",
"...addddddddda..",
"....aaaaaaaaa...",
"................"],[TELA],seme=7)
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    import os
    VEC={'carne secca':'carne_secca','spugna':'cleaning_sponge','citrino':'citrine_shard','quarzo rosa':'rose_quartz_shard','grembiule':'grembiule','cappello chef':'cappello_cuoco'}
    I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
    S=96; out=Image.new('RGB',(len(OUT)*(S+24)+100,2*S+60),(46,46,52)); d=ImageDraw.Draw(out)
    d.text((10,S//2),'adesso',font=f,fill=(200,200,200)); d.text((10,S+30+S//2),'nuova',font=f,fill=(255,220,120))
    for i,(n,im) in enumerate(OUT.items()):
        x=100+i*(S+24)
        for j,t in enumerate([Image.open(I+VEC[n]+'.png').convert('RGBA').crop((0,0,16,16)),im]):
            bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(t); out.paste(bg.convert('RGB').resize((S,S),0),(x,10+j*(S+20)))
        d.text((x,2*S+36),f'{i+2} {n}',font=f,fill=(230,230,230)); im.save(f'/tmp/nuova_{VEC[n]}.png')
    out.save('/tmp/lotto1.png')
