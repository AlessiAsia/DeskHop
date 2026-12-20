package it.uniroma2.ispw.deskhop.model;

public enum StatoPrenotazione {

    ATTIVA, //una nuova prenotazione nasce di default ATTIVA

    VALIDATA, //il proprietario della struttura ha il compito di validare la prenotazione al suo compimento

    CANCELLATA, //il cliente può cancellare la prenotazione fino a tre ore prima del suo inizio

    SCADUTA, //una prenotazione risulta SCADUTA se è passata mezz'ora dal suo inizio e non è stata validata
    // una prenotazione scaduta implica un no-show del cliente
}