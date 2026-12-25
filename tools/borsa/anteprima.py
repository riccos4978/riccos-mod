from PIL import Image, ImageDraw, ImageFont
P={'.':None,
 'O':(127,98,53),'H':(226,212,176),'g':(168,214,230),'G':(104,158,186),'k':(190,140,80),'K':(140,98,52),'D':(38,24,12),'E':(60,40,22),'0':(110,90,58),'h':(236,226,192),'1':(132,110,76),'2':(162,140,100),'3':(190,170,128),'4':(216,200,160),
 'L':(102,55,25),'l':(104,56,26),'m':(138,80,38),'n':(168,106,56),
 'B':(150,110,30),'b':(232,196,96),
 'R':(112,44,30),'r':(156,70,48),'s':(184,96,64),'w':(206,196,172),
 'S':(70,70,74),'t':(118,118,120),'u':(150,150,150),'v':(178,178,176),
 'Q':(120,92,50),'q':(176,146,88),'p':(206,180,118)}
V={
'1 Normale corretta':[
"..........Lnm...",
".........Ln.ml..",
"........Ln..ml..",
".......Ln....ml.",
"..OOOOLnOOOOOml.",
".OH43Lm3443331O.",
".O43Lm34433221O.",
".O4LnnmmmmmllLO.",
".O3m221Bb11100O.",
".O43322BB21110O.",
".O332323222110O.",
".O322122121100O.",
".O2213122l1000O.",
"..Omm2mlmllllO..",
"...OOOOOOOOOO...",
"................"],
'2 Piena corretta':[
"..........Lnm...",
".........Ln.ml..",
"........Ln..ml..",
"..rss..LnggG.ml.",
"..RrwOLnOGgGOml.",
".OH43Lm3443331O.",
"OH43Lm344433221O",
"O44LnnmmmmmllL1O",
"O3m2221Bb111000O",
"O433322BB211100O",
"O33323232221100O",
"O33221221211000O",
".O2213122l1000O.",
"..Omm2mlmllllO..",
"...OOOOOOOOOO...",
"................"],
'3 Aperta corretta':[
"..........Lnm...",
".........Ln.ml..",
"..LLLLLLLnLLml..",
".LnnnmmLnnmmLml.",
"..OOOOLnOOOOOml.",
".ODrsLmDggDEE0O.",
".OERLmDDGGDEE0O.",
".OH44444433321O.",
".O3322bB221110O.",
".O43322BB21110O.",
".O332323222110O.",
".O322122121100O.",
".O2213122l1000O.",
"..Omm2mlmllllO..",
"...OOOOOOOOOO...",
"................"],
'1 prima':[
"..........Lnm...",
".........Ln.ml..",
"........Ln..ml..",
".......Ln....ml.",
"..OOOOLnOOOOOml.",
".Oh44Lm3443331O.",
".Oh4Lm34433221O.",
".O4LnnmmmmmllLO.",
".O32221Bb11100O.",
".O43322BB2l110O.",
".O332323222110O.",
".O322122l21100O.",
".O221312211000O.",
"..OmmmlmlllllO..",
"...OOOOOOOOOO...",
"................"],
'2 prima':[
"..........Lnm...",
".........Ln.ml..",
"........Ln..ml..",
"..rss..LnkkK.ml.",
"..RrwOLnOKkKOml.",
".Oh44Lm3443331O.",
"Ohh4Lm344433221O",
"Oh4LnnmmmmmllL1O",
"O332221Bb111000O",
"O433322BB2l1100O",
"O33323232221100O",
"O3322122l211000O",
".O221312211000O.",
"..OmmmlmlllllO..",
"...OOOOOOOOOO...",
"................"],
'3 prima':[
"..........Lnm...",
"..LLLLLLLLnLml..",
".LnmmmmmLnmLml..",
".LmmlllLnlllLml.",
"..OOOOLnOOOOOml.",
".ODrsLmDkkDEE0O.",
".OERLmDDKKDEE0O.",
".Ohh4444433321O.",
".O3322bB221110O.",
".O43322BB2l110O.",
".O332323222110O.",
".O322122l21100O.",
".O221312211000O.",
"..OmmmlmlllllO..",
"...OOOOOOOOOO...",
"................"],
}
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',24)
S=20; righe=(len(V)+2)//3; out=Image.new('RGB',(3*(16*S+60)+40,righe*(16*S+160)),(46,46,52)); d=ImageDraw.Draw(out)
for i,(nome,m) in enumerate(V.items()):
    im=Image.new('RGBA',(16,16))
    for y,row in enumerate(m):
        assert len(row)==16,(nome,y,len(row))
        for x,c in enumerate(row):
            if P[c]: im.putpixel((x,y),P[c]+(255,))
    im.save(f'/tmp/borsa_{i+1}.png')
    x=40+(i%3)*(16*S+60); oy=(i//3)*(16*S+160)
    bg=Image.new('RGBA',(16*S,16*S),(139,139,139,255)); bg.alpha_composite(im.resize((16*S,16*S),Image.NEAREST))
    out.paste(bg,(x,oy+60)); d.text((x,oy+15),nome,font=f,fill=(240,240,240))
    sm=Image.new('RGBA',(36,36),(139,139,139,255)); sm.alpha_composite(im.resize((32,32),Image.NEAREST),(2,2)); out.paste(sm,(x,oy+16*S+80))
    d.text((x+46,oy+16*S+86),'grandezza in inventario (x2)',font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',16),fill=(200,200,200))
out.save('/mnt/user-data/outputs/borsa_cantiere.png')
