package com.example

import android.os.Bundle

/**
 * SecureActivity extending BaseActivity for activity security flags.
 */
abstract class SecureActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Opt-in flag secure
        setSecureFlagEnabled(false)
    }
}

