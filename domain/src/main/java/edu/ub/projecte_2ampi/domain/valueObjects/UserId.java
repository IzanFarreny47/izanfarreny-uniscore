package edu.ub.projecte_2ampi.domain.valueObjects;

import java.io.Serializable;
import java.util.Objects;
public class UserId implements Serializable {
    private String id;

    public UserId(String id) {this.id = id;}

    @SuppressWarnings("unused")
    public UserId() {}

    public String getId() {return id;}

    @Override
    public boolean equals(Object obj){
        if (this == obj){
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        UserId userId = (UserId) obj;
        return Objects.equals(id, userId.id);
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
