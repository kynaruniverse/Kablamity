# Session 0 has no serialized models, Room entities/DAOs, Hilt-generated classes,
# or WorkManager workers. Do not add broad keep rules for classes that do not exist.
# When each prescribed library is introduced, verify its consumer rules in the
# minified benchmark APK and record any app-specific rules here.

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
