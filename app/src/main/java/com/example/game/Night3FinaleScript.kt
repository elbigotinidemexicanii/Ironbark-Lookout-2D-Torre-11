package com.example.game

/**
 * Dialogue scripts for the Night 3 finale after Billy's supply visit:
 * weather report (23 knots, 58 °F, Cloud, 1, Jack) -> leftover lasagna from fridge ->
 * microwave + optional plague.exe zombie game -> eat on bed -> dirty dish in sink.
 */
object Night3FinaleScript {

    fun needReportLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo, dejaré la caja de suministros acomodada aquí en el suelo.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahora tengo que llenar el reporte de hoy. Revisaré el medidor de aire, el termómetro y entraré a la computadora.",
            mood = PortraitMood.CALM
        )
    )

    fun afterN3ReportLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Reporte enviado... qué noche tan larga.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Tengo bastante hambre. Recuerdo que me quedó lasaña del otro día en el refrigerador.",
            mood = PortraitMood.CALM
        )
    )

    fun takeLasagnaFromFridgeLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "REFRIGERADOR",
            text = "Sacas el recipiente con la lasaña que te quedó del otro día.",
            soundCue = "[Puerta del refrigerador]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Está helada... la meteré al microondas para calentarla.",
            mood = PortraitMood.CALM
        )
    )

    fun putLasagnaInMicrowaveLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "MICROONDAS",
            text = "Metes la lasaña en el microondas y cierras la puerta. Empieza a girar y zumbar suavemente.",
            soundCue = "[Zumbido suave del microondas]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Mientras se calienta un poquito, puedo hacer lo que sea... tal vez abrir plague.exe en la computadora.",
            mood = PortraitMood.CALM
        )
    )

    fun lasagnaReadyLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "MICROONDAS",
            text = "¡DING! La lasaña ya está caliente y lista.",
            soundCue = "[Campanilla del microondas]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Perfecto, ya quedó lista. Voy a sacarla del microondas para cenar.",
            mood = PortraitMood.CALM
        )
    )

    fun takeHotLasagnaLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "MICROONDAS",
            text = "Sacas la lasaña humeante del microondas.",
            soundCue = "[Vapor caliente]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Me la comeré mientras me siento en mi cama.",
            mood = PortraitMood.CALM
        )
    )

    fun afterEatingLasagnaLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Estaba muy buena... ya terminé de comer. Llevaré el traste al lavamanos.",
            mood = PortraitMood.CALM
        )
    )

    fun dishPlacedInSinkLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "LAVAMANOS",
            text = "Colocas el traste sucio dentro del lavamanos.",
            soundCue = "[Plato sobre el metal]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo... todo en orden por ahora. (Hasta aquí queda la historia hasta la próxima actualización).",
            mood = PortraitMood.CALM
        )
    )
}
