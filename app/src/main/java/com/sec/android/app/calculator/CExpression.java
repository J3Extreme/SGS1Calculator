package com.sec.android.app.calculator;

import java.math.BigDecimal;
import java.util.Stack;

class CExpression {
    static final double[] GAMMA = {57.15623566586292d, -59.59796035547549d, 14.136097974741746d, -0.4919138160976202d, 3.399464998481189E-5d, 4.652362892704858E-5d, -9.837447530487956E-5d, 1.580887032249125E-4d, -2.1026444172410488E-4d, 2.1743961811521265E-4d, -1.643181065367639E-4d, 8.441822398385275E-5d, -2.6190838401581408E-5d, 3.6899182659531625E-6d};
    static final double[] FACT = {1.0d, 40320.0d, 2.0922789888E13d, 6.204484017332394E23d, 2.631308369336935E35d, 8.159152832478977E47d, 1.2413915592536073E61d, 7.109985878048635E74d, 1.2688693218588417E89d, 6.1234458376886085E103d, 7.156945704626381E118d, 1.8548264225739844E134d, 9.916779348709496E149d, 1.0299016745145628E166d, 1.974506857221074E182d, 6.689502913449127E198d, 3.856204823625804E215d, 3.659042881952549E232d, 5.5502938327393044E249d, 1.3113358856834524E267d, 4.7147236359920616E284d, 2.5260757449731984E302d};
    private StringBuilder infixStringExp = new StringBuilder();
    private CToken[] infixTokenExp = new CToken[Constants.MAX_TOKEN_EXP_LENGTH];
    private CToken[] postfixTokenExp = new CToken[Constants.MAX_TOKEN_EXP_LENGTH];
    private SyntaxException exception = new SyntaxException();
    int Cursor = 0;
    private double value = 0.0d;

    public static final double lgamma(double x) {
        double tmp = x + 5.2421875d;
        double sum = 0.9999999999999971d;
        for (int i = 0; i < GAMMA.length; i++) {
            x += 1.0d;
            sum += GAMMA[i] / x;
        }
        return ((0.9189385332046728d + Math.log(sum)) + ((tmp - 4.7421875d) * Math.log(tmp))) - tmp;
    }

    public static final double factorial(double x) {
        if (x < 0.0d) {
            return Double.NaN;
        }
        if (x <= 170.0d && Math.floor(x) == x) {
            int n = (int) x;
            double extra = x;
            switch (n & 7) {
                case 0:
                    return FACT[n >> 3];
                case 1:
                    return FACT[n >> 3] * extra;
                case 2:
                    extra *= x - 1.0d;
                    return FACT[n >> 3] * extra;
                case 3:
                    x -= 1.0d;
                    extra *= x;
                    extra *= x - 1.0d;
                    return FACT[n >> 3] * extra;
                case 4:
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    extra *= x - 1.0d;
                    return FACT[n >> 3] * extra;
                case 5:
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    extra *= x - 1.0d;
                    return FACT[n >> 3] * extra;
                case 6:
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    extra *= x - 1.0d;
                    return FACT[n >> 3] * extra;
                case 7:
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    x -= 1.0d;
                    extra *= x;
                    extra *= x - 1.0d;
                    return FACT[n >> 3] * extra;
                default:
                    return Math.exp(lgamma(x));
            }
        }
        return Math.exp(lgamma(x));
    }

    private static final boolean isPiMultiple(double x) {
        double d = x / 3.141592653589793d;
        return d == Math.floor(d);
    }

    public static final double abs(double x) {
        return Math.abs(x);
    }

    public static final double sin(double x) {
        if (isPiMultiple(Math.toRadians(x))) {
            return 0.0d;
        }
        return Math.sin(Math.toRadians(x));
    }

    public static final double cos(double x) {
        if (isPiMultiple(Math.toRadians(x) - 1.5707963267948966d)) {
            return 0.0d;
        }
        return Math.cos(Math.toRadians(x));
    }

    public static final double tan(double x) {
        if (Math.abs(x) % 180.0d == 90.0d) {
            return Double.POSITIVE_INFINITY;
        }
        if (isPiMultiple(Math.toRadians(x))) {
            return 0.0d;
        }
        return Math.tan(Math.toRadians(x));
    }

    public static final double persentage(double x) {
        return x / 100.0d;
    }

    private double evaluateByToken(CToken t, CToken t_1, CToken t_2) throws SyntaxException {
        double t1 = t_1.getTokenValue();
        double t2 = t_2.getTokenValue();
        switch (C00001.$SwitchMap$com$sec$android$app$calculator$token_type[t.getTokenType().ordinal()]) {
            case 1:
                return Math.pow(t1, t2);
            case 2:
                return BigDecimal.valueOf(t1).multiply(BigDecimal.valueOf(t2)).doubleValue();
            case 3:
                return BigDecimal.valueOf(t1).divide(BigDecimal.valueOf(t2), 11, 4).doubleValue();
            case 4:
                return BigDecimal.valueOf(t1).add(BigDecimal.valueOf(t2)).doubleValue();
            case 5:
                return BigDecimal.valueOf(t1).subtract(BigDecimal.valueOf(t2)).doubleValue();
            default:
                return -1.0d;
        }
    }

    static /* synthetic */ class C00001 {
        static final /* synthetic */ int[] $SwitchMap$com$sec$android$app$calculator$token_type = new int[token_type.values().length];

        static {
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.SQUARE.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.MULTI.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.DIVIDE.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.PLUS.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.MINUS.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.ABS.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.PERSENTAGE.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.SIN.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.COS.ordinal()] = 9;
            } catch (NoSuchFieldError e9) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.TAN.ordinal()] = 10;
            } catch (NoSuchFieldError e10) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.LN.ordinal()] = 11;
            } catch (NoSuchFieldError e11) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.LOG.ordinal()] = 12;
            } catch (NoSuchFieldError e12) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.ROOT.ordinal()] = 13;
            } catch (NoSuchFieldError e13) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.FACT.ordinal()] = 14;
            } catch (NoSuchFieldError e14) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.SIGN.ordinal()] = 15;
            } catch (NoSuchFieldError e15) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.OPERAND.ordinal()] = 16;
            } catch (NoSuchFieldError e16) {
            }
            try {
                $SwitchMap$com$sec$android$app$calculator$token_type[token_type.RPARAM.ordinal()] = 17;
            } catch (NoSuchFieldError e17) {
            }
        }
    }

    private double evaluateByTokenOne(CToken t, CToken t_1) throws SyntaxException {
        double t1 = setRounds(t_1.getTokenValue());
        this.Cursor = this.infixStringExp.length();
        switch (C00001.$SwitchMap$com$sec$android$app$calculator$token_type[t.getTokenType().ordinal()]) {
            case 6:
                return abs(t1);
            case 7:
                return persentage(t1);
            case 8:
                return setRounds(sin(t1));
            case 9:
                return setRounds(cos(t1));
            case Constants.MAX_COMMA_NUM:
                return setRounds(tan(t1));
            case 11:
                return Math.log(t1);
            case 12:
                if (t1 < 0.0d) {
                    throw this.exception.set(R.string.error, this.Cursor);
                }
                return Math.log10(t1);
            case 13:
                if (t1 < 0.0d) {
                    throw this.exception.set(R.string.error, this.Cursor);
                }
                return Math.sqrt(t1);
            case 14:
                String m1 = Double.toString(t1);
                if (m1.contains(".") && m1.charAt(m1.length() - 1) != '0') {
                    throw this.exception.set(R.string.error, this.Cursor);
                }
                return factorial(t1);
            case Constants.MAX_NUM:
                return t1 * t.getTokenValue();
            default:
                return -1.0d;
        }
    }

    private double setRounds(double v) {
        int exp;
        double absv = Math.abs(v);
        String str = Double.toString(absv);
        StringBuffer buf = new StringBuffer(str);
        int len = buf.length();
        int dotPos = 0;
        while (dotPos < len && buf.charAt(dotPos) != '.') {
            dotPos++;
        }
        int exp2 = dotPos;
        if (dotPos < len) {
            buf.deleteCharAt(dotPos);
            len--;
        }
        int roundingStart = 10 + exp2;
        if (roundingStart < len) {
            if (buf.charAt(roundingStart) >= '5') {
                int p = roundingStart - 1;
                while (p >= 0 && buf.charAt(p) == '9') {
                    buf.setCharAt(p, '0');
                    p--;
                }
                if (p >= 0) {
                    buf.setCharAt(p, (char) (buf.charAt(p) + 1));
                } else {
                    buf.insert(0, '1');
                    roundingStart++;
                    exp2++;
                }
            }
            buf.setLength(roundingStart);
        }
        if (exp2 < -5 || exp2 > 15) {
            buf.insert(1, '.');
            exp = exp2 - 1;
        } else {
            for (int i = len; i < exp2; i++) {
                buf.append('0');
            }
            for (int i2 = exp2; i2 <= 0; i2++) {
                buf.insert(0, '0');
            }
            buf.insert(exp2 <= 0 ? 1 : exp2, '.');
            exp = 0;
        }
        int len2 = buf.length();
        int dotlen = (len2 - dotPos) - 1;
        if (dotlen > 10) {
            int dotlen2 = dotlen - 10;
            for (int i3 = 0; i3 < dotlen2; i3++) {
                buf.setCharAt(dotPos + 10 + i3 + 1, '0');
            }
        }
        int tail = len2 - 1;
        while (tail >= 0 && buf.charAt(tail) == '0') {
            buf.deleteCharAt(tail);
            tail--;
        }
        if (tail >= 0 && buf.charAt(tail) == '.') {
            buf.deleteCharAt(tail);
        }
        if (exp != 0) {
            buf.append('E').append(exp);
        }
        if (v < 0.0d) {
            buf.insert(0, '-');
        }
        return Double.valueOf(buf.toString()).doubleValue();
    }

    private boolean isSign(Int n, int abs) {
        return n.data == 0 || !(Cmyfunc.isDigit(this.infixStringExp.charAt(n.data - 1)) || this.infixStringExp.charAt(n.data - 1) == ')' || this.infixStringExp.charAt(n.data - 1) == '!' || this.infixStringExp.charAt(n.data - 1) == '%' || this.infixStringExp.charAt(n.data - 1) == '.');
    }

    private CToken getToken(Int n, int abs) {
        CToken t = new CToken();
        while (Cmyfunc.isSpace(this.infixStringExp.charAt(n.data))) {
            n.data++;
        }
        char c = this.infixStringExp.charAt(n.data);
        if (c == 'e') {
            t.setTokenType(token_type.OPERAND);
            t.setTokenValue(2.71828182845905d);
            n.data++;
        } else if (c == 960) {
            t.setTokenType(token_type.OPERAND);
            t.setTokenValue(setRounds(3.14159265358979d));
            n.data++;
        } else if (c == '-') {
            if (!isSign(n, abs)) {
                t.setTokenType(token_type.MINUS);
                n.data++;
            } else {
                int tmp = n.data + 1;
                while (tmp < this.infixStringExp.length() && (Cmyfunc.isDigit(this.infixStringExp.charAt(tmp)) || this.infixStringExp.charAt(tmp) == '.')) {
                    tmp++;
                }
                String sub = this.infixStringExp.substring(n.data + 1, tmp).replaceAll(",", "");
                if (sub.equals("")) {
                    t.setTokenType(token_type.SIGN);
                    t.setTokenValue(-1.0d);
                    n.data = tmp;
                } else {
                    if (sub.equals("e")) {
                        this.value = -2.71828182845905d;
                    } else if (sub.equals("π")) {
                        this.value = -3.14159265358979d;
                    } else {
                        this.value = Double.valueOf(sub).doubleValue();
                        this.value *= -1.0d;
                    }
                    t.setTokenType(token_type.OPERAND);
                    t.setTokenValue(this.value);
                    n.data = tmp;
                }
            }
        } else if (c == '+') {
            if (!isSign(n, abs)) {
                t.setTokenType(token_type.PLUS);
                n.data++;
            } else {
                int tmp2 = n.data + 1;
                while (tmp2 < this.infixStringExp.length() && (Cmyfunc.isDigit(this.infixStringExp.charAt(tmp2)) || this.infixStringExp.charAt(tmp2) == '.')) {
                    tmp2++;
                }
                if (tmp2 == n.data + 1) {
                    t.setTokenType(token_type.ENDMARKER);
                    n.data++;
                } else {
                    String sub2 = this.infixStringExp.substring(n.data + 1, tmp2).replaceAll(",", "");
                    if (sub2.equals("")) {
                        t.setTokenType(token_type.SIGN);
                        t.setTokenValue(-1.0d);
                        n.data = tmp2;
                    } else {
                        if (sub2.equals("e")) {
                            this.value = 2.71828182845905d;
                        } else if (sub2.equals("π")) {
                            this.value = 3.14159265358979d;
                        } else {
                            this.value = Double.valueOf(sub2).doubleValue();
                        }
                        t.setTokenType(token_type.OPERAND);
                        t.setTokenValue(this.value);
                        n.data = tmp2;
                    }
                }
            }
        } else if (Cmyfunc.isChar(c)) {
            int tmp3 = n.data + 1;
            while (tmp3 < this.infixStringExp.length() && Cmyfunc.isChar(this.infixStringExp.charAt(tmp3))) {
                tmp3++;
            }
            String sub3 = this.infixStringExp.substring(n.data, tmp3).replaceAll(",", "");
            n.data += 3;
            if (sub3.equals("sin")) {
                t.setTokenType(token_type.SIN);
            } else if (sub3.equals("cos")) {
                t.setTokenType(token_type.COS);
            } else if (sub3.equals("tan")) {
                t.setTokenType(token_type.TAN);
            } else if (sub3.equals("log")) {
                t.setTokenType(token_type.LOG);
            } else if (sub3.equals("abs")) {
                t.setTokenType(token_type.ABS);
            } else if (sub3.equals("ln")) {
                t.setTokenType(token_type.LN);
                n.data--;
            } else {
                n.data -= 3;
            }
        } else {
            if (c == ')') {
                t.setTokenType(token_type.RPARAM);
            } else if (c == '(') {
                t.setTokenType(token_type.LPARAM);
            } else if (Cmyfunc.isToken(c)) {
                switch (c) {
                    case '\0':
                        t.setTokenType(token_type.EOS);
                        break;
                    case '!':
                        t.setTokenType(token_type.FACT);
                        break;
                    case '%':
                        t.setTokenType(token_type.PERSENTAGE);
                        break;
                    case '+':
                        t.setTokenType(token_type.PLUS);
                        break;
                    case '-':
                        t.setTokenType(token_type.MINUS);
                        break;
                    case '^':
                        t.setTokenType(token_type.SQUARE);
                        break;
                    case 215:
                        t.setTokenType(token_type.MULTI);
                        break;
                    case 247:
                        t.setTokenType(token_type.DIVIDE);
                        break;
                    case 8730:
                        t.setTokenType(token_type.ROOT);
                        break;
                }
            } else {
                int tmp4 = n.data + 1;
                while (tmp4 < this.infixStringExp.length() && (Cmyfunc.isDigit(this.infixStringExp.charAt(tmp4)) || this.infixStringExp.charAt(tmp4) == '.' || this.infixStringExp.charAt(tmp4) == 'E' || this.infixStringExp.charAt(tmp4) == ',' || (this.infixStringExp.charAt(tmp4) == '-' && this.infixStringExp.charAt(tmp4 - 1) == 'E'))) {
                    tmp4++;
                }
                this.value = Double.valueOf(this.infixStringExp.substring(n.data, tmp4).replaceAll(",", "")).doubleValue();
                t.setTokenType(token_type.OPERAND);
                t.setTokenValue(this.value);
                n.data = tmp4;
            }
            n.data++;
        }
        return t;
    }

    private void checkingExpression(boolean checkEnter) throws SyntaxException {
        String s = this.infixStringExp.toString();
        char rear = 0;
        int param_num = 0;
        int numMax = 0;
        int comMax = 0;
        int dot_num = 0;
        int opMax = 0;
        int opCount = 0;
        boolean factError13 = false;
        boolean factError14 = false;
        boolean Error = false;
        boolean Error1 = false;
        boolean Error2 = false;
        boolean Error4 = false;
        boolean Error5 = false;
        boolean Error14 = false;
        boolean Error15 = false;
        boolean comflag = false;
        boolean numflag = false;
        this.Cursor = s.length();
        int i = 0;
        while (i < s.length()) {
            if (!Cmyfunc.isCharSet(s.charAt(i))) {
                Error = true;
            } else if (Cmyfunc.isDigit(s.charAt(i)) || s.charAt(i) == '.') {
                if (i == s.length() - 1 && s.charAt(i) == 'E') {
                    throw this.exception.set(R.string.error, i);
                }
                numMax++;
                numflag = true;
                if (numMax > 15) {
                    Error1 = true;
                } else if (s.charAt(i) == '.') {
                    numMax--;
                    dot_num++;
                    if (dot_num > 1 || s.equals(".")) {
                        Error = true;
                    } else if (rear == '.') {
                        comflag = true;
                        if (s.charAt(i) != 'e' || s.charAt(i) == 960) {
                            Error = true;
                        } else if (s.charAt(i) == 'e') {
                            if (Cmyfunc.isDigit(rear)) {
                                Error = true;
                            } else {
                                comflag = false;
                                comMax = 0;
                                if (s.charAt(i) == 'E') {
                                    if (!Cmyfunc.isOnlyDigit(rear)) {
                                        throw this.exception.set(R.string.error, i - 1);
                                    }
                                    comflag = false;
                                    comMax = 0;
                                }
                                rear = s.charAt(i);
                                if (comflag) {
                                    comMax++;
                                }
                                if (comMax <= 10) {
                                    i++;
                                } else {
                                    Error2 = true;
                                }
                            }
                        } else {
                            if (s.charAt(i) == 'E') {
                                if (!Cmyfunc.isOnlyDigit(rear)) {
                                    throw this.exception.set(R.string.error, i - 1);
                                }
                                comflag = false;
                                comMax = 0;
                            }
                            if (!Cmyfunc.isDigit(s.charAt(i)) && (rear == 'e' || rear == '!' || rear == '%' || rear == 960)) {
                                Error4 = true;
                            } else {
                                rear = s.charAt(i);
                                if (comflag) {
                                    comMax++;
                                }
                                if (comMax <= 10) {
                                    i++;
                                } else {
                                    Error2 = true;
                                }
                            }
                        }
                    } else if (s.charAt(i) == 'e') {
                        if (Cmyfunc.isDigit(rear)) {
                            Error = true;
                        } else {
                            comflag = false;
                            comMax = 0;
                            if (s.charAt(i) == 'E') {
                                if (!Cmyfunc.isOnlyDigit(rear)) {
                                    throw this.exception.set(R.string.error, i - 1);
                                }
                                comflag = false;
                                comMax = 0;
                            }
                            rear = s.charAt(i);
                            if (comflag) {
                                comMax++;
                            }
                            if (comMax <= 10) {
                                i++;
                            } else {
                                Error2 = true;
                            }
                        }
                    } else {
                        if (s.charAt(i) == 'E') {
                            if (!Cmyfunc.isOnlyDigit(rear)) {
                                throw this.exception.set(R.string.error, i - 1);
                            }
                            comflag = false;
                            comMax = 0;
                        }
                        rear = s.charAt(i);
                        if (comflag) {
                            comMax++;
                        }
                        if (comMax <= 10) {
                            i++;
                        } else {
                            Error2 = true;
                        }
                    }
                } else if (rear == '.') {
                    comflag = true;
                    Error = true;
                } else if (s.charAt(i) == 'e') {
                    if (Cmyfunc.isDigit(rear)) {
                        Error = true;
                    } else {
                        comflag = false;
                        comMax = 0;
                        if (s.charAt(i) == 'E') {
                            if (!Cmyfunc.isOnlyDigit(rear)) {
                                throw this.exception.set(R.string.error, i - 1);
                            }
                            comflag = false;
                            comMax = 0;
                        }
                        rear = s.charAt(i);
                        if (comflag) {
                            comMax++;
                        }
                        if (comMax <= 10) {
                            i++;
                        } else {
                            Error2 = true;
                        }
                    }
                } else {
                    if (s.charAt(i) == 'E') {
                        if (!Cmyfunc.isOnlyDigit(rear)) {
                            throw this.exception.set(R.string.error, i - 1);
                        }
                        comflag = false;
                        comMax = 0;
                    }
                    rear = s.charAt(i);
                    if (comflag) {
                        comMax++;
                    }
                    if (comMax <= 10) {
                        i++;
                    } else {
                        Error2 = true;
                    }
                }
            } else {
                dot_num = 0;
                comflag = false;
                numMax = 0;
                comMax = 0;
                if (s.charAt(i) == '(') {
                    param_num++;
                    if (Cmyfunc.isDigit(rear) || rear == ')' || rear == '!') {
                        Error4 = true;
                    } else {
                        if (rear == '.') {
                            throw this.exception.set(R.string.errorparen, i);
                        }
                        rear = s.charAt(i);
                    }
                } else if (s.charAt(i) == ')') {
                    comflag = false;
                    param_num--;
                    if (!Cmyfunc.isDigit(rear) && rear != '!' && rear != '%' && rear != ')' && rear != '.') {
                        if (rear == '(' || Cmyfunc.isOprator(rear)) {
                            Error5 = true;
                        } else if (rear == 247) {
                            factError14 = true;
                        } else {
                            Error = true;
                        }
                    }
                } else {
                    if (s.charAt(i) == '-') {
                        comflag = false;
                        comMax = 0;
                        opMax++;
                        opCount = i;
                        if ((i > 0 && rear == 8730) || (i > 1 && rear == '(' && s.charAt(i - 2) == 8730)) {
                            throw this.exception.set(R.string.error, this.Cursor);
                        }
                        if (!checkEnter && s.contains("log")) {
                            int log = s.indexOf("log", i - 3 > 0 ? i - 4 : 0);
                            if ((rear == '(' && log == i - 4) || (rear == 'g' && log == i - 3)) {
                                throw this.exception.set(R.string.error, this.Cursor);
                            }
                        }
                    } else if (Cmyfunc.isChar(s.charAt(i))) {
                        int tmp = i;
                        while (tmp < s.length() && Cmyfunc.isChar(s.charAt(tmp))) {
                            tmp++;
                        }
                        String sub = s.substring(i, tmp);
                        if (!sub.equals("sin") && !sub.equals("cos") && !sub.equals("tan") && !sub.equals("log") && !sub.equals("ln") && !sub.equals("abs")) {
                            throw this.exception.set(R.string.error, i);
                        }
                        comflag = false;
                        opMax++;
                        comMax = 0;
                        i += sub.length() - 1;
                        opCount = i;
                    } else if (Cmyfunc.isToken(s.charAt(i))) {
                        comflag = false;
                        if (rear == 'E') {
                            throw this.exception.set(R.string.error, i - 1);
                        }
                        if (rear == '.' && !Cmyfunc.isOpByTwo(s.charAt(i))) {
                            throw this.exception.set(R.string.error, i - 1);
                        }
                        if (s.charAt(i) == '^') {
                            if (Cmyfunc.isDigit(rear)) {
                                rear = s.charAt(i);
                            } else {
                                if (rear == 0) {
                                    throw this.exception.set(R.string.error, i - 1);
                                }
                                if (rear != 'e' && !Cmyfunc.isDigit(rear) && (this.infixStringExp.length() <= i + 1 || s.charAt(i + 1) == '(')) {
                                    int length = i + 2;
                                    if (length >= s.length()) {
                                        Error15 = true;
                                    } else if (s.charAt(length) == '2') {
                                        Error14 = true;
                                    }
                                }
                            }
                        }
                        if (s.charAt(i) == '!' && (Cmyfunc.isOprator(rear) || rear == '(' || s.length() == 1)) {
                            this.Cursor = i - 1;
                            factError13 = true;
                        } else {
                            if (s.charAt(i) == '%') {
                                if (!Cmyfunc.isDigit(rear) && rear != ')' && rear != 960 && rear != '.') {
                                    throw this.exception.set(R.string.error, i - 1);
                                }
                                if (i + 1 < s.length() && !Cmyfunc.isOprator(s.charAt(i + 1)) && s.charAt(i + 1) != ')') {
                                    throw this.exception.set(R.string.error, i);
                                }
                            }
                            if (s.charAt(i) == 8730 && (rear == ')' || Cmyfunc.isDigit(rear))) {
                                Error4 = true;
                                this.Cursor = i - 1;
                            } else {
                                if (s.charAt(i) != '!') {
                                    numMax = 0;
                                    this.Cursor = i;
                                }
                                if (Cmyfunc.isOprator(s.charAt(i))) {
                                    switch (rear) {
                                        case '(':
                                            if (s.charAt(i) != '+' && s.charAt(i) != '-') {
                                                this.Cursor = i - 1;
                                                Error5 = true;
                                            }
                                            break;
                                        case '^':
                                        case 8730:
                                            this.Cursor = i - 1;
                                            Error5 = true;
                                            break;
                                        default:
                                            if (Cmyfunc.isOprator(rear) || (Cmyfunc.isChar(rear) && rear != 'e')) {
                                                this.Cursor = i - 1;
                                                Error5 = true;
                                            }
                                            break;
                                    }
                                }
                                comflag = false;
                                opMax++;
                                opCount = i;
                                comMax = 0;
                            }
                        }
                    }
                    rear = s.charAt(i);
                }
                i++;
            }
            if (Error || param_num < 0) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            if (Error1) {
                throw this.exception.set(R.string.Error1, this.Cursor);
            }
            if (Error2) {
                throw this.exception.set(R.string.Error2, this.Cursor);
            }
            if (opMax > 20) {
                this.Cursor = opCount;
                throw this.exception.set(R.string.Error3, this.Cursor);
            }
            if (factError13) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            if (Error14) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            if (Error15) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            if (!numflag && opCount == 0 && rear != '(') {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            if (Error5) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            for (int clearparam = param_num; clearparam > 0; clearparam--) {
                this.infixStringExp.append(")");
            }
            if (Error4) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            if (!checkEnter) {
                if (Cmyfunc.isOprator(s.charAt(s.length() - 1)) || s.charAt(s.length() - 1) == '-') {
                    throw this.exception.set(R.string.Etc, this.Cursor);
                }
            } else if (Cmyfunc.isOprator(s.charAt(s.length() - 1))) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            if (factError14) {
                throw this.exception.set(R.string.error, this.Cursor);
            }
            return;
        }
        if (Error) {
            throw this.exception.set(R.string.error, this.Cursor);
        }
    }

    private void infix2postfix() {
        int postfix_n = 0;
        Stack<CToken> tokenStack = new Stack<>();
        CToken ist = new CToken();
        int[] isp = {0, 20, 18, 18, 18, 18, 18, 18, 18, 18, 18, 18, 17, 16, 16, 15, 15, 14, 13, 0};
        int[] icp = {21, 20, 18, 18, 18, 18, 18, 18, 18, 18, 18, 18, 17, 16, 16, 15, 15, 14, 13, 0};
        ist.setTokenType(token_type.EOS);
        tokenStack.push(ist);
        int infix_n = 1;
        CToken ict = this.infixTokenExp[0];
        while (true) {
            int infix_n2 = infix_n;
            if (ict.getTokenType() != token_type.EOS) {
                switch (C00001.$SwitchMap$com$sec$android$app$calculator$token_type[ict.getTokenType().ordinal()]) {
                    case 16:
                        this.postfixTokenExp[postfix_n] = ict;
                        postfix_n++;
                        break;
                    case 17:
                        CToken ist2 = tokenStack.pop();
                        while (ist2.getTokenType() != token_type.LPARAM) {
                            this.postfixTokenExp[postfix_n] = ist2;
                            ist2 = tokenStack.pop();
                            postfix_n++;
                        }
                        break;
                    default:
                        CToken ist3 = tokenStack.pop();
                        while (isp[ist3.getTokenType().ordinal()] >= icp[ict.getTokenType().ordinal()]) {
                            this.postfixTokenExp[postfix_n] = ist3;
                            ist3 = tokenStack.pop();
                            postfix_n++;
                        }
                        tokenStack.push(ist3);
                        tokenStack.push(ict);
                        break;
                }
                infix_n = infix_n2 + 1;
                ict = this.infixTokenExp[infix_n2];
            } else {
                while (!tokenStack.empty()) {
                    CToken ist4 = tokenStack.pop();
                    if (ist4.getTokenType() != token_type.EOS) {
                        this.postfixTokenExp[postfix_n] = ist4;
                        postfix_n++;
                    } else {
                        return;
                    }
                }
                return;
            }
        }
    }

    CExpression() {
        for (int i = 0; i < 256; i++) {
            this.infixTokenExp[i] = new CToken();
            this.postfixTokenExp[i] = new CToken();
        }
    }

    public void transInfixStringExp2TokenExp() {
        Int n = new Int();
        int index = 0;
        n.data = 0;
        while (n.data < this.infixStringExp.length()) {
            CToken t = getToken(n, 0);
            if (n.data == 0 && Cmyfunc.getmOrigin().length() > 0) {
                t.setTokenValue(Double.valueOf(Cmyfunc.getmTrans()).doubleValue());
            }
            if (t.getTokenType() != token_type.ENDMARKER) {
                this.infixTokenExp[index] = t;
                index++;
            }
        }
    }

    public boolean checkInputExp(StringBuilder input, boolean checkEnter) throws SyntaxException {
        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) != '\n' && input.charAt(i) != ' ' && input.charAt(i) != ',') {
                this.infixStringExp.append(input.charAt(i));
            }
        }
        checkingExpression(checkEnter);
        if (checkEnter) {
            try {
                transInfixStringExp2TokenExp();
                infix2postfix();
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

    public String evaluateExp() throws SyntaxException {
        Stack<CToken> tokenStack = new Stack<>();
        CToken t = new CToken();
        t.setTokenType(token_type.EOS);
        tokenStack.push(t);
        int n = 1;
        CToken t2 = this.postfixTokenExp[0];
        while (true) {
            int n2 = n;
            if (t2.getTokenType() != token_type.EOS) {
                switch (C00001.$SwitchMap$com$sec$android$app$calculator$token_type[t2.getTokenType().ordinal()]) {
                    case 6:
                    case 7:
                    case 8:
                    case 9:
                    case Constants.MAX_COMMA_NUM:
                    case 11:
                    case 12:
                    case 13:
                    case 14:
                    case Constants.MAX_NUM:
                        CToken token_1 = tokenStack.pop();
                        double val = evaluateByTokenOne(t2, token_1);
                        tokenStack.push(new CToken(token_type.OPERAND, val));
                        break;
                    case 16:
                        tokenStack.push(t2);
                        break;
                    default:
                        CToken token_2 = tokenStack.pop();
                        CToken token_3 = tokenStack.pop();
                        double val2 = evaluateByToken(t2, token_3, token_2);
                        tokenStack.push(new CToken(token_type.OPERAND, val2));
                        break;
                }
                n = n2 + 1;
                t2 = this.postfixTokenExp[n2];
            } else {
                this.value = tokenStack.pop().getTokenValue();
                return Double.toString(this.value);
            }
        }
    }
}