package com.example.game

/**
 * Verbatim Spanish script and choices for the Night 3 Lost Hiker arc
 * (8:34 PM balcony maintenance -> dirty binoculars -> flare -> ??? / Hiker radio call ->
 * Ironbark Trail Map -> final chilling radio twist).
 */
object Night3HikerScript {

    fun maintenanceThoughtLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ocupe la mayor parte de mis días en mantenimiento dentro y alrededor de la torre",
            mood = PortraitMood.CALM
        )
    )

    const val BINOCULARS_SCAN_THOUGHT =
        "O escaneado las densidades de los árboles de mi alrededor"

    const val BINOCULARS_CLEAN_THOUGHT =
        "Mi paranoia por estos bosques creció después de lo de anoche, lo que me mantuvo muy alerta para continuar"

    fun flareSpottedLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡Una luz de bengala en el cielo! Debo entrar a la torre y revisar la radio.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    // --- First radio contact (???) before closing the door ---
    fun unknownInitialCallLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "???",
            text = "¿Hola? ¿Hay alguien ahí?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mi paranoia me impulso a cerrar la puerta antes de sentarme",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "???",
            text = "Ne... necesito ayuda",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "???",
            text = "Por favor, que alguien responda",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    // --- Returning after closing the door ---
    fun unknownAfterDoorLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "???",
            text = "¿Hola?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "???",
            text = "¿alguien puede oirme?",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_1 = ActiveChoice(
        id = "n3h_1",
        title = "RESPONDER A ???",
        options = listOf(
            ChoiceOption("h1_a", "Soy Jack, Torre 11"),
            ChoiceOption("h1_b", "Te escucho fuerte y claro"),
            ChoiceOption("h1_c", "¿Quién es?")
        )
    )

    fun hikerAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Oh, gracias al cielo...",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "estoy perdido y... y estoy empezando a sentir pánico de verdad",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_2 = ActiveChoice(
        id = "n3h_2",
        title = "RESPONDER A HIKER",
        options = listOf(
            ChoiceOption("h2_a", "¿Que está pasando?"),
            ChoiceOption("h2_b", "Respira hondo")
        )
    )

    fun hikerAfterC2(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Yo... yo no siquiera se por donde comenzar. Sali a explorar el área y perdí la noción del tiempo.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Y ahora todo está obscuro, y no puedo recordar el camino de regreso a mi camioneta",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Creo... creo que estoy perdido",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_3 = ActiveChoice(
        id = "n3h_3",
        title = "PREGUNTAR A HIKER",
        options = listOf(
            ChoiceOption("h3_a", "¿Puedes describir tu vestimenta?"),
            ChoiceOption("h3_b", "¿Cuál es tu ubicación actual?"),
            ChoiceOption("h3_c", "¿Que equipamiento traes?")
        )
    )

    fun hikerAfterC3(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "E - estoy en el medio del bosque, en este camino rodeado de árboles. Todo luce diferente de noche.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Pensaba que disparando algunas bengalas podría atraer la atención de alguien, pero nadie ha venido aún",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "todo lo que hice fue encender los árboles y hacer que todo luciera más aterrador. Solo quiero encontrar como salir de aquí.",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_4 = ActiveChoice(
        id = "n3h_4",
        title = "PREGUNTAR A HIKER",
        options = listOf(
            ChoiceOption("h4_a", "¿Puedes describir tus alrededores?"),
            ChoiceOption("h4_b", "¿Recuerdas algún punto de referencia?"),
            ChoiceOption("h4_c", "¿Hacia que dirección estás mirando ahora mismo?")
        )
    )

    fun hikerAfterC4(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Recuerdo haber pasado un pequeño arroyo antes",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Estoy caminando hacia el oeste ahora mismo porque recuerdo haber caminado al esté cuando vine aquí",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Oh gracias a dios... lo veo",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_5 = ActiveChoice(
        id = "n3h_5",
        title = "RESPONDER A HIKER",
        options = listOf(
            ChoiceOption("h5_a", "¿Que ves?"),
            ChoiceOption("h5_b", "¿Que es?")
        )
    )

    fun hikerAfterC5(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Estoy en una intersección del camino ahora, pero no puedo recordar si debo tomar el camino de la derecha o el izquierdo para volver al comienzo del sendero",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "¿Puedes ayudarme?",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_6 = ActiveChoice(
        id = "n3h_6",
        title = "GUIAR A HIKER",
        options = listOf(
            ChoiceOption("h6_a", "Toma el camino derecho"),
            ChoiceOption("h6_b", "Toma el camino izquierdo"),
            ChoiceOption("h6_c", "[Salir] déjame ver el mapa y volver a ti")
        )
    )

    // --- Lines Hiker broadcasts over the radio while Jack views Ironbark Trail Map ---
    val MAP_RADIO_LINES = listOf(
        "¿Aún estás ahí?",
        "Ambos caminos lucen muy similares",
        "Solo estoy muy ansioso de cometer un error y alejarme del camino. Por favor ayudame."
    )

    // --- Returning to radio after checking Ironbark Trail Map ---
    fun hikerAfterMapPrompt(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Estoy en una intersección del camino ahora, pero no puedo recordar si debo tomar el camino de la derecha o el izquierdo para volver al comienzo",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_7 = ActiveChoice(
        id = "n3h_7",
        title = "DECISIÓN DEL CAMINO",
        options = listOf(
            ChoiceOption("h7_a", "Toma el camino derecho"),
            ChoiceOption("h7_b", "Toma el camino izquierdo"),
            ChoiceOption("h7_c", "[Salir] déjame ver el mapa y volver a ti")
        )
    )

    fun hikerAfterDirection(choseLeft: Boolean): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = if (choseLeft) {
                "Voy a serte honesto, tenía mis sospechas sobre el camino derecho, pero si tú lo dices - ¡Será el izquierdo!"
            } else {
                "Voy a serte honesto, tenía mis sospechas sobre el camino izquierdo, pero si tú lo dices - ¡Será el derecho!"
            },
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "No podría haber confiado en mi mismo para esta decisión. ¡Gracias por ayudarme con esto!",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_8 = ActiveChoice(
        id = "n3h_8",
        title = "RESPONDER A HIKER",
        options = listOf(
            ChoiceOption("h8_a", "De nada"),
            ChoiceOption("h8_b", "Tomar decisiones en la obscuridad puede ser desafiante"),
            ChoiceOption("h8_c", "Espero que puedas volver al comienzo del sendero de forma segura")
        )
    )

    fun hikerAfterC8(): List<DialogueLine> = listOf(
        DialogueLine(speaker = Speaker.MITCH, speakerName = "Hiker", text = "...", mood = PortraitMood.RADIO_STATIC),
        DialogueLine(speaker = Speaker.MITCH, speakerName = "Hiker", text = "...", mood = PortraitMood.RADIO_STATIC),
        DialogueLine(speaker = Speaker.MITCH, speakerName = "Hiker", text = "Estoy justo aquí", mood = PortraitMood.RADIO_STATIC)
    )

    val HIKER_CHOICE_9 = ActiveChoice(
        id = "n3h_9",
        title = "RESPONDER A HIKER",
        options = listOf(
            ChoiceOption("h9_a", "¿Que?"),
            ChoiceOption("h9_b", "¿A qué te refieres?")
        )
    )

    fun hikerAfterC9(): List<DialogueLine> = listOf(
        DialogueLine(speaker = Speaker.MITCH, speakerName = "Hiker", text = "Te oigo", mood = PortraitMood.RADIO_STATIC),
        DialogueLine(speaker = Speaker.JACK, speakerName = "Jack Nelson", text = "...", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.MITCH, speakerName = "Hiker", text = "Oigo tus silbidos", mood = PortraitMood.RADIO_STATIC)
    )

    val HIKER_CHOICE_10 = ActiveChoice(
        id = "n3h_10",
        title = "RESPONDER A HIKER",
        options = listOf(
            ChoiceOption("h10_a", "No soy yo"),
            ChoiceOption("h10_b", "Estoy en mi torre ahora mismo")
        )
    )

    fun hikerAfterC10(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "¿Que? Te veo detrás de los árboles a mi derecha",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_11 = ActiveChoice(
        id = "n3h_11",
        title = "RESPONDER A HIKER",
        options = listOf(
            ChoiceOption("h11_a", "¿Estás seguro?"),
            ChoiceOption("h11_b", "Ese no soy yo")
        )
    )

    fun hikerAfterC11(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.MITCH,
            speakerName = "Hiker",
            text = "Ahora me estás asustando, suj",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val HIKER_CHOICE_12 = ActiveChoice(
        id = "n3h_12",
        title = "ÚLTIMO MENSAJE",
        options = listOf(
            ChoiceOption("h12_a", "Quédate justo donde está"),
            ChoiceOption("h12_b", "Corre"),
            ChoiceOption("h12_c", "¿Cómo luce?")
        )
    )

    fun radioDeadSilenceLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB",
            text = "La radio dejó de emitir sonido alguno..."
        )
    )
}
