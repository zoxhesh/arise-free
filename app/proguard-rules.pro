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

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * implements androidx.room.Database { *; }
-keep class * extends androidx.room.Dao { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.TypeConverters class * { *; }
-keepclassmembers class * {
    @androidx.room.ColumnInfo *;
    @androidx.room.PrimaryKey *;
    @androidx.room.ForeignKey *;
    @androidx.room.Index *;
    @androidx.room.Embedded *;
    @androidx.room.Relation *;
}

# Hilt/Dagger
-keep class dagger.** { *; }
-keep class * extends dagger.internal.Binding { *; }
-keep class * extends dagger.internal.ModuleAdapter { *; }
-keep class * extends dagger.internal.StaticInjection { *; }
-keep class * extends dagger.internal.LazyBinding { *; }
-keep class **$$InjectAdapter { *; }
-keep class **$$ModuleAdapter { *; }
-keep class **$$StaticInjection { *; }

# Kotlin
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }
-keep class kotlin.coroutines.** { *; }
-keep class kotlinx.coroutines.** { *; }
-keep class kotlinx.serialization.** { *; }

# Coroutines
-keepclassmembers class * {
    @kotlinx.coroutines.** *;
}

# Serialization
-keepclassmembers class * {
    @kotlinx.serialization.** *;
}

# Compose
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.material3.** { *; }

# Navigation
-keep class androidx.navigation.** { *; }
-keep class androidx.hilt.navigation.** { *; }

# Coil
-keep class coil.** { *; }
-keep class io.coil.** { *; }

# ExoPlayer
-keep class com.google.android.exoplayer2.** { *; }
-keep class androidx.media3.** { *; }

# Vico Charts
-keep class com.patrykvegy.vico.** { *; }

# Health Connect
-keep class androidx.health.connect.** { *; }

# WorkManager
-keep class androidx.work.** { *; }

# Ktor
-keep class io.ktor.** { *; }

# Timber
-keep class timber.log.** { *; }

# Gson
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName *;
}

# Application classes
-keep class com.arisefree.** { *; }
-keepclassmembers class com.arisefree.** { *; }

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep Serializable
-keep class * implements java.io.Serializable { *; }

# Keep @Keep annotations
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}