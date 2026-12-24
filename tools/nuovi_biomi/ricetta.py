from PIL import Image
I='/home/claude/jar264/assets/minecraft/textures/item/'
gui=Image.open('/home/claude/jar264/assets/minecraft/textures/gui/container/crafting_table.png').convert('RGBA').crop((0,0,176,80))
ferro=Image.open(I+'iron_ingot.png').convert('RGBA'); bast=Image.open(I+'stick.png').convert('RGBA')
caz=Image.open('cazzuola_AB6.png').convert('RGBA')
# griglia 3x3 del tavolo: angolo (30,17), passo 18; risultato in (124,35)
assi=Image.open('/home/claude/jar264/assets/minecraft/textures/block/oak_planks.png').convert('RGBA')
ricetta={(1,0):ferro,(2,0):ferro,(1,1):bast}
for (cx,cy),it in ricetta.items(): gui.alpha_composite(it,(30+cx*18,17+cy*18))
gui.alpha_composite(caz,(124,35))
gui.resize((176*4,80*4),0).save('/home/claude/doc_img/cazzuola_ricetta.png')
