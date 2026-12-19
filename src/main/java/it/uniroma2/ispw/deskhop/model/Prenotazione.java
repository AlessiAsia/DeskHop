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

    public Prenotazione(LocalDate data, LocalTime orario, Integer numPartecipanti, String numTelefono){
        this.data=data;
        this.orario=orario;
        this.numPartecipanti=numPartecipanti;
        this.numTelefono=numTelefono;
        this.codiceUnivoco= UUID.randomUUID().toString().substring(0,8).toUpperCase();
        this.stato=StatoPrenotazione.ATTIVA;
        this.finestraCancellazione=3;
    }

    public Prenotazione(LocalDate data, LocalTime orario, Integer numPartecipanti, String numTelefono, String codiceUnivoco, StatoPrenotazione stato, long finestraCancellazione){
        this.data=data;
        this.orario=orario;
        this.numPartecipanti=numPartecipanti;
        this.numTelefono=numTelefono;
        this.codiceUnivoco=codiceUnivoco;
        this.stato=stato;
        this.finestraCancellazione=finestraCancellazione;
    }

    public boolean isCancellabile(LocalDateTime now){
        if (stato != StatoPrenotazione.ATTIVA) {
            return false;
        }
        ZoneId zona = ZoneId.systemDefault();
        ZonedDateTime inizio = LocalDateTime.of(data, orario).atZone(zona);
        ZonedDateTime nowZona = now.atZone(zona);
        long oreMancanti = Duration.between(nowZona, inizio).toHours();
        return oreMancanti >= finestraCancellazione;
    }

    public void cancella(LocalDateTime now){
        if (!isCancellabile(now)){
            throw new IllegalStateException("Impossibile cancellare la prenotazione nello stato attuale in cui essa si trova");
        }
        this.stato=StatoPrenotazione.CANCELLATA;
    }

    public void valida(){
        if (stato != StatoPrenotazione.ATTIVA){
             throw new IllegalStateException("Impossibile validare la prenotazione nello stato attuale in cui essa si trova");
        }
        this.stato=StatoPrenotazione.VALIDATA;
    }

    public boolean segnalaScadenza(LocalDateTime now){
        if (stato != StatoPrenotazione.ATTIVA){
            return false;
        }
        LocalDateTime scadenza = LocalDateTime.of(data, orario).plusMinutes(30);
        if (now.isAfter(scadenza)){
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
    public String getCodiceUnivoco(){
        return codiceUnivoco;
    }
    public StatoPrenotazione getStatoPrenotazione(){
        return stato;
    }
    public long getFinestraCancellazione(){
        return finestraCancellazione;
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
    public void setFinestraCancellazione(long finestraCancellazione){
        this.finestraCancellazione=finestraCancellazione;
    }
}
