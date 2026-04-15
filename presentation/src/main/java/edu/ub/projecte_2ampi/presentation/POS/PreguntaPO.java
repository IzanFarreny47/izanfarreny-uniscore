package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;

public class PreguntaPO implements Parcelable {
    /* Atributs */
    private String id;
    private String text;
    private String tipusVal;
    private String nomMetodeAvaluacio; // Es refereix al nom del metode de valoració


    /* Constructor */
    public PreguntaPO(String id, String text, String tipusValoracio, String nomMetodeAvaluacio) {
        this.id = id;
        this.text = text;
        this.tipusVal = tipusValoracio;
        this.nomMetodeAvaluacio = nomMetodeAvaluacio;
    }

    /* Constructor buit */
    public PreguntaPO() {}

    /* Getters i Setters */
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getTipusVal() {
        return this.tipusVal;
    }

    public void setTipusVal(String tipusVal) {
        this.tipusVal = tipusVal;
    }
    public String getNomMetodeAvaluacio() {
        return nomMetodeAvaluacio;
    }
    public void setNomMetodeAvaluacio(String nomMetodeAvaluacio) {
        this.nomMetodeAvaluacio = nomMetodeAvaluacio;
    }

    /* Constructor des de Parcel */
    protected PreguntaPO(Parcel in) {
        this.id = in.readString();
        this.text = in.readString();
        this.tipusVal = in.readString();
        this.nomMetodeAvaluacio = in.readString();
    }

    /* Parcelable CREATOR */
    public static final Creator<PreguntaPO> CREATOR = new Creator<PreguntaPO>() {
        @Override
        public PreguntaPO createFromParcel(Parcel in) {
            return new PreguntaPO(in);
        }

        @Override
        public PreguntaPO[] newArray(int size) {
            return new PreguntaPO[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.getId());
        dest.writeString(this.getText());
        dest.writeString(this.tipusVal);
    }

    @Override
    public int describeContents() {
        return 0;
    }
}
