"""Seconda passata sulle icone a mano che a Riccardo andavano quasi bene: più toni, più ombre, cristalli e ricettario rifatti."""
from base import *
from PIL import ImageDraw, ImageFont
OUT={}
# carne secca: due strisce, ogni striscia ha luce in alto a sinistra, ombra sotto e le fibre più chiare in diagonale
CARNE=rampa(0.015,9,0.82,0.40,0.14,0.78,caldo=0.025)
OUT['carne_secca']=disegna([
"................",
"...........aab..",
"..........abgeb.",
".........abhfcba",
"........abhgdca.",
".......abhfecba.",
"......abhgedba..",
".....abgfdcbaab.",
"....abhfecbaagdb",
"...abhgdcbaahfca",
"..abgfecba.agecb",
".abhfdcba.ahfdba",
".acgecba.agecba.",
".abccba.acddba..",
"..aaaa..aabba...",
"........aaa....."],[CARNE],sporco=0.08,seme=2)
# fico d'India: stessa forma, pale con tre toni in più e l'ombra dove una pala copre l'altra
VERDEF=rampa(0.27,9,0.82,0.38,0.16,0.74,caldo=-0.03); FICO=rampa(0.02,9,0.90,0.55,0.30,0.98); SPINE=rampa(0.14,9,0.30,0.05,0.55,1.0)
OUT['prickly_pear']=disegna([
"................",
"...AA......AA...",
"..AHIA....AHIA..",
"..aGHa.aa.aGHa..",
".ahhgda8haahfda.",
".ahg8dahgfahgea.",
".agfgcahf8agfdca",
"..adbbahgfcbbca.",
"...aaahgfd8aaa..",
"....ahhgfedca...",
"...ahhg8fedcba..",
"...ahgffedccba..",
"...agf8eddc8ba..",
"....adccbbbba...",
".....aaaaaaa....",
"................"],[VERDEF,FICO,SPINE],sporco=0.08,seme=13)
# grembiule: stoffa bianca un po' fredda, pieghe verticali, tasca con l'orlo, lacci annodati in vita
TELA=rampa(0.60,9,0.20,0.02,0.46,1.0,caldo=0.0); LACCI=rampa(0.60,9,0.25,0.05,0.30,0.70)
OUT['grembiule']=disegna([
"................",
"......B..B......",
".....B....B.....",
".....aaaaaa.....",
".....ahiihfa....",
".....ahhhgfa....",
"..DB.ahhhgfa.BD.",
"...CBahhhgfaBC..",
"....ahihhggfa...",
"...ahihhhgffea..",
"...ahhaaaaafea..",
"...ahhagggafea..",
"..ahihgfffgfeea.",
"..ahhhghhgffeda.",
"..ahgfhgfehgdca.",
"..aaaaaaaaaaaaa."],[TELA,LACCI],sporco=0.06,seme=6)
# cappello da cuoco: tre sbuffi in alto con le pieghe, fascia con la riga d'ombra sotto gli sbuffi
OUT['cappello_cuoco']=disegna([
"................",
"....aaa..aaa....",
"...ahiiaaiiha...",
"..ahiihhhihhga..",
".ahiihhghhhhgfa.",
".ahhhhgfhhhggfa.",
".ahhhghhhgggfea.",
"..aghhhghhgffea.",
"...afggfffffda..",
"...addddddddca..",
"...ahhhhhhggfa..",
"...ahiihhhggea..",
"...ahhhhhggfea..",
"...afeeeeeeeda..",
"....aaaaaaaaa...",
"................"],[TELA],sporco=0.06,seme=7)
# citrino: tre punte di cristallo, ognuna con la faccia chiara a sinistra, quella scura a destra e la cima più chiara
CIT=rampa(0.13,9,1.0,0.35,0.42,1.0,caldo=-0.05)
OUT['citrine_shard']=disegna([
"................",
"..........a.....",
".........aia....",
"....a....ahga...",
"...aia..aihfa...",
"...ahga.ahgfa...",
"..aihfeaihgea...",
"..ahgfeahgfda.a.",
"..ahgfdahgfdaaia",
".aihgecahgecahfa",
".ahgfdcagfdcagea",
".agfedbagedbafda",
"..afdcbafdcbaeca",
"...abbaaabbaaba.",
"....aa...aa..a..",
"................"],[CIT],sporco=0.05,seme=4)
# quarzo rosa: pezzo grezzo con le facce piane (cima chiara, fianco sinistro medio, fianco destro scuro) e uno spigolo che riflette
ROSA=rampa(0.945,9,0.65,0.20,0.46,1.0,caldo=-0.03)
OUT['rose_quartz_shard']=disegna([
"................",
"................",
"......aaaa......",
"....aaiiihaa....",
"...aiiiihhgga...",
"..aiiihhhgggfa..",
"..ahhhhhgggffa..",
"..ahhhhgifffea..",
"..agggggfieeea..",
"..agggggfeieda..",
"..afffffeedida..",
"...afffeeddda...",
"....aaeeddaa....",
"......aaaa......",
"................",
"................"],[ROSA],sporco=0.05,seme=5)
# ricettario: libro grosso aperto a metà, pagine color crema con le righe e un cucchiaio disegnato, segnalibro rosso
PAG=rampa(0.11,9,0.40,0.06,0.44,1.0,caldo=0.0); COP=rampa(0.03,9,0.85,0.45,0.16,0.62)
OUT['ricettario']=disegna([
"................",
"................",
"................",
".aaa.......aaa..",
".ahhaaa.aaahhga.",
".ahihhhahhhhhga.",
".ahdddhahdddhga.",
".ahihhhahhfhhga.",
".ahdddhahdgdhfa.",
".ahihhhahhfhhfa.",
".ahdddhahhfhgfa.",
".AhhhhhahhhhgfA.",
".ABaaaaaaaaaaBA.",
"..ABBBBAEBBBBA..",
"...AAAAAEAAAA...",
"........EE......"],[PAG,COP],sporco=0.04,seme=14)
if __name__=='__main__':
    for k,v in OUT.items(): v.save(f'/tmp/n3_{k}.png')
    I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
    L=[('carne secca','carne_secca'),("fico d'India",'prickly_pear'),('grembiule','grembiule'),('cappello chef','cappello_cuoco'),('citrino','citrine_shard'),('quarzo rosa','rose_quartz_shard'),('ricettario','ricettario')]
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=80; C=4; W=S*3+40
    out=Image.new('RGB',(20+C*W,2*(S+50)+20),(46,46,52)); d=ImageDraw.Draw(out)
    for i,(n,t) in enumerate(L):
        x=20+(i%C)*W; y=12+(i//C)*(S+50)
        prima='/tmp/nuova_'+t+'.png'
        for j,p in enumerate([I+t+'.png',prima,f'/tmp/n3_{t}.png']):
            im=Image.open(p).convert('RGBA').crop((0,0,16,16)); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
            out.paste(bg.convert('RGB').resize((S,S),0),(x+j*(S+6),y))
        d.text((x,y+S+4),f'{i+1} {n}',font=f,fill=(255,220,120)); d.text((x,y+S+20),'in gioco → prova di prima → ritoccata',font=f,fill=(170,170,170))
    out.save('/mnt/user-data/outputs/icone_nuove.png')
