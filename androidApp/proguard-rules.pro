-keep,includedescriptorclasses class rommmmaha.**$$serializer { *; }
-keepclassmembers class rommmmaha.** {
    *** Companion;
}
-keepclasseswithmembers class rommmmaha.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep class * extends androidx.room3.RoomDatabase { <init>(); }
