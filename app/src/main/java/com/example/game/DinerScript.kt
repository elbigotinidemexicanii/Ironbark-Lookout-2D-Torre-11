package com.example.game

/**
 * Exact dialogues, choices, customer forest banter, Kayla post-meal SMS, and 8:02 pm arrival
 * for the expanded Ironbark 2D Diner & Road prologue.
 */
object DinerScript {
    // ---- CHOICES ----
    val READY_TO_ORDER_CHOICE = ActiveChoice(
        id = "barbara_ready",
        title = "¿ESTÁS LISTO PARA PEDIR?",
        options = listOf(
            ChoiceOption("yes", "Sí", "Ver menú"),
            ChoiceOption("no", "No", "Pedir más tarde")
        )
    )

    val FOOD_CHOICE = ActiveChoice(
        id = "barbara_food",
        title = "¿QUÉ LE GUSTARÍA ORDENAR HOY?",
        options = listOf(
            ChoiceOption("burger", "Hamburguesa de queso con papas fritas"),
            ChoiceOption("chicken", "Sándwich de pollo grillado con aros de cebolla"),
            ChoiceOption("meatball", "Sándwich de albóndigas con nuggets de pollo")
        )
    )

    val DRINK_CHOICE = ActiveChoice(
        id = "barbara_drink",
        title = "¿LE GUSTARÍA ALGO DE BEBER?",
        options = listOf(
            ChoiceOption("coke", "Una Coca-Cola grande"),
            ChoiceOption("coffee", "Café"),
            ChoiceOption("slush", "Slush de fresa")
        )
    )

    val ANYTHING_ELSE_CHOICE = ActiveChoice(
        id = "barbara_more",
        title = "PERFECTO. ¿ALGO MÁS?",
        options = listOf(
            ChoiceOption("all_thanks", "Eso será todo, gracias"),
            ChoiceOption("thats_it", "Eso es"),
            ChoiceOption("no_more", "No")
        )
    )

    val ACK_ORDER_CHOICE = ActiveChoice(
        id = "barbara_ack",
        title = "RESPONDER A BÁRBARA",
        options = listOf(
            ChoiceOption("will_do", "Lo haré"),
            ChoiceOption("sounds_good", "Suena bien, se lo agradezco")
        )
    )

    val PAY_BILL_CHOICE = ActiveChoice(
        id = "barbara_bill",
        title = "CUENTA: $6",
        options = listOf(
            ChoiceOption("0", "Pagar \$6", "Sin propina"),
            ChoiceOption("15", "Pagar \$6 y 15% de propina", "\$6.90 total"),
            ChoiceOption("50", "Pagar \$6 y 50% de propina", "\$9.00 total")
        )
    )

    // ---- CUSTOMER RANDOM CHAT LINES ----
    private val customer1Lines = listOf(
        "He manejado por estos bosques veinte años. De noche es mejor no bajar del auto si escuchas pasos entre los pinos.",
        "Las torres de Ironbark son tranquilas... hasta que ves fogatas donde no debería haber nadie.",
        "Dicen que los campistas pierden el rastro cerca de Lazy Trail. Ten mucho cuidado por allá."
    )

    private val customer2Lines = listOf(
        "¿Vas a trabajar en el servicio forestal? Asegúrate de revisar bien las cerraduras de tu cabaña.",
        "Me gusta el bosque de día, pero cuando cae la niebla todo se vuelve silencioso demasiado rápido.",
        "La última chica que estuvo en ese puesto no duró mucho. Seguro tú aguantas mejor."
    )

    private val customer3Lines = listOf(
        "El café de aquí te revive hasta en las peores madrugadas.",
        "Si el camino a la torre se pone oscuro, no te fíes de las sombras entre los árboles.",
        "Cuídate allá arriba, chico. Nadie oye gritar desde lo profundo del parque."
    )

    private val customerMidLines = listOf(
        "¿Primera vez en la torre? Lleva una buena linterna y nunca dejes la puerta sin seguro.",
        "La semana pasada desapareció un chico cerca de los senderos del norte. No confíes en la calma del bosque.",
        "Aquí todos nos conocemos, pero últimamente llegan tipos raros de noche en camionetas oscuras."
    )

    fun customerDialogue(customerId: InteractableId, seed: Int): List<DialogueLine> {
        val (name, line) = when (customerId) {
            InteractableId.DINER_CUSTOMER_1 -> "Viajero" to customer1Lines[seed.mod(customer1Lines.size)]
            InteractableId.DINER_CUSTOMER_MID -> "Cliente" to customerMidLines[seed.mod(customerMidLines.size)]
            InteractableId.DINER_CUSTOMER_2 -> "Camionera" to customer2Lines[seed.mod(customer2Lines.size)]
            else -> "Cliente" to customer3Lines[seed.mod(customer3Lines.size)]
        }
        return listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                speakerName = name.uppercase(),
                text = "«$line»"
            ),
            DialogueLine(
                speaker = Speaker.JACK,
                speakerName = "Jack Nelson",
                text = "Gracias por el consejo... creo.",
                mood = PortraitMood.CONCERNED
            )
        )
    }

    // ---- DINER FLOW SCRIPTS ----
    fun enterDinerGreeting(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "¡Elige el asiento que quieras!",
            soundCue = "[Campanilla de entrada]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Muy bien, gracias.",
            mood = PortraitMood.CALM
        )
    )

    fun barbaraApproaches(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "Buenas noches, soy Bárbara, ¿estás listo para pedir?"
        )
    )

    fun barbaraNotReady(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "No, dame un momento por favor."
        ),
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "Está bien, vuelvo en unos segundos."
        )
    )

    fun barbaraAfterFood(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "¡Ajá, nuestra comida es la mejor del oeste! ¿Le gustaría algo de beber?"
        )
    )

    fun barbaraBringSoon(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "¡Genial, traeré la comida tan pronto como esté lista! Solo dígame si necesita algo más."
        )
    )

    fun bathroomHabitThought(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Siempre he tenido la costumbre de orinar antes de comer.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "CAFETERÍA",
            text = "Te levantas para ir al BAÑO en la esquina superior derecha."
        )
    )

    fun barbaraDeliversFood(food: String, drink: String): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "Aquí tienes: $food y $drink. ¡Buen provecho!",
            soundCue = "[Platos servidos en la mesa]"
        )
    )

    fun afterMealBarbaraChat(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "¿Has disfrutado de la comida?"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Sí, estaba muy buena.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "¿Desea algo más o le traigo la cuenta?"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "La cuenta, por favor.",
            mood = PortraitMood.CALM
        ),
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "Perfecto, ahora vuelvo."
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Gracias.",
            mood = PortraitMood.CALM
        )
    )

    fun kaylaAfterMealSms(food: String): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.KAYLA,
            speakerName = "Kayla Nelson",
            text = "¿Y qué tal? ¿Estuvo rica la comida en el restaurante?",
            isPhoneMessage = true,
            chatHeader = "Kayla Nelson",
            soundCue = "[Nuevo SMS — Kayla Nelson]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Sí Kay, pedí $food. Buenísimo como dijiste :)",
            isPhoneMessage = true,
            chatHeader = "Kayla Nelson"
        ),
        DialogueLine(
            speaker = Speaker.KAYLA,
            speakerName = "Kayla Nelson",
            text = "¡Jaja te lo dije! Maneja con cuidado esta noche.",
            isPhoneMessage = true,
            chatHeader = "Kayla Nelson"
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "TELÉFONO",
            text = "Cierras la conversación con Kayla."
        )
    )

    fun barbaraBringsBill(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = "Aquí está la cuenta, son \$6.",
            soundCue = "[Recibo sobre la mesa]"
        )
    )

    fun barbaraThanksAfterBill(tipPercent: Int): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.WAITRESS,
            speakerName = "Bárbara",
            text = if (tipPercent > 0) "¡Gracias por la propina! Que tengas un buen viaje." else "¡Gracias! Que tengas un buen viaje.",
            soundCue = "[Caja registradora]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Hora de volver a la camper y seguir rumbo a Ironbark.",
            mood = PortraitMood.CALM
        )
    )

    fun nightArrival802Lines(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            speakerName = "8:02 PM",
            text = "8:02 pm — Llegas a la entrada del Parque Estatal Ironbark.",
            soundCue = "[Motor bajando velocidad]"
        ),
        DialogueLine(
            speaker = Speaker.JACK,
            speakerName = "Jack Nelson",
            text = "Estaciono la camper en el espacio libre y camino hacia la oficina del guardabosques principal.",
            mood = PortraitMood.CALM
        )
    )
}
