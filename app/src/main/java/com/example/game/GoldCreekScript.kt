package com.example.game

/**
 * Verbatim Spanish scripts and choices for the Gold Creek Trail / Campsite update:
 * - Connor smoke follow-up radio call & Bear Spray pickup
 * - Bear warning sign & 8:37 PM night transition
 * - No-camping sign, abandoned campfire, Kayla Nelson SMS + yellow Casserole Recipe
 * - Closed path eerie callout, pot + sea water extinguish campfire
 * - 9:07 PM ending card with yellow epilogue text
 */
object GoldCreekScript {
    // ---- 1. CONNOR SMOKE FOLLOW-UP RADIO CALL ----
    fun connorWhiteSmokeStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Ves ese humo blanco?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chasquido de radio CB]"
        )
    )

    val WHITE_SMOKE_CHOICE_1 = ActiveChoice(
        id = "gc_smoke_yes",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("yes_see", "Si, lo veo")
        )
    )

    fun connorLaceyTrailLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Parece estar en el sector del sendero de Lacey, que no es un sitio de acampada registrado",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "La gente así no se molesta en limpiar lo que ensucia",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Te importaria comprobarlo?",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val WHITE_SMOKE_CHOICE_2 = ActiveChoice(
        id = "gc_smoke_check",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("go_north", "De acuerdo, me dirijo al norte, te informaré al respecto"),
            ChoiceOption("details", "Si, ¿Tienes algún detalle?"),
            ChoiceOption("safe", "¿Es seguro?")
        )
    )

    fun connorBearSprayWarningLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Cuídate allá fuera",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "No olvides llevar tu aerosol contra osos en estos bosques, chico nuevo",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Cambio fuera",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Cambio fuera",
            mood = PortraitMood.CALM,
            soundCue = "[Fin de transmisión]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Voy a tomar el aerosol contra osos antes de bajar las escaleras e ir por Gold Creek Trail.",
            mood = PortraitMood.CALM
        )
    )

    fun pickupBearSprayLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "AEROSOL CONTRA OSOS",
            text = "Guardas el aerosol contra osos en tu cinturón.",
            soundCue = "[Objeto obtenido: Aerosol contra osos]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo. Bajo las escaleras y tomo el camino de la derecha: Gold Creek Trail 0.4 mi.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 2. GOLD CREEK TRAIL ----
    fun bearWarningSignLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CARTEL DE ADVERTENCIA",
            text = "«PRECAUCIÓN: OSO — Mantenga su distancia y lleve aerosol contra osos.»"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Por suerte traje el aerosol. Seguiré adelante por el sendero.",
            mood = PortraitMood.CONCERNED
        )
    )

    // ---- 3. CAMPSITE AT NIGHT (8:37 PM) ----
    fun nightTrailArrivalLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Segui el rastro que me gui al humo",
            mood = PortraitMood.CONCERNED
        )
    )

    fun noCampingSignLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CARTEL",
            text = "Ni camping\nviolators will ve\ncited and moved"
        )
    )

    fun campfireEmptyArrivalLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "La fogata sigue encendida... pero no hay nadie aquí.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TELÉFONO — NUEVO MENSAJE",
            text = "Kayla Nelson te ha enviado un mensaje.",
            soundCue = "[Vibración y tono de mensaje]"
        )
    )

    // ---- 4. CLOSED PATH NEAR CAMPFIRE ----
    fun closedPathTriggerLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CAMINO CERRADO",
            text = "Entre las ramas y la oscuridad del camino cerrado parece moverse una silueta...",
            soundCue = "[Crujido seco entre los arbustos]"
        )
    )

    val CLOSED_PATH_CHOICE = ActiveChoice(
        id = "gc_closed_path",
        title = "GRITAR HACIA LA OSCURIDAD",
        options = listOf(
            ChoiceOption("who", "¿Quién anda ahí?"),
            ChoiceOption("come_out", "Sal")
        )
    )

    fun closedPathSilenceLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "BOSQUE OSCURO",
            text = "...Nadie responde. Solo se oye el viento contra el agua.",
            soundCue = "[Silencio tenso]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mejor tomo la olla junto a la fogata, la lleno con agua en la orilla y apago el fuego para irme de aquí.",
            mood = PortraitMood.CONCERNED
        )
    )

    // ---- 5. POT + WATER + EXTINGUISH FIRE ----
    fun pickupPotLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "OLLA METÁLICA",
            text = "Recoges la olla abandonada junto a la fogata.",
            soundCue = "[Objeto obtenido: Olla]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Voy a llenarla con agua en la orilla cercana.",
            mood = PortraitMood.CALM
        )
    )

    fun fillPotWaterLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ORILLA DEL MAR",
            text = "Sumerges la olla y la llenas de agua fría.",
            soundCue = "[Agua llenando la olla]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahora regreso a la fogata para apagarla.",
            mood = PortraitMood.CALM
        )
    )

    fun extinguishFireLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "FOGATA",
            text = "Viertes toda el agua sobre las brasas. Un nube espesa de vapor sube entre los pinos y el fuego se apaga por completo.",
            soundCue = "[Vapor siseando al apagar brasas]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo. Es hora de regresar caminando a mi torre...",
            mood = PortraitMood.CONCERNED
        )
    )

    const val ENDING_907_TEXT =
        "mientras regresaba caminando a mi torre a través de la obscuridad no podía quitarme la sensación de que algo estaba terriblemente mal, mi mente no podía evitar pensar en lo que podría hacer sucedido."
}
