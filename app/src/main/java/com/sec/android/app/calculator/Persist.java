package com.sec.android.app.calculator;

import android.content.Context;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

class Persist {
    private static final String FILE_NAME = "calculator.data";
    private static final int LAST_VERSION = 1;
    History history = new History();
    private Context mContext;

    Persist(Context context) throws Throwable {
        this.mContext = context;
        load();
    }

    private void load() throws Throwable {
        BufferedInputStream bufferedInput = null;
        DataInputStream in = null;
        try {
            bufferedInput = new BufferedInputStream(this.mContext.openFileInput(FILE_NAME), 8192);
            in = new DataInputStream(bufferedInput);
            int version = in.readInt();
            if (version > LAST_VERSION) {
                throw new IOException("data version " + version + "; expected " + LAST_VERSION);
            }
            this.history = new History(version, in);
        } catch (FileNotFoundException e) {
            // First launch or history file not created yet
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (bufferedInput != null) {
                try {
                    bufferedInput.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    void save() throws Throwable {
        BufferedOutputStream bufferedOutput = null;
        DataOutputStream out = null;
        try {
            bufferedOutput = new BufferedOutputStream(this.mContext.openFileOutput(FILE_NAME, 0), 8192);
            out = new DataOutputStream(bufferedOutput);
            out.writeInt(LAST_VERSION);
            this.history.write(out);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (bufferedOutput != null) {
                try {
                    bufferedOutput.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}