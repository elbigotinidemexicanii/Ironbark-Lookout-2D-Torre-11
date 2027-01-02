package com.example.game

enum class AppLanguage(val code: String, val label: String) {
    ES("ES", "Español"),
    EN("EN", "English"),
    PT("PT", "Português")
}

data class IntroSlide(
    val title: String? = null,
    val subtitle: String? = null,
    val paragraphs: List<String> = emptyList(),
    val isYellow: Boolean = false,
    val lineByLine: Boolean = false,
    val durationMs: Long = 3400L
)

data class LocalizedStrings(
    val menuSubtitleTop: String,
    val menuSubtitleBottom: String,
    val play: String,
    val continueGame: String,
    val options: String,
    val credits: String,
    val exit: String,
    val pauseTitle: String,
    val resume: String,
    val restart: String,
    val mainMenu: String,
    val optionsTitle: String,
    val back: String,
    val audioSection: String,
    val masterVol: String,
    val sfxVol: String,
    val ambientVol: String,
    val controlsSection: String,
    val dpadLabel: String,
    val joystickLabel: String,
    val controlsOpacity: String,
    val visualSection: String,
    val vhsFilter: String,
    val haptics: String,
    val ambientSubtitles: String,
    val storyHelp: String,
    val languageSection: String,
    val actionLabel: String,
    val flashlightLabel: String,
    val stealthLabel: String,
    val creditsTitle: String,
    val creditsLine1: String,
    val creditsLine2: String,
    val creditsLine3: String,
    val exitTitle: String,
    val exitMessage: String,
    val cancel: String,
    val inventoryTitle: String,
    val turnOn: String,
    val turnOff: String,
    val tapToContinue: String,
    val skipIntro: String,
    val versionBadge: String,
    val displaySection: String,
    val aspectRatioLabel: String,
    val audioProfileLabel: String,
    val shaderQualityLabel: String,
    val showTouchControlsLabel: String
)

object GameStrings {
    fun of(lang: AppLanguage): LocalizedStrings = when (lang) {
        AppLanguage.ES -> LocalizedStrings(
            menuSubtitleTop = "PARQUE ESTATAL · TURNO NOCTURNO",
            menuSubtitleBottom = "TORRE 11 · PROTOTIPO 2D",
            play = "JUGAR",
            continueGame = "CONTINUAR",
            options = "OPCIONES",
            credits = "CRÉDITOS",
            exit = "SALIR",
            pauseTitle = "PAUSA",
            resume = "REANUDAR",
            restart = "REINICIAR HISTORIA",
            mainMenu = "MENÚ PRINCIPAL",
            optionsTitle = "OPCIONES",
            back = "VOLVER",
            audioSection = "AUDIO",
            masterVol = "Volumen General",
            sfxVol = "Efectos (SFX)",
            ambientVol = "Ambiente",
            controlsSection = "CONTROLES TÁCTILES",
            dpadLabel = "D-PAD EN CRUZ",
            joystickLabel = "JOYSTICK VIRTUAL",
            controlsOpacity = "Opacidad Controles",
            visualSection = "VISUAL Y ACCESIBILIDAD",
            vhsFilter = "Filtro VHS / Grano CRT",
            haptics = "Vibración Háptica",
            ambientSubtitles = "Subtítulos Ambientales",
            storyHelp = "Ayuda / Guía de historia",
            languageSection = "IDIOMA",
            actionLabel = "ACCIÓN",
            flashlightLabel = "LINTE",
            stealthLabel = "SIGILO",
            creditsTitle = "CRÉDITOS",
            creditsLine1 = "Ironbark Lookout 2D — Adaptación móvil pixel-perfect.",
            creditsLine2 = "Estilo visual: 2D Top-Down (480×270 sin suavizado), inspirado en RPG Maker y To the Moon.",
            creditsLine3 = "Incluye: Intro narrativa, prólogo completo en carretera/cafetería/oficina y cabina de la Torre 11.",
            exitTitle = "¿SALIR DEL JUEGO?",
            exitMessage = "Tu progreso se guarda automáticamente.",
            cancel = "CANCELAR",
            inventoryTitle = "INVENTARIO · TORRE 11",
            turnOn = "ENCENDER",
            turnOff = "APAGAR",
            tapToContinue = "Toca para continuar",
            skipIntro = "OMITIR",
            versionBadge = "v0.4 · MÓVIL · TV · GAMEPAD",
            displaySection = "PANTALLA Y SHADERS",
            aspectRatioLabel = "Relación de aspecto",
            audioProfileLabel = "Calidad de bocinas",
            shaderQualityLabel = "Shaders de ambiente",
            showTouchControlsLabel = "Controles táctiles en pantalla"
        )

        AppLanguage.EN -> LocalizedStrings(
            menuSubtitleTop = "STATE PARK · NIGHT SHIFT",
            menuSubtitleBottom = "TOWER 11 · 2D PROTOTYPE",
            play = "PLAY",
            continueGame = "CONTINUE",
            options = "OPTIONS",
            credits = "CREDITS",
            exit = "EXIT",
            pauseTitle = "PAUSED",
            resume = "RESUME",
            restart = "RESTART STORY",
            mainMenu = "MAIN MENU",
            optionsTitle = "OPTIONS",
            back = "BACK",
            audioSection = "AUDIO",
            masterVol = "Master Volume",
            sfxVol = "Sound Effects (SFX)",
            ambientVol = "Ambience",
            controlsSection = "TOUCH CONTROLS",
            dpadLabel = "CROSS D-PAD",
            joystickLabel = "VIRTUAL JOYSTICK",
            controlsOpacity = "Controls Opacity",
            visualSection = "VISUAL & ACCESSIBILITY",
            vhsFilter = "VHS / CRT Grain Filter",
            haptics = "Haptic Vibration",
            ambientSubtitles = "Ambient Subtitles",
            storyHelp = "Story Help / Guide",
            languageSection = "LANGUAGE",
            actionLabel = "ACTION",
            flashlightLabel = "LIGHT",
            stealthLabel = "STEALTH",
            creditsTitle = "CREDITS",
            creditsLine1 = "Ironbark Lookout 2D — Pixel-perfect mobile adaptation.",
            creditsLine2 = "Visual style: 2D Top-Down (480×270 pixelated), inspired by RPG Maker and To the Moon.",
            creditsLine3 = "Includes: Story intro, full highway/diner/office prologue, and Tower 11 cabin.",
            exitTitle = "EXIT GAME?",
            exitMessage = "Your progress is saved automatically.",
            cancel = "CANCEL",
            inventoryTitle = "INVENTORY · TOWER 11",
            turnOn = "TURN ON",
            turnOff = "TURN OFF",
            tapToContinue = "Tap to continue",
            skipIntro = "SKIP",
            versionBadge = "v0.4 · MOBILE · TV · GAMEPAD",
            displaySection = "DISPLAY & SHADERS",
            aspectRatioLabel = "Aspect ratio",
            audioProfileLabel = "Speaker profile",
            shaderQualityLabel = "Atmosphere shaders",
            showTouchControlsLabel = "On-screen touch controls"
        )

        AppLanguage.PT -> LocalizedStrings(
            menuSubtitleTop = "PARQUE ESTADUAL · TURNO NOTURNO",
            menuSubtitleBottom = "TORRE 11 · PROTÓTIPO 2D",
            play = "JOGAR",
            continueGame = "CONTINUAR",
            options = "OPÇÕES",
            credits = "CRÉDITOS",
            exit = "SAIR",
            pauseTitle = "PAUSA",
            resume = "RETOMAR",
            restart = "REINICIAR HISTÓRIA",
            mainMenu = "MENU PRINCIPAL",
            optionsTitle = "OPÇÕES",
            back = "VOLTAR",
            audioSection = "ÁUDIO",
            masterVol = "Volume Geral",
            sfxVol = "Efeitos (SFX)",
            ambientVol = "Ambiente",
            controlsSection = "CONTROLES TÁTEIS",
            dpadLabel = "D-PAD EM CRUZ",
            joystickLabel = "JOYSTICK VIRTUAL",
            controlsOpacity = "Opacidade dos Controles",
            visualSection = "VISUAL E ACESSIBILIDADE",
            vhsFilter = "Filtro VHS / Grão CRT",
            haptics = "Vibração Háptica",
            ambientSubtitles = "Legendas Ambientais",
            storyHelp = "Ajuda / Guia da história",
            languageSection = "IDIOMA",
            actionLabel = "AÇÃO",
            flashlightLabel = "LANTE",
            stealthLabel = "FURTIVO",
            creditsTitle = "CRÉDITOS",
            creditsLine1 = "Ironbark Lookout 2D — Adaptação móvel pixel-perfect.",
            creditsLine2 = "Estilo visual: 2D Top-Down (480×270 sem suavização), inspirado em RPG Maker e To the Moon.",
            creditsLine3 = "Inclui: Introdução narrativa, prólogo completo e cabine da Torre 11.",
            exitTitle = "SAIR DO JOGO?",
            exitMessage = "Seu progresso é salvo automaticamente.",
            cancel = "CANCELAR",
            inventoryTitle = "INVENTÁRIO · TORRE 11",
            turnOn = "LIGAR",
            turnOff = "DESLIGAR",
            tapToContinue = "Toque para continuar",
            skipIntro = "PULAR",
            versionBadge = "v0.4 · MÓVEL · TV · GAMEPAD",
            displaySection = "TELA E SHADERS",
            aspectRatioLabel = "Proporção de tela",
            audioProfileLabel = "Perfil de som",
            shaderQualityLabel = "Shaders de ambiente",
            showTouchControlsLabel = "Controles táteis na tela"
        )
    }

    fun introSlides(lang: AppLanguage): List<IntroSlide> = when (lang) {
        AppLanguage.ES -> listOf(
            IntroSlide(
                title = "FEARS TO FATHOM",
                subtitle = "EPISODIO 4",
                durationMs = 2800L
            ),
            IntroSlide(
                title = "MIRADOR IRONBARK",
                durationMs = 2500L
            ),
            IntroSlide(
                title = "May 12",
                durationMs = 2200L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "hola, me di cuenta de que buscabas historias mientras veía a un Youtuber jugar a Fears to Fathom: Carson House",
                    "lo que estoy a punto de contar me sucedió cuando tenía aproximadamente 24 años",
                    "se siente un poco extraño contarle esto a alguien debido a lo raro y absurdo de la situación",
                    "pero siento que hacerlo podría ayudarme a procesar mis recuerdos",
                    "sabía que compartir esta historia en cualquier otro lugar sería una idea tonta porque la gente diría que estaba mintiendo",
                    "mientras escribí esto, esta fue la experiencia más aterradora de mi vida"
                ),
                isYellow = true,
                lineByLine = true,
                durationMs = 11500L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "Soy Jack Nelson, tenía un pequeño trabajo como guardabosques en un parque estatal",
                    "solía ser un vigía de incendios en uno de los bosques más grandes del noroeste del Pacífico",
                    "kilómetros y kilómetros de un denso bosque gestionado por el servicio forestal",
                    "tenía un salario que me permitía llegar a fin de mes",
                    "pero no me podía permitir lujos como restaurantes, buena ropa, etc",
                    "",
                    "mi mayor logro hasta ahora fue poder comprarme una casa rodante con mucha ayuda monetaria de mi padre",
                    "esa casa rodante era lo único que se sentía como un hogar en ese momento"
                ),
                isYellow = false,
                lineByLine = false,
                durationMs = 11000L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "esta vez me transfirieron de un puesto a otro por circunstancias oficiales",
                    "no era un problema para mí, ya que vivía en mi casa rodante y me gustaba viajar",
                    "",
                    "me despedí un poco y me fui a la nueva ubicación",
                    "era un viaje de 2 horas"
                ),
                isYellow = true,
                lineByLine = false,
                durationMs = 8200L
            )
        )

        AppLanguage.EN -> listOf(
            IntroSlide(
                title = "FEARS TO FATHOM",
                subtitle = "EPISODE 4",
                durationMs = 2800L
            ),
            IntroSlide(
                title = "IRONBARK LOOKOUT",
                durationMs = 2500L
            ),
            IntroSlide(
                title = "May 12",
                durationMs = 2200L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "hi, I noticed you were looking for stories while watching a YouTuber play Fears to Fathom: Carson House",
                    "what I am about to tell happened to me when I was around 24 years old",
                    "it feels a little strange telling anyone about this because of how weird and absurd it was",
                    "but I feel like doing so might help me process my memories",
                    "I knew sharing this story anywhere else would be a dumb idea because people would say I was lying",
                    "as I write this, it was the most terrifying experience of my life"
                ),
                isYellow = true,
                lineByLine = true,
                durationMs = 11500L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "I'm Jack Nelson, I had a small job as a park ranger in a state park",
                    "I used to be a fire lookout in one of the largest forests in the Pacific Northwest",
                    "miles and miles of dense woodland managed by the forest service",
                    "I had a salary that barely got me to the end of the month",
                    "so I couldn't afford luxuries like restaurants, nice clothes, etc",
                    "",
                    "my biggest achievement so far was buying an RV camper with a lot of financial help from my dad",
                    "that camper was the only thing that felt like home at the time"
                ),
                isYellow = false,
                lineByLine = false,
                durationMs = 11000L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "this time I was transferred from one post to another due to official circumstances",
                    "it wasn't a problem for me since I lived in my camper and liked to travel",
                    "",
                    "I said a few goodbyes and headed to the new location",
                    "it was a 2-hour drive"
                ),
                isYellow = true,
                lineByLine = false,
                durationMs = 8200L
            )
        )

        AppLanguage.PT -> listOf(
            IntroSlide(
                title = "FEARS TO FATHOM",
                subtitle = "EPISÓDIO 4",
                durationMs = 2800L
            ),
            IntroSlide(
                title = "MIRANTE IRONBARK",
                durationMs = 2500L
            ),
            IntroSlide(
                title = "12 de Maio",
                durationMs = 2200L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "oi, percebi que você procurava histórias enquanto eu via um YouTuber jogar Fears to Fathom: Carson House",
                    "o que estou prestes a contar aconteceu comigo quando eu tinha cerca de 24 anos",
                    "parece um pouco estranho contar isso a alguém por causa do quão bizarro e absurdo foi",
                    "mas sinto que fazer isso pode me ajudar a processar minhas lembranças",
                    "eu sabia que compartilhar essa história em outro lugar seria uma ideia boba, diriam que estou mentindo",
                    "enquanto escrevo isso, foi a experiência mais aterrorizante da minha vida"
                ),
                isYellow = true,
                lineByLine = true,
                durationMs = 11500L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "Sou Jack Nelson, tinha um pequeno trabalho como guarda-florestal em um parque estadual",
                    "eu costumava ser vigia de incêndios em uma das maiores florestas do noroeste do Pacífico",
                    "quilômetros e quilômetros de floresta densa gerenciada pelo serviço florestal",
                    "eu tinha um salário que dava apenas para chegar ao fim do mês",
                    "mas não podia pagar luxos como restaurantes, roupas boas, etc",
                    "",
                    "minha maior conquista até agora foi comprar um trailer com muita ajuda financeira do meu pai",
                    "aquele trailer era a única coisa que parecia um lar naquele momento"
                ),
                isYellow = false,
                lineByLine = false,
                durationMs = 11000L
            ),
            IntroSlide(
                paragraphs = listOf(
                    "dessa vez fui transferido de um posto para outro por circunstâncias oficiais",
                    "não era um problema para mim, já que eu morava no meu trailer e gostava de viajar",
                    "",
                    "me despedi um pouco e parti para o novo local",
                    "era uma viagem de 2 horas"
                ),
                isYellow = true,
                lineByLine = false,
                durationMs = 8200L
            )
        )
    }

    fun sceneTitle(scene: SceneId, lang: AppLanguage): String = when (lang) {
        AppLanguage.ES -> scene.displayTitle
        AppLanguage.EN -> when (scene) {
            SceneId.PROLOGUE_INTRO -> "IRONBARK"
            SceneId.PROLOGUE_DRIVE_DAY -> "ROUTE 19 — DAY"
            SceneId.PROLOGUE_DINER_EXTERIOR -> "DINER PARKING"
            SceneId.PROLOGUE_DINER -> "ROADSIDE DINER"
            SceneId.PROLOGUE_BATHROOM -> "RESTROOM"
            SceneId.PROLOGUE_DRIVE_NIGHT -> "ROUTE 19 — NIGHT"
            SceneId.PROLOGUE_RANGER_OUTSIDE -> "PARK ENTRANCE"
            SceneId.PROLOGUE_RANGER_OFFICE -> "CHIEF'S OFFICE"
            SceneId.PROLOGUE_TRAIL_BRIDGE -> "BRIDGE & TOWER"
            SceneId.PROLOGUE_TRAIL_CROSSROADS -> "CROSSROADS"
            SceneId.PROLOGUE_TOWER_BASE -> "TOWER 11 BASE"
            SceneId.PROLOGUE_SHED -> "STORAGE SHED"
            SceneId.PROLOGUE_TOWER_STAIRS -> "TOWER 11 STAIRS"
            SceneId.TOWER_CABIN -> "TOWER 11"
            SceneId.GOLD_CREEK_TRAIL -> "GOLD CREEK TRAIL"
            SceneId.CAMPSITE_NIGHT -> "CAMPSITE"
        }
        AppLanguage.PT -> when (scene) {
            SceneId.PROLOGUE_INTRO -> "IRONBARK"
            SceneId.PROLOGUE_DRIVE_DAY -> "RODOVIA 19 — DIA"
            SceneId.PROLOGUE_DINER_EXTERIOR -> "ESTACIONAMENTO"
            SceneId.PROLOGUE_DINER -> "LANCHONETE DE ESTRADA"
            SceneId.PROLOGUE_BATHROOM -> "BANHEIRO"
            SceneId.PROLOGUE_DRIVE_NIGHT -> "RODOVIA 19 — NOITE"
            SceneId.PROLOGUE_RANGER_OUTSIDE -> "ENTRADA DO PARQUE"
            SceneId.PROLOGUE_RANGER_OFFICE -> "ESCRITÓRIO DO CHEFE"
            SceneId.PROLOGUE_TRAIL_BRIDGE -> "PONTE E ANTENA"
            SceneId.PROLOGUE_TRAIL_CROSSROADS -> "ENCRUZILHADA"
            SceneId.PROLOGUE_TOWER_BASE -> "BASE TORRE 11"
            SceneId.PROLOGUE_SHED -> "GALPÃO"
            SceneId.PROLOGUE_TOWER_STAIRS -> "ESCADAS TORRE 11"
            SceneId.TOWER_CABIN -> "TORRE 11"
            SceneId.GOLD_CREEK_TRAIL -> "GOLD CREEK TRAIL"
            SceneId.CAMPSITE_NIGHT -> "ACAMPAMENTO"
        }
    }
}
