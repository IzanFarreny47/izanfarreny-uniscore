package edu.ub.projecte_2ampi.domain.Relations;

public class RelacioProfessorAssignatura {
    private String id;
    private String idProfessor;
    private String idAssignatura;
    private String rol;

    public RelacioProfessorAssignatura(String idProfessor, String idAssignatura, String rol){
        this.id = idProfessor + "_" + idAssignatura;
        this.idProfessor = idProfessor;
        this.idAssignatura = idAssignatura;
        this.rol = rol;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdProfessor() {
        return idProfessor;
    }

    public void setIdProfessor(String idProfessor) {
        this.idProfessor = idProfessor;
    }

    public String getIdAssignatura() {
        return idAssignatura;
    }

    public void setIdAssignatura(String idAssignatura) {
        this.idAssignatura = idAssignatura;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
