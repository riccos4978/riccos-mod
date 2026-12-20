# Porto dell'End + nave (da fare)

File originali di Riccardo (salvati dal mondo "New World (2)", 16/12/2026): `porto_end.nbt` (19×20×30) e `nave_da_porto.nbt` (14×25×30).

## Cosa vuole Riccardo
- **Loot**: la roba che ha messo nelle casse del porto (diamanti, oro, ferro, smeraldi, chorus, libro incantato, armatura e attrezzi di diamante)
  è il "catalogo" della loot table. Va sparsa in TUTTI i bauli e le casse, sia del porto sia della nave, ma **solo 2-3 pezzi per contenitore**
  (sono tanti contenitori: niente roba OP). Una loot table sola, `riccos:chests/porto_end`.
- **Nave**: si aggancia al **jigsaw del molo** del porto (in (2,9,22), orientation south_up, oggi vuoto: name/pool/target = minecraft:empty).
  Alla nave va aggiunto il jigsaw corrispondente sul lato che tocca il molo; porto = start pool, nave = pool agganciato.
- **Shulker**: nella nave gli structure block DATA "Sentry" (in (7,3,7) e (5,10,26)) = shulker → sostituirli con entità shulker nell'NBT.
  Gli structure block DATA "Chest" (in (6,4,6), (8,4,6)) → casse con la loot `riccos:chests/porto_end`.
  Mettere **qualche shulker anche nel porto**.
- **Elitre**: solo 0,1% nella cassa del capitano della nave (deciso da Riccardo 20/12).
- **Togliere gli structure block rimasti**: nave 3 LOAD in (7,2,11) (7,2,14) (7,2,17) + SAVE in (0,3,0); porto SAVE in (0,10,0).
- **Base di end stone**: il porto ha ~9 strati di end stone sotto (y 0..8). Toglierli e far adattare la struttura al terreno
  (terrain_adaptation / projection sul terreno) invece di piazzare l'isola extra.
- **Frequenza**: isole esterne dell'End, **più facile da trovare delle città dell'End** (non più rara).
