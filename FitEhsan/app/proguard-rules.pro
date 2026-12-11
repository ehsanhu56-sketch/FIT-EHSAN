# FIT EHSAN release rules
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Kotlin coroutines
-dontwarn kotlinx.coroutines.**

# Keep stack traces readable
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
