package com.example.game

/**
 * Verbatim Spanish scripts, choices, and video scripts for the Night 2 Finale:
 * - Second firewood run to the shed & window shadow sighting
 * - Relighting the wood stove & unread messages from Kayla
 * - 19 knots / 46.5 °F / Cloud / 1 hiker report
 * - Pizza Pasta Bake casserole prep from fridge to oven
 * - Rainbow 98 videos (Employee Training.mp4 + Flash Drive Media: 3 videos)
 * - Verbatim Connor Hawkins bedtime radio call
 * - Eating casserole on bed, lights off, and 2:27 AM ending screen
 */
object Night2FinaleScript {
    // ---- 1. START SECOND FIREWOOD RUN ----
    fun startNeedFirewoodLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Se está enfriando rápido y casi no queda fuego en la chimenea. Tengo que bajar al cobertizo por más leña otra vez.",
            mood = PortraitMood.CONCERNED
        )
    )

    // ---- 2. SHED SHADOW PASSING BY WINDOW ----
    fun shedPickupWoodShadowLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "MADERA APILADA",
            text = "Tomas más troncos secos para la estufa de leña.",
            soundCue = "[Crujido de leña]"
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "VENTANA DEL COBERTIZO",
            text = "De reojo ves una sombra alta cruzar a lo lejos frente a la ventana del fondo...",
            soundCue = "[Pasos secos entre los pinos]",
            emotion = Emotion.EXCLAMATION
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Qué fue eso...? Mejor subo rápido a la Torre 11 con la leña.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    // ---- 3. STOVE RELIGHT + UNREAD KAYLA MESSAGES ----
    fun n2StoveLitAndKaylaUnreadLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "ESTUFA DE LEÑA",
            text = "Acomodas la nueva leña, avivas las brasas y cierras la puertita. La cabaña vuelve a calentarse.",
            soundCue = "[Fuego crepitando con fuerza]"
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TELÉFONO — SIN LEER",
            text = "Te acaban de llegar mensajes de tu hermana Kayla, pero decides no leerlos todavía.",
            soundCue = "[Vibración y tono de mensaje]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Luego reviso el teléfono. Primero tomo el medidor de aire, veo la temperatura y mando el reporte de esta noche.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 4. AFTER SERVICE REPORT ----
    fun afterN2ReportLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo el reporte. Qué hambre tengo... Voy al refrigerador a sacar los ingredientes y preparar lasaña.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 5. LASAGNA PREP & INTEGRATED KITCHEN OVEN ----
    fun afterCasserolePreppedLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo, armé la lasaña con los ingredientes correctos. Ahora la meto al horno integrado de la estufa de cocina.",
            mood = PortraitMood.CALM
        )
    )

    fun casseroleInOvenLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "HORNO DE LA ESTUFA",
            text = "Metes el molde de lasaña en el horno integrado de la cocina a 420 grados.",
            soundCue = "[Puerta metálica del horno]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mientras se hornea, voy a la computadora para ver «Employee Training.mp4» y revisar la carpeta «Flash Drive Media».",
            mood = PortraitMood.CALM
        )
    )

    // ---- 6. VERBATIM CONNOR HAWKINS BEDTIME RADIO CALL ----
    fun connorBedtimeStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Chico nuevo, ¿Estás ahí?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chasquido de radio CB]"
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Chico nuevo, ¿Me copias?",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val N2_CONNOR_CHOICE_1 = ActiveChoice(
        id = "n2_connor_1",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("what_is_it", "¿Que es eso?"),
            ChoiceOption("connor_q", "¿Connor?")
        )
    )

    fun connorBedtimeAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "*Bosteza*\nAcabo de reportar sus traseros a las autoridades",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val N2_CONNOR_CHOICE_2 = ActiveChoice(
        id = "n2_connor_2",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("good_job", "Buen trabajo"),
            ChoiceOption("what_said", "¿Que han dicho?")
        )
    )

    fun connorBedtimeAfterC2(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Espero que puedan rastrearlos y ponerlos en su lugar",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "*Bosteza*\nTe diré algo, creo que me iré a la cama ahora",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Se que ha sido un día duro pero estás haciendo un trabajo excelente allá arriba",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val N2_CONNOR_CHOICE_3 = ActiveChoice(
        id = "n2_connor_3",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("thanks_connor", "Gracias, Connor"),
            ChoiceOption("good_night_c3", "Buenas noches")
        )
    )

    fun connorBedtimeAfterC3(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "*Bosteza*\nTorre 12 desconectadose, cambio y fuera",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val N2_CONNOR_CHOICE_4 = ActiveChoice(
        id = "n2_connor_4",
        title = "DESPEDIRSE POR RADIO",
        options = listOf(
            ChoiceOption("good_nights", "Buenos noches"),
            ChoiceOption("over_and_out", "Cambio y fuera")
        )
    )

    fun afterConnorBedtimeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB",
            text = "*clic...* Torre 12 se ha desconectado.",
            soundCue = "[Fin de transmisión]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "La cena ya debe estar lista. Voy a sacar la cacerola del horno y me siento en la cama a comer.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 7. OVEN & EATING ----
    fun tookCasseroleFromOvenLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "HORNO DE LA ESTUFA",
            text = "Sacas el molde caliente de Pizza Pasta Bake. El queso mozzarella está perfectamente derretido.",
            soundCue = "[Vapor caliente]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Huele increíble. A sentarme en la cama para cenar.",
            mood = PortraitMood.CALM
        )
    )

    fun afterEatingLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Estuvo deliciosa. Ahora apago la luz y me voy a la cama a dormir.",
            mood = PortraitMood.CALM
        )
    )

    // ---- 8. RAINBOW 98 VIDEO SCRIPTS ----
    data class VideoSlide(
        val caption: String,
        val timestamp: String
    )

    data class VideoMeta(
        val id: String,
        val title: String,
        val durationLabel: String,
        val slides: List<VideoSlide>
    )

    val VIDEO_EMPLOYEE_TRAINING = VideoMeta(
        id = "employee_training",
        title = "Employee Training.mp4",
        durationLabel = "01:12",
        slides = listOf(
            VideoSlide(
                "«Bienvenido al Departamento Forestal de Ironbark. Este video contiene indicaciones obligatorias de seguridad.»",
                "00:08"
            ),
            VideoSlide(
                "«Mantenga siempre las luces apagadas después de medianoche y registre el clima cada noche en Rainbow 98.»",
                "00:24"
            ),
            VideoSlide(
                "«ATENCIÓN — Gente peligrosa: Desconfíe de desconocidos cerca de senderos cerrados o fogatas ilegales.»",
                "00:42"
            ),
            VideoSlide(
                "«Nunca baje de su torre de madrugada sin linterna y aerosol contra osos. Si escucha silbidos o voces, reporte por radio y cierre con llave.»",
                "01:01"
            )
        )
    )

    val VIDEO_PLANT_INTERVIEW = VideoMeta(
        id = "plant_interview",
        title = "Plant Interview.mp4",
        durationLabel = "00:48",
        slides = listOf(
            VideoSlide(
                "«ENTREVISTA BOTÁNICA — Ironbark 2001: La mayoría de los pinos de este sector superan los ochenta años.»",
                "00:10"
            ),
            VideoSlide(
                "«Curiosamente, en el sector norte la fauna se comporta muy silenciosa al caer el sol...»",
                "00:29"
            ),
            VideoSlide(
                "«No recomendamos acampar fuera de las áreas marcadas bajo ninguna circunstancia.»",
                "00:44"
            )
        )
    )

    val VIDEO_RON_ROSS = VideoMeta(
        id = "ron_ross",
        title = "Ron Ross.mp4",
        durationLabel = "00:55",
        slides = listOf(
            VideoSlide(
                "«Archivo local — Ron Ross: Grabación de patrullaje rutinario en el límite del parque.»",
                "00:12"
            ),
            VideoSlide(
                "«*Estática* ...creo que hay campistas otra vez en Gold Creek. Voy a apagar la cámara...»",
                "00:34"
            ),
            VideoSlide(
                "«[Cinta cortada abruptamente — 00:55]»",
                "00:52"
            )
        )
    )

    val VIDEO_CATS = VideoMeta(
        id = "cats",
        title = "Cats.mp4",
        durationLabel = "00:32",
        slides = listOf(
            VideoSlide(
                "«Miau~ Un par de gatos jugando con una caja de cartón en la estación central.»",
                "00:08"
            ),
            VideoSlide(
                "«El gato naranja persigue un punto rojo por toda la oficina de guardabosques.»",
                "00:19"
            ),
            VideoSlide(
                "«Al menos algo normal en esta memoria USB...»",
                "00:30"
            )
        )
    )

    fun videoById(id: String): VideoMeta = when (id) {
        VIDEO_EMPLOYEE_TRAINING.id -> VIDEO_EMPLOYEE_TRAINING
        VIDEO_PLANT_INTERVIEW.id -> VIDEO_PLANT_INTERVIEW
        VIDEO_RON_ROSS.id -> VIDEO_RON_ROSS
        else -> VIDEO_CATS
    }
}
