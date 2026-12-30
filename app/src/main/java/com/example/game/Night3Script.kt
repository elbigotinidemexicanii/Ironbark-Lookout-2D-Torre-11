package com.example.game

/**
 * Verbatim Spanish dialogue script and choices for Night 3
 * (from waking up at 2:27 AM through the horned skull sighting,
 * Connor Hawkins radio call, Noche 3 monologue, and 8:34 PM dusk ending).
 */
object Night3Script {

    fun wake227Lines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "2:27 AM",
            text = "Me desperté de golpe, sin una pizca de sueño."
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Algo pasó frente a la ventana... No debo prender la luz.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    fun standingWithShadowLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Hay alguien parado afuera... tiene cuernos.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TORRE 11",
            text = "Quédate en silencio y no prendas la luz. Espera a que se vaya."
        )
    )

    fun hornedShadowLeftLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Las sombras se fueron... voy a abrir la puerta para revisar.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.QUESTION
        )
    )

    const val SKULL_THOUGHT = "No sabía que hacer con eso en el momento"

    fun afterClosingDoorLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "La única cosa lógica que pensé es en contactar con Connor",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.SILENCE
        )
    )

    // --- Connor Hawkins Radio Call ---
    fun radioStaticLine(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB",
            text = "*Estática*"
        )
    )

    fun radioDoubleStaticLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB",
            text = "*Estática*"
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RADIO CB",
            text = "*Estática*"
        )
    )

    val N3_CHOICE_1 = ActiveChoice(
        id = "n3_connor_1",
        title = "INTENTAR CONTACTAR CON CONNOR",
        options = listOf(
            ChoiceOption("c1_a", "Connor, ¿Me copias?"),
            ChoiceOption("c1_b", "Despierta")
        )
    )

    val N3_CHOICE_2 = ActiveChoice(
        id = "n3_connor_2",
        title = "RADIO CB — ESTÁTICA",
        options = listOf(
            ChoiceOption("c2_a", "¿Me copias?"),
            ChoiceOption("c2_b", "Necesito hablarte, es urgente")
        )
    )

    fun connorEllipsisLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "...",
            mood = PortraitMood.CALM
        )
    )

    val N3_CHOICE_3 = ActiveChoice(
        id = "n3_connor_3",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("c3_a", "¿Hola?"),
            ChoiceOption("c3_b", "¿Estás ahí?")
        )
    )

    fun connorWhatTimeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "¿Tienes idea de que hora es?",
            mood = PortraitMood.CONCERNED
        )
    )

    val N3_CHOICE_4 = ActiveChoice(
        id = "n3_connor_4",
        title = "EXPLICAR A CONNOR",
        options = listOf(
            ChoiceOption("c4_a", "Hay algo fuera de mi puerta"),
            ChoiceOption("c4_b", "Hay algo inquietante en este lugar")
        )
    )

    fun connorSoundsLikeMarleyLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Ahora estás comenzando a sonar justo como marley, ¿Que paso?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Encontré un cráneo con cuernos sobre la baranda afuera de mi puerta, con tres velas encendidas debajo...",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "*Suspira*",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Te diré algo, chico nuevo-",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Probablemente es mejor ignorar a estos chicos jugando, sospecho que eso es lo que intentaron con Marley",
            mood = PortraitMood.CALM
        )
    )

    val N3_CHOICE_5 = ActiveChoice(
        id = "n3_connor_5",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("c5_a", "No creo que estos sean chicos jugando"),
            ChoiceOption("c5_b", "¿Que tal si no es una broma?")
        )
    )

    fun connorKidsCreativeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Estos niños pueden ser bastante creativos con estás bromas, ven demasiadas películas de terror, quizás pensaron que sería divertido.",
            mood = PortraitMood.CALM
        )
    )

    val N3_CHOICE_6 = ActiveChoice(
        id = "n3_connor_6",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("c6_a", "Se siente como algún ritual real"),
            ChoiceOption("c6_b", "Esto es en serio, ¿No lo entiendes?")
        )
    )

    fun connorLockDoorLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "No nos dejemos llevar, chico nuevo.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Estamos en el medio de la nada.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "De acuerdo, esto es lo que haremos. Enviaré a alguien a ver cómo estás mañana",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Por el momento, solo bloquea la puerta, respira profundamente e intenta descansar un poco. No podemos hacer mucho en la obscuridad.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Se hará de dua antes de que te des cuenta.",
            mood = PortraitMood.CALM
        )
    )

    val N3_CHOICE_7 = ActiveChoice(
        id = "n3_connor_7",
        title = "TERMINAR LLAMADA",
        options = listOf(
            ChoiceOption("c7_a", "[Salir]..."),
            ChoiceOption("c7_b", "[Salir] Perdona por molestar"),
            ChoiceOption("c7_c", "[Salir] Buenas noches Connor")
        )
    )

    fun afterRadioThoughts(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Lo que dijo Connor no tenía ningún sentido",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Pero no había mucho más que pudiera hacer en la obscuridad",
            mood = PortraitMood.CONCERNED
        )
    )

    val MONOLOGUE_LINES = listOf(
        "al día siguiente, me desperté sin estar seguro de si la noche anterior era real o solo un sueño",
        "Connor intento razonarlo como una broma inofensiva de algunos niños",
        "Pero hay algo en esa noche que simplemente se sintió más obscuro",
        "Hay algo extraño sucediendo en esos bosques"
    )
}
