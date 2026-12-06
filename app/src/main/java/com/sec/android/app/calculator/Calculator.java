package com.sec.android.app.calculator;

import android.app.Activity;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.text.ClipboardManager;
import android.view.ContextMenu;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import com.sec.android.widgetapp.calculator.Panel;
import java.util.Hashtable;

public class Calculator extends Activity implements View.OnTouchListener {
    private static String local_clip = "";
    private Bundle bundle;
    private ClipboardManager clipboard;
    private AudioManager mAudioManager;
    boolean mDTMFToneEnabled;
    private EditText mDisplay;
    private History mHistory;
    private EditText mHistoryScreen;
    private EventListener mListener;
    private EventHandler mLogic;
    private Panel mPanel;
    private Persist mPersist;
    private View review;
    private final int CMD_CLEAR_HISTORY = 1;
    private final int CMD_BASIC_PANEL = 2;
    private final int CMD_ADVANCED_PANEL = 3;
    private int[] bt_id = {
            R.id.bt_00, R.id.bt_01, R.id.bt_02, R.id.bt_03, R.id.bt_04,
            R.id.bt_05, R.id.bt_06, R.id.bt_07, R.id.bt_08, R.id.bt_09,
            R.id.bt_dot, R.id.bt_plusminus, R.id.bt_equal, R.id.bt_add,
            R.id.bt_sub, R.id.bt_mul, R.id.bt_div, R.id.bt_clear,
            R.id.bt_backspace, R.id.bt_parenthesis, R.id.bt_root,
            R.id.bt_persentage, R.id.bt_fact, R.id.bt_sin, R.id.bt_cos,
            R.id.bt_tan, R.id.bt_ln, R.id.bt_log, R.id.bt_1divx,
            R.id.bt_e_y, R.id.bt_x_2, R.id.bt_x_y, R.id.bt_abs,
            R.id.bt_pie, R.id.bt_e
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            this.mPersist = new Persist(this);
            this.mHistory = this.mPersist.history;
        } catch (Throwable t) {
            t.printStackTrace();
            this.mHistory = null;
        }
        this.bundle = new Bundle();
        this.mAudioManager = (AudioManager) getSystemService("audio");
        setContentView(R.layout.main);
        initControls();
        if (savedInstanceState != null) {
            int start = savedInstanceState.getInt("mStart");
            int stop = savedInstanceState.getInt("mEnd");
            this.mLogic.mEnterEnd = savedInstanceState.getBoolean("mEnterEnd");
            boolean mState = savedInstanceState.getBoolean("mPanelState");
            EditText mEdit = mState ? this.mDisplay : this.mHistoryScreen;
            if (!mState) {
                this.mPanel.getContent().setVisibility(View.GONE);
                this.mPanel.getHandle().setBackgroundDrawable(this.mPanel.getClosedHandle());
                this.mListener.onPanelClosedForConfig();
            }
            this.mLogic.setmCursorState(savedInstanceState.getBoolean("mCursorState"));
            mEdit.setCursorVisible(savedInstanceState.getBoolean("mCursorState"));
            int len = mEdit.getText().toString().length();
            if (start > len) {
                start = len;
            }
            if (stop > len) {
                stop = len;
            }
            mEdit.setSelection(start, stop);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean("mPanelState", this.mPanel.isOpen());
        outState.putBoolean("mEnterEnd", this.mLogic.isCheckResult());
        outState.putBoolean("mCursorState", this.mLogic.getmCursorState());
        this.bundle.putInt("mReview", this.review != null ? this.review.getId() : 0);
        this.bundle.putInt("mOrientation", getResources().getConfiguration().orientation);
        if (getCurrentFocus() == this.mDisplay) {
            outState.putInt("mStart", this.mLogic.getCursor(this.mDisplay, true));
            outState.putInt("mEnd", this.mLogic.getCursor(this.mDisplay, false));
        } else if (getCurrentFocus() == this.mHistoryScreen) {
            outState.putInt("mStart", this.mLogic.getCursor(this.mHistoryScreen, true));
            outState.putInt("mEnd", this.mLogic.getCursor(this.mHistoryScreen, false));
        } else {
            outState.putInt("mStart", 999999999);
            outState.putInt("mEnd", 999999999);
        }
        super.onSaveInstanceState(outState);
    }

    private void initControls() {
        this.mDisplay = (EditText) findViewById(R.id.txtCalc);
        this.mHistoryScreen = (EditText) findViewById(R.id.history);
        this.mPanel = (Panel) findViewById(R.id.bottomPanel);
        this.mListener = new EventListener();
        this.mLogic = new EventHandler(this, this.mDisplay, this.mHistoryScreen, this.mHistory);
        registerForContextMenu(this.mDisplay);
        registerForContextMenu(this.mHistoryScreen);
        this.clipboard = (ClipboardManager) getSystemService("clipboard");
        this.mListener.setHandler(this.mLogic, this.mPanel, this.mDisplay, this.mHistoryScreen, this.mHistory);
        this.mPanel.setOnPanelListener(this.mListener);
        for (int i = 0; i < this.bt_id.length; i++) {
            findViewById(this.bt_id[i]).setOnTouchListener(this);
            View vw = findViewById(R.id.bt_backspace);
            if (vw != null) {
                vw.setOnLongClickListener(this.mListener);
            }
        }
        initTrueFont();
    }

    private void initTrueFont() {
        Typeface mType = Typeface.createFromAsset(getAssets(), "fonts/Input_TouchWiz_2010304.ttf");
        this.mDisplay.setTypeface(mType);
        this.mHistoryScreen.setTypeface(mType);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (82 == keyCode && (event.isLongPress() || event.getRepeatCount() > 0)) {
            closeOptionsMenu();
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        int ringerMode;
        this.mLogic.goneCursor();
        switch (event.getAction()) {
            case 0:
                onVibrator(v);
                if (this.mDTMFToneEnabled && ((ringerMode = this.mAudioManager.getRingerMode()) != 0 || ringerMode == 1)) {
                    this.mAudioManager.playSoundEffect(5);
                }
                button_image_change(v, 1);
                this.mLogic.delst = true;
                this.review = v;
                return false;
            case 1:
                button_image_change(v, 2);
                this.mLogic.delst = false;
                this.review = v;
                this.mListener.onClick(v);
                return false;
            default:
                return false;
        }
    }

    public void onVibrator(View v) {
        v.setHapticFeedbackEnabled(true);
        v.performHapticFeedback(9);
    }

    public void button_image_change(View v, int event) {
        int[] bt_image = {0};
        if (getResources().getConfiguration().orientation == 2) {
            event += 2;
        }
        switch (event) {
            case 1:
                bt_image = new int[]{
                        R.drawable.calculator_number_00_press, R.drawable.calculator_number_01_press,
                        R.drawable.calculator_number_02_press, R.drawable.calculator_number_03_press,
                        R.drawable.calculator_number_04_press, R.drawable.calculator_number_05_press,
                        R.drawable.calculator_number_06_press, R.drawable.calculator_number_07_press,
                        R.drawable.calculator_number_08_press, R.drawable.calculator_number_09_press,
                        R.drawable.calculator_icon_dot_press, R.drawable.calculator_icon_plusminus_press,
                        R.drawable.calculator_icon_08_press, R.drawable.calculator_icon_07_press,
                        R.drawable.calculator_icon_06_press, R.drawable.calculator_icon_05_press,
                        R.drawable.calculator_icon_04_press, R.drawable.calculator_icon_03_press,
                        R.drawable.calculator_icon_02_press, R.drawable.calculator_icon_01_press
                };
                break;
            case 2:
                bt_image = new int[]{
                        R.drawable.calculator_number_00, R.drawable.calculator_number_01,
                        R.drawable.calculator_number_02, R.drawable.calculator_number_03,
                        R.drawable.calculator_number_04, R.drawable.calculator_number_05,
                        R.drawable.calculator_number_06, R.drawable.calculator_number_07,
                        R.drawable.calculator_number_08, R.drawable.calculator_number_09,
                        R.drawable.calculator_icon_dot, R.drawable.calculator_icon_plusminus,
                        R.drawable.calculator_icon_08, R.drawable.calculator_icon_07,
                        R.drawable.calculator_icon_06, R.drawable.calculator_icon_05,
                        R.drawable.calculator_icon_04, R.drawable.calculator_icon_03,
                        R.drawable.calculator_icon_02, R.drawable.calculator_icon_01
                };
                break;
            case 3:
                bt_image = new int[]{
                        R.drawable.calculator_keypad_5_4_press, R.drawable.calculator_keypad_4_4_press,
                        R.drawable.calculator_keypad_4_5_press, R.drawable.calculator_keypad_4_6_press,
                        R.drawable.calculator_keypad_3_4_press, R.drawable.calculator_keypad_3_5_press,
                        R.drawable.calculator_keypad_3_6_press, R.drawable.calculator_keypad_2_4_press,
                        R.drawable.calculator_keypad_2_5_press, R.drawable.calculator_keypad_2_6_press,
                        R.drawable.calculator_keypad_5_5_press, R.drawable.calculator_keypad_5_6_press,
                        R.drawable.calculator_keypad_5_7_press, R.drawable.calculator_keypad_3_7_press,
                        R.drawable.calculator_keypad_2_7_press, R.drawable.calculator_keypad_1_6_press,
                        R.drawable.calculator_keypad_1_5_press, R.drawable.calculator_keypad_1_4_press,
                        R.drawable.calculator_keypad_1_7_press, R.drawable.calculator_keypad_4_7_press,
                        R.drawable.calculator_keypad_1_2_press, R.drawable.calculator_keypad_1_1_press,
                        R.drawable.calculator_keypad_1_3_press, R.drawable.calculator_keypad_2_1_press,
                        R.drawable.calculator_keypad_2_2_press, R.drawable.calculator_keypad_2_3_press,
                        R.drawable.calculator_keypad_3_1_press, R.drawable.calculator_keypad_3_2_press,
                        R.drawable.calculator_keypad_3_3_press, R.drawable.calculator_keypad_4_1_press,
                        R.drawable.calculator_keypad_4_2_press, R.drawable.calculator_keypad_4_3_press,
                        R.drawable.calculator_keypad_5_1_press, R.drawable.calculator_keypad_5_2_press,
                        R.drawable.calculator_keypad_5_3_press
                };
                break;
            case 4:
                bt_image = new int[]{
                        R.drawable.calculator_keypad_5_4, R.drawable.calculator_keypad_4_4,
                        R.drawable.calculator_keypad_4_5, R.drawable.calculator_keypad_4_6,
                        R.drawable.calculator_keypad_3_4, R.drawable.calculator_keypad_3_5,
                        R.drawable.calculator_keypad_3_6, R.drawable.calculator_keypad_2_4,
                        R.drawable.calculator_keypad_2_5, R.drawable.calculator_keypad_2_6,
                        R.drawable.calculator_keypad_5_5, R.drawable.calculator_keypad_5_6,
                        R.drawable.calculator_keypad_5_7, R.drawable.calculator_keypad_3_7,
                        R.drawable.calculator_keypad_2_7, R.drawable.calculator_keypad_1_6,
                        R.drawable.calculator_keypad_1_5, R.drawable.calculator_keypad_1_4,
                        R.drawable.calculator_keypad_1_7, R.drawable.calculator_keypad_4_7,
                        R.drawable.calculator_keypad_1_2, R.drawable.calculator_keypad_1_1,
                        R.drawable.calculator_keypad_1_3, R.drawable.calculator_keypad_2_1,
                        R.drawable.calculator_keypad_2_2, R.drawable.calculator_keypad_2_3,
                        R.drawable.calculator_keypad_3_1, R.drawable.calculator_keypad_3_2,
                        R.drawable.calculator_keypad_3_3, R.drawable.calculator_keypad_4_1,
                        R.drawable.calculator_keypad_4_2, R.drawable.calculator_keypad_4_3,
                        R.drawable.calculator_keypad_5_1, R.drawable.calculator_keypad_5_2,
                        R.drawable.calculator_keypad_5_3
                };
                break;
        }
        Hashtable<Integer, Integer> ht = new Hashtable<>();
        for (int i = 0; i < bt_image.length; i++) {
            ht.put(Integer.valueOf(this.bt_id[i]), Integer.valueOf(i));
        }
        Integer sel_bt = ht.get(Integer.valueOf(v.getId()));
        if (sel_bt != null) {
            v.setBackgroundResource(bt_image[sel_bt.intValue()]);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (this.mPersist != null) {
            try {
                this.mPersist.save();
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
        if (this.clipboard.hasText()) {
            this.clipboard.setText(this.clipboard.getText().toString());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        this.mDTMFToneEnabled = Settings.System.getInt(getContentResolver(), "dtmf_tone", 1) == 1;
        int mreview = this.bundle.getInt("mReview");
        if (mreview != 0 && this.bundle.getInt("mOrientation") == getResources().getConfiguration().orientation) {
            this.review = findViewById(mreview);
            button_image_change(this.review, 2);
            this.bundle.clear();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        if (v.getId() == R.id.txtCalc || v.getId() == R.id.history) {
            EditText mV = v.getId() == R.id.txtCalc ? this.mDisplay : this.mHistoryScreen;
            this.mLogic.showCursor();
            menu.removeItem(android.R.id.paste);
            menu.removeItem(android.R.id.switchInputMethod);
            menu.removeItem(android.R.id.addToDictionary);
            menu.removeItem(android.R.id.copy);
            menu.removeItem(android.R.id.cut);
            if (v.getId() == R.id.txtCalc && mV.length() > 0) {
                menu.add(0, android.R.id.cut, 0, mV.getSelectionStart() != mV.getSelectionEnd() ? R.string.cut : R.string.cut_all);
            }
            if (mV.length() > 0) {
                menu.add(0, android.R.id.copy, 0, mV.getSelectionStart() != mV.getSelectionEnd() ? R.string.copy : R.string.copy_all);
            }
            if (v.getId() == R.id.txtCalc) {
                String local = local_clip.toString();
                String net = this.clipboard.getText().toString();
                if (local.length() > 0 && net.length() > 0 && local.equals(net)) {
                    menu.add(0, android.R.id.paste, 0, R.string.paste);
                }
            }
            super.onCreateContextMenu(menu, v, info);
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        View v = getCurrentFocus();
        if (v.getId() != R.id.txtCalc && v.getId() != R.id.history) {
            return false;
        }
        EditText mV = v.getId() == R.id.txtCalc ? this.mDisplay : this.mHistoryScreen;
        int start = this.mLogic.getCursor(mV, true);
        int end = this.mLogic.getCursor(mV, false);
        switch (item.getItemId()) {
            case android.R.id.cut:
                local_clip = start == end ? mV.getText().toString() : mV.getText().toString().substring(start, end);
                if (start == end) {
                    mV.setText("");
                } else {
                    mV.getText().replace(start, end, "");
                }
                this.clipboard.setText(local_clip);
                this.mLogic.goneCursor();
                return true;
            case android.R.id.copy:
                local_clip = start == end ? mV.getText().toString() : mV.getText().toString().substring(start, end);
                this.clipboard.setText(local_clip);
                this.mLogic.goneCursor();
                return true;
            case android.R.id.paste:
                this.mLogic.setFrontText(this.mDisplay.getText().toString());
                StringBuilder m = new StringBuilder();
                m.append(this.clipboard.getText());
                this.mLogic.mPaste = true;
                this.mLogic.insert(m);
                this.mLogic.goneCursor();
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        this.mLogic.goneCursor();
        menu.add(0, 1, 0, R.string.clear_history).setIcon(R.drawable.menu_clearhistory);
        menu.add(0, 3, 0, R.string.advanced).setIcon(R.drawable.menu_advanced);
        menu.add(0, 2, 0, R.string.basic).setIcon(R.drawable.menu_basic);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        int a;
        int b;
        int setting = Settings.System.getInt(getContentResolver(), "accelerometer_rotation", 0);
        int config = getResources().getConfiguration().orientation;
        menu.findItem(1).setVisible(this.mLogic.isDisplayScreen() || this.mLogic.isHistoryScreen());
        if (setting == 0) {
            switch (config) {
                case 1:
                    a = 3;
                    b = 2;
                    break;
                default:
                    a = 2;
                    b = 3;
                    break;
            }
            menu.findItem(a).setVisible(true);
            menu.findItem(b).setVisible(false);
        } else {
            menu.findItem(3).setVisible(false);
            menu.findItem(2).setVisible(false);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 1:
                this.mLogic.onHisClear();
                return true;
            case 2:
                setRequestedOrientation(1);
                return true;
            case 3:
                setRequestedOrientation(0);
                return true;
            default:
                return true;
        }
    }
}