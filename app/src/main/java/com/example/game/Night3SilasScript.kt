package com.example.game

/**
 * Verbatim Spanish dialogue script for the Silas encounter after Jack goes back
 * to the shed for firewood (post-lasagna dish in sink) and Connor's silent radio ending.
 */
object Night3SilasScript {

    val SILAS_CHOICE_1 = ActiveChoice(
        id = "n3s_1",
        title = "Responde al desconocido:",
        options = listOf(
            ChoiceOption("attack", "Acabas de provocarme un ataque cardiaco"),
            ChoiceOption("who", "¿Quién eres?"),
            ChoiceOption("here", "¿Que estás haciendo aquí?")
        )
    )

    val SILAS_CHOICE_2 = ActiveChoice(
        id = "n3s_2",
        title = "Responde a Silas:",
        options = listOf(
            ChoiceOption("nice", "Gusto en conocerte"),
            ChoiceOption("late", "¿Habitualmente trabajas hasta tan tarde?")
        )
    )

    val SILAS_CHOICE_3 = ActiveChoice(
        id = "n3s_3",
        title = "Responde a Silas:",
        options = listOf(
            ChoiceOption("trust", "Correcto, confiamos en la información sobre avistamientos de incendios."),
            ChoiceOption("risk", "Estoy de acuerdo, el riesgo de incendio es alto está temporada.")
        )
    )

    val SILAS_CHOICE_4 = ActiveChoice(
        id = "n3s_4",
        title = "Despídete de Silas:",
        options = listOf(
            ChoiceOption("return", "Debo regresar a la torre ahora"),
            ChoiceOption("late_now", "Se está haciendo tarde"),
            ChoiceOption("see_you", "¿Te veré por ahí, Silas?")
        )
    )

    fun dishInSinkNeedFirewoodLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "LAVAMANOS",
            text = "Colocas el traste sucio dentro del lavamanos.",
            soundCue = "[Plato sobre el metal]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "El fuego de la chimenea se está apagando y hace cada vez más frío... tendré que bajar al cobertizo por más leña.",
            mood = PortraitMood.CALM
        )
    )

    fun shedPickedUpWoodLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "COBERTIZO",
            text = "Recoges varios troncos secos para la chimenea.",
            soundCue = "[Madera apilada]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo, con esto bastará para pasar la noche. Saldré de vuelta a la torre.",
            mood = PortraitMood.CALM
        )
    )

    fun silasJumpscareLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡¿Qué—?!",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION,
            soundCue = "[¡Sobresalto! Una sombra aparece justo frente a ti]"
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "COBERTIZO",
            text = "Al salir con la leña, una silueta oscura se plantó de golpe frente a ti. Al distinguirla mejor, es un hombre de tez blanca, calvo y con un overol de mecánico.",
            soundCue = "[Respiración agitada]"
        )
    )

    fun silasAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "???",
            text = "No hay necesidad de alarmarse.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "???",
            text = "...soy operario, solo estaba haciendo una rutina de mantenimiento en la torre de radio de allá.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "???",
            text = "Pensé en saludar al chico nuevo del que todos están hablando",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Cómo te llamas?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "???",
            text = "Los nombres pueden ser engañosos.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Llámame Silas",
            mood = PortraitMood.CALM
        )
    )

    fun silasAfterC2(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "...Cada domingo. Solo estoy tratando de mantener las líneas de comunicacion abiertas.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Debemos asegurarnos de que el mensaje correcto llegué a los lugares correctos, ¿No te parece?",
            mood = PortraitMood.CALM
        )
    )

    fun silasAfterC3(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Absolutamente.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Pero algunos incendios están destinados a arder, y ninguna cantidad de prevención puede detenerlos.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿A qué te refieres?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "La naturaleza tiene sus propios planes. Algunas cosas no pueden ser controladas, no importa cuánto lo intentemos.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Y a veces, los desastres solo son otra forma de limpieza. Una forma para que la tierra se purifique a si misma.",
            mood = PortraitMood.CONCERNED
        )
    )

    fun silasAfterC4(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Que tengas buenas noches, Jack.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Espero que duermas bien.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Pero recuerda....",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "La curiosidad puede llevar a lugares a los que prefieres no ir.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.SILAS,
            speakerName = "Silas",
            text = "Adios, Jack.",
            mood = PortraitMood.CALM
        )
    )

    fun woodPlacedSmokeRadioLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CHIMENEA",
            text = "Colocas la leña dentro de la estufa. El fuego vuelve a arder y el humo sube por el tiro.",
            soundCue = "[Crepitar de la madera]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Veo el humo saliendo de tu torre, no me digas que no estás ahí",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chirrido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Chico nuevo...",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Estás ahí?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Debo sentarme en la silla de la radio para responderle a Connor.",
            mood = PortraitMood.CALM
        )
    )

    val SILAS_RADIO_CHOICE_1 = ActiveChoice(
        id = "n3sr_1",
        title = "Responde por la radio:",
        options = listOf(
            ChoiceOption("right_here", "Aquí mismo"),
            ChoiceOption("jack_here", "Aquí Jack"),
            ChoiceOption("loud_clear", "Fuerte y claro")
        )
    )

    val SILAS_RADIO_CHOICE_2 = ActiveChoice(
        id = "n3sr_2",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("firewood", "Baje a buscar leña"),
            ChoiceOption("met_silas", "Me encontré con Silas bajando la escalera")
        )
    )

    val SILAS_RADIO_CHOICE_3 = ActiveChoice(
        id = "n3sr_3",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("maintenance_guy", "El sujeto que se ocupa del mantenimiento de aquella torre de radio"),
            ChoiceOption("operator_guy", "El operario de la torre de radio cercana")
        )
    )

    val SILAS_RADIO_CHOICE_4 = ActiveChoice(
        id = "n3sr_4",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("missing_loc", "Error: Missing localisation for line line: 29D56E78 in string tablet spanish (es)"),
            ChoiceOption("what_mean", "¿A qué te refieres?")
        )
    )

    val SILAS_RADIO_CHOICE_5 = ActiveChoice(
        id = "n3sr_5",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("possibly", "Posiblemente"),
            ChoiceOption("not_sure", "No estoy seguro"),
            ChoiceOption("dont_know", "No lo se")
        )
    )

    val SILAS_RADIO_CHOICE_6 = ActiveChoice(
        id = "n3sr_6",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("sure", "Seguro"),
            ChoiceOption("okay", "De acuerdo")
        )
    )

    val SILAS_RADIO_CHOICE_7 = ActiveChoice(
        id = "n3sr_7",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("goodnight", "Buenas noches, Connor"),
            ChoiceOption("me_too", "Si, yo también")
        )
    )

    val SILAS_RADIO_CHOICE_8 = ActiveChoice(
        id = "n3sr_8",
        title = "Radio CB — Canal 4:",
        options = listOf(
            ChoiceOption("exit", "[Salir]"),
            ChoiceOption("exit_gn", "[Salir] Buenas noches. Cambio y fuera")
        )
    )

    fun connorSilasCallStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Me copias ahora?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chirrido de radio CB]"
        )
    )

    fun connorSilasAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "*Suspiro* Al fin. He estado intentando contactarte por un rato.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Dónde has estado?",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    fun connorSilasAfterC2(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Te encontraste con quién?",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    fun connorSilasAfterC3(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "...",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "...",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "*Burla* ¿Sobre lo de ayer?",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    fun connorSilasAfterC4(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Ahora me estás tomando el pelo?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿A qué te refieres?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Aquella torre de radio ha estado fuera de servicio por siglos",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "....",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Fue clausurada hace años luego de que un rayo frio sus sistemas, y el costo de reparación se considero demasiado alto.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Su fecha de reparación fue pospuesta hasta la próxima gran financiación , la cual no será pronto según Mitch.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Entonces a quien acabo de hablarle?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Mira, si lo estás diciendo es cierto, podría ser otro de esos matones haciéndote bromas.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "El sabía mi nombre",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Sabe tu nombre?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Piensas que ha estado escuchando",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    fun connorSilasAfterC5(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "De cualquier manera, disfrazarse como un miembro del personal está estrictamente prohibido de acuerdo a las normas del parque.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "La próxima vez que lo veas, toma su información o toma una foto.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Necesitamos resolverlo.",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    fun connorSilasAfterC6(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Da igual, estoy viendo que ya te has reportado. Creo que voy a ir a la cama ahora.",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    fun connorSilasAfterC7(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Torre 12, desconectando.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Cambio y fuera",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )
}
