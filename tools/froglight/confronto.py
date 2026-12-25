from PIL import Image, ImageDraw, ImageFont
M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/froglight/'
V='/home/claude/jar264/assets/minecraft/textures/block/'
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
rif=[('ocra vanilla',V+'ochre_froglight_{}.png'),('verde vanilla',V+'verdant_froglight_{}.png'),('perla vanilla',V+'pearlescent_froglight_{}.png'),('rossa mod',M+'red_froglight_{}.png'),('ciano mod',M+'cyan_froglight_{}.png'),('rosa mod',M+'pink_froglight_{}.png')]
IT={'bordeaux':'bordeaux','coral':'corallo','sage':'salvia','ochre':'ocra scura','lilac':'lilla','aquamarine':'acqua m.','forest':'v. bosco','cream':'crema','teal':'turchese','mauve':'malva'}
nuove=[(f'{i+1} {IT[c]}',M+c+'_froglight_{}.png') for i,c in enumerate(IT)]
S=64; W=S*2+36
out=Image.new('RGB',(20+10*W,2*(S*2+60)+30),(30,30,36)); d=ImageDraw.Draw(out)
for r,(tit,lst) in enumerate([('Riferimento',rif),('Colori nuovi',nuove)]):
    y=10+r*(S*2+70); d.text((20,y),tit,font=f,fill=(255,255,255)); y+=20
    for i,(n,p) in enumerate(lst):
        x=20+i*W
        for j,l in enumerate(('side','top')): out.paste(Image.open(p.format(l)).convert('RGB').resize((S,S),0),(x+j*(S+4),y))
        d.text((x,y+S+6),n,font=f,fill=(255,220,120))
out.save('/tmp/fl_tutte.png')
