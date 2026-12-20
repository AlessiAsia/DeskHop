package it.uniroma2.ispw.deskhop.model;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.UUID;
import java.util.Set;
import java.util.Map;

public class Struttura {

    private final String idStruttura;
    private String nome;
    private String numTelefono;
    private String email;
    private String indirizzo;
    private int capienza;
    private boolean prenotazioneAttiva;
    private Set<Servizio> servizi;
    private Map<DayOfWeek, FasciaOraria> orariApertura;


    // costruttore per l'istanziazione di una nuova struttura dalla view al DAO
    public Struttura(String nome, String numTelefono, String email, String indirizzo, int capienza, Set<Servizio> servizi, Map<DayOfWeek, FasciaOraria> orariApertura){

        this.idStruttura= UUID.randomUUID().toString().substring(0,8).toUpperCase();

        this.nome=nome;
        this.numTelefono=numTelefono;
        this.email=email;
        this.indirizzo=indirizzo;
        this.capienza=capienza;

        this.prenotazioneAttiva=true; // di default il servizio di prenotazione è attivo, il proprietario può sempre cambiarlo

        if (servizi==null || servizi.isEmpty()){
            this.servizi=EnumSet.noneOf(Servizio.class);
        } else {
            this.servizi=EnumSet.copyOf(servizi);
        }

        if (orariApertura==null || orariApertura.isEmpty()){
            this.orariApertura=new EnumMap<>(DayOfWeek.class);
        } else {
            this.orariApertura= new EnumMap<>(orariApertura);
        }
    }

    // costruttore al momento del recupero di un'istanza di Struttura dal DAO alla view
    public Struttura(String idStruttura, String nome, String numTelefono, String email, String indirizzo, int capienza, boolean prenotazioneAttiva, Set<Servizio> servizi, Map<DayOfWeek, FasciaOraria> orariApertura){
        this.idStruttura=idStruttura;
        this.nome=nome;
        this.numTelefono=numTelefono;
        this.email=email;
        this.indirizzo=indirizzo;
        this.capienza=capienza;
        this.prenotazioneAttiva=prenotazioneAttiva;

        if(servizi == null || servizi.isEmpty()){
            this.servizi=EnumSet.noneOf(Servizio.class);
        } else {
            this.servizi=EnumSet.copyOf(servizi);
        }

        if (orariApertura == null || orariApertura.isEmpty()){
            this.orariApertura=new EnumMap<>(DayOfWeek.class);
        } else {
            this.orariApertura=new EnumMap<>(orariApertura);
        }
    }

    public void aggiungiServizio(Servizio servizio){
        this.servizi.add(servizio);
    }

    public void rimuoviServizio(Servizio servizio){
        if (this.servizi.contains(servizio)){
            this.servizi.remove(servizio);
        } else {
            throw new IllegalArgumentException("Non si può rimuovere il servizio perchè non è presente tra quelli offerti");
        }
    }

    public boolean offreServizio(Servizio servizio){
        return this.servizi.contains(servizio);
    }

    public boolean offreTuttiServizi(Set<Servizio> servizi){
        if (servizi == null || servizi.isEmpty()){
            return true;
        }
        return this.servizi.containsAll(servizi);
    }

    public void impostaOrario(DayOfWeek giorno, FasciaOraria orario){
        if (giorno == null || orario== null){
            throw new IllegalArgumentException("Gli orari e il giorno di apertura non sono definiti correttamente");
        }
        this.orariApertura.put(giorno, orario);
    }

    public void impostaChiusura(DayOfWeek giorno){
        if (!this.orariApertura.containsKey(giorno)){
            throw new IllegalArgumentException("Il giorno riportato è già un giorno di chiusura");
        }
        this.orariApertura.remove(giorno);
    }

    public boolean apertaIlGiorno(DayOfWeek giorno){
        return this.orariApertura.containsKey(giorno);
    }

    public boolean isOpen(DayOfWeek giorno, LocalTime orario){
        if (giorno == null || orario == null){
            return false;
        }
        FasciaOraria fasciaOraria = this.orariApertura.get(giorno);
        return fasciaOraria!=null && fasciaOraria.orarioCompreso(orario);
    }

    public List<LocalDate> recuperaDateDisponibili(LocalDate dataOdierna, int finestraPrenotazione, Map<LocalDate, Integer> postiPrenotatiInData){
        List<LocalDate> dateDisponibili = new ArrayList<>();

        for (int i = 0; i < finestraPrenotazione; i++){
            LocalDate data = dataOdierna.plusDays(i);
            int postiLiberi;
            if (postiPrenotatiInData == null){
                postiLiberi=this.capienza;
            } else {
                postiLiberi = this.capienza - postiPrenotatiInData.getOrDefault(data, 0);
            }
            if (postiLiberi > 0 && apertaIlGiorno(data.getDayOfWeek())){
                dateDisponibili.add(data);
            }
        }
        return dateDisponibili;
    }

    public boolean verificaCapienza(int numPartecipanti){
        return numPartecipanti>0 && numPartecipanti<=this.capienza;
    }

    public boolean haPostiDisponibili(int postiOccupati, int postiRichiesti){
        return postiRichiesti>0 && (postiOccupati+postiRichiesti)<=this.capienza;
    }

    public void setNome(String nome){
        this.nome=nome;
    }
    public void setNumTelefono(String numTelefono){
        this.numTelefono=numTelefono;
    }
    public void setEmail(String email){
        this.email=email;
    }
    public void setIndirizzo(String indirizzo){
        this.indirizzo=indirizzo;
    }
    public void setCapienza(int capienza){
        this.capienza=capienza;
    }
    public void setPrenotazioneAttiva(boolean prenotazioneAttiva){
        this.prenotazioneAttiva=prenotazioneAttiva;
    }

    public void setServizi(Set<Servizio> servizi){
        if (servizi == null || servizi.isEmpty()){
            this.servizi = EnumSet.noneOf(Servizio.class);
        } else {
            this.servizi=EnumSet.copyOf(servizi);
        }
    }

    public void setOrariApertura(Map<DayOfWeek, FasciaOraria> orariApertura){
        if (orariApertura==null || orariApertura.isEmpty()){
            this.orariApertura= new EnumMap<>(DayOfWeek.class);
        } else {
            this.orariApertura= new EnumMap<>(orariApertura);
        }
    }

    public String getIdStruttura(){
        return this.idStruttura;
    }
    public String getNome(){
        return this.nome;
    }
    public String getNumTelefono(){
        return this.numTelefono;
    }
    public String getEmail(){
        return this.email;
    }
    public String getIndirizzo(){
        return this.indirizzo;
    }
    public int getCapienza(){
        return this.capienza;
    }
    public boolean verificaPrenotazioneAttiva(){
        return this.prenotazioneAttiva;
    }

    public Set<Servizio> getServizi(){
        if (servizi == null || servizi.isEmpty()){
            return EnumSet.noneOf(Servizio.class);
        } else {
            return EnumSet.copyOf(servizi);
        }
    }

    public Map<DayOfWeek, FasciaOraria> getOrariApertura(){
        if (orariApertura == null || orariApertura.isEmpty()){
            return new EnumMap<>(DayOfWeek.class);
        } else {
            return new EnumMap<>(orariApertura);
        }
    }
}
