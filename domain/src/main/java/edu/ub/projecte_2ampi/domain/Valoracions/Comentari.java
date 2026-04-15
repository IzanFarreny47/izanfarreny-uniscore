package edu.ub.projecte_2ampi.domain.Valoracions;

public class Comentari {

    private String id;
    private String id_professor;
    private String id_assignatura;

    private String id_alumne;
    private String comentari_text;

    public Comentari() {}
    public Comentari(String id_professor, String id_assignatura, String id_alumne, String comentari_text){
        this.id_professor = id_professor;
        this.id_assignatura = id_assignatura;
        this.id_alumne = id_alumne;
        this.comentari_text = comentari_text;
        this.id = id_professor + "_" + id_assignatura + "_" + id_alumne;
    }

    public String getId() {
        return id;
    }

    public String getId_professor() {
        return id_professor;
    }

    public String getId_assignatura() {
        return id_assignatura;
    }

    public String getId_alumne() {
        return id_alumne;
    }

    public String getComentari() {
        return comentari_text;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setId_professor(String id_professor) {
        this.id_professor = id_professor;
    }

    public void setId_assignatura(String id_assignatura) {
        this.id_assignatura = id_assignatura;
    }

    public void setId_alumne(String id_alumne) {
        this.id_alumne = id_alumne;
    }

    public void setComentari(String comentari_text) {
        this.comentari_text = comentari_text;
    }
}
