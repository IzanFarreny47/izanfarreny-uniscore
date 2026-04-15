package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

/**
 * Classe que representa un Usuari en la capa de Presentació.
 */
public class UsuariPO implements Parcelable {
    /* Attributes */
    private String id;
    private String status;
    private String nom;
    private String cognoms;
    private String email;
    private String password;
    private String data_naixement;
    private String url_foto;
    private ArrayList<String> assignaturesIds;

    /* Constructors */
    public UsuariPO(String id, String nom, String cognom, String email, String password,
                    String data_naixement, String status, ArrayList<String> assignaturesIds,
                    String url_foto) {
        this.id = id;
        this.nom = nom;
        this.cognoms = cognom;
        this.email = email;
        this.password = password;
        this.data_naixement = data_naixement;
        this.status = status;
        this.assignaturesIds = assignaturesIds != null ? assignaturesIds : new ArrayList<>();
        this.url_foto = url_foto == null ? "https://wiki.leagueoflegends.com/en-us/images/" +
                "Mordekaiser_OriginalSquare.png?358a3" : url_foto;
    }
    @SuppressWarnings("unused")
    public UsuariPO() {}

    protected UsuariPO(Parcel in) {
        this.id = in.readString();
        this.status = in.readString();
        this.nom = in.readString();
        this.cognoms = in.readString();
        this.email = in.readString();
        this.password = in.readString();
        this.data_naixement = in.readString();
        this.url_foto = in.readString();
        this.assignaturesIds = in.createStringArrayList();
    }

    public static final Creator<UsuariPO> CREATOR = new Creator<UsuariPO>() {
        @Override
        public UsuariPO createFromParcel(Parcel in) {
            return new UsuariPO(in);
        }

        @Override
        public UsuariPO[] newArray(int size) {
            return new UsuariPO[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(this.id);
        dest.writeString(this.status);
        dest.writeString(this.nom);
        dest.writeString(this.cognoms);
        dest.writeString(this.email);
        dest.writeString(this.password);
        dest.writeString(this.data_naixement);
        dest.writeString(this.url_foto);
        dest.writeStringList(this.assignaturesIds);
    }

    /* Getters and Setters */
    public String getId() {
        return id;
    }
    public String getNom() {
        return nom;
    }
    public String getCognoms() {
        return cognoms;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
    public String getData_naixement() {
        return data_naixement;
    }
    public String getStatus() {
        return status;
    }
    public String getUrl_foto() {
        return url_foto;
    }
    public ArrayList<String> getAssignaturesIds() {
        return assignaturesIds;
    }
    public void setId(String id) {
        this.id = id;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }
    public void setCognoms(String cognoms) {
        this.cognoms = cognoms;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public void setData_naixement(String data_naixement) {
        this.data_naixement = data_naixement;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setUrl_foto(String url_foto) {
        this.url_foto = url_foto;
    }
    public void setAssignaturesIds(ArrayList<String> assignaturesIds) {
        this.assignaturesIds = assignaturesIds;
    }
}
