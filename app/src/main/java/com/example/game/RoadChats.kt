package com.example.game

/**
 * Full verbatim highway SMS sequence requested for Ironbark 2D:
 * 1) Mitch Scott conversation
 * 2) Kayla Nelson conversation (including Jack's Fire Lookout ID card photo)
 * 3) Jack's road monologue with passing oncoming semi-truck on the left lane
 * 4) Kayla's follow-up recommending the burger diner past Roseburg
 */
object RoadChats {
    fun fullDayDriveSequence(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RUTA 19 — 13:15",
            text = "Tu casa rodante avanza por la carretera rodeada de pinos. Vibra tu teléfono con un mensaje nuevo.",
            soundCue = "[Motor constante sobre el asfalto]"
        ),

        // ---- CONVERSATION 1: MITCH SCOTT ----
        mitch("Felicidades por la transferencia, ¿estás listo para el cambio?", cue = "[Nuevo SMS — Mitch Scott]"),
        mitch("Solo te contacto para contarte que fuiste asignado a la torre 11"),
        mitch("Bienvenido a bordo"),
        mitch("Soy Mitch por cierto, de Ironbark"),
        jackSms("Mitch Scott", "Gracias, Josh me contó mucho sobre ti, espero conocerte pronto :)"),
        jackSms("Mitch Scott", "Acabo de conseguir mi ID hoy"),
        mitch("Tu turno comienza el día 12"),
        jackSms("Mitch Scott", "Suena bien, estaré ahí - ¿algo que necesite saber?"),
        mitch("Tengo tus papeles, solo trae tu ID"),
        mitch("Josh me ha contado que el trabajo no es nada nuevo para ti, ¿puedo hacerte solo una pregunta?"),
        jackSms("Mitch Scott", "No sé contestar a eso"),
        jackSms("Mitch Scott", "Solo disfruto de la emoción"),
        jackSms("Mitch Scott", "O la falta de ella, supongo"),
        mitch("Lo siento, simplemente le hago esta pregunta a todos los que entran a esta área de trabajo"),
        mitch("Las personas entran para distraerse o \"descubrirse a sí mismos\" solo para que luego se vayan sin avisar, supongo que estarán mejor en un cubículo"),
        jackSms("Mitch Scott", "Para ser honesto contigo, entré a Ironhorse el año pasado sin saber qué esperar, pero me he vuelto más solitario"),
        jackSms("Mitch Scott", "Personalmente, no puedo con la vida de ciudad, aquí es donde pertenezco"),
        jackSms("Mitch Scott", "Y estoy seguro de que me adaptaré muy bien a Ironbark"),
        mitch("Bien, espero que te vaya mejor que la última chica"),
        jackSms("Mitch Scott", "¿Dónde puedo estacionar mi camioneta?"),
        mitch("Así que llegarás un viernes"),
        mitch("Simplemente estaciona tu camioneta detrás, en el estacionamiento de grava cerca de la puerta D"),
        jackSms("Mitch Scott", "De acuerdo"),
        mitch("Y desde allí irás a pie, toma el camino de Gold Creek"),
        mitch("Desde allí te tomará un par de horas hasta que llegues a tu torre"),
        jackSms("Mitch Scott", "De acuerdo, gracias"),
        mitch("Probablemente veas a Billy en la puerta, solo muéstrale tu ID"),

        // Transition between chats
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TELÉFONO",
            text = "Cierras la conversación con Mitch Scott y abres el chat con tu hermana, Kayla Nelson.",
            soundCue = "[Cambio de chat]"
        ),

        // ---- CONVERSATION 2: KAYLA NELSON ----
        kayla("Este nuevo gerente regional es un tonto", cue = "[Nuevo SMS — Kayla Nelson]"),
        kayla("Sinceramente, a veces pienso en que me gustaría tener un trabajo como tú"),
        kayla("Despertando con la naturaleza, lejos de la gente y cobrar solo por ver pasar el viento"),
        jackSms("Kayla Nelson", "Desearía que mi trabajo fuera así de fácil, Kay :)"),
        kayla("La verdad tuve suficiente de este trabajo"),
        kayla("Seguramente te acompañe la próxima temporada jeje"),
        jackSms("Kayla Nelson", "Como dije, siempre eres bienvenida aquí"),
        jackSms("Kayla Nelson", "Avísame si necesitas que hable con Josh"),
        kayla("Definitivamente es el momento para un cambio"),
        jackSms("Kayla Nelson", "Hablando de cambiar..."),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mira mi nueva identificación oficial:",
            isPhoneMessage = true,
            chatHeader = "Kayla Nelson",
            showIdCard = true,
            soundCue = "[Foto enviada]"
        ),
        kayla("Ironbark??"),
        jackSms("Kayla Nelson", "Me están asignando a Ironbark el próximo mes"),
        kayla("¿La siguiente después de Roseburg?"),
        jackSms("Kayla Nelson", "Sí, escuché que tienen cabañas de empleados más grandes y menos campistas"),
        kayla("Llámame"),
        kayla("Con papá, ¡te llamaré luego!"),
        kayla("¿Cómo se ve?"),
        jackSms("Kayla Nelson", "Sigo en mi camino, la camioneta quiso pinchar una llanta hoy, de todos los días"),
        kayla("¿Ya pasaste Roseburg?"),
        jackSms("Kayla Nelson", "No, ¿por qué?"),

        // Close Kayla chat -> road monologue & passing semi-truck!
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RUTA 19",
            text = "Cierras la conversación con tu hermana Kayla y vuelves la mirada al asfalto.",
            soundCue = "[Viento suave por la ventanilla]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "He vivido una vida muy solitaria...",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ayuda a calmar mi mente, a mantener los recuerdos a raya.",
            mood = PortraitMood.CALM,
            soundCue = "[Un tráiler pasa a gran velocidad por la izquierda]",
            triggerTruckPass = true
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Siempre me ha encantado el aire libre.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Estar rodeado de naturaleza me dio felicidad.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "En el bosque me sentí como estar en casa.",
            mood = PortraitMood.CALM
        ),

        // ---- CONVERSATION 3: KAYLA RECOMMENDS THE DINER ----
        kayla("Recuerdo que hay un restaurante pasando por Roseburg", cue = "[Nuevo SMS — Kayla Nelson]"),
        kayla("Tienen las mejores hamburguesas de la ciudad"),
        kayla("TIENES que probarlas"),
        jackSms("Kayla Nelson", "Realmente podría tener una buena comida antes de comenzar el trabajo, gracias Kay :)"),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RUTA 19",
            text = "Cierras la conversación con tu hermana Kayla y sigues tu camino hasta divisar la cafetería.",
            soundCue = "[Frenos suaves en el estacionamiento]"
        )
    )

    private fun mitch(text: String, cue: String? = null) = DialogueLine(
        speaker = Speaker.MITCH,
        speakerName = "Mitch Scott",
        text = text,
        isPhoneMessage = true,
        chatHeader = "Mitch Scott",
        soundCue = cue
    )

    private fun kayla(text: String, cue: String? = null) = DialogueLine(
        speaker = Speaker.KAYLA,
        speakerName = "Kayla Nelson",
        text = text,
        isPhoneMessage = true,
        chatHeader = "Kayla Nelson",
        soundCue = cue
    )

    private fun jackSms(header: String, text: String) = DialogueLine(
        speaker = Speaker.JACK,
        speakerName = "Jack Nelson",
        text = text,
        isPhoneMessage = true,
        chatHeader = header
    )
}
