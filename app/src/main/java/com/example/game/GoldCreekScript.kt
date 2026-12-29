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

    // ---- 6. FINAL CONNOR HAWKINS RADIO DEBRIEF AFTER RETURNING FROM GOLD CREEK ----
    fun connorFinalStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "...",
            mood = PortraitMood.RADIO_STATIC,
            soundCue = "[Chasquido de radio CB]"
        )
    )

    val FINAL_CHOICE_1 = ActiveChoice(
        id = "final_c1",
        title = "LLAMAR POR RADIO",
        options = listOf(
            ChoiceOption("connor_copy", "Connor, ¿me copias?"),
            ChoiceOption("tower11_copy", "Torre 11, ¿me copias?")
        )
    )

    fun connorFinalAfterC1(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ey Connor, ¿Me copias?",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Fuerte y claro, chico nuevo",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Solo estaba cocinandome algo caliente- ...bueno, primero, ¿Cuál es tu situación?",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Seguí el humo hasta el campamento junto al agua. Había un cartel de no acampar y la fogata seguía encendida, pero no había nadie. La apagué usando una olla con agua.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Me estás tomando el pelo?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Me estás tomando el pelo?",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Hijo de fruta",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Nunca aprenden, verdad?",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val FINAL_CHOICE_2 = ActiveChoice(
        id = "final_c2",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("what_mean", "¿a qué te refieres?"),
            ChoiceOption("what_talking", "¿de que estás hablando?")
        )
    )

    fun connorFinalAfterC2(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Estoy cansado de esos bastardos, es increíble",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¿Ha estado sucediendo mucho?",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¡Es la tercera vez solo en este mes!",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "¿Notaste algo más en aquellos bosques?",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val FINAL_CHOICE_3 = ActiveChoice(
        id = "final_c3",
        title = "¿QUÉ LE CUENTAS A CONNOR?",
        options = listOf(
            ChoiceOption("nothing", "Nada realmente"),
            ChoiceOption("scream", "Mencionar el grito")
        )
    )

    fun connorFinalAfterC3(mentionedScream: Boolean): List<DialogueLine> {
        val jackReply = if (mentionedScream) {
            listOf(
                DialogueLine(
                    speaker = Speaker.JACK,
                    speakerName = "Jack Nelson",
                    text = "Sí... cerca del camino cerrado escuché algo moverse y un sonido como un grito entre los pinos. Grité preguntando quién era, pero nadie respondió.",
                    mood = PortraitMood.CONCERNED
                )
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.JACK,
                    speakerName = "Jack Nelson",
                    text = "Nada realmente.",
                    mood = PortraitMood.CALM
                )
            )
        }
        return jackReply + listOf(
            DialogueLine(
                speaker = Speaker.CONNOR,
                speakerName = "Connor Hawkins (Torre 12)",
                text = "Ya sabes, he escuchado de esos guarda parques que varios campistas han estado acudiendo en masa a aquella zona, últimamente por la desaparición de aquellos 3 niños",
                mood = PortraitMood.RADIO_STATIC
            )
        )
    }

    val FINAL_CHOICE_4 = ActiveChoice(
        id = "final_c4",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("kids_lost", "¿Se han perdido niños en esa zona?"),
            ChoiceOption("kid_disap", "¿Desaparición de niño?")
        )
    )

    fun connorFinalAfterC4(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Alrededor de hace un mes.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Estaba haciendo senderismo con sus familias, se salieron del camino y simplemente se desvanecieron. No ha habido rastros de ellos desde entonces.",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val FINAL_CHOICE_5 = ActiveChoice(
        id = "final_c5",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("what_campers", "¿Que tiene que ver eso con los campistas?"),
            ChoiceOption("what_happened", "¿Que les sucedió a esos niños?")
        )
    )

    fun connorFinalAfterC5(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "No lo sabemos, sus padres dijeron que un silbido los desvío del camino, es irreal",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "La gente ha empezado a difundir rumores de que la zona podría estar habitada por algunas \"entidades\"",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Es una locura, lo se.",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "se podría pensar que estos rumores asustarían a la gente pero aparentemente ha sido todo lo contrario",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "A veces solo desearía que fueran verdad",
            mood = PortraitMood.RADIO_STATIC
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Bueno... al menos ahora sabes porque Mitch tuvo que contratar personal en la torre 11 \"con urgencia\".",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val FINAL_CHOICE_6 = ActiveChoice(
        id = "final_c6",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("disturbing", "Eso es inquietante"),
            ChoiceOption("glad_duty", "Encantado de estar de servicio")
        )
    )

    fun connorFinalAfterC6(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Genial, de todos modos gracias por permanecer vigilante",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Debo comunicarme con las autoridades para que se encarguen de este alboroto a primera hora de la mañana, no podemos tolerar más a estos matones.",
            mood = PortraitMood.RADIO_FRIENDLY
        ),
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Si los encuentran me encargaré personalmente de que nunca pongan un pie en este bosque otra vez",
            mood = PortraitMood.RADIO_STATIC
        )
    )

    val FINAL_CHOICE_7 = ActiveChoice(
        id = "final_c7",
        title = "RESPONDER A CONNOR",
        options = listOf(
            ChoiceOption("agree", "Concuerdo"),
            ChoiceOption("update", "Manténme actualizado")
        )
    )

    fun connorFinalAfterC7(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CONNOR,
            speakerName = "Connor Hawkins (Torre 12)",
            text = "Estarás a salvo, chico nuevo. Cambio y fuera",
            mood = PortraitMood.RADIO_FRIENDLY
        )
    )

    val FINAL_CHOICE_8 = ActiveChoice(
        id = "final_c8",
        title = "DESPEDIRSE POR RADIO",
        options = listOf(
            ChoiceOption("you_too_out", "Tu también, cambio y fuera.")
        )
    )
}
