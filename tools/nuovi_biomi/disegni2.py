from disegni import img,POS,RIC,ROD,D as D1
from PIL import Image, ImageDraw, ImageFont
MUG={'O':(10,26,24),'d':(18,44,38),'m':(28,64,52),'b':(42,86,66),'l':(66,110,84),'L':(98,136,108),'t':(70,46,28),'T':(100,70,42)}
MIR={'O':(18,36,20),'d':(30,58,30),'m':(46,82,40),'b':(66,108,52),'l':(94,134,70),'t':(92,48,40),'T':(130,70,56),'k':(26,30,72),'K':(48,62,128),'j':(98,118,178),'J':(160,176,214)}
D={}
D['1 posidonia bassa (a nastro)']=img([
"","","","","..TT.........TT","..tl........Tt","..bl..TT....lb","..bm..tl...lm",
"..lm..lb..lbm","...bm.bm..bm","...lm.lm.lbm..TT","....bmbm.bm..lt",".TT.lmbmlbm.lbm","..lbmlmmbmlbm","...dmdmmmmd","....OdmmdO",],POS)
D['2 posidonia alta (a nastro)']=img([
"","","......TT","......tl","......lb......TT","..TT..bl.....Tt","..tl..bm.....lb","..lb..lm.....bm",
"..bl..bm....lm","..bm..lm....bm","..lm..bm...lbm","...bm.lm...bm","...lm.bm...lm","...bm.lmm.lbm","....bmbmm.bm..TT","....lmlmm.lm..lt",
".TT.lmbmm.bm.lb",".tl..bmlm.lmlbm",".lb..lmbm.bmbm","..bm.bmlmlbmbm","..lm.lmbmbmlm","...bmbmlmlmbm","...lmlmbmbmbm","....bmlmlmbm",
"....dmbmbmmd","....dmmmmmdd","....dmdmmmd","....dmmmdmd","....OdmmdO",".....dmdO",".....OdO","",],POS,32)
D['4B riccio, aculei lunghi']=img([
"","","","","..l....l....l","...b...b...b","....m.lm..m",".l...mbmbmm..l",
"..bm.lbLbmbmm","....mlbmbmbm","lbmbLblbmbmdmb","..dbbmbmbmdd",".l.dmbmmmdmd.d","..OdmdmdmdO","...OOdOdOO","",],RIC)
D['7A pino mugo']=img([
"","","","",".....l...l","..l..bl.lb..l","..bl.mb.bm.lb",".l.mbdmlbmdbm.l",
".bl.mdmbmdmmlb.","lbmlbmdmlbmdbmb",".mdmbmdlbmdmlbm","lbmdmdOdmdmbmdm",".dOdmtTtdOdmdO.","..OOdtTtOtOdO","....tT.tT.t","...tT...tT",],MUG)
D['8A mirtillo, senza bacche']=img([
"","","","","","","......lb","..lb.lbmb.lb",
".lbmblbmdlbmb","..bmdbmdmbmd",".lbmbmdlbmdmb","..dmdmbmdmd","...OdmdmdmO","....t.T.t","....tT.Tt","...tT..tT",],MIR)
D['8B mirtillo, con bacche']=img([
"","","","","","","......lb","..lb.lbmb.lb",
".lbJjlbmdJjmb",".jKKkKmdjKKkd",".kKkkbdJjKkmb","..kkdmjKKkd.",".JjOdmkKkmO","jKKk.T.kkt","kKkk.T.Tt",".kk..tT",],MIR)
S=7; W=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
sab=Image.open(V+'sand.png').convert('RGBA'); erba=Image.open(V+'grass_block_side.png').convert('RGBA'); pietra=Image.open(V+'stone.png').convert('RGBA')
acqua=Image.new('RGBA',(W,2*W),(40,80,190,95))
D['6B rododendro']=D1['6B rododendro, cespuglio']
items=list(D.items()); cols=4
out=Image.new('RGB',(cols*(W+60)+20,2*(3*W+64)),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,im) in enumerate(items):
    x=15+(k%cols)*(W+60); y=8+(k//cols)*(3*W+64)
    marino=n[0] in '124'; sotto=sab if marino else (pietra if n[0]=='7' else erba)
    t=im.resize((W,W*im.height//16),Image.NEAREST)
    out.paste(t,(x,y+(0 if im.height==32 else W)),t); out.paste(sotto.resize((W,W),Image.NEAREST),(x,y+2*W))
    if marino: out.paste(acqua,(x,y),acqua)
    num,nome=n.split(' ',1)
    d.text((x,y+3*W+4),num,fill=(255,220,120),font=f); d.text((x,y+3*W+20),nome.replace(' (','\n(').replace(', ',',\n'),fill=(230,230,230),font=f)
    im.save('v2_'+num+'.png')
out.save('/home/claude/doc_img/nuovi_biomi.png')
