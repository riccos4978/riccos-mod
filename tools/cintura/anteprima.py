from PIL import Image, ImageDraw, ImageFont
P={'.':None,
 'L':(102,55,25),'l':(130,72,34),'m':(160,96,48),'n':(190,124,66),
 'B':(150,110,30),'b':(232,196,96),
 'S':(70,72,78),'t':(140,142,148),'u':(196,198,204),
 'W':(104,70,36),'k':(88,46,20),'K':(76,38,16),'z':(176,128,40),'x':(134,94,50),'h':(214,150,86),'o':(116,62,28),'v':(232,234,238),'r':(108,110,116),'y':(250,228,140),'w':(156,112,62),'D':(64,34,14)}
V={
'4c Più ombre':[
"................",
"..SSS.......SS..",
".SvuuS.....WtuS.",
"S..x.S.....xSrS.",
"...x.......W....",
".LnWkL....LnxkL.",
".LhKoL....LhKoL.",
"LLhmoLkkkkLhmoLL",
"LhnmoLBybBLhnmoL",
"LnmlkLbDDzLnmlkL",
"LmloKLBzzBLmloKL",
".LokL.LKKL.LokL.",
".LLLL......LLLL.",
"................",
"................",
"................"],
'4b Cintura a U sfumata':[
"................",
"..SSS.......SS..",
".SvuuS.....WtuS.",
"S..x.S.....xStS.",
"...x.......W....",
".LnWoL....LnxoL.",
".LhlmL....LhlmL.",
"LLhmmLooooLhmmLL",
"LhnmlLBybBLhnmlL",
"LnmmlLbDDBLnmmlL",
"LmmloLBbBBLmlloL",
".LloL.LLLL.LloL.",
".LLLL......LLLL.",
"................",
"................",
"................"],
}
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',24)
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
out.save('/mnt/user-data/outputs/cintura.png')
