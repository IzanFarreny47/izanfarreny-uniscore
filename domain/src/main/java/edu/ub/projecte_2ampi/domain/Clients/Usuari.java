package edu.ub.projecte_2ampi.domain.Clients;

import java.util.ArrayList;
public class Usuari{
    private String id;
    private String status;
    private String nom;
    private String cognoms;
    private String email;
    private String password;
    private String data_naixement;
    private String url_foto;
    private ArrayList<String> assignaturesIds;

    public Usuari() {}

    public Usuari(String id, String nom, String cognom, String email, String password,
                  String data_naixement, String status, ArrayList<String> assignaturesIds,
                  String url_foto) {
        this.id = id;
        this.nom = nom;
        this.cognoms = cognom;
        this.email = email;
        this.password = password;
        this.data_naixement = data_naixement;
        this.status = status;
        this.assignaturesIds = assignaturesIds != null ? assignaturesIds : new ArrayList<>();
        this.url_foto = url_foto;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public ArrayList<String> getAssignatures() {
        return assignaturesIds;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getCognoms() {
        return cognoms;
    }

    public String getData_naixement(){
        return data_naixement;
    }

    public String getUrl_foto(){
        return url_foto;
    }

    public String getStatus(){
        return status;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setAssignatures(ArrayList<String> assignaturesIds) {
        this.assignaturesIds = assignaturesIds;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setCognoms(String cognoms) {
        this.cognoms = cognoms;
    }

    public void setData_naixement(String data_naixement){
        this.data_naixement = data_naixement;
    }

    public void setUrlFoto(String url_foto){
        this.url_foto = url_foto;
    }

    public void setStatus(String status){
        this.status = status;
    }

    public String getUrlFoto() {return url_foto;}

}