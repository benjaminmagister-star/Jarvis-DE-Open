package com.jarvis.assistant.agent

class GoalRunner {
    sealed interface Decision {
        data object Done : Decision
        data class Stop(val reason: String) : Decision
        data class Action(val description: String, val requiresConfirmation: Boolean = true) : Decision
    }
    interface Host {
        fun observeAndPlan(goal: String): Decision
        fun confirm(action: Decision.Action): Boolean
        fun execute(action: Decision.Action): Boolean
    }
    fun run(session: GoalSession, host: Host): String {
        try {
            while (session.isActive()) {
                when (val decision = host.observeAndPlan(session.goal)) {
                    Decision.Done -> return "Ziel erreicht."
                    is Decision.Stop -> return decision.reason
                    is Decision.Action -> {
                        if (!session.isActive()) return "Aufgabe beendet."
                        if (decision.requiresConfirmation && !host.confirm(decision)) return "Aufgabe abgebrochen."
                        if (!session.beginStep()) return "Aufgabenlimit erreicht."
                        if (!host.execute(decision)) return "Aktion konnte nicht ausgeführt werden."
                    }
                }
            }
            return "Aufgabe beendet oder Aufgabenlimit erreicht."
        } finally {
            session.stop()
        }
    }
}
