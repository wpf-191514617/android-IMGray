package im.rightkinghts.messenger.utils;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

public class ImageUtils {
    /**
     * 加载圆角图片
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param iRadius                   圆角角度
     * @param blnSkipMemoryCached       是否忽略内存缓存
     * @param diskCacheStrategy         磁盘缓存类型
     * @param iPlaceholderImgId         占位图id
     * @param iErrorImgId               加载错误显示图
     */
    public static void LoadRoundedCornerImg(Context context, ImageView iv, Object object, int iRadius, boolean blnSkipMemoryCached, DiskCacheStrategy diskCacheStrategy, int iPlaceholderImgId, int iErrorImgId){
        //设置图片圆角角度
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        RoundedCorners roundedCorners = new RoundedCorners(iRadius);
        //通过RequestOptions扩展功能,override:采样率,因为ImageView就这么大,可以压缩图片,降低内存消耗
        RequestOptions options = RequestOptions.bitmapTransform(roundedCorners).override(iWidth, iHeight)
                .skipMemoryCache(blnSkipMemoryCached).diskCacheStrategy(diskCacheStrategy).placeholder(iPlaceholderImgId)
                .error(iErrorImgId);
        Glide.with(context).load(object).apply(options).into(iv);
    }

    /**
     * 加载圆角图片    除了角度图片对象等其余均默认
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param iRadius                   圆角角度
     */
    public static void LoadRoundedCornerImg(Context context, ImageView iv, Object object, int iRadius){


        RoundedCorners roundedCorners = new RoundedCorners(iRadius);
        //通过RequestOptions扩展功能,override:采样率,因为ImageView就这么大,可以压缩图片,降低内存消耗
        RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
        Glide.with(context).load(object).apply(options).into(iv);


//        GlideRoundTransform glideRoundTransform = new GlideRoundTransform(iRadius);
//        Glide.with(context)
//                .load(object)
//                .transform(glideRoundTransform)
//                .into(iv);
    }


    /**
     * 加载圆角图片     仅设置内存缓存
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param iRadius                   圆角角度
     * @param blnSkipMemoryCached       是否忽略内存缓存
     */
    public static void LoadRoundedCornerImg(Context context, ImageView iv, Object object, int iRadius, boolean blnSkipMemoryCached){
        //设置图片圆角角度
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        RoundedCorners roundedCorners = new RoundedCorners(iRadius);
        //通过RequestOptions扩展功能,override:采样率,因为ImageView就这么大,可以压缩图片,降低内存消耗
        RequestOptions options = RequestOptions.bitmapTransform(roundedCorners).skipMemoryCache(blnSkipMemoryCached).override(iWidth, iHeight);
        Glide.with(context).load(object).apply(options).into(iv);
    }

    /**
     * 加载圆角图片      仅设置磁盘缓存
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param iRadius                   圆角角度
     * @param diskCacheStrategy         磁盘缓存类型
     */
    public static void LoadRoundedCornerImg(Context context, ImageView iv, Object object, int iRadius, DiskCacheStrategy diskCacheStrategy){
        //设置图片圆角角度
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        RoundedCorners roundedCorners = new RoundedCorners(iRadius);
        //通过RequestOptions扩展功能,override:采样率,因为ImageView就这么大,可以压缩图片,降低内存消耗
        RequestOptions options = RequestOptions.bitmapTransform(roundedCorners).diskCacheStrategy(diskCacheStrategy).override(iWidth, iHeight);
        Glide.with(context).load(object).apply(options).into(iv);
    }

    /**
     * 加载圆角图片      同时设置内存和磁盘缓存
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param iRadius                   圆角角度
     * @param blnSkipMemoryCached       是否忽略内存缓存
     * @param diskCacheStrategy         磁盘缓存类型
     */
    public static void LoadRoundedCornerImg(Context context, ImageView iv, Object object, int iRadius, boolean blnSkipMemoryCached, DiskCacheStrategy diskCacheStrategy){
        //设置图片圆角角度
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        RoundedCorners roundedCorners = new RoundedCorners(iRadius);
        //通过RequestOptions扩展功能,override:采样率,因为ImageView就这么大,可以压缩图片,降低内存消耗
        RequestOptions options = RequestOptions.bitmapTransform(roundedCorners).skipMemoryCache(blnSkipMemoryCached).diskCacheStrategy(diskCacheStrategy).override(iWidth, iHeight);
        Glide.with(context).load(object).apply(options).into(iv);
    }

    /**
     * 加载圆角图片      设置占位图和加载错误显示图，如果其中某项不需要设置，可以传0
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param iRadius                   圆角角度
     * @param iPlaceholderImgId         占位图id
     * @param iErrorImgId               加载错误显示图
     */
    public static void LoadRoundedCornerImg(Context context, ImageView iv, Object object, int iRadius, int iPlaceholderImgId, int iErrorImgId){
        //设置图片圆角角度
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        RoundedCorners roundedCorners = new RoundedCorners(iRadius);
        //通过RequestOptions扩展功能,override:采样率,因为ImageView就这么大,可以压缩图片,降低内存消耗
        RequestOptions options = RequestOptions.bitmapTransform(roundedCorners).placeholder(iPlaceholderImgId).error(iErrorImgId).override(iWidth, iHeight);
        Glide.with(context).load(object).apply(options).into(iv);
    }

    /**
     * 加载正常图片
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param blnSkipMemoryCached       是否忽略内存缓存
     * @param diskCacheStrategy         磁盘缓存类型
     * @param iPlaceholderImgId         占位图id
     * @param iErrorImgId               加载错误显示图
     */
    public static void LoadNormalImg(Context context, ImageView iv, Object object, boolean blnSkipMemoryCached, DiskCacheStrategy diskCacheStrategy, int iPlaceholderImgId, int iErrorImgId){
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        Glide.with(context).load(object).apply(new RequestOptions().skipMemoryCache(blnSkipMemoryCached)
                .diskCacheStrategy(diskCacheStrategy)
                .placeholder(iPlaceholderImgId).override(iWidth, iHeight).error(iErrorImgId)).into(iv);
    }

    /**
     * 加载正常图片      glide的配置都用默认方式
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     */
    public static void LoadNormalImg(Context context, ImageView iv, Object object){
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        Glide.with(context).load(object).apply(new RequestOptions().override(iWidth, iHeight)).into(iv);
    }

    /**
     * 加载正常图片      仅设置内存缓存
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param blnSkipMemoryCached       是否忽略内存缓存
     */
    public static void LoadNormalImg(Context context, ImageView iv, Object object, boolean blnSkipMemoryCached){
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        Glide.with(context).load(object).apply(new RequestOptions().skipMemoryCache(blnSkipMemoryCached)
                .override(iWidth, iHeight)).into(iv);
    }

    /**
     * 加载正常图片      仅设置磁盘缓存
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param diskCacheStrategy         磁盘缓存类型
     */
    public static void LoadNormalImg(Context context, ImageView iv, Object object, DiskCacheStrategy diskCacheStrategy){
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        Glide.with(context).load(object).apply(new RequestOptions().diskCacheStrategy(diskCacheStrategy)
                .override(iWidth, iHeight)).into(iv);
    }

    /**
     * 加载正常图片      同时设置内存和磁盘缓存
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param blnSkipMemoryCached       是否忽略内存缓存
     * @param diskCacheStrategy         磁盘缓存类型
     */
    public static void LoadNormalImg(Context context, ImageView iv, Object object, boolean blnSkipMemoryCached, DiskCacheStrategy diskCacheStrategy){
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        Glide.with(context).load(object).apply(new RequestOptions().skipMemoryCache(blnSkipMemoryCached).diskCacheStrategy(diskCacheStrategy)
                .override(iWidth, iHeight)).into(iv);
    }

    /**
     * 加载正常图片      设置占位图和加载错误显示图，如果其中某项不需要设置，可以传0
     * @param context
     * @param iv                        imageView 对象
     * @param object                    图片对象  可以是路径、bitmap、drawable、file等
     * @param iPlaceholderImgId         占位图id
     * @param iErrorImgId               加载错误显示图
     */
    public static void LoadNormalImg(Context context, ImageView iv, Object object, int iPlaceholderImgId, int iErrorImgId){
        int iHeight = iv.getHeight();
        int iWidth  = iv.getWidth();
        Glide.with(context).load(object).apply(new RequestOptions().placeholder(iPlaceholderImgId).error(iErrorImgId)
                .override(iWidth, iHeight)).into(iv);
    }



}
