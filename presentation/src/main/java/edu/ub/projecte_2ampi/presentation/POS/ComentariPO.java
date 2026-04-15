package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;



public class ComentariPO implements Parcelable {
    private String id;
    private String id_professor;
    private String id_assignatura;
    private String id_alumne;
    private String comentari_text;

    public ComentariPO() {}

    public ComentariPO(String id_professor, String id_assignatura, String id_alumne, String comentari_text) {
        this.id_professor = id_professor;
        this.id_assignatura = id_assignatura;
        this.id_alumne = id_alumne;
        this.comentari_text = comentari_text;
        this.id = id_professor + "_" + id_assignatura + "_" + id_alumne;
    }

    protected ComentariPO(Parcel in) {
        id = in.readString();
        id_professor = in.readString();
        id_assignatura = in.readString();
        id_alumne = in.readString();
        comentari_text = in.readString();
    }

    public static final Creator<ComentariPO> CREATOR = new Creator<ComentariPO>() {
        @Override
        public ComentariPO createFromParcel(Parcel in) {
            return new ComentariPO(in);
        }

        @Override
        public ComentariPO[] newArray(int size) {
            return new ComentariPO[size];
        }
    };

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

    // 🔧 Faltaban estos setters:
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

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(id_professor);
        dest.writeString(id_assignatura);
        dest.writeString(id_alumne);
        dest.writeString(comentari_text);
    }

    @Override
    public int describeContents() {
        return 0;
    }
}
