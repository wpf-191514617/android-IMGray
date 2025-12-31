-keepattributes Signature #范型
-keepattributes Exceptions,InnerClasses,Signature,Deprecated, SourceFile,LineNumberTable,*Annotation*,EnclosingMethod

-keep public class com.google.android.gms.* { public *; }
-keepnames @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembernames class * {
    @com.google.android.gms.common.annotation.KeepName *;
}
-keep class im.rightkinghts.messenger.* { *; }
-keep class im.rightkinghts.messenger.camera.* { *; }
-keep class im.rightkinghts.messenger.secretmedia.* { *; }
-keep class im.rightkinghts.messenger.support.* { *; }
-keep class im.rightkinghts.messenger.support.* { *; }
-keep class im.rightkinghts.messenger.time.* { *; }
-keep class im.rightkinghts.messenger.video.* { *; }
-keep class im.rightkinghts.messenger.voip.* { *; }
-keep class im.rightkinghts.sqlite.** { *; }
-keep class im.rightkinghts.tgnet.ConnectionsManager { *; }
-keep class im.rightkinghts.tgnet.NativeByteBuffer { *; }
-keep class im.rightkinghts.tgnet.RequestDelegateInternal { *; }
-keep class im.rightkinghts.tgnet.RequestTimeDelegate { *; }
-keep class im.rightkinghts.tgnet.RequestDelegate { *; }
-keep class im.rightkinghts.tgnet.QuickAckDelegate { *; }
-keep class im.rightkinghts.tgnet.WriteToSocketDelegate { *; }
-keep class com.google.android.exoplayer2.ext.** { *; }
-keep class com.google.android.exoplayer2.util.FlacStreamMetadata { *; }
-keep class com.google.android.exoplayer2.metadata.flac.PictureFrame { *; }
-keep class com.google.android.exoplayer2.decoder.SimpleOutputBuffer { *; }
#-keepclassmembers class im.rightkinghts.javaBean.** {
#    void set*(***);
#    *** get();
#}
-keep class im.rightkinghts.javaBean.** { *; }
-keep class im.rightkinghts.ui.hui.packet.bean.** { *; }
-keep class im.rightkinghts.ui.hui.transfer.bean.** { *; }
-keep class im.rightkinghts.ui.hui.wallet_public.bean.** { *; }
-keep class com.bjz.comm.net.bean.** { *; }
-keepclassmembers class im.rightkinghts.tgnet.TLApiModel { *; }
-keepclassmembers class im.rightkinghts.tgnet.TLRPCContacts$CL_userFull_v1_Bean { *; }
-keepclassmembers class im.rightkinghts.tgnet.TLRPCContacts$CL_userFull_v1_Bean.** { *; }
-keepclassmembers class im.rightkinghts.translate.RespBaiDuTrasBean { *; }
-keepclassmembers class im.rightkinghts.translate.RespBaiDuTrasBean$TransResult { *; }

# https://developers.google.com/ml-kit/known-issues#android_issues
-keep class com.google.mlkit.nl.languageid.internal.LanguageIdentificationJni { *; }

# Constant folding for resource integers may mean that a resource passed to this method appears to be unused. Keep the method to prevent this from happening.
-keep class com.google.android.exoplayer2.upstream.RawResourceDataSource {
  public static android.net.Uri buildRawResourceUri(int);
}

# Methods accessed via reflection in DefaultExtractorsFactory
-dontnote com.google.android.exoplayer2.ext.flac.FlacLibrary
-keepclassmembers class com.google.android.exoplayer2.ext.flac.FlacLibrary {

}

# Some members of this class are being accessed from native methods. Keep them unobfuscated.
-keep class com.google.android.exoplayer2.video.VideoDecoderOutputBuffer {
  *;
}

-dontnote com.google.android.exoplayer2.ext.opus.LibopusAudioRenderer
-keepclassmembers class com.google.android.exoplayer2.ext.opus.LibopusAudioRenderer {
  <init>(android.os.Handler, com.google.android.exoplayer2.audio.AudioRendererEventListener, com.google.android.exoplayer2.audio.AudioProcessor[]);
}
-dontnote com.google.android.exoplayer2.ext.flac.LibflacAudioRenderer
-keepclassmembers class com.google.android.exoplayer2.ext.flac.LibflacAudioRenderer {
  <init>(android.os.Handler, com.google.android.exoplayer2.audio.AudioRendererEventListener, com.google.android.exoplayer2.audio.AudioProcessor[]);
}
-dontnote com.google.android.exoplayer2.ext.ffmpeg.FfmpegAudioRenderer
-keepclassmembers class com.google.android.exoplayer2.ext.ffmpeg.FfmpegAudioRenderer {
  <init>(android.os.Handler, com.google.android.exoplayer2.audio.AudioRendererEventListener, com.google.android.exoplayer2.audio.AudioProcessor[]);
}

# Constructors accessed via reflection in DefaultExtractorsFactory
-dontnote com.google.android.exoplayer2.ext.flac.FlacExtractor
-keepclassmembers class com.google.android.exoplayer2.ext.flac.FlacExtractor {
  <init>();
}

# Constructors accessed via reflection in DefaultDownloaderFactory
-dontnote com.google.android.exoplayer2.source.dash.offline.DashDownloader
-keepclassmembers class com.google.android.exoplayer2.source.dash.offline.DashDownloader {
  <init>(android.net.Uri, java.util.List, com.google.android.exoplayer2.offline.DownloaderConstructorHelper);
}
-dontnote com.google.android.exoplayer2.source.hls.offline.HlsDownloader
-keepclassmembers class com.google.android.exoplayer2.source.hls.offline.HlsDownloader {
  <init>(android.net.Uri, java.util.List, com.google.android.exoplayer2.offline.DownloaderConstructorHelper);
}
-dontnote com.google.android.exoplayer2.source.smoothstreaming.offline.SsDownloader
-keepclassmembers class com.google.android.exoplayer2.source.smoothstreaming.offline.SsDownloader {
  <init>(android.net.Uri, java.util.List, com.google.android.exoplayer2.offline.DownloaderConstructorHelper);
}

# Constructors accessed via reflection in DownloadHelper
-dontnote com.google.android.exoplayer2.source.dash.DashMediaSource$Factory
-keepclasseswithmembers class com.google.android.exoplayer2.source.dash.DashMediaSource$Factory {
  <init>(com.google.android.exoplayer2.upstream.DataSource$Factory);
}
-dontnote com.google.android.exoplayer2.source.hls.HlsMediaSource$Factory
-keepclasseswithmembers class com.google.android.exoplayer2.source.hls.HlsMediaSource$Factory {
  <init>(com.google.android.exoplayer2.upstream.DataSource$Factory);
}
-dontnote com.google.android.exoplayer2.source.smoothstreaming.SsMediaSource$Factory
-keepclasseswithmembers class com.google.android.exoplayer2.source.smoothstreaming.SsMediaSource$Factory {
  <init>(com.google.android.exoplayer2.upstream.DataSource$Factory);
}


#native混淆配置
-keep class * {
    static native <methods>;
    native <methods>;
}


#枚举混淆配置
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}


#R资源文件混淆配置
-keep class **.R
-keep class **.R$* { *; }
-keep class **.R$* {
    public static <fields>;
}


#Parcelable
-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}


#Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
-keep public class * implements java.io.Serializable {*;}


-keep public class * extends android.app.Application {
   public *;
 }


# 保持Activity中与View相关方法不被混淆
-keepclassmembers class * extends android.app.Activity {
   public void *(android.view.View);
}


# 避免混淆自定义View的get/set方法和构造函数
-keep public class * extends android.view.View{
        *** get*();
        void set*(***);
        public <init>(android.content.Context);
        public <init>(android.content.Context,android.util.AttributeSet);
        public <init>(android.content.Context,android.util.AttributeSet,int);
}
-keepclasseswithmembers class * {
        public <init>(android.content.Context, android.util.AttributeSet);
        public <init>(android.content.Context, android.util.AttributeSet, int);
}


# Webview 相关不混淆
-keepclassmembers class * extends android.webkit.WebViewClient {
        public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
        public boolean *(android.webkit.WebView, java.lang.String);
}
-keepclassmembers class * extends android.webkit.WebViewClient {
        public void *(android.webkit.WebView, java.lang.String);
}


#support包不混淆
-dontwarn android.support.**
-keep class android.support.** { *; }
-keep interface android.support.** { *; }


#androidx
-dontwarn androidx.**
-keep class androidx.** { *; }
-keep interface androidx.** { *; }


#android
-dontwarn com.android.**
-keep class com.android.** { *; }
-keep interface com.android.** { *; }


#kotlin 相关
-dontwarn kotlin.**
-keep class kotlin.** { *; }
-keep interface kotlin.** { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}
-keepclasseswithmembers @kotlin.Metadata class * { *; }
-keepclassmembers class **.WhenMappings {
    <fields>;
}
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
}
#kotlinx 相关
-keep class kotlinx.** { *; }
-keep interface kotlinx.** { *; }
-dontwarn kotlinx.**
-dontnote kotlinx.serialization.SerializationKt


#jetbrains
-keep class org.jetbrains.** { *; }
-keep interface org.jetbrains.** { *; }
-dontwarn org.jetbrains.**


#javax
-dontwarn javax.**
-keep class javax.** { *; }
-keep interface javax.** { *; }


#dcloud
-dontwarn io.dcloud.**
-keep class io.dcloud.** { *; }
-keep class io.dcloud.unimp.** { *; }
-keep public class * extends io.dcloud.common.DHInterface.IReflectAble {
  public protected <methods>;
  public protected *;
}
-keep public class * extends io.dcloud.common.DHInterface.IJsInterface{
  public protected <methods>;
  public protected *;
}
-keep public class * extends io.dcloud.feature.uniapp.common.UniComponent{ *; }
-keepclasseswithmembers class io.dcloud.EntryProxy {
    <methods>;
}
-keep class * implements android.os.IInterface {
  <methods>;
}
-keepclasseswithmembers class * {
  public static java.lang.String getJsContent();
}
-keepclasseswithmembers class * {
  public static io.dcloud.share.AbsWebviewClient getWebviewClient(io.dcloud.share.ShareAuthorizeView);
}
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet, int);
}


#小程序混淆配置
-dontwarn
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontskipnonpubliclibraryclassmembers
-dontpreverify
-verbose
-keep class * implements com.taobao.weex.IWXObject { *; }
-keep public class * extends com.taobao.weex.common.WXModule { *; }
-keep public class * extends com.taobao.weex.ui.component.WXComponent { *; }


#ijkplayer混淆配置
-dontwarn tv.danmaku.ijk.media.player.**
-keep class tv.danmaku.ijk.media.player.** { *; }
-keep interface tv.danmaku.ijk.media.player.** { *; }
-keep class tv.danmaku.ijk.media.player.IjkMediaPlayer { *; }
-keep class tv.danmaku.ijk.media.player.ffmpeg.FFmpegApi { *; }
-dontwarn com.danikula.videocache.**
-keep class com.danikula.videocache.** { *; }
-keep interface com.danikula.videocache.** { *; }


#glide混淆配置
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}


#个推混淆配置
-dontwarn com.igexin.**
-keep class com.igexin.** { *; }


#华为厂商通道混淆配置
-ignorewarnings
-keepattributes *Annotation*
-keepattributes Exceptions
-keepattributes InnerClasses
-keepattributes Signature
-keepattributes SourceFile,LineNumberTable
-keep class com.hianalytics.android.** { *; }
#-keep class com.huawei.** { *; }
-keep class com.huawei.updatesdk.** { *; }
-keep class com.huawei.hms.** { *; }


#小米推送混淆配置
-keep class im.rightkinghts.ui.hui.upushchannel.XiaoMiPushMessageReceiver { *; }


#OPPO推送混淆配置
#-keep class com.heytap.** { *; }
-dontwarn com.heytap.msp.**
-keep class com.heytap.msp.** { *; }
-keep interface com.heytap.msp.** { *; }


#bugly混淆配置
-dontwarn com.tencent.bugly.**
-keep public class com.tencent.bugly.** { *; }


#声网混淆配置
-keep class io.agora.** { *; }
-keep class android.support.v8.renderscript.** { *; }
-keep class androidx.renderscript.** { *; }


#svga混淆配置
-keep class com.squareup.wire.** { *; }
-keep class com.opensource.svgaplayer.proto.** { *; }


#Gson混淆配置
-keep class sun.misc.Unsafe { *; }
-keep class com.idea.fifaalarmclock.entity.***
-keep class com.google.gson.** { *; }


#butterknife混淆配置
-keep class butterknife.** { *; }
-dontwarn butterknife.internal.**
-keep class **$$ViewBinder { *; }
-keepclasseswithmembernames class * {
    @butterknife.* <fields>;
}
-keepclasseswithmembernames class * {
    @butterknife.* <methods>;
}


#library包混淆配置
-dontwarn dc.**
-keep class dc.** { *; }
-keep interface dc.** { *; }

-dontwarn okio.**
-keep class okio.** { *; }
-keep interface okio.** { *; }

-dontwarn org.apache.**
-keep class org.apache.** { *; }
-keep interface org.apache.** { *; }

-dontwarn org.json.**
-keep class org.json.** { *; }
-keep interface org.json.** { *; }

-dontwarn org.w3c.**
-keep class org.w3c.** { *; }
-keep interface org.w3c.** { *; }

-dontwarn org.xml.**
-keep class org.xml.** { *; }
-keep interface org.xml.** { *; }

-dontwarn org.xmlpull.**
-keep class org.xmlpull.** { *; }
-keep interface org.xmlpull.** { *; }

-dontwarn org.aspectj.**
-keep class org.aspectj.** { *; }
-keep interface org.aspectj.** { *; }

-dontwarn org.intellij.**
-keep class org.intellij.** { *; }
-keep interface org.intellij.** { *; }

-dontwarn com.facebook.**
-keep class com.facebook.** { *; }
-keep interface com.facebook.** { *; }

-dontwarn com.bumptech.glide.**
-keep class com.bumptech.glide.** { *; }

-dontwarn com.alibaba.**
-keep class com.alibaba.** { *; }
-keep interface com.alibaba.** { *; }

-dontwarn com.alivc.**
-keep class com.alivc.** { *; }
-keep interface com.alivc.** { *; }

-dontwarn com.aliyun.security.yunceng.**
-keep class com.aliyun.security.yunceng.** { *; }
-keep interface com.aliyun.security.yunceng.** { *; }

-dontwarn com.aliyun.**
-keep class com.aliyun.** { *; }
-keep interface com.aliyun.** { *; }

-dontwarn com.tencent.**
-keep class com.tencent.** { *; }
-keep interface com.tencent.** { *; }

-dontwarn com.baidu.**
-keep class com.baidu.** { *; }
-keep interface com.baidu.** { *; }

-dontwarn mapsdkvi.com.gdi.bgl.android.java.**
-keep class mapsdkvi.com.gdi.bgl.android.java.** { *; }
-keep interface mapsdkvi.com.gdi.bgl.android.java.** { *; }

-dontwarn com.dmcbig.**
-keep class com.dmcbig.** { *; }
-keep interface com.dmcbig.** { *; }

-dontwarn com.taobao.weex.**
-keep class com.taobao.weex.** { *; }
-keep interface com.taobao.weex.** { *; }

-dontwarn com.taobao.gcanvas.**
-keep class com.taobao.gcanvas.** { *; }
-keep interface com.taobao.gcanvas.** { *; }

-dontwarn dagger.**
-keep class dagger.** { *;}
-keep interface dagger.** { *;}

-dontwarn dc.squareup.**
-keep class dc.squareup.** { *;}
-keep interface dc.squareup.** { *;}

-dontwarn com.dcloud.**
-keep class com.dcloud.** { *; }
-keep interface com.dcloud.** { *; }

-dontwarn com.dmcbig.**
-keep class com.dmcbig.** { *; }
-keep interface com.dmcbig.** { *; }

-dontwarn com.nostra13.**
-keep class com.nostra13.** { *; }
-keep interface com.nostra13.** { *; }

-dontwarn a.a.a.**
-keep class a.a.a.** { *; }
-keep interface a.a.a.** { *; }

-dontwarn io.src.**
-keep class io.src.** { *; }
-keep interface io.src.** { *; }

-dontwarn com.lockscreen.**
-keep class com.lockscreen.** { *; }
-keep interface com.lockscreen.** { *; }

-dontwarn com.sh.sdk.shareinstall.**
-keep class com.sh.sdk.shareinstall.** { *; }
-keep interface com.sh.sdk.shareinstall.** { *; }

-dontwarn ezy.assist.**
-keep class ezy.assist.** { *; }
-keep interface ezy.assist.** { *; }

-dontwarn developers.mobile.abt.**
-keep class developers.mobile.abt.** { *; }
-keep interface developers.mobile.abt.** { *; }

-dontwarn com.bigkoo.pickerview.**
-keep class com.bigkoo.pickerview.** { *; }
-keep interface com.bigkoo.pickerview.** { *; }

-dontwarn com.contrarywind.**
-keep class com.contrarywind.** { *; }
-keep interface com.contrarywind.** { *; }

-dontwarn com.blankj.utilcode.**
-keep class com.blankj.utilcode.** { *; }
-keep interface com.blankj.utilcode.** { *; }

-dontwarn com.coremedia.iso.**
-keep class com.coremedia.iso.** { *; }
-keep interface com.coremedia.iso.** { *; }

-dontwarn com.dmcbig.mediapicker.**
-keep class com.dmcbig.mediapicker.** { *; }
-keep interface com.dmcbig.mediapicker.** { *; }

-dontwarn com.wildma.idcardcamera.**
-keep class com.wildma.idcardcamera.** { *; }
-keep interface com.wildma.idcardcamera.** { *; }

-dontwarn com.zhy.http.okhttp.**
-keep class com.zhy.http.okhttp.** { *; }
-keep interface com.zhy.http.okhttp.** { *; }

-dontwarn io.reactivex.**
-keep class io.reactivex.** { *; }
-keep interface io.reactivex.** { *; }

-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

-dontwarn com.googlecode.mp4parser.**
-keep class com.googlecode.mp4parser.** { *; }
-keep interface com.googlecode.mp4parser.** { *; }

-dontwarn com.mp4parser.**
-keep class com.mp4parser.** { *; }
-keep interface com.mp4parser.** { *; }

-dontwarn com.gyf.barlibrary.**
-keep class com.gyf.barlibrary.** { *; }
-keep interface com.gyf.barlibrary.** { *; }

-dontwarn com.king.zxing.**
-keep class com.king.zxing.** { *; }
-keep interface com.king.zxing.** { *; }

-dontwarn com.litesuits.orm.**
-keep class com.litesuits.orm.** { *; }
-keep interface com.litesuits.orm.** { *; }

-dontwarn com.nostra13.dcloudimageloader.**
-keep class com.nostra13.dcloudimageloader.** { *; }
-keep interface com.nostra13.dcloudimageloader.** { *; }

-dontwarn com.preview.**
-keep class com.preview.** { *; }
-keep interface com.preview.** { *; }

-dontwarn com.serenegiant.**
-keep class com.serenegiant.** { *; }
-keep interface com.serenegiant.** { *; }

-dontwarn com.socks.**
-keep class com.socks.** { *; }
-keep interface com.socks.** { *; }

-dontwarn com.ta.utdid2.**
-keep class com.ta.utdid2.** { *; }
-keep interface com.ta.utdid2.** { *; }

-dontwarn com.ut.device.**
-keep class com.ut.device.** { *; }
-keep interface com.ut.device.** { *; }

-dontwarn com.wildma.idcardcamera.**
-keep class com.wildma.idcardcamera.** { *; }
-keep interface com.wildma.idcardcamera.** { *; }

-dontwarn org.webrtc.**
-keep class org.webrtc.** { *; }
-keep interface org.webrtc.** { *; }

-dontwarn com.bun.miitmdid.core.**
-keep class com.bun.miitmdid.core.** {*;}
-keep interface com.bun.miitmdid.core.** {*;}

-dontwarn com.fm.openinstall.**
-dontwarn io.openinstall.**
-keep public class com.fm.openinstall.** {*; }
-keep public interface com.fm.openinstall.** {*; }



-keep class org.webrtc.**{*;}
-keep class com.ding.rtc.**{*;}

# Don't warn about checkerframework and Kotlin annotations
-dontwarn org.checkerframework.**
-dontwarn javax.annotation.**

# Use -keep to explicitly keep any other classes shrinking would remove
#关闭优化s
-dontoptimize
#关闭混淆
#-dontobfuscate