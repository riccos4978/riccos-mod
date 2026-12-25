from PIL import Image, ImageDraw, ImageFont
P={'.':None,'H':(236,218,170),'h':(210,184,130),'j':(176,146,96),'J':(132,104,62),'q':(96,74,42),'D':(74,46,22),'d':(108,70,36),'e':(146,100,54),'E':(184,136,80),'L':(222,206,168),'l':(190,170,128),'B':(150,110,30),'b':(232,196,96),'n':(60,40,24),'Y':(150,104,20),'0':(176,120,24),'1':(204,150,28),'2':(240,192,52),'3':(255,228,120),'K':(40,40,44),'k':(78,78,84),
   'G':(66,68,76),'g':(120,122,130),'w':(186,188,196),'T':(240,220,130),'t':(206,182,90),
   'R':(170,34,26),'r':(222,72,52),'S':(96,98,104),'s':(160,162,170),'v':(214,216,222),'W':(104,70,36),'x':(150,108,60)}
V={
'A Gomitolo di spago':[
"................",
"................",
".....qqqqq......",
"...qqhHhjjqq....",
"..qhHjhhjhjJq...",
"..qHhjHhjjhJq...",
".qhjhhjHhjjhJq..",
".qHhjjhhjhjjJq..",
".qhjhHjjhjhJJq..",
".qjhjjhjjhJJJq..",
"..qjjhjjJjJJq...",
"..qJjjJJjJJJq.h.",
"...qqJJJJJqq.hj.",
".....qqqqqjhhj..",
"..........jj....",
"................"],
'B Spago sul picchetto':[
"................",
"......DD........",
".....DeED.......",
".....DeED.......",
"....qhHhjq......",
"....qHhjhq......",
"....qhjhJq......",
"....qHhjhq......",
"....qhjhJq......",
"....qjhJJq.hh...",
".....DeED.hjjh..",
".....DeED.j..jh.",
".....DdED.....h.",
"......DD......j.",
"......D.......h.",
"..............j."],
'C Spago coi nodi e il piombino':[
"................",
"......DDDD......",
".....DeEEeD.....",
".....DdddeD.....",
"........h.......",
"........j.......",
".......jJj......",
"........h.......",
"........j.......",
".......jJj......",
"........h.......",
"........j.......",
".......SSS......",
"......SwvsS.....",
".......SsS......",
"........S......."],
}
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',22)
S=20; out=Image.new('RGB',(len(V)*(16*S+60)+40,16*S+160),(46,46,52)); d=ImageDraw.Draw(out)
for i,(nome,m) in enumerate(V.items()):
    im=Image.new('RGBA',(16,16))
    for y,row in enumerate(m):
        assert len(row)==16,(nome,y,len(row))
        for x,c in enumerate(row):
            if P[c]: im.putpixel((x,y),P[c]+(255,))
    x=40+i*(16*S+60)
    bg=Image.new('RGBA',(16*S,16*S),(139,139,139,255)); bg.alpha_composite(im.resize((16*S,16*S),Image.NEAREST))
    out.paste(bg,(x,60)); d.text((x,15),nome,font=f,fill=(240,240,240))
    sm=Image.new('RGBA',(36,36),(139,139,139,255)); sm.alpha_composite(im.resize((32,32),Image.NEAREST),(2,2)); out.paste(sm,(x,16*S+80))
    d.text((x+46,16*S+86),'grandezza in inventario (x2)',font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',16),fill=(200,200,200))
out.save('/mnt/user-data/outputs/rotella_metrica.png')
