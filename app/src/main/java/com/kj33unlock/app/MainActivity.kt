package com.kj33unlock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kj33unlock.app.l10n.AppStrings
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.ui.MainViewModel
import com.kj33unlock.app.ui.navigation.Kj33AppShell
import com.kj33unlock.app.ui.theme.Kj33UnlockTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val localeCode by viewModel.localeCode.collectAsStateWithLifecycle()
            val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
            val strings = remember(localeCode) { AppStrings(localeCode) }
            val layoutDirection = if (strings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalAppStrings provides strings,
                LocalLayoutDirection provides layoutDirection
            ) {
                Kj33UnlockTheme(darkTheme = darkTheme) {
                    Kj33AppShell(viewModel = viewModel)
                }
            }
        }
    }
}
