package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.graphics.Matrix;
import android.util.AttributeSet;
import android.view.TextureView;


/**
 * Copyright (C), 2019,
 * <p>
 * Author : D
 * CreateDate: 2019/12/16
 * Description:
 *          自定义视频渲染器，根据视频宽高动态设置视频显示范围，类似ImageView的centerCrop，用来避免视频预览的时候全屏填充导致的变形问题
 */
public class ScaleTextureView extends TextureView {
    private int mVideoWidth, mVideoHeight;
    private Matrix mMatrix;
    public ScaleTextureView(Context context) {
        super(context);
        mMatrix = getMatrix();
    }

    public ScaleTextureView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mMatrix = getMatrix();
    }

    public void setmVideoWidth(int mVideoWidth) {
        this.mVideoWidth = mVideoWidth;
    }

    public void setmVideoHeight(int mVideoHeight) {
        this.mVideoHeight = mVideoHeight;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int viewWidth = getDefaultSize(mVideoWidth, widthMeasureSpec);
        int viewHeight = getDefaultSize(mVideoHeight, heightMeasureSpec);
        setMeasuredDimension(viewWidth, viewHeight);
        float scaleX = viewWidth * 1.0f / mVideoWidth;
        float scaleY = viewHeight * 1.0f / mVideoHeight;
        float maxScale = Math.max(scaleX, scaleY);
        //中心位置
        int pivotPointX = viewWidth / 2;
        int pivotPointY = viewHeight / 2;
        //初始效果是填满View，相当于fitXY. 这里从fitXY变成centerCrop..
        mMatrix.setScale(maxScale / scaleX , maxScale / scaleY, pivotPointX, pivotPointY);
        setTransform(mMatrix);
    }
}
