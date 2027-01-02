package com.example.game

object PrologueMaps {
    // ---- DINER EXTERIOR PARKING LOT ----
    val DINER_EXT_FLOOR = PixelRect(26f, 84f, 428f, 128f)
    val DINER_EXT_BUILDING = PixelRect(114f, 24f, 252f, 66f)
    val DINER_EXT_PARKING_BAY = PixelRect(194f, 118f, 92f, 44f)
    val DINER_EXT_PARKED_CAR_1 = PixelRect(52f, 110f, 62f, 32f)
    val DINER_EXT_PARKED_CAR_2 = PixelRect(318f, 110f, 62f, 32f)
    val DINER_EXT_PARKED_CAR_3 = PixelRect(388f, 148f, 58f, 30f)

    val dinerExtColliders = listOf(
        DINER_EXT_BUILDING,
        DINER_EXT_PARKED_CAR_1,
        DINER_EXT_PARKED_CAR_2,
        DINER_EXT_PARKED_CAR_3
    )

    val dinerExtInteractables = listOf(
        Interactable(
            id = InteractableId.DINER_EXT_DOOR,
            label = "Entrar cafetería",
            kind = ActionKind.DOOR,
            zone = PixelRect(216f, 86f, 48f, 24f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.DINER_EXT_CAMPER,
            label = "Subir a camper",
            kind = ActionKind.CAR,
            zone = PixelRect(184f, 112f, 112f, 54f),
            promptOffsetY = -10f
        )
    )

    // ---- DINER INTERIOR ----
    val DINER_FLOOR = PixelRect(86f, 64f, 308f, 152f)
    val DINER_COUNTER = PixelRect(94f, 68f, 200f, 30f)
    val DINER_BOOTH_LEFT = PixelRect(96f, 134f, 52f, 40f)
    val DINER_BOOTH_RIGHT = PixelRect(184f, 134f, 52f, 40f)
    val DINER_BOOTH_BOTTOM = PixelRect(272f, 148f, 54f, 36f)
    val DINER_NPC_TABLE = PixelRect(342f, 128f, 40f, 24f)
    val DINER_JUKEBOX = PixelRect(356f, 70f, 28f, 26f)
    val DINER_PLANT = PixelRect(360f, 180f, 22f, 22f)

    val dinerColliders = listOf(
        DINER_COUNTER,
        DINER_BOOTH_LEFT,
        DINER_BOOTH_RIGHT,
        DINER_BOOTH_BOTTOM,
        DINER_NPC_TABLE,
        DINER_JUKEBOX,
        DINER_PLANT
    )

    val dinerInteractables = listOf(
        Interactable(
            id = InteractableId.DINER_COUNTER,
            label = "Bárbara",
            kind = ActionKind.PERSON,
            zone = PixelRect(132f, 92f, 30f, 24f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.DINER_BOOTH_LEFT,
            label = "Mesa izquierda",
            kind = ActionKind.FOOD,
            zone = PixelRect(90f, 128f, 64f, 54f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.DINER_BOOTH,
            label = "Mesa central",
            kind = ActionKind.FOOD,
            zone = PixelRect(178f, 126f, 64f, 56f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.DINER_BOOTH_BOTTOM,
            label = "Mesa derecha",
            kind = ActionKind.FOOD,
            zone = PixelRect(266f, 140f, 66f, 52f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.DINER_CUSTOMER_1,
            label = "Viajero",
            kind = ActionKind.PERSON,
            zone = PixelRect(102f, 96f, 26f, 24f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.DINER_CUSTOMER_MID,
            label = "Cliente",
            kind = ActionKind.PERSON,
            zone = PixelRect(165f, 96f, 28f, 24f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.DINER_CUSTOMER_2,
            label = "Camionera",
            kind = ActionKind.PERSON,
            zone = PixelRect(228f, 96f, 30f, 24f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.DINER_CUSTOMER_3,
            label = "Cliente",
            kind = ActionKind.PERSON,
            zone = PixelRect(334f, 114f, 52f, 44f),
            promptOffsetY = -18f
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

    // ---- BATHROOM INTERIOR (4-step: orinar -> bajar palanca -> lavar manos -> secar manos) ----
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
            zone = PixelRect(162f, 98f, 48f, 32f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.BATHROOM_FLUSH,
            label = "Bajar la palanca",
            kind = ActionKind.HAND,
            zone = PixelRect(212f, 92f, 46f, 30f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.BATHROOM_SINK,
            label = "Lavarse las manos",
            kind = ActionKind.WATER,
            zone = PixelRect(264f, 104f, 24f, 32f),
            promptOffsetX = 12f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.BATHROOM_TOWEL,
            label = "Secarse las manos",
            kind = ActionKind.HAND,
            zone = PixelRect(264f, 138f, 28f, 34f),
            promptOffsetX = 10f,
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
    val RANGER_BULLETIN = PixelRect(306f, 88f, 68f, 32f)
    val RANGER_CAMPER = PixelRect(44f, 160f, 106f, 52f)
    val RANGER_PARKING_BAY = PixelRect(40f, 152f, 114f, 60f)
    val RANGER_GATE_LEFT = PixelRect(36f, 102f, 46f, 24f)

    val rangerOutColliders = listOf(
        RANGER_BUILDING,
        RANGER_BULLETIN,
        RANGER_CAMPER,
        RANGER_GATE_LEFT
    )

    val rangerOutInteractables = listOf(
        Interactable(
            id = InteractableId.RANGER_BULLETIN_BOARD,
            label = "Tablero avisos",
            kind = ActionKind.EYE,
            zone = PixelRect(302f, 112f, 76f, 28f),
            promptOffsetY = -14f
        ),
        Interactable(
            id = InteractableId.RANGER_OFFICE_DOOR,
            label = "Oficina Billy",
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
            label = "Billy",
            kind = ActionKind.PERSON,
            zone = PixelRect(212f, 108f, 58f, 40f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.OFFICE_COMPUTER,
            label = "Computadora",
            kind = ActionKind.EYE,
            zone = PixelRect(196f, 108f, 32f, 22f),
            promptOffsetY = -14f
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

    // ---- NIGHT TRAIL: SMALL BRIDGE & FENCED SIGNAL TOWER ----
    val TRAIL_BRIDGE_FLOOR = PixelRect(22f, 92f, 436f, 118f)
    val TRAIL_SIGNAL_FENCE = PixelRect(298f, 64f, 84f, 72f)
    val bridgeColliders = listOf(
        TRAIL_SIGNAL_FENCE
    )
    val bridgeInteractables = listOf(
        Interactable(
            id = InteractableId.TRAIL_SIGNAL_TOWER,
            label = "Torre de señal",
            kind = ActionKind.EYE,
            zone = PixelRect(292f, 128f, 96f, 28f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.TRAIL_BRIDGE_EAST,
            label = "Seguir sendero →",
            kind = ActionKind.STAIRS,
            zone = PixelRect(418f, 124f, 42f, 62f),
            promptOffsetX = -10f,
            promptOffsetY = -12f
        )
    )

    // ---- NIGHT TRAIL: CROSSROADS SIGN (LEFT = TOWER 11, RIGHT = GOLD CREEK) ----
    val CROSSROADS_FLOOR = PixelRect(22f, 54f, 436f, 182f)
    val CROSSROADS_SIGN_POST = PixelRect(216f, 118f, 48f, 26f)
    val crossroadsColliders = listOf(
        CROSSROADS_SIGN_POST
    )
    val crossroadsInteractables = listOf(
        Interactable(
            id = InteractableId.CROSSROADS_SIGN,
            label = "Leer cartel",
            kind = ActionKind.EYE,
            zone = PixelRect(206f, 134f, 68f, 32f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.CROSSROADS_LEFT_TOWER,
            label = "← Torre 11 (170ft)",
            kind = ActionKind.STAIRS,
            zone = PixelRect(24f, 108f, 58f, 74f),
            promptOffsetX = 12f,
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CROSSROADS_RIGHT_GOLD_CREEK,
            label = "Gold Creek →",
            kind = ActionKind.EYE,
            zone = PixelRect(396f, 110f, 58f, 72f),
            promptOffsetX = -12f,
            promptOffsetY = -12f
        )
    )

    // ---- TOWER 11 BASE (DIRT ROAD + WOODEN OUTHOUSE + STORAGE SHED + STAIRS) ----
    val BASE_FLOOR = PixelRect(28f, 48f, 424f, 186f)
    val BASE_TOWER_FOOTPRINT = PixelRect(272f, 72f, 118f, 90f)
    val BASE_OUTHOUSE = PixelRect(54f, 84f, 46f, 48f)
    val BASE_SHED = PixelRect(138f, 68f, 68f, 38f)
    val BASE_SIGN = PixelRect(216f, 118f, 20f, 22f)
    val BASE_GENERATOR = PixelRect(398f, 118f, 34f, 28f)

    val baseColliders = listOf(
        BASE_TOWER_FOOTPRINT,
        BASE_OUTHOUSE,
        BASE_SHED,
        BASE_SIGN,
        BASE_GENERATOR
    )

    val baseInteractables = listOf(
        Interactable(
            id = InteractableId.TOWER_OUTHOUSE,
            label = "Baño portátil",
            kind = ActionKind.DOOR,
            zone = PixelRect(50f, 126f, 54f, 26f),
            promptOffsetY = -14f
        ),
        Interactable(
            id = InteractableId.BASE_SHED_DOOR,
            label = "Entrar cobertizo",
            kind = ActionKind.DOOR,
            zone = PixelRect(148f, 102f, 48f, 26f),
            promptOffsetY = -12f
        ),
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
            zone = PixelRect(204f, 112f, 44f, 38f),
            promptOffsetY = -14f
        ),
        Interactable(
            id = InteractableId.BASE_GENERATOR_P2500,
            label = "Generador P 2500",
            kind = ActionKind.SWITCH,
            zone = PixelRect(392f, 138f, 46f, 26f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.BASE_ESCAPE_CAMPER,
            label = "Subir al camper",
            kind = ActionKind.CAR,
            zone = PixelRect(24f, 138f, 96f, 44f),
            promptOffsetY = -14f
        ),
        Interactable(
            id = InteractableId.BASE_TO_CROSSROADS,
            label = "← Ir al sendero",
            kind = ActionKind.STAIRS,
            zone = PixelRect(20f, 146f, 32f, 54f),
            promptOffsetY = -10f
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
