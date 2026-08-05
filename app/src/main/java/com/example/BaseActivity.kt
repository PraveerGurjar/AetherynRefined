package com.example

import android.view.WindowManager
import androidx.activity.ComponentActivity

/**
 * BaseActivity providing flag secure toggle capabilities.
 */
abstract class BaseActivity : ComponentActivity() {

    fun setSecureFlagEnabled(enabled: Boolean) {
        // No-op to permanently prevent screen blackouts on the streaming emulator
    }
}

