package com.jarvis.assistant.voice

import android.app.Activity
import android.app.AlertDialog
import android.widget.Toast

/** Host must pause the normal listener before invoking this dialog and resume on close. */
object OwnerVoiceSettings {
    fun show(activity: Activity, onClosed: () -> Unit) {
        val enrollment = OwnerVoiceEnrollment(activity.applicationContext)
        val dialog = AlertDialog.Builder(activity)
            .setTitle("Meine Stimme anlernen")
            .setMessage("Drei Sprachproben werden lokal verarbeitet. Bitte sprich jeden Satz deutlich in einer ruhigen Umgebung.")
            .setPositiveButton("Aufnehmen", null)
            .setNegativeButton("Abbrechen", null)
            .setNeutralButton("Profil löschen", null)
            .create()
        dialog.setOnDismissListener { enrollment.cancel(); onClosed() }
        dialog.setOnShowListener {
            val record = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val delete = dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
            dialog.setMessage("Stimmprobe 1 von 3:\n" + enrollment.prompts.first())
            record.setOnClickListener {
                record.isEnabled = false
                delete.isEnabled = false
                dialog.setMessage("Aufnahme läuft – bitte sprechen.")
                Thread {
                    val ok = enrollment.capture()
                    val count = enrollment.sampleCount()
                    val finished = ok && count == enrollment.prompts.size
                    val saved = if (finished) runCatching { enrollment.finish() }.getOrDefault(false) else false
                    activity.runOnUiThread {
                        if (!dialog.isShowing || activity.isFinishing) return@runOnUiThread
                        if (finished) {
                            Toast.makeText(activity, if (saved) "Stimmprofil gespeichert." else "Stimmprofil konnte nicht gespeichert werden.", Toast.LENGTH_LONG).show()
                            dialog.dismiss()
                        } else {
                            dialog.setMessage((if (ok) "" else "Aufnahme fehlgeschlagen. Bitte erneut versuchen.\n") +
                                "Stimmprobe ${count + 1} von 3:\n" + enrollment.prompts[count])
                            record.isEnabled = true
                            delete.isEnabled = true
                        }
                    }
                }.start()
            }
            delete.setOnClickListener {
                activity.getSharedPreferences("owner_voice_local", android.content.Context.MODE_PRIVATE).edit().remove("profile").apply()
                Toast.makeText(activity, "Stimmprofil gelöscht.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }
}
