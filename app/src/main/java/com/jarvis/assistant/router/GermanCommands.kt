package com.jarvis.assistant.router

import java.util.Locale
import com.jarvis.assistant.ai.AiMode

/** Exact German commands; unknown or compound requests remain with the existing router. */
object GermanCommands {
    fun parse(raw: String): FastCommand? {
        val t = raw.trim().lowercase(Locale.GERMAN).trimEnd('.', '!', '?')
            .replace(Regex("""\s+"""), " ").replace(Regex("""^(?:hey\s+)?jarvis[,:\s]+"""), "")
            .removePrefix("bitte ").removeSuffix(" bitte")
        return when (t) {
            "zurück", "zurueck", "geh zurück", "gehe zurück", "eine seite zurück" -> FastCommand.Press("back")
            "startbildschirm", "zum startbildschirm", "geh zum startbildschirm", "gehe zum startbildschirm", "home" -> FastCommand.Press("home")
            "letzte apps", "offene apps" -> FastCommand.Press("recents")
            "benachrichtigungen anzeigen" -> FastCommand.Press("notifications")
            "schnelleinstellungen öffnen" -> FastCommand.Press("quick_settings")
            "scrolle runter", "scroll runter", "scrolle nach unten", "nach unten scrollen", "scroll nach unten", "wisch nach oben" -> FastCommand.Scroll("down")
            "scrolle hoch", "scroll hoch", "scrolle nach oben", "nach oben scrollen", "scroll nach oben", "wisch nach unten" -> FastCommand.Scroll("up")
            "weiter", "links", "wische links", "nach links", "wisch nach links", "nach links wischen" -> FastCommand.Scroll("right")
            "rechts", "wische rechts", "nach rechts", "wisch nach rechts", "nach rechts wischen" -> FastCommand.Scroll("left")
            "lauter" -> FastCommand.Volume(VolumeChange.UP)
            "leiser" -> FastCommand.Volume(VolumeChange.DOWN)
            "stummschalten" -> FastCommand.Volume(VolumeChange.MUTE)
            "ton einschalten" -> FastCommand.Volume(VolumeChange.UNMUTE)
            "taschenlampe an", "taschenlampe einschalten" -> FastCommand.Flashlight(true)
            "taschenlampe aus", "taschenlampe ausschalten" -> FastCommand.Flashlight(false)
            "musik abspielen", "video fortsetzen", "wiedergabe fortsetzen" -> FastCommand.Media(MediaAction.PLAY)
            "pause", "musik pausieren", "video pausieren" -> FastCommand.Media(MediaAction.PAUSE)
            "nächstes lied", "nächster titel" -> FastCommand.Media(MediaAction.NEXT)
            "vorheriges lied", "vorheriger titel" -> FastCommand.Media(MediaAction.PREVIOUS)
            "wie spät ist es", "wie viel uhr ist es" -> FastCommand.Ask(QueryKind.TIME)
            "welches datum haben wir", "welcher tag ist heute" -> FastCommand.Ask(QueryKind.DATE)
            "akkustand", "wie voll ist der akku" -> FastCommand.Ask(QueryKind.BATTERY)
            "kamera öffnen", "öffne die kamera", "öffne kamera" -> FastCommand.OpenCamera
            "bildschirm sperren", "handy sperren" -> FastCommand.LockScreen
            "screenshot machen", "bildschirmfoto machen" -> FastCommand.Screenshot
            "sprich deutsch", "deutsch sprechen" -> FastCommand.SetLanguage("de")
            "offline modus", "offline-modus" -> FastCommand.SetMode(AiMode.OFFLINE)
            else -> {
                val app = Regex("""^(?:öffne|oeffne|öffnen|starte) (?:die app |die |den |das )?([\p{L}\p{N} -]{1,50})$""").matchEntire(t)?.groupValues?.get(1)
                if (app != null && !Regex("""\b(und|dann|danach|oder)\b""").containsMatchIn(app)) FastCommand.OpenApp(app) else null
            }
        }
    }
}
