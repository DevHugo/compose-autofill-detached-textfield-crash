

emulator-5554primaryÜ
ò
DetachedAutofillCrashTestcom.example.reproducer-autofillTap_afterTextFieldDetached_crashesApp2ÎÂ⁄–¿◊ıÈ:Â⁄–¿˙¶ΩB
emulator-5554primaryä
µjava.lang.AssertionError: CRASH REPRODUCED: IllegalStateException "LayoutNode should be attached to an owner"
The app process died after tapping AUTOFILL on a detached TextField.
Fix: guard requestAutofill() with an isAttached check before calling requireOwner().
at org.junit.Assert.fail(Assert.java:89)
at com.example.reproducer.DetachedAutofillCrashTest.autofillTap_afterTextFieldDetached_crashesApp(DetachedAutofillCrashTest.kt:110)
java.lang.AssertionErrorµjava.lang.AssertionError: CRASH REPRODUCED: IllegalStateException "LayoutNode should be attached to an owner"
The app process died after tapping AUTOFILL on a detached TextField.
Fix: guard requestAutofill() with an isAttached check before calling requireOwner().
at org.junit.Assert.fail(Assert.java:89)
at com.example.reproducer.DetachedAutofillCrashTest.autofillTap_afterTextFieldDetached_crashesApp(DetachedAutofillCrashTest.kt:110)
"ı

logcatandroidﬂ
‹/private/tmp/reproducer/app/build/outputs/androidTest-results/connected/debug/Small_Phone_-_Android_8(AVD) - 8.0.0/logcat-com.example.reproducer.DetachedAutofillCrashTest-autofillTap_afterTextFieldDetached_crashesApp.txt"ü

device-infoandroidÑ
Å/private/tmp/reproducer/app/build/outputs/androidTest-results/connected/debug/Small_Phone_-_Android_8(AVD) - 8.0.0/device-info.pb"û

device-info.meminfoandroid|
z/private/tmp/reproducer/app/build/outputs/androidTest-results/connected/debug/Small_Phone_-_Android_8(AVD) - 8.0.0/meminfo"û

device-info.cpuinfoandroid|
z/private/tmp/reproducer/app/build/outputs/androidTest-results/connected/debug/Small_Phone_-_Android_8(AVD) - 8.0.0/cpuinfo*Ñ
c
test-results.logOcom.google.testing.platform.runtime.android.driver.AndroidInstrumentationDriveré
ã/private/tmp/reproducer/app/build/outputs/androidTest-results/connected/debug/Small_Phone_-_Android_8(AVD) - 8.0.0/testlog/test-results.log 2
text/plain