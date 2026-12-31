package com.example.game

/**
 * Verbatim scripts, choices, and SERVICE REPORTING DATA table rows for the
 * Tower 11 night shift sequence: Connor stove call, Marley shed firewood trip,
 * 4-step stove lighting, smoke confirmation, weather observation tools,
 * service report spreadsheet, Connor goodnight call, and 3:26 AM sleep ending.
 */
data class ServiceReportRow(
    val tower: String,
    val reporter: String,
    val time: String,
    val temp: String,
    val wind: String,
    val weather: String,
    val hikers: String,
    val isCurrentTower: Boolean = false
)

object NightShiftScript {
    val WEATHER_OPTIONS: List<String> = listOf(
        "Cloud",
        "Mist",
        "Clear",
        "Wind",
        "Rain",
        "Heat Waves",
        "Blizzard"
    )

    fun buildServiceReportData(pr: PrologueProgress): List<ServiceReportRow> {
        val useN3 = pr.n3ReportSubmitted
        val useN2 = !useN3 && pr.n2ReportSubmitted
        val reporterName = when {
            useN3 -> pr.n3SubmittedReporter
            useN2 -> pr.n2SubmittedReporter
            else -> pr.submittedReporter
        }.trim().ifEmpty { "Jack" }
        val tempVal = when {
            useN3 -> pr.n3SubmittedTemp
            useN2 -> pr.n2SubmittedTemp
            else -> pr.submittedTemp
        }.trim().ifEmpty { if (useN3) "58" else "46.5" }
        val windVal = when {
            useN3 -> pr.n3SubmittedWind
            useN2 -> pr.n2SubmittedWind
            else -> pr.submittedWind
        }.trim().ifEmpty {
            when {
                useN3 -> "23"
                useN2 -> "19"
                else -> "20"
            }
        }
        val weatherVal = when {
            useN3 -> pr.n3SubmittedWeather
            useN2 -> pr.n2SubmittedWeather
            else -> pr.submittedWeather
        }.trim().ifEmpty { if (useN3 || useN2) "Cloud" else "Clear" }
        val hikersVal = when {
            useN3 -> pr.n3SubmittedHikers
            useN2 -> pr.n2SubmittedHikers
            else -> pr.submittedHikers
        }.trim().ifEmpty { if (useN3 || useN2) "1" else "0" }
        val timeVal = when {
            useN3 -> "10:14 pm"
            useN2 -> "9:42 pm"
            else -> "11:32 pm"
        }
        return listOf(
            ServiceReportRow("5", "Joshua Anderson", "9:26PM", "45.7", "20", "Cloud", "2"),
            ServiceReportRow("6", "Samantha Brown", "9:26PM", "45.9", "19", "Cloud", "5"),
            ServiceReportRow("7", "Abigail Wilson", "10:02PM", "44.2", "17", "Clear", "1"),
            ServiceReportRow("8", "-", "-", "-", "-", "-", "-"),
            ServiceReportRow("9", "Nicholas Clark", "10:23PM", "46.1", "17", "Clear", "4"),
            ServiceReportRow("10", "Sofia Jackson", "9:54PM", "45.7", "19", "Clear", "2"),
            ServiceReportRow("11", reporterName, timeVal, tempVal, windVal, weatherVal, hikersVal, isCurrentTower = true),
            ServiceReportRow("12", "Connor Hawkins", "9:05PM", "45.2", "10", "Clear", "0"),
            ServiceReportRow("13", "-", "-", "-", "-", "-", "-"),
            ServiceReportRow("14", "Madison Taylor", "8:25PM", "45.9", "17", "Clear", "1"),
            ServiceReportRow("15", "Alexander Johnson", "10:45PM", "45.1", "19", "Clear", "2"),
            ServiceReportRow("16", "Christopher Martinez", "11:02PM", "44.2", "20", "Clear", "0")
        )
    }

    // ---- 1. CONNOR ASKS ABOUT WOOD STOVE SMOKE ----
    fun connorAskFireLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "No veo el humo, ¿Ya has encendido la luz?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chasquido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "La estufa a leña debería estar cerca de la entrada, enciendela",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Déjame revisar la estufa a leña cerca de la entrada.",
            mood = PortraitMood.CALM
        )
    )

    fun noFirewoodCallLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ESTUFA DE LEÑA",
            text = "Abres la puertita de la estufa... está vacía. No queda ni un solo tronco.",
            soundCue = "[Chirriar metálico de la estufa]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "no hay leña",
            mood = PortraitMood.CONCERNED,
            soundCue = "[Chasquido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿no hay leña? el cobertizo debería estar lleno, eso es lo que Marley hizo",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val MARLEY_CHOICE = ActiveChoice(
        id = "connor_marley",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("marley", "¿Marley?")
        )
    )

    fun connorAfterMarleyChoice(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "El empleado que estaba en la vigilancia antes de ti.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Ella era una mujer determinada",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Cómo sea, más te vale que enciendas ese fuego si quieres quedarte durante la tormenta.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "la gasolina debería estar en tu cabaña, pero si no, siempre puedes tomar tus suministros en el cobertizo de almacenamiento.",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Fin de transmisión]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Voy a bajar las escaleras de la torre y buscar leña en el cobertizo.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 2. STORAGE SHED PROPS ----
    fun shedDeskLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "MUEBLE CON PAPELES",
            text = "Un viejo mueble de madera lleno de papeles de inventario, mapas doblados y recibos de suministros de la temporada pasada."
        )
    )

    fun shedGasAndGearLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "SUMINISTROS DEL COBERTIZO",
            text = "Ves un bidón con gasolina, un medidor de aire, repelente de osos y una linterna de repuesto cuidadosamente acomodados."
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Aquí está todo lo de emergencia. Para la estufa solo necesito la leña; la gasolina debe estar arriba en mi cabaña.",
            mood = PortraitMood.CALM
        )
    )

    fun shedBoardLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TABLERO Y PERCHERA",
            text = "Un tablero en la pared con notas, llaves viejas y listas de herramientas. Al lado hay una perchera con un suéter grueso y una silla de madera."
        )
    )

    fun shedShelfLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ESTANTE Y VENTANAS",
            text = "Un mueble vertical lleno de libros antiguos y cajas de cartón. Por las dos ventanas pequeñas solo se ve la oscuridad de los pinos."
        )
    )

    fun shedPickupWoodLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "MADERA APILADA",
            text = "Tomas unos troncos secos de la pila de madera bien apilada.",
            soundCue = "[Objeto obtenido: Leña cortada]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Perfecto. Ahora regreso arriba a la Torre 11 para encender la estufa.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 3. 4-STEP WOOD STOVE LIGHTING ----
    fun stovePlaceWoodLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ESTUFA DE LEÑA",
            text = "Colocas la leña cortada dentro de la estufa.",
            soundCue = "[Golpe seco de madera]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo. Ahora necesito el bidón de gasolina de la cabaña para rociar la madera.",
            mood = PortraitMood.CALM
        )
    )

    fun pickupGasCanLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "BIDÓN DE GASOLINA",
            text = "Recoges el bidón rojo de gasolina que estaba dentro de la cabaña.",
            soundCue = "[Objeto obtenido: Gasolina]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahora lo echo sobre el tronco dentro de la estufa.",
            mood = PortraitMood.CALM
        )
    )

    fun stovePourGasLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ESTUFA DE LEÑA",
            text = "Viertes un poco de gasolina sobre la madera. El olor fuerte llena el rincón.",
            soundCue = "[Líquido vertiéndose]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahora solo me faltan los cerillos para encenderla.",
            mood = PortraitMood.CALM
        )
    )

    fun pickupMatchesLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CERILLOS",
            text = "Tomas la caja de cerillos.",
            soundCue = "[Objeto obtenido: Cerillos]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "A encender la estufa.",
            mood = PortraitMood.CALM
        )
    )

    fun stoveLightFireLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ESTUFA DE LEÑA",
            text = "Enciendes un cerillo y la gasolina prende al instante. ¡Las llamas iluminan la estufa!",
            soundCue = "[Fuego crepitando con fuerza]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Bien... ahora cierro la puertita de la estufa para mantener el calor seguro.",
            mood = PortraitMood.CALM
        )
    )

    fun stoveCloseDoorLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ESTUFA DE LEÑA",
            text = "Cierras la puertita de hierro. El humo empieza a subir por la chimenea.",
            soundCue = "[Cierre metálico]"
        )
    )

    // ---- 4. CONNOR SMOKE CONFIRMATION ----
    fun connorSmokeConfirmLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¡Aja! Lo veo, veo el humo.",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chasquido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Es agradable ver la torre 11 viva de nuevo",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Ya has hecho el informe de la noche?",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Debo ir a la radio para contestarle a Connor.",
            mood = PortraitMood.CALM
        )
    )

    val REPORT_REPLY_CHOICE = ActiveChoice(
        id = "connor_report_reply",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("not_yet", "No, déjame ponerme con ello")
        )
    )

    fun connorReportOrderLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Será mejor que lo hagas entonces, aquí en Ironbark estás obligado a reportar cada noche antes de cerrar sesión.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "No quieres decepcionar a Mitch en tu primera noche",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Fin de transmisión]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Necesito revisar el clima antes de llenar el informe: brújula, binoculares, medidor de aire, termómetro y ver el cielo nocturno.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 5. OBSERVATION GEAR PICKUPS ----
    fun pickupCompassLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "BRÚJULA",
            text = "Tomas la brújula de orientación.",
            soundCue = "[Objeto obtenido: Brújula]"
        )
    )

    fun pickupBinocularsLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "BINOCULARES",
            text = "Tomas los binoculares. Puedes usarlos en la ventana norte o saliendo un momento al balcón de las escaleras para ver el cielo.",
            soundCue = "[Objeto obtenido: Binoculares]"
        )
    )

    fun pickupWindMeterLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "MEDIDOR DE AIRE",
            text = "Tomas el medidor de viento portátil. La pantalla verde marca 20 KNOTS.",
            soundCue = "[Objeto obtenido: Medidor de aire]"
        )
    )

    // ---- 6. CONNOR GOODNIGHT RADIO CALL ----
    fun connorGoodnightAlertLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB — CANAL 4",
            text = "*kssht...* Connor te está llamando antes de irse a dormir.",
            soundCue = "[Chasquido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Me recibes, chico nuevo?",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val GOODNIGHT_CHOICE_1 = ActiveChoice(
        id = "connor_gn_1",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("here", "Aquí mismo"),
            ChoiceOption("copy", "Torre 11, copiado")
        )
    )

    fun connorGoodnightMidLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Creo que voy a desconectarme por hoy",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Torre 12 fuera. Que tengas una buena noche, chico nuevo",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Que no te muerdan los insectos",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val GOODNIGHT_CHOICE_2 = ActiveChoice(
        id = "connor_gn_2",
        title = "DESPEDIRSE DE CONNOR",
        options = listOf(
            ChoiceOption("gn_tomorrow", "Buenas noches, Connor. Hablamos mañana"),
            ChoiceOption("gn_out", "Buenas noches. Cambio y fuera")
        )
    )

    fun afterGoodnightLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB",
            text = "*clic...* Silencio total en la Torre 11.",
            soundCue = "[Fin de transmisión]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Qué noche tan larga... Ya puedo apagar la luz y acostarme a dormir.",
            mood = PortraitMood.CALM
        )
    )
}
