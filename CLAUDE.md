# riccos's mod: regole per le texture

Riccardo vuole che ogni texture nuova segua la guida "How to texture like Minecraft" di u/SirIkaros:

1. **Forma**: prima la sagoma con un colore solo. Una buona forma deve funzionare già così.
2. **Contorno**: più scuro e **più saturo** del colore base.
3. **Ombre**: i toni scuri sono più saturi, quelli chiari meno saturi. La luce viene da in alto a sinistra.
4. **Sporco**: alcuni colori sbordano in quelli vicini (circa un pixel su dieci). Il contorno in alto prende **2 toni più chiari**, quello in basso un **secondo tono scuro**.

## Cosa ha funzionato e cosa no
- Le texture generate con formule (onde, rumore sparso, anelli perfetti) sembrano "finte": vanno evitate.
- Va bene partire dalla struttura di una texture vanilla (per esempio la cima del tronco di quercia) e ricolorarla con la rampa della guida, più lo sporco.
- Per i ritocchi a una texture che gli piace già, si cambiano solo le sfumature e la forma resta identica.
- Le piante e i cristalli da piazzare si disegnano **visti di lato**, su sfondo trasparente (modello a croce, come l'ametista o i fiori).
- Le icone (cartelli, barche, persiane) usano la sagoma vanilla.
- Le anteprime vanno sempre mostrate prima di inserire, con **numeri e nomi**.
- Lo script con la rampa e la funzione di ombreggiatura è in `tools/mano/guida.py`, e la funzione `ombreggia` è in `tools/mano/ombreggia_fico.py`.

## Installazione
- Non sostituire mai il jar con il gioco aperto: provoca l'errore "invalid LOC header". Controlla l'ora di `logs/latest.log`: se finisce con "Stopping worker threads", il gioco è chiuso.
