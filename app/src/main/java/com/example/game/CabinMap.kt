package com.example.game

object CabinMap {
    const val INTERNAL_WIDTH = 480
    const val INTERNAL_HEIGHT = 270

    // Outer balcony deck around Tower 11
    const val BALCONY_LEFT = 104
    const val BALCONY_TOP = 32
    const val BALCONY_RIGHT = 376
    const val BALCONY_BOTTOM = 236

    // Cabin interior wall bounds
    const val CABIN_LEFT = 120
    const val CABIN_TOP = 46
    const val CABIN_RIGHT = 360
    const val CABIN_BOTTOM = 218

    // Walkable interior floor bounds
    const val FLOOR_LEFT = 126f
    const val FLOOR_TOP = 66f
    const val FLOOR_RIGHT = 354f
    const val FLOOR_BOTTOM = 212f

    // Player spawn in the center rug
    const val SPAWN_X = 240f
    const val SPAWN_Y = 150f

    // Props (visual + solid collision rectangles) — logical zoned Tower 11 layout:
    // North: Work desk (Radio CB + PC + Phone) & Map table
    // West: Bedroom & Heating (Bed -> Closet -> Wood Fireplace/Chimney)
    // East: Kitchen Line (Stove w/ integrated Oven -> Counter/Coffee/Microwave -> Sink -> Fridge)
    val DESK_RECT = PixelRect(164f, 66f, 88f, 22f)
    val MAP_TABLE_RECT = PixelRect(264f, 66f, 52f, 22f)
    val BED_RECT = PixelRect(126f, 76f, 30f, 48f)
    val CLOSET_RECT = PixelRect(126f, 134f, 26f, 34f)
    val STOVE_RECT = PixelRect(126f, 178f, 30f, 30f) // Wood-burning heating fireplace/chimney (SW)
    val KITCHEN_STOVE_RECT = PixelRect(324f, 78f, 30f, 28f) // Cooking stove w/ integrated oven (NE)
    val COUNTER_RECT = PixelRect(326f, 110f, 28f, 36f) // Coffee maker + Microwave
    val SINK_RECT = PixelRect(326f, 150f, 28f, 24f) // Kitchen sink/lavamanos
    val FRIDGE_RECT = PixelRect(324f, 178f, 30f, 34f) // Fridge at end of kitchen line
    val DOOR_RECT = PixelRect(224f, 208f, 32f, 12f)
    val RUG_RECT = PixelRect(198f, 124f, 84f, 44f)
    val STOOL_RECT = PixelRect(190f, 96f, 14f, 10f)

    // Solid collision obstacles inside the cabin
    val colliders: List<PixelRect> = listOf(
        DESK_RECT,
        MAP_TABLE_RECT,
        BED_RECT,
        CLOSET_RECT,
        STOVE_RECT,
        KITCHEN_STOVE_RECT,
        COUNTER_RECT,
        SINK_RECT,
        FRIDGE_RECT
    )

    // All interactive hotspots inside Tower 11
    val interactables: List<Interactable> = listOf(
        Interactable(
            id = InteractableId.RADIO_DESK,
            label = "Radio CB",
            kind = ActionKind.RADIO,
            zone = PixelRect(158f, 80f, 34f, 26f),
            promptOffsetX = -6f,
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.CABIN_COMPUTER,
            label = "Computadora",
            kind = ActionKind.EYE,
            zone = PixelRect(192f, 80f, 34f, 26f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.PHONE,
            label = "Teléfono",
            kind = ActionKind.PHONE,
            zone = PixelRect(226f, 80f, 28f, 26f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.PARK_MAP,
            label = "Pizarrón / Mapa",
            kind = ActionKind.EYE,
            zone = PixelRect(260f, 80f, 56f, 26f),
            promptOffsetY = -18f
        ),
        Interactable(
            id = InteractableId.CABIN_SUITCASE_SPOT,
            label = "Dejar maleta",
            kind = ActionKind.HAND,
            zone = PixelRect(160f, 124f, 34f, 30f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.BED,
            label = "Cama",
            kind = ActionKind.BED,
            zone = PixelRect(148f, 78f, 20f, 46f),
            promptOffsetX = -14f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.CLOSET,
            label = "Clóset",
            kind = ActionKind.CLOSET,
            zone = PixelRect(146f, 134f, 20f, 34f),
            promptOffsetX = -14f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.STOVE,
            label = "Chimenea",
            kind = ActionKind.FIRE,
            zone = PixelRect(148f, 176f, 24f, 32f),
            promptOffsetX = -12f,
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CABIN_KITCHEN_OVEN,
            label = "Estufa / Horno",
            kind = ActionKind.FOOD,
            zone = PixelRect(306f, 78f, 24f, 28f),
            promptOffsetX = 12f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.COFFEE_MAKER,
            label = "Cafetera",
            kind = ActionKind.COFFEE,
            zone = PixelRect(308f, 108f, 22f, 20f),
            promptOffsetX = 12f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.CABIN_MICROWAVE,
            label = "Microondas",
            kind = ActionKind.FOOD,
            zone = PixelRect(308f, 128f, 22f, 20f),
            promptOffsetX = 12f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.CABIN_SINK,
            label = "Lavamanos",
            kind = ActionKind.WATER,
            zone = PixelRect(308f, 150f, 22f, 24f),
            promptOffsetX = 12f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.FRIDGE,
            label = "Refrigerador",
            kind = ActionKind.FRIDGE,
            zone = PixelRect(306f, 178f, 24f, 34f),
            promptOffsetX = 12f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.SOUTH_DOOR,
            label = "Puerta",
            kind = ActionKind.DOOR,
            zone = PixelRect(220f, 198f, 40f, 18f),
            promptOffsetY = -6f
        ),
        Interactable(
            id = InteractableId.LIGHT_SWITCH,
            label = "Luz",
            kind = ActionKind.SWITCH,
            zone = PixelRect(260f, 198f, 24f, 18f),
            promptOffsetY = -6f
        ),
        Interactable(
            id = InteractableId.WINDOW_NORTH,
            label = "Ventana N",
            kind = ActionKind.EYE,
            zone = PixelRect(126f, 64f, 32f, 12f),
            promptOffsetY = -14f
        ),
        Interactable(
            id = InteractableId.WINDOW_WEST,
            label = "Ventana O",
            kind = ActionKind.EYE,
            zone = PixelRect(124f, 122f, 16f, 14f),
            promptOffsetX = -6f,
            promptOffsetY = -8f
        ),
        Interactable(
            id = InteractableId.WINDOW_EAST,
            label = "Ventana E",
            kind = ActionKind.EYE,
            zone = PixelRect(340f, 66f, 16f, 12f),
            promptOffsetX = 6f,
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.CABIN_GAS_CAN,
            label = "Bidón de gasolina",
            kind = ActionKind.HAND,
            zone = PixelRect(166f, 182f, 26f, 24f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CABIN_MATCHES,
            label = "Cerillos",
            kind = ActionKind.FIRE,
            zone = PixelRect(190f, 182f, 24f, 24f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CABIN_COMPASS,
            label = "Brújula",
            kind = ActionKind.EYE,
            zone = PixelRect(262f, 108f, 26f, 22f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CABIN_BINOCULARS,
            label = "Binoculares",
            kind = ActionKind.EYE,
            zone = PixelRect(202f, 174f, 26f, 22f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CABIN_WIND_METER,
            label = "Medidor de aire",
            kind = ActionKind.EYE,
            zone = PixelRect(272f, 142f, 26f, 24f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CABIN_THERMOMETER,
            label = "Termómetro",
            kind = ActionKind.EYE,
            zone = PixelRect(288f, 194f, 24f, 20f),
            promptOffsetY = -8f
        ),
        Interactable(
            id = InteractableId.CABIN_BEAR_SPRAY,
            label = "Aerosol contra osos",
            kind = ActionKind.HAND,
            zone = PixelRect(228f, 108f, 26f, 22f),
            promptOffsetY = -12f
        )
    )

    val ambientCues: List<String> = listOf(
        "[Viento suave entre los pinos]",
        "[Crujido leve de madera en la torre]",
        "[Estática lejana en la radio CB]",
        "[Una rama golpea el cristal... o no]"
    )

    fun introDialogue(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TORRE 11 — ATARDECER",
            text = "Día 1 en el Parque Estatal Ironbark. El bosque se ve en calma desde aquí arriba.",
            soundCue = "[Viento suave entre los pinos]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Bueno... mi primera noche de turno. Mejor preparo café, enciendo la estufa, reviso el mapa y aviso a Connor por radio.",
            mood = PortraitMood.CALM,
            emotion = Emotion.SILENCE
        )
    )

    fun buildDialogueFor(id: InteractableId, p: CabinProgress): Pair<List<DialogueLine>, CabinProgress> {
        return when (id) {
            InteractableId.RADIO_DESK -> {
                when {
                    !p.checkedInConnor -> {
                        val lines = listOf(
                            DialogueLine(
                                speaker = Speaker.CONNOR,
                                speakerName = "Connor (Torre 12)",
                                text = "*kssht* ¿Me copias, novato? Bienvenido a la Torre 11. ¿Qué tal la vista desde el nido?",
                                mood = PortraitMood.RADIO_FRIENDLY,
                                soundCue = "[Chasquido de radio CB]"
                            ),
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Te copio claro, Connor. Un poco solitario, pero tranquilo. El atardecer está despejado.",
                                mood = PortraitMood.CALM
                            ),
                            DialogueLine(
                                speaker = Speaker.CONNOR,
                                speakerName = "Connor (Torre 12)",
                                text = "Disfrútalo mientras dure. Hazte un café, revisa el mapa de sectores y dime cómo ves el clima antes de que caiga la noche.",
                                mood = PortraitMood.RADIO_FRIENDLY
                            )
                        )
                        lines to p.copy(checkedInConnor = true)
                    }
                    p.mapChecked && !p.reportSent -> {
                        val lines = listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Connor, aquí Torre 11. Visibilidad buena hacia Lazy Trail. Sin humo ni fogatas por ahora.",
                                mood = PortraitMood.CALM,
                                soundCue = "[Chasquido de radio CB]"
                            ),
                            DialogueLine(
                                speaker = Speaker.CONNOR,
                                speakerName = "Connor (Torre 12)",
                                text = "Anotado, Jack. Quédate atento al sector norte cuando oscurezca... esta semana hubo reportes raros cerca del sendero.",
                                mood = PortraitMood.RADIO_STATIC,
                                emotion = Emotion.QUESTION
                            ),
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "¿Raros cómo?",
                                mood = PortraitMood.CONCERNED
                            ),
                            DialogueLine(
                                speaker = Speaker.CONNOR,
                                speakerName = "Connor (Torre 12)",
                                text = "*kssht* Nada, seguro campistas perdidos. Solo mantén la puerta cerrada si escuchas algo abajo. Cambio y fuera.",
                                mood = PortraitMood.RADIO_STATIC,
                                soundCue = "[Estática breve en la frecuencia]"
                            )
                        )
                        lines to p.copy(reportSent = true, nightMood = true)
                    }
                    p.reportSent -> {
                        val lines = listOf(
                            DialogueLine(
                                speaker = Speaker.NARRATOR,
                                speakerName = "RADIO CB — CANAL 4",
                                text = "*ksshhhhht...* Solo responde un zumbido constante de estática.",
                                soundCue = "[Estática persistente en la radio]"
                            ),
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Debe ser la interferencia de las montañas. Ya volverá la señal.",
                                mood = PortraitMood.CONCERNED,
                                emotion = Emotion.SILENCE
                            )
                        )
                        lines to p
                    }
                    else -> {
                        val lines = listOf(
                            DialogueLine(
                                speaker = Speaker.CONNOR,
                                speakerName = "Connor (Torre 12)",
                                text = "*kssht* ¿Ya revisaste el mapa de la mesa? Cuando tengas los sectores claros mándame el reporte.",
                                mood = PortraitMood.RADIO_FRIENDLY,
                                soundCue = "[Chasquido de radio CB]"
                            )
                        )
                        lines to p
                    }
                }
            }

            InteractableId.PARK_MAP -> {
                val lines = if (!p.mapChecked) {
                    listOf(
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "Torre 11 al centro, Torre 12 al este... y Lazy Trail cruza justo debajo de mis ventanales norte.",
                            mood = PortraitMood.CALM,
                            emotion = Emotion.EXCLAMATION,
                            soundCue = "[Crujido suave de papel]"
                        ),
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "Perfecto. Ya puedo enviar el reporte de visibilidad por la radio CB.",
                            mood = PortraitMood.CALM
                        )
                    )
                } else {
                    listOf(
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "Alguien marcó con lápiz rojo un círculo cerca del viejo sendero... mejor no me distraigo con eso.",
                            mood = PortraitMood.CONCERNED,
                            emotion = Emotion.QUESTION
                        )
                    )
                }
                lines to p.copy(mapChecked = true)
            }

            InteractableId.LOGBOOK -> {
                val lines = listOf(
                    DialogueLine(
                        speaker = Speaker.NARRATOR,
                        speakerName = "CUADERNO DE REGISTRO",
                        text = "«18:45 — Relevo completado en Torre 11. Cielo despejado, viento ligero del noroeste.»",
                        soundCue = "[Hojas pasando suavemente]"
                    ),
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "La página anterior tiene una nota torcida: «Si la luz del generador falla, no bajes sin linterna».",
                        mood = PortraitMood.CONCERNED,
                        emotion = Emotion.SILENCE
                    )
                )
                lines to p.copy(logbookRead = true)
            }

            InteractableId.PHONE -> {
                val lines = listOf(
                    DialogueLine(
                        speaker = Speaker.NARRATOR,
                        speakerName = "TELÉFONO FIJO",
                        text = "Tuuu... tuuu... La línea local solo emite un tono ahogado y un chasquido eléctrico.",
                        soundCue = "[Tono de línea apagándose]"
                    ),
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "Qué bien. La radio CB es mi único vínculo con el resto del parque.",
                        mood = PortraitMood.CONCERNED,
                        emotion = Emotion.SILENCE
                    )
                )
                lines to p.copy(phoneChecked = true)
            }

            InteractableId.STOVE -> {
                if (!p.stoveLit) {
                    listOf(
                        DialogueLine(
                            speaker = Speaker.NARRATOR,
                            speakerName = "ESTUFA DE LEÑA",
                            text = "Enciendes la yesca. Un brillo ámbar comienza a calentar la cabina de madera.",
                            soundCue = "[Crepitar cálido de la leña]"
                        ),
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "Mucho mejor. Por aquí arriba baja rápido la temperatura.",
                            mood = PortraitMood.CALM
                        )
                    ) to p.copy(stoveLit = true)
                } else {
                    listOf(
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "El fuego se mantiene estable. Da un poco de paz escuchar la madera arder.",
                            mood = PortraitMood.CALM,
                            soundCue = "[Crepitar suave de brasas]"
                        )
                    ) to p
                }
            }

            InteractableId.COFFEE_MAKER -> {
                if (!p.coffeeBrewed) {
                    listOf(
                        DialogueLine(
                            speaker = Speaker.NARRATOR,
                            speakerName = "CAFETERA",
                            text = "Llenas la jarra y pulsas el botón. El vapor huele a café recién hecho.",
                            soundCue = "[La cafetera borbotea suavemente]"
                        ),
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "Combustible oficial para sobrevivir a la madrugada en Ironbark.",
                            mood = PortraitMood.CALM,
                            emotion = Emotion.EXCLAMATION
                        )
                    ) to p.copy(coffeeBrewed = true)
                } else {
                    listOf(
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "Sigue caliente. Me servirá si la noche se alarga.",
                            mood = PortraitMood.CALM
                        )
                    ) to p
                }
            }

            InteractableId.FRIDGE -> {
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "Agua, dos sándwiches y latas viejas de sopa. Suficiente para un par de noches.",
                        mood = PortraitMood.CALM,
                        soundCue = "[Zumbido frío del refrigerador]"
                    )
                ) to p
            }

            InteractableId.BED -> {
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "El colchón cruje demasiado. Además, todavía tengo que terminar la rutina del turno.",
                        mood = PortraitMood.CALM
                    )
                ) to p
            }

            InteractableId.CLOSET -> {
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "Abrigos de lluvia, cuerda y bastante espacio vacío. Se podría esconder alguien aquí dentro... qué pensamiento tan raro.",
                        mood = PortraitMood.CONCERNED,
                        emotion = Emotion.SILENCE,
                        soundCue = "[Bisagra de madera rechinando]"
                    )
                ) to p.copy(closetChecked = true)
            }

            InteractableId.LIGHT_SWITCH -> {
                val turningOff = p.lightsOn
                val text = if (turningOff) {
                    "Apagas la lámpara del techo. La oscuridad del bosque entra de golpe por los cuatro ventanales."
                } else {
                    "Enciendes la lámpara. La luz cálida devuelve color a los tablones de la cabina."
                }
                listOf(
                    DialogueLine(
                        speaker = Speaker.NARRATOR,
                        speakerName = "INTERRUPTOR",
                        text = text,
                        soundCue = "[Clic metálico del interruptor]"
                    )
                ) to p.copy(lightsOn = !p.lightsOn)
            }

            InteractableId.SOUTH_DOOR -> {
                val text = if (p.completedRoutineCount < 4) {
                    "Esta trampilla da al balcón exterior. Mejor termino primero la rutina en la cabina (café, estufa, mapa y reporte)."
                } else {
                    "La puerta hacia el balcón está lista para el siguiente episodio. (Prototipo limitado a la cabina de Torre 11)."
                }
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = text,
                        mood = PortraitMood.CALM,
                        soundCue = "[Pestillo de madera cerrado]"
                    )
                ) to p
            }

            InteractableId.WINDOW_NORTH -> {
                val text = if (p.nightMood) {
                    "Apenas distingo el contorno de Lazy Trail bajo los pinos. Por un segundo creí ver algo quieto entre los troncos..."
                } else {
                    "Desde el ventanal norte se ve todo el valle otoñal. El viento mueve las copas en silencio."
                }
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = text,
                        mood = if (p.nightMood) PortraitMood.CONCERNED else PortraitMood.CALM,
                        emotion = if (p.nightMood) Emotion.EXCLAMATION else Emotion.SILENCE
                    )
                ) to p
            }

            InteractableId.WINDOW_WEST -> {
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "Las montañas se tiñen de azul oscuro. Ni una sola luz de carretera en kilómetros.",
                        mood = PortraitMood.CALM
                    )
                ) to p
            }

            InteractableId.WINDOW_EAST -> {
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "A lo lejos debería brillar la lámpara de Connor en la Torre 12. Hoy casi no se alcanza a distinguir.",
                        mood = PortraitMood.CONCERNED,
                        emotion = Emotion.QUESTION
                    )
                ) to p
            }

            else -> emptyList<DialogueLine>() to p
        }
    }
}
