package n7.glyph.ui.family

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import n7.glyph.ui.R
import n7.glyph.ui.components.N7PagerDots
import n7.glyph.ui.components.SectionLabel
import n7.glyph.ui.components.ToyCard
import n7.glyph.ui.matrix.Cell
import n7.glyph.ui.matrix.Frames

/**
 * One app of the n7 family.
 *
 * [nothingOnly]: Google Play installs it only on Nothing phones (its manifest requires `com.nothing.feature`).
 * [language]: the only language the app speaks, null if it also speaks English.
 */
public data class N7App(
    val packageName: String,
    @StringRes val title: Int,
    @StringRes val summary: Int,
    val icon: List<Cell>,
    val iconSignal: List<Cell>,
    val nothingOnly: Boolean = false,
    val language: String? = null,
)

/** Every n7 app worth recommending. Add the next one here and release a new library version. */
public object N7Apps {
    public val Snake: N7App = N7App("n7.snake", R.string.n7_app_snake, R.string.n7_app_snake_summary, Frames.SnakeIcon, Frames.SnakeIconSignal, nothingOnly = true)
    public val FlappyBox: N7App = N7App("n7.glyphicons", R.string.n7_app_flappy, R.string.n7_app_flappy_summary, Frames.FlappyIcon, Frames.FlappyIconSignal, nothingOnly = true)

    public val Pet: N7App = N7App("n7.glyphpet", R.string.n7_app_pet, R.string.n7_app_pet_summary, FamilyIcons.Pet, FamilyIcons.PetSignal)
    public val Flame: N7App = N7App("n7.glyphflame", R.string.n7_app_flame, R.string.n7_app_flame_summary, FamilyIcons.Flame, FamilyIcons.FlameSignal, nothingOnly = true)
    public val Safe: N7App = N7App("n7.glyphsafe", R.string.n7_app_safe, R.string.n7_app_safe_summary, FamilyIcons.Safe, FamilyIcons.SafeSignal, nothingOnly = true)
    public val Challenge: N7App = N7App("n7.glyphchallenge", R.string.n7_app_challenge, R.string.n7_app_challenge_summary, FamilyIcons.Challenge, FamilyIcons.ChallengeSignal, nothingOnly = true)
    public val Party: N7App = N7App("n7.glyphparty", R.string.n7_app_party, R.string.n7_app_party_summary, FamilyIcons.Party, FamilyIcons.PartySignal, nothingOnly = true)
    public val Guess: N7App = N7App("n7.glyphguess", R.string.n7_app_guess, R.string.n7_app_guess_summary, FamilyIcons.Guess, FamilyIcons.GuessSignal, nothingOnly = true)
    public val Fishing: N7App = N7App("n7.glyphfishing", R.string.n7_app_fishing, R.string.n7_app_fishing_summary, FamilyIcons.Fishing, FamilyIcons.FishingSignal, nothingOnly = true)
    public val Fidget: N7App = N7App("n7.fidgetwidgets", R.string.n7_app_fidget, R.string.n7_app_fidget_summary, FamilyIcons.Fidget, FamilyIcons.FidgetSignal)
    public val Karaoke: N7App = N7App("n7.glyphkaraoke", R.string.n7_app_karaoke, R.string.n7_app_karaoke_summary, FamilyIcons.Karaoke, FamilyIcons.KaraokeSignal)
    public val Kcal: N7App = N7App("n7.kcalai", R.string.n7_app_kcal, R.string.n7_app_kcal_summary, FamilyIcons.Kcal, FamilyIcons.KcalSignal, language = "ru")
    public val Dota: N7App = N7App("n7.ad2", R.string.n7_app_dota, R.string.n7_app_dota_summary, FamilyIcons.Dota, FamilyIcons.DotaSignal)
    public val Timer: N7App = N7App("n7.glyphtimer", R.string.n7_app_timer, R.string.n7_app_timer_summary, FamilyIcons.Timer, FamilyIcons.TimerSignal, nothingOnly = true)

    /** Every family app on Google Play: a card opens its store page. */
    public val all: List<N7App> = listOf(Fidget, Karaoke, Pet, Snake, FlappyBox, Flame, Safe, Challenge, Party, Guess, Fishing, Timer, Kcal, Dota)

    /** The system feature Google Play looks at when it decides who may install a Nothing-only app. */
    private const val NOTHING_FEATURE = "com.nothing.feature"

    /** The family without the app that is asking. */
    public fun others(currentPackage: String): List<N7App> = all.filter { it.packageName != currentPackage }

    /** The family without the app that is asking and without the apps this phone or its owner cannot use. */
    public fun others(currentPackage: String, nothingPhone: Boolean, languages: Set<String>): List<N7App> =
        others(currentPackage).filter { (nothingPhone || !it.nothingOnly) && (it.language == null || it.language in languages) }

    /** [others] for this phone: Nothing or not, and every language set on it. */
    public fun others(context: Context): List<N7App> {
        val locales = context.resources.configuration.locales
        return others(
            currentPackage = context.packageName,
            nothingPhone = context.packageManager.hasSystemFeature(NOTHING_FEATURE),
            languages = (0 until locales.size()).mapTo(mutableSetOf()) { locales[it].language },
        )
    }

    /** Opens the app's Google Play page. */
    public fun openInStore(context: Context, app: N7App) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${app.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (_: ActivityNotFoundException) {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${app.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

/**
 * "More from n7": the other family apps, one toy card at a time. The cards are swiped sideways and a row of dots
 * under them shows how many there are and which one is on screen. A card opens the app's Google Play page.
 * Only the apps this phone can install are there; nothing is shown if there are none.
 */
@Composable
public fun MoreFromN7(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val apps = remember(context, LocalConfiguration.current) { N7Apps.others(context) }
    if (apps.isEmpty()) return
    val pager = rememberPagerState(pageCount = { apps.size })
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.n7_more_from))
        Box {
            // The tallest card decides the height, so the row does not jump while swiping. These copies are
            // never seen, never clicked and never read aloud.
            apps.forEach { app ->
                ToyCard(
                    title = stringResource(app.title),
                    summary = stringResource(app.summary),
                    cells = emptyList(),
                    modifier = Modifier.fillMaxWidth().alpha(0f).clearAndSetSemantics {},
                )
            }
            HorizontalPager(state = pager, modifier = Modifier.matchParentSize(), pageSpacing = 8.dp) { page ->
                val app = apps[page]
                ToyCard(
                    title = stringResource(app.title),
                    summary = stringResource(app.summary),
                    cells = app.icon,
                    signal = app.iconSignal,
                    modifier = Modifier.fillMaxSize(),
                    onClick = { N7Apps.openInStore(context, app) },
                )
            }
        }
        if (apps.size > 1) N7PagerDots(count = apps.size, current = pager.currentPage, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
    }
}
