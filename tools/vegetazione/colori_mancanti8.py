"""Piante di fantasia per ciano e verde, e la lunaria definitiva (giorno = dischi bianchi, notte = aperti con i pistilli arancioni)."""
from PIL import Image, ImageDraw, ImageFont
exec(open('colori_mancanti7.py').read().split('\nvoci=[')[0])
PRI=dict(VERDE,O=(14,40,44),d=(24,66,70),m=(38,94,96),b=(56,124,120),l=(84,156,146),L=(120,186,170),
         c=(18,120,126),C=(46,170,170),Q=(130,222,214),W=(214,250,244),x=(10,74,82))
LAN=dict(VERDE,c=(20,140,160),C=(60,196,210),Q=(160,240,246),W=(236,255,255),x=(10,80,96),k=(30,60,60))
SME=dict(VERDE,g=(20,120,50),G=(40,170,80),H=(120,226,150),W=(220,255,226),x=(10,74,30))
BOL=dict(VERDE,g=(70,150,60),G=(120,196,100),H=(186,236,160),W=(240,255,230),x=(40,100,40))
D={}
# giglio delle maree: petali a punta e spigolosi come il prismarino, foglie verde-mare; cresce vicino al mare
D['ciano|A giglio delle maree']=img([
"","","...Q....W","...CQ..QC.","...cCQQCc","..WQCWCQc","..xcQCQcx","...xcCcx",
"....xmx.....","......m","..L...m...L","..lL..m..Ll","...lbLmLbl","...dbbmbbd","....OdmdO","....OOOO",],PRI)
# lanterna marina: bulbi ciano che pendono da steli curvi e brillano un po'
D['ciano|B lanterna marina']=img([
"....mm.....mm","...m..m...m..m","..m....m.m....m","..m....m.m....m","..m...QW.m...QW","..m..QCWC.m.QCWC"[:16],"..m..cCQC.m.cCQC"[:16],"..m...cx..m..cx",
"..m.......m","..m...mm..m","..lm.m..m.m.l","..lbm....m.lb","...bl...m.lb","...dblmmmlbd","....dbmmbd","....OdmdO",],LAN)
# smeraldina: un bocciolo sfaccettato come una gemma di smeraldo, su uno stelo dritto
D['verde|A smeraldina']=img([
"","","......W",".....HWG","....HGHgG","....GHGgx","....gGgxx",".....gxx",
"......m","..L...m","..lL..m...L","..lbL.m..Lb","...lbLm.Lbl","...dbbmbbd","....OdmdO","....OOOO",],SME)
# pianta-bolla: steli che portano baccelli tondi e traslucidi, pieni di luce verde
D['verde|B pianta a bolle']=img([
"","..HG.......HG",".HWGg.....HWGg",".GHgx.....GHgx","..gx..HG...gx","..m..HWGg..m","..m..GHgx..m","...m..gx..m",
"...m..m..m","....m.m.m..","..L..mmm..L","..lL..m..Ll","...lbLmLbl","...dbbmbbd","....OdmdO","....OOOO",],BOL)
VER=[(20,60,30),(40,100,40),(70,140,56),(120,186,90),(190,230,150)]
FOG_SCURE=[(10,30,36),(20,52,56),(32,76,76),(48,100,96),(70,126,116)]
voci=[(k,ombreggia(im)) for k,im in D.items()]
voci.append(('verde|C torcia verde',ricolora_vanilla('torchflower',VER,FOG_SCURE)))
voci.append(('verde|D orchidea verde',ricolora_file(R+'white_orchid.png',VER,FOG_SCURE)))
giorno=Image.open('colore6_grigio_2.png').convert('RGBA')
notte_img=Image.open('colore7_grigio_2_notte.png').convert('RGBA')
giorno.save('lunaria_giorno.png'); notte_img.save('lunaria_notte.png')
voci.append(('grigio|lunaria, di giorno',giorno)); voci.append(('grigio|lunaria, di notte',notte_img))
voci.append(('grigio|mughetto pallido',Image.open('colore7_grigio_1B.png').convert('RGBA')))
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
pale=Image.open(VB+'block/pale_moss_block.png').convert('RGBA').resize((W,W),0)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
sabbia=Image.open(VB+'block/sand.png').convert('RGBA').resize((W,W),0)
cols=5; RH=2*W+56
out=Image.new('RGB',(cols*(W+60)+20,2*RH+10),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(voci):
    c,nome=k.split('|'); x=15+(i%cols)*(W+60); y=10+(i//cols)*RH
    if 'notte' in nome: d.rectangle((x-6,y-6,x+W+6,y+2*W+6),fill=(16,18,34))
    t=im.resize((W,W),0); out.paste(t,(x,y),t)
    out.paste(pale if c=='grigio' else (sabbia if 'maree' in nome else grass),(x,y+W))
    d.text((x,y+2*W+10),c,fill=(170,170,180),font=f); d.text((x,y+2*W+26),nome,fill=(255,220,120),font=f)
    im.save(f"colore8_{c}_{nome.split(' ')[0].replace(',','')}.png")
out.save('/home/claude/doc_img/colori_mancanti_8.png')
