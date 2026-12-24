from PIL import Image, ImageDraw, ImageFont
from piante3 import D as D3, ricolora, carica, ritocca, verde, nonverde, tutto, V
from spugne import rampa
from disegni import img
def unisci(*coppie):
    P={}
    for lettere,c in coppie:
        r=rampa(c)
        for ch,t in zip(lettere,'OdmblL'): P[ch]=r[t]
    return P
D=dict(D3)
# 2 elicriso: steli argentati che salgono dritti fino agli ombrellini gialli (prima i fiori galleggiavano)
P=unisci(('012345',(140,150,118)),('abcdef',(236,190,40)))
D['2 elicriso']=img([
"","","","..ef....def","..dfe..cdfe..ef","..cd....cd..dfe","...4.....4...cd","...4....43...4",
"..4.4..4.3..4.","..45.4.4.3.43.",".3.4.5.4.4.4..","..3.4.4343.43.","..4343434343.","...3232323232","....2121212","",],P)
# 4 erba della pampa: tre pennacchi morbidi e pieni, che si piegano un po' a destra
P=unisci(('012345',(96,130,70)),('abcdef',(226,214,180)))
D['4 erba della pampa']=img([
"...fe......ef","..fedc....fedc","..edcb...fedcb","..fdc..f.edcb","..edc.fed.dc","...dc.edc..4","...4..dcb..4","...4...4..4",
"..4.4..4..4..","..3.4..4.43.",".4.3.4.343.4","..4.343434.","...3434343.","...232323","....1212","",],P)
# 5 genziana: due trombette blu che guardano in alto, con il bordo chiaro e la gola scura
P=unisci(('012345',(70,116,56)),('abcdef',(40,72,196)))
D['5 genziana']=img([
"","","","","..f.e.....","..edcb..f.e","..dcbb..edcb","...cb...dcbb",
"...4.....cb","...4.....4","..4.3...43","...43..4.3.",".4.343.43.4","..4.34343.","...323232","....1212",],P)
# 6 croco: calice viola più grande, stimmi arancioni, foglie sottili a ciuffo
P=unisci(('012345',(84,128,60)),('abcdef',(146,90,196)),('xyz',(240,150,40)))
D['6 croco']=img([
"","","","","","....e.f.e","...edfyfed","...dcxyfcd",
"....dcxcd","....4dcd..4","..4..4.4.4","...4.4.43.","....43434.","...4343434","....232323",".....1212",],P)
Wd=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
sotto_b={'1':'grass_block_side','2':'coarse_dirt','3':'coarse_dirt','4':'grass_block_side','5':'grass_block_side','6':'grass_block_side'}
out=Image.new('RGB',(len(D)*(Wd+40)+20,2*Wd+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(D.items()):
    num,nome=n.split(' ',1); x=15+i*(Wd+40)
    t=im.resize((Wd,Wd),0); out.paste(t,(x,8),t); out.paste(Image.open(V+sotto_b[num]+'.png').convert('RGBA').resize((Wd,Wd),0),(x,8+Wd))
    d.text((x,2*Wd+14),num,fill=(255,220,120),font=f); d.text((x,2*Wd+30),nome,fill=(230,230,230),font=f)
    im.save('pianta_'+num+'B.png')
out.save('/home/claude/doc_img/piante_nuove.png')
