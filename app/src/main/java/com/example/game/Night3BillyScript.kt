package com.example.game

/**
 * Verbatim Spanish script and choices for the Night 3 Billy supply visit
 * (knocking on door -> dark shadow turns out to be Billy -> supply box handover ->
 * northern woods warning -> skull mention -> Billy leaves -> close door -> place box on floor).
 */
object Night3BillyScript {

    fun knockAtDoorLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "PUERTA PRINCIPAL",
            text = "*Toc, toc, toc*"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Alguien está tocando la puerta...?",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    fun shadowRevealAndBillyStart(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "PUERTA PRINCIPAL",
            text = "Una sombra está parada afuera... es Billy."
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Santo cielo, ¿ Que te hizo tardar tanto tiempo alli?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "He estado golpeando a la puerta por horas, me han pedido que vea si estabas bien.",
            mood = PortraitMood.CALM
        )
    )

    val BILLY_CHOICE_1 = ActiveChoice(
        id = "n3b_1",
        title = "RESPONDER A BILLY",
        options = listOf(
            ChoiceOption("b1_a", "Estaba asistiendo a un senderista perdido"),
            ChoiceOption("b1_b", "Apenas terminando el informe"),
            ChoiceOption("b1_c", "No mucho")
        )
    )

    fun billyAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "¿A esta hora?", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "Que dios sea piadoso", mood = PortraitMood.CONCERNED),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Da igual, tengo tus suministros de torre aquí, solo lo usualmente esencial.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "Aquí tienes", mood = PortraitMood.CALM),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Siento que voy a desmayarme si sigo  sosteniendo esto un segundo más",
            mood = PortraitMood.CALM
        )
    )

    val BILLY_CHOICE_2 = ActiveChoice(
        id = "n3b_2",
        title = "CAJA DE SUMINISTROS",
        options = listOf(
            ChoiceOption("b2_a", "Tomar suministros")
        )
    )

    fun billyAfterTakingBox(): List<DialogueLine> = listOf(
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "¿Que estuviste haciendo anoche?", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.JACK, speakerName = "Jack Nelson", text = "¿Que quieres decir?", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "Al norte, ¿Porque estabas ahí?", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "Yo no andaría ahi, colega", mood = PortraitMood.CONCERNED),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Me han pedido investigar el humo de una fogata",
            mood = PortraitMood.CALM
        ),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "Oh, que dios se apiade...", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "alla arriba hay cosas horribles, colega", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "linces rojos y osos...", mood = PortraitMood.CONCERNED),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Ve con cuidado, colega, estos bosques no son normales y hay cosas por ahí a las que les encantaría tener un pedazo de ti.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Sin mencionar que estarías bastante lejos como para recibir ayuda si algo sucediera.",
            mood = PortraitMood.CONCERNED
        )
    )

    val BILLY_CHOICE_3 = ActiveChoice(
        id = "n3b_3",
        title = "RESPONDER A BILLY",
        options = listOf(
            ChoiceOption("b3_a", "..."),
            ChoiceOption("b3_b", "He tenido suficiente para mantenerme ocupado aquí")
        )
    )

    fun billyAfterC3(): List<DialogueLine> = listOf(
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "Totalmente, es un trabajo ocupado", mood = PortraitMood.CALM),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "He estado oyendo que has estado un poco al limite.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "¿Todo bien?", mood = PortraitMood.CONCERNED)
    )

    val BILLY_CHOICE_4 = ActiveChoice(
        id = "n3b_4",
        title = "RESPONDER A BILLY",
        options = listOf(
            ChoiceOption("b4_a", "Solo estoy acostumbrandome al nuevo entorno"),
            ChoiceOption("b4_b", "[Mencionar el cráneo]")
        )
    )

    fun billyAfterC4(): List<DialogueLine> = listOf(
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "¡Así se habla!", mood = PortraitMood.CALM),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "¿Notaste algo inusual en tu caminata al norte ayer??",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Encontré un cráneo con cuernos y tres velas encendidas afuera de mi puerta.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "...", mood = PortraitMood.CONCERNED),
        DialogueLine(speaker = Speaker.CHIEF, speakerName = "Billy", text = "Oh, que dios se apiade...", mood = PortraitMood.CONCERNED),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "¿Tomaste una foto antes de limpiarlo?",
            mood = PortraitMood.CONCERNED
        )
    )

    val BILLY_CHOICE_5 = ActiveChoice(
        id = "n3b_5",
        title = "RESPONDER A BILLY",
        options = listOf(
            ChoiceOption("b5_a", "No"),
            ChoiceOption("b5_b", "No he pensado acerca de ello")
        )
    )

    fun billyAfterC5(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Sabes que es mejor no pensar en estás cosas, colega.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "Además, no podemos hacer nada sin la evidencia.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Billy",
            text = "De cualquier forma, se está haciendo tarde, mejor me voy yendo. Solo sigue vigilando.",
            mood = PortraitMood.CALM
        )
    )

    val BILLY_CHOICE_6 = ActiveChoice(
        id = "n3b_6",
        title = "DESPEDIRSE DE BILLY",
        options = listOf(
            ChoiceOption("b6_a", "Gracias por los suministros")
        )
    )

    fun boxPlacedLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo, dejaré la caja de suministros acomodada aquí en el suelo.",
            mood = PortraitMood.CALM
        )
    )
}
