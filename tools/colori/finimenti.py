"""Finimenti del ghast nei colori nuovi: ricolora solo la stoffa (i pixel che cambiano tra un colore vanilla e l'altro),
il cuoio e gli occhialoni restano quelli vanilla."""
import sys, numpy as np
sys.path.insert(0, '/home/claude/riccos-mod/tools/colori')
from ricolora import trasforma
from PIL import Image
J='/home/claude/jar264/assets/minecraft/textures/'
RIF={'bordeaux':'red','coral':'red','sage':'green','ochre':'yellow','lilac':'purple','aquamarine':'cyan','forest':'green','cream':'yellow','teal':'cyan','mauve':'pink'}
import os as _os
_solo=_os.environ.get('SOLO'); RIF={k:v for k,v in RIF.items() if not _solo or k in _solo.split(',')}
def fai(rel, n):
    r=RIF[n]
    a=np.array(Image.open(J+rel.format(r)).convert('RGBA')); b=np.array(Image.open(J+rel.format('blue')).convert('RGBA'))
    stoffa=(np.abs(a.astype(int)-b.astype(int)).sum(axis=2)>30)&(a[:,:,3]>0)
    t=np.array(trasforma(Image.open(J+rel.format(r)).convert('RGBA'),n))
    out=a.copy(); out[stoffa]=t[stoffa]
    return Image.fromarray(out,'RGBA')
ITEM='item/{}_harness.png'; ENT='entity/equipment/happy_ghast_body/{}_harness.png'
