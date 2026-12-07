package dev.kevin.palabre.apercu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.kevin.kit.save.MemoryStore
import dev.kevin.kit.ui.NoHaptics
import dev.kevin.kit.ui.NoSounds
import dev.kevin.kit.ui.PlatformServices
import dev.kevin.palabre.App
import dev.kevin.palabre.InMemoryOnlineRepository
import dev.kevin.palabre.di.appModules
import dev.kevin.palabre.presentation.AppConfig
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import java.io.File
import java.util.Base64
import javax.swing.SwingUtilities
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Captures des écrans, rendues hors écran par la cible bureau : téléphone debout (390 × 844 dp, densité 2),
 * téléphone couché et fenêtre d'ordinateur. Les images vont dans `build/reports/captures` ; avec
 * `CAPTURES_JOURNAL=1`, elles sont aussi copiées dans le journal (voir `outils/captures-du-journal.py`).
 * Chaque capture doit être un vrai dessin, pas un aplat.
 */
@OptIn(ExperimentalTestApi::class)
class ScreenCapturesTest {
    @BeforeTest
    fun start() {
        stopKoin()
        startKoin {
            modules(
                appModules(
                    PlatformServices(MemoryStore(), NoHaptics, NoSounds, edgeSwipeBack = false),
                    AppConfig(fast = true, aiCap = 1, version = "captures", pollMs = 20),
                    InMemoryOnlineRepository(),
                ),
            )
        }
    }

    @AfterTest
    fun stop() = stopKoin()

    private fun ComposeUiTest.exists(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.waitTag(tag: String) = waitUntil(timeoutMillis = TIMEOUT) { exists(tag) }

    /** Attend que le fil principal ait traité le geste (les ViewModels y travaillent), puis que l'écran soit à jour. */
    private fun ComposeUiTest.settle() {
        if (!SwingUtilities.isEventDispatchThread()) SwingUtilities.invokeAndWait { }
        waitForIdle()
    }

    private fun ComposeUiTest.tap(tag: String) {
        waitTag(tag)
        if (onAllNodes(hasTestTag(tag) and hasAnyAncestor(hasScrollAction())).fetchSemanticsNodes().isNotEmpty()) {
            onNodeWithTag(tag).performScrollTo()
        }
        onNodeWithTag(tag).performClick()
        settle()
    }

    private fun ComposeUiTest.playablePit(): Int? =
        (0 until PITS).firstOrNull { pit ->
            onAllNodes(hasTestTag("case-$pit")).fetchSemanticsNodes().any {
                it.config.getOrNull(SemanticsActions.OnClick) != null && it.config.getOrNull(SemanticsProperties.Disabled) == null
            }
        }

    private fun ComposeUiTest.waitPlayable() = waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }

    private fun ComposeUiTest.playPit(): Boolean {
        val pit = playablePit() ?: return false
        onNodeWithTag("case-$pit").performSemanticsAction(SemanticsActions.OnClick)
        settle()
        return true
    }

    private fun ComposeUiTest.show() {
        setContent {
            val owner = remember { ResumedOwner() }
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                Box(Modifier.fillMaxSize()) { App() }
            }
        }
        waitTag("ecran-accueil")
    }

    /** Enregistre l'écran courant, et vérifie qu'il n'est pas un aplat (au moins quelques couleurs). */
    private fun ComposeUiTest.capture(name: String) {
        settle()
        val bitmap = onRoot().captureToImage().asSkiaBitmap()
        val colors = HashSet<Int>()
        for (y in 0 until bitmap.height step SAMPLE) {
            for (x in 0 until bitmap.width step SAMPLE) colors += bitmap.getColor(x, y)
        }
        assertTrue(colors.size >= MIN_COLORS, "$name : ${colors.size} couleurs seulement")
        val png = Image.makeFromBitmap(bitmap).encodeToData(EncodedImageFormat.PNG)
        assertTrue(png != null, "$name : image non encodée")
        val dir = File(OUTPUT).apply { mkdirs() }
        File(dir, "$name.png").writeBytes(png!!.bytes)
        if (System.getenv(JOURNAL_ENV) == "1") printToLog(name, bitmap)
    }

    /**
     * Copie l'image dans la sortie standard (JPEG en base64, par tranches, entre des marqueurs) : c'est le
     * seul moyen de relire les captures quand on n'a que le journal de la CI.
     */
    private fun printToLog(
        name: String,
        bitmap: Bitmap,
    ) {
        val jpeg = Image.makeFromBitmap(bitmap).encodeToData(EncodedImageFormat.JPEG, JPEG_QUALITY)
        assertTrue(jpeg != null, "$name : JPEG non encodé")
        Base64
            .getEncoder()
            .encodeToString(jpeg!!.bytes)
            .chunked(LOG_CHUNK)
            .forEachIndexed { i, part -> println("CAPTURE|$name|$i|$part") }
        println("CAPTURE-FIN|$name")
    }

    @Test
    fun `telephone debout - accueil, regles, salon, reglages`() =
        runSkikoComposeUiTest(size = PHONE, density = Density(PHONE_DENSITY)) {
            show()
            capture("portrait-accueil")
            tap("regles")
            waitTag("ecran-regles")
            capture("portrait-regles")
            tap("retour")
            tap("en-ligne")
            waitTag("ecran-salon")
            capture("portrait-salon")
            tap("retour")
            tap("reglages")
            waitTag("ecran-reglages")
            capture("portrait-reglages")
        }

    @Test
    fun `telephone debout - premiere partie d'awale, pause, bilan`() =
        runSkikoComposeUiTest(size = PHONE, density = Density(PHONE_DENSITY)) {
            show()
            tap("jouer")
            waitTag("ecran-partie")
            waitPlayable()
            capture("portrait-awale")
            playPit()
            waitPlayable()
            tap("menu")
            waitTag("pause")
            capture("portrait-pause")
            tap("continuer")
            var gestures = 0
            while (!exists("resultat") && gestures < MAX_GESTURES) {
                if (playPit()) gestures++ else waitForIdle()
            }
            waitTag("resultat")
            capture("portrait-bilan")
            tap("menu-principal")
            waitTag("ecran-accueil")
            capture("portrait-accueil-apres")
        }

    @Test
    fun `telephone debout - dames a deux`() =
        runSkikoComposeUiTest(size = PHONE, density = Density(PHONE_DENSITY)) {
            show()
            tap("jeu-dames")
            capture("portrait-accueil-dames")
            tap("duo")
            waitTag("ecran-partie")
            waitTag("plateau")
            capture("portrait-dames")
        }

    @Test
    fun `telephone couche et ordinateur - accueil, partie, pause`() {
        listOf("paysage" to LANDSCAPE, "ordinateur" to DESKTOP).forEach { (name, size) ->
            start()
            runSkikoComposeUiTest(size = size, density = Density(1f)) {
                show()
                capture("$name-accueil")
                tap("jouer")
                waitTag("ecran-partie")
                waitPlayable()
                capture("$name-awale")
                tap("menu")
                waitTag("pause")
                capture("$name-pause")
                tap("quitter")
                waitTag("ecran-accueil")
                tap("jeu-dames")
                tap("duo")
                waitTag("plateau")
                capture("$name-dames")
            }
        }
    }

    private companion object {
        const val TIMEOUT = 20_000L
        const val PITS = 12
        const val MAX_GESTURES = 2500
        const val PHONE_DENSITY = 2f
        const val SAMPLE = 8
        const val MIN_COLORS = 12
        const val OUTPUT = "build/reports/captures"
        const val JOURNAL_ENV = "CAPTURES_JOURNAL"
        const val JPEG_QUALITY = 88
        const val LOG_CHUNK = 4000
        val PHONE = Size(780f, 1688f)
        val LANDSCAPE = Size(844f, 390f)
        val DESKTOP = Size(1280f, 800f)
    }
}

/** Cycle de vie « au premier plan » : la fenêtre de bureau le fournit, pas l'hôte de test. */
private class ResumedOwner : LifecycleOwner {
    private val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry

    init {
        registry.currentState = Lifecycle.State.RESUMED
    }
}
