package edu.ub.projecte_2ampi.presentation.POS;


import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

public class GameStatePO implements Parcelable {
        public List<List<CardPO>> tableau;
        public List<CardPO> drawPile;
        public List<CardPO> discardPile;

        private List<List<CardPO>> foundations;
    public GameStatePO() {
        foundations = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            foundations.add(new ArrayList<>());
        }
    }

    public GameStatePO(List<List<CardPO>> tableau, List<CardPO> drawPile, List<CardPO> discardPile, List<List<CardPO>> foundations) {
        this.tableau = tableau;
        this.drawPile = drawPile;
        this.discardPile = discardPile;
        this.foundations = foundations;
    }
    protected GameStatePO(Parcel in) {
        // Primero leemos el tableau (listas anidadas)
        tableau = new ArrayList<>();
        in.readList(tableau, CardPO.class.getClassLoader());

        // Luego drawPile y discardPile
        drawPile    = new ArrayList<>();
        in.readTypedList(drawPile, CardPO.CREATOR);

        discardPile = new ArrayList<>();
        in.readTypedList(discardPile, CardPO.CREATOR);


        foundations = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            List<CardPO> foundationPile = new ArrayList<>();
            in.readTypedList(foundationPile, CardPO.CREATOR);
            foundations.add(foundationPile);
        }
    }
    public static final Creator<GameStatePO> CREATOR = new Creator<GameStatePO>() {
        @Override
        public GameStatePO createFromParcel(Parcel in) {
            return new GameStatePO(in);
        }

        @Override
        public GameStatePO[] newArray(int size) {
            return new GameStatePO[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(tableau);
        dest.writeTypedList(drawPile);
        dest.writeTypedList(discardPile);
        for (List<CardPO> foundationPile : foundations) {
            dest.writeTypedList(foundationPile);
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }
    public List<CardPO> getDiscardPile() {
        return discardPile;
    }

    public List<CardPO> getDrawPile() {
        return drawPile;
    }

    public List<List<CardPO>> getTableau() {
        return tableau;
    }

    public void setDiscardPile(List<CardPO> discardPile) {
        this.discardPile = discardPile;
    }

    public void setDrawPile(List<CardPO> drawPile) {
        this.drawPile = drawPile;
    }

    public void setTableau(List<List<CardPO>> tableau) {
        this.tableau = tableau;
    }

    public List<List<CardPO>> getFoundations() {
        return foundations;
    }
    public void setFoundations(List<List<CardPO>> foundations) {
        this.foundations = foundations;
    }

}