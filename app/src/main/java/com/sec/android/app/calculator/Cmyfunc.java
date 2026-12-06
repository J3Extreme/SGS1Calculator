package com.sec.android.app.calculator;

class Cmyfunc {
    private static String mTrans = "";
    private static String mOrigin = "";

    Cmyfunc() {
    }

    static boolean isToken(char ch) {
        switch (ch) {
            case '\0':
            case '!':
            case '%':
            case '(':
            case ')':
            case '+':
            case '-':
            case '^':
            case 'a':
            case 'c':
            case 'g':
            case 'l':
            case 's':
            case 't':
            case 215:
            case 247:
            case 8730:
                return true;
            default:
                return false;
        }
    }

    static boolean isOprator(char ch) {
        return ch == '+' || ch == '-' || ch == 215 || ch == 247;
    }

    static boolean isOpByTwo(char ch) {
        return ch == '+' || ch == '-' || ch == 215 || ch == 247 || ch == '^' || ch == '%';
    }

    static boolean isOpByOne(char ch) {
        return ch == '!' || ch == 8730 || ch == 's' || ch == 'c' || ch == 't' || ch == 'l';
    }

    static boolean isSpace(char ch) {
        return ch == ' ';
    }

    static boolean isChar(char ch) {
        return 'a' <= ch && ch <= 'z' && ch != 'e';
    }

    static boolean isDigit(char ch) {
        return (ch >= '0' && ch <= '9') || ch == 'e' || ch == 960 || ch == 'E' || ch == ',';
    }

    static boolean isOnlyDigit(char ch) {
        return (ch >= '0' && ch <= '9') || ch == ',';
    }

    static boolean isCharSet(char ch) {
        return isChar(ch) || isToken(ch) || isSpace(ch) || isDigit(ch) || ch == '.' || ch == '-' || ch == 'E' || ch == '=' || ch == '\n' || ch == ',';
    }

    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String getmTrans() {
        return mTrans;
    }

    public static void setmTrans(String mTrans2) {
        mTrans = mTrans2;
    }

    public static void clearmTrans() {
        mTrans = "";
    }

    public static String getmOrigin() {
        return mOrigin;
    }

    public static void setmOrigin(String mOrigin2) {
        mOrigin = mOrigin2;
    }

    public static void clearmOrigin() {
        mOrigin = "";
    }
}