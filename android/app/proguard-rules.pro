# 代码混淆压缩比，在0~7之间
-optimizationpasses 5
# 混合时不使用大小写混合，混合后的类名为小写
-dontusemixedcaseclassnames
# 指定不去忽略非公共库的类
-dontskipnonpubliclibraryclasses
# 不作预校验，preverify是proguard的四个步骤之一，Android不须要preverify，去掉这一步可以加快混淆速度。
-dontpreverify
-verbose
# 避免混淆泛型
-keepattributes Signature

# 保留Annotation不混淆
-keepattributes *Annotation*,InnerClasses
#google推荐算法
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
# 避免混淆Annotation、内部类、泛型、匿名类
-keepattributes *Annotation*,InnerClasses,Signature,EnclosingMethod
# 重命名抛出异常时的文件名称
-renamesourcefileattribute SourceFile
# 抛出异常时保留代码行号
-keepattributes SourceFile,LineNumberTable
# 保持反射不被混淆
-keepattributes EnclosingMethod
# 处理support包
-dontnote android.support.**
-dontwarn android.support.**
# 保留继承的
-keep class android.support.** {*;}
-keep public class * extends android.support.v4.**
-keep public class * extends android.support.v7.**
-keep public class * extends android.support.annotation.**

# 保留R下面的资源
-keep class **.R$* {*;}
# 保留四大组件，自定义的Application等这些类不被混淆
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.preference.Preference
-keep public class com.android.vending.licensing.ILicensingService
-keep public class * extends android.view.View
-keepattributes Annotation
-keep public class * extends android.app.Fragment
-keep public class * extends android.app.Application
-keep public class * extends android.app.backup.BackupAgentHelper
-keep class com.android.vending.licensing.ILicensingService
-keep class android.support.v4.** { *; }
-keep class android.support.v7.** { *; }
-dontwarn android.support.v4.**
-dontwarn android.webkit.WebView

# 保留在Activity中的方法参数是view的方法，
# 这样以来咱们在layout中写的onClick就不会被影响
-keepclassmembers class * extends android.app.Activity{
    public void *(android.view.View);
}
# 对于带有回调函数的onXXEvent、**On*Listener的，不能被混淆
-keepclassmembers class * {
    void *(**On*Event);
    void *(**On*Listener);
}
# 保留本地native方法不被混淆
-keepclasseswithmembernames class * {
    native <methods>;
}

# 保留枚举类不被混淆
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# 保留Parcelable序列化类不被混淆
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# 需要序列化和反序列化的类不能被混淆(注：Java反射用到的类也不能被混淆)
-keepnames class * implements java.io.Serializable

# 保持 Serializable 序列化的类成员不被混淆
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    !private <fields>;
    !private <methods>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
#assume no side effects:删除android.util.Log输出的日志
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

#保留Keep注解的类名和方法
-keep,allowobfuscation @interface android.support.annotation.Keep
-keep @android.support.annotation.Keep class *
-keepclassmembers class * {
    @android.support.annotation.Keep *;
}
#3D 地图 V5.0.0以前：
-dontwarn com.amap.api.**
-dontwarn com.autonavi.**
-keep class com.amap.api.**{*;}
-keep class com.autonavi.**{*;}

#3D 地图 V5.0.0以后：
-keep class com.amap.api.maps.**{*;}
-keep class com.autonavi.**{*;}
-keep class com.autonavi.amap.mapcore.*{*;}
-keep class com.amap.api.trace.**{*;}

#2D地图
-keep class com.amap.api.maps2d.**{*;}
-keep class com.amap.api.mapcore2d.**{*;}

#高德地图 定位
-keep class com.loc.**{*;}
-keep class com.amap.api.location.**{*;}
-keep class com.amap.api.fence.**{*;}
-keep class com.autonavi.aps.amapapi.model.**{*;}

#高德地图 搜索
-keep class com.amap.api.services.**{*;}

#导航
-keep class com.amap.api.navi.**{*;}

# Retain generic type information for use by reflection by converters and adapters.
-keepattributes Signature

# Retain service method parameters when optimizing.
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Ignore annotation used for build tooling.
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement

# Animal Sniffer compileOnly dependency to ensure APIs are compatible with older versions of Java.
-dontwarn org.codehaus.mojo.animal_sniffer.*

# OkHttp platform used only on JVM and when Conscrypt dependency is available.
-dontwarn okhttp3.internal.platform.ConscryptPlatform

#fastjson混淆
-keepattributes Signature
-dontwarn com.alibaba.fastjson.**
-keep class com.alibaba.**{*;}
-keep class com.alibaba.fastjson.**{*; }
-keep public class com.ninstarscf.ld.model.entity.**{*;}

-keep class com.shield.**{*; }

-keep class com.sisyphe.mobile.MainApplication {*; }


-keepclasseswithmembernames class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}
-keepclasseswithmembernames class * {
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
-keepclassmembers class * {
   public <init> (org.json.JSONObject);
}
#Okio相关
-keep class sun.misc.Unsafe { *; }
-dontwarn java.nio.file.*
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn okio.**
# --------------------------------------------ARouter--------------------------------------------#
-keep public class com.alibaba.android.arouter.routes.**{*;}
-keep public class com.alibaba.android.arouter.facade.**{*;}
-keep class * implements com.alibaba.android.arouter.facade.template.ISyringe{*;}

-keep public class com.sisyphe.market.fragment.** {*;}

# 如果使用了 byType 的方式获取 Service，需添加下面规则，保护接口
-keep interface * implements com.alibaba.android.arouter.facade.template.IProvider

# 如果使用了 单类注入，即不定义接口实现 IProvider，需添加下面规则，保护实现
-keep class * implements com.alibaba.android.arouter.facade.template.IProvider

# --------------------------------------------webView--------------------------------------------#
# WebView处理，项目中没有使用到webView忽略即可
# 保持Android与JavaScript进行交互的类不被混淆
-keep class **.AndroidJavaScript { *; }
-keepclassmembers class * extends android.webkit.WebViewClient {
     public void *(android.webkit.WebView,java.lang.String,android.graphics.Bitmap);
     public boolean *(android.webkit.WebView,java.lang.String);
}
-keepclassmembers class * extends android.webkit.WebChromeClient {
     public void *(android.webkit.WebView,java.lang.String);
}

# 网络请求相关
-keep public class android.net.http.SslError

#西西弗组件项目
#使用到BaseBindingFragment的Binding反射
-keep class com.sisyphe.mobile.databinding.**{ *; }
-keep public class * extends com.sisyphe.mobile.databinding.**{ *; }

-keep class com.sisyphe.framework.databinding.**{ *; }
-keep public class * extends com.sisyphe.framework.databinding.**{ *; }

-keep class com.sisyphe.gaea.databinding.**{ *; }
-keep public class * extends com.sisyphe.gaea.databinding.**{ *; }

-keep public class * extends androidx.viewbinding.ViewBinding.**{ *; }
-keep public class * implements androidx.viewbinding.ViewBinding.**{ *; }

-keep public class * extends com.sisyphe.framework.BaseBindingActivity
-keep public class * extends com.sisyphe.framework.BaseBindingFragment

-keep class com.sisyphe.mobile.MainApplication{ *; }
#工具箱
-keep class com.sisyphe.config.**{ *; }
#请求
-keep class com.gaea.**{ *; }
#加密
-keep class com.shield.**{ *; }
#UI基础控件
-keep class com.lego.**{ *; }
#日志
-keep class com.troy.**{ *; }
#分享
-keep class com.totoro.**{ *; }
-keep class com.sisyphe.share.**{ *; }
-keep class com.sisyphe.mobile.TotoroConfig{ *; }

-keep class com.sisyphe.market.activity.view.ViewObj{ *; }
-keep class com.sisyphe.framework.utils.ViewObj{ *; }

#aliyun
-keep class com.alibaba.sdk.android.oss.** { *; }
-dontwarn okio.**
-dontwarn org.apache.commons.codec.binary.**
#HMS华为推送
-ignorewarnings
-keepattributes *Annotation*
-keepattributes Exceptions
-keepattributes InnerClasses
-keepattributes Signature
-keepattributes SourceFile,LineNumberTable
-keep class com.huawei.hianalytics.**{*;}
-keep class com.huawei.updatesdk.**{*;}
-keep class com.huawei.hms.**{*;}
#Android MultiDex
-keep class android.support.multidex.**{*;}
-keep interface android.support.multidex.**{*;}
#chucker
-dontwarn okio.**
-dontwarn retrofit2.**
#Bugly
-dontwarn com.tencent.bugly.**
-keep public class com.tencent.bugly.**{*;}
#Banner-androidx
-keep class com.ms.banner.** {*;}
#RenderScript
-dontwarn android.support.v8.renderscript.*
-keepclassmembers class android.support.v8.renderscript.RenderScript {
  native *** rsn*(...);
  native *** n*(...);
}
#AVI
-keep class com.wang.avi.** { *; }
-keep class com.wang.avi.indicators.** { *; }
#微信（wechat-sdk-android）
-keep class com.tencent.mm.opensdk.** { *; }
-keep class com.tencent.wxop.** { *; }
-keep class com.tencent.mm.sdk.** { *; }
#PictureSelector
-keep class com.luck.picture.lib.** { *; }
#PictureSelector use Camerax
-keep class com.luck.lib.camerax.** { *; }
#PictureSelector use uCrop
-dontwarn com.yalantis.ucrop**
-keep class com.yalantis.ucrop** { *; }
-keep interface com.yalantis.ucrop** { *; }
#Glide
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

#SVGAPlayer
-keep class com.squareup.wire.** { *; }
-keep class com.opensource.svgaplayer.proto.** { *; }
#DKVideoPlayer
-keep class xyz.doikki.videoplayer.** { *; }
-dontwarn xyz.doikki.videoplayer.**
#DKVideoPlayer IjkPlayer
-keep class tv.danmaku.ijk.** { *; }
-dontwarn tv.danmaku.ijk.**
#DKVideoPlayer ExoPlayer
#-keep class com.google.android.exoplayer2.** { *; }
#-dontwarn com.google.android.exoplayer2.**
##XBanner 图片轮播混淆配置
-keep class com.stx.xhb.xbanner.**{*;}
#Sina weibo
-keep public class com.sina.weibo.sdk.**{*;}
#Calendarview
-keepclasseswithmembers class * {
    public <init>(android.content.Context);
}
#OkHttp相关
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase
-keep class com.squareup.okhttp3.** { *; }
-keep interface com.squareup.okhttp3.** { *; }
-dontwarn com.squareup.okhttp3.**
#智齿Sobot
-keep class com.sobot.** {*;}
-dontwarn com.sobot.chat.**
-keep class com.sobot.chat.** { *; }
-dontwarn org.linphone.**
-keep class org.linphone.**{*;}
-dontwarn com.sobot.callsdk.**
-keep class com.sobot.callsdk.**{*;}
#TBS
-dontwarn dalvik.**
-dontwarn com.tencent.smtt.**
-keep class com.tencent.smtt.** { *; }
-keep class com.tencent.tbs.** { *; }
#ShapeBlurView
-keep class android.support.v8.renderscript.** { *; }
-keep class androidx.renderscript.** { *; }
#Geetest
-dontwarn com.geetest.deepknow.**
-keep class com.geetest.deepknow.** { *; }
-dontwarn com.geetest.mobinfo.**
-keep class com.geetest.mobinfo.** { *; }
-keep class com.geetest.** { *; }
#腾讯IM
-keep class com.tencent.imsdk.** { *; }
#AppGallery Connect AGC
-ignorewarnings
-keep class com.huawei.agconnect.** {*;}
#Eventbus
-keepattributes *Annotation*
-keepclassmembers class * {
    @org.greenrobot.eventbus.Subscribe <methods>;
}
-keep enum org.greenrobot.eventbus.ThreadMode { *; }
# If using AsyncExecutord, keep required constructor of default event used.
# Adjust the class name if a custom failure event type is used.
-keepclassmembers class org.greenrobot.eventbus.util.ThrowableFailureEvent {
    <init>(java.lang.Throwable);
}
# Accessed via reflection, avoid renaming or removal
-keep class org.greenrobot.eventbus.android.AndroidComponentsImpl
-keep class com.sobot.** {*;}
-keep class com.bumptech.glide.** {*;}

#Retrofit
# Retrofit does reflection on generic parameters. InnerClasses is required to use Signature and
# EnclosingMethod is required to use InnerClasses.
-keepattributes Signature, InnerClasses, EnclosingMethod
# Retrofit does reflection on method and parameter annotations.
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
# Keep annotation default values (e.g., retrofit2.http.Field.encoded).
-keepattributes AnnotationDefault
# Retain service method parameters when optimizing.
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
# Ignore annotation used for build tooling.
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
# Ignore JSR 305 annotations for embedding nullability information.
-dontwarn javax.annotation.**
# Guarded by a NoClassDefFoundError try/catch and only used when on the classpath.
-dontwarn kotlin.Unit
# Top-level functions that can only be used by Kotlin.
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*
# With R8 full mode, it sees no subtypes of Retrofit interfaces since they are created with a Proxy
# and replaces all potential values with null. Explicitly keeping the interfaces prevents this.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>
# Keep inherited services.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface * extends <1>
# With R8 full mode generic signatures are stripped for classes that are not
# kept. Suspend functions are wrapped in continuations where the type argument
# is used.
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
# R8 full mode strips generic signatures from return types if not kept.
-if interface * { @retrofit2.http.* public *** *(...); }
-keep,allowoptimization,allowshrinking,allowobfuscation class <3>
# With R8 full mode generic signatures are stripped for classes that are not kept.
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# ----------------------------------------------------------------------------------
# Keep all fields in classes that have a lateinit property
-keepclassmembers class * {
    @kotlin.Metadata *;
}

# Keep all Kotlin metadata annotations (necessary for reflection)
-keepattributes Kotlin*

-keep class * extends androidx.appcompat.app.AppCompatActivity {
    <fields>;
}

-keep class com.sisyphe.** extends androidx.appcompat.app.AppCompatActivity {
    <fields>;
}

-keep class com.sisyphe.** extends androidx.fragment.app.Fragment {
    <fields>;
}

# 解决混淆后使用Arout不了创建变量，失效代码如下
# @Autowired(name = Glue.productDetailDialog)
# @JvmField
-keep class com.sisyphe.** extends androidx.recyclerview.widget.RecyclerView$Adapter {
    <fields>;
}

#浏览历史-阅历控件
-keep class com.haibin.calendarview.**{ *; }

-keep class com.sisyphe.gaea.entity.CommentEntity{ *; }
-keep class com.sisyphe.im.acticitys.IMMessageBroadcast{ *; }
-keep class android.content.pm.ShortcutManager{ *; }

# JsApi
-keep public class * extends com.sisyphe.webview.api.JsApi

-keep class kotlinx.serialization.Serializable
-keep class kotlinx.android.parcel.Parcelize
-keep class kotlinx.serialization.** { *; }
-keep class kotlinx.serialization.* { *; }

#临时修复ai 历史记录不能回显问题 start---------------------
-keep class com.sisyphe.gaea.pojo.response.AiNewResponse {
    *;
}
-keep class com.sisyphe.gaea.pojo.response.AiNewResponse$PayloadDetail {
    *;
}
-keep class com.sisyphe.gaea.pojo.response.AiNewResponse$PayloadDetail$PayloadInfo {
    *;
}
-keep class com.sisyphe.gaea.pojo.response.AiNewResponse$PayloadDetail$PayloadInfo$GoodsStationInfoDTO {
    *;
}

-keep class com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse$AiSearchProductEntity$GoodsInfoEntity {
    *;
}

-keep class com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse$AiSearchProductEntity$StationInfoEntity$ProductStationLocation {
    *;
}

-keep class com.sisyphe.gaea.pojo.response.NearByShopResponse$NearByShopInfo {
    *;
}
#临时修复ai 历史记录不能回显问题 end---------------------



#修复逛店主动进入问题 start
# 保留 ActivityLifecycleCallbacks 接口及其方法
-keep interface android.app.Application$ActivityLifecycleCallbacks { *; }

# 保留 MyApplication 类及其内部类
-keep class com.sisyphe.mobile.MainApplication { *; }

# 保留 onAppForegroundListener 接口及其方法
-keep interface com.sisyphe.mobile.MainApplication$OnAppForegroundListener { *; }
-keep interface com.sisyphe.mobile.MainApplication$Companion { *; }
-keep interface com.sisyphe.mobile.activity.IndexActivity { *; }
#修复逛店主动进入问题 end



#-keep class com.sisyphe.gaea.** { *; }


## Keep MyClass and its lateinit properties
#-keep class com.sisyphe.** {
#    <fields>;
#}