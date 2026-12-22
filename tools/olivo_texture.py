"""Texture dell'ulivo: le basi disegnate da Riccardo (sistemate: porta, botola, alberello, tronchi) e le derivate già pronte
in tools/olivo/texture (scuro a tavole per le persiane, intagliato nuovo). Rifà anche l'intagliato del salice."""
import shutil, os, glob
Q=os.path.join(os.path.dirname(os.path.abspath(__file__)),'olivo/texture/')
def copia(R):
    T=R+'assets/riccos/textures/'; M=R+'assets/minecraft/textures/'
    blocchi={'olive_planks':'block/olive_planks','olive_log':'block/olive_log','olive_log_top':'block/olive_log_top','stripped_olive_log':'block/stripped_olive_log',
        'stripped_olive_log_top':'block/stripped_olive_log_top','olive_leaves':'block/olive_leaves','olive_sapling':'block/olive_sapling',
        'olive_door_top':'block/olive_door_top','olive_door_bottom':'block/olive_door_bottom','olive_trapdoor':'block/olive_trapdoor',
        'olive_door_item':'item/olive_door','olive_boat_item':'item/olive_boat','olive_sign_item':'item/olive_sign','olive_hanging_sign_item':'item/olive_hanging_sign',
        'carved_olive':'block/carved/carved_olive','carved_olive_top':'block/carved/carved_olive_top',
        'carved_willow':'block/carved/carved_willow','carved_willow_top':'block/carved/carved_willow_top'}
    for a,b in blocchi.items():
        os.makedirs(os.path.dirname(T+b),exist_ok=True); shutil.copy(Q+a+'.png',T+b+'.png')
    for f in glob.glob(Q+'derivate/**/*.png',recursive=True):
        rel=f[len(Q+'derivate/'):]
        d=(M+rel[len('minecraft/'):]) if rel.startswith('minecraft/') else T+rel
        os.makedirs(os.path.dirname(d),exist_ok=True); shutil.copy(f,d)
    # ultima versione: tutto ricolorato dalle texture vanilla (tools/olivo/vanilla.py)
    V=Q.replace('texture/','texture_vanilla/')
    for f in glob.glob(V+'**/*.png',recursive=True):
        rel=f[len(V):]
        d=(M+rel[len('minecraft/'):]) if rel.startswith('minecraft/') else T+rel
        os.makedirs(os.path.dirname(d),exist_ok=True); shutil.copy(f,d)
