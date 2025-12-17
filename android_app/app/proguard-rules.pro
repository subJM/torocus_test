# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# RxJava
-dontwarn java.util.concurrent.Flow*
-keep class io.reactivex.rxjava2.** { *; }
-dontwarn io.reactivex.rxjava2.**
# RxJava 1.x (GreenDAO 호환성)
-dontwarn rx.**
-keep class rx.** { *; }
-dontwarn rx.exceptions.**
-keep class rx.exceptions.** { *; }
-dontwarn rx.schedulers.**
-keep class rx.schedulers.** { *; }
-dontwarn rx.functions.**
-keep class rx.functions.** { *; }
# GreenDAO RxJava 지원
-keep class org.greenrobot.greendao.rx.** { *; }
-dontwarn org.greenrobot.greendao.rx.**

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}

# ZXing
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# GreenDao
-keepclassmembers class * extends org.greenrobot.greendao.AbstractDao {
public static java.lang.String TABLENAME;
}
-keep class **$Properties { *; }
-keep class org.greenrobot.greendao.** {*;}
-keepclassmembers class * extends org.greenrobot.greendao.AbstractDao {
public static void dropTable(org.greenrobot.greendao.database.Database, boolean);
public static void createTable(org.greenrobot.greendao.database.Database, boolean);
}

# SQLCipher - Enhanced rules for R8/ProGuard
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.** { *; }
-dontwarn net.sqlcipher.**
-keepclassmembers class net.sqlcipher.** { *; }
-keepclassmembers class net.sqlcipher.database.** { *; }

# SQLite Support Library
-keep class androidx.sqlite.** { *; }
-dontwarn androidx.sqlite.**

# Keep all native libraries
-keep class * {
    native <methods>;
}

# GreenDAO with SQLCipher
-keep class org.greenrobot.greendao.database.** { *; }
-keepclassmembers class * extends org.greenrobot.greendao.AbstractDao {
    public static java.lang.String TABLENAME;
    public static void dropTable(org.greenrobot.greendao.database.Database, boolean);
    public static void createTable(org.greenrobot.greendao.database.Database, boolean);
}

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Material Components
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# Model classes - Keep all model classes
-keep class com.torocus23.model.** { *; }
-keep class com.torocus23.im.model.** { *; }
-keep class com.torocus23.model.BaseInfo { *; }
-keep class com.torocus23.model.VersionBean { *; }

# Event classes
-keep class com.torocus23.model.** { *; }
-keepclassmembers class * extends org.greenrobot.eventbus.util.ThrowableFailureEvent {
    <init>(java.lang.Throwable);
}

# Keep Gson classes
-keepattributes Signature
-keepattributes *Annotation*
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.** { *; }
-keep class com.google.gson.stream.** { *; }

# Keep Parcelable
-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

# Keep Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep custom views
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(...);
    *** get*();
}

# Keep custom exceptions
-keep public class * extends java.lang.Exception

# Keep R classes
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Keep WebView JavaScript interface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep annotation default values
-keepattributes AnnotationDefault

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep InnerClasses for reflection
-keepattributes InnerClasses

# Keep EnclosingMethod for reflection
-keepattributes EnclosingMethod

# Keep Exceptions
-keepattributes Exceptions

# Keep SourceFile and LineNumberTable for stack traces
-keepattributes SourceFile,LineNumberTable

# Keep generic signatures
-keepattributes Signature

# Keep deprecated API
-keepattributes Deprecated

# Keep synthetic methods
-keepattributes Synthetic

# Keep annotations
-keepattributes *Annotation*

# Keep native method names
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# Keep custom Application class
-keep class com.torocus23.base.MyApplication { *; }

# Keep all classes in im package (chat related)
-keep class com.torocus23.im.** { *; }

# Keep WebSocket related classes
-keep class com.torocus23.webscoket.** { *; }

# Keep push notification classes
-keep class com.torocus23.push.** { *; }

# Keep network classes
-keep class com.torocus23.network.** { *; }

# Keep util classes
-keep class com.torocus23.util.** { *; }

# Keep activity classes
-keep class com.torocus23.activitys.** { *; }

# Keep fragment classes
-keep class com.torocus23.fragments.** { *; }

# Keep adapter classes
-keep class com.torocus23.im.adapter.** { *; }

# Keep all classes with @Keep annotation
-keep @androidx.annotation.Keep class *
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Keep all native method names and signatures
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep all classes that have native methods
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# Keep all classes in the base package
-keep class com.torocus23.base.** { *; }

# Keep all classes in the model package
-keep class com.torocus23.model.** { *; }

# Keep all classes in the im.model package
-keep class com.torocus23.im.model.** { *; }

# Keep all classes in the im.activitys package
-keep class com.torocus23.im.activitys.** { *; }

# Keep all classes in the im.adapter package
-keep class com.torocus23.im.adapter.** { *; }

# Keep all classes in the webscoket package
-keep class com.torocus23.webscoket.** { *; }

# Keep all classes in the push package
-keep class com.torocus23.push.** { *; }

# Keep all classes in the network package
-keep class com.torocus23.network.** { *; }

# Keep all classes in the util package
-keep class com.torocus23.util.** { *; }

# Keep all classes in the activitys package
-keep class com.torocus23.activitys.** { *; }

# Keep all classes in the fragments package
-keep class com.torocus23.fragments.** { *; }

# Keep all classes in the im package
-keep class com.torocus23.im.** { *; }

# Keep all classes in the base package
-keep class com.torocus23.base.** { *; }

# Keep all classes in the model package
-keep class com.torocus23.model.** { *; }

# Keep all classes in the im.model package
-keep class com.torocus23.im.model.** { *; }

# Keep all classes in the im.activitys package
-keep class com.torocus23.im.activitys.** { *; }

# Keep all classes in the im.adapter package
-keep class com.torocus23.im.adapter.** { *; }

# Keep all classes in the webscoket package
-keep class com.torocus23.webscoket.** { *; }

# Keep all classes in the push package
-keep class com.torocus23.push.** { *; }

# Keep all classes in the network package
-keep class com.torocus23.network.** { *; }

# Keep all classes in the util package
-keep class com.torocus23.util.** { *; }

# Keep all classes in the activitys package
-keep class com.torocus23.activitys.** { *; }

# Keep all classes in the fragments package
-keep class com.torocus23.fragments.** { *; }

# Keep all classes in the im package
-keep class com.torocus23.im.** { *; }

# Keep all classes in the base package
-keep class com.torocus23.base.** { *; }

# Keep all classes in the model package
-keep class com.torocus23.model.** { *; }

# Keep all classes in the im.model package
-keep class com.torocus23.im.model.** { *; }

# Keep all classes in the im.activitys package
-keep class com.torocus23.im.activitys.** { *; }

# Keep all classes in the im.adapter package
-keep class com.torocus23.im.adapter.** { *; }

# Keep all classes in the webscoket package
-keep class com.torocus23.webscoket.** { *; }

# Keep all classes in the push package
-keep class com.torocus23.push.** { *; }

# Keep all classes in the network package
-keep class com.torocus23.network.** { *; }

# Keep all classes in the util package
-keep class com.torocus23.util.** { *; }

# Keep all classes in the activitys package
-keep class com.torocus23.activitys.** { *; }

# Keep all classes in the fragments package
-keep class com.torocus23.fragments.** { *; }

# Keep all classes in the im package
-keep class com.torocus23.im.** { *; }

# Keep all classes in the base package
-keep class com.torocus23.base.** { *; }

# Keep all classes in the model package
-keep class com.torocus23.model.** { *; }

# Keep all classes in the im.model package
-keep class com.torocus23.im.model.** { *; }

# Keep all classes in the im.activitys package
-keep class com.torocus23.im.activitys.** { *; }

# Keep all classes in the im.adapter package
-keep class com.torocus23.im.adapter.** { *; }

# Keep all classes in the webscoket package
-keep class com.torocus23.webscoket.** { *; }

# Keep all classes in the push package
-keep class com.torocus23.push.** { *; }

# Keep all classes in the network package
-keep class com.torocus23.network.** { *; }

# Keep all classes in the util package
-keep class com.torocus23.util.** { *; }

# Keep all classes in the activitys package
-keep class com.torocus23.activitys.** { *; }

# Keep all classes in the fragments package
-keep class com.torocus23.fragments.** { *; }

# Keep all classes in the im package
-keep class com.torocus23.im.** { *; }
