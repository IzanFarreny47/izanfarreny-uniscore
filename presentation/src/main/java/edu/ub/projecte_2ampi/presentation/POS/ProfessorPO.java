package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

/**
 * Classe que representa un Professor en la capa de Presentació.
 * Extén de UsuariPO.
 */
public class ProfessorPO extends UsuariPO implements Parcelable {
    private String departament;

    // Constructor complet
    public ProfessorPO(String id, String nom, String cognom, String email, String password,
                       String data_naixement, String status, ArrayList<String> assignaturesIds,
                       String url_foto, String departament) {
        super(id, nom, cognom, email, password, data_naixement, status, assignaturesIds, url_foto);
        this.departament = departament;
    }

    // Constructor buit
    public ProfessorPO() {
        super();
    }

    // Constructor des de Parcel
    protected ProfessorPO(Parcel in) {
        super(in); // llegim camps de UsuariPO
        this.departament = in.readString(); // llegim camp propi
    }

    // Parcelable CREATOR
    public static final Creator<ProfessorPO> CREATOR = new Creator<ProfessorPO>() {
        @Override
        public ProfessorPO createFromParcel(Parcel in) {
            return new ProfessorPO(in);
        }

        @Override
        public ProfessorPO[] newArray(int size) {
            return new ProfessorPO[size];
        }
    };

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags); // escrivim camps de UsuariPO
        dest.writeString(this.departament); // escrivim camp propi
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Getter i setter
    public String getDepartament() {
        return departament;
    }

    public void setDepartament(String departament) {
        this.departament = departament;
    }
}
