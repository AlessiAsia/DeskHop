package it.uniroma2.ispw.deskhop.model;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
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

        if (!isDefined(nome) || !isDefined(numTelefono) || !isDefined(email) || !isDefined(indirizzo)) {
            throw new IllegalArgumentException("Uno o più parametri passati non sono validi");
        }
        if (capienza <= 0){
            throw new IllegalArgumentException("Il valore fornito per la capienza non è valido");
        }

        this.nome=nome;
        this.numTelefono=numTelefono;
        this.email=email;
        this.indirizzo=indirizzo;
        this.capienza=capienza;

        this.prenotazioneAttiva=true; // di default il servizio di prenotazione è attivo, il proprietario può sempre cambiarlo

        this.orariApertura=copiaOrariObbligatori(orariApertura);
        this.servizi=copiaServiziOpzionali(servizi);

        this.idStruttura= UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }

    // costruttore al momento del recupero di un'istanza di Struttura dal DAO alla view
    public Struttura(String idStruttura, String nome, String numTelefono, String email, String indirizzo, int capienza, boolean prenotazioneAttiva, Set<Servizio> servizi, Map<DayOfWeek, FasciaOraria> orariApertura){

        if (!isDefined(idStruttura) || !isDefined(nome) || !isDefined(numTelefono) || !isDefined(email) || !isDefined(indirizzo)){
            throw new IllegalArgumentException("Uno o più parametri passati non sono validi");
        }
        if (capienza<=0){
            throw new IllegalArgumentException("Il valore fornito per la capienza non è valido");
        }

        this.idStruttura=idStruttura;
        this.nome=nome;
        this.numTelefono=numTelefono;
        this.email=email;
        this.indirizzo=indirizzo;
        this.capienza=capienza;
        this.prenotazioneAttiva=prenotazioneAttiva;
        this.servizi=copiaServiziOpzionali(servizi);
        this.orariApertura=copiaOrariObbligatori(orariApertura);
    }

    // funzione che ritorna true se il valore passato come parametro non è nullo o vuoto
    private boolean isDefined(String valore){
        return valore!=null && !valore.isBlank();
    }

    private static Map<DayOfWeek, FasciaOraria> copiaOrariObbligatori(Map<DayOfWeek, FasciaOraria> orari){
        if (orari==null || orari.isEmpty()){
            throw new IllegalArgumentException("È obbligatorio indicare almeno un giorno e una fascia oraria di apertura");
        }
        Map<DayOfWeek,FasciaOraria> copia = new EnumMap<>(DayOfWeek.class);
        for (Map.Entry<DayOfWeek, FasciaOraria> entry : orari.entrySet()){
            if (entry.getKey()==null || entry.getValue()==null){
                throw new IllegalArgumentException("Giorni e fasce orarie non sono definiti correttamente");
            }
            copia.put(entry.getKey(), entry.getValue());
        }
        return copia;
    }

    private static Set<Servizio> copiaServiziOpzionali (Set<Servizio> servizi){

        Set<Servizio> copia = EnumSet.noneOf(Servizio.class);
        if (servizi!=null){
            for (Servizio servizio : servizi){
                if (servizio == null){
                    throw new IllegalArgumentException("I servizi offerti non possono essere nulli");
                }
                copia.add(servizio);
            }
        }
        return copia;
    }

    public void aggiungiServizio(Servizio servizio){
        if (servizio==null){
            throw new IllegalArgumentException("Il servizio atteso come parametro non è definito");
        }
        this.servizi.add(servizio);
    }

    public void rimuoviServizio(Servizio servizio){
        if (this.servizi.contains(servizio)){
            this.servizi.remove(servizio);
        } else {
            throw new IllegalArgumentException("Non si può rimuovere il servizio perché non è presente tra quelli offerti");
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
        if (giorno==null){
            throw new IllegalArgumentException("Il giorno atteso come parametro non è definito");
        }
        if (!this.orariApertura.containsKey(giorno)){
            throw new IllegalArgumentException("Il giorno riportato è già un giorno di chiusura");
        }
        if (this.orariApertura.size()==1){
            throw new IllegalStateException("La struttura deve essere aperta almeno un giorno");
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
        if (dataOdierna==null || finestraPrenotazione<=0){
            throw new IllegalArgumentException("Parametri non validi");
        }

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
        return postiRichiesti>0 && postiOccupati>=0 && (postiOccupati+postiRichiesti)<=this.capienza;
    }

    public void setNome(String nome){
        if (!isDefined(nome)){
            throw new IllegalArgumentException("Il nome atteso come parametro non è definito correttamente");
        }
        this.nome=nome;
    }

    public void setNumTelefono(String numTelefono){
        if (!isDefined(numTelefono)){
            throw new IllegalArgumentException("Il numero di telefono atteso come parametro non è definito correttamente");
        }
        this.numTelefono=numTelefono;
    }

    public void setEmail(String email){
        if (!isDefined(email)){
            throw new IllegalArgumentException("La mail attesa come parametro non è definita correttamente");
        }
        this.email=email;
    }

    public void setIndirizzo(String indirizzo){
        if (!isDefined(indirizzo)){
            throw new IllegalArgumentException("L'indirizzo atteso come parametro non è definito correttamente");
        }
        this.indirizzo=indirizzo;
    }

    public void setCapienza(int capienza){
        if (capienza <= 0){
            throw new IllegalArgumentException("La capienza della struttura deve essere di almeno un posto");
        }
        this.capienza=capienza;
    }

    public void setPrenotazioneAttiva(boolean prenotazioneAttiva){
        this.prenotazioneAttiva=prenotazioneAttiva;
    }

    public void setServizi(Set<Servizio> servizi){
        this.servizi=copiaServiziOpzionali(servizi);
    }

    public void setOrariApertura(Map<DayOfWeek, FasciaOraria> orariApertura){
        this.orariApertura=copiaOrariObbligatori(orariApertura);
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
