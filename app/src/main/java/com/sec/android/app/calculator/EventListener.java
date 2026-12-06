package com.sec.android.app.calculator;

import android.content.Context;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.TranslateAnimation;
import android.widget.EditText;
import com.sec.android.widgetapp.calculator.Panel;

class EventListener implements View.OnClickListener, View.OnLongClickListener, Panel.OnPanelListener {
    private static String disText;
    int equal;
    Context mContext;
    EditText mDisplay;
    EventHandler mHandler;
    EditText mHisScreen;
    History mHistory;
    Panel mPanel;
    boolean mCheck = false;
    boolean mdisCheck = false;
    int[] historyCount = new int[10];

    private StringBuilder f3sb = new StringBuilder();
    private Animation.AnimationListener animationUp = new Animation.AnimationListener() {
        @Override
        public void onAnimationEnd(Animation animation) {
            EventListener.this.mDisplay.setVisibility(View.VISIBLE);
            EventListener.this.mHisScreen.setVisibility(View.GONE);
            EventListener.this.mPanel.setAniEnd(true);
        }

        @Override
        public void onAnimationRepeat(Animation animation) {
        }

        @Override
        public void onAnimationStart(Animation animation) {
        }
    };

    EventListener() {
    }

    void setHandler(EventHandler handler, Panel panelSwitcher, EditText display, EditText hisscr, History history) {
        this.mHandler = handler;
        this.mPanel = panelSwitcher;
        this.mHistory = history;
        this.mHisScreen = hisscr;
        this.mDisplay = display;
        this.mDisplay.setRawInputType(0);
        this.mHisScreen.setRawInputType(0);
    }

    @Override
    public boolean onLongClick(View view) {
        int id = view.getId();
        if (id != R.id.bt_backspace) {
            return false;
        }
        this.mHandler.handler.sendEmptyMessage(0);
        return true;
    }

    private void clearSB() {
        int len = this.f3sb.length();
        if (len != 0) {
            this.f3sb.delete(0, len);
        }
    }

    @Override
    public void onClick(View view) {
        this.mHandler.setFrontText(this.mHandler.getText());
        int id = view.getId();
        if (id == R.id.bt_clear) {
            this.mHandler.onClear();
        } else if (id == R.id.bt_div) {
            this.f3sb.append("÷");
        } else if (id == R.id.bt_mul) {
            this.f3sb.append("×");
        } else if (id == R.id.bt_backspace) {
            this.mHandler.onBackspace();
        } else if (id == R.id.bt_07) {
            this.f3sb.append("7");
        } else if (id == R.id.bt_08) {
            this.f3sb.append("8");
        } else if (id == R.id.bt_09) {
            this.f3sb.append("9");
        } else if (id == R.id.bt_sub) {
            this.f3sb.append("-");
        } else if (id == R.id.bt_04) {
            this.f3sb.append("4");
        } else if (id == R.id.bt_05) {
            this.f3sb.append("5");
        } else if (id == R.id.bt_06) {
            this.f3sb.append("6");
        } else if (id == R.id.bt_add) {
            this.f3sb.append("+");
        } else if (id == R.id.bt_01) {
            this.f3sb.append("1");
        } else if (id == R.id.bt_02) {
            this.f3sb.append("2");
        } else if (id == R.id.bt_03) {
            this.f3sb.append("3");
        } else if (id == R.id.bt_parenthesis) {
            this.mHandler.onParenthesis();
        } else if (id == R.id.bt_00) {
            this.f3sb.append("0");
        } else if (id == R.id.bt_dot) {
            this.mHandler.onDecimal();
        } else if (id == R.id.bt_plusminus) {
            this.mHandler.onPlusMinus();
        } else if (id == R.id.bt_equal) {
            this.mHandler.onEnter();
        } else if (id == R.id.bt_root) {
            this.f3sb.append("√(");
        } else if (id == R.id.bt_persentage) {
            this.f3sb.append("%");
        } else if (id == R.id.bt_fact) {
            this.f3sb.append("!");
        } else if (id == R.id.bt_sin) {
            this.f3sb.append("sin(");
        } else if (id == R.id.bt_log) {
            this.f3sb.append("log(");
        } else if (id == R.id.bt_cos) {
            this.f3sb.append("cos(");
        } else if (id == R.id.bt_ln) {
            this.f3sb.append("ln(");
        } else if (id == R.id.bt_tan) {
            this.f3sb.append("tan(");
        } else if (id == R.id.bt_1divx) {
            this.mHandler.onFraction();
        } else if (id == R.id.bt_e_y) {
            this.f3sb.append("e^(");
        } else if (id == R.id.bt_x_2) {
            this.f3sb.append("^(2)");
        } else if (id == R.id.bt_x_y) {
            this.f3sb.append("^(");
        } else if (id == R.id.bt_abs) {
            this.mHandler.onAbs();
        } else if (id == R.id.bt_pie) {
            this.f3sb.append("π");
        } else if (id == R.id.bt_e) {
            this.f3sb.append("e");
        }
        if (this.f3sb.length() > 0) {
            this.mHandler.insert(this.f3sb);
        }
        clearSB();
        this.mDisplay.setSelection(this.mHandler.getTextLength());
    }

    @Override
    public void onPanelClosed(Panel panel) {
        this.mHandler.goneCursor();
        this.mHisScreen.setText("");
        disText = this.mDisplay.getText().toString();
        String dText = disText.replace("\n", "");
        this.equal = dText.indexOf("=");
        int start = 0;
        if (dText.length() != 0) {
            if (this.mHistory.mPos == 10) {
                start = 1;
            }
            if (this.mHandler.isCheckResult()) {
                dText = "";
            } else if (this.equal != -1) {
                dText = dText.substring(0, this.equal);
            }
        } else {
            dText = "";
        }
        this.mDisplay.setVisibility(View.GONE);
        StringBuilder s = new StringBuilder();
        int i = start;
        while (i < this.mHistory.mPos) {
            s.append(this.mHistory.current(i).getBase());
            s.append("\n=");
            s.append(this.mHistory.current(i).getEdited());
            s.append(i == this.mHistory.mPos - 1 ? "" : "\n\n");
            i++;
        }
        if (dText.length() != 0) {
            s.append(s.length() == 0 ? "" : "\n\n");
            s.append(dText);
        }
        this.mHisScreen.setText(this.mHandler.changeColor(s));
        this.mHisScreen.setVisibility(View.VISIBLE);
        initAni(true);
        int cursor = this.mHisScreen.getText().length();
        this.mHisScreen.setSelection(cursor == 0 ? 0 : cursor);
        this.mHisScreen.requestFocus();
    }

    public void onPanelClosedForConfig() {
        this.mHandler.goneCursor();
        String dText = this.mDisplay.getText().toString().replace("\n", "");
        this.equal = dText.indexOf("=");
        int start = 0;
        if (dText.length() != 0) {
            if (this.mHistory.mPos == 10) {
                start = 1;
            }
            if (this.mHandler.isCheckResult()) {
                dText = "";
            } else if (this.equal != -1) {
                dText = dText.substring(0, this.equal);
            }
        } else {
            dText = "";
        }
        this.mDisplay.setVisibility(View.GONE);
        this.mHisScreen.setText("");
        StringBuilder s = new StringBuilder();
        int i = start;
        while (i < this.mHistory.mPos) {
            s.append(this.mHistory.current(i).getBase());
            s.append("\n=");
            s.append(this.mHistory.current(i).getEdited());
            s.append(i == this.mHistory.mPos - 1 ? "" : "\n\n");
            i++;
        }
        if (dText.length() != 0) {
            String magin = s.length() == 0 ? "" : "\n\n";
            s.append(magin);
            s.append(dText);
        }
        this.mHisScreen.setText(this.mHandler.changeColor(s));
        this.mHisScreen.setVisibility(View.VISIBLE);
        initAni(true);
        int cursor = this.mHisScreen.getText().length();
        this.mHisScreen.setSelection(cursor == 0 ? 0 : cursor);
        this.mHisScreen.requestFocus();
    }

    @Override
    public void onPanelOpened(Panel panel) {
        this.mHandler.goneCursor();
        this.mDisplay.setSelection(this.mDisplay.getText().length());
    }

    @Override
    public void onPanelClicked(Panel panel) {
        if (!this.mPanel.isOpen()) {
            this.mPanel.setAniEnd(false);
            initAni(false);
        }
    }

    public void initAni(boolean in) {
        AnimationSet set = new AnimationSet(true);
        float fr = 0.0f;
        float to = 0.0f;
        if (in) {
            fr = -1.0f;
        } else {
            to = -1.0f;
        }
        Animation animation = new TranslateAnimation(1, 0.0f, 1, 0.0f, 1, fr, 1, to);
        animation.setDuration(700L);
        set.addAnimation(animation);
        if (!in) {
            animation.setAnimationListener(this.animationUp);
        }
        this.mHisScreen.setAnimation(animation);
    }
}