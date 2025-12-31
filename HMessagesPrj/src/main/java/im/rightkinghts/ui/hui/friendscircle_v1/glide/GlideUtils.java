package im.rightkinghts.ui.hui.friendscircle_v1.glide;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.RawRes;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;

import com.bjz.comm.net.utils.HttpUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.Priority;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.ImageViewTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;

import im.rightkinghts.messenger.AndroidUtilities;


/**
 * Copyright (C), 2020
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020-02-20 15:08
 * @description:
 */
@Deprecated
public class GlideUtils {
    private static GlideUtils mInstance;

    public static GlideUtils getInstance() {
        if (mInstance == null) {
            synchronized (GlideUtils.class) {
                if (mInstance == null) {
                    mInstance = new GlideUtils();
                }
            }
        }
        return mInstance;
    }


    private RequestOptions options;
    private interGetDrawable GetDrawableListener;

    public RequestOptions getOptions() {
        if (options == null) {
            options = RequestOptions
                    .priorityOf(Priority.NORMAL);
        }
        return options;
    }


    public void load(@RawRes @DrawableRes int resId, Context context, ImageView imageView, int errorResourceId) {
        load(resId, context, imageView, errorResourceId, 0);
    }

    public void load(@RawRes @DrawableRes int resId, Context context, ImageView imageView, int errorResourceId, int placeHolderResId) {
        load(resId, context, imageView, errorResourceId, placeHolderResId, getOptions());
    }

    public void load(@RawRes @DrawableRes int resId, Context context, ImageView imageView, int errorResourceId, RequestOptions requestOptions) {
        load(resId, context, imageView, errorResourceId, 0, requestOptions);
    }

    public void load(@RawRes @DrawableRes int resId, Context context, ImageView imageView, int errorResourceId, int placeHolderResId, RequestOptions requestOptions) {
        Glide.with(context)
                .applyDefaultRequestOptions(requestOptions == null ? getOptions() : requestOptions)
                .load(resId)
                .placeholder(placeHolderResId)
                .error(errorResourceId)
                .centerCrop()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    public void load(String url, Context context, ImageView imageView, int errorResourceId) {
        load(url, context, imageView, errorResourceId, 0);
    }

    public void load(String url, Context context, ImageView imageView, int errorResourceId, int placeHolderResId) {
        load(url, context, imageView, errorResourceId, placeHolderResId, getOptions());
    }

    public void load(String url, Context context, ImageView imageView, int errorResourceId, RequestOptions requestOptions) {
        load(url, context, imageView, errorResourceId, 0, requestOptions);
    }

    public void load(String url, Context context, ImageView imageView, int errorResourceId, int placeHolderResId, RequestOptions requestOptions) {
        GlideUrl glideUrl = new GlideUrl(url, new LazyHeaders.Builder()
                //.addHeader("User-Agent", HttpUtils.getInstance().getUserAgentFC())
                .build());
        Glide.with(context)
                .applyDefaultRequestOptions(requestOptions == null ? getOptions() : requestOptions)
                .load(glideUrl)
                .placeholder(placeHolderResId)
                .error(errorResourceId)
                .centerCrop()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    public void loadLocal(String localPath, Context context, ImageView imageView, int errorResourceId) {
        Glide.with(context)
                .applyDefaultRequestOptions(getOptions())
                .load(localPath)
                .error(errorResourceId)
                .centerCrop()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    public void loadNOCentercrop(String url, Context context, ImageView imageView, int errorResourceId) {
        GlideUrl glideUrl = new GlideUrl(url, new LazyHeaders.Builder()
                .addHeader("User-Agent", HttpUtils.getInstance().getUserAgentFC())
                .build());
        Glide.with(context)
                .applyDefaultRequestOptions(getOptions())
                .load(glideUrl)
                .error(errorResourceId)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    /**
     * 加载有圆角的图片
     *
     * @param context
     * @param url
     * @param imageView
     * @param errorResourceId
     * @param radius
     */
    public void loadWithRadius(Context context, String url, ImageView imageView, int errorResourceId, int radius) {
        GlideUrl glideUrl = new GlideUrl(url, new LazyHeaders.Builder()
                .addHeader("User-Agent", HttpUtils.getInstance().getUserAgentFC())
                .build());
        if (radius < 0) radius = 0;
        GlideRoundTransform glideRoundTransform = new GlideRoundTransform(AndroidUtilities.dp(radius));
        Glide.with(context)
                .load(glideUrl)
                .error(errorResourceId)
                .transform(glideRoundTransform)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    //加载圆形图片
    public void LoadCircleImg(Context context, ImageView iv, String strPath, boolean blnSkipMemoryCached, int iDefImgId) {
        int iHeight = iv.getHeight();
        int iWidth = iv.getWidth();
        RequestOptions mRequestOptions = RequestOptions.circleCropTransform()
                .skipMemoryCache(blnSkipMemoryCached) //内存缓存
                .override(iWidth, iHeight)
                .error(iDefImgId)
                .placeholder(iDefImgId);
        RequestBuilder<Bitmap> glideRequest = Glide.with(context).asBitmap();
        glideRequest.load(strPath).apply(mRequestOptions).into(new GlideCircleTransform(iv));
    }

    SimpleTarget<Drawable> simpleTarget = new SimpleTarget<Drawable>() {
        @Override
        public void onResourceReady(Drawable resource, Transition<? super Drawable> transition) {
//            imageView.setImageDrawable(resource);
            if (GetDrawableListener != null) {
                GetDrawableListener.onGetDrawable(resource);
            }
        }
    };

    public void loadDrawableFromUrl(Context context, String strUrl, interGetDrawable getDrawable) {
        GetDrawableListener = getDrawable;
        Glide.with(context)
                .load(strUrl)
                .skipMemoryCache(false)
                .into(simpleTarget);
    }

    public void setGetDrawableListener(interGetDrawable getDrawableListener) {
        GetDrawableListener = getDrawableListener;
    }

    public static class GlideCircleTransform extends ImageViewTarget<Bitmap> {

        public GlideCircleTransform(ImageView view) {
            super(view);
        }

        /**
         * 从指定路径加载的Bitmap
         *
         * @param resource
         */
        @Override
        protected void setResource(@Nullable Bitmap resource) {
            bindCircleBitmapToImageView(resource);
        }

        /**
         * onLoadFailed()和onLoadStarted调用该方法，用于设置默认的图片和异常图片
         * 设置默认图片
         *
         * @param drawable
         */
        @Override
        public void setDrawable(Drawable drawable) {
            if (drawable instanceof BitmapDrawable) {
                Bitmap bitmap1 = ((BitmapDrawable) drawable).getBitmap();
                bindCircleBitmapToImageView(bitmap1);
            } else {
                view.setImageDrawable(drawable);
            }
        }

        /**
         * 通过RoundedBitmapDrawable绘制圆形Bitmap,且加载ImageView.
         *
         * @param bitmap
         */
        private void bindCircleBitmapToImageView(Bitmap bitmap) {
            RoundedBitmapDrawable bitmapDrawable = RoundedBitmapDrawableFactory.create(view.getContext().getResources(), bitmap);
            bitmapDrawable.setCircular(true);
            view.setImageDrawable(bitmapDrawable);
        }

    }

    public interface interGetDrawable {
        void onGetDrawable(Drawable drawable);
    }
}
