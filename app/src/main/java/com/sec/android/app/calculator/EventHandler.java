package com.sec.android.app.calculator;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Message;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.ScaleXSpan;
import android.view.KeyEvent;
import android.widget.EditText;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class EventHandler {
    public static final int LEN_UNLIMITED = 100;
    private Context mContext;
    private EditText mDisplay;
    private History mHistory;
    private EditText mHistoryScreen;
    private Typeface mType;
    private SyntaxException exception = new SyntaxException();
    private boolean mIsError = false;
    private boolean mCursorState = false;
    public boolean mEnterEnd = false;
    public boolean mPaste = false;
    public boolean delst = false;
    private String frontText = "";
    public int errorCursor = 0;
    public Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == 0 && EventHandler.this.delst) {
                EventHandler.this.onBackspace();
                EventHandler.this.handler.sendEmptyMessage(0);
            }
        }
    };

    private StringBuilder f2sb = new StringBuilder();

    EventHandler(Context context, EditText display, EditText hisscreen, History history) {
        this.mContext = context;
        this.mDisplay = display;
        this.mHistoryScreen = hisscreen;
        this.mHistory = history;
        this.mType = Typeface.createFromAsset(this.mContext.getAssets(), "fonts/GS45_EU_TouchWiz.ttf");
    }

    public boolean getmCursorState() {
        return this.mCursorState;
    }

    public void setmCursorState(boolean mCursorState) {
        this.mCursorState = mCursorState;
    }

    public void showCursor() {
        this.mDisplay.setCursorVisible(true);
        this.mHistoryScreen.setCursorVisible(true);
        setmCursorState(true);
    }

    public void goneCursor() {
        this.mDisplay.setCursorVisible(false);
        this.mHistoryScreen.setCursorVisible(false);
        setmCursorState(false);
    }

    public String getFrontText() {
        return this.frontText;
    }

    public void setFrontText(String frontText) {
        this.frontText = frontText;
    }

    public String getText() {
        return this.mDisplay.getText().toString();
    }

    private void clearSB() {
        int len = this.f2sb.length();
        if (len != 0) {
            this.f2sb.delete(0, len);
        }
    }

    public StringBuilder getTextBuilder() {
        clearSB();
        return this.f2sb.append((CharSequence) this.mDisplay.getText());
    }

    public int getTextLength() {
        return this.mDisplay.getText().length();
    }

    public void clearResult() {
        StringBuilder text = getTextBuilder();
        int length = text.length();
        int endCursor = getText().indexOf("=");
        if (endCursor != -1) {
            if (endCursor > 0 && text.charAt(endCursor - 1) == '\n') {
                endCursor--;
            }
            this.mDisplay.getText().delete(endCursor, length);
            setFrontText(this.mDisplay.getText().toString());
        }
    }

    public void replaceInput() {
        this.mEnterEnd = false;
        int start = checkError();
        StringBuilder text = new StringBuilder();
        if (start != -1) {
            text.append(getTextBuilder().substring(start + 1).replace("\n", ""));
            this.mDisplay.setText(changeColor(text));
        }
        this.mDisplay.setSelection(getTextLength());
    }

    public int checkError() {
        int start = 0;
        if (!this.mPaste) {
            int count = checkCharCount(getTextBuilder(), "=");
            if (count == 0) {
                return -1;
            }
            if (count > 1) {
                start = getText().lastIndexOf("=");
            }
            if (start > 0 && getText().charAt(start - 1) == '\n') {
                start--;
            }
            int end = getText().substring(0, start).lastIndexOf("\n");
            if (end != -1 && end + 1 <= getTextLength()) {
                this.mDisplay.getText().delete(0, end + 1);
            }
        }
        int start2 = getText().indexOf("=");
        switch (start2) {
            case -1:
                break;
            default:
                char ch = 0;
                if (start2 < getTextLength()) {
                    ch = getTextLength() == start2 + 1 ? (char) 0 : getText().charAt(start2 + 1);
                }
                if ((!Cmyfunc.isOnlyDigit(ch) && ch != '-') || ch == 0) {
                    clearResult();
                    start2 = -1;
                }
                break;
        }
        return start2;
    }

    public SpannableStringBuilder changeColor(StringBuilder text) {
        SpannableStringBuilder output = new SpannableStringBuilder(text);
        int count = 999999999;
        int i = 0;
        if (text.length() == 0) {
            return output.append((CharSequence) "");
        }
        while (i < text.length()) {
            char ch = text.charAt(i);
            if (!Cmyfunc.isOnlyDigit(ch) || ch == ',') {
                output.setSpan(this.mType, i, i + 1, 33);
            }
            switch (ch) {
                case Constants.MAX_COMMA_NUM:
                    count = 999999999;
                    output.setSpan(new ForegroundColorSpan(-1), i, i + 1, 33);
                    break;
                case '=':
                    output.setSpan(new ForegroundColorSpan(-13312), i, i + 1, 33);
                    count = i;
                    break;
                default:
                    if (i > count && Character.isLetter(ch)) {
                        output.setSpan(new ScaleXSpan(0.85f), i, i + 1, 33);
                    }
                    if (Cmyfunc.isOpByTwo(ch) && ch != '^') {
                        output.setSpan(new ForegroundColorSpan((ch != '-' || i <= count) ? -8274177 : -13312), i, i + 1, 33);
                    } else {
                        output.setSpan(new ForegroundColorSpan(count > i ? -1 : -13312), i, i + 1, 33);
                    }
                    break;
            }
            i++;
        }
        return output;
    }

    public SpannableStringBuilder changeColor(String text) {
        StringBuilder txt = new StringBuilder(text);
        return changeColor(txt);
    }

    public int getCursor(EditText v, boolean distribution) {
        int x = v.getSelectionStart();
        int y = v.getSelectionEnd();
        if (distribution) {
            return Math.min(x, y);
        }
        return Math.max(x, y);
    }

    public void insert(StringBuilder text) {
        char frontchar = 0;
        int substart = 0;
        char checkchar = text.charAt(0);
        this.mIsError = false;
        int startCursor = getCursor(this.mDisplay, true);
        int endCursor = getCursor(this.mDisplay, false);
        if (startCursor != endCursor) {
            this.mDisplay.getText().delete(startCursor, endCursor);
        }
        if (text.length() == 1 && Cmyfunc.isOnlyDigit(text.charAt(0))) {
            onEnterEnd();
        }
        replaceInput();
        Editable currentText = this.mDisplay.getText();
        int displaycursor = getCursor(this.mDisplay, true);
        if ((currentText.length() != 0 && displaycursor != 0) || (!text.toString().equals("%") && !text.toString().equals("!") && !text.toString().equals("^(2)") && !text.toString().equals("^("))) {
            if (originCount(getTextBuilder()) + originCount(text) > 100) {
                setResult(getTextBuilder(), "", R.string.Error17);
                return;
            }
            if (!Cmyfunc.isOprator(checkchar) || displaycursor != 0 || checkchar == '-') {
                if (displaycursor > 0) {
                    frontchar = currentText.charAt(displaycursor - 1);
                }
                if (Cmyfunc.isOprator(frontchar) && Cmyfunc.isOprator(checkchar)) {
                    if (Cmyfunc.isOprator(frontchar)) {
                        for (int i = displaycursor - 1; i > 0; i--) {
                            char sub = this.mDisplay.getText().charAt(i - 1);
                            if (!Cmyfunc.isOprator(sub)) {
                                substart = i;
                                break;
                            }
                        }
                        boolean checkPart = false;
                        if (substart > 0 && this.mDisplay.getText().charAt(substart - 1) == '(') {
                            checkPart = true;
                        }
                        currentText.replace(substart, displaycursor, ((!checkPart || checkchar == '-' || checkchar == '+') && (substart != 0 || checkchar == '-')) ? changeColor(text) : changeColor(""));
                    }
                } else if (frontchar == '0' && Cmyfunc.isOnlyDigit(checkchar)) {
                    boolean zeroflag = false;
                    for (int i2 = displaycursor - 1; i2 >= 0; i2--) {
                        char ch = currentText.charAt(i2);
                        if (!Cmyfunc.isOnlyDigit(ch) && ch != '.' && ch == 960) {
                            break;
                        }
                        if (ch == '.' || (Cmyfunc.isOnlyDigit(ch) && ch != '0')) {
                            zeroflag = true;
                            break;
                        }
                    }
                    if (!zeroflag) {
                        if (checkchar != 0) {
                            currentText.replace(displaycursor - 1, displaycursor, changeColor(text));
                        } else {
                            return;
                        }
                    } else {
                        currentText.insert(displaycursor, changeColor(text));
                    }
                } else if ((frontchar == ')' || frontchar == 'e' || frontchar == '!' || frontchar == '%' || frontchar == 960) && Cmyfunc.isOnlyDigit(checkchar)) {
                    currentText.insert(displaycursor, changeColor("×" + ((Object) text)));
                } else if (frontchar == ')' || Cmyfunc.isOnlyDigit(frontchar)) {
                    currentText.insert(displaycursor, (checkchar == 's' || checkchar == 'c' || checkchar == 't' || checkchar == 'l' || checkchar == 8730 || checkchar == 'e' || checkchar == 960) ? changeColor("×" + ((Object) text)) : changeColor(text));
                } else if (frontchar == 'e' || frontchar == '!' || frontchar == '%' || frontchar == 960) {
                    currentText.insert(displaycursor, (((checkchar == 's' || checkchar == 'c' || checkchar == 't' || checkchar == 'l' || checkchar == 8730 || checkchar == 'e' || checkchar == 960) && frontchar != checkchar) || ((checkchar == 'e' || checkchar == 960) && frontchar == checkchar)) ? changeColor("×" + ((Object) text)) : changeColor(text));
                } else if (frontchar != '(' || (checkchar != 215 && checkchar != 247)) {
                    currentText.insert(displaycursor, changeColor(text));
                } else {
                    return;
                }
                CheckInput();
                int displaycursor2 = getCursor(this.mDisplay, false);
                insertComma(text, displaycursor2, displaycursor2);
                this.mDisplay.getSelectionEnd();
            }
        }
    }

    private void insertComma(StringBuilder text, int start, int end) {
        StringBuilder s = getTextBuilder();
        StringBuilder output = new StringBuilder();
        int length = s.length();
        int len = text.length();
        int st = 0;
        int en = 0;
        int substart = start - len >= 0 ? start - len : 0;
        for (int i = substart - 1; i >= 0; i--) {
            char c = s.charAt(i);
            if (!Cmyfunc.isOnlyDigit(c) && c != '.') {
                st = i + 1;
                if (substart != st) {
                    break;
                } else {
                    return;
                }
            }
        }
        for (int i2 = end; i2 <= length; i2++) {
            if (i2 == length) {
                en = length;
                break;
            }
            char c2 = s.charAt(i2);
            if (!Cmyfunc.isOnlyDigit(c2) && c2 == '.') {
                en = i2;
                break;
            }
        }
        StringBuilder result = removeSub(s, st, en);
        int restart = 0;
        char front = 0;
        int i3 = 0;
        while (i3 <= result.length()) {
            if (i3 == result.length()) {
                output.append(changeNumFomat(result.substring(restart, i3)));
                break;
            }
            char c3 = result.charAt(i3);
            char next = i3 < result.length() - 1 ? result.charAt(i3 + 1) : (char) 0;
            if (!Cmyfunc.isOnlyDigit(c3) && c3 != '.') {
                if ((c3 != 'E' || (next != '-' && !Cmyfunc.isOnlyDigit(next) && next != '+')) && (front != 'E' || (c3 != '-' && !Cmyfunc.isOnlyDigit(c3) && c3 != '+'))) {
                    output.append(changeNumFomat(result.substring(restart, i3)));
                    output.append(c3);
                    restart = i3 + 1;
                    front = c3;
                }
            } else {
                front = c3;
            }
            i3++;
        }
        if (output.length() != 0) {
            this.mDisplay.getText().replace(st, en, changeColor(output));
        }
    }

    private void insertComma(String text, int start, int end) {
        StringBuilder s = new StringBuilder(text);
        insertComma(s, start, end);
    }

    public int commaCount(StringBuilder s) {
        return checkCharCount(s, ",");
    }

    public int originCount(StringBuilder s) {
        if (s.toString().length() == 0) {
            return 0;
        }
        return s.toString().length() - commaCount(s);
    }

    public StringBuilder removeSub(StringBuilder s, int start, int end) {
        if (s.length() == 0) {
            return s;
        }
        StringBuilder sub = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (s.charAt(i) != ',') {
                sub.append(s.charAt(i));
            }
        }
        return sub;
    }

    public static int checkCharCount(StringBuilder src, String sub) {
        int count = 0;
        int index = 0;
        if (src.length() == 0) {
            return 0;
        }
        while (true) {
            int index2 = src.indexOf(sub, index);
            if (index2 <= 0) {
                return count;
            }
            count++;
            index = index2 + sub.length();
        }
    }

    public String changeNumFomat(String stringBuilder) {
        if (stringBuilder.length() == 0) {
            return "";
        }
        String stringBuilder2 = stringBuilder.replaceAll(",", "");
        if (stringBuilder2.contains("NaN")) {
            return this.mContext.getResources().getString(R.string.error);
        }
        if (stringBuilder2.length() == 0) {
            return "";
        }
        StringBuilder sBuilder = new StringBuilder();
        int end = 0;
        if (stringBuilder2.contains("E")) {
            return stringBuilder2;
        }
        for (int i = 0; i <= stringBuilder2.length(); i++) {
            if (i == stringBuilder2.length() || (stringBuilder2.charAt(i) != '-' && !Cmyfunc.isOnlyDigit(stringBuilder2.charAt(i)))) {
                end = i;
                break;
            }
        }
        int start = stringBuilder2.charAt(0) == '-' ? 1 : 0;
        if (stringBuilder2.charAt(0) == '-') {
            sBuilder.append("-");
        }
        String subtext = stringBuilder2.substring(start, end);
        if (subtext.contains("Infinity") || subtext.contains("NaN")) {
            return this.mContext.getResources().getString(R.string.error);
        }
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        try {
            String fx = nf.format(BigDecimal.valueOf(Long.valueOf(subtext).longValue()));
            sBuilder.append(fx);
            sBuilder.append(stringBuilder2.substring(end));
            return sBuilder.toString();
        } catch (Exception e) {
            return this.mContext.getResources().getString(R.string.error);
        }
    }

    public void CheckInput() {
        int error = 0;
        String input = getText();
        StringBuilder s = getTextBuilder();
        CExpression exp = new CExpression();
        checkError();
        this.mPaste = false;
        if (input.trim().length() != 0) {
            if (s.length() != 1 || (s.charAt(0) != '-' && s.charAt(0) != '(')) {
                if (s.length() != 2 || !s.equals("√(")) {
                    if (s.length() != 3 || (!s.equals("e^(") && !s.equals("ln("))) {
                        if (s.length() != 4 || (!s.equals("sin(") && !s.equals("cos(") && !s.equals("tan("))) {
                            try {
                                exp.checkInputExp(s, false);
                            } catch (SyntaxException e) {
                                this.mIsError = true;
                                this.mEnterEnd = false;
                                error = e.message;
                                this.errorCursor = e.position + 1;
                            }
                            if (this.errorCursor < 0) {
                                this.errorCursor = getText().length();
                            }
                            if (R.string.Etc == error) {
                                this.mIsError = false;
                            }
                            if (this.mIsError) {
                                setResult(s, "", error);
                            }
                            this.mIsError = false;
                            this.mEnterEnd = false;
                        }
                    }
                }
            }
        }
    }

    public void setResult(StringBuilder text, String result, int error) {
        String msg = error != 0 ? this.mContext.getResources().getString(error) : result;
        text.length();
        if (error == R.string.Error1 || error == R.string.Error2 || error == R.string.Error3) {
            this.mDisplay.setText(changeColor(getFrontText()));
        } else if (error == R.string.errorparen) {
            this.mDisplay.dispatchKeyEvent(new KeyEvent(0, 67));
            setFrontText("");
            return;
        }
        if ((error != 0 || msg.contains("Infinity") || msg.contains("NaN")) && (msg.contains("Infinity") || msg.contains("NaN"))) {
            error = R.string.error;
            msg = this.mContext.getResources().getString(R.string.error);
            this.errorCursor = this.mDisplay.getText().length();
        }
        if (error == 0) {
            msg = changeNumFomat(msg);
        }
        int cursor = this.mDisplay.getText().length();
        this.mDisplay.getText().insert(cursor, changeColor("\n=" + msg));
        setFrontText("");
        this.mDisplay.setSelection(this.mDisplay.getText().length());
    }

    public boolean isCheckResult() {
        int equal = getTextBuilder().indexOf("=");
        if (equal == -1 || this.mDisplay.getText().length() - 1 == equal) {
            return false;
        }
        char ch = this.mDisplay.getText().charAt(equal + 1);
        return Cmyfunc.isOnlyDigit(ch) || ch == '-';
    }

    public void onClear() {
        this.mDisplay.setText("");
        this.mIsError = false;
        this.mEnterEnd = false;
        Cmyfunc.clearmOrigin();
    }

    public void repairDisplay() {
        int par_num = 0;
        StringBuilder txt = getTextBuilder();
        for (int i = txt.length() - 1; i >= 0; i--) {
            if (txt.charAt(i) == ')') {
                par_num--;
            }
            if (txt.charAt(i) == '(') {
                par_num++;
            }
        }
        if (par_num != 0) {
            for (int i2 = 0; i2 < par_num; i2++) {
                this.mDisplay.getText().append((CharSequence) ")");
            }
        }
    }

    private void reCalculation() {
        String text = getText();
        char rear = 0;
        int start = 0;
        int end = text.length();
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\n' || ch == '=') {
                end = i;
                break;
            }
            if (((i != 0 && rear != '(') || (ch != '-' && ch != '+')) && Cmyfunc.isOprator(ch)) {
                start = i;
                count++;
            }
            rear = ch;
        }
        if (count > 1 || start == 0 || start >= text.length()) {
            clearResult();
            return;
        }
        String sub = text.substring(start, end);
        for (int j = sub.length() - 1; j >= 0 && sub.charAt(j) == ')'; j--) {
            end--;
        }
        String sub2 = text.substring(start, end);
        if (sub2.length() == 0) {
            clearResult();
        } else {
            replaceInput();
            this.mDisplay.getText().append((CharSequence) changeColor(sub2));
        }
    }

    public void onEnter() {
        String input = getText();
        onClearOrigin();
        if (input.trim().length() != 0) {
            if (this.mEnterEnd) {
                reCalculation();
            } else {
                clearResult();
            }
            repairDisplay();
            String mResult = "";
            String tmpResult = "";
            int error = 0;
            StringBuilder s = getTextBuilder();
            try {
                tmpResult = evaluate(s, true);
                mResult = doubleToString(Double.parseDouble(tmpResult), 15);
                if (mResult.charAt(mResult.length() - 1) == '.') {
                    mResult = mResult.substring(0, mResult.length() - 1);
                }
            } catch (SyntaxException e) {
                this.mIsError = true;
                this.mEnterEnd = false;
                error = e.message;
                this.errorCursor = e.position + 1;
            }
            setResult(s, mResult, error);
            if (!this.mIsError && !mResult.contains("Infinity") && !mResult.contains("NaN")) {
                String mResult2 = changeNumFomat(mResult);
                this.mHistory.enter(s.toString(), mResult2);
                Cmyfunc.setmTrans(tmpResult);
                Cmyfunc.setmOrigin(mResult2);
                this.mEnterEnd = true;
            }
            this.mIsError = false;
        }
    }

    public static String sizeTruncate(String str, int maxLen) {
        if (maxLen == 100) {
            return str;
        }
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == '.' || str.charAt(i) == '-') {
                maxLen++;
            }
        }
        int ePos = str.lastIndexOf(69);
        String tail = ePos != -1 ? str.substring(ePos) : "";
        int tailLen = tail.length();
        int maxHeadLen = maxLen - tailLen;
        return str.substring(0, Math.min(str.length() - tailLen, maxHeadLen)) + tail;
    }

    public static String doubleToString(double v) {
        int roundingStart;
        int p;
        int exp;
        int exp2;
        double absv = Math.abs(v);
        String str = Double.toString(absv);
        StringBuffer buf = new StringBuffer(str);
        int ePos = str.lastIndexOf(69);
        int exp3 = ePos != -1 ? Integer.parseInt(str.substring(ePos + 1)) : 0;
        if (ePos != -1) {
            buf.setLength(ePos);
        }
        int len = buf.length();
        int ePos2 = 0;
        while (ePos2 < len && buf.charAt(ePos2) != '.') {
            ePos2++;
        }
        int exp4 = exp3 + ePos2;
        if (ePos2 < len) {
            buf.deleteCharAt(ePos2);
            len--;
        }
        if ((exp4 >= 16 || len < 17) && exp4 >= -9) {
            roundingStart = 10 + exp4;
        } else {
            roundingStart = len - 1;
        }
        if (roundingStart < len) {
            if (buf.charAt(roundingStart) >= '5') {
                int p3 = roundingStart - 1;
                while (p3 >= 0 && buf.charAt(p3) == '9') {
                    buf.setCharAt(p3, '0');
                    p3--;
                }
                if (p3 >= 0) {
                    buf.setCharAt(p3, (char) (buf.charAt(p3) + 1));
                    p = exp4;
                    exp2 = roundingStart;
                } else {
                    buf.insert(0, '1');
                    p = exp4 + 1;
                    exp2 = roundingStart + 1;
                }
            } else {
                p = exp4;
                exp2 = roundingStart;
            }
            buf.setLength(exp2);
        } else {
            p = exp4;
        }
        if (p < -5 || p > 15) {
            if (buf.length() > 0) {
                buf.insert(1, '.');
                exp = p - 1;
            } else {
                exp = p;
            }
        } else {
            for (int i = len; i < p; i++) {
                buf.append('0');
            }
            for (int i2 = p; i2 <= 0; i2++) {
                buf.insert(0, '0');
            }
            if (p <= 0) {
                p = 1;
            }
            buf.insert(p, '.');
            exp = 0;
        }
        int len2 = buf.length();
        int dotPos2 = 0;
        while (dotPos2 < len2 && buf.charAt(dotPos2) != '.') {
            dotPos2++;
        }
        int dotlen = (len2 - dotPos2) - 1;
        if (dotlen > 10) {
            dotlen -= 10;
            for (int i3 = 0; i3 < dotlen; i3++) {
                buf.setCharAt(dotPos2 + 10 + i3 + 1, '0');
            }
        }
        int dotlen2 = len2 - 1;
        while (dotlen2 >= 0 && buf.charAt(dotlen2) == '0') {
            buf.deleteCharAt(dotlen2);
            dotlen2--;
        }
        if (dotlen2 >= 0 && buf.charAt(dotlen2) == '.') {
            buf.deleteCharAt(dotlen2);
        }
        if (exp != 0) {
            buf.append('E').append(exp);
        }
        if (v < 0.0d) {
            buf.insert(0, '-');
        }
        return buf.toString();
    }

    public static String doubleToString(double x, int maxLen) {
        return sizeTruncate(doubleToString(x), maxLen);
    }

    public String evaluate(StringBuilder input, boolean checkEnter) throws SyntaxException {
        CExpression exp = new CExpression();
        boolean state = exp.checkInputExp(input, checkEnter);
        if (!state) {
            throw this.exception.set(R.string.error, getTextLength());
        }
        try {
            return exp.evaluateExp();
        } catch (Exception e) {
            this.mIsError = true;
            this.errorCursor = input.indexOf("÷0") != -1 ? input.indexOf("÷0") + 1 : input.length() - 1;
            throw this.exception.set(R.string.error, this.errorCursor);
        }
    }

    public void onEnterEnd() {
        if (this.mEnterEnd) {
            onClear();
        }
    }

    public void onDecimal() {
        boolean flag = false;
        if (this.mEnterEnd) {
            onClear();
        }
        replaceInput();
        StringBuilder input = getTextBuilder();
        StringBuilder inserttxt = new StringBuilder();
        int displaycursor = getTextLength();
        if (displaycursor <= 0 || !Cmyfunc.isChar(input.charAt(displaycursor - 1))) {
            if (displaycursor == 0) {
                this.mDisplay.getText().insert(displaycursor, changeColor("0."));
                insertComma("0.", 0, 0);
                return;
            }
            char checkChar = input.charAt(displaycursor - 1);
            for (int i = 0; i < displaycursor; i++) {
                if (input.charAt(i) != '.' || !flag) {
                    if (Cmyfunc.isToken(input.charAt(i))) {
                        flag = false;
                    }
                    if (input.charAt(i) == '.') {
                        flag = true;
                    }
                } else {
                    return;
                }
            }
            if (!flag) {
                if (checkChar == ')' || checkChar == '!' || checkChar == 'e' || checkChar == 960) {
                    inserttxt.append("×0.");
                    this.mDisplay.getText().insert(displaycursor, changeColor(inserttxt));
                    return;
                } else {
                    inserttxt.append(Cmyfunc.isOnlyDigit(checkChar) ? "." : "0.");
                    this.mDisplay.getText().insert(displaycursor, changeColor(inserttxt));
                }
            }
            CheckInput();
            insertComma(inserttxt, getTextLength(), getTextLength());
        }
    }

    public void onParenthesis() {
        int lp = 0;
        replaceInput();
        String txt = getText();
        int len = getTextLength();
        for (int i = 0; i < len; i++) {
            if (txt.charAt(i) == '(') {
                lp++;
            }
            if (txt.charAt(i) == ')') {
                lp--;
            }
        }
        StringBuilder input = new StringBuilder();
        char check = 0;
        if (len > 0) {
            check = txt.charAt(len - 1);
        }
        if (lp > 0) {
            if (Cmyfunc.isOnlyDigit(check) || check == '!' || check == '%' || check == ')' || check == 'e' || check == 960 || check == '.') {
                input.append(")");
            } else {
                input.append((check != ')' || len <= 0) ? "(" : "×(");
            }
        } else {
            input.append(((Character.isDigit(check) || check == 'e' || check == '!' || check == '%' || check == 960 || check == ',' || check == '.' || check == ')') && len > 0) ? "×(" : "(");
        }
        this.mDisplay.getText().insert(len, changeColor(input));
        CheckInput();
        insertComma(input, getTextLength(), getTextLength());
    }

    public void onClearOrigin() {
        int index;
        int len = Cmyfunc.getmOrigin().length();
        if (len != 0 && (index = getText().indexOf(Cmyfunc.getmOrigin())) != -1) {
            if (len + index < getTextLength()) {
                char ch = getText().charAt(len + index);
                if (Cmyfunc.isOpByTwo(ch) || ch == '!') {
                    return;
                }
            }
            Cmyfunc.clearmOrigin();
        }
    }

    public void onBackspace() {
        if (this.mEnterEnd) {
            this.mEnterEnd = false;
        }
        replaceInput();
        onClearOrigin();
        this.mDisplay.getSelectionStart();
        this.mDisplay.dispatchKeyEvent(new KeyEvent(0, 67));
        int displayCursor = this.mDisplay.getSelectionStart();
        insertComma("", displayCursor, displayCursor);
    }

    public void onPlusMinus() {
        int cursor;
        replaceInput();
        String txt = getText();
        int size = getTextLength();
        int c = 0;
        int x = 0;
        if (size == 0) {
            this.mDisplay.getText().insert(0, changeColor("-"));
            return;
        }
        for (int i = size; i > 0; i--) {
            if (Cmyfunc.isToken(txt.charAt(i - 1))) {
                c = i - 1;
                break;
            }
            if (i == 1 && !Cmyfunc.isToken(txt.charAt(i - 1))) {
                c = 0;
            }
        }
        if (txt.charAt(c) == '-') {
            cursor = c;
            if (c == 0 && size == 1) {
                x = 3;
            } else if ((c > 0 && txt.charAt(c - 1) == '(') || c == 0) {
                x = 3;
            } else if (txt.charAt(c - 1) != '(') {
                x = 4;
            }
        } else {
            cursor = c;
            if (c == 0 && txt.charAt(c) != '(') {
                x = 1;
            } else if (txt.charAt(c) == '(') {
                x = 2;
            } else {
                x = txt.charAt(c) == ')' ? 5 : 4;
            }
        }
        switch (x) {
            case 1:
                this.mDisplay.getText().insert(0, changeColor("-"));
                break;
            case 2:
                this.mDisplay.getText().insert(cursor + 1, changeColor("-"));
                break;
            case 3:
                this.mDisplay.getText().replace(cursor, cursor + 1, "");
                break;
            case 4:
                this.mDisplay.getText().insert(cursor + 1, changeColor("(-"));
                break;
            case 5:
                this.mDisplay.getText().insert(cursor + 1, changeColor("×(-"));
                break;
        }
    }

    public void onFraction() {
        replaceInput();
        int displayCursor = getTextLength();
        String txt = getText();
        StringBuilder input = new StringBuilder();
        if (displayCursor == 0) {
            input.append("1÷");
            this.mDisplay.getText().insert(displayCursor, changeColor(input));
            insertComma(input, getTextLength(), getTextLength());
            return;
        }
        if (Cmyfunc.isOnlyDigit(txt.charAt(displayCursor - 1)) || txt.charAt(displayCursor - 1) == ')' || txt.charAt(displayCursor - 1) == 'e' || txt.charAt(displayCursor - 1) == '!' || txt.charAt(displayCursor - 1) == 960) {
            input.append("×");
        }
        input.append("(1÷");
        this.mDisplay.getText().insert(displayCursor, changeColor(input));
        insertComma(input, getTextLength(), getTextLength());
    }

    public void onAbs() {
        replaceInput();
        StringBuilder txt = getTextBuilder();
        int displayCursor = getTextLength();
        StringBuilder in = new StringBuilder();
        if (displayCursor > 0 && (txt.charAt(displayCursor - 1) == ')' || txt.charAt(displayCursor - 1) == 'e' || txt.charAt(displayCursor - 1) == '!' || txt.charAt(displayCursor - 1) == '%' || txt.charAt(displayCursor - 1) == 960 || Cmyfunc.isOnlyDigit(txt.charAt(displayCursor - 1)))) {
            in.append("×");
        }
        in.append("abs(");
        this.mDisplay.getText().insert(displayCursor, changeColor(in));
        int displayCursor2 = getTextLength();
        insertComma(in, displayCursor2, displayCursor2);
        CheckInput();
    }

    public boolean isHistoryScreen() {
        return this.mHistoryScreen.getText().length() > 0 || this.mHistory.isHistory();
    }

    public boolean isDisplayScreen() {
        return this.mDisplay.getText().length() > 0;
    }

    public void onHisClear() {
        this.mHistory.clear();
        this.mHistoryScreen.setText("");
        onClear();
    }
}