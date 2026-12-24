"""Tabella dei nomi: italiano -> inglese, con l'ordine delle parole di Minecraft (aggettivo prima del nome)."""
import os, re, json
A='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
ids=sorted(set(f[:-5] for f in os.listdir(A+'items'))|set(f[:-5] for f in os.listdir(A+'blockstates')))
COL='white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
LEGNI='acacia bamboo baobab beech birch charcoal cherry crimson dark_oak jacaranda jungle mangrove oak olive pale_oak palm palo_verde poplar spirit spruce void warped willow'.split()
FRUTTI={'bacche':'sweet_berry','bacche_luminose':'glow_berry','chorus':'chorus_fruit','fragole':'strawberry','mirtilli':'blueberry','zucca':'pumpkin','fichi':'prickly_pear','mele':'apple','biscotto':'cookie','cioccolato':'chocolate'}
FIORI={'allium':'allium','camomilla':'chamomile','dente_di_leone':'dandelion','fiordaliso':'cornflower','margherita':'daisy','papavero':'poppy','misto':'mixed'}
METALLI={'diamante':'diamond','ferro':'iron','oro':'golden','rame':'copper','netherite':'netherite'}
SHERD={'ancora':'anchor','anfora':'amphora','bussola':'compass','campana':'bell','chiave':'key','conchiglia':'shell','corona':'crown','fiore_di_spora':'spore_blossom','girasole':'sunflower','lanterna':'lantern','libro':'book','lilla':'lilac','occhio':'eye','rana':'frog','scudo':'shield','smeraldo':'emerald','sole':'sun','stella':'star','vette':'peaks','zucca':'pumpkin'}
FISSI={
 'abbeveratoio':'water_trough','baccello_glicine':'wisteria_pod','barattolo_biscotti':'cookie_jar','barattolo_lucciole':'firefly_jar','barattolo_miele':'honey_jar','barattolo_vuoto':'empty_jar',
 'barile_bacche':'sweet_berry_barrel','barile_barbabietole':'beetroot_barrel','barile_carbone':'coal_barrel','barile_carote':'carrot_barrel','barile_mele':'apple_barrel','barile_merluzzo':'cod_barrel',
 'barile_mirtilli':'blueberry_barrel','barile_patate':'potato_barrel','barile_pesce_palla':'pufferfish_barrel','barile_pesci':'fish_barrel','barile_polvere_da_sparo':'gunpowder_barrel',
 'barile_salmone':'salmon_barrel','barile_tropicali_arancioni':'tropical_fish_barrel','bottiglia_allungata':'tall_bottle','bottiglia_modello':'bottle_model','bottiglie':'bottles','camomilla':'chamomile',
 'candelabro':'candelabra','lampadario':'chandelier','cappello_cuoco':'chef_hat','cappello_paglia':'straw_hat','carne_secca':'jerky',
 'cassa_barbabietole':'beetroot_crate_riccos','cassa_carote':'carrot_crate_riccos','cassa_cipolle':'onion_crate','cassa_lattughe':'lettuce_crate','cassa_patate':'potato_crate_riccos','cassa_pomodori':'tomato_crate_riccos',
 'cespuglio_fragole':'strawberry_bush','cespuglio_mirtilli':'blueberry_bush','ciclamino':'cyclamen','cisto':'rockrose','cioccolata_calda':'hot_chocolate','cipolla':'onion','cipolle':'onions','cipolle_selvatiche':'wild_onion_patch',
 'cornice_spettrale':'spectral_frame','cornice_spettrale_luminosa':'glowing_spectral_frame','cremino_carpet':'cremini_carpet','prugnolo_carpet':'st_georges_mushroom_carpet',
 'farina':'flour','fetta_formaggio':'cheese_slice','forma_formaggio':'cheese_wheel','fioriera':'planter','fioriera_crudo':'raw_planter','fornello':'stove','forno_vasaio':'kiln',
 'fragole':'strawberries','fragole_con_panna':'strawberries_and_cream','frittata':'frittata','frullato_fragole':'strawberry_smoothie','frutto_baobab':'baobab_fruit',
 'fungo_mensola':'oak_shelf_fungus','fungo_mensola_betulla':'birch_shelf_fungus','glicine':'wisteria','grembiule':'apron','gruppetto':'small_pile','impasto':'dough','impasto_salato':'salted_dough',
 'insalata_mista':'mixed_salad','insalata_olive':'olive_salad','insalata_patate':'potato_salad_riccos','insalata_pomodoro':'tomato_salad','involto_lattuga':'lettuce_wrap',
 'lattuga':'lettuce','lattughe':'lettuces','lattughe_selvatiche':'wild_lettuce_patch','lavanda':'lavender','lavanda_alta':'tall_lavender','macedonia':'fruit_salad','maiale_brasato':'braised_pork',
 'manichino':'mannequin','manzo_umido':'braised_beef','mattone_crudo':'unfired_brick','mirtilli':'blueberries','modello_cornice':'frame_model','modello_cornice_colorata':'colored_frame_model','modello_corona':'crown_model',
 'neve_dentro':'snow_cover','neve_pianta':'snowy_plant','nido_gallina':'chicken_nest','ninfea_fiorita':'flowering_lily_pad','olio_oliva':'olive_oil','olive_in_salamoia':'pickled_olives',
 'pane_formaggio':'cheese_bread','pane_miele':'honey_bread','panino_vegetariano':'veggie_sandwich','patata_ripiena':'stuffed_potato','pentola':'cooking_pot_riccos','piatto_formaggi':'cheese_platter','pila_libri':'book_pile',
 'pollo_arrosto':'roasted_chicken','polpette_salsa':'meatballs_in_sauce','pomodori':'tomato_plant','pomodori_selvatici':'wild_tomato_patch','pomodoro':'tomato_riccos','prosciutto_miele':'honey_ham','pure_patate':'potato_puree',
 'rametti':'twigs','ricettario':'cookbook','riso':'rice_riccos','riso_cotto':'cooked_rice_riccos','riso_pianta':'rice_plant','riso_pollo':'chicken_rice','risotto_zucca':'pumpkin_risotto','sacco_riso':'rice_sack',
 'sale':'salt','sale_sparso':'salt_pile','salgemma':'rock_salt','segheria':'sawmill','semi_lattuga':'lettuce_seeds','semi_pomodoro':'tomato_seeds_riccos','sidro_mele':'apple_cider','spezzatino_montone':'mutton_stew',
 'spicchio':'wedge','spiedino_frutta':'fruit_skewer','spiedino_pesce':'fish_skewer','spiedino_verdure':'vegetable_skewer','stella_alpina':'edelweiss','teschio_candela':'skull_candle','teschio_candela_muro':'skull_candle_wall',
 'tifa':'cattail','tornio':'pottery_wheel','uovo_tegamino':'fried_egg_riccos','zucca_ripiena':'filled_pumpkin','zuppa_pesce':'fish_soup','zuppa_pomodoro':'tomato_soup','zuppa_zucca':'pumpkin_soup',
 'fiore_deserto_arancio':'orange_desert_flower','fiore_deserto_bianco':'white_desert_flower','fiore_deserto_rosa':'pink_desert_flower',
 'fiori_arancioni':'orange_flowers','fiori_azzurri':'light_blue_flowers','fiori_magenta':'magenta_flowers','fiori_rossi':'red_flowers','fiori_viola':'purple_flowers',
 'foglie_secche_arancioni':'orange_dry_leaves','foglie_secche_gialle':'yellow_dry_leaves','foglie_secche_rosa':'pink_dry_leaves','foglie_secche_rosse':'red_dry_leaves','foglie_secche_verdi':'green_dry_leaves',
 'vaso_crudo':'raw_vase','vaso_agricolo':'farm_pot','vaso_agricolo_crudo':'raw_farm_pot','vaso_fiori_crudo':'raw_flower_pot',
 'potted_camomilla':'potted_chamomile','potted_ciclamino':'potted_cyclamen','potted_lavanda':'potted_lavender','potted_stella_alpina':'potted_edelweiss',
 'potted_fiore_deserto_arancio':'potted_orange_desert_flower','potted_fiore_deserto_bianco':'potted_white_desert_flower','potted_fiore_deserto_rosa':'potted_pink_desert_flower',
}
SUCCHI={'anguria':'melon','bacche':'sweet_berry','baobab':'baobab','carota':'carrot','fragole':'strawberry','mirtilli':'blueberry'}
def traduci(i):
    if i in FISSI: return FISSI[i]
    m=re.fullmatch(r'(.+)_coccio_crudo',i)
    if m: return 'raw_'+SHERD.get(m.group(1),m.group(1))+'_sherd'
    m=re.fullmatch(r'(.+)_pottery_sherd',i)
    if m and m.group(1) in SHERD: return SHERD[m.group(1)]+'_pottery_sherd'
    m=re.fullmatch(r'barattolo_fiori_(.+)',i)
    if m: return FIORI[m.group(1)]+'_flower_jar'
    m=re.fullmatch(r'fiore_secco_(.+)',i)
    if m: return 'dried_'+FIORI[m.group(1)]
    m=re.fullmatch(r'te_(.+)',i)
    if m: return FIORI[m.group(1)]+'_tea'
    m=re.fullmatch(r'cancello_largo_(.+)',i)
    if m: return m.group(1)+'_wide_gate'
    m=re.fullmatch(r'credenza_(.+)',i)
    if m: return m.group(1)+'_cabinet'
    m=re.fullmatch(r'mangiatoia_(.+)',i)
    if m: return m.group(1)+'_feeder'
    m=re.fullmatch(r'(candelabro|lampadario|fioriera|pennello|vaso|vaso_agricolo|vaso_fiori)_('+'|'.join(COL)+')',i)
    if m: return m.group(2)+'_'+{'candelabro':'candelabra','lampadario':'chandelier','fioriera':'planter','pennello':'paintbrush','vaso':'vase','vaso_agricolo':'farm_pot','vaso_fiori':'flower_pot'}[m.group(1)]
    m=re.fullmatch(r'corona_(.+)',i)
    if m: return METALLI[m.group(1)]+'_crown'
    m=re.fullmatch(r'falce_(.+)',i)
    if m: return METALLI[m.group(1)]+'_sickle'
    m=re.fullmatch(r'crostata_(.+)',i)
    if m: return FRUTTI[m.group(1)]+'_tart'
    m=re.fullmatch(r'torta_(.+)',i)
    if m: return FRUTTI[m.group(1)]+'_cake'
    m=re.fullmatch(r'pane_marmellata_(.+)',i)
    if m: return FRUTTI[m.group(1)]+'_jam_bread'
    m=re.fullmatch(r'marmellata_(.+?)(_[123])?',i)
    if m: return FRUTTI[m.group(1)]+'_jam'+(m.group(2) or '')
    m=re.fullmatch(r'salsa_pomodoro(_[123])?',i)
    if m: return 'tomato_sauce'+(m.group(1) or '')
    m=re.fullmatch(r'succo_(.+)',i)
    if m: return SUCCHI[m.group(1)]+'_juice'
    m=re.fullmatch(r'panino_(maiale|manzo|montone|pollo)(_verdure)?',i)
    if m: return {'maiale':'pork','manzo':'beef','montone':'mutton','pollo':'chicken'}[m.group(1)]+('_veggie' if m.group(2) else '')+'_sandwich'
    return None
if __name__=='__main__':
    IT=set(open('/tmp/ita_ids.txt').read().split())
    IT={i for i in IT if 'glass_pane' not in i}
    T={}; senza=[]
    for i in sorted(IT):
        n=traduci(i)
        if n is None: senza.append(i)
        elif n!=i: T[i]=n
    print('senza traduzione:',senza)
    nuovi=list(T.values()); doppi={n for n in nuovi if nuovi.count(n)>1}
    print('doppioni tra i nuovi:',doppi)
    print('già esistenti:',[ (k,v) for k,v in T.items() if v in ids])
    json.dump(T,open('tabella.json','w'),indent=1,ensure_ascii=False)
    print(len(T))
