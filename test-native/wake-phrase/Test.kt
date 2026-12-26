import com.jarvis.assistant.voice.WakePhrase
import android.content.Context
fun main() {
 check(WakePhrase.modelSpelling("Jörg Süß") == "JOERG SUESS")
 check(!WakePhrase.isValid("Tom123"))
 check(!WakePhrase.isValid("a".repeat(41)))
 for (name in listOf("Hey Jarvis", "Nova", "Atlas", "Orion", "Luna", "Hey Jörg", "Müller", "Süß")) {
 check(WakePhrase.isValid(name)); check(WakePhrase.keyword(Context(),name).endsWith("@CUSTOM")); println(name)
 }
}
