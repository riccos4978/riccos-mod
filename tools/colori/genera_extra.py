# texture colorate che genera.py non riconosce dal nome (singolari o cartelle con nomi italiani)
import sys,os; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from ricolora import trasforma
from PIL import Image
T='/home/claude/riccos-mod/src/main/resources/assets/'
RIF={'bordeaux':'red','coral':'red','sage':'green','ochre':'yellow','lilac':'purple','aquamarine':'cyan','forest':'green','cream':'yellow','teal':'cyan','mauve':'pink'}
import os as _os
_solo=_os.environ.get('SOLO'); RIF={k:v for k,v in RIF.items() if not _solo or k in _solo.split(',')}
MOD=['riccos/textures/block/{}_terracotta_panel.png','riccos/textures/block/canvas_{}_sign.png','riccos/textures/block/canvas_{}_hanging_sign.png',
     'minecraft/textures/block/canvas_{}_sign.png','minecraft/textures/block/canvas_{}_hanging_sign.png','riccos/textures/block/cornici/{}_fondo.png',
     'riccos/textures/block/cornici/{}_fondo_luminoso.png','riccos/textures/block/pietre/{}_terracotta_shingle.png','riccos/textures/block/vasi/{}_lato.png',
     'riccos/textures/block/vasi_fiori/{}.png']
for n,r in RIF.items():
    for m in MOD: trasforma(Image.open(T+m.format(r)),n,m).save(T+m.format(n))
