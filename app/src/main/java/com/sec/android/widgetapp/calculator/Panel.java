package com.sec.android.widgetapp.calculator;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.Animation;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import com.sec.android.app.calculator.R;

public class Panel extends LinearLayout {
    public static final int BOTTOM = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 3;
    public static final int TOP = 0;
    private Animation.AnimationListener animationListener;
    View.OnClickListener clickListener;
    private boolean mAniEnd;
    private boolean mBringToFront;
    private Drawable mClosedHandle;
    private View mContent;
    private int mContentHeight;
    private int mContentId;
    private int mContentWidth;
    private int mDuration;
    private GestureDetector mGestureDetector;
    private PanelOnGestureListener mGestureListener;
    private View mHandle;
    private int mHandleId;
    private Interpolator mInterpolator;
    private boolean mIsShrinking;
    private boolean mLinearFlying;
    private Drawable mOpenedHandle;
    private int mOrientation;
    private int mPosition;
    private State mState;
    private float mTrackX;
    private float mTrackY;
    private float mVelocity;
    private float mWeight;
    private OnPanelListener panelListener;
    Runnable startAnimation;
    View.OnTouchListener touchListener;

    public interface OnPanelListener {
        void onPanelClicked(Panel panel);

        void onPanelClosed(Panel panel);

        void onPanelOpened(Panel panel);
    }

    private enum State {
        ABOUT_TO_ANIMATE,
        ANIMATING,
        READY,
        TRACKING,
        FLYING
    }

    public Panel(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mAniEnd = true;
        this.touchListener = new View.OnTouchListener() {
            int initX;
            int initY;
            boolean setInitialPosition;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (Panel.this.mState == State.ANIMATING) {
                    return false;
                }
                int action = event.getAction();
                if (action == 0) {
                    if (Panel.this.panelListener != null) {
                        Panel.this.panelListener.onPanelClicked(Panel.this);
                    }
                    if (Panel.this.mBringToFront) {
                        Panel.this.bringToFront();
                    }
                    this.initX = 0;
                    this.initY = 0;
                    if (Panel.this.mContent.getVisibility() == View.GONE) {
                        if (Panel.this.mOrientation == 1) {
                            this.initY = Panel.this.mPosition == 0 ? -1 : 1;
                        } else {
                            this.initX = Panel.this.mPosition == 2 ? -1 : 1;
                        }
                    }
                    this.setInitialPosition = true;
                } else {
                    if (this.setInitialPosition) {
                        this.initX *= Panel.this.mContentWidth;
                        this.initY *= Panel.this.mContentHeight;
                        Panel.this.mGestureListener.setScroll(this.initX, this.initY);
                        this.setInitialPosition = false;
                        this.initX = -this.initX;
                        this.initY = -this.initY;
                    }
                    event.offsetLocation(this.initX, this.initY);
                }
                if (!Panel.this.mGestureDetector.onTouchEvent(event) && action == 1) {
                    Panel.this.post(Panel.this.startAnimation);
                }
                return false;
            }
        };
        this.clickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Panel.this.mBringToFront) {
                    Panel.this.bringToFront();
                }
                if (Panel.this.initChange()) {
                    Panel.this.post(Panel.this.startAnimation);
                }
            }
        };
        this.startAnimation = new Runnable() {
            @Override
            public void run() {
                int calculatedDuration;
                int fromXDelta = 0;
                int toXDelta = 0;
                int fromYDelta = 0;
                int toYDelta = 0;
                if (Panel.this.mState == State.FLYING) {
                    Panel.this.mIsShrinking = (Panel.this.mPosition == 0 || Panel.this.mPosition == 2) ^ (Panel.this.mVelocity > 0.0f);
                }
                if (Panel.this.mOrientation == 1) {
                    int height = Panel.this.mContentHeight;
                    if (!Panel.this.mIsShrinking) {
                        fromYDelta = Panel.this.mPosition == 0 ? -height : height;
                    } else {
                        toYDelta = Panel.this.mPosition == 0 ? -height : height;
                    }
                    if (Panel.this.mState == State.TRACKING) {
                        if (Math.abs(Panel.this.mTrackY - fromYDelta) < Math.abs(Panel.this.mTrackY - toYDelta)) {
                            Panel.this.mIsShrinking = !Panel.this.mIsShrinking;
                            toYDelta = fromYDelta;
                        }
                        fromYDelta = (int) Panel.this.mTrackY;
                    } else if (Panel.this.mState == State.FLYING) {
                        fromYDelta = (int) Panel.this.mTrackY;
                    }
                    if (Panel.this.mState != State.FLYING || !Panel.this.mLinearFlying) {
                        calculatedDuration = (Panel.this.mDuration * Math.abs(toYDelta - fromYDelta)) / Math.max(Panel.this.mContentHeight, 1);
                    } else {
                        int calculatedDuration2 = (int) (1000.0f * Math.abs((toYDelta - fromYDelta) / Panel.this.mVelocity));
                        calculatedDuration = Math.max(calculatedDuration2, 20);
                    }
                } else {
                    int width = Panel.this.mContentWidth;
                    if (!Panel.this.mIsShrinking) {
                        fromXDelta = Panel.this.mPosition == 2 ? -width : width;
                    } else {
                        toXDelta = Panel.this.mPosition == 2 ? -width : width;
                    }
                    if (Panel.this.mState == State.TRACKING) {
                        if (Math.abs(Panel.this.mTrackX - fromXDelta) < Math.abs(Panel.this.mTrackX - toXDelta)) {
                            Panel.this.mIsShrinking = !Panel.this.mIsShrinking;
                            toXDelta = fromXDelta;
                        }
                        fromXDelta = (int) Panel.this.mTrackX;
                    } else if (Panel.this.mState == State.FLYING) {
                        fromXDelta = (int) Panel.this.mTrackX;
                    }
                    if (Panel.this.mState != State.FLYING || !Panel.this.mLinearFlying) {
                        calculatedDuration = (Panel.this.mDuration * Math.abs(toXDelta - fromXDelta)) / Math.max(Panel.this.mContentWidth, 1);
                    } else {
                        int calculatedDuration3 = (int) (1000.0f * Math.abs((toXDelta - fromXDelta) / Panel.this.mVelocity));
                        calculatedDuration = Math.max(calculatedDuration3, 20);
                    }
                }
                Panel.this.mTrackX = Panel.this.mTrackY = 0.0f;
                if (calculatedDuration == 0) {
                    Panel.this.mState = State.READY;
                    if (Panel.this.mIsShrinking) {
                        Panel.this.mContent.setVisibility(View.GONE);
                    }
                    Panel.this.postProcess();
                    return;
                }
                TranslateAnimation animation = new TranslateAnimation(fromXDelta, toXDelta, fromYDelta, toYDelta);
                animation.setDuration(calculatedDuration);
                animation.setAnimationListener(Panel.this.animationListener);
                if (Panel.this.mState != State.FLYING || !Panel.this.mLinearFlying) {
                    if (Panel.this.mInterpolator != null) {
                        animation.setInterpolator(Panel.this.mInterpolator);
                    }
                } else {
                    animation.setInterpolator(new LinearInterpolator());
                }
                Panel.this.startAnimation(animation);
            }
        };
        this.animationListener = new Animation.AnimationListener() {
            @Override
            public void onAnimationEnd(Animation animation) {
                Panel.this.mState = State.READY;
                if (Panel.this.mIsShrinking) {
                    Panel.this.mContent.setVisibility(View.GONE);
                }
                Panel.this.postProcess();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationStart(Animation animation) {
                Panel.this.mState = State.ANIMATING;
            }
        };
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.Panel);
        this.mDuration = a.getInteger(R.styleable.Panel_animationDuration, 300);
        this.mPosition = a.getInteger(R.styleable.Panel_position, 1);
        this.mLinearFlying = a.getBoolean(R.styleable.Panel_linearFlying, false);
        this.mWeight = a.getFraction(R.styleable.Panel_weight, 0, 1, 0.0f);
        if (this.mWeight < 0.0f || this.mWeight > 1.0f) {
            this.mWeight = 0.0f;
        }
        this.mOpenedHandle = a.getDrawable(R.styleable.Panel_openedHandle);
        this.mClosedHandle = a.getDrawable(R.styleable.Panel_closedHandle);
        this.mHandleId = a.getResourceId(R.styleable.Panel_handle, 0);
        RuntimeException e = this.mHandleId == 0 ? new IllegalArgumentException(a.getPositionDescription() + ": The handle attribute is required and must refer to a valid child.") : null;
        this.mContentId = a.getResourceId(R.styleable.Panel_content, 0);
        e = this.mContentId == 0 ? new IllegalArgumentException(a.getPositionDescription() + ": The content attribute is required and must refer to a valid child.") : e;
        a.recycle();
        if (e != null) {
            throw e;
        }
        this.mOrientation = (this.mPosition == 0 || this.mPosition == 1) ? 1 : 0;
        setOrientation(this.mOrientation);
        this.mState = State.READY;
        this.mGestureListener = new PanelOnGestureListener();
        this.mGestureDetector = new GestureDetector(context, this.mGestureListener);
        this.mGestureDetector.setIsLongpressEnabled(false);
        setBaselineAligned(false);
    }

    public void setOnPanelListener(OnPanelListener onPanelListener) {
        this.panelListener = onPanelListener;
    }

    public View getHandle() {
        return this.mHandle;
    }

    public View getContent() {
        return this.mContent;
    }

    public Drawable getClosedHandle() {
        return this.mClosedHandle;
    }

    public boolean setOpen(boolean open, boolean animate) {
        if (this.mState != State.READY || !(isOpen() ^ open)) {
            return false;
        }
        this.mIsShrinking = !open;
        if (animate) {
            this.mState = State.ABOUT_TO_ANIMATE;
            if (!this.mIsShrinking) {
                this.mContent.setVisibility(View.VISIBLE);
            }
            post(this.startAnimation);
        } else {
            this.mContent.setVisibility(open ? View.VISIBLE : View.GONE);
            postProcess();
        }
        return true;
    }

    public boolean isOpen() {
        return this.mContent.getVisibility() == View.VISIBLE;
    }

    public void setAniEnd(boolean start) {
        this.mAniEnd = start;
    }

    public boolean getAniEnd() {
        return this.mAniEnd;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mHandle = findViewById(this.mHandleId);
        if (this.mHandle == null) {
            String name = getResources().getResourceEntryName(this.mHandleId);
            throw new RuntimeException("Your Panel must have a child View whose id attribute is 'R.id." + name + "'");
        }
        this.mHandle.setOnTouchListener(this.touchListener);
        this.mHandle.setOnClickListener(this.clickListener);
        this.mContent = findViewById(this.mContentId);
        if (this.mContent == null) {
            String name2 = getResources().getResourceEntryName(this.mContentId);
            throw new RuntimeException("Your Panel must have a child View whose id attribute is 'R.id." + name2 + "'");
        }
        removeView(this.mHandle);
        removeView(this.mContent);
        addView((this.mPosition == 0 || this.mPosition == 2) ? this.mContent : this.mHandle);
        addView((this.mPosition == 0 || this.mPosition == 2) ? this.mHandle : this.mContent);
        if (this.mOpenedHandle != null) {
            this.mHandle.setBackgroundDrawable(this.mOpenedHandle);
        }
        this.mContent.setClickable(true);
        this.mContent.setVisibility(View.VISIBLE);
        if (this.mWeight > 0.0f) {
            ViewGroup.LayoutParams params = this.mContent.getLayoutParams();
            if (this.mOrientation == 1) {
                params.height = -1;
            } else {
                params.width = -1;
            }
            this.mContent.setLayoutParams(params);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewParent parent = getParent();
        if (parent != null && (parent instanceof FrameLayout)) {
            this.mBringToFront = true;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        View parent;
        if (this.mWeight > 0.0f && this.mContent.getVisibility() == View.VISIBLE && (parent = (View) getParent()) != null) {
            if (this.mOrientation == 1) {
                heightMeasureSpec = View.MeasureSpec.makeMeasureSpec((int) (parent.getHeight() * this.mWeight), View.MeasureSpec.EXACTLY);
            } else {
                widthMeasureSpec = View.MeasureSpec.makeMeasureSpec((int) (parent.getWidth() * this.mWeight), View.MeasureSpec.EXACTLY);
            }
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        this.mContentWidth = this.mContent.getWidth();
        this.mContentHeight = this.mContent.getHeight();
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (this.mState == State.ABOUT_TO_ANIMATE && !this.mIsShrinking) {
            int delta = this.mOrientation == 1 ? this.mContentHeight : this.mContentWidth;
            if (this.mPosition == 2 || this.mPosition == 0) {
                delta = -delta;
            }
            if (this.mOrientation == 1) {
                canvas.translate(0.0f, delta);
            } else {
                canvas.translate(delta, 0.0f);
            }
        }
        if (this.mState == State.TRACKING || this.mState == State.FLYING) {
            canvas.translate(this.mTrackX, this.mTrackY);
        }
        super.dispatchDraw(canvas);
    }

    private float ensureRange(float v, int min, int max) {
        return Math.min(Math.max(v, min), max);
    }

    public boolean initChange() {
        if (this.mState != State.READY) {
            return false;
        }
        this.mState = State.ABOUT_TO_ANIMATE;
        this.mIsShrinking = this.mContent.getVisibility() == View.VISIBLE;
        if (!this.mIsShrinking) {
            this.mContent.setVisibility(View.VISIBLE);
        }
        return true;
    }

    private void postProcess() {
        if (this.mIsShrinking && this.mClosedHandle != null) {
            this.mHandle.setBackgroundDrawable(this.mClosedHandle);
        } else if (!this.mIsShrinking && this.mOpenedHandle != null) {
            this.mHandle.setBackgroundDrawable(this.mOpenedHandle);
        }
        if (this.panelListener != null) {
            if (this.mIsShrinking) {
                this.panelListener.onPanelClosed(this);
            } else {
                this.panelListener.onPanelOpened(this);
            }
        }
    }

    class PanelOnGestureListener implements GestureDetector.OnGestureListener {
        float scrollX;
        float scrollY;

        PanelOnGestureListener() {
        }

        public void setScroll(int initScrollX, int initScrollY) {
            this.scrollX = initScrollX;
            this.scrollY = initScrollY;
        }

        @Override
        public boolean onDown(MotionEvent e) {
            this.scrollY = 0.0f;
            this.scrollX = 0.0f;
            Panel.this.initChange();
            return true;
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            Panel.this.mState = State.FLYING;
            Panel.this.mVelocity = Panel.this.mOrientation == 1 ? velocityY : velocityX;
            Panel.this.post(Panel.this.startAnimation);
            return true;
        }

        @Override
        public void onLongPress(MotionEvent e) {
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            Panel.this.mState = State.TRACKING;
            float tmpY = 0.0f;
            float tmpX = 0.0f;
            if (Panel.this.mOrientation == 1) {
                this.scrollY -= distanceY;
                tmpY = Panel.this.mPosition == 0 ? Panel.this.ensureRange(this.scrollY, -Panel.this.mContentHeight, 0) : Panel.this.ensureRange(this.scrollY, 0, Panel.this.mContentHeight);
            } else {
                this.scrollX -= distanceX;
                tmpX = Panel.this.mPosition == 2 ? Panel.this.ensureRange(this.scrollX, -Panel.this.mContentWidth, 0) : Panel.this.ensureRange(this.scrollX, 0, Panel.this.mContentWidth);
            }
            if (tmpX != Panel.this.mTrackX || tmpY != Panel.this.mTrackY) {
                Panel.this.mTrackX = tmpX;
                Panel.this.mTrackY = tmpY;
                Panel.this.invalidate();
            }
            return true;
        }

        @Override
        public void onShowPress(MotionEvent e) {
        }

        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            return false;
        }
    }
}