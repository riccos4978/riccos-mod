"""Texture della palma e del cocco da Ecologics (MIT): i nomi 'coconut_*' del legno diventano 'palm_*'."""
import shutil, json, os
from PIL import Image
E='/tmp/altre/e/assets/ecologics/textures/'
def copia(R):
    T=R+'assets/riccos/textures/'; M=R+'assets/minecraft/textures/'
    for n in ['log','log_top','planks','door_top','door_bottom','trapdoor','shelf','sign','hanging_sign']:
        shutil.copy(E+f'block/coconut_{n}.png',T+f'block/palm_{n}.png')
    for n in ['log','log_top']: shutil.copy(E+f'block/stripped_coconut_{n}.png',T+f'block/stripped_palm_{n}.png')
    shutil.copy(E+'block/coconut_seedling.png',T+'block/palm_sapling.png')
    # foglie: in Ecologics sono grigie e le colora il gioco; qui le coloro una volta per tutte di verde palma
    im=Image.open(E+'block/coconut_leaves.png').convert('RGBA'); p=im.load(); tinta=(96,160,52)
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r,g,b,a=p[x,y]
            if a: p[x,y]=(r*tinta[0]//255,g*tinta[1]//255,b*tinta[2]//255,a)
    im.save(T+'block/palm_leaves.png')
    for n in ['door','sign','hanging_sign','boat','chest_boat']: shutil.copy(E+f'item/coconut_{n}.png',T+f'item/palm_{n}.png')
    shutil.copy(E+'entity/boat/coconut.png',T+'entity/boat/palm.png'); shutil.copy(E+'entity/chest_boat/coconut.png',T+'entity/chest_boat/palm.png')
    shutil.copy(E+'block/coconut_sign.png',M+'block/palm_sign.png'); shutil.copy(E+'block/coconut_hanging_sign.png',M+'block/palm_hanging_sign.png')
    shutil.copy(E+'gui/signs/coconut.png',M+'gui/signs/palm.png'); shutil.copy(E+'gui/hanging_signs/coconut.png',M+'gui/hanging_signs/palm.png')
    # cocco
    os.makedirs(T+'block/cocco',exist_ok=True)
    for i in range(3): shutil.copy(E+f'block/coconut_stage{i}.png',T+f'block/cocco/coconut_stage{i}.png')
    shutil.copy(E+'item/coconut_slice.png',T+'item/coconut_slice.png')
