package com.example.game

data class MissingPersonInfo(
    val id: Int,
    val name: String,
    val age: String,
    val lastSeen: String,
    val details: String
)

/**
 * Exact verbatim dialogues, choices, missing-persons bulletin board notices,
 * and night trail landmarks for Billy's Ranger Office & hike to Tower 11.
 */
object BillyOfficeScript {
    // ---- PARK BULLETIN BOARD: GENERAL INFO + 3 MISSING PERSONS ----
    val parkNotices = listOf(
        "RIESGO DE INCENDIO: ALTO — Prohibidas las fogatas fuera de zonas señalizadas.",
        "FAUNA ACTIVA: Osos negros y pumas vistos cerca del sendero norte.",
        "REPORTE DE EMERGENCIA: Radio CB Canal 4 · Mantener puertas aseguradas de noche."
    )

    val missingPersons = listOf(
        MissingPersonInfo(
            id = 0,
            name = "MATEO RIVAS",
            age = "9 años",
            lastSeen = "Lacey Trail · 4 mayo",
            details = "Chamarra azul y gorra roja. Se separó de su familia cerca del mirador antes del anochecer."
        ),
        MissingPersonInfo(
            id = 1,
            name = "LUCÍA MORALES",
            age = "7 años",
            lastSeen = "Gold Creek · 19 abril",
            details = "Suéter mostaza y trenzas castañas. Su mochila pequeña apareció junto al puente de madera."
        ),
        MissingPersonInfo(
            id = 2,
            name = "TOMÁS HERRERA",
            age = "11 años",
            lastSeen = "Torre 11 (Norte) · 29 marzo",
            details = "Sudadera verde y gorra gris. Desapareció media milla al norte siguiendo el sendero."
        )
    )

    // ---- BILLY'S 8 EXACT INTERACTIVE CHOICES ----
    val CHOICE_1_SCARE = ActiveChoice(
        id = "billy_scare",
        title = "RESPONDER A BILLY",
        options = listOf(
            ChoiceOption("scared", "Me asusté"),
            ChoiceOption("who", "¿Uno de quiénes?"),
            ChoiceOption("what", "¿A qué te refieres?")
        )
    )

    val CHOICE_2_PERMIT = ActiveChoice(
        id = "billy_permit",
        title = "¿PUEDO VER TU PERMISO?",
        options = listOf(
            ChoiceOption("not_camper", "Oh, no soy un campista"),
            ChoiceOption("are_billy", "Eres Billy, ¿cierto?")
        )
    )

    val CHOICE_3_TRANSFER = ActiveChoice(
        id = "billy_transfer",
        title = "RESPONDER",
        options = listOf(
            ChoiceOption("new_transfer", "Soy el recién transferido a la torre de vigía"),
            ChoiceOption("report_here", "Me indicaron que me reportara aquí")
        )
    )

    val CHOICE_4_TAKE_KEYS = ActiveChoice(
        id = "billy_take_keys",
        title = "LLAVES DE LA TORRE 11",
        options = listOf(
            ChoiceOption("take_keys", "Tomar llaves")
        )
    )

    val CHOICE_5_FLASHLIGHT_REPLY = ActiveChoice(
        id = "billy_flash_reply",
        title = "RESPONDER A BILLY",
        options = listOf(
            ChoiceOption("thanks_billy", "Gracias Billy"),
            ChoiceOption("thought_need", "Pensaba que necesitaría una")
        )
    )

    val CHOICE_6_TAKE_FLASHLIGHT = ActiveChoice(
        id = "billy_take_flashlight",
        title = "LINTERNA",
        options = listOf(
            ChoiceOption("take_flashlight", "Tomar linterna")
        )
    )

    val CHOICE_7_CONNOR_REPLY = ActiveChoice(
        id = "billy_connor_reply",
        title = "RESPONDER A BILLY",
        options = listOf(
            ChoiceOption("thanks_billy_2", "Gracias Billy"),
            ChoiceOption("good_day", "Que tengas un buen día")
        )
    )

    val CHOICE_8_NORTH_WARNING = ActiveChoice(
        id = "billy_north_warning",
        title = "CONSEJO DE BILLY",
        options = listOf(
            ChoiceOption("okay", "De acuerdo"),
            ChoiceOption("why", "¿Por qué?")
        )
    )

    // ---- VERBATIM DIALOGUE BLOCKS ----
    fun scareOpening(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "¡Santos cielos! Me asustaste, pensaba que eras uno de ellos-",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION,
            soundCue = "[¡Sobresalto repentino!]"
        )
    )

    fun afterScareChoice(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Que Dios se apiade.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "De cualquier manera, ¿puedo ver tu permiso por favor?",
            mood = PortraitMood.CALM
        )
    )

    fun afterTransferChoice(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "¿Es correcto? No sabía que estábamos contratando esta temporada.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Espera, déjame verificarlo.",
            mood = PortraitMood.CALM,
            soundCue = "[Pasos hacia la computadora]"
        )
    )

    fun afterComputerCheck(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Ok colega, estás listo para ir, estás asignado a la torre de vigía 11.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Me disculpo por la confusión, tenía la impresión de que la torre quedaría sin personal por la temporada, pero aquí están tus llaves.",
            mood = PortraitMood.CALM
        )
    )

    fun openPathThenOfferFlashlight(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Espera y te abro el camino.",
            mood = PortraitMood.CALM,
            soundCue = "[Llaves y cerrojo abriéndose]"
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Dado que llegaste tarde, puede que también necesites esta linterna para la larga caminata hasta tu mirador.",
            mood = PortraitMood.CALM
        )
    )

    fun offerFlashlightPrompt(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Ten cuidado, toma esto.",
            mood = PortraitMood.CALM
        )
    )

    fun welcomeAndTower12(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Bienvenido a Ironbark, colega.",
            mood = PortraitMood.CALM,
            soundCue = "[Objeto obtenido: Linterna]"
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Bueno, dicen que han optimizado el software de informes, han mejorado el sistema de comunicaciones, y algunos parches de seguridad muy necesarios.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Si es necesario, puedes contactar a la torre 12 durante tu trabajo, un sujeto bastante agradable.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Él será tu contacto más cercano en caso de alguna emergencia.",
            mood = PortraitMood.CALM
        )
    )

    fun northAdvice(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Solo un consejo... No te alejes media milla o más al norte de tu torre.",
            mood = PortraitMood.CONCERNED
        )
    )

    fun finalDangerExplanation(askedWhy: Boolean): List<DialogueLine> = buildList {
        if (askedWhy) {
            add(
                DialogueLine(
                    speaker = Speaker.JACK,
                    speakerName = "Jack Nelson",
                    text = "¿Por qué?",
                    mood = PortraitMood.CONCERNED
                )
            )
        }
        add(
            DialogueLine(
                speaker = Speaker.CHIEF,
                speakerName = "Billy",
                text = "Es peligroso por allá arriba... terreno traicionero, niebla espesa y gente que desapareció sin dejar rastro. Mejor no tientes a la suerte.",
                mood = PortraitMood.CONCERNED
            )
        )
        add(
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "De acuerdo, nos vemos.",
                mood = PortraitMood.CALM
            )
        )
    }

    // ---- TRAIL LANDMARK DIALOGUES ----
    fun signalTowerWarning(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TORRE DE SEÑAL",
            text = "«PELIGRO — ALTO VOLTAJE Y EQUIPO RESTRINGIDO. NO TOCAR.» Está rodeada por una cerca y cinta de precaución."
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mejor sigo de largo por el sendero.",
            mood = PortraitMood.CALM
        )
    )

    fun crossroadsSignLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CARTEL DE SENDEROS",
            text = "← IZQUIERDA: Ironbark Tower 11 · 170ft  |  Lacey Trail · 3.2 mi\n→ DERECHA: Gold Creek Trail · 0.4 mi"
        )
    )

    fun wrongWayGoldCreek(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ese es Gold Creek Trail. Mi torre está a la izquierda: Ironbark Tower 11.",
            mood = PortraitMood.CONCERNED
        )
    )

    fun outhouseLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "BAÑO DE MADERA",
            text = "Una letrina rústica de madera al pie de la torre. Huele a pino viejo y humedad."
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Al menos hay baño cerca. Ahora a subir esas escaleras...",
            mood = PortraitMood.CALM
        )
    )
}
