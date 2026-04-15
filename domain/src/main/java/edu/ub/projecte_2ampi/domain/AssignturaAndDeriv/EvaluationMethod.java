package edu.ub.projecte_2ampi.domain.AssignturaAndDeriv;

// Classe pels examens, projectes, ...
public class EvaluationMethod {
    private String id;
    private String nom;

    // Constructor
    public EvaluationMethod(String id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    // Getters i Setters
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getNom() {
        return nom;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }
}
