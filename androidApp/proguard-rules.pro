-keep,includedescriptorclasses class rommmmaha.**$$serializer { *; }
-keepclassmembers class rommmmaha.** {
    *** Companion;
}
-keepclasseswithmembers class rommmmaha.** {
    kotlinx.serialization.KSerializer serializer(...);
}
