package com.example.game

object PrologueMaps {
    // ---- DINER INTERIOR ----
    val DINER_FLOOR = PixelRect(86f, 64f, 308f, 152f)
    val DINER_COUNTER = PixelRect(94f, 68f, 200f, 30f)
    val DINER_BOOTH_LEFT = PixelRect(96f, 134f, 52f, 40f)
    val DINER_BOOTH_RIGHT = PixelRect(184f, 134f, 52f, 40f)
    val DINER_BOOTH_BOTTOM = PixelRect(272f, 148f, 54f, 36f)
    val DINER_JUKEBOX = PixelRect(356f, 70f, 28f, 26f)
    val DINER_PLANT = PixelRect(360f, 180f, 22f, 22f)

    val dinerColliders = listOf(
        DINER_COUNTER,
        DINER_BOOTH_LEFT,
        DINER_BOOTH_RIGHT,
        DINER_BOOTH_BOTTOM,
        DINER_JUKEBOX,
        DINER_PLANT
    )

    val dinerInteractables = listOf(
        Interactable(
            id = InteractableId.DINER_COUNTER,
            label = "Camarera",
            kind = ActionKind.PERSON,
            zone = PixelRect(126f, 94f, 120f, 26f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.DINER_BOOTH,
            label = "Sentarse",
            kind = ActionKind.FOOD,
            zone = PixelRect(178f, 126f, 64f, 56f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.DINER_BATHROOM_DOOR,
            label = "Baño",
            kind = ActionKind.DOOR,
            zone = PixelRect(306f, 62f, 40f, 24f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.DINER_EXIT_DOOR,
            label = "Salir a la camper",
            kind = ActionKind.CAR,
            zone = PixelRect(216f, 198f, 56f, 22f),
            promptOffsetY = -8f
        )
    )

    // ---- BATHROOM INTERIOR ----
    val BATH_FLOOR = PixelRect(156f, 74f, 168f, 128f)
    val BATH_STALL = PixelRect(160f, 76f, 52f, 42f)
    val BATH_URINAL = PixelRect(222f, 76f, 34f, 22f)
    val BATH_SINK = PixelRect(284f, 108f, 36f, 44f)

    val bathColliders = listOf(
        BATH_STALL,
        BATH_URINAL,
        BATH_SINK
    )

    val bathInteractables = listOf(
        Interactable(
            id = InteractableId.BATHROOM_TOILET,
            label = "Usar baño",
            kind = ActionKind.WATER,
            zone = PixelRect(162f, 94f, 92f, 34f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.BATHROOM_SINK,
            label = "Lavarse manos",
            kind = ActionKind.WATER,
            zone = PixelRect(268f, 104f, 24f, 52f),
            promptOffsetX = 12f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.BATHROOM_EXIT_DOOR,
            label = "Volver cafetería",
            kind = ActionKind.DOOR,
            zone = PixelRect(218f, 184f, 44f, 22f),
            promptOffsetY = -6f
        )
    )

    // ---- RANGER STATION EXTERIOR ----
    val RANGER_OUT_FLOOR = PixelRect(34f, 42f, 412f, 192f)
    val RANGER_BUILDING = PixelRect(130f, 44f, 164f, 78f)
    val RANGER_CAMPER = PixelRect(44f, 160f, 106f, 52f)
    val RANGER_GATE_LEFT = PixelRect(36f, 102f, 46f, 24f)

    val rangerOutColliders = listOf(
        RANGER_BUILDING,
        RANGER_CAMPER,
        RANGER_GATE_LEFT
    )

    val rangerOutInteractables = listOf(
        Interactable(
            id = InteractableId.RANGER_OFFICE_DOOR,
            label = "Oficina Jefe",
            kind = ActionKind.DOOR,
            zone = PixelRect(194f, 114f, 38f, 26f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.RANGER_PARK_SIGN,
            label = "Cartel Ironbark",
            kind = ActionKind.EYE,
            zone = PixelRect(90f, 108f, 34f, 24f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.RANGER_CAMPER,
            label = "Mi camper",
            kind = ActionKind.CAR,
            zone = PixelRect(48f, 148f, 102f, 20f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.RANGER_DIRT_PATH,
            label = "Camino Torre 11",
            kind = ActionKind.STAIRS,
            zone = PixelRect(396f, 128f, 48f, 54f),
            promptOffsetX = -8f,
            promptOffsetY = -10f
        )
    )

    // ---- RANGER OFFICE INTERIOR ----
    val OFFICE_FLOOR = PixelRect(114f, 68f, 252f, 142f)
    val OFFICE_DESK = PixelRect(190f, 88f, 100f, 28f)
    val OFFICE_CABINET_L = PixelRect(120f, 70f, 44f, 28f)
    val OFFICE_SHELF_R = PixelRect(318f, 70f, 44f, 28f)
    val OFFICE_CRATE = PixelRect(122f, 168f, 36f, 34f)

    val officeColliders = listOf(
        OFFICE_DESK,
        OFFICE_CABINET_L,
        OFFICE_SHELF_R,
        OFFICE_CRATE
    )

    val officeInteractables = listOf(
        Interactable(
            id = InteractableId.OFFICE_CHIEF,
            label = "Jefe Miller",
            kind = ActionKind.PERSON,
            zone = PixelRect(216f, 106f, 52f, 34f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.OFFICE_MAP,
            label = "Mapa del parque",
            kind = ActionKind.EYE,
            zone = PixelRect(310f, 92f, 52f, 26f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.OFFICE_EXIT_DOOR,
            label = "Salir",
            kind = ActionKind.DOOR,
            zone = PixelRect(216f, 192f, 48f, 22f),
            promptOffsetY = -6f
        )
    )

    // ---- TOWER 11 BASE (DIRT ROAD + STAIRS) ----
    val BASE_FLOOR = PixelRect(28f, 48f, 424f, 186f)
    val BASE_TOWER_FOOTPRINT = PixelRect(272f, 72f, 118f, 90f)
    val BASE_SIGN = PixelRect(196f, 118f, 20f, 22f)

    val baseColliders = listOf(
        BASE_TOWER_FOOTPRINT,
        BASE_SIGN
    )

    val baseInteractables = listOf(
        Interactable(
            id = InteractableId.TOWER_STAIRS,
            label = "Subir Torre 11",
            kind = ActionKind.STAIRS,
            zone = PixelRect(264f, 144f, 134f, 44f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.TOWER_SIGN,
            label = "Letrero Torre 11",
            kind = ActionKind.EYE,
            zone = PixelRect(184f, 112f, 44f, 38f),
            promptOffsetY = -14f
        )
    )

    // ---- CHOICES ----
    val FAMILY_REPLY_CHOICE = ActiveChoice(
        id = "family_reply",
        title = "RESPONDER A MAMÁ",
        options = listOf(
            ChoiceOption("ok_mom", "«Ya casi llego, te aviso al subir.»", "Respuesta tranquila"),
            ChoiceOption("joke_mom", "«Tranquila, no me comen los osos.»", "Respuesta con humor")
        )
    )

    val FOOD_MENU_CHOICE = ActiveChoice(
        id = "food_menu",
        title = "MENÚ DE LA CAFETERÍA",
        options = listOf(
            ChoiceOption("burger", "Hamburguesa con papas", "$12 · Clásico de carretera"),
            ChoiceOption("pancakes", "Hotcakes con café", "$10 · Dulce y caliente"),
            ChoiceOption("sandwich", "Sándwich de pavo y sopa", "$11 · Ligero para el viaje")
        )
    )

    val TIP_CHOICE = ActiveChoice(
        id = "tip_choice",
        title = "DEJAR PROPINA",
        options = listOf(
            ChoiceOption("10", "10% — Gracias", "Servicio estándar"),
            ChoiceOption("20", "20% — ¡Muy bueno!", "Propina amable"),
            ChoiceOption("30", "30% — Excelente", "Propina generosa")
        )
    )

    // ---- NARRATIVE SCRIPTS ----
    fun dayDriveStartLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RUTA 19 — 13:15",
            text = "Tu camper cruza la carretera entre pinos bajo el sol de la tarde. Faltan unas horas para llegar al Parque Estatal Ironbark.",
            soundCue = "[Motor constante sobre el asfalto]"
        ),
        DialogueLine(
            speaker = Speaker.MOM,
            speakerName = "SMS · MAMÁ",
            text = "«Hola hijo, ¿cómo vas en la carretera? Recuerda llevar agua y abrigarte bien en esa torre.»",
            soundCue = "[Vibración — Nuevo mensaje]",
            isPhoneMessage = true
        )
    )

    fun dayDriveAfterReplyLines(optionId: String): List<DialogueLine> {
        val jackReply = if (optionId == "joke_mom") {
            "«Tranquila ma, no me comen los osos. Solo voy a vigilar árboles todo el verano.»"
        } else {
            "«Ya casi llego, ma. Te escribo apenas suba a la torre.»"
        }
        return listOf(
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "SMS · TÚ",
                text = jackReply,
                isPhoneMessage = true
            ),
            DialogueLine(
                speaker = Speaker.MOM,
                speakerName = "SMS · MAMÁ",
                text = "«Cuídate mucho, Jack. Te quiere toda la familia. ♥»",
                soundCue = "[Mensaje recibido]",
                isPhoneMessage = true
            ),
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "Qué bueno saber que están pendientes... Uff, mi estómago ruge. Tengo muchísima hambre.",
                mood = PortraitMood.CALM,
                emotion = Emotion.EXCLAMATION
            ),
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "Allí adelante hay una cafetería de ruta. Voy a parar a comer algo antes de que anochezca.",
                mood = PortraitMood.CALM
            )
        )
    }

    fun foodOrderLines(foodId: String): Pair<String, List<DialogueLine>> {
        val dish = when (foodId) {
            "pancakes" -> "Hotcakes con café"
            "sandwich" -> "Sándwich de pavo y sopa"
            else -> "Hamburguesa con papas"
        }
        val waitressLine = when (foodId) {
            "pancakes" -> "¡Marchando unos hotcakes recién hechos con café negro bien cargado!"
            "sandwich" -> "Enseguida sale tu sándwich de pavo con sopa caliente del día."
            else -> "Una hamburguesa bien hecha con papas crujientes. ¡Buen provecho!"
        }
        return dish to listOf(
            DialogueLine(
                speaker = Speaker.WAITRESS,
                speakerName = "Camarera",
                text = waitressLine,
                soundCue = "[Campanilla de la cocina]"
            ),
            DialogueLine(
                speaker = Speaker.NARRATOR,
                speakerName = "CAFETERÍA",
                text = "Disfrutas de tu $dish mientras el sol empieza a bajar tras los ventanales.",
                soundCue = "[Cubiertos suaves sobre el plato]"
            ),
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "Estaba delicioso. Hora de pagar y dejar propina...",
                mood = PortraitMood.CALM
            )
        )
    }

    fun tipResultLines(tip: Int): List<DialogueLine> {
        val reply = when (tip) {
            30 -> "¡Muchísimas gracias, corazón! Qué detalle tan grande. Maneja con cuidado hacia el bosque."
            20 -> "¡Gracias por la propina! Suerte en tu turno en Ironbark."
            else -> "Gracias, buen viaje."
        }
        return listOf(
            DialogueLine(
                speaker = Speaker.WAITRESS,
                speakerName = "Camarera",
                text = reply,
                soundCue = "[Caja registradora]"
            ),
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "Uff... toda esa bebida hizo efecto. Me dan muchas ganas de ir al baño antes de volver a la camper.",
                mood = PortraitMood.CONCERNED,
                emotion = Emotion.QUESTION
            ),
            DialogueLine(
                speaker = Speaker.NARRATOR,
                speakerName = "OBJETIVO",
                text = "Entra al BAÑO en la esquina superior derecha de la cafetería."
            )
        )
    }

    fun nightDriveLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "RUTA 19 — 20:10",
            text = "Ya cayó la noche sobre la carretera. Solo las luces de tu camper cortan la oscuridad entre los pinos.",
            soundCue = "[Motor y viento nocturno]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Ahí está el letrero del Parque Estatal Ironbark. Debo presentarme en la oficina del guardabosques principal.",
            mood = PortraitMood.CALM
        )
    )

    fun chiefScareLines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Jefe Miller",
            text = "¡BOO! ¡Buenas noches, novato! ¡Deberías tocar antes de meterte a mi oficina!",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION,
            soundCue = "[¡Sobresalto repentino!]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "¡Diablos...! Perdone, jefe. Miré por la puerta y no vi a nadie adentro.",
            mood = PortraitMood.CONCERNED,
            emotion = Emotion.EXCLAMATION
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Jefe Miller",
            text = "Jajaja, tranquilo, siempre funciona. Soy el jefe Miller. Tú eres Jack Nelson, ¿cierto? Te toca cubrir la Torre 11.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Jefe Miller",
            text = "Tu trabajo es sencillo pero serio: enciende la estufa, haz café, revisa el mapa y manda reportes por radio CB a Connor en la Torre 12.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Jefe Miller",
            text = "Vigila cualquier fogata ilegal o movimiento extraño en el sendero norte. Y mantén la puerta cerrada de noche.",
            mood = PortraitMood.CONCERNED
        ),
        DialogueLine(
            speaker = Speaker.CHIEF,
            speakerName = "Jefe Miller",
            text = "Toma esta linterna, el camino de tierra afuera está como boca de lobo. Sigue el sendero hacia el este hasta las escaleras de tu torre.",
            mood = PortraitMood.CALM,
            soundCue = "[Objeto obtenido: Linterna]"
        )
    )
}
