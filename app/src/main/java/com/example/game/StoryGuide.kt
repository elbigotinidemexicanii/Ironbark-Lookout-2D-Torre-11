package com.example.game

data class StoryGuideStep(
    val label: String,
    val done: Boolean,
    val current: Boolean = false
)

data class StoryGuideInfo(
    val chapter: String,
    val nextAction: String,
    val summary: String,
    val tip: String? = null,
    val steps: List<StoryGuideStep> = emptyList()
)

/**
 * Provides clear, step-by-step guidance for every chapter and stage of Ironbark 2D
 * so players never get stuck wondering what to do next.
 */
object StoryGuide {

    fun build(s: GameUiState): StoryGuideInfo {
        val pr = s.prologue
        return when (s.scene) {
            SceneId.PROLOGUE_INTRO -> StoryGuideInfo(
                chapter = "Prólogo",
                nextAction = "Espera a que termine la introducción.",
                summary = "Jack Nelson va camino a su nuevo trabajo en la Torre de Vigilancia 11 de Ironbark.",
                tip = "Puedes tocar la pantalla cuando aparezca un diálogo para avanzar."
            )

            SceneId.PROLOGUE_DRIVE_DAY -> StoryGuideInfo(
                chapter = "Carretera hacia Ironbark",
                nextAction = if (pr.sawDinerSign) {
                    "Ya estás llegando a la cafetería de paso."
                } else {
                    "Mantente en tu carril derecho, esquiva los autos y responde los mensajes del teléfono."
                },
                summary = "Conduces tu camper durante el día antes de entrar al parque Ironbark.",
                tip = "Mueve izquierda o derecha para evitar el tráfico. Toca los diálogos o elige respuesta cuando lleguen mensajes.",
                steps = listOf(
                    step("Conducir por la carretera", pr.sawDinerSign, !pr.sawDinerSign),
                    step("Responder mensajes del celular", pr.familyTextStage >= 2, pr.familyTextStage < 2 && !pr.sawDinerSign),
                    step("Llegar al letrero de la cafetería", pr.sawDinerSign, false)
                )
            )

            SceneId.PROLOGUE_DINER_EXTERIOR -> StoryGuideInfo(
                chapter = "Estacionamiento de la cafetería",
                nextAction = when {
                    s.drivingInLot -> "Conduce la camper hasta el cuadro amarillo y presiona ACCIÓN para bajar."
                    pr.billPaid -> "Camina de vuelta a tu camper y presiona ACCIÓN para continuar el viaje."
                    else -> "Camina hacia la puerta de la cafetería y presiona ACCIÓN para entrar."
                },
                summary = if (pr.billPaid) {
                    "Ya terminaste de comer y pagaste tu cuenta."
                } else {
                    "Necesitas estacionar y entrar a cenar antes de que anochezca."
                },
                tip = "El botón ACCIÓN aparece abajo a la derecha cuando estás frente a un objeto o puerta.",
                steps = listOf(
                    step("Estacionar en el cuadro amarillo", !s.drivingInLot || pr.parkedAtDiner, s.drivingInLot),
                    step("Entrar a la cafetería", pr.billPaid, !s.drivingInLot && !pr.billPaid),
                    step("Volver a subir a la camper", false, pr.billPaid)
                )
            )

            SceneId.PROLOGUE_DINER -> buildDinerGuide(s, pr)

            SceneId.PROLOGUE_BATHROOM -> StoryGuideInfo(
                chapter = "Baño de la cafetería",
                nextAction = when {
                    !pr.peed -> "Acércate al inodoro y presiona ACCIÓN."
                    !pr.flushed -> "Presiona ACCIÓN junto al inodoro para bajar la palanca."
                    !pr.handsWashed -> "Acércate al lavabo y presiona ACCIÓN para lavarte las manos."
                    !pr.handsDried -> "Usa el secador de manos o las toallas con ACCIÓN."
                    else -> "Sal por la puerta de abajo para regresar a tu mesa."
                },
                summary = "Completa los 4 pasos en el baño antes de regresar por tu comida.",
                tip = "Todos los objetos se usan con el botón ACCIÓN.",
                steps = listOf(
                    step("Usar el inodoro", pr.peed, !pr.peed),
                    step("Bajar la palanca", pr.flushed, pr.peed && !pr.flushed),
                    step("Lavarse las manos", pr.handsWashed, pr.flushed && !pr.handsWashed),
                    step("Secarse las manos", pr.handsDried, pr.handsWashed && !pr.handsDried),
                    step("Regresar a la cafetería", false, pr.handsDried)
                )
            )

            SceneId.PROLOGUE_DRIVE_NIGHT -> StoryGuideInfo(
                chapter = "Carretera de noche",
                nextAction = if (pr.saw802Time) {
                    "Ya casi llegas a la estación del guardabosques."
                } else {
                    "Sigue conduciendo por la carretera oscura hacia Ironbark."
                },
                summary = "Ya se hizo de noche y debes llegar a reportarte con el jefe Billy.",
                tip = "Evita cambiarte al carril donde vienen los faros de otros vehículos."
            )

            SceneId.PROLOGUE_RANGER_OUTSIDE -> StoryGuideInfo(
                chapter = "Estación del guardabosques",
                nextAction = when {
                    s.drivingInLot -> "Estaciona tu camper en el área marcada de grava y presiona ACCIÓN para bajar."
                    !pr.sawMissingBoard -> "Acércate al tablero de avisos afuera de la oficina y revísalo con ACCIÓN."
                    !pr.talkedToChief -> "Entra por la puerta de la oficina para hablar con el guardabosques Billy."
                    else -> "Camina hacia la derecha por el camino de tierra para empezar el sendero a la Torre 11."
                },
                summary = "Debes presentarte en la oficina para recibir las llaves de la Torre 11 y tu linterna.",
                tip = "Revisa primero el tablero de personas desaparecidas junto a la entrada.",
                steps = listOf(
                    step("Estacionar la camper", !s.drivingInLot, s.drivingInLot),
                    step("Revisar el tablero de avisos", pr.sawMissingBoard, !s.drivingInLot && !pr.sawMissingBoard),
                    step("Hablar con Billy en la oficina", pr.talkedToChief, pr.sawMissingBoard && !pr.talkedToChief),
                    step("Seguir el camino de tierra →", false, pr.talkedToChief)
                )
            )

            SceneId.PROLOGUE_RANGER_OFFICE -> StoryGuideInfo(
                chapter = "Oficina de Billy",
                nextAction = if (!pr.talkedToChief) {
                    "Camina hacia Billy y presiona ACCIÓN para presentarte y pedir tus llaves."
                } else {
                    "Sal por la puerta de abajo y continúa por el camino de tierra a la derecha."
                },
                summary = "El jefe del parque tiene tus llaves de la Torre 11 y tu equipo.",
                tip = "Después de hablar con Billy ya podrás usar tu linterna con el botón LINTERNA."
            )

            SceneId.PROLOGUE_TRAIL_BRIDGE -> StoryGuideInfo(
                chapter = "Puente del sendero",
                nextAction = "Camina hacia la derecha para cruzar el puente de madera.",
                summary = "Vas camino al cruce principal de Ironbark.",
                tip = "Enciende la linterna (LINTERNA) para ver mejor el camino oscuro."
            )

            SceneId.PROLOGUE_TRAIL_CROSSROADS -> when {
                pr.after907Return && !pr.finalDebriefDone -> StoryGuideInfo(
                    chapter = "Regreso a la Torre 11",
                    nextAction = "Ve por el camino de la IZQUIERDA (Tower 11) para volver a la base de tu torre.",
                    summary = "Después de lo ocurrido en el campamento, debes regresar e informar a Connor por radio.",
                    tip = "Sigue el letrero izquierdo hacia Torre 11."
                )
                pr.nightShiftStage == NightShiftStage.GC_GO_GOLD_CREEK -> StoryGuideInfo(
                    chapter = "Cruce de senderos — Día 2",
                    nextAction = "Ve por el camino de la DERECHA (Gold Creek Trail 0.4 mi) para revisar el humo blanco.",
                    summary = "Connor te pidió verificar el campamento ilegal en el sendero de Lacey.",
                    tip = "Lleva tu aerosol contra osos y la linterna equipados desde EQ."
                )
                else -> StoryGuideInfo(
                    chapter = "Cruce de senderos",
                    nextAction = "Toma el camino de la IZQUIERDA (Tower 11 · 170 ft) para llegar a tu torre.",
                    summary = "Todavía tienes que llegar e instalarte en tu torre de vigilancia.",
                    tip = "Enciende la linterna si está muy oscuro."
                )
            }

            SceneId.GOLD_CREEK_TRAIL -> when {
                pr.after907Return -> StoryGuideInfo(
                    chapter = "Volviendo de Gold Creek",
                    nextAction = "Camina hacia la IZQUIERDA para regresar al cruce de senderos y luego a tu torre.",
                    summary = "Debes alejarte del campamento y avisar a Connor por radio.",
                    tip = "Puedes usar el botón USAR si tienes un objeto equipado."
                )
                !pr.sawBearSign -> StoryGuideInfo(
                    chapter = "Gold Creek Trail",
                    nextAction = "Avanza hacia la DERECHA y revisa el cartel de precaución por oso.",
                    summary = "Sigue el rastro hacia el humo blanco que viste con los binoculares.",
                    tip = "Mantén tu linterna encendida y el aerosol contra osos listo."
                )
                else -> StoryGuideInfo(
                    chapter = "Gold Creek Trail",
                    nextAction = "Sigue caminando hacia la DERECHA por el sendero oscuro hasta llegar al campamento.",
                    summary = "El humo debe estar más adelante en el bosque.",
                    tip = "Avanza con cuidado hasta el borde derecho de la pantalla."
                )
            }

            SceneId.CAMPSITE_NIGHT -> StoryGuideInfo(
                chapter = "Campamento ilegal",
                nextAction = when {
                    !pr.kaylaChatDone -> "Camina hacia la fogata encendida y revísala con ACCIÓN."
                    !pr.closedPathChecked -> "Revisa el camino cerrado con cinta/cuerda cerca del campamento."
                    !pr.hasCampPot -> "Toma la olla junto a la fogata con ACCIÓN."
                    !pr.campPotFilled -> "Camina hacia la orilla del agua y llena la olla con ACCIÓN."
                    !pr.campFireExtinguished -> "Vuelve a la fogata y apágala usando el agua de la olla."
                    else -> "Regresa hacia la IZQUIERDA para salir del campamento."
                },
                summary = "Parece que alguien acampó en una zona prohibida y dejó la fogata encendida.",
                tip = "Usa el botón ACCIÓN junto al cartel, fogata, olla y agua.",
                steps = listOf(
                    step("Revisar la fogata", pr.kaylaChatDone, !pr.kaylaChatDone),
                    step("Revisar el camino cerrado", pr.closedPathChecked, pr.kaylaChatDone && !pr.closedPathChecked),
                    step("Tomar la olla", pr.hasCampPot, pr.closedPathChecked && !pr.hasCampPot),
                    step("Llenar la olla en la orilla", pr.campPotFilled, pr.hasCampPot && !pr.campPotFilled),
                    step("Apagar la fogata", pr.campFireExtinguished, pr.campPotFilled && !pr.campFireExtinguished),
                    step("Salir hacia la izquierda ←", false, pr.campFireExtinguished)
                )
            )

            SceneId.PROLOGUE_TOWER_BASE -> when {
                pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD -> StoryGuideInfo(
                    chapter = "Base de la Torre 11 — Noche 3",
                    nextAction = if (!s.holdingFirewood) {
                        "Entra al cobertizo de madera (puerta arriba a la izquierda) para recoger leña para la chimenea."
                    } else {
                        "Sube por las escaleras de la derecha de vuelta a la Torre 11."
                    },
                    summary = "El fuego se está apagando y necesitas más leña.",
                    tip = "El cobertizo brilla suavemente arriba a la izquierda."
                )
                pr.nightShiftStage == NightShiftStage.N3_SILAS_TALKING -> StoryGuideInfo(
                    chapter = "Base de la Torre 11 — Silas",
                    nextAction = "Responde al hombre de overol que apareció frente al cobertizo.",
                    summary = "Dice llamarse Silas y trabajar en la torre de radio.",
                    tip = "Elige tus respuestas con cuidado."
                )
                pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> StoryGuideInfo(
                    chapter = "Base de la Torre 11 — Noche 3",
                    nextAction = if (s.holdingFirewood) {
                        "Sube las escaleras de la derecha para llevar la leña a la chimenea de la Torre 11."
                    } else {
                        "No llevas leña. Entra al cobertizo (arriba a la izquierda) para recoger más."
                    },
                    summary = "Silas se alejó hacia el bosque.",
                    tip = if (s.holdingFirewood) "Acércate al pie de la escalera y presiona ACCIÓN." else "La leña no se guarda en la mochila."
                )
                pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD -> StoryGuideInfo(
                    chapter = "Base de la Torre 11 — Noche 2",
                    nextAction = if (!s.holdingFirewood) {
                        "Entra al cobertizo de madera (puerta arriba a la izquierda) para recoger más leña."
                    } else {
                        "Sube por las escaleras de la derecha de vuelta a la Torre 11."
                    },
                    summary = "Necesitas más leña para volver a avivar la estufa de tu cabaña.",
                    tip = "El cobertizo está junto a la torre."
                )
                pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE -> StoryGuideInfo(
                    chapter = "Base de la Torre 11 — Noche 2",
                    nextAction = if (s.holdingFirewood) {
                        "Sube las escaleras de la derecha para llevar la leña a la estufa de tu cabaña."
                    } else {
                        "No llevas leña. Entra al cobertizo (arriba a la izquierda) para recoger más."
                    },
                    summary = if (s.holdingFirewood) "Ya llevas la leña cortada en tus manos." else "La leña es de un solo uso y no se guarda en la mochila.",
                    tip = "Acércate al pie de la escalera y presiona ACCIÓN."
                )
                pr.nightShiftStage == NightShiftStage.NEED_FIREWOOD -> StoryGuideInfo(
                    chapter = "Base de la Torre 11",
                    nextAction = if (!s.holdingFirewood) {
                        "Entra al cobertizo (arriba a la izquierda) para recoger leña cortada."
                    } else {
                        "Sube por las escaleras de la derecha hacia la cabina."
                    },
                    summary = "Connor te pidió encender la estufa de leña, pero no había madera arriba.",
                    tip = "Mantén tu linterna encendida si está oscuro."
                )
                pr.nightShiftStage == NightShiftStage.GC_GO_GOLD_CREEK -> StoryGuideInfo(
                    chapter = "Base de la Torre 11 — Día 2",
                    nextAction = "Camina hacia la IZQUIERDA para regresar al cruce y tomar Gold Creek Trail.",
                    summary = "Debes investigar el humo blanco que se ve en el norte.",
                    tip = "Revisa tu mochila (EQ) para equipar el aerosol contra osos."
                )
                pr.nightShiftStage == NightShiftStage.GC_RETURN_RADIO_DEBRIEF -> StoryGuideInfo(
                    chapter = "Base de la Torre 11",
                    nextAction = "Sube las escaleras para entrar a la torre y hablar con Connor por radio.",
                    summary = "Tienes que reportar lo que viste en Gold Creek Trail.",
                    tip = "Acércate al pie de la escalera y presiona ACCIÓN."
                )
                pr.nightShiftStage == NightShiftStage.N5_GENERATOR_OUTAGE -> StoryGuideInfo(
                    chapter = "Apagón — Generador P 2500",
                    nextAction = "Acércate al Generador P 2500 (a la derecha de la base de la torre) y presiona ACCIÓN para echarle gasolina.",
                    summary = "Se fue la luz en la torre mientras llueve afuera.",
                    tip = "El generador parpadea con una luz roja a la derecha."
                )
                pr.nightShiftStage == NightShiftStage.N5_OUTHOUSE_PEE -> StoryGuideInfo(
                    chapter = "Baño portátil",
                    nextAction = "Camina al baño portátil azul (izquierda) y presiona ACCIÓN para entrar.",
                    summary = "Ya volvió la electricidad en la torre.",
                    tip = "Adentro se activará el medidor de volumen del micrófono."
                )
                pr.nightShiftStage == NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> StoryGuideInfo(
                    chapter = "Regreso a la Torre 11",
                    nextAction = "Sube las escaleras de la derecha y abre la puerta de la torre.",
                    summary = "Está lloviendo fuerte. Regresa a la cabina."
                )
                else -> StoryGuideInfo(
                    chapter = "Base de la Torre 11",
                    nextAction = "Acércate a las escaleras de la derecha y presiona ACCIÓN para subir a tu torre.",
                    summary = "Ya llegaste a tu nuevo puesto de vigilancia.",
                    tip = "Usa el botón ACCIÓN en la base de la escalera."
                )
            }

            SceneId.PROLOGUE_SHED -> {
                StoryGuideInfo(
                    chapter = "Cobertizo de almacenamiento",
                    nextAction = if (!s.holdingFirewood) {
                        "Acércate a la madera apilada y presiona ACCIÓN para tomar leña cortada."
                    } else {
                        "Sal por la puerta de abajo para regresar a la base de la Torre 11."
                    },
                    summary = "Aquí se guardan la madera cortada y suministros de la torre.",
                    tip = "La leña se lleva en la mano (un solo uso) y no se guarda en la mochila."
                )
            }

            SceneId.PROLOGUE_TOWER_STAIRS -> buildStairsGuide(s, pr)

            SceneId.TOWER_CABIN -> buildCabinGuide(s, pr)
        }
    }

    private fun buildDinerGuide(s: GameUiState, pr: PrologueProgress): StoryGuideInfo {
        val next = when (pr.dinerStage) {
            DinerStage.ENTER_GREETING,
            DinerStage.CHOOSE_SEAT -> "Acércate a una mesa vacía (o habla con un cliente) y presiona ACCIÓN para sentarte."
            DinerStage.WAITING_BARBARA_FIRST,
            DinerStage.WAIT_RETRY_ORDER -> "Espera un momento en tu mesa a que la mesera Bárbara se acerque a atenderte."
            DinerStage.ORDERING -> "Elige en la lista la comida y bebida que quieras ordenar."
            DinerStage.WAITING_FOR_BATHROOM_THOUGHT -> "Espera un segundo en la mesa mientras terminas de pensar."
            DinerStage.NEED_BATHROOM -> "Levántate, camina hacia la puerta del baño (arriba) y presiona ACCIÓN para entrar."
            DinerStage.WAITING_FOR_FOOD -> if (!s.sittingAtBooth) {
                "Regresa a tu mesa y presiona ACCIÓN para volverte a sentar."
            } else {
                "Espera sentado a que Bárbara traiga tu pedido."
            }
            DinerStage.EATING_FOOD -> "Presiona ACCIÓN varias veces hasta terminar tu comida y bebida."
            DinerStage.AFTER_MEAL_CHAT,
            DinerStage.WAITING_KAYLA_AND_BILL -> "Espera un momento sentado; responderás mensajes mientras llega la cuenta."
            DinerStage.PAYING_BILL -> "Selecciona la propina y paga tu cuenta para poder irte."
            DinerStage.DONE_LEAVE -> "Sal por la puerta de abajo hacia el estacionamiento y sube a tu camper."
        }
        return StoryGuideInfo(
            chapter = "Cafetería de paso",
            nextAction = next,
            summary = "Haz una parada para comer antes de manejar de noche hacia Ironbark.",
            tip = "Si estás sentado en la mesa esperando, no necesitas caminar; solo espera o usa ACCIÓN.",
            steps = listOf(
                step("Sentarse en una mesa", pr.dinerStage.ordinal > DinerStage.CHOOSE_SEAT.ordinal, pr.dinerStage <= DinerStage.CHOOSE_SEAT),
                step("Ordenar con Bárbara", pr.foodOrdered != null, pr.dinerStage in listOf(DinerStage.WAITING_BARBARA_FIRST, DinerStage.WAIT_RETRY_ORDER, DinerStage.ORDERING)),
                step("Ir al baño (4 pasos)", pr.handsDried, pr.dinerStage == DinerStage.NEED_BATHROOM),
                step("Comer y beber", pr.foodEaten, pr.dinerStage in listOf(DinerStage.WAITING_FOR_FOOD, DinerStage.EATING_FOOD)),
                step("Pagar la cuenta y salir", pr.billPaid, pr.dinerStage in listOf(DinerStage.AFTER_MEAL_CHAT, DinerStage.WAITING_KAYLA_AND_BILL, DinerStage.PAYING_BILL, DinerStage.DONE_LEAVE))
            )
        )
    }

    private fun buildStairsGuide(s: GameUiState, pr: PrologueProgress): StoryGuideInfo {
        val next = when (pr.nightShiftStage) {
            NightShiftStage.NEED_FIREWOOD -> if (!s.holdingFirewood) {
                "Camina hacia ABAJO para bajar las escaleras e ir al cobertizo por leña."
            } else {
                "Camina hasta la puerta de ARRIBA y presiona ACCIÓN para entrar a tu torre."
            }
            NightShiftStage.N3_SILAS_NEED_WOOD -> if (!s.holdingFirewood) {
                "Camina hacia ABAJO para bajar al cobertizo por leña para la chimenea."
            } else {
                "Camina hacia ARRIBA y entra a la Torre 11 con la leña."
            }
            NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> if (s.holdingFirewood) {
                "Camina hasta la puerta de ARRIBA para entrar a la torre y poner la leña en la chimenea."
            } else {
                "Camina hacia ABAJO para volver al cobertizo por más leña."
            }
            NightShiftStage.N2_NEED_FIREWOOD -> if (!s.holdingFirewood) {
                "Camina hacia ABAJO para bajar al cobertizo y traer más leña."
            } else {
                "Camina hacia ARRIBA y entra a la Torre 11 con la leña."
            }
            NightShiftStage.GC_GO_GOLD_CREEK -> "Camina hacia ABAJO para bajar hasta la base de la torre y salir al cruce."
            NightShiftStage.WAKE_PEE_BALCONY -> "Camina hacia el borde derecho del balcón y presiona ACCIÓN."
            NightShiftStage.WAKE_BINOCULARS_SHADOWS -> "Ve al borde izquierdo del balcón y presiona ACCIÓN para usar los binoculares."
            NightShiftStage.WAKE_BACK_TO_BED -> "Entra por la puerta de ARRIBA a tu cabaña para volver a dormir."
            NightShiftStage.DAY2_COFFEE_SIP -> "Presiona ACCIÓN para darle sorbos a tu taza de café en el balcón."
            NightShiftStage.DAY2_TAKE_PHOTO -> "Presiona ACCIÓN para sacar la cámara y tomar una foto del paisaje."
            NightShiftStage.DAY2_FINISH_COFFEE -> "Presiona ACCIÓN para terminarte el café que queda en tu taza."
            NightShiftStage.DAY2_ENTER_CABIN -> "Camina a la puerta de ARRIBA y presiona ACCIÓN para entrar (suena la radio)."
            NightShiftStage.DAY2_LOOK_SMOKE -> "Usa los binoculares en el balcón para buscar el humo blanco en el norte."
            NightShiftStage.N3_ENDING_834,
            NightShiftStage.N3_BINOCULARS_DIRTY -> "Camina al borde izquierdo del balcón y presiona ACCIÓN para usar y limpiar tus binoculares."
            NightShiftStage.N3_SEE_FLARE -> "Mira la luz de bengala y entra por la puerta de ARRIBA para contestar la radio."
            NightShiftStage.N3_ENTER_FOR_RADIO -> "Entra por la puerta de ARRIBA a la torre y ve a la radio CB."
            NightShiftStage.N5_GENERATOR_OUTAGE -> "Camina hacia ABAJO para bajar y recargar el Generador P 2500."
            NightShiftStage.N5_OUTHOUSE_PEE -> "Camina hacia ABAJO para ir al baño portátil en la base."
            NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> "Camina hasta la puerta de ARRIBA y presiona ACCIÓN."
            NightShiftStage.N3_HIKER_ENDING -> "La radio quedó en silencio. Has llegado al final actual de la historia."
            else -> "Sube caminando hasta la puerta de ARRIBA y presiona ACCIÓN para entrar a la Torre 11."
        }
        return StoryGuideInfo(
            chapter = "Escaleras / Balcón Torre 11",
            nextAction = next,
            summary = "Puedes caminar libremente entre la base y la pasarela superior de la torre.",
            tip = "El botón ACCIÓN te muestra con qué objeto o puerta vas a interactuar."
        )
    }

    private fun buildCabinGuide(s: GameUiState, pr: PrologueProgress): StoryGuideInfo {
        val stage = pr.nightShiftStage
        return when {
            // Night 2 Finale sequence
            stage == NightShiftStage.GC_FINAL_DONE || stage == NightShiftStage.N2_NEED_FIREWOOD -> StoryGuideInfo(
                chapter = "Noche 2 — Más leña",
                nextAction = if (!s.holdingFirewood) {
                    "Sal por la puerta de abajo, baja las escaleras y entra al cobertizo para agarrar más leña."
                } else {
                    "Ve a la estufa de leña cerca de la entrada y presiona ACCIÓN."
                },
                summary = "Ya hablaste con Connor por radio; ahora toca preparar la cabaña para la noche.",
                tip = "Lleva encendida la linterna al bajar al cobertizo."
            )

            stage == NightShiftStage.N2_LIGHT_STOVE -> StoryGuideInfo(
                chapter = "Noche 2 — Estufa de leña",
                nextAction = if (s.holdingFirewood) {
                    "Acércate a la estufa de leña cerca de la puerta y presiona ACCIÓN para avivar el fuego."
                } else {
                    "No llevas leña. Baja al cobertizo para buscar más madera."
                },
                summary = if (s.holdingFirewood) "Ya trajiste la leña nueva desde el cobertizo." else "La leña no se guarda en la mochila; si la soltaste, vuelve por ella.",
                tip = "Cuando termines, recibirás mensajes de Kayla (no es necesario leerlos)."
            )

            stage == NightShiftStage.N2_CHECK_WEATHER || stage == NightShiftStage.N2_SUBMIT_REPORT -> StoryGuideInfo(
                chapter = "Noche 2 — Reporte meteorológico",
                nextAction = when {
                    !pr.n2WindChecked -> "Usa el medidor de viento (en la cabaña o en EQ → USAR) para ver la nueva lectura (19 knots)."
                    !pr.n2TempChecked -> "Acércate al termómetro y presiona ACCIÓN para revisar la temperatura (46.5 °F)."
                    !pr.n2ReportSubmitted -> "Abre la computadora → Service Reporting. Pon: Weather = Cloud, Hikers assisted = 1, y tu nombre en Reported by → Submit."
                    else -> "Presiona OK en el aviso, mira la tabla y sal de la computadora."
                },
                summary = "Debes actualizar el reporte de Rainbow 98 con los datos de esta noche.",
                tip = "Si ya tenías el medidor en tu mochila, también puedes acercarte a su mesa o abrir EQ.",
                steps = listOf(
                    step("Medir viento (19 knots)", pr.n2WindChecked, !pr.n2WindChecked),
                    step("Revisar termómetro (46.5 °F)", pr.n2TempChecked, pr.n2WindChecked && !pr.n2TempChecked),
                    step("Enviar reporte (Cloud · 1 · nombre)", pr.n2ReportSubmitted, pr.n2WindChecked && pr.n2TempChecked && !pr.n2ReportSubmitted),
                    step("Salir de la computadora", false, pr.n2ReportSubmitted)
                )
            )

            stage == NightShiftStage.N2_COOK_FRIDGE -> StoryGuideInfo(
                chapter = "Noche 2 — Cena (Pizza Pasta Bake)",
                nextAction = "Acércate al refrigerador y presiona ACCIÓN para sacar uno por uno los 5 ingredientes de la receta de Kayla.",
                summary = "Es hora de preparar la cacerola Pizza Pasta Bake (pasta, marinara, pepperoni, mozzarella y tomates).",
                tip = "Sigue las tarjetas que aparecen dentro del refrigerador hasta completar la fuente."
            )

            stage == NightShiftStage.N2_PUT_IN_OVEN -> StoryGuideInfo(
                chapter = "Noche 2 — Hornear cena",
                nextAction = "Acércate a la estufa/horno con tu cacerola lista y presiona ACCIÓN para meterla a calentar.",
                summary = "Mientras se hornea, revisarás unos archivos en la computadora.",
                tip = "La estufa está cerca de la puerta."
            )

            stage == NightShiftStage.N2_WATCH_PC_VIDEOS -> StoryGuideInfo(
                chapter = "Noche 2 — Archivos en la PC",
                nextAction = when {
                    !pr.n2WatchedTraining -> "Abre la computadora y entra a 'Employee Training.mp4' para ver el video de capacitación."
                    !pr.n2OpenedFlashDrive -> "En el escritorio de Rainbow 98 abre la carpeta 'Flash Drive Media' (verás 3 videos .mp4)."
                    else -> "Sal de la computadora para escuchar la llamada por radio de Connor."
                },
                summary = "Revisa el material en Rainbow 98 mientras tu comida se calienta en el horno.",
                tip = "Los iconos de Employee Training y Flash Drive Media están en la barra/escritorio.",
                steps = listOf(
                    step("Ver Employee Training.mp4", pr.n2WatchedTraining, !pr.n2WatchedTraining),
                    step("Abrir Flash Drive Media (3 videos)", pr.n2OpenedFlashDrive, pr.n2WatchedTraining && !pr.n2OpenedFlashDrive),
                    step("Salir de la computadora", false, pr.n2WatchedTraining && pr.n2OpenedFlashDrive)
                )
            )

            stage == NightShiftStage.N2_CONNOR_FINAL_CALL -> StoryGuideInfo(
                chapter = "Noche 2 — Radio con Connor",
                nextAction = "Ve al escritorio de la radio CB y presiona ACCIÓN para responderle a Connor.",
                summary = "Connor te llama antes de irse a dormir.",
                tip = "Elige las respuestas que quieras durante la conversación."
            )

            stage == NightShiftStage.N2_TAKE_FROM_OVEN -> StoryGuideInfo(
                chapter = "Noche 2 — Sacar cacerola",
                nextAction = "Acércate a la estufa/horno y presiona ACCIÓN para sacar tu cacerola caliente.",
                summary = "La cena ya está lista para comer.",
                tip = "Luego llévala a tu cama."
            )

            stage == NightShiftStage.N2_EAT_ON_BED -> StoryGuideInfo(
                chapter = "Noche 2 — Cenar",
                nextAction = "Camina hasta la cama y presiona ACCIÓN para sentarte a comer tu cacerola.",
                summary = "Disfruta la cena antes de terminar el turno.",
                tip = "Toca el botón de dar bocado hasta terminarla."
            )

            stage == NightShiftStage.N2_LIGHTS_OFF_SLEEP -> StoryGuideInfo(
                chapter = "Noche 2 — Hora de dormir",
                nextAction = if (s.progress.lightsOn) {
                    "Acércate al interruptor junto a la puerta y presiona ACCIÓN para apagar la luz."
                } else {
                    "Ve a tu cama y presiona ACCIÓN para irte a dormir."
                },
                summary = "Último paso de la Noche 2.",
                tip = "Debes apagar la luz antes de poder acostarte.",
                steps = listOf(
                    step("Apagar la luz de la torre", !s.progress.lightsOn, s.progress.lightsOn),
                    step("Dormir en la cama", false, !s.progress.lightsOn)
                )
            )

            stage == NightShiftStage.N2_ENDING_227 -> StoryGuideInfo(
                chapter = "2:27 AM",
                nextAction = "Toca la pantalla o el botón CONTINUAR para despertar en la Noche 3.",
                summary = "Algo se mueve afuera de la Torre 11 en plena madrugada.",
                tip = "Prepárate: no prendas la luz cuando te levantes."
            )

            // Night 3 sequence (2:27 AM -> 8:34 PM)
            stage == NightShiftStage.N3_WAKE_227_IN_BED -> StoryGuideInfo(
                chapter = "Noche 3 — 2:27 AM",
                nextAction = "Presiona ACCIÓN para levantarte de la cama, pero NO prendas la luz.",
                summary = "Pasó una sombra muy rápido frente a tu ventana. Sientes que no estás solo.",
                tip = "Si tocas el interruptor de la luz te descubrirán."
            )

            stage == NightShiftStage.N3_STAND_AVOID_LIGHT || stage == NightShiftStage.N3_WAIT_HORNED_SHADOW -> StoryGuideInfo(
                chapter = "Noche 3 — La sombra con cuernos",
                nextAction = "Quédate quieto en la oscuridad y espera unos segundos a que la sombra con cuernos se vaya.",
                summary = "Hay una silueta parada afuera con cuernos observando hacia adentro.",
                tip = "NO prendas la luz de la cabaña o perderás y reiniciarás a las 2:27 AM."
            )

            stage == NightShiftStage.N3_OPEN_DOOR_SKULL -> StoryGuideInfo(
                chapter = "Noche 3 — Revisar la puerta",
                nextAction = "Camina hacia la puerta principal (abajo) y presiona ACCIÓN para abrirla y ver qué dejaron.",
                summary = "Las sombras se acaban de ir. Tienes que asegurarte de qué pasó afuera.",
                tip = "La puerta está en la pared sur de la torre."
            )

            stage == NightShiftStage.N3_CALL_CONNOR -> StoryGuideInfo(
                chapter = "Noche 3 — Contactar a Connor",
                nextAction = "Ve al escritorio de la radio CB y presiona ACCIÓN para avisarle a Connor sobre el cráneo.",
                summary = "La única cosa lógica que pensaste es en llamar a Connor por la radio.",
                tip = "Responde las opciones durante la conversación."
            )

            stage == NightShiftStage.N3_GO_TO_SLEEP -> StoryGuideInfo(
                chapter = "Noche 3 — Descansar",
                nextAction = "Camina hacia tu cama y presiona ACCIÓN para intentar dormir.",
                summary = "Lo que dijo Connor no tenía mucho sentido, pero no puedes hacer nada más en la oscuridad.",
                tip = "Al dormir avanzará la historia hacia la tarjeta de Noche 3."
            )

            stage == NightShiftStage.N3_NOCHE3_CARD || stage == NightShiftStage.N3_MONOLOGUE_CARD || stage == NightShiftStage.N3_TIME_834_CARD -> StoryGuideInfo(
                chapter = "Noche 3",
                nextAction = "Toca la pantalla para continuar.",
                summary = "Pasas al anochecer del día siguiente."
            )

            stage == NightShiftStage.N3_ENDING_834 || stage == NightShiftStage.N3_BINOCULARS_DIRTY -> StoryGuideInfo(
                chapter = "8:34 PM — Binoculares",
                nextAction = "Sal al balcón y presiona ACCIÓN en el borde izquierdo para usar y limpiar tus binoculares.",
                summary = "Estás atento tras lo que ocurrió anoche.",
                tip = "Toca las 6 manchas en las lentes para limpiarlas por completo."
            )

            stage == NightShiftStage.N3_SEE_FLARE || stage == NightShiftStage.N3_ENTER_FOR_RADIO -> StoryGuideInfo(
                chapter = "8:34 PM — Luz de bengala",
                nextAction = "Ve al escritorio de la radio CB dentro de la torre y presiona ACCIÓN para contestar.",
                summary = "Alguien lanzó una bengala en el bosque y está pidiendo ayuda por la frecuencia.",
                tip = "La radio está en el escritorio principal."
            )

            stage == NightShiftStage.N3_CLOSE_DOOR_FOR_HIKER -> StoryGuideInfo(
                chapter = "Llamada de emergencia (???)",
                nextAction = "Camina hacia la puerta principal (abajo) y presiona ACCIÓN para cerrarla antes de volver a la radio.",
                summary = "Tu paranoia te impulsó a cerrar la puerta antes de seguir hablando.",
                tip = "Después regresa al escritorio de la radio."
            )

            stage == NightShiftStage.N3_HIKER_CALL -> StoryGuideInfo(
                chapter = "Radio — Excursionista perdido",
                nextAction = "Regresa al escritorio de la radio CB y presiona ACCIÓN para hablar con la persona perdida.",
                summary = "Alguien necesita orientación en medio del bosque oscuro.",
                tip = "Responde las opciones durante la conversación."
            )

            stage == NightShiftStage.N3_CHECK_MAP -> StoryGuideInfo(
                chapter = "Revisar Ironbark Trail Map",
                nextAction = if (!pr.n3MapCheckedForHiker) {
                    "Abre la computadora → 'Ironbark Trail Map' para revisar la intersección del camino."
                } else {
                    "Sal de la computadora y regresa a la radio para guiar al excursionista."
                },
                summary = "El excursionista está en una intersección y no recuerda si girar a la derecha o a la izquierda.",
                tip = "Usa los botones + y − (o pellizca) en el mapa para hacer zoom."
            )

            stage == NightShiftStage.N3_HIKER_FINAL_CALL -> StoryGuideInfo(
                chapter = "Decisión en la radio",
                nextAction = "Siéntate en el escritorio de la radio CB y presiona ACCIÓN para decirle qué camino tomar.",
                summary = "Ya revisaste el mapa; ahora responde al excursionista.",
                tip = "Si quieres volver a ver el mapa, elige la opción de salir."
            )

            stage == NightShiftStage.N3_HIKER_ENDING -> StoryGuideInfo(
                chapter = "Radio en silencio",
                nextAction = "Escucha con atención... alguien está tocando tu puerta principal.",
                summary = "La comunicación con el excursionista se cortó de repente."
            )

            stage == NightShiftStage.N3_BILLY_KNOCK -> StoryGuideInfo(
                chapter = "Alguien toca la puerta",
                nextAction = "Camina hacia la puerta principal (abajo) y presiona ACCIÓN para abrirla.",
                summary = "Se escucharon golpes fuertes en la puerta de la torre.",
                tip = "Mantén la calma antes de abrir."
            )

            stage == NightShiftStage.N3_BILLY_TALKING -> StoryGuideInfo(
                chapter = "Visita de Billy",
                nextAction = "Habla con Billy y recibe la caja de suministros de la torre.",
                summary = "La sombra afuera de tu puerta resultó ser el guardabosques Billy.",
                tip = "Elige tus respuestas durante la conversación."
            )

            stage == NightShiftStage.N3_CLOSE_DOOR_AFTER_BILLY -> StoryGuideInfo(
                chapter = "Cerrar la puerta",
                nextAction = "Presiona ACCIÓN en la puerta principal para cerrarla ahora que Billy se fue.",
                summary = "Ya tienes la caja de suministros en tus manos."
            )

            stage == NightShiftStage.N3_PLACE_SUPPLY_BOX -> StoryGuideInfo(
                chapter = "Acomodar suministros",
                nextAction = "Camina un poco hacia el centro del suelo y presiona ACCIÓN para bajar y acomodar la caja.",
                summary = "Ya cerraste la puerta; ahora deja los suministros en el suelo."
            )

            stage == NightShiftStage.N3_BILLY_ENDING -> StoryGuideInfo(
                chapter = "Suministros guardados",
                nextAction = "La caja de suministros ya está acomodada en el suelo.",
                summary = "Continúa con el reporte nocturno en la computadora."
            )

            stage == NightShiftStage.N3_CHECK_WEATHER_REPORT -> StoryGuideInfo(
                chapter = "Noche 3 — Reporte meteorológico",
                nextAction = when {
                    !pr.n3WindChecked -> "Usa el medidor de aire (en la cabaña o en EQ → USAR) para ver 23 knots."
                    !pr.n3TempChecked -> "Acércate al termómetro y presiona ACCIÓN para ver 58 °F."
                    !pr.n3ReportSubmitted -> "Abre la PC → Service Reporting: Temp = 58, Wind = 23, Weather = Cloud, Hikers = 1, Reported by = Jack → Submit."
                    else -> "Toca OK, revisa la tabla de reportes y sal de la computadora."
                },
                summary = "Completa el reporte de hoy en Rainbow 98 con los datos exactos.",
                steps = listOf(
                    step("Medir viento (23 knots)", pr.n3WindChecked, !pr.n3WindChecked),
                    step("Revisar termómetro (58 °F)", pr.n3TempChecked, pr.n3WindChecked && !pr.n3TempChecked),
                    step("Enviar reporte (Cloud · 1 · Jack)", pr.n3ReportSubmitted, pr.n3WindChecked && pr.n3TempChecked && !pr.n3ReportSubmitted),
                    step("Salir de la computadora", false, pr.n3ReportSubmitted)
                )
            )

            stage == NightShiftStage.N3_LASAGNA_FRIDGE -> StoryGuideInfo(
                chapter = "Noche 3 — Cena (Lasaña)",
                nextAction = "Acércate al refrigerador y presiona ACCIÓN para sacar la lasaña que quedó del otro día.",
                summary = "Tienes hambre después de enviar el reporte."
            )

            stage == NightShiftStage.N3_LASAGNA_MICROWAVE -> StoryGuideInfo(
                chapter = "Noche 3 — Microondas",
                nextAction = "Camina al mostrador derecho (microondas) y presiona ACCIÓN para meter la lasaña a calentar.",
                summary = "La lasaña está fría; necesita unos segundos en el microondas."
            )

            stage == NightShiftStage.N3_MICROWAVE_WAIT -> StoryGuideInfo(
                chapter = "Noche 3 — Calentando lasaña",
                nextAction = "Espera un momento o ve a la computadora y abre 'Plague.exe' para jugar contra zombies mientras se calienta.",
                summary = "Al salir de Plague.exe (o terminar el temporizador), la lasaña ya estará lista.",
                tip = "El ícono de Plague.exe está en la columna izquierda de Rainbow OS."
            )

            stage == NightShiftStage.N3_TAKE_LASAGNA -> StoryGuideInfo(
                chapter = "Noche 3 — ¡Lasaña lista!",
                nextAction = "Regresa al microondas en el mostrador derecho y presiona ACCIÓN para sacar la lasaña caliente.",
                summary = "El microondas ya sonó."
            )

            stage == NightShiftStage.N3_EAT_LASAGNA_BED -> StoryGuideInfo(
                chapter = "Noche 3 — Comer en la cama",
                nextAction = "Acércate a tu cama y presiona ACCIÓN para sentarte a comer la lasaña.",
                summary = "Toca el botón de dar bocado hasta terminar la porción."
            )

            stage == NightShiftStage.N3_DISH_IN_SINK -> StoryGuideInfo(
                chapter = "Noche 3 — Lavamanos",
                nextAction = "Lleva el traste sucio al lavamanos (pared inferior junto a la puerta) y presiona ACCIÓN para dejarlo ahí.",
                summary = "Después deberás bajar por más leña para la chimenea."
            )

            stage == NightShiftStage.N3_FINAL_UPDATE_ENDING -> StoryGuideInfo(
                chapter = "Fin actual",
                nextAction = "Has llegado al final actual de la historia.",
                summary = "El traste quedó en el lavamanos. La historia continuará en la próxima actualización.",
                tip = "Usa el botón MENÚ si deseas reiniciar o volver al inicio."
            )

            stage == NightShiftStage.N3_SILAS_NEED_WOOD -> StoryGuideInfo(
                chapter = "Noche 3 — Por leña",
                nextAction = "Sal por la puerta principal, baja las escaleras y entra al cobertizo por leña para la chimenea.",
                summary = "El fuego se está apagando y necesitas mantener la cabaña caliente."
            )

            stage == NightShiftStage.N3_SILAS_EXIT_SHED -> StoryGuideInfo(
                chapter = "Noche 3 — Salir del cobertizo",
                nextAction = "Sal por la puerta inferior del cobertizo con la leña.",
                summary = "Ya recogiste los troncos para la chimenea."
            )

            stage == NightShiftStage.N3_SILAS_TALKING -> StoryGuideInfo(
                chapter = "Noche 3 — Silas",
                nextAction = "Elige tus respuestas mientras conversas con Silas afuera del cobertizo.",
                summary = "Un desconocido calvo con overol apareció de repente en la oscuridad."
            )

            stage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> StoryGuideInfo(
                chapter = "Noche 3 — Regreso a la Torre",
                nextAction = "Sube de nuevo a la Torre 11, acércate a la chimenea/estufa y presiona ACCIÓN para colocar la leña.",
                summary = "Silas se internó de vuelta en la oscuridad del bosque."
            )

            stage == NightShiftStage.N3_SILAS_RADIO_CALL -> StoryGuideInfo(
                chapter = "Noche 3 — Radio con Connor",
                nextAction = "Acércate a la silla frente al escritorio de la radio CB y presiona ACCIÓN para sentarte y responderle a Connor.",
                summary = "Connor vio el humo de tu chimenea y te está llamando por radio."
            )

            stage == NightShiftStage.N3_SILAS_ENDING || stage == NightShiftStage.N5_TURN_OFF_LIGHT_SLEEP -> StoryGuideInfo(
                chapter = "Hora de dormir",
                nextAction = if (s.progress.lightsOn) {
                    "Apaga la luz en el interruptor junto a la puerta."
                } else {
                    "Camina hacia tu cama y presiona ACCIÓN para irte a dormir."
                },
                summary = "Ya terminaste tu llamada con Connor.",
                steps = listOf(
                    step("Apagar la luz", !s.progress.lightsOn, s.progress.lightsOn),
                    step("Ir a dormir", false, !s.progress.lightsOn)
                )
            )

            stage == NightShiftStage.N5_MONOLOGUE_CARD || stage == NightShiftStage.N5_TWO_NIGHTS_CARD || stage == NightShiftStage.N5_TIME_918_CARD -> StoryGuideInfo(
                chapter = "2 noches después",
                nextAction = "Toca la pantalla para continuar.",
                summary = "Avanzas hacia la noche de la actualización del ordenador."
            )

            stage == NightShiftStage.N5_CONNOR_UPDATE_CALL -> StoryGuideInfo(
                chapter = "9:18 PM — Llamada de Connor",
                nextAction = "Responde a Connor en la radio sobre la actualización de seguridad.",
                summary = "El cuartel central envió una actualización importante para Rainbow OS."
            )

            stage == NightShiftStage.N5_PC_CONSOLE_UPDATE -> StoryGuideInfo(
                chapter = "Actualizar sistema — Console",
                nextAction = if (!pr.n5ConsoleUpdated) {
                    "Abre la PC → Console. Escribe HELP, luego CHKUPD, luego UPDATE, código 4346084 y línea activa 5487."
                } else {
                    "La actualización terminó y el escritorio se puso verde. Sal de la computadora."
                },
                summary = "Usa la consola de Rainbow OS para instalar el paquete de seguridad.",
                tip = "Las líneas ocupadas son 5416, 1045 y 5987; la activa es 5487.",
                steps = listOf(
                    step("Abrir Console en la PC", pr.n5ConsoleUpdated, !pr.n5ConsoleUpdated),
                    step("CHKUPD → UPDATE → 4346084 → 5487", pr.n5ConsoleUpdated, !pr.n5ConsoleUpdated),
                    step("Salir de la computadora", false, pr.n5ConsoleUpdated)
                )
            )

            stage == NightShiftStage.N5_GENERATOR_OUTAGE -> StoryGuideInfo(
                chapter = "Apagón — Generador P 2500",
                nextAction = "Sal por la puerta principal, baja las escaleras y recarga el Generador P 2500 a la derecha.",
                summary = "Se cortó la electricidad tras actualizar el sistema y está lloviendo afuera."
            )

            stage == NightShiftStage.N5_OUTHOUSE_PEE -> StoryGuideInfo(
                chapter = "Baño portátil",
                nextAction = "Entra al baño portátil azul junto a la base de la torre.",
                summary = "La electricidad ya volvió; usa el baño portátil antes de subir."
            )

            stage == NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> StoryGuideInfo(
                chapter = "Volver a la Torre 11",
                nextAction = "Sube las escaleras de regreso a la puerta de la Torre 11.",
                summary = "Está lloviendo afuera."
            )

            stage == NightShiftStage.N5_ONE_WEEK_LATER_ENDING -> StoryGuideInfo(
                chapter = "Una semana después",
                nextAction = "Toca la pantalla para continuar hacia la noche final.",
                summary = "Una semana ha pasado desde la tormenta.",
                tip = "Mantén silencio cuando sea necesario."
            )

            stage == NightShiftStage.FIN_MONOLOGUE_CARD || stage == NightShiftStage.FIN_TIME_234_CARD -> StoryGuideInfo(
                chapter = "Noche Final — 2:34 AM",
                nextAction = "Toca la pantalla para continuar.",
                summary = "Connor vuelve a llamarte de madrugada."
            )

            stage == NightShiftStage.FIN_WAKE_RADIO_LISTEN || stage == NightShiftStage.FIN_STAND_UP_RADIO -> StoryGuideInfo(
                chapter = "2:34 AM — Despertar",
                nextAction = "Levántate de la cama y acércate a la radio CB en el escritorio.",
                summary = "La radio funciona aunque la luz esté apagada."
            )

            stage == NightShiftStage.FIN_CONNOR_RADIO_CALL -> StoryGuideInfo(
                chapter = "2:34 AM — Radio con Connor",
                nextAction = "Usa la radio CB en el escritorio y responde a Connor.",
                summary = "Hay otro humo al oeste."
            )

            stage == NightShiftStage.FIN_DOOR_CONNOR_FAREWELL -> StoryGuideInfo(
                chapter = "2:37 AM — Salir al balcón",
                nextAction = "Abre la puerta principal de la Torre 11.",
                summary = "Connor se despedirá por radio antes de que salgas."
            )

            stage == NightShiftStage.FIN_BINOCULARS_RITUAL -> StoryGuideInfo(
                chapter = "2:39 AM — El ritual",
                nextAction = "Ve al borde izquierdo del balcón y usa tus binoculares.",
                summary = "Haz zoom para ver qué ocurre en el claro."
            )

            stage == NightShiftStage.FIN_CAMERA_RITUAL -> StoryGuideInfo(
                chapter = "2:40 AM — Tomar pruebas",
                nextAction = "En el mismo borde del balcón, usa la cámara para tomar la foto.",
                summary = "Es la única prueba de lo que viste."
            )

            stage == NightShiftStage.FIN_HIDE_UNDER_BED -> StoryGuideInfo(
                chapter = "2:41 AM — ¡Escóndete!",
                nextAction = "Corre a la cama y presiona ACCIÓN para esconderte debajo.",
                summary = "Guarda completo silencio cuando entre."
            )

            stage == NightShiftStage.FIN_ESCAPE_TOWER -> StoryGuideInfo(
                chapter = "2:42 AM — Escapar",
                nextAction = "Sal por la puerta principal de la Torre 11.",
                summary = "Parece que ya se fue... por ahora."
            )

            stage == NightShiftStage.FIN_STAIRS_CHASE -> StoryGuideInfo(
                chapter = "2:42 AM — ¡Persecución!",
                nextAction = "Mantén presionado CORRER y baja corriendo a la base de la torre.",
                summary = "La silueta con cuernos viene por ti."
            )

            stage == NightShiftStage.FIN_BASE_HIDE_OUTHOUSE -> StoryGuideInfo(
                chapter = "2:43 AM — ¡Baño portátil!",
                nextAction = "Mantén CORRER y métete al baño portátil antes de que se acabe el tiempo.",
                summary = "No hagas ruido hasta que se aleje."
            )

            stage == NightShiftStage.FIN_BASE_RUN_CAMPER -> StoryGuideInfo(
                chapter = "2:44 AM — ¡Al camper!",
                nextAction = "Corre hacia tu camper estacionado a la izquierda y presiona ACCIÓN.",
                summary = "Es tu única salida de Ironbark."
            )

            // Gold Creek debrief & Day 2
            stage == NightShiftStage.DAY2_PUT_MUG -> StoryGuideInfo(
                chapter = "Día 2 — Llamada entrante",
                nextAction = "Camina al trastero/estante de cocina y presiona ACCIÓN para dejar tu taza de café.",
                summary = "Connor te está llamando por radio, pero primero deja la taza.",
                tip = "Luego siéntate en el escritorio de la radio."
            )

            stage == NightShiftStage.DAY2_CONNOR_RADIO -> StoryGuideInfo(
                chapter = "Día 2 — Radio con Connor",
                nextAction = "Acércate al escritorio de la radio y presiona ACCIÓN para hablar con Connor.",
                summary = "Connor (Torre 12) tiene novedades sobre el sector norte.",
                tip = "Elige tus respuestas en el diálogo."
            )

            stage == NightShiftStage.DAY2_LOOK_SMOKE -> StoryGuideInfo(
                chapter = "Día 2 — Buscar humo",
                nextAction = "Sal por la puerta al balcón (o mira con los binoculares) para encontrar el humo blanco en el norte.",
                summary = "Connor quiere saber si ves humo cerca del sendero de Lacey.",
                tip = "Usa el botón ACCIÓN para mirar por los binoculares."
            )

            stage == NightShiftStage.DAY2_SMOKE_SPOTTED -> StoryGuideInfo(
                chapter = "Día 2 — Reportar humo",
                nextAction = "Regresa a la radio CB en el escritorio y presiona ACCIÓN para avisarle a Connor.",
                summary = "Ya ubicaste el humo blanco en el bosque.",
                tip = "Prepárate para salir hacia Gold Creek Trail."
            )

            stage == NightShiftStage.GC_TAKE_BEAR_SPRAY -> StoryGuideInfo(
                chapter = "Día 2 — Prepararse para salir",
                nextAction = "Recoge el aerosol contra osos dentro de la cabaña con ACCIÓN.",
                summary = "Connor te advirtió que no salgas al bosque sin repelente de osos.",
                tip = "Al recogerlo podrás equiparlo o usarlo desde EQ."
            )

            stage == NightShiftStage.GC_GO_GOLD_CREEK -> StoryGuideInfo(
                chapter = "Día 2 — Salida a Gold Creek",
                nextAction = "Sal por la puerta principal, baja las escaleras y sigue hacia la izquierda al cruce → derecha (Gold Creek Trail).",
                summary = "Lleva el aerosol contra osos y la linterna contigo.",
                tip = "Desde EQ puedes elegir qué objeto tener en la mano."
            )

            stage == NightShiftStage.GC_RETURN_CROSSROADS -> StoryGuideInfo(
                chapter = "Regreso a la Torre 11",
                nextAction = "Vuelve al escritorio de la radio CB para informarle a Connor lo que ocurrió.",
                summary = "Ya regresaste del campamento en Gold Creek Trail.",
                tip = "Si aún estás afuera, sigue las señales a la izquierda hacia Torre 11."
            )

            stage == NightShiftStage.GC_RETURN_RADIO_DEBRIEF -> StoryGuideInfo(
                chapter = "Informe final — Radio",
                nextAction = "Acércate a la radio CB y presiona ACCIÓN para hablar con Connor sobre lo que viste.",
                summary = "Cuéntale todo sobre las personas y el campamento en Gold Creek Trail.",
                tip = "Al terminar la llamada empezará la secuencia final de la Noche 2."
            )

            // 3:26 AM sequence
            stage == NightShiftStage.ASLEEP_326 -> StoryGuideInfo(
                chapter = "3:26 AM",
                nextAction = "Toca la pantalla para despertar.",
                summary = "Algo suena por la radio en plena madrugada."
            )

            stage == NightShiftStage.WAKE_IN_BED -> StoryGuideInfo(
                chapter = "3:26 AM — Despertar",
                nextAction = "Presiona ACCIÓN para levantarte de la cama.",
                summary = "Escuchaste estática o voces raras saliendo de la radio.",
                tip = "El efecto de sueño se quitará en cuanto te levantes."
            )

            stage == NightShiftStage.WAKE_CHECK_RADIO -> StoryGuideInfo(
                chapter = "3:26 AM — Radio",
                nextAction = "Ve al escritorio de la radio y presiona ACCIÓN para revisar qué suena.",
                summary = "Alguien parecía estar hablando por la frecuencia.",
                tip = "Usa el botón ACCIÓN junto al radio."
            )

            stage == NightShiftStage.WAKE_PEE_BALCONY -> StoryGuideInfo(
                chapter = "3:26 AM — Balcón",
                nextAction = "Sal por la puerta principal al balcón y acércate al borde derecho.",
                summary = "Ya estás despierto, sal un momento al balcón exterior.",
                tip = "Presiona ACCIÓN en la puerta sur."
            )

            stage == NightShiftStage.WAKE_BINOCULARS_SHADOWS -> StoryGuideInfo(
                chapter = "3:26 AM — Binoculares",
                nextAction = "Sal al balcón y usa los binoculares en el lado izquierdo para mirar el bosque.",
                summary = "Parece que algo se mueve allá abajo entre los árboles.",
                tip = "Toca ACCIÓN frente al borde izquierdo."
            )

            stage == NightShiftStage.WAKE_BACK_TO_BED -> StoryGuideInfo(
                chapter = "3:26 AM — Volver a dormir",
                nextAction = "Acércate a tu cama y presiona ACCIÓN para volver a dormir.",
                summary = "Viste dos sombras con linterna en el bosque... intenta descansar hasta la mañana.",
                tip = "Al dormir avanzará a la Noche 2."
            )

            stage == NightShiftStage.NOCHE_2_CARD -> StoryGuideInfo(
                chapter = "Noche 2",
                nextAction = "Toca la pantalla para continuar al siguiente día.",
                summary = "Amanece en la Torre 11."
            )

            // Night 1 shift
            stage == NightShiftStage.CONNOR_ASK_FIRE -> StoryGuideInfo(
                chapter = "Noche 1 — Estufa apagada",
                nextAction = "Acércate a la estufa de leña cerca de la puerta y revísala con ACCIÓN.",
                summary = "Connor no ve humo saliendo de tu torre y te pidió encenderla.",
                tip = "Después te tocará ir por leña al cobertizo."
            )

            stage == NightShiftStage.NEED_FIREWOOD -> StoryGuideInfo(
                chapter = "Noche 1 — Buscar leña",
                nextAction = if (!s.holdingFirewood) {
                    "Sal por la puerta de abajo, baja las escaleras y entra al cobertizo para tomar madera cortada."
                } else {
                    "Pon la leña en la estufa de tu cabaña con ACCIÓN."
                },
                summary = "No había leña dentro de la Torre 11.",
                tip = "El cobertizo está en la base, arriba a la izquierda."
            )

            stage == NightShiftStage.LIGHT_STOVE -> StoryGuideInfo(
                chapter = "Noche 1 — Encender la estufa",
                nextAction = when {
                    !pr.woodPlaced && !s.holdingFirewood -> "Baja al cobertizo para tomar leña cortada."
                    !pr.woodPlaced -> "Acércate a la estufa y presiona ACCIÓN para colocar la leña."
                    !pr.hasGasCan -> "Recoge el bidón de gasolina dentro de la cabaña."
                    !pr.gasPoured -> "Acércate a la estufa y echa un poco de gasolina."
                    !pr.hasMatches -> "Recoge los cerillos dentro de la cabaña."
                    !s.progress.stoveLit -> "Acércate a la estufa y enciéndela con los cerillos."
                    !pr.stoveDoorClosed -> "Presiona ACCIÓN en la estufa para cerrar la puertita."
                    else -> "Espera un momento a que Connor te hable por radio."
                },
                summary = "Sigue el orden para prender la estufa de manera segura.",
                steps = listOf(
                    step("Colocar la leña", pr.woodPlaced, !pr.woodPlaced),
                    step("Tomar bidón de gasolina", pr.hasGasCan, pr.woodPlaced && !pr.hasGasCan),
                    step("Echar gasolina", pr.gasPoured, pr.hasGasCan && !pr.gasPoured),
                    step("Tomar cerillos", pr.hasMatches, pr.gasPoured && !pr.hasMatches),
                    step("Encender fuego", s.progress.stoveLit, pr.hasMatches && !s.progress.stoveLit),
                    step("Cerrar puerta de la estufa", pr.stoveDoorClosed, s.progress.stoveLit && !pr.stoveDoorClosed)
                )
            )

            stage == NightShiftStage.REPLY_REPORT -> StoryGuideInfo(
                chapter = "Noche 1 — Radio con Connor",
                nextAction = "Siéntate en el escritorio de la radio CB y contéstale a Connor.",
                summary = "Ya encendiste la estufa; avísale por radio.",
                tip = "Usa el botón ACCIÓN junto al radio."
            )

            stage == NightShiftStage.CHECK_GEAR_AND_WEATHER -> StoryGuideInfo(
                chapter = "Noche 1 — Equipo y reporte",
                nextAction = when {
                    !pr.hasBinoculars -> "Recoge los binoculares dentro de la cabaña."
                    !pr.windChecked -> "Usa el medidor de viento para anotar la velocidad (20 knots)."
                    !pr.tempChecked -> "Revisa el termómetro para ver la temperatura (46.5 °F)."
                    !pr.skyChecked -> "Usa los binoculares para revisar el cielo."
                    !pr.reportFormSubmitted -> "Abre la computadora → Service Reporting y envía tu reporte."
                    else -> "Sal de la computadora para escuchar a Connor."
                },
                summary = "Revisa tu equipo y completa el primer reporte en Rainbow 98.",
                steps = listOf(
                    step("Tomar binoculares", pr.hasBinoculars, !pr.hasBinoculars),
                    step("Medir viento", pr.windChecked, pr.hasBinoculars && !pr.windChecked),
                    step("Ver termómetro", pr.tempChecked, pr.windChecked && !pr.tempChecked),
                    step("Revisar cielo con binoculares", pr.skyChecked, pr.tempChecked && !pr.skyChecked),
                    step("Enviar reporte en Rainbow 98", pr.reportFormSubmitted, pr.skyChecked && !pr.reportFormSubmitted)
                )
            )

            stage == NightShiftStage.CONNOR_GOODNIGHT -> StoryGuideInfo(
                chapter = "Noche 1 — Buenas noches",
                nextAction = "Habla con Connor por la radio CB en el escritorio.",
                summary = "Ya enviaste tu reporte; despídete de Connor antes de dormir."
            )

            stage == NightShiftStage.FREE_ROAM_SLEEP -> StoryGuideInfo(
                chapter = "Noche 1 — A dormir",
                nextAction = if (s.progress.lightsOn) {
                    "Apaga la luz en el interruptor junto a la puerta."
                } else {
                    "Acércate a la cama y presiona ACCIÓN para dormir."
                },
                summary = "Termina tu primer turno descansando en la Torre 11.",
                steps = listOf(
                    step("Apagar la luz", !s.progress.lightsOn, s.progress.lightsOn),
                    step("Ir a la cama", false, !s.progress.lightsOn)
                )
            )

            // Initial arrival in Tower 11
            else -> buildTowerArrivalGuide(s, pr)
        }
    }

    private fun buildTowerArrivalGuide(s: GameUiState, pr: PrologueProgress): StoryGuideInfo {
        val t = pr.towerArrivalStage
        val next = when (t) {
            TowerArrivalStage.LIGHTS_OFF -> "Camina junto a la puerta y presiona ACCIÓN en el interruptor para encender las luces."
            TowerArrivalStage.DROP_SUITCASE -> "Acércate a la cama y presiona ACCIÓN para dejar tu maleta en el suelo."
            TowerArrivalStage.CLOSE_DOOR -> "Regresa a la puerta principal de abajo y presiona ACCIÓN para cerrarla."
            TowerArrivalStage.SIT_RADIO_STATIC -> "Ve al escritorio de la radio CB y presiona ACCIÓN para probarla."
            TowerArrivalStage.COMPUTER_UPDATE -> "Usa la computadora del escritorio y actualiza el sistema a Rainbow 98."
            TowerArrivalStage.FIND_PASSWORD -> "Párate de la silla y revisa el pizarrón/tablero con el mapa del bosque para encontrar la contraseña."
            TowerArrivalStage.COMPUTER_LOGIN -> "Regresa a la computadora y escribe la contraseña (regla 4 del pizarrón: ironbark)."
            TowerArrivalStage.RAINBOW_OS -> "Explora el escritorio de Rainbow 98 y luego sal de la computadora."
            TowerArrivalStage.CONNOR_CALL -> "Habla con Connor Hawkins por la radio CB en el escritorio."
            TowerArrivalStage.DONE_LOCKED -> "Acércate a la estufa de leña cerca de la entrada y revísala."
        }
        return StoryGuideInfo(
            chapter = "Llegada a la Torre 11",
            nextAction = next,
            summary = "Instálate en la cabina antes de empezar tu primer turno nocturno.",
            tip = "Puedes usar el botón EQ en cualquier momento para ver o equipar tus objetos.",
            steps = listOf(
                step("Encender las luces", s.progress.lightsOn || t.ordinal > TowerArrivalStage.LIGHTS_OFF.ordinal, t == TowerArrivalStage.LIGHTS_OFF),
                step("Dejar la maleta junto a la cama", pr.suitcaseDropped, t == TowerArrivalStage.DROP_SUITCASE),
                step("Cerrar la puerta principal", pr.doorClosed, t == TowerArrivalStage.CLOSE_DOOR),
                step("Probar la radio (estática)", pr.radioStaticHeard, t == TowerArrivalStage.SIT_RADIO_STATIC),
                step("Actualizar PC a Rainbow 98", pr.rainbowUpdated, t == TowerArrivalStage.COMPUTER_UPDATE),
                step("Buscar clave en el pizarrón", pr.sawRulesPassword, t == TowerArrivalStage.FIND_PASSWORD),
                step("Iniciar sesión en Rainbow 98", pr.rainbowUnlocked, t == TowerArrivalStage.COMPUTER_LOGIN),
                step("Hablar con Connor por radio", pr.connorCallDone, t == TowerArrivalStage.CONNOR_CALL)
            )
        )
    }

    private fun step(label: String, done: Boolean, current: Boolean) =
        StoryGuideStep(label = label, done = done, current = current && !done)
}
