package com.example.game

/**
 * Verbatim Spanish dialogue & choices for the sequence after Silas/Connor's night call:
 * lights off & sleep -> yellow monologue -> "2 noches después" -> "9:18 PM" ->
 * Connor system update call -> Console update -> Power outage & Generator P 2500 ->
 * Portable bathroom mic detector -> "Una semana después".
 */
object Night5UpdateScript {

    const val MONOLOGUE_TEXT =
        "Mi inquietud crecía cada día que pasaba\n" +
            "entonces, cuando me despedí esa noche, pensé que sería solo un cambio de ambiente al que necesitaba acostumbrarme.\n" +
            "La extrañeza que había visto hasta ahora en esos bosques no era suficiente para causar alarma\n\n" +
            "Sin embargo, eso cambiaria pronto"

    val CONNOR_UPDATE_CHOICE_1 = ActiveChoice(
        id = "n5c_1",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("sure", "Seguro"),
            ChoiceOption("listening", "Te escucho"),
            ChoiceOption("what_is_it", "¿Que es?")
        )
    )

    val CONNOR_UPDATE_CHOICE_2 = ActiveChoice(
        id = "n5c_2",
        title = "Responde a Connor:",
        options = listOf(
            ChoiceOption("exit_thanks", "[Salir] gracias por hacérmelo saber."),
            ChoiceOption("how_update", "¿Cómo actualizo el ordenador?"),
            ChoiceOption("what_about", "¿De que trata?")
        )
    )

    fun needSleepAfterRadioLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ya fue suficiente por hoy. Apagaré la luz y me iré a dormir.",
            mood = PortraitMood.CALM
        )
    )

    fun connorUpdateStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Chico nuevo, ¿Tienes un minuto?",
            mood = PortraitMood.RADIO_FRIENDLY,
            soundCue = "[Chirrido de radio CB]"
        )
    )

    fun connorUpdateAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Bueno, buenas noticias, acabo de enterarme desde el cuartel central, dicen que tenemos una nueva actualización de sistema en el ordenador",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Mitch quería que te haga saber, dicen que hay una actualización de seguridad importante.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "No más fisgones, supongo",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    fun connorHowToUpdateLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Abre el programa «Console» en el ordenador y escribe HELP para ver los comandos. Luego revisa CHKUPD y usa UPDATE con el código de paquete.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Entendido, gracias por hacérmelo saber.",
            mood = PortraitMood.CALM
        )
    )

    fun connorWhatAboutLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins",
            text = "Un parche de seguridad para Rainbow OS y el sistema de reportes. Ábrelo desde «Console» en el escritorio.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Entendido, voy a actualizarlo ahora.",
            mood = PortraitMood.CALM
        )
    )

    fun powerOutageLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TORRE 11",
            text = "Un chasquido seco resuena en la cabaña. Todas las luces se apagan de golpe mientras la lluvia golpea con fuerza afuera.",
            soundCue = "[Apagón · Lluvia intensa]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Qué...? Se fue la luz y está lloviendo afuera. Tendré que bajar y echarle gasolina al generador P 2500.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        )
    )

    fun generatorRefueledLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "GENERADOR P 2500",
            text = "Llenas el tanque con gasolina y tiras de la cuerda de arranque. El motor ruge y las luces de la torre se encienden de nuevo.",
            soundCue = "[Motor del generador encendido]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Listo, ya regresaron las luces. Aprovechando que bajé, iré al baño portátil que está aquí cerca.",
            mood = PortraitMood.CALM
        )
    )

    fun afterOuthouseLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Qué alivio... con esta lluvia mejor subo rápido de vuelta a la Torre 11.",
            mood = PortraitMood.CALM
        )
    )
}
