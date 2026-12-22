from PIL import Image, ImageDraw, ImageFont
import sys
M='/tmp/mano/'
items=[("tronco (lato)",M+'D_olive_log.png'),("tronco (cima)",M+'D_olive_log_top.png'),("scortecciato (lato)",M+'B_stripped_olive_log.png'),("scortecciato (cima)",M+'D_stripped_olive_log_top.png'),
("assi","block/olive_planks.png"),("foglie","block/olive_leaves.png"),("foglie con olive","block/fruiting_olive_leaves.png"),("alberello","block/olive_sapling.png"),
("porta (sopra)","block/olive_door_top.png"),("porta (sotto)","block/olive_door_bottom.png"),("porta (icona)","item/olive_door.png"),("botola","block/olive_trapdoor.png"),
("intagliato","block/carved/carved_olive.png"),("intagliato (cima)","block/carved/carved_olive_top.png"),("persiana (icona)","item/shutter/olive_shutter.png"),("persiana (blocco)","block/shutter/olive_shutter.png"),
("mensola","block/olive_shelf.png"),("cartello (icona)","item/olive_sign.png"),("cartello appeso (icona)","item/olive_hanging_sign.png"),("cartello (entità)","block/olive_sign.png"),
("cartello appeso (entità)","block/olive_hanging_sign.png"),("barca (icona)","item/olive_boat.png"),("barca con baule (icona)","item/olive_chest_boat.png"),("barca (entità)","entity/boat/olive.png"),
("credenza (fronte)","block/fd/olive_cabinet_front.png"),("credenza (aperta)","block/fd/olive_cabinet_front_open.png"),("credenza (lato)","block/fd/olive_cabinet_side.png"),("credenza (sopra)","block/fd/olive_cabinet_top.png"),
("falò (tronco 1)","block/campfire/olive_campfire_log_1.png"),("falò (tronco 2)","block/campfire/olive_campfire_log_2.png"),("falò (icona)","item/campfire/olive_campfire_base.png"),("ceppo (cima)","block/stump/olive_top.png"),
("salice intagliato (nuovo)",M+'E_carved_willow.png')]
C=4; S=160; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
R=(len(items)+C-1)//C
W=Image.new('RGB',(C*(S+20)+10,R*(S+40)+10),(40,40,46)); d=ImageDraw.Draw(W)
for i,(n,p) in enumerate(items):
    t=Image.open(p).convert('RGBA'); w,h=t.size; k=min(S/w,S/h); k=max(1,int(k)) if k>=1 else k
    t=t.resize((max(1,int(w*k)),max(1,int(h*k))),Image.NEAREST)
    x=10+(i%C)*(S+20); y=10+(i//C)*(S+40)
    d.text((x,y),f"{i+1}. {n}",fill=(240,240,240),font=f)
    bg=Image.new('RGBA',(S,S),(60,60,68,255)); bg.alpha_composite(t,((S-t.width)//2,(S-t.height)//2)); W.paste(bg,(x,y+22))
W.save('/mnt/user-data/outputs/set_ulivo.png'); print(W.size)
