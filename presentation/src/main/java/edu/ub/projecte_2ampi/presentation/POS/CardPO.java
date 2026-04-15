package edu.ub.projecte_2ampi.presentation.POS;

import android.os.Parcel;
import android.os.Parcelable;

public class CardPO implements Parcelable {
    public final String text;
    public final boolean isFaceUp;
    public final boolean isRed;

    public CardPO(String text, boolean isFaceUp, boolean isRed) {
        this.text = text;
        this.isFaceUp = isFaceUp;
        this.isRed = isRed;
    }
    protected CardPO(Parcel in) {
        text = in.readString();
        isFaceUp = in.readByte() != 0;
        isRed    = in.readByte() != 0;
    }
    public static final Creator<CardPO> CREATOR = new Creator<CardPO>() {
        @Override
        public CardPO createFromParcel(Parcel in) {
            return new CardPO(in);
        }

        @Override
        public CardPO[] newArray(int size) {
            return new CardPO[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(text);
        dest.writeByte((byte) (isFaceUp ? 1 : 0));
        dest.writeByte((byte) (isRed ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public String getText() {
        return text;
    }

    public boolean isFaceUp() {
        return isFaceUp;
    }

    public boolean isRed() {
        return isRed;
    }




}