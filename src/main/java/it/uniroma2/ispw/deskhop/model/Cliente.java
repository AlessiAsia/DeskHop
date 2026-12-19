package it.uniroma2.ispw.deskhop.model;

public class Cliente {

    private String username;
    private String password;
    private String email;

    //overloading costruttori per distinguere il cliente autenticato da quello non autenticato
    public Cliente(){
        this.username=null;
        this.password=null;
        this.email=null;
    }

    public Cliente(String username, String password, String email){
        this.username = username;
        this.password=password;
        this.email=email;
    }

    public Boolean defined(String valore){
        return valore!=null && !valore.isBlank();
    }
    public Boolean verificaAutentcazioneCliente(){
        return defined(username) && defined(password) && defined(email);
    }

    public String getUsername(){
        return username;
    }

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

    public void setEmail(String email){
        this.email=email;
    }
}
