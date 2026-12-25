package it.riccos.mod;

/** Le ColorCollection di Minecraft (una cosa per colore) imparano anche i colori della mod: vedi ColorCollectionMixin. */
public interface ColoriExtra {
	/** Mette il valore per il colore con questo ordinale (16 e oltre). */
	void riccos$metti(int ordinale, Object valore);

	/** Il valore per il colore con questo ordinale, null se non c'è. */
	Object riccos$extra(int ordinale);
}
