from PIL import Image, ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
O='/tmp/legni/'; MOD='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'; VT='/home/claude/jar264/assets/minecraft/textures/block/'
NOMI=[('jacaranda','Jacaranda'),('beech','Faggio'),('palo_verde','Palo verde'),('soul','Anime'),('end','End'),('palm','Palma'),('baobab','Baobab')]
def atl(k): return Image.open(f'{O}{k}/shutter.png' if k not in ('palm','baobab') else MOD+f'block/shutter/{k}_shutter.png').convert('RGBA')
def ico(k): return Image.open(f'{O}{k}/shutter_item.png' if k not in ('palm','baobab') else MOD+f'item/shutter/{k}_shutter.png').convert('RGBA')
mattone=Image.open(VT+'stone_bricks.png').convert('RGBA'); vetro=Image.open(VT+'glass.png').convert('RGBA')
for i,(k,n) in enumerate(NOMI):
    pan=atl(k).crop((64,32,80,64))
    muro=Image.new('RGBA',(5*16,4*16))
    for bx in range(5):
        for by in range(4): muro.paste(mattone,(bx*16,by*16))
    for by in (1,2): muro.paste(vetro,(2*16,by*16),vetro)
    muro.paste(pan,(16,16),pan); f=pan.transpose(Image.FLIP_LEFT_RIGHT); muro.paste(f,(48,16),f)
    muro.resize((5*16*4,4*16*4),Image.NEAREST).save(f'/tmp/doc_finestra_{k}.png')
    G=Image.new('RGBA',(16*8+90,32*8),(0,0,0,0)); p=pan.resize((128,256),Image.NEAREST); G.paste(p,(0,0),p)
    c=ico(k).resize((64,64),Image.NEAREST); G.paste(c,(140,96),c); G.save(f'/tmp/doc_persiana_{k}.png')
