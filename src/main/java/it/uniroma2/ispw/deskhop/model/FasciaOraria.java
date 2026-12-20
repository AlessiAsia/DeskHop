package it.uniroma2.ispw.deskhop.model;
import java.time.LocalTime;

public class FasciaOraria{

    private LocalTime apertura;
    private LocalTime chiusura;

    public FasciaOraria(LocalTime apertura, LocalTime chiusura){
        if (apertura==null || chiusura==null){
            throw new IllegalArgumentException("Gli orari di apertura e chiusura non sono definiti correttamente");
        }
        if (apertura.isAfter(chiusura)){
            throw new IllegalArgumentException("L'orario di apertura non può essere successivo all'orario di chiusura");
        }
        if(apertura.equals(chiusura)){
            throw new IllegalArgumentException("Gli orari di apertura e chiusura non possono coincidere");
        }

        this.apertura=apertura;
        this.chiusura=chiusura;
    }

    public LocalTime getApertura(){
        return this.apertura;
    }

    public LocalTime getChiusura(){
        return  this.chiusura;
    }

    public void setApertura(LocalTime apertura){
        if (apertura==null){
            throw new IllegalArgumentException("L'orario di apertura non è definito correttamente");
        }
        if (apertura.isAfter(this.chiusura)){
            throw new IllegalArgumentException("L'orario di apertura non può essere successivo all'orario di chiusura");
        }
        this.apertura=apertura;
    }

    public void setChiusura(LocalTime chiusura){
        if (chiusura==null){
            throw new IllegalArgumentException("L'orario di chiusura non è definito correttamente");
        }
        if (this.apertura.isAfter(chiusura)){
            throw new IllegalArgumentException("L'orario di apertura non può essere successivo all'orario di chiusura");
        }
        this.chiusura=chiusura;
    }

    public boolean orarioCompreso(LocalTime ora){
        return ora!=null && !ora.isBefore(this.apertura) && !ora.isAfter(this.chiusura);
    }

}