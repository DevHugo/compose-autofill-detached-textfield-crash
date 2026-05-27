package com.example.reproducer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.KeyEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Reproduces: IllegalStateException "LayoutNode should be attached to an owner"
 *
 * Pure real-gesture test — no reflection, no mocking.
 *
 * App-owned views (email field, Navigate Away button) are located via text/content-desc.
 *
 * The floating ActionMode toolbar on API 26 is in a system PopupWindow that lives
 * outside the app process. UiAutomator's findObject/By.text cannot reach it even
 * when the item is visually present — uiautomator dump confirms the node is absent
 * from the accessibility tree. We therefore:
 *   1. Attempt By.text("AUTOFILL") lookup (works on some API levels / OEM skins).
 *   2. Fall back to a confirmed screen coordinate when the lookup returns null.
 *
 * Toolbar layout confirmed from screenshots (720×1280 emulator):
 *   PASTE(210,489) | SELECT ALL(374,489) | AUTOFILL(557,489)
 *
 * Sequence:
 *   1. Launch app, tap field → collapsed cursor
 *   2. KEYCODE_ESCAPE → keyboard dismissed
 *   3. Long-press cursor handle at (400,625) → PASTE|SELECT ALL|AUTOFILL toolbar
 *   4. Tap Navigate Away (field detaches, LayoutNode removed from composition)
 *   5. Tap AUTOFILL in the still-visible toolbar
 *   → IllegalStateException: LayoutNode should be attached to an owner
 */
@RunWith(AndroidJUnit4::class)
class DetachedAutofillCrashTest {

    @Test
    fun autofillTap_afterTextFieldDetached_crashesApp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val context = instrumentation.targetContext
        enableStubAutofillService()

        val pkg = context.packageName

        // Launch activity
        val intent = Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName(context, MainActivity::class.java)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        context.startActivity(intent)
        device.wait(Until.hasObject(By.text("user@example.com")), 8_000)
            ?: run { fail("Reproducer activity did not start"); return }
        device.waitForIdle(2_000)

        // Dismiss any autofill dropdown that appeared on activity focus
        if (!device.hasObject(By.text("Navigate Away (detaches TextField)"))) {
            device.pressBack()
            device.waitForIdle(500)
        }

        // Step 1: tap field → collapsed cursor
        device.findObject(By.text("user@example.com"))?.click()
            ?: device.click(360, 568)
        device.waitForIdle(800)

        // Step 2: dismiss keyboard
        device.pressKeyCode(KeyEvent.KEYCODE_ESCAPE)
        device.waitForIdle(700)

        // Step 3: long-press cursor handle → shows PASTE | SELECT ALL | AUTOFILL
        // The cursor handle is a system view not reachable via accessibility tree;
        // tap by coordinate at the confirmed handle position below the field.
        // 100 swipe steps ≈ 500ms — long enough to trigger the long-press threshold.
        device.swipe(400, 625, 400, 625, 100)
        device.waitForIdle(1_000)

        // Attempt to locate the AUTOFILL toolbar item now, while it is fresh.
        // On API 26 the system FloatingToolbar PopupWindow is not in the a11y tree,
        // so this returns null; on newer API levels / OEM skins it may succeed.
        val autofillItem = device.findObject(By.text("AUTOFILL").clickable(true))

        // Step 4: tap Navigate Away FIRST — detaches the TextField immediately.
        // The toolbar stays on screen for ~1 second after the anchor view is removed.
        // Use direct coordinate (not findObject) to minimise latency before step 5.
        device.click(360, 728)
        // NO idle wait — tap Autofill before toolbar auto-dismisses

        // Step 5: tap AUTOFILL in the lingering toolbar.
        // Prefer the a11y-tree reference captured above; fall back to coordinate
        // when the PopupWindow is not accessible (API 26 system toolbar).
        if (autofillItem != null) {
            autofillItem.click()
        } else {
            device.click(557, 489)
        }

        device.waitForIdle(1_500)

        // App process gone → crash reproduced → test FAILS
        if (!device.hasObject(By.pkg(pkg))) {
            fail(
                "CRASH REPRODUCED: IllegalStateException \"LayoutNode should be attached to an owner\"\n" +
                    "The app process died after tapping AUTOFILL on a detached TextField.\n" +
                    "Fix: guard requestAutofill() with an isAttached check before calling requireOwner()."
            )
        }
        // App still alive → no crash → test PASSES
    }

    private fun enableStubAutofillService() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext

        val component = "${context.packageName}/.StubAutofillService"
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("settings put secure autofill_service $component")
            .close()
        Thread.sleep(800)
    }
}
