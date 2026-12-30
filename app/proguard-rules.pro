# Kablamity R8 rules. Verified by the R8 smoke panel on the benchmark build (spec 2.3 rule 2).
# Do NOT blanket-keep app classes — the smoke check must exercise real shrinking (EC-100).

-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- kotlinx.serialization: official recommended rules (R8 full mode) ---
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class ** {
    public static ** INSTANCE;
}
-keepclassmembers class <1> {
    public static <1> INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

# --- Room: consumer rules ship with the AAR; belt-and-braces for name-based _Impl lookup ---
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# --- WorkManager: reflective Worker instantiation ---
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# --- Hilt/Dagger: consumer rules ship with the artifacts; verified by the smoke check ---