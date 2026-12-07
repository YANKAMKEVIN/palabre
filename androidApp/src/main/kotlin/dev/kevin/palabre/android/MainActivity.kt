package dev.kevin.palabre.android

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dev.kevin.kit.ui.AndroidHaptics
import dev.kevin.kit.ui.AndroidSounds
import dev.kevin.kit.ui.AndroidStore
import dev.kevin.kit.ui.PlatformServices
import dev.kevin.palabre.App
import dev.kevin.palabre.di.appModules
import dev.kevin.palabre.presentation.AppConfig
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

/** Coquille Android : écran de démarrage du système, bord à bord (icônes sombres sur la natte), puis le jeu partagé. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        // La natte de paille est claire : icônes sombres dans les barres du système, même en thème sombre.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        startGame(applicationContext, configFrom(intent))
        setContent { App() }
    }

    companion object {
        /** Mode rapide pour les parcours automatisés (animations instantanées). */
        const val EXTRA_FAST = "rapide"

        /** Profondeur maximale de l'IA pour les parcours automatisés. */
        const val EXTRA_AI_CAP = "capia"

        private const val STORE = "palabre"

        fun configFrom(intent: Intent?): AppConfig =
            AppConfig(
                fast = intent?.getBooleanExtra(EXTRA_FAST, false) ?: false,
                aiCap = intent?.getIntExtra(EXTRA_AI_CAP, 0) ?: 0,
                version = BuildConfig.VERSION_NAME,
            )

        /** Démarre Koin une seule fois par processus (l'activité peut être recréée). */
        fun startGame(
            context: Context,
            config: AppConfig,
        ) {
            if (GlobalContext.getOrNull() != null) return
            val services =
                PlatformServices(AndroidStore(context, STORE), AndroidHaptics(context), AndroidSounds(context), edgeSwipeBack = false)
            startKoin { modules(appModules(services, config)) }
        }
    }
}
