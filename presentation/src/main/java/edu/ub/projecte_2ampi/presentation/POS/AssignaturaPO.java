package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Classe que representa una assignatura en la capa de Presentació.
 */
public class AssignaturaPO implements Parcelable {
    /* Attributes */
    private String nom;
    private int credits;
    private String id;

    /* Constructors */
    public AssignaturaPO(String nom, int credits, String id) {
        this.nom = nom;
        this.credits = credits;
        this.id = id;
    }

    public AssignaturaPO() {
    }

    protected AssignaturaPO(Parcel in) {
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.nom);
        dest.writeInt(this.credits);
        dest.writeString(this.id);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<AssignaturaPO> CREATOR = new Creator<AssignaturaPO>() {
        @Override
        public AssignaturaPO createFromParcel(Parcel in) {
            return new AssignaturaPO(in);
        }

        @Override
        public AssignaturaPO[] newArray(int size) {
            return new AssignaturaPO[size];
        }
    };

    /* Getters and Setters */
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
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
}
