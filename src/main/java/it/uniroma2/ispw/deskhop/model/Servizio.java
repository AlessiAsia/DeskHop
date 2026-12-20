package it.uniroma2.ispw.deskhop.model;

public enum Servizio {
    PARCHEGGIO("Parcheggio riservato ai clienti"),
    WIFI("Wi-Fi gratuito"),
    ARIA_CONDIZIONATA("Aria condizionata"),
    MEZZI_PUBBLICI("Fermata metro o autobus entro 500 m"),
    PRESE_ELETTRICHE("Prese elettriche"),
    CIBO_E_BEVANDE("Vendita di cibo e bevande");

    private final String descrizione;

    Servizio(String descrizione){
        this.descrizione=descrizione;
    }

    public String getDescrizione() {
        return this.descrizione;
    }
}
