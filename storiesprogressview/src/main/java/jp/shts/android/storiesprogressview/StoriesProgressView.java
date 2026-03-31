package jp.shts.android.storiesprogressview;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StoriesProgressView extends LinearLayout {

    private final LayoutParams PROGRESS_BAR_LAYOUT_PARAM = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1);
    private final LayoutParams SPACE_LAYOUT_PARAM = new LayoutParams(5, LayoutParams.WRAP_CONTENT);

    private final List<PausableProgressBar> progressBars = new ArrayList<>();

    private int storiesCount = -1;
    private int current = 0;
    private StoriesListener storiesListener;
    boolean isComplete;

    private boolean isSkipStart;
    private boolean isReverseStart;

    public interface StoriesListener {
        void onNext();
        void onPrev();
        void onComplete();
    }

    public StoriesProgressView(Context context) {
        this(context, null);
    }

    public StoriesProgressView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public StoriesProgressView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public StoriesProgressView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context, attrs);
    }

    private void init(Context context, @Nullable AttributeSet attrs) {
        setOrientation(HORIZONTAL);
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.StoriesProgressView);
        storiesCount = typedArray.getInt(R.styleable.StoriesProgressView_progressCount, 0);
        typedArray.recycle();
        bindViews();
    }

    private void bindViews() {
        progressBars.clear();
        removeAllViews();

        for (int i = 0; i < storiesCount; i++) {
            final PausableProgressBar p = createProgressBar();
            progressBars.add(p);
            addView(p);
            if ((i + 1) < storiesCount) {
                addView(createSpace());
            }
        }
    }

    private PausableProgressBar createProgressBar() {
        PausableProgressBar p = new PausableProgressBar(getContext());
        p.setLayoutParams(PROGRESS_BAR_LAYOUT_PARAM);
        return p;
    }

    private View createSpace() {
        View v = new View(getContext());
        v.setLayoutParams(SPACE_LAYOUT_PARAM);
        return v;
    }

    public void setStoriesCount(int storiesCount) {
        this.storiesCount = storiesCount;
        bindViews();
    }

    public void setStoriesListener(StoriesListener storiesListener) {
        this.storiesListener = storiesListener;
    }

    public void startStories() {
        startStories(0);
    }

    public void startStories(final int from) {
        for (int i = 0; i < from; i++) {
            progressBars.get(i).setMaxWithoutCallback();
        }
        if (from < progressBars.size()) {
            progressBars.get(from).startProgress();
            progressBars.get(from).setCallback(new PausableProgressBar.Callback() {
                @Override
                public void onStartProgress() {
                    current = from;
                }

                @Override
                public void onFinishProgress() {
                    if (isReverseStart) {
                        isReverseStart = false;
                        if (storiesListener != null) storiesListener.onPrev();
                        if (0 <= (current - 1)) {
                            PausableProgressBar p = progressBars.get(current - 1);
                            p.setMinWithoutCallback();
                            progressBars.get(--current).startProgress();
                        } else {
                            progressBars.get(current).startProgress();
                        }
                        return;
                    }
                    int next = current + 1;
                    if (next <= (progressBars.size() - 1)) {
                        if (storiesListener != null) storiesListener.onNext();
                        progressBars.get(next).startProgress();
                    } else {
                        isComplete = true;
                        if (storiesListener != null) storiesListener.onComplete();
                    }
                    current = next;
                }
            });
        }
    }

    public void destroy() {
        for (PausableProgressBar p : progressBars) {
            p.clear();
        }
    }

    public void pause() {
        if (current < 0 || current >= progressBars.size()) return;
        progressBars.get(current).pauseProgress();
    }

    public void resume() {
        if (current < 0 || current >= progressBars.size()) return;
        progressBars.get(current).resumeProgress();
    }

    public void skip() {
        if (isComplete || current < 0 || current >= progressBars.size()) return;
        PausableProgressBar p = progressBars.get(current);
        isSkipStart = true;
        p.setMax();
    }

    public void reverse() {
        if (isComplete || current < 0 || current >= progressBars.size()) return;
        PausableProgressBar p = progressBars.get(current);
        isReverseStart = true;
        p.setMin();
    }

    public void setStoryDuration(long duration) {
        for (int i = 0; i < progressBars.size(); i++) {
            progressBars.get(i).setDuration(duration);
            progressBars.get(i).setCallback(callback(i));
        }
    }

    private PausableProgressBar.Callback callback(final int index) {
        return new PausableProgressBar.Callback() {
            @Override
            public void onStartProgress() {
                current = index;
            }

            @Override
            public void onFinishProgress() {
                if (isSkipStart) {
                    isSkipStart = false;
                    int next = index + 1;
                    if (next <= (progressBars.size() - 1)) {
                        if (storiesListener != null) storiesListener.onNext();
                        progressBars.get(next).startProgress();
                    } else {
                        isComplete = true;
                        if (storiesListener != null) storiesListener.onComplete();
                    }
                    current = next;
                    return;
                }

                if (isReverseStart) {
                    isReverseStart = false;
                    if (storiesListener != null) storiesListener.onPrev();
                    if (0 <= (index - 1)) {
                        PausableProgressBar p = progressBars.get(index - 1);
                        p.setMinWithoutCallback();
                        progressBars.get(index - 1).startProgress();
                        current = index - 1;
                    } else {
                        progressBars.get(index).startProgress();
                        current = index;
                    }
                    return;
                }

                int next = index + 1;
                if (next <= (progressBars.size() - 1)) {
                    if (storiesListener != null) storiesListener.onNext();
                    progressBars.get(next).startProgress();
                } else {
                    isComplete = true;
                    if (storiesListener != null) storiesListener.onComplete();
                }
                current = next;
            }
        };
    }
}
