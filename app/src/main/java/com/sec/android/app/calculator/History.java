package com.sec.android.app.calculator;

import android.widget.BaseAdapter;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class History {
    private static final int MAX_ENTRIES = 10;
    private static final int VERSION_1 = 1;
    Vector<HistoryEntry> mEntries = new Vector<>();
    BaseAdapter mObserver;
    int mPos;

    History() {
        clear();
    }

    History(int version, DataInput in) throws IOException {
        if (version >= 1) {
            int size = in.readInt();
            for (int i = 0; i < size; i++) {
                this.mEntries.add(new HistoryEntry(version, in));
            }
            this.mPos = in.readInt();
            return;
        }
        throw new IOException("invalid version " + version);
    }

    void setObserver(BaseAdapter observer) {
        this.mObserver = observer;
    }

    private void notifyChanged() {
        if (this.mObserver != null) {
            this.mObserver.notifyDataSetChanged();
        }
    }

    void clear() {
        this.mEntries.clear();
        this.mEntries.add(new HistoryEntry("", ""));
        this.mPos = 0;
        notifyChanged();
    }

    public boolean isHistory() {
        return (current(0).toString().length() == 0 || this.mEntries.size() == 0) ? false : true;
    }

    void write(DataOutput out) throws IOException {
        out.writeInt(this.mEntries.size());
        for (HistoryEntry entry : this.mEntries) {
            entry.write(out);
        }
        out.writeInt(this.mPos);
    }

    void enter(String text, String result) {
        if (this.mEntries.size() > 10) {
            this.mEntries.remove(0);
        }
        int hisSize = this.mEntries.size();
        if (this.mEntries.size() == 0) {
            hisSize = 1;
        }
        this.mEntries.insertElementAt(new HistoryEntry(text, result), hisSize - 1);
        this.mPos = this.mEntries.size() - 1;
        notifyChanged();
    }

    void lastHistoryDelete() {
        int length = this.mEntries.size();
        if (length > 10) {
            this.mEntries.remove(10);
        } else if (length > 0) {
            this.mEntries.remove(length - 1);
            this.mPos = length - 1;
        }
    }

    HistoryEntry current(int pos) {
        return this.mEntries.elementAt(pos);
    }
}
