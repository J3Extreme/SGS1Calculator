package com.sec.android.app.calculator;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
class HistoryEntry {
    private static final int VERSION_1 = 1;
    private String mBase;
    private String mEdited;

    HistoryEntry(String str, String rst) {
        this.mBase = str;
        this.mEdited = rst;
    }

    HistoryEntry(int version, DataInput in) throws IOException {
        if (version >= 1) {
            this.mBase = in.readUTF();
            this.mEdited = in.readUTF();
            return;
        }
        throw new IOException("invalid version " + version);
    }

    void write(DataOutput out) throws IOException {
        out.writeUTF(this.mBase);
        out.writeUTF(this.mEdited);
    }

    public String toString() {
        return this.mBase;
    }

    void clearEdited() {
        this.mEdited = this.mBase;
    }

    String getEdited() {
        return this.mEdited;
    }

    void setEdited(String edited) {
        this.mEdited = edited;
    }

    String getBase() {
        return this.mBase;
    }
}
