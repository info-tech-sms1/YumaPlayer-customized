/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.constants.LyricsClickKey
import moe.rukamori.archivetune.constants.LyricsLineBlurKey
import moe.rukamori.archivetune.constants.LyricsLineSpacingKey
import moe.rukamori.archivetune.constants.LyricsRomanizeChineseKey
import moe.rukamori.archivetune.constants.LyricsRomanizeHindiKey
import moe.rukamori.archivetune.constants.LyricsRomanizeJapaneseKey
import moe.rukamori.archivetune.constants.LyricsRomanizeKoreanKey
import moe.rukamori.archivetune.constants.LyricsRomanizeOtherLanguagesKey
import moe.rukamori.archivetune.constants.LyricsScrollKey
import moe.rukamori.archivetune.constants.LyricsTextSizeKey
import moe.rukamori.archivetune.constants.PlayerBackgroundStyle
import moe.rukamori.archivetune.constants.PlayerBackgroundStyleKey
import moe.rukamori.archivetune.constants.ShowLyricsRomanizationKey
import moe.rukamori.archivetune.constants.ShowLyricsTranslationKey
import moe.rukamori.archivetune.lyrics.language.LyricsRomanizationPreferences
import moe.rukamori.archivetune.ui.theme.rememberArchiveTuneLyricsFontFamily
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

/**
 * Typography values modelled on the Unison / Better Lyrics (Braccato) lyrics look.
 *
 * Source values (Braccato base styles + Unison theme):
 *  - main line:        weight 600, line-height 1.333
 *  - background vocal: 0.75em, weight 500
 *  - translation /
 *    romanization:     ~0.6em, weight 600, white at 60%
 */
private object UnisonLyricsStyle {
    const val DEFAULT_TEXT_SIZE = 26f
    const val DEFAULT_LINE_SPACING = 1.333f

    val MainWeight = FontWeight.SemiBold

    const val ACCOMPANIMENT_SCALE = 0.75f
    val AccompanimentWeight = FontWeight.Medium

    const val PHONETIC_SCALE = 0.6f
    val PhoneticWeight = FontWeight.SemiBold
    const val PHONETIC_ALPHA = 0.6f
}

@Stable
internal class LyricsStyleState(
    val lyricsClick: Boolean,
    val lyricsScroll: Boolean,
    val lyricsTextSize: Float,
    val lyricsLineSpacing: Float,
    val lyricsLineBlur: Boolean,
    val showLyricsRomanization: Boolean,
    val showLyricsTranslation: Boolean,
    val lyricsFontFamily: FontFamily?,
    val romanizationPreferences: LyricsRomanizationPreferences,
    val textColor: Color,
    val normalTextStyle: TextStyle,
    val accompanimentTextStyle: TextStyle,
    val phoneticTextStyle: TextStyle,
)

@Composable
internal fun rememberLyricsStyleState(
    textColorOverride: Color?,
    lyricsLineBlurOverride: Boolean?,
): LyricsStyleState {
    val (lyricsClick) = rememberPreference(LyricsClickKey, defaultValue = true)
    val (lyricsScroll) = rememberPreference(LyricsScrollKey, defaultValue = true)
    val (lyricsTextSize) =
        rememberPreference(LyricsTextSizeKey, defaultValue = UnisonLyricsStyle.DEFAULT_TEXT_SIZE)
    val (lyricsLineSpacing) =
        rememberPreference(LyricsLineSpacingKey, defaultValue = UnisonLyricsStyle.DEFAULT_LINE_SPACING)
    val (lyricsLineBlurPreference) = rememberPreference(LyricsLineBlurKey, defaultValue = true)
    val (showLyricsRomanization) = rememberPreference(ShowLyricsRomanizationKey, defaultValue = true)
    val (showLyricsTranslation) = rememberPreference(ShowLyricsTranslationKey, defaultValue = true)
    val (romanizeChinese) = rememberPreference(LyricsRomanizeChineseKey, defaultValue = true)
    val (romanizeHindi) = rememberPreference(LyricsRomanizeHindiKey, defaultValue = true)
    val (romanizeJapanese) = rememberPreference(LyricsRomanizeJapaneseKey, defaultValue = true)
    val (romanizeKorean) = rememberPreference(LyricsRomanizeKoreanKey, defaultValue = true)
    val (romanizeOtherLanguages) = rememberPreference(LyricsRomanizeOtherLanguagesKey, defaultValue = true)

    val romanizationPreferences =
        remember(
            romanizeJapanese,
            romanizeKorean,
            romanizeChinese,
            romanizeHindi,
            romanizeOtherLanguages,
        ) {
            LyricsRomanizationPreferences(
                romanizeJapanese = romanizeJapanese,
                romanizeKorean = romanizeKorean,
                romanizeChinese = romanizeChinese,
                romanizeHindi = romanizeHindi,
                romanizeOther = romanizeOtherLanguages,
            )
        }

    val lyricsFontFamily = rememberArchiveTuneLyricsFontFamily()
    val playerBackground by rememberEnumPreference(PlayerBackgroundStyleKey, PlayerBackgroundStyle.DEFAULT)

    // Unison is always white text on a dark backdrop. Keep the theme colour only for the
    // default (light/dark themed) player background so light themes stay readable.
    val textColor =
        textColorOverride ?: if (playerBackground == PlayerBackgroundStyle.DEFAULT) {
            MaterialTheme.colorScheme.onBackground
        } else {
            Color.White
        }
    val lyricsLineBlur = lyricsLineBlurOverride ?: lyricsLineBlurPreference

    val typography = MaterialTheme.typography

    // Main lyric line: weight 600, line-height 1.333.
    val normalTextStyle =
        remember(lyricsTextSize, lyricsLineSpacing, lyricsFontFamily, typography) {
            typography.headlineMedium.copy(
                fontSize = lyricsTextSize.sp,
                lineHeight = (lyricsTextSize * lyricsLineSpacing).sp,
                fontWeight = UnisonLyricsStyle.MainWeight,
                fontFamily = lyricsFontFamily,
            )
        }

    // Background vocals, e.g. "(The face of a pretty girl)": 0.75em, weight 500.
    val accompanimentTextStyle =
        remember(lyricsTextSize, lyricsLineSpacing, lyricsFontFamily, typography) {
            val size = lyricsTextSize * UnisonLyricsStyle.ACCOMPANIMENT_SCALE
            typography.titleLarge.copy(
                fontSize = size.sp,
                lineHeight = (size * lyricsLineSpacing).sp,
                fontWeight = UnisonLyricsStyle.AccompanimentWeight,
                fontFamily = lyricsFontFamily,
            )
        }

    // Translation / romanization: ~0.6em, weight 600, white at 60%.
    val phoneticTextStyle =
        remember(lyricsTextSize, lyricsLineSpacing, lyricsFontFamily, typography, textColor) {
            val size = lyricsTextSize * UnisonLyricsStyle.PHONETIC_SCALE
            typography.bodyMedium.copy(
                fontSize = size.sp,
                lineHeight = (size * lyricsLineSpacing).sp,
                fontWeight = UnisonLyricsStyle.PhoneticWeight,
                fontFamily = lyricsFontFamily,
                color = textColor.copy(alpha = UnisonLyricsStyle.PHONETIC_ALPHA),
            )
        }

    return remember(
        lyricsClick,
        lyricsScroll,
        lyricsTextSize,
        lyricsLineSpacing,
        lyricsLineBlur,
        showLyricsRomanization,
        showLyricsTranslation,
        lyricsFontFamily,
        romanizationPreferences,
        textColor,
        normalTextStyle,
        accompanimentTextStyle,
        phoneticTextStyle,
    ) {
        LyricsStyleState(
            lyricsClick = lyricsClick,
            lyricsScroll = lyricsScroll,
            lyricsTextSize = lyricsTextSize,
            lyricsLineSpacing = lyricsLineSpacing,
            lyricsLineBlur = lyricsLineBlur,
            showLyricsRomanization = showLyricsRomanization,
            showLyricsTranslation = showLyricsTranslation,
            lyricsFontFamily = lyricsFontFamily,
            romanizationPreferences = romanizationPreferences,
            textColor = textColor,
            normalTextStyle = normalTextStyle,
            accompanimentTextStyle = accompanimentTextStyle,
            phoneticTextStyle = phoneticTextStyle,
        )
    }
}
