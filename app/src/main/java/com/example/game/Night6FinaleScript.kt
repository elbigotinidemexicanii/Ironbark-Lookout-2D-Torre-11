package com.example.game

/**
 * Verbatim Spanish dialogue, choices, epilogue cards, and credits for the
 * Ironbark 2D Grand Finale (after "Una semana después").
 */
object Night6FinaleScript {

    const val MONOLOGUE_TEXT =
        "El tiempo paso volando\n" +
            "el generador de Connor estaba en mantenimiento, lo que significa que tenía que cubrir su área durante los dos días\n" +
            "Cuando no había incendios, lo único que hacía era ver a Connor dos veces al día\n" +
            "podrían haber sido las únicas veces que hable\n" +
            "... y cuando hablaba conmigo mismo"

    const val EPILOGUE_1_TEXT =
        "Mientras la adrenalina entraba\n" +
            "Acelere y conduje hasta la cabaña del guarda parques\n" +
            "sin aliento, radie para alertar a la sede\n" +
            "\"Mira, Jack, todos nos volvemos un poco locos aquí afuera\", respondió Mitch"

    const val EPILOGUE_2_TEXT =
        "A la mañana siguiente, supuestamente las autoridades llevaron a cabo una pequeña investigación\n" +
            "pero por supuestos, me encontraron sin signos de mala conducta\n" +
            "nunca nadie me creyó mi historia, descartandola como un producto del aislamiento\n\n\n" +
            "\"Solo centrate en buscar incendios\", dijo Mitch\n" +
            "sin embargo, esa fue la última vez que puse un pie en esos bosques"

    const val EPILOGUE_3_TEXT =
        "la inquietud sigue pensado en mi estómago\n" +
            "Aunque han pasado muchos años, la experiencia se siente vivida en mi memoria\n" +
            "mi familia pensó que estaba inventando toda esta historia, lo cual está realmente fuera de mi carácter\n" +
            "pero se lo que vi\n\n" +
            "real o no, después del anochecer, estos bosques pueden convertirse en un refugio para actividades ilegales\n" +
            "así que si alguno de ustedes tiene planeado ir de campamento pronto\n" +
            "por favor cuídate."

    const val CREDITS_BY_CARD = "Juego echo por\nElBigotiniPaipa"

    val CREDITS_LIST: List<Pair<String, String>> = listOf(
        "DIRECCIÓN" to "ElBigotiniPaipa",
        "HISTORIA Y GUIÓN" to "ElBigotiniPaipa",
        "PROGRAMACIÓN" to "ElBigotiniPaipa",
        "ARTE Y PIXELES" to "ElBigotiniPaipa",
        "DISEÑO DE ESCENARIOS" to "ElBigotiniPaipa",
        "DISEÑO DE SONIDO" to "ElBigotiniPaipa",
        "INTERFAZ Y CONTROLES" to "ElBigotiniPaipa",
        "PRODUCCIÓN" to "ElBigotiniPaipa"
    )

    val CONNOR_FIN_CHOICE_1 = ActiveChoice(
        id = "fin_c1",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("right_here", "Aquí mismo, Connor"),
            ChoiceOption("why_awake", "¿Porque aún estás levantado?")
        )
    )

    val CONNOR_FIN_CHOICE_2 = ActiveChoice(
        id = "fin_c2",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("exit_look", "[Salir] déjame echar un vistazo")
        )
    )

    fun wakeRadioListenLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "*Suspiro* tenemos otro",
            mood = PortraitMood.RADIO_STATIC,
            soundCue = "[Chirrido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Se que es tarde, pero querrás ver esto, Jack",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "*Suspiro*",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Jack?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Jack?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Te necesito despierto",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Me copias?",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    fun connorRadioStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Jack, ¿Me copias?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Radio CB encendida]"
        )
    )

    fun connorRadioAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Ok, te diré algo - no tengo la energías para hacer esto ahora",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Que ha pasado?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Estuve rompiéndome el trasero aquí, trabajando en ese viejo generador de porqueria",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Y ahora veo esto...",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Estoy viendo otro humo a mi oeste, parece que tenemos otro campista.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Parece estar en tu sector, ¿Puedes ver el campamento desde tu ubicación?",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    fun doorConnorFarewellLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Sabes...",
            mood = PortraitMood.RADIO_STATIC,
            soundCue = "[Voz desde la radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "No estoy para lidiar con esto está noche. Te voy a dejar esto a ti.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Si ellos no escapan está vez, toma sus fotos e identificaciones.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Y si las cosas empeoran, no dudes en llamar al cuartel general por ayuda.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Actualízame mañana por la mañana.\nVoy a descansar un poco.",
            mood = PortraitMood.RADIO_STATIC,
            soundCue = "[Estática... la radio se apaga]"
        )
    )

    fun afterBinocularsLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Lo único que tenía sentido en ese momento era tomar pruebas de ello",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    fun afterPhotoRunInsideLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡Mierda! ¡Me vieron con el flash y vienen hacia acá! ¡Tengo que esconderme debajo de la cama!",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    fun afterBedHideEscapeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Se fue... ¡Salgamos de la torre ahora mismo!",
            mood = PortraitMood.CONCERNED
        )
    )

    fun stairsSightingLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡Ahí está! ¡Está dando la vuelta para atraparme! ¡CORRE HACIA ABAJO!",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION,
            soundCue = "[¡Pasos corriendo por la madera!]"
        )
    )

    fun baseHideUrgentLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡Rápido! ¡Escóndete en el baño portátil antes de que baje!",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    fun outhouseExitChaseLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡AHORA! ¡CORRE HASTA TU CAMPER!",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )
}
