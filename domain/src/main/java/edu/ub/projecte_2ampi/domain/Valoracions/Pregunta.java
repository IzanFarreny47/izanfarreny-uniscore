package edu.ub.projecte_2ampi.domain.Valoracions;

import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;

public class Pregunta {
    /* Atributs */
    private String id;
    private String text;
    private TipusValoracio tipusValoracio;
    private String nomValoracio;

    /* Constructor */
    public Pregunta(String id, String text, TipusValoracio tipusValoracio, String nomValoracio) {
        this.id = id;
        this.text = text;
        this.tipusValoracio = tipusValoracio;
        this.nomValoracio = nomValoracio;
    }

    /* Constructor buit */
    public Pregunta() {}

    /* Getters i Setters */
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getText() {
        return text;
    }
    public void setText(String text) {
        this.text = text;
    }
    public TipusValoracio getTipusValoracio() {
        return tipusValoracio;
    }
    public void setTipusValoracio(TipusValoracio tipusValoracio) {
        this.tipusValoracio = tipusValoracio;
    }
    public String getNomValoracio() {
        return nomValoracio;
    }
    public void setNomValoracio(String nomValoracio) {
        this.nomValoracio = nomValoracio;
    }


}
