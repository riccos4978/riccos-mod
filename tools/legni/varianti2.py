import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from varianti import *
V2='/tmp/varianti2/'; os.makedirs(V2,exist_ok=True)
# tre lilla: dal rosa del ciliegio, meno saturi e più chiari (lavanda)
LILLA={'a':palette('cherry_leaves',270,0.85,0.97,rosa),'b':palette('cherry_leaves',262,0.70,1.00,rosa),'c':palette('cherry_leaves',280,1.05,0.93,rosa)}
VERDE_J=palette('cherry_leaves',None,1.0,0.95,verde)
def da_testo_p(righe,F,Cr):
    im=Image.new('RGBA',(16,16))
    for y,r in enumerate(righe):
        for x,c in enumerate(r):
            if c=='.': continue
            if c.isdigit(): col=F[min(len(F)-1,int(int(c)/7*(len(F)-1)+0.5))]
            elif c in 'abcdefgh': col=Cr[min(len(Cr)-1,int('abcdefgh'.index(c)/7*(len(Cr)-1)+0.5))]
            elif c=='g': col=GIALLO[1]
            elif c=='y': col=GIALLO[0]
            elif c=='n': col=NUCLEO
            elif c=='s': col=STELLA
            im.putpixel((x,y),col+(255,))
    return im
TR_J=palette('spruce_log',300,0.35,0.85)          # corteccia grigio-bruna con un filo di viola
TR_E=palette('crimson_stem',250,0.55,0.55)        # gambo indaco scuro
def bucati(im,frazione,seed):
    """buchi dove il fogliame è più scuro, come nelle foglie vanilla"""
    px=[(x,y) for y in range(16) for x in range(16) if im.getpixel((x,y))[3]>0]
    px.sort(key=lambda p:lum(im.getpixel(p)[:3])); rnd=random.Random(seed)
    scuri=px[:int(len(px)*frazione*2.2)]; o=im.copy()
    for p in rnd.sample(scuri,int(len(px)*frazione)): o.putpixel(p,(0,0,0,0))
    return o
out={}
# --- foglie ---
for k,P in LILLA.items():
    out[f'jac_foglie_{k}']=rimappa(specchio(sposta(vt('cherry_leaves'),5,3)),lambda x,y,c:VERDE_J if verde(c) else P,1)
out['faggio_foglie']=bucati(rimappa(colora_foglie(foglie2('beech'),'beech'),lambda x,y,q:P_FAGGIOF,6),0.12,1)
pv=sposta(specchio(vt('flowering_azalea_leaves')),3,5)                       # azalea specchiata e spostata
pv=unisci(pv,sposta(vt('flowering_azalea_leaves'),9,2),lambda x,y:(x+y)%7==0 and not rosa(vt('flowering_azalea_leaves').getpixel(((x-9)%16,(y-2)%16))))
out['palo_foglie']=rimappa(pv,lambda x,y,c:P_GIALLOF if rosa(c) else P_LIMEF,8)
an=rimappa(colora_foglie(foglie2('soul'),'soul'),lambda x,y,q:P_ANIME,12); put(an,[(2,2),(7,2),(12,2),(3,7),(9,8)],NUCLEO)
out['anime_foglie']=bucati(an,0.10,2)
out['end_foglie']=Image.open('/tmp/varianti/end_foglie_2.png')
# --- alberelli ---
for k,P in LILLA.items():   # jacaranda: chioma a ombrello lilla su tronchetto grigio-bruno
    J=["................","...45655.4565...","..4677657667664.",".357766456677653",".246553335564421","..1321.d..2321..",".......ed.......","......e.ed......",".....e...ed.....","........ed......","........ed......",".......fed......","........ed......","........ed......","........ed......",".......eedd....."]
    out[f'jac_alberello_{k}']=da_testo_p(J,P,TR_J)
out['faggio_alberello']=Image.open('/tmp/varianti/beech_alberello_2.png')
pa=Image.open('/tmp/varianti/palo_verde_alberello_2.png').convert('RGBA')
pa=sposta(pa,0,0); put(pa,[(3,4),(12,3),(10,7),(5,8)],P_GIALLOF[-1]); put(pa,[(3,5),(12,4)],P_GIALLOF[1])
out['palo_alberello']=pa
S=["................",".......5........","......576.......","......676.......",".....56n65......",".....6nnn6......",".....56n65......","......454.......","......cb........",".....cb.........",".....cb.........","......cbn.......","...4...cb.4.....","..35..cbb.53....","...3cccbbcc3....","....cc.b.cc....."]
out['anime_alberello']=da_testo_p(S,P_ANIME,P_TRONCO_A)
for x,y in [(7,11),(8,12)]: out['anime_alberello'].putpixel((x,y),NUCLEO+(255,))
# End: tre disegni nuovi
E1=["......s.........",".....s6s...s....","......5...s6s...","......b....5....","...s..b...b.....","..s6s.bb.b......","...5...bbb......","...b...b........","....b..b..s.....",".....bbb.s6s....",".......b..5.....",".......b..b.....",".......bbb......",".......b........","......bbc.......",".....bb.cc......"]   # come il chorus: rami con le gemme luminose
E2=["................",".......s........","......s7........","......67.....s..","..s...57....s7..","..7s..47....67..","..67..36....56..","..56..3c...45...","...4c.bc..4c....","....cbbc.bc.....",".....bbcbb......","......bbc.......",".......bc.......",".......bc.......","......bbcc......",".....bb..cc....."]   # tre punte di cristallo che salgono
E3=["................","......4664......",".....476674.....",".....67ss76.....",".....67ss76.....",".....466664.....","......4554......","................","...3.......3....","...43..b..34....","....43.b.34.....",".....4cbc4......",".......bc.......",".......bc.......","......bbcc......",".....bb..cc....."]   # sfera che galleggia sopra un ciuffo
for i,E in enumerate((E1,E2,E3)):
    out[f'end_alberello_{i+1}']=da_testo_p(E,P_ENDF,TR_E)
out['faggio_tronco']=Image.open('/tmp/varianti/beech_tronco_2.png')
# porta End 12.3 con toni più chiari e più contrasto: tre proposte
TONI={'a':palette('warped_planks',230,0.80,1.05),'b':palette('warped_planks',222,0.70,1.20),'c':palette('warped_planks',238,0.95,0.95)}
base=colora(porta_end2(),'end')
for k,P in TONI.items():
    im=rimappa(base,lambda x,y,q:[STELLA] if q==STELLA else P,44)
    out[f'end_porta_{k}']=im
for k,im in out.items(): im.save(f'{V2}{k}.png')
