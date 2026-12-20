package it.uniroma2.ispw.deskhop.model;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Prenotazione {

    private LocalDate data;
    private LocalTime orario;
    private Integer numPartecipanti;
    private String numTelefono;
    private final String codiceUnivoco;
    private StatoPrenotazione stato;
    private long finestraCancellazione;
    private int finestraTolleranzaRitardo;

    // costruttore usato per istanziare una nuova prenotazione, dalla view al DAO
    public Prenotazione(LocalDate data, LocalTime orario, Integer numPartecipanti, String numTelefono){
        this.data=data;
        this.orario=orario;
        this.numPartecipanti=numPartecipanti;
        this.numTelefono=numTelefono;
        this.codiceUnivoco= UUID.randomUUID().toString().substring(0,8).toUpperCase();
        this.stato=StatoPrenotazione.ATTIVA;
        this.finestraCancellazione=3;
        this.finestraTolleranzaRitardo=30;
    }

    // costruttore usato per recuperare un istanza di prenotazione dal DAO alla view
    public Prenotazione(LocalDate data, LocalTime orario, Integer numPartecipanti, String numTelefono, String codiceUnivoco, StatoPrenotazione stato, long finestraCancellazione, int finestraTolleranzaRitardo){
        this.data=data;
        this.orario=orario;
        this.numPartecipanti=numPartecipanti;
        this.numTelefono=numTelefono;
        this.codiceUnivoco=codiceUnivoco;
        this.stato=stato;
        this.finestraCancellazione=finestraCancellazione;
        this.finestraTolleranzaRitardo=finestraTolleranzaRitardo;
    }

    // funzione booleana che restituisce true se la prenotazione è cancellabile
    public boolean isCancellabile(LocalDateTime now){ // non uso LocalDateTime.now() dentro la funzione per evitare dipendenza dal clock di sistema nel testing
        if (stato != StatoPrenotazione.ATTIVA) {
            return false;
        }
        ZoneId zona = ZoneId.systemDefault();
        ZonedDateTime inizio = LocalDateTime.of(data, orario).atZone(zona);
        ZonedDateTime nowZona = now.atZone(zona);
        long oreMancanti = Duration.between(nowZona, inizio).toHours();
        return oreMancanti >= finestraCancellazione;
    }

    // funzione che cambia lo stato della prenotazione da ATTIVA a CANCELLATA
    public void cancella(LocalDateTime now){
        if (!isCancellabile(now)){
            // si può cancellare una prenotazione solo se questa si trova nelo stato ATTIVA
            throw new IllegalStateException("Impossibile cancellare la prenotazione nello stato attuale in cui essa si trova");
        }
        this.stato=StatoPrenotazione.CANCELLATA;
    }

    // funzione che cambia lo stato della prenotazione da ATTIVA a VALIDATA
    public void valida(){
        if (stato != StatoPrenotazione.ATTIVA){
            // si può validare una prenotazione solo se questa si trova nelo stato ATTIVA
             throw new IllegalStateException("Impossibile validare la prenotazione nello stato attuale in cui essa si trova");
        }
        this.stato=StatoPrenotazione.VALIDATA;
    }

    // funzione che controlla la scadenza della prenotazione ed eventualmente cambia lo stato da ATTIVA a SCADUTA
    public boolean scadenza(LocalDateTime now){
        if (stato != StatoPrenotazione.ATTIVA){
            // una prenotazione può scadere solo se parte dallo stato ATTIVA
            return false;
        }
        ZoneId zona = ZoneId.systemDefault();
        LocalDateTime orarioScadenza = LocalDateTime.of(data, orario).plusMinutes(finestraTolleranzaRitardo);
        ZonedDateTime orarioZonaScadenza = orarioScadenza.atZone(zona);
        ZonedDateTime nowZona = now.atZone(zona);
        if (nowZona.isAfter(orarioZonaScadenza)){
            this.stato=StatoPrenotazione.SCADUTA;
            return true;
        }
        return false;
    }

    public LocalDate getData(){
        return data;
    }
    public LocalTime getOrario(){
        return orario;
    }
    public Integer getNumPartecipanti(){
        return numPartecipanti;
    }
    public String getNumTelefono() {
        return numTelefono;
    }
    public String getCodiceUnivoco(){ return codiceUnivoco; }
    public StatoPrenotazione getStatoPrenotazione(){ return stato; }
    public long getFinestraCancellazione(){
        return finestraCancellazione;
    }
    public int getFinestraTolleranzaRitardo(){
        return finestraTolleranzaRitardo;
    }

    public void setData(LocalDate data){
        this.data=data;
    }
    public void setOrario(LocalTime orario){
        this.orario=orario;
    }
    public void setNumPartecipanti(Integer numPartecipanti){
        this.numPartecipanti=numPartecipanti;
    }
    public void setNumTelefono(String numTelefono){
        this.numTelefono=numTelefono;
    }
    public void setFinestraCancellazione(long finestraCancellazione){ this.finestraCancellazione=finestraCancellazione; }
    public void setFinestraTolleranzaRitardo(int finestraTolleranzaRitardo){ this.finestraTolleranzaRitardo=finestraTolleranzaRitardo; }

}
