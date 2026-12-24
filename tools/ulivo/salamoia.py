from PIL import Image, ImageDraw, ImageFont
import colorsys
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/olive_in_salamoia.png'
im=Image.open(T).convert('RGBA')
def var(f):
    o=im.copy(); px=o.load()
    for y in range(16):
        for x in range(16):
            c=px[x,y]
            if not c[3]: continue
            h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]])
            if 0.1<h<0.2 and s>0.3 and y>4: px[x,y]=f(h,s,v)+(c[3],)
    return o
def rgb(h,s,v): return tuple(round(q*255) for q in colorsys.hsv_to_rgb(h,s,v))
A=var(lambda h,s,v: rgb(0.19,s*0.55,min(1,v*1.05)))   # salamoia più chiara e trasparente, verde pallido
B=var(lambda h,s,v: rgb(0.16,s*0.75,v*0.80))          # salamoia più scura e olio d'oliva
C=var(lambda h,s,v: rgb(0.22,s*0.45,min(1,v*1.12)))   # quasi acqua, si vedono bene le olive
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=[(im,'prima'),(A,'A più chiara'),(B,'B più scura'),(C,'C quasi trasparente')]
out=Image.new('RGB',(len(v)*(W+20)+20,W+40),(40,38,48)); d=ImageDraw.Draw(out)
for i,(x_,et) in enumerate(v):
    x=10+i*(W+20); t=x_.resize((W,W),0); out.paste((60,60,70),(x,8,x+W,8+W)); out.paste(t,(x,8),t); d.text((x,W+14),et,fill=(230,230,230),font=f); x_.save(f'salamoia_{et[0]}.png')
out.save('/home/claude/doc_img/olive_salamoia.png')
