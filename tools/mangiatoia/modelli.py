import math
def el(f,t,tex,faces='all',rot=None,uv=None):
    nomi=['north','south','east','west','up','down'] if faces=='all' else faces
    e={'from':list(f),'to':list(t),'faces':{}}
    for n in nomi:
        tx=tex.get(n) if isinstance(tex,dict) else tex
        if tx: e['faces'][n]={'texture':tx}
    if rot: e['rotation']=rot
    return e
# ---------------- abbeveratoio ----------------
def abb_corpo():
    L={'north':'#lato','south':'#lato','east':'#lato','west':'#lato','up':'#bordo','down':'#fondo'}
    return {'textures':{'lato':'riccos:block/abbeveratoio_lato','bordo':'riccos:block/abbeveratoio_bordo','fondo':'riccos:block/abbeveratoio_fondo','particle':'riccos:block/abbeveratoio_lato'},
     'elements':[
        el((0,0,1),(16,1,15),{'north':'#fondo','south':'#fondo','up':'#fondo','down':'#fondo'}),
        el((0,1,3),(16,2,13),{'up':'#fondo'}),
        el((0,1,1.5),(16,9,3),L), el((0,1,13),(16,9,14.5),L),
        el((0,9,1),(16,10.5,3.5),'#bordo'), el((0,9,12.5),(16,10.5,15),'#bordo')]}
def abb_capo(fine):
    x0,x1=(14,16) if fine else (0,2)
    L={'north':'#lato','south':'#lato','east':'#lato','west':'#lato','up':'#bordo'}
    fx=(15.75,16) if fine else (0,0.25)
    return {'textures':{'lato':'riccos:block/abbeveratoio_lato','bordo':'riccos:block/abbeveratoio_bordo','ferro':'riccos:block/abbeveratoio_ferro','particle':'riccos:block/abbeveratoio_lato'},
     'elements':[el((x0,1,3),(x1,9,13),L), el((x0,9,3.5),(x1,10.5,12.5),'#bordo'),
        # fascia di ferro che abbraccia il capo della vasca
        el((x0+(0.5 if fine else 0.5),1.5,1.25),(x1-(0.5 if fine else 0.5),8.5,1.5),{'north':'#ferro','up':'#ferro'}),
        el((x0+0.5,1.5,14.5),(x1-0.5,8.5,14.75),{'south':'#ferro','up':'#ferro'}),
        el((fx[0],1.5,1.25),(fx[1],8.5,14.75),{'east' if fine else 'west':'#ferro'})]}
def abb_acqua():
    return {'textures':{'c':'riccos:block/vasi2_acqua','particle':'riccos:block/vasi2_acqua'},'elements':[el((0,8,3),(16,8,13),{'up':'#c'})]}
# ---------------- mangiatoia di legno ----------------
ANG=15
def man_corpo(legno):
    # niente facce a est e ovest: in fila sono interne, ai capi le copre la testata (se no si sovrappongono e sfarfallano)
    A={'north':'#assi','south':'#assi','up':'#assi','down':'#assi'}
    return {'textures':{'assi':f'riccos:block/mangiatoia/{legno}_assi','particle':f'riccos:block/mangiatoia/{legno}_assi'},
     'elements':[el((0,5,5),(16,6,11),A),
        el((0,5,4),(16,12,5),A,rot={'angle':-ANG,'axis':'x','origin':[8,5,5]}),
        el((0,5,11),(16,12,12),A,rot={'angle':ANG,'axis':'x','origin':[8,5,11]})]}
def man_capo(legno,fine):
    x0,x1=(15,16) if fine else (0,1)
    px0,px1=(13.5,15.5) if fine else (0.5,2.5)
    A='#assi'; P='#palo'
    return {'textures':{'assi':f'riccos:block/mangiatoia/{legno}_assi','palo':f'riccos:block/mangiatoia/{legno}_palo','particle':f'riccos:block/mangiatoia/{legno}_assi'},
     'elements':[el((x0,5,2),(x1,12,14),A),
        el((px0,0,3),(px1,6,5),P), el((px0,0,11),(px1,6,13),P),
        el((px0+0.5,2,5),(px1-0.5,3,11),P)]}
def man_cibo(tipo,q):
    top=6+q*1.5; w=(top-6)*math.tan(math.radians(ANG))
    return {'textures':{'c':f'riccos:block/mangiatoia/cibo_{tipo}','particle':f'riccos:block/mangiatoia/cibo_{tipo}'},
     'elements':[el((0,6,5-w+0.3),(16,top,11+w-0.3),{'up':'#c'})]}
