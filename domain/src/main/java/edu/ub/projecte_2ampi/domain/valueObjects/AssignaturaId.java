package edu.ub.projecte_2ampi.domain.valueObjects;

import java.io.Serializable;
import java.util.Objects;
public class AssignaturaId implements Serializable{
    private String id;

    public AssignaturaId(String id) {this.id = id;}

    @SuppressWarnings("unused")
    public AssignaturaId() {}

    public String getId() {return id;}

    @Override
    public boolean equals(Object obj){
        if (this == obj){
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        AssignaturaId assignaturaId = (AssignaturaId) obj;
        return Objects.equals(id, assignaturaId.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id); // Use Objects.hash to generate hash code based on id
    }

    @Override
    public String toString() {
        return id;
    }
}
