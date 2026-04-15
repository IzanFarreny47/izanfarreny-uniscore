package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

/**
 * Classe que representa un Alumne en la capa de Presentació.
 * Exten de UsuariPO.
 */
public class AlumnePO extends UsuariPO implements Parcelable {
    private int curs; // Atribut temporal per diferenciar amb usuari

    // Constructor complet
    public AlumnePO(String id, String nom, String cognom, String email, String password,
                    String data_naixement, String status, ArrayList<String> assignaturesIds,
                    String url_foto, int curs) {
        super(id, nom, cognom, email, password, data_naixement, status, assignaturesIds, url_foto);
        this.curs = curs;
    }

    // Constructor buit
    public AlumnePO() {
        super();
    }

    // Constructor des de Parcel
    protected AlumnePO(Parcel in) {
        super(in); // Llegim camps de UsuariPO
        this.curs = in.readInt(); // Llegim camp propi
    }

    // CREATOR
    public static final Creator<AlumnePO> CREATOR = new Creator<AlumnePO>() {
        @Override
        public AlumnePO createFromParcel(Parcel in) {
            return new AlumnePO(in);
        }

        @Override
        public AlumnePO[] newArray(int size) {
            return new AlumnePO[size];
        }
    };

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags); // Escriu camps de UsuariPO
        dest.writeInt(this.curs); // Escriu camp propi
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Getter i Setter
    public int getCurs() {
        return curs;
    }

    public void setCurs(int curs) {
        this.curs = curs;
    }
}
