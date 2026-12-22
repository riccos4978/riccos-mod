import sys
from PIL import Image
exec(open('/tmp/olivo/persiane.py').read().split('def ridisegna')[0])
for n in ('palm','baobab'):
  for kind in ('block','item'):
    src=Image.open(f'{T}{kind}/shutter/{n}_shutter.png').convert('RGBA')
    for idx in range(1,9):
        try: z=componenti(src,idx)
        except IndexError: break
        bb=[(min(a for a,_ in q),min(b for _,b in q),max(a for a,_ in q),max(b for _,b in q),len(q)) for q in z]
        print(n,kind,idx,len(z),bb[:8])
