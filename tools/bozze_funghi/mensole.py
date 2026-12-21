from PIL import Image
import random, json
W,D=7,5
def tex(nome,anelli,lato,crema,seed):
    random.seed(seed); im=Image.new('RGBA',(16,16),(0,0,0,0)); p=im.load()
    def sp(c): f=random.uniform(0.93,1.05); return tuple(max(0,min(255,int(v*f))) for v in c)+(255,)
    for z in range(D):
        for x in range(W):
            r=min(x,W-1-x,z); p[x,z]=sp(anelli[min(r,len(anelli)-1)])
    # fianco: sopra più chiaro, sotto scuro con un secondo tono scuro
    for x in range(16):
        p[x,6]=sp(lato[0]); p[x,7]=sp(lato[1] if x%3 else lato[2])
    for y in range(8,16):
        for x in range(8,16): p[x,y]=sp(crema[(x+y)%3==0])
    im.save(nome)
tex('m_coda_tacchino.png',[(206,194,166),(104,72,52),(98,106,118),(80,58,42)],[(150,120,92),(84,60,44),(66,48,36)],[(214,204,176),(196,186,158)],1)
tex('m_sulfureo.png',[(244,208,80),(222,134,36),(236,170,50),(196,100,28)],[(232,150,42),(186,92,26),(160,76,22)],[(238,206,80),(222,188,62)],2)
tex('m_orecchione.png',[(212,206,194),(148,140,130),(176,168,156),(128,120,112)],[(168,160,148),(126,118,110),(108,102,96)],[(232,226,214),(218,212,200)],3)
def mensola(x,y,z):
    return [{"from":[x,y,z],"to":[x+W,y+2,16],"faces":{"up":{"uv":[0,0,W,D],"texture":"#t"},"north":{"uv":[0,6,W,8],"texture":"#t"},
             "east":{"uv":[0,6,D,8],"texture":"#t"},"west":{"uv":[0,6,D,8],"texture":"#t"},"down":{"uv":[8,8,8+W,8+D],"texture":"#t"}}},
            {"from":[x+1,y-1,z+1],"to":[x+W-1,y,16],"faces":{f:{"uv":[8,8,8+W-2,9],"texture":"#t"} for f in ("north","east","west")}|{"down":{"uv":[8,8,8+W-2,8+D-1],"texture":"#t"}}}]
POS=[(1,11,11),(8,6,11),(2,2,11)]
for k in (1,2,3):
    json.dump({"parent":"minecraft:block/block","textures":{"t":"#t","particle":"#t"},"elements":[e for p in POS[:k] for e in mensola(*p)]},open(f'mensola_nuova_{k}.json','w'),indent=1)
