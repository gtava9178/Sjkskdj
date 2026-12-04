# Add project specific ProGuard rules here.
-keep class com.google.firebase.** { *; }
-keep class org.webrtc.** { *; }
-dontwarn org.webrtc.**
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
