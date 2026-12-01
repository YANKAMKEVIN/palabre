package dev.kevin.palabre.android

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Parcours complet sur un vrai Android : du lancement au premier geste (chronométré), une partie
 * d'awalé jouée au doigt en suivant les conseils jusqu'au bilan, retour système (pause), puis le
 * damier à deux. Captures d'écran à chaque étape (récupérées par la CI).
 */
@RunWith(AndroidJUnit4::class)
class GameJourneyTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private var launchedAt = 0L

    @Before
    fun launch() {
        context
            .getSharedPreferences("palabre", 0)
            .edit()
            .clear()
            .commit()
        val intent =
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_FAST, true)
                .putExtra(MainActivity.EXTRA_AI_CAP, 1)
        launchedAt = SystemClock.elapsedRealtime()
        scenario = ActivityScenario.launch(intent)
    }

    @After
    fun close() = scenario.close()

    private fun ComposeTestRule.exists(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeTestRule.waitTag(tag: String) = waitUntil(TIMEOUT) { exists(tag) }

    private fun ComposeTestRule.tap(tag: String) {
        waitTag(tag)
        onNodeWithTag(tag).performClick()
    }

    private fun clickableTags(): List<String> =
        rule
            .onAllNodes(hasClickAction() and isEnabled())
            .fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }

    private fun playablePits(): List<String> = clickableTags().filter { it.startsWith("case-") }

    private fun capture(name: String) {
        rule.waitForIdle()
        val shot: Bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        val dir = File(context.getExternalFilesDir(null), "captures").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { shot.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
    }

    @Test
    fun deLAccueilAuBilan() {
        rule.waitTag("ecran-accueil")
        rule.waitTag("jouer")
        val toFirstGesture = SystemClock.elapsedRealtime() - launchedAt
        capture("01-accueil")
        // L'accueil doit s'offrir au doigt vite, même sur l'émulateur lent de la CI (4 s sur un téléphone).
        assertTrue("Premier geste possible après $toFirstGesture ms", toFirstGesture < FIRST_GESTURE_BUDGET_MS)

        // Un seul toucher jusqu'au plateau ; la première partie est guidée.
        rule.tap("jouer")
        rule.waitTag("ecran-partie")
        rule.waitUntil(TIMEOUT) { playablePits().isNotEmpty() }
        capture("02-premiere-partie")

        // Retour système : la pause s'ouvre, « Continuer » la referme.
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitTag("continuer")
        capture("03-pause")
        rule.tap("continuer")
        rule.waitUntil(TIMEOUT) { !rule.exists("pause") }

        var moves = 0
        while (!rule.exists("resultat") && moves < MAX_MOVES) {
            rule.waitUntil(TIMEOUT) { rule.exists("resultat") || playablePits().isNotEmpty() }
            val pit = playablePits().firstOrNull() ?: break
            rule.onNodeWithTag(pit).performSemanticsAction(SemanticsActions.OnClick)
            moves++
            if (moves == MID_GAME) capture("04-milieu-de-partie")
        }
        rule.waitTag("resultat")
        rule.waitTag("verdict")
        capture("05-bilan")
        rule.tap("menu-principal")
        rule.waitTag("ecran-accueil")
        capture("06-accueil-apres-partie")

        // Le damier, à deux sur le même téléphone.
        rule.tap("jeu-dames")
        rule.tap("duo")
        rule.waitTag("ecran-partie")
        rule.waitUntil(TIMEOUT) { clickableTags().any { it.startsWith("piece-") } }
        capture("07-dames")
        repeat(DAMES_GESTURES) {
            rule.waitUntil(TIMEOUT) { clickableTags().any { it.startsWith("piece-") || it.startsWith("cible-") } }
            val tags = clickableTags()
            val tag = tags.firstOrNull { it.startsWith("cible-") } ?: tags.first { it.startsWith("piece-") }
            rule.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
            rule.waitForIdle()
        }
        capture("08-dames-en-cours")

        rule.tap("menu")
        rule.tap("regles-partie")
        rule.waitTag("ecran-regles")
        capture("09-regles")
    }

    private companion object {
        const val TIMEOUT = 30_000L
        const val MAX_MOVES = 300
        const val MID_GAME = 6
        const val DAMES_GESTURES = 8
        const val PNG_QUALITY = 100
        const val FIRST_GESTURE_BUDGET_MS = 20_000L
    }
}
