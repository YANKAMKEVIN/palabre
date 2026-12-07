package dev.kevin.palabre

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.kevin.kit.save.MemoryStore
import dev.kevin.kit.ui.NoHaptics
import dev.kevin.kit.ui.NoSounds
import dev.kevin.kit.ui.PlatformServices
import dev.kevin.palabre.di.appModules
import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.match.MatchController
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.repository.ProgressRepository
import dev.kevin.palabre.presentation.AppConfig
import kotlinx.coroutines.runBlocking
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import javax.swing.SwingUtilities
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

/**
 * Parcours de l'interface complète sur un écran de téléphone (bureau) : première partie guidée,
 * pause et reprise, partie de dames à deux jouée au doigt, garde-fou avant d'écraser une partie,
 * salon en ligne avec un ami simulé, réglages. Mode rapide, adversaire plafonné.
 */
@OptIn(ExperimentalTestApi::class)
class AppJourneyTest {
    private val online = InMemoryOnlineRepository()

    @BeforeTest
    fun start() {
        stopKoin()
        startKoin {
            modules(
                appModules(
                    PlatformServices(MemoryStore(), NoHaptics, NoSounds, edgeSwipeBack = false),
                    AppConfig(fast = true, aiCap = 1, version = "test", pollMs = 20),
                    online,
                ),
            )
        }
    }

    @AfterTest
    fun stop() = stopKoin()

    private fun progress(): Progress =
        GlobalContext
            .get()
            .get<ProgressRepository>()
            .progress.value

    private fun journey(block: ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = WIDTH, height = HEIGHT, testTimeout = TEST_TIMEOUT) {
            setContent { TestHost { App() } }
            waitTag("ecran-accueil")
            block()
        }

    private fun ComposeUiTest.exists(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.waitTag(tag: String) = waitUntil(timeoutMillis = TIMEOUT) { exists(tag) }

    private fun ComposeUiTest.waitGone(tag: String) = waitUntil(timeoutMillis = TIMEOUT) { !exists(tag) }

    private fun ComposeUiTest.tap(tag: String) {
        waitTag(tag)
        onNodeWithTag(tag).performClick()
        settle()
    }

    /** Attend que le fil principal ait traité le geste (les ViewModels y travaillent), puis que l'écran soit à jour. */
    private fun ComposeUiTest.settle() {
        if (!SwingUtilities.isEventDispatchThread()) SwingUtilities.invokeAndWait { }
        waitForIdle()
    }

    private fun ComposeUiTest.clickable(tag: String): Boolean =
        onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().any {
            // Une case désactivée garde son action dans l'arbre sémantique : seule l'absence de « désactivé » dit qu'elle est jouable.
            it.config.getOrNull(SemanticsActions.OnClick) != null && it.config.getOrNull(SemanticsProperties.Disabled) == null
        }

    private fun ComposeUiTest.playablePit(): Int? = (0 until PITS).firstOrNull { clickable("case-$it") }

    /** Joue une case d'awalé jouable ; vrai si un coup est parti. */
    private fun ComposeUiTest.playPit(): Boolean {
        val pit = playablePit() ?: return false
        onNodeWithTag("case-$pit").performSemanticsAction(SemanticsActions.OnClick)
        settle()
        return true
    }

    /** Un geste de dames : la case d'arrivée si une pièce est en main, sinon une pièce jouable. */
    private fun ComposeUiTest.playDamesStep(): Boolean {
        val tags =
            onAllNodes(hasClickAction() and isEnabled())
                .fetchSemanticsNodes()
                .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
        val tag = tags.firstOrNull { it.startsWith("cible-") } ?: tags.firstOrNull { it.startsWith("piece-") } ?: return false
        onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        settle()
        return true
    }

    private fun ComposeUiTest.playUntilResult(step: ComposeUiTest.() -> Boolean) {
        var gestures = 0
        while (!exists("resultat") && gestures < MAX_GESTURES) {
            if (step()) gestures++ else waitForIdle()
            if (gestures % 25 == 0) Thread.sleep(1)
        }
        waitTag("resultat")
    }

    @Test
    fun `premiere partie d'awale - guidee - mise en pause - reprise et jouee jusqu'au bilan`() =
        journey {
            // Un toucher sépare l'accueil du plateau.
            tap("jouer")
            waitTag("ecran-partie")
            waitTag("conseil-texte")
            waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }
            repeat(2) {
                waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }
                playPit()
            }
            waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }

            tap("menu")
            tap("continuer")
            waitGone("pause")
            tap("menu")
            tap("regles-partie")
            waitTag("ecran-regles")
            tap("retour")
            waitTag("ecran-partie")
            // Au retour des règles, le joueur retrouve la pause là où il l'avait laissée.
            waitTag("pause")
            tap("quitter")
            waitTag("ecran-accueil")
            val saved = assertNotNull(progress().current[GameId.AWALE], "la partie quittée est gardée")
            assertTrue(saved.moves.size >= 4)

            // Le bouton principal reprend la partie gardée.
            tap("jouer")
            waitTag("ecran-partie")
            playUntilResult { playPit() }
            assertTrue(exists("verdict"))
            assertTrue(exists("performance"))
            assertTrue(exists("serie-avancee"), "la première partie du jour lance la série")
            tap("menu-principal")
            waitTag("ecran-accueil")
            assertNull(progress().current[GameId.AWALE])
            assertEquals(1, progress().tally(GameId.AWALE, MatchMode.AI, 1).total)
            assertTrue(exists("serie"))
        }

    @Test
    fun `dames a deux - une partie complete jouee au doigt des deux cotes`() =
        journey {
            tap("jeu-dames")
            tap("duo")
            waitTag("ecran-partie")
            assertFalse(exists("annuler"), "pas d'annulation à deux")
            playUntilResult { playDamesStep() }
            assertEquals(1, progress().tally(GameId.DAMES, MatchMode.DUO).total)
            tap("rejouer")
            waitGone("resultat")
            assertTrue(exists("ecran-partie"))
        }

    @Test
    fun `une partie en cours n'est jamais ecrasee sans demander`() =
        journey {
            tap("jouer")
            waitTag("ecran-partie")
            waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }
            playPit()
            waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }
            tap("menu")
            tap("quitter")
            waitTag("ecran-accueil")
            val kept = assertNotNull(progress().current[GameId.AWALE])

            tap("nouvelle")
            waitTag("remplacer")
            tap("remplacer-non")
            waitGone("remplacer")
            assertEquals(kept, progress().current[GameId.AWALE])

            tap("duo")
            waitTag("remplacer")
            tap("remplacer-oui")
            waitTag("ecran-partie")
            assertNull(progress().current[GameId.AWALE], "la partie écrasée l'a été avec l'accord du joueur")
        }

    @Test
    fun `en ligne - ouvrir un salon - attendre l'ami - jouer la partie`() =
        journey {
            tap("en-ligne")
            waitTag("ecran-salon")
            onNodeWithTag("prenom").performTextInput("Kevin")
            waitForIdle()
            tap("ouvrir")
            waitTag("ecran-partie")
            waitTag("code-salon")
            assertEquals("Kevin", progress().playerName)
            assertNull(playablePit(), "on n'attaque pas sans adversaire")

            // L'ami rejoint depuis « son » téléphone, puis joue le premier coup légal à chaque tour.
            runBlocking { online.join(InMemoryOnlineRepository.CODE, "Awa") }
            waitGone("code-salon")
            // Quelques tours de vraie partie, puis l'ami abandonne : la partie complète en ligne est jouée dans
            // les tests du présentateur, ici on vérifie que l'écran suit le salon du premier coup au bilan.
            var turns = 0
            val deadline = System.nanoTime() + ONLINE_GAME_BUDGET_NS
            while (turns < ONLINE_TURNS && !exists("resultat")) {
                assertFalse(exists("salon-casse"), "le salon ne doit pas se casser en cours de partie")
                assertTrue(System.nanoTime() < deadline, "partie en ligne bloquée après $turns coups : ${online.only()}")
                if (playPit() || friendPlays()) turns++ else waitForIdle()
                Thread.sleep(2)
            }
            runBlocking { online.resign(InMemoryOnlineRepository.CODE, GUEST_SEAT) }
            waitTag("resultat")
            assertEquals(1, progress().tally(GameId.AWALE, MatchMode.ONLINE).total)
            assertNull(progress().current[GameId.AWALE], "une partie en ligne ne se garde pas en local")
            tap("rejouer")
            waitTag("ecran-salon")
        }

    /** L'ami simulé : si c'est son tour dans le salon, il publie le premier coup légal. */
    private fun friendPlays(): Boolean {
        val room = online.only() ?: return false
        val match = MatchController.replay(AwaleGame, room.record()) ?: return false
        if (match.end != null || match.turn != GUEST_SEAT) return false
        val move = match.legal.firstOrNull() ?: return false
        return runBlocking { online.sendMove(room.code, room.moves.size, AwaleGame.notation(move)) } is OnlineResult.Ok
    }

    @Test
    fun `reglages - couper les vibrations et ne rien effacer sans confirmation`() =
        journey {
            tap("reglages")
            waitTag("ecran-reglages")
            assertTrue(progress().settings.haptics)
            tap("vibrations")
            assertFalse(progress().settings.haptics)
            tap("effacer")
            waitTag("effacement")
            tap("effacement-non")
            waitGone("effacement")
            assertFalse(progress().settings.haptics, "rien n'a été effacé")
            tap("effacer")
            tap("effacement-oui")
            waitGone("effacement")
            assertTrue(progress().settings.haptics, "la progression est repartie de zéro")
            tap("retour")
            waitTag("ecran-accueil")
        }

    @Test
    fun `mise en page - bouton principal sous le pouce et cibles tactiles assez grandes`() =
        runDesktopComposeUiTest(width = SMALL_WIDTH, height = SMALL_HEIGHT, testTimeout = TEST_TIMEOUT) {
            setContent { TestHost { App() } }
            waitTag("ecran-accueil")
            val root = onRoot().fetchSemanticsNode().boundsInRoot
            val play = onNodeWithTag("jouer").fetchSemanticsNode().boundsInRoot
            assertTrue(play.width >= PRIMARY_MIN_WIDTH && play.height >= PRIMARY_MIN_HEIGHT, "bouton principal trop petit : $play")
            val ratio = play.center.y / root.height
            assertTrue(ratio in PRIMARY_ZONE, "bouton principal à ${(ratio * 100).toInt()} % de la hauteur")
            assertTouchTargets("accueil")
            for (tag in listOf("regles", "duo", "en-ligne", "reglages", "jeu-awale", "jeu-dames")) {
                val b = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
                assertTrue(b.top >= 0f && b.bottom <= root.height && b.left >= 0f && b.right <= root.width, "$tag sort de l'écran : $b")
            }

            tap("jouer")
            waitTag("ecran-partie")
            waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }
            assertTouchTargets("awalé")
            tap("menu")
            waitTag("pause")
            assertTouchTargets("pause")
            tap("quitter")
            waitTag("ecran-accueil")

            tap("jeu-dames")
            tap("duo")
            waitTag("ecran-partie")
            waitUntil(timeoutMillis = TIMEOUT) { (0 until CELLS).any { exists("piece-$it") } }
            assertTouchTargets("dames")
            val board = onNodeWithTag("plateau").fetchSemanticsNode().boundsInRoot
            assertTrue(board.left >= 0f && board.right <= root.width && board.bottom <= root.height, "le damier sort de l'écran : $board")
        }

    @Test
    fun `telephone couche - les plateaux tiennent dans l'ecran a cote des places`() =
        runDesktopComposeUiTest(width = SMALL_HEIGHT, height = SMALL_WIDTH, testTimeout = TEST_TIMEOUT) {
            setContent { TestHost { App() } }
            waitTag("ecran-accueil")
            val root = onRoot().fetchSemanticsNode().boundsInRoot
            assertTouchTargets("accueil couché")
            tap("jouer")
            waitTag("ecran-partie")
            waitUntil(timeoutMillis = TIMEOUT) { playablePit() != null }
            assertInside("plateau", root)
            assertInside("joueur-haut", root)
            assertInside("joueur-bas", root)
            assertTouchTargets("awalé couché")
            tap("menu")
            waitTag("pause")
            tap("quitter")
            waitTag("ecran-accueil")
            tap("jeu-dames")
            tap("duo")
            waitTag("ecran-partie")
            waitUntil(timeoutMillis = TIMEOUT) { (0 until CELLS).any { exists("piece-$it") } }
            assertInside("plateau", root)
            assertTouchTargets("dames couché")
        }

    private fun ComposeUiTest.assertInside(
        tag: String,
        root: Rect,
    ) {
        val b = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        val inside = b.top >= 0f && b.left >= 0f && b.bottom <= root.height + EPSILON && b.right <= root.width + EPSILON
        assertTrue(inside, "$tag sort de l'écran : $b")
    }

    /** Tout ce qui se touche fait au moins 44 dp de côté (densité 1 : un pixel vaut un dp). */
    private fun ComposeUiTest.assertTouchTargets(screen: String) {
        val small =
            onAllNodes(hasClickAction() and isEnabled())
                .fetchSemanticsNodes()
                .filter { it.size.width < MIN_TARGET || it.size.height < MIN_TARGET }
                .map { "${it.config} ${it.size}" }
        assertTrue(small.isEmpty(), "cibles trop petites ($screen) : $small")
    }

    private companion object {
        const val TIMEOUT = 20_000L
        const val MAX_GESTURES = 2500
        const val ONLINE_GAME_BUDGET_NS = 30_000_000_000L
        const val ONLINE_TURNS = 12
        const val PITS = 12
        const val CELLS = 64
        const val GUEST_SEAT = 1
        const val WIDTH = 400
        const val HEIGHT = 860
        const val SMALL_WIDTH = 360
        const val SMALL_HEIGHT = 740
        const val MIN_TARGET = 44
        const val EPSILON = 0.5f
        const val PRIMARY_MIN_WIDTH = 240f
        const val PRIMARY_MIN_HEIGHT = 52f
        val PRIMARY_ZONE = 0.6f..0.85f
        val TEST_TIMEOUT = 5.minutes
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

@Composable
private fun TestHost(content: @Composable () -> Unit) {
    val owner = remember { ResumedOwner() }
    CompositionLocalProvider(LocalLifecycleOwner provides owner, content = content)
}
