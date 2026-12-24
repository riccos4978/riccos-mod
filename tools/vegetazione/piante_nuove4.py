from PIL import Image, ImageDraw, ImageFont
exec(open('piante_nuove2.py').read().split('\nD={}\n')[0])
D={}
# croco: steli dritti e doppi (chiaro a sinistra, scuro a destra) che salgono da un ciuffo di foglie sottili
D['3 croco']=img([
"",
"",
"",
"",
"...U.U.....U.U",
"..VUyUV...VUyUV",
"..vVYVv...vVYVv",
"..xvyvx...xvyvx",
"...xvx.....xvx",
"....bm......bm",
"..l.bm..l...bm.l",
"..b.bm.lb..lbm.b",
"...bbmlb..lb.bmb",
"....dbmmbbmmbd",
"....OdmmmmdO",
"....OOdddOO",],CRO)
# giglio di mare: stelo più robusto, due pixel, e foglie a nastro grigio-verdi che si piegano
D['6 giglio di mare']=img([
"",
"",
"..W.W.W",
"...wyw",
"..WwywW....W.W.W",
"...qwq......wyw",
"....lb.....WwywW",
"....lb......qwq",
"....lm.......lb",
"..L.lm......lb",
"..lblm..L..lm..L",
"...blm.lb.lm..lb",
"t..lbmlbmlbm.lbd",
".lbbmbbmmdmbbd",
"..OdmdmmddOO",
"...OOddOOO",],GIG)
for k,im in D.items():
    n=k.split()[0]; ombreggia(im).save(f'nuova_{n}.png')
