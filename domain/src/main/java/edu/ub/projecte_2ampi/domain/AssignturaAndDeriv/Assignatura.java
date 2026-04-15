package edu.ub.projecte_2ampi.domain.AssignturaAndDeriv;

public class Assignatura{

    private String nom;
    private int credits;
    private String id;

    public Assignatura(String nom, int credits, String id) {
        this.nom = nom;
        this.credits = credits;
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getId() {return id;}

    public void setId(String id) {this.id = id;}
}