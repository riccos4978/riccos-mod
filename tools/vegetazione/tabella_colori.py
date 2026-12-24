"""Tabella dei fiori (vanilla, mod e nuovi) divisi per il colorante che danno."""
from PIL import Image, ImageDraw, ImageFont
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
T=R+'textures/block/'; N='/home/claude/riccos-mod/tools/vegetazione/'
VB='/home/claude/jar264/assets/minecraft/textures/'
def t(n): return Image.open(T+n+'.png').convert('RGBA').crop((0,0,16,16))
def nu(n): return Image.open(N+n).convert('RGBA')
def va(n): return Image.open(VB+'block/'+n+'.png').convert('RGBA').crop((0,0,16,16))
def it(n): return Image.open(VB+'item/'+n+'.png').convert('RGBA')
def trifoglio():
    # i trifogli sono un tappeto steso a terra: lo mostro un po' inclinato come appare dall'alto
    im=t('clovers'); return im
M='mod'; X='nuovo'; Vn='vanilla'
righe=[
('white','bianco',[(Vn,'mughetto',va('lily_of_the_valley')),(M,'camomilla',t('camomilla')),(M,'giglio del deserto',t('fiore_deserto_bianco')),(M,'orchidea bianca',t('white_orchid')),(X,'giglio di mare',nu('fiore2_6.png'))]),
('light_gray','grigio chiaro',[(Vn,'fiordaliso bianco',va('azure_bluet')),(Vn,'margherita',va('oxeye_daisy')),(Vn,'tulipano bianco',va('white_tulip')),(M,'stella alpina',t('stella_alpina'))]),
('gray','grigio',[(Vn,'eyeblossom chiuso',va('closed_eyeblossom')),(X,'campanula pallida',nu('colore3_grigio_3.png')),(X,'fior di luna',nu('fior_di_luna_giorno.png')),(X,'mughetto pallido',nu('colore7_grigio_1B.png'))]),
('black','nero',[(Vn,'rosa avvizzita',va('wither_rose')),(X,'iris nero',nu('colore_nero_1.png')),(X,'tulipano nero',nu('colore3_nero_2.png')),(X,'malvarosa nera',nu('colore_nero_3.png'))]),
('brown','marrone',[(Vn,'semi di cacao',it('cocoa_beans')),(M,'tifa',t('tifa_top')),(X,'crisantemo bronzo',nu('colore_marrone_1.png')),(X,'cosmo cioccolato',nu('colore3_marrone_2.png'))]),
('red','rosso',[(Vn,'papavero',va('poppy')),(Vn,'tulipano rosso',va('red_tulip')),(Vn,'rosaio',va('rose_bush_top')),(Vn,'barbabietola',it('beetroot')),(M,'ocotillo',t('ocotillo_sopra')),(M,'petali rossi',t('fiori_rossi')),(X,'garofano selvatico',nu('fiore2_B.png'))]),
('orange','arancione',[(Vn,'tulipano arancione',va('orange_tulip')),(Vn,'torchflower',va('torchflower')),(Vn,'eyeblossom aperto',va('open_eyeblossom')),(M,'fiore del deserto',t('fiore_deserto_arancio')),(M,'petali arancioni',t('fiori_arancioni')),(X,'aloe',nu('nuova_2.png')),(X,'calendula',nu('fiore3_C.png'))]),
('yellow','giallo',[(Vn,'dente di leone',va('dandelion')),(Vn,'dente di leone d\'oro',va('golden_dandelion')),(Vn,'girasole',va('sunflower_front')),(Vn,'fiori selvatici',va('wildflowers')),(M,'fiore di cactus',t('yellow_cactus_flower')),(M,'orchidea gialla',t('yellow_orchid')),(M,'agave fiorita',t('flowering_agave')),(X,'verbasco',nu('fiore2_F.png'))]),
('lime','verde lime',[(Vn,'cetriolo di mare (fornace)',va('sea_pickle')),(X,'euforbia',nu('colore_lime_1.png')),(X,'campane d\'Irlanda',nu('colore3_lime_3.png')),(X,'tulipano lime',nu('colore5_lime_1.png'))]),
('green','verde',[(Vn,'cactus (fornace)',va('cactus_side')),(M,'trifogli',trifoglio()),(X,'gladiolo verde',nu('colore5_verde_1.png')),(X,'orchidea verde',nu('colore8_verde_D.png'))]),
('cyan','ciano',[(Vn,'pianta brocca',va('pitcher_crop_top_stage_4')),(X,'convolvolo',nu('colore_ciano_2.png')),(X,'aster',nu('colore3_ciano_1.png')),(X,'lanterna delle anime',nu('lanterna_anime.png'))]),
('light_blue','azzurro',[(Vn,'orchidea blu',va('blue_orchid')),(M,"campanula dell'End",t('end_bellflower')),(M,'petali azzurri',t('fiori_azzurri')),(X,'nontiscordardimé',nu('colore2_azzurro_1.png'))]),
('blue','blu',[(Vn,'fiordaliso',va('cornflower')),(M,'iris',t('iris')),(X,'tulipano blu',nu('colore3_blu_1.png')),(X,'borragine',nu('colore_blu_2.png'))]),
('purple','viola',[(M,'lavanda',t('lavanda')),(M,'lavanda alta',t('lavanda_alta_sopra')),(M,'petali viola',t('fiori_viola')),(M,'glicine (no)',t('glicine')),(X,'croco',nu('fiore2_3.png')),(X,'cardo',nu('fiore3_A.png')),(X,'aquilegia',nu('fiore2_C.png'))]),
('magenta','magenta',[(Vn,'allium',va('allium')),(Vn,'lillà',va('lilac_top')),(M,'petali magenta',t('fiori_magenta')),(M,'occhio del vuoto',t('void_eye')),(M,'fiore di cipolla',t('onion_flower')),(X,'malva',nu('fiore2_E.png'))]),
('pink','rosa',[(Vn,'tulipano rosa',va('pink_tulip')),(Vn,'peonia',va('peony_top')),(Vn,'petali rosa',va('pink_petals')),(Vn,'fiore di cactus',va('cactus_flower')),(M,'ciclamino',t('ciclamino')),(M,'rosa del deserto',t('fiore_deserto_rosa')),(M,'orchidea rosa',t('pink_orchid')),(M,'rododendro',t('rhododendron')),(M,'cisto',t('cisto')),(M,'rampicanti (no)',t('flowering_vine_1')),(M,'ninfea (no)',t('ninfea_fiorita')),(X,'digitale',nu('fiore2_A.png')),(X,'echinacea',nu('fiore3_B.png'))]),
]
COL={Vn:(150,150,160),M:(230,230,235),X:(255,214,100)}
S=56; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',10); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
maxn=max(len(r[2]) for r in righe); RH=S+22; LW=190; CW=S+38
out=Image.new('RGB',(LW+maxn*CW+20,len(righe)*RH+70),(40,38,48)); d=ImageDraw.Draw(out)
d.text((12,10),"Vegetazione per colorante:",fill=(235,235,235),font=fb)
for k,(tipo,et) in enumerate(((Vn,'grigio = vanilla'),(M,'bianco = già nella mod'),(X,'giallo = nuovo, da mettere'))): d.text((250+k*230,10),et,fill=COL[tipo],font=fb)
d.text((12,30),"(no) = fiore della mod senza colorante",fill=(170,170,180),font=f)
for r,(c,nome,fs) in enumerate(righe):
    y=50+r*RH
    if r%2: d.rectangle((0,y-3,out.width,y+RH-4),fill=(46,44,54))
    out.paste(Image.open(VB+f'block/{c}_wool.png').convert('RGBA').resize((S-14,S-14),0),(12,y+4))
    dye=Image.open(VB+f'item/{c}_dye.png').convert('RGBA').resize((32,32),0); out.paste(dye,(64,y+10),dye)
    d.text((102,y+18),nome,fill=(240,240,240),font=fb)
    if not fs: d.text((LW+6,y+18),'— manca —',fill=(230,110,100),font=fb)
    for k,(tipo,n,im) in enumerate(fs):
        x=LW+k*CW; im=im.resize((S,S),0); out.paste(im,(x,y),im)
        d.text((x,y+S+2),n,fill=COL[tipo],font=f)
out.save('/home/claude/doc_img/fiori_per_colore.png')
