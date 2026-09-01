# Keep Room entity classes (reflection-free but column fields must survive R8)
-keep class com.sidmansolution.probashirhisab.data.** { *; }

# Keep PDF generator model classes
-keep class com.sidmansolution.probashirhisab.pdf.** { *; }

# Room already ships consumer rules; these are just safety nets.
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
