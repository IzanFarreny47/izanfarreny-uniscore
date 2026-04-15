package edu.ub.projecte_2ampi.domain.Clients;

import java.util.ArrayList;

public class Alumne extends Usuari{
    /* Atributs */
    private int curs; // Atribut temporal per diferenciar de usuari

    public Alumne(String id, String nom, String cognom, String email, String password,
                  String data_naixement, String status, ArrayList<String> assignaturesIds,
                  String url_foto) {
        super(id, nom, cognom, email, password, data_naixement, status, assignaturesIds, url_foto);
    }

    public Alumne(){};

    public int getCurs(){
        return curs;
    }

    public void setCurs(int curs){
        this.curs = curs;
    }
}
