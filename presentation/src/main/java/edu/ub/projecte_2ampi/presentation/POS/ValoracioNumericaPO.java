package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class ValoracioNumericaPO implements Parcelable {
    /* Atributs */
    private String id;
    private String id_pregunta;
    private String id_professor;
    private String id_alumne;
    private String tipusValoracio; // METODE_AVALUACIO, CLASSE, ASSIGNATURA, ...
    private double valoracio;
    private String id_assignatura;
    private int subtipus;

    /* Constructors */
    public ValoracioNumericaPO() {}
    public ValoracioNumericaPO(String id_alumne, String id_pregunta, String tipusValoracio,
                               double valoracio, String id_professor, String id_assignatura,
                               int subtipus) {
        this.id_pregunta = id_pregunta;
        this.id = id_pregunta + "_" + id_alumne + "_" + id_professor + "_"+ id_assignatura;
        this.id_alumne = id_alumne;
        this.tipusValoracio = tipusValoracio;
        this.valoracio = valoracio;
        this.id_professor = id_professor;
        this.id_assignatura = id_assignatura;
        this.subtipus = subtipus;
    }

    /* Getters i setters */
    public String getId() {
        return id;
    }
    public String getId_alumne() {
        return id_alumne;
    }
    public String getTipusValoracio() {
        return tipusValoracio;
    }
    public double getValoracio() {
        return valoracio;
    }
    public String getId_pregunta() {
        return id_pregunta;
    }
    public String getId_professor() {
        return id_professor;
    }
    public void setId(String id) {
        this.id = id;
    }
    public void setId_alumne(String id_alumne) {
        this.id_alumne = id_alumne;
    }
    public void setTipusValoracio(String tipusValoracio) {
        this.tipusValoracio = tipusValoracio;
    }
    public void setValoracio(double valoracio) {
        this.valoracio = valoracio;
    }
    public void setId_pregunta(String id_pregunta) {
        this.id_pregunta = id_pregunta;
    }
    public void setId_professor(String id_professor) {
        this.id_professor = id_professor;
    }
    public String getId_assignatura() {
        return id_assignatura;
    }
    public void setId_assignatura(String id_assignatura) {
        this.id_assignatura = id_assignatura;
    }
    public void setSubtipus(int subtipus){ this.subtipus = subtipus;}
    public int getSubtipus(){return this.subtipus;}

    /* Parcelable */
    protected ValoracioNumericaPO(Parcel in) {
        id = in.readString();
        id_pregunta = in.readString();
        id_professor = in.readString();
        id_alumne = in.readString();
        tipusValoracio = in.readString();
        valoracio = in.readDouble();
        id_assignatura = in.readString();
        subtipus = in.readInt();
    }

    public static final Creator<ValoracioNumericaPO> CREATOR = new Creator<ValoracioNumericaPO>() {
        @Override
        public ValoracioNumericaPO createFromParcel(Parcel in) {
            return new ValoracioNumericaPO(in);
        }

        @Override
        public ValoracioNumericaPO[] newArray(int size) {
            return new ValoracioNumericaPO[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(id_pregunta);
        dest.writeString(id_alumne);
        dest.writeString(tipusValoracio);
        dest.writeDouble(valoracio);
        dest.writeString(id_professor);
        dest.writeString(id_assignatura);
        dest.writeInt(subtipus);
    }
}
