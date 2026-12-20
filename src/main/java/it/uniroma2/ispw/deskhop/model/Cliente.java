package it.uniroma2.ispw.deskhop.model;

public class Cliente {

    private String username;
    private String password;
    private String email;

    //overloading costruttori per distinguere il cliente autenticato da quello non autenticato
    // costruttore per un cliente ospite (non autenticato)
    public Cliente(){
        this.username=null;
        this.password=null;
        this.email=null;
    }

    // costruttore per un cliente autenticato
    public Cliente(String username, String password, String email){
        this.username = username;
        this.password=password;
        this.email=email;
    }

    // funzione che ritorna true se il valore passato come parametro non è nullo o vuoto
    public Boolean isDefined(String valore){
        return valore!=null && !valore.isBlank();
    }

    // funzione che ritorna true se il cliente è autenticato
    public Boolean verificaAutentcazioneCliente(){
        return isDefined(username) && isDefined(password) && isDefined(email);
    }

    // funzione che ritorna true se le credenziali pasate come parametri sono quelle corrette
    public boolean verificaCredenziali(String username, String password){
        return this.username!=null && this.password!=null && this.username.equals(username) && this.password.equals(password);
    }

    public String getUsername(){ return username; }
    public String getPassword(){
        return password;
    }
    public String getEmail(){
        return email;
    }

    public void setUsername(String username){
        this.username=username;
    }
    public void setPassword(String password){
        this.password=password;
    }
    public void setEmail(String email){ this.email=email; }
}
