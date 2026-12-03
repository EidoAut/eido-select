package com.eido.select

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.eido.select.integrations.IncomingFiles
import com.eido.select.data.Settings
import javax.inject.Inject
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.ui.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject lateinit var settings: Settings
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); IncomingFiles.accept(intent) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        if (savedInstanceState == null) IncomingFiles.accept(intent)
        setContent { EidoTheme { AppLock(settings) { EidoApp(viewModel()) } } }
    }
}
