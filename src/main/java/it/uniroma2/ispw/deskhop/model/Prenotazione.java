package it.uniroma2.ispw.deskhop.model;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Prenotazione {

    private LocalDate data;
    private LocalTime orario;
    private int numPartecipanti;
    private String numTelefono;
    private final String codiceUnivoco;
    private StatoPrenotazione stato;
    private final long finestraCancellazione;
    private final int finestraTolleranzaRitardo;

    private final Cliente cliente;
    private final Struttura struttura;

    // costruttore usato per istanziare una nuova prenotazione, dalla view al DAO
    public Prenotazione(LocalDate data, LocalTime orario, int numPartecipanti, String numTelefono, Cliente cliente, Struttura struttura){

        if (data==null || orario==null || numPartecipanti<=0 || numTelefono==null || numTelefono.isBlank() || cliente==null || struttura==null){
            throw new IllegalArgumentException("Uno o più parametri passati non sono validi");
        }

        this.data=data;
        this.orario=orario;
        this.numPartecipanti=numPartecipanti;
        this.numTelefono=numTelefono;
        this.codiceUnivoco= UUID.randomUUID().toString().substring(0,8).toUpperCase();
        this.stato=StatoPrenotazione.ATTIVA;
        this.finestraCancellazione=3;
        this.finestraTolleranzaRitardo=30;

        this.cliente=cliente;
        this.struttura=struttura;
    }

    // costruttore usato per recuperare un istanza di prenotazione dal DAO alla view
    public Prenotazione(LocalDate data, LocalTime orario, int numPartecipanti, String numTelefono, String codiceUnivoco, StatoPrenotazione stato, long finestraCancellazione, int finestraTolleranzaRitardo, Cliente cliente, Struttura struttura){

        if (stato==null || data==null || orario==null || numPartecipanti<=0 || numTelefono==null || numTelefono.isBlank() || cliente==null || struttura==null || codiceUnivoco==null || codiceUnivoco.isBlank() ||finestraCancellazione<0 || finestraTolleranzaRitardo<0){
            throw new IllegalArgumentException("Uno o più parametri passati non sono validi");
        }

        this.data=data;
        this.orario=orario;
        this.numPartecipanti=numPartecipanti;
        this.numTelefono=numTelefono;
        this.codiceUnivoco=codiceUnivoco;
        this.stato=stato;
        this.finestraCancellazione=finestraCancellazione;
        this.finestraTolleranzaRitardo=finestraTolleranzaRitardo;

        this.cliente=cliente;
        this.struttura=struttura;
    }

    // funzione booleana che restituisce true se la prenotazione è cancellabile
    public boolean isCancellabile(LocalDateTime now){ // non uso LocalDateTime.now() dentro la funzione per evitare dipendenza dal clock di sistema nel testing
        if (now == null){
            throw new IllegalArgumentException("L'orario fornito non è accettabile");
        }
        if (stato != StatoPrenotazione.ATTIVA) {
            return false;
        }
        ZoneId zona = ZoneId.systemDefault();
        ZonedDateTime inizio = LocalDateTime.of(data, orario).atZone(zona);
        ZonedDateTime nowZona = now.atZone(zona);
        return !nowZona.isAfter(inizio.minusHours(finestraCancellazione));
    }

    // funzione che cambia lo stato della prenotazione da ATTIVA a CANCELLATA
    public void cancella(LocalDateTime now){
        if (!isCancellabile(now)){
            throw new IllegalStateException("Impossibile cancellare la prenotazione");
        }
        this.stato=StatoPrenotazione.CANCELLATA;
    }

    // funzione che cambia lo stato della prenotazione da ATTIVA a VALIDATA
    public void valida(){
        if (stato != StatoPrenotazione.ATTIVA){
            // si può validare una prenotazione solo se questa si trova nello stato ATTIVA
             throw new IllegalStateException("Impossibile validare la prenotazione nello stato attuale in cui essa si trova");
        }
        this.stato=StatoPrenotazione.VALIDATA;
    }

    // funzione che controlla la scadenza della prenotazione ed eventualmente cambia lo stato da ATTIVA a SCADUTA
    public boolean scadenza(LocalDateTime now){
        if (now == null){
            throw new IllegalArgumentException("L'orario fornito non è accettabile");
        }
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

    public int getNumPartecipanti(){
        return numPartecipanti;
    }

    public String getNumTelefono() {
        return numTelefono;
    }

    public String getCodiceUnivoco(){
        return codiceUnivoco;
    }

    public StatoPrenotazione getStato(){
        return stato;
    }

    public long getFinestraCancellazione(){
        return finestraCancellazione;
    }

    public int getFinestraTolleranzaRitardo(){
        return finestraTolleranzaRitardo;
    }

    public void setData(LocalDate data){
        if (data == null){
            throw new IllegalArgumentException("La data fornita non è valida");
        }
        this.data=data;
    }

    public void setOrario(LocalTime orario){
        if (orario==null){
            throw new IllegalArgumentException("L'orario fornito non è valido");
        }
        this.orario=orario;
    }

    public void setNumPartecipanti(int numPartecipanti){
        if (numPartecipanti<=0){
            throw new IllegalArgumentException("il numero di partecipanti fornito non è valido");
        }
        this.numPartecipanti=numPartecipanti;
    }

    public void setNumTelefono(String numTelefono){
        if (numTelefono==null || numTelefono.isBlank()){
            throw new IllegalArgumentException("Il numero di telefono fornito non è valido");
        }
        this.numTelefono=numTelefono;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Struttura getStruttura() {
        return struttura;
    }
}