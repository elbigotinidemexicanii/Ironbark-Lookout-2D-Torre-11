package com.example.game

/**
 * Verbatim Spanish dialogues and choices for:
 * - 3:26 AM wake-up in bed (unintelligible radio, sleepy effect, static, pee from balcony, 2 shadow figures w/ flashlight)
 * - Noche 2 daytime morning balcony (coffee sips, DSLR landscape photo, finish coffee)
 * - Connor Hawkins morning radio call & North forest smoke spotting
 */
object Day2Script {
    fun wakeRadioUnintelligibleLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB — 3:26 AM",
            text = "unintellegible",
            soundCue = "[Estática distorsionada en la radio]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ugh... ¿qué fue eso? Apenas puedo abrir los ojos... Debería levantarme y revisar la radio.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.QUESTION
        )
    )

    fun wakeRadioStaticOnlyLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB — CANAL 4",
            text = "*ksshhhhhhht... kssht...*",
            soundCue = "[Solo se escucha estática]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Nada, solo estática. Me dieron ganas de hacer pipi... saldré un momento a la torre por fuera.",
            mood = PortraitMood.CONCERNED
        )
    )

    fun balconyPeeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "BALCÓN — TORRE 11",
            text = "Orinas desde lo alto de la torre hacia la oscuridad del bosque.",
            soundCue = "[Sonido del viento y agua cayendo]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Qué frío... Espera. ¿Se movió una luz allá abajo entre los árboles? Voy a mirar con los binoculares.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    fun afterShadowsLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Quién demonios camina por el bosque a las tres de la mañana...? Vi dos sombras con una linterna.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mejor me meto a la torre y vuelvo a dormir... no me gusta nada esto.",
            mood = PortraitMood.CONCERNED
        )
    )

    fun day2MorningThoughtLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Eres solo tú, y el viento, y el tiempo pasa volando",
            mood = PortraitMood.CALM
        )
    )

    fun day2SipCoffeeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TAZA DE CAFÉ",
            text = "Le das un sorbo caliente a tu café mientras sientes la brisa de la mañana.",
            soundCue = "[Sorbo caliente]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Qué buena vista... Voy a tomarle una foto al paisaje con mi cámara.",
            mood = PortraitMood.CALM
        )
    )

    fun day2AfterPhotoLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CÁMARA",
            text = "*¡Clic!* Foto guardada del amanecer en Ironbark.",
            soundCue = "[Obturador de cámara]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Quedó increíble. Ahora me termino lo que queda del café antes de entrar.",
            mood = PortraitMood.CALM
        )
    )

    fun day2FinishCoffeeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TAZA DE CAFÉ",
            text = "Te acabas el café de tu taza.",
            soundCue = "[Último sorbo]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo. Mejor entro a la torre con la taza.",
            mood = PortraitMood.CALM
        )
    )

    fun day2ConnorIncomingLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Chico nuevo, ¿Me copias?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chasquido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Aquí Connor de la torre 12, ¿me copias?",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Primero dejo la taza en el trastero y luego me siento en la silla para contestar la radio.",
            mood = PortraitMood.CALM
        )
    )

    fun day2PutMugLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TRASTERO",
            text = "Dejas la taza vacía sobre el trastero.",
            soundCue = "[Taza apoyada en madera]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahora sí, a sentarme en la silla para contestarle a Connor.",
            mood = PortraitMood.CALM
        )
    )

    fun day2ConnorRadioStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Torre 11, ¿Me copias?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chasquido de radio CB]"
        )
    )

    val DAY2_CHOICE_1 = ActiveChoice(
        id = "day2_connor_1",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("understood", "Entendido, Connor. ¿Que pasa?"),
            ChoiceOption("right_here", "Estoy justo aquí")
        )
    )

    fun day2ConnorHijoDeFrutaLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Hijo de fruta",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val DAY2_CHOICE_2 = ActiveChoice(
        id = "day2_connor_2",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("excuse_me", "¿Disculpa?"),
            ChoiceOption("what", "¿Que?")
        )
    )

    fun day2ConnorSmokeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Ya nadie se molesta en adquirir un permiso de acampada estos días",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Ves el humo al norte de dónde estás?",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Déjame echar un vistazo",
            mood = PortraitMood.CALM,
            soundCue = "[Fin de transmisión]"
        )
    )

    fun day2SmokeSpottedLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahí está... Una columna de humo subiendo desde el bosque hacia el norte.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Anotado, Torre 11. Mantén el ojo puesto en esa dirección y avísame si crece.",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chasquido de radio CB]"
        )
    )
}
