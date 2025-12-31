package im.rightkinghts.ui.hviews.sliding;

import android.view.View;


/**
 * Created by Linhh on 16/5/24.
 */
public class Instrument {
    private static Instrument mInstrument;

    public static Instrument getInstance() {
        if (mInstrument == null) {
            mInstrument = new Instrument();
        }
        return mInstrument;
    }

    public float getTranslationY(View view) {
        if (view == null) {
            return 0;
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.HONEYCOMB) {
            return view.getTranslationY();
        } else {
            return view.getTranslationY();
        }
    }

    public void slidingByDelta(View view,View followView, float delta) {
        if (view == null) {
            return;
        }
        view.clearAnimation();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.HONEYCOMB) {
            view.setTranslationY(delta);
        } else {
            view.setTranslationY(delta);
        }
        if (followView == null) {
            return;
        }
        followView.clearAnimation();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.HONEYCOMB) {
            followView.setTranslationY(delta);
        } else {
            followView.setTranslationY(delta);
        }
    }

    public void slidingToY(View view, float y) {
        if (view == null) {
            return;
        }
        view.clearAnimation();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.HONEYCOMB) {
            view.setY(y);
        } else {
            view.setY(y);
        }
    }

    public void reset(View view,View followView, long duration) {
        if (view == null) {
            return;
        }
        view.clearAnimation();
        android.animation.ObjectAnimator.ofFloat(view, "translationY", 0F).setDuration(duration).start();
        if (followView == null) {
            return;
        }
        followView.clearAnimation();
        android.animation.ObjectAnimator.ofFloat(followView, "translationY", 0F).setDuration(duration).start();

    }

    public void smoothTo(View view, float y, long duration) {
        if (view == null) {
            return;
        }
        view.clearAnimation();
        android.animation.ObjectAnimator.ofFloat(view, "translationY", y).setDuration(duration).start();
    }
}
