from PIL import Image, ImageDraw, ImageFont
from spaghetti import S, piatto
from disegni import img
S2=dict(S); S2['o']=(118,76,30)
import spaghetti
spaghetti.S.update(S2)
# F: matassa bassa, fili ad arco separati da solchi scuri; la ciotola resta visibile sotto
F=piatto([
"","",
".....PQQPp",
"....QPoooQPp",
"...PoQQPPpoQP",
"..QoPpoooQPpoP",
"..PQoQAaPPoPQp",
"...pPPoPpQPPp",
"","","","","","","","",],1)
# G: come la F, con un filo che ricade sul bordo
G=piatto([
"","",
".....PQQPp",
"....QPoooQPp",
"...PoQQPPpoQP",
"..QoPpoooQPpoP",
"..PQoQAaPPoPQp",
"...pPPoPpQPPpQ",
".............P",
".............p",
"","","","","","",],1)
for im in (F,G): im.putpixel((11,5),S['g']+(255,))
F.save('spaghetti_F.png'); G.save('spaghetti_G.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
D=Image.open('spaghetti_D.png')
v=(('D','prima',D),('F','matassa con solchi',F),('G','con un filo che ricade',G))
out=Image.new('RGB',(3*(W+80)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(v):
    x=15+i*(W+80); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    s=im.resize((32,32),0); out.paste(s,(x+W+8,8+W-32),s)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/spaghetti.png')
