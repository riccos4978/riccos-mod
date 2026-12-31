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
- Dopo ogni build il jar va **sempre installato subito**, anche con Minecraft aperto: Riccardo chiude il gioco da solo. Non aspettare che lo chiuda e non chiedere conferma.
- Se il gioco era aperto, basta dirgli in una riga di riavviarlo (con il jar cambiato a gioco aperto può comparire "invalid LOC header" finché non lo riavvia).

## Nomi
- Gli ID della mod sono in inglese, con l'ordine di Minecraft (`red_vase`, non `vase_red`). Le cose nuove si chiamano direttamente in inglese.
- I vecchi ID italiani sono in `data/riccos/nomi_vecchi.json`: `Names.id(...)` li traduce quando la mod registra o cerca qualcosa, e `RegistryMixin` fa trovare i blocchi ai mondi salvati prima. Non togliere voci da quella tabella, o i mondi vecchi perdono i blocchi.
- Il codice che riconosce gli oggetti dal nome usa `Names.percorso(...)`, che restituisce il nome di prima: le regole scritte con i nomi italiani (schede creative, tornio, vasi) continuano a funzionare.
- Classi e funzioni principali sono in inglese; i commenti restano in italiano.

## Come lavorare con Riccardo
- Non dire sempre sì: se un'idea o una scelta sulla mod non convince (rischi, lavoro enorme, cose che si rompono), dirlo chiaro e fermarsi a ragionare insieme prima di iniziare.
- Le cose grosse (generazione del mondo, sistemi nuovi) si pianificano bene prima, come per l'argilla: piano completo, poi si decide cosa inserire.
