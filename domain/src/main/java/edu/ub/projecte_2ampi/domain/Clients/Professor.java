package edu.ub.projecte_2ampi.domain.Clients;

import java.util.ArrayList;

public class Professor extends Usuari{
    /* Atributs */
    private String departament;
    public Professor(String id, String nom, String cognom, String email, String password,
                     String data_naixement, String status, ArrayList<String> assignaturesIds,
                     String url_foto, String departament) {
        super(id, nom, cognom, email, password, data_naixement, status, assignaturesIds, url_foto);
        this.departament = departament;
    }

    public Professor(){};

    /* Getters i Setters */
    public String getDepartament() {
        return departament;
    }
    public void setDepartament(String departament) {
        this.departament = departament;
    }
}
