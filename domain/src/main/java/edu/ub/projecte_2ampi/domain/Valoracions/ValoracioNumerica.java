package edu.ub.projecte_2ampi.domain.Valoracions;

import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;

public class ValoracioNumerica {
    /* Atributs */
    private String id_valoracio;
    private String id_pregunta;

    private String id_professor;
    private String id_assignatura;
    private String id_alumne;
    private TipusValoracio tipus; // EVALUATION_METHOD, CLASSE, ASSIGNATURA, PROFESSORAT
    private double valoracio;
    private int subtipus;

    public ValoracioNumerica() {}

    public ValoracioNumerica(String id_alumne, String id_pregunta, String id_professor,
                                     TipusValoracio tipus, double valoracio, String id_assignatura,
                             int subtipus){
        this.id_pregunta = id_pregunta;
        this.id_valoracio = id_pregunta + "_" + id_alumne + "_" + id_professor + "_" + id_assignatura;
        this.id_alumne = id_alumne;
        this.id_professor = id_professor;
        this.tipus = tipus;
        this.valoracio = valoracio;
        this.id_assignatura = id_assignatura;
        this.subtipus = subtipus;
    }


    public String getId() {
        return id_valoracio;
    }

    public String getId_alumne() {
        return id_alumne;
    }

    public TipusValoracio getTipus() {
        return tipus;
    }

    public double getValoracio() {
        return valoracio;
    }

    public void setId(String id) {
        this.id_valoracio = id;
    }

    public void setId_alumne(String id_alumne) {
        this.id_alumne = id_alumne;
    }

    public void setTipus(TipusValoracio tipus) {
        this.tipus = tipus;
    }

    public void setValoracio(double valoracio) {
        this.valoracio = valoracio;
    }
    public String getId_pregunta() {
        return id_pregunta;
    }
    public void setId_pregunta(String id_pregunta) {
        this.id_pregunta = id_pregunta;
    }

    public String getId_professor(){
        return id_professor;
    }

    public void setId_professor(String id_professor){
        this.id_professor = id_professor;
    }
    public String getId_assignatura(){
        return id_assignatura;
    }
    public void setId_assignatura(String id_assignatura){
        this.id_assignatura = id_assignatura;
    }
    public void setSubtipus(int subtipus){ this.subtipus = subtipus;}
    public int getSubtipus(){return this.subtipus;}
}
