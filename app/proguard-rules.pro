# stub classes are reached by name from stage 2, keep them
-keep class com.btspam.Stub { *; }
-keep class com.btspam.App { *; }
-keep class com.btspam.Launch { *; }
-keepclassmembers class * extends android.app.Activity { *; }

# nothing to rename in the stub; stage 2 is loaded by class name
-dontobfuscate
-adaptclassstrings
-dontwarn org.json.**
