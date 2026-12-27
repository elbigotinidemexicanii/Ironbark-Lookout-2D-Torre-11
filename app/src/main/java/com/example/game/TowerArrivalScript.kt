package com.example.game

/**
 * Narrative data for Tower 11 arrival routine, rules chalkboard + 4 sticky notes,
 * initial radio static, verbatim Connor Hawkins radio conversation, and end-of-update lock.
 */
data class StickyNoteInfo(
    val title: String,
    val body: String,
    val bgHex: Long,
    val borderHex: Long
)

object TowerArrivalScript {
    const val RULES_DEPARTMENT_TITLE = "IRONBARK FIRE DEPARTMENT"
    const val RULES_HEADER = "All lookouts Must Follow These Rules While Occupying This Tower"
    const val RULES_FOOTER = "Lista hecha por el departamento del bosque"

    val rulesList: List<String> = listOf(
        "1. Lights out after 12PM",
        "2. Supply drops are handed out every Sunday",
        "3. Absolutely no guest in the Lookout",
        "4. System password is ironbark (tower number)",
        "5. Refuel the generator routinely",
        "6. Update the reporting software routinely",
        "7. No video games in the system",
        "8. Remember to call your sister station before you sleep"
    )

    val stickyNotes: List<StickyNoteInfo> = listOf(
        StickyNoteInfo(
            title = "RADIO CH 4",
            body = "Confirmar enlace con Torre 12 antes de medianoche.",
            bgHex = 0xFFFFEB85,
            borderHex = 0xFFB8A23B
        ),
        StickyNoteInfo(
            title = "CLIMA",
            body = "Anotar temp (°F) y viento (kn) en Service Reporting.",
            bgHex = 0xFFFFB5C8,
            borderHex = 0xFFA8566C
        ),
        StickyNoteInfo(
            title = "GENERADOR",
            body = "Revisar gasolina si parpadea la lámpara del techo.",
            bgHex = 0xFFB8F0B4,
            borderHex = 0xFF4F8A4B
        ),
        StickyNoteInfo(
            title = "VIGILANCIA",
            body = "Reportar cualquier humo o luz rara al norte.",
            bgHex = 0xFFAEE4FF,
            borderHex = 0xFF4882A3
        )
    )

    fun cabinArrivalDarkLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Por fin llegué a la Torre 11... Está completamente oscuro aquí adentro. Voy a encender la luz.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.SILENCE
        )
    )

    fun lightsTurnedOnLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "INTERRUPTOR",
            text = "Enciendes la luz del techo. La cabina de madera cobra vida bajo el brillo ámbar.",
            soundCue = "[Clic metálico del interruptor]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mucho mejor. Ahora voy a dejar mi maleta en el suelo y cerrar la puerta.",
            mood = PortraitMood.CALM
        )
    )

    fun suitcaseDroppedLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "EQUIPAJE",
            text = "Dejas tu maleta apoyada en el suelo junto a la cama.",
            soundCue = "[Golpe seco de la maleta en madera]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahora a cerrar la puerta principal antes de que entre más frío."
        )
    )

    fun doorClosedLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "PUERTA",
            text = "Cierras la puerta con firmeza y pasas el pestillo.",
            soundCue = "[Pestillo de madera cerrado]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo. Voy a sentarme en la silla del escritorio para probar la radio."
        )
    )

    fun radioFirstStaticLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB — CANAL 4",
            text = "*ksshhhhhhhht...* [Estática fuerte...] *crackle...*",
            mood = PortraitMood.RADIO_STATIC,
            soundCue = "[Estática intensa en la radio]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Solo pura estática... nadie contesta todavía. Dejaré la radio por ahora y revisaré la computadora.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.QUESTION
        )
    )

    fun passwordHintLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Me pide contraseña para entrar a Rainbow 98 profesional y no la sé... Debería levantarme y revisar el pizarrón del mapa del bosque.",
            mood = PortraitMood.CONCERNED
        )
    )

    fun rulesFoundPasswordLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡Ahí está! «System password is ironbark»... Ahora vuelvo a la silla y escribo la contraseña en la computadora.",
            mood = PortraitMood.CALM,
            emotion = Emotion.EXCLAMATION
        )
    )

    // ---- CONNOR HAWKINS VERBATIM RADIO CONVERSATION ----
    fun connorIncomingAlert(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB — LLAMADA ENTRANTE",
            text = "*BEEP... kssht...* Alguien te llama desde la Torre 12.",
            soundCue = "[Chasquido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Chico nuevo, aún no recuerdo tu nombre, ¿cómo era?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Voz por radio]"
        )
    )

    val CONNOR_CHOICE_1 = ActiveChoice(
        id = "connor_c1",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("who_is_this", "¿Quién es este?"),
            ChoiceOption("im_jack", "Soy Jack")
        )
    )

    fun connorAfterChoice1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Te vi encendiendo la luz. Debo decir, es refrescante ver la torre 11 viva de nuevo.",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val CONNOR_CHOICE_2 = ActiveChoice(
        id = "connor_c2",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("who", "¿Quién?"),
            ChoiceOption("watching", "¿Estabas mirando?")
        )
    )

    fun connorAfterChoice2(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿No es ese el trabajo? Tenía que cubrir tu área hasta que llegaras, soy Connor. Torre de vigilancia 12.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Da igual, ¿qué te trae a nuestro paraíso de torres?",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val CONNOR_CHOICE_3 = ActiveChoice(
        id = "connor_c3",
        title = "RESPONDER A CONNOR HAWKINS",
        options = listOf(
            ChoiceOption("change", "Solo buscando un cambio"),
            ChoiceOption("tired", "Estoy realmente cansado")
        )
    )

    fun connorClosingChat(optionId: String): List<DialogueLine> {
        val connorReply = if (optionId == "tired") {
            "Te entiendo, el primer viaje deja molido a cualquiera. Descansa un poco en cuanto hagas tu ronda."
        } else {
            "Un buen cambio de aire no viene mal... aunque aquí arriba el silencio pega fuerte."
        }
        return listOf(
            DialogueLine(
                speaker = Speaker.CONNOR,
                speakerName = "Connor Hawkins",
                text = connorReply,
                mood = PortraitMood.RADIO_FRIENDLY
            ),
            DialogueLine(
                speaker = Speaker.CONNOR,
                speakerName = "Connor Hawkins",
                text = "Solo recuerda vigilar bien todo el sector buscando humo o cualquier incendio esta noche.",
                mood = PortraitMood.RADIO_FRIENDLY
            ),
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "Entendido, Connor. Estaré atento por aquí.",
                mood = PortraitMood.CALM
            ),
            DialogueLine(
                speaker = Speaker.CONNOR,
                speakerName = "Connor Hawkins",
                text = "Cualquier cosa me avisas por el canal 4. Buenas noches, Torre 11. Cambio y fuera.",
                mood = PortraitMood.RADIO_FRIENDLY,
                soundCue = "[Chasquido de radio — Fin de llamada]"
            ),
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "Por fin puedo ponerme de pie. Ha sido un día demasiado largo..."
            )
        )
    }

    fun endOfUpdateLockedDoorLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "PUERTA CERRADA",
            text = "No puedes salir todavía. La historia continuará en la próxima actualización.",
            soundCue = "[Pestillo echado]"
        )
    )
}
