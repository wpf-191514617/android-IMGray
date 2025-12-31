package im.rightkinghts.ui.utils;

import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.ViewOutlineProvider;

import androidx.annotation.RequiresApi;

import im.rightkinghts.messenger.AndroidUtilities;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2020/4/9 11:26
 * @last-modify-date: 2020/4/9 11:26
 * @description:
 */
public class CornerUtil {

    private View view;
    private Path path;
    private Paint paint;
    public RectF rectF;
    public float radius, radiusLeft, radiusTop, radiusRight, radiusBottom;
    public int color;
    public float strokeWidth = AndroidUtilities.dp(2);
    private float[] conrnerDii;
    private Paint.Style paintStyle;
    private boolean clicpWithPadding;

    public CornerUtil(View view) {
        this.view = view;
        path = new Path();
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintStyle = Paint.Style.FILL;
        rectF = new RectF();
    }

    public void onDraw(Canvas canvas) {
        if (view == null || canvas == null) return;
        if (radius > 0 || (radiusLeft > 0 || radiusTop > 0 || radiusRight > 0 || radiusBottom > 0)) {
            rectF.left = clicpWithPadding ? view.getLeft() - view.getPaddingLeft() : view.getLeft();
            rectF.top = clicpWithPadding ? view.getTop() - view.getPaddingTop() : view.getTop();
            rectF.right = clicpWithPadding ? view.getRight() - view.getPaddingRight() : view.getRight();
            rectF.bottom = clicpWithPadding ? view.getBottom() - view.getPaddingBottom() : view.getBottom();
            if (radiusLeft > 0 || radiusTop > 0 || radiusRight > 0 || radiusBottom > 0) {
                if (conrnerDii == null) {
                    conrnerDii = new float[]{
                            radiusLeft, radiusLeft,
                            radiusTop, radiusTop,
                            radiusRight, radiusRight,
                            radiusBottom, radiusBottom,
                    };
                }
                path.addRoundRect(rectF, conrnerDii, Path.Direction.CCW);
            } else {
                path.addRoundRect(rectF, radius, radius, Path.Direction.CCW);
            }
            reset();
            canvas.clipPath(path);
        }
    }

    private void reset() {
        if (color != paint.getColor() || strokeWidth != paint.getStrokeWidth() || paintStyle != paint.getStyle()) {
            paint.setColor(color);
            paint.setStrokeWidth(strokeWidth);
            paint.setStyle(paintStyle);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public static void clipViewCircle(View view) {
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public static void clipViewCornerByDp(View view, final int pixel) {
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), pixel);
            }
        });
    }
}
