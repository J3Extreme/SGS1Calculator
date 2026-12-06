package com.sec.android.app.calculator;

/* JADX INFO: compiled from: Logic.java */
/* JADX INFO: loaded from: classes.dex */
class CToken {
    private token_type tokenId;
    private double tokenValue;

    CToken() {
        this.tokenId = token_type.EOS;
        this.tokenValue = 0.0d;
    }

    CToken(token_type tt, double tv) {
        this.tokenId = tt;
        this.tokenValue = tv;
    }

    void setTokenType(token_type t) {
        this.tokenId = t;
    }

    void setTokenValue(double d) {
        this.tokenValue = d;
    }

    token_type getTokenType() {
        return this.tokenId;
    }

    double getTokenValue() {
        return this.tokenValue;
    }
}
