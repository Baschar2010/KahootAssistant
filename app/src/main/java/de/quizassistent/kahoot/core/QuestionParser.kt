package de.quizassistent.kahoot.core

/**
 * Wandelt rohe OCR-/Accessibility-Zeilen in eine strukturierte Frage um. Reine JVM-Logik.
 *
 * Die Anzeige behält Umlaute und Sonderzeichen; für Erkennung, Vergleich und Fingerprints
 * wird eine normalisierte ASCII-Form verwendet. Antwortoptionen behalten ihre Bildschirmposition,
 * damit ein Tap auch dann möglich ist, wenn der Text aus einem Bild stammt.
 */
object QuestionParser {

    private val NOISE_EXACT = setOf(
        "kahoot!", "kahoot", "start", "play", "next", "continue", "join", "pin", "quiz",
        "antworten", "question", "antwort", "time", "timer", "punkte", "points", "score",
        "warten auf andere spieler", "getting answers", "answer", "correct", "incorrect",
        "richtig", "falsch", "nächste frage", "next question", "leaderboard", "auswertung",
        "rangliste", "punktestand", "zeit abgelaufen", "time is up", "times up",
        "correct answer", "richtige antwort", "bereit", "ready", "spiel beginnt"
    )

    private val NOISE_PREFIXES = listOf(
        "runde ", "round ", "zeit ", "zeit:", "time left",
        "time ", "spieler ", "player ", "pin:", "pin ", "code:", "join at",
        "spiel-pin", "game pin", "nickname", "spitzname"
    )

    private val NOISE_REGEXES = listOf(
        Regex("^\\d{1,2}:\\d{2}$"),
        Regex("^\\d{1,3}\\s*(s|sek|sec|ms)$"),
        Regex("^(frage|question|runde|round)\\s+\\d+\\s*(von|of|/|:)?\\s*\\d*$")
    )

    // (Begriff, Gewicht): allgemeine Einleitungen zählen wenig, fachspecifische Begriffe viel.
    private val SUBJECT_KEYWORDS = mapOf(
        Subject.MATH to listOf(
            "was ist" to 1, "wie viel" to 1, "wieviel" to 1, "berechne" to 3, "berechnen" to 3,
            "rechnen" to 3, "ergebnis" to 3, "summe" to 2, "produkt" to 2, "gleichung" to 3,
            "wurzel" to 3, "quadrat" to 2, "bruch" to 2, "prozent" to 2, "calculate" to 3, "solve" to 3
        ),
        Subject.BIOLOGY to listOf(
            "biologie" to 4, "zelle" to 3, "dna" to 3, "protein" to 2, "chromosom" to 3,
            "photosynthese" to 4, "mitochondrien" to 4, "bakterien" to 3, "cell" to 2, "biology" to 4
        ),
        Subject.CHEMISTRY to listOf(
            "chemie" to 4, "molekül" to 3, "atom" to 3, "element" to 2, "reaktion" to 2,
            "säure" to 3, "verbindung" to 2, "h2o" to 3, "co2" to 3, "chemistry" to 4
        ),
        Subject.PHYSICS to listOf(
            "physik" to 4, "kraft" to 3, "energie" to 2, "geschwindigkeit" to 3,
            "beschleunigung" to 3, "spannung" to 2, "strom" to 2, "physics" to 4
        ),
        Subject.HISTORY to listOf(
            "geschichte" to 4, "krieg" to 3, "erste weltkrieg" to 4, "zweite weltkrieg" to 4,
            "jahrhundert" to 3, "revolution" to 3, "kaiser" to 3, "entdeckte" to 2,
            "amerika" to 2, "begann" to 2, "history" to 4
        ),
        Subject.GEOGRAPHY to listOf(
            "geografie" to 4, "geographie" to 4, "hauptstadt" to 4, "hauptstädte" to 4, "kontinent" to 3,
            "fluss" to 2, "gebirge" to 3, "staat" to 2, "capital" to 4, "country" to 3
        ),
        Subject.ENGLISH to listOf(
            "englisch" to 4, "english" to 4, "verb" to 3, "noun" to 3, "grammar" to 3,
            "past tense" to 4, "plural" to 2
        ),
        Subject.COMPUTER_SCIENCE to listOf(
            "informatik" to 4, "algorithmus" to 4, "binär" to 3, "computer" to 3,
            "programm" to 3, "datenbank" to 4, "netzwerk" to 3, "byte" to 3, "cpu" to 3
        ),
        Subject.MUSIC to listOf(
            "musik" to 4, "note" to 3, "tonleiter" to 4, "melodie" to 3, "takt" to 3,
            "instrument" to 3, "komponist" to 3, "akkord" to 3
        ),
        Subject.ART to listOf(
            "kunst" to 4, "gemälde" to 4, "farbe" to 2, "perspektive" to 4,
            "skulptur" to 4, "maler" to 3, "bildhauer" to 3, "epoche" to 2
        ),
        Subject.SPORTS to listOf(
            "sport" to 4, "fußball" to 4, "olympiade" to 4, "olympisch" to 3,
            "schwimmen" to 3, "mannschaft" to 2, "rekord" to 3, "lauf" to 2
        ),
        Subject.GERMAN to listOf(
            "deutsch" to 4, "german" to 4, "grammatik" to 3, "satzglied" to 3,
            "substantiv" to 3, "rechtschreibung" to 4, "präteritum" to 4
        ),
        Subject.FRENCH to listOf(
            "französisch" to 4, "francais" to 4, "french" to 4, "vokabel" to 2,
            "passé composé" to 4, "subjonctif" to 4, "article" to 2
        ),
        Subject.CIVICS to listOf(
            "gemeinschaftskunde" to 4, "demokratie" to 4, "grundgesetz" to 4,
            "bundestag" to 3, "wahl" to 2, "verfassung" to 3, "politik" to 2
        ),
        Subject.ECONOMICS to listOf(
            "wirtschaft" to 4, "wirtschaftskreislauf" to 4, "geld" to 2,
            "unternehmen" to 3, "preis" to 2, "arbeitsmarkt" to 3, "verbraucher" to 3
        ),
        Subject.TECHNOLOGY to listOf(
            "technik" to 4, "schaltung" to 4, "widerstand" to 3, "kondensator" to 4,
            "led" to 3, "elektronik" to 4, "transistor" to 4, "spannung" to 1
        ),
        Subject.RELIGION_ETHICS to listOf(
            "religion" to 4, "ethik" to 4, "glaube" to 3, "werte" to 2,
            "christentum" to 3, "islam" to 3, "judentum" to 3, "gewissen" to 3
        )
    )

    private data class CleanLine(
        val text: String,
        val bounds: Bounds?,
        val source: CaptureSource,
        val marker: Char? = null
    )

    /** Erkennt Kahoot-typische Oberflächentexte, die keine Frage sind. */
    private fun isNoise(line: String): Boolean {
        val display = TextNormalizer.display(line)
        val a = TextNormalizer.ascii(display)
        if (a.isEmpty() || a.length < 2) return true
        if (a in NOISE_EXACT) return true
        if (NOISE_PREFIXES.any { a.startsWith(it) }) return true
        // Timer wie "0:09" verlieren in der ASCII-Form ihren Doppelpunkt; deshalb auch
        // die Originalzeile prüfen, damit ein reines Timer-Update keine neue Frage auslöst.
        return NOISE_REGEXES.any { it.matches(display) || it.matches(a) }
    }

    private fun clean(lines: List<RawTextLine>): List<CleanLine> =
        lines.asSequence()
            .map { RawTextLine(TextNormalizer.display(it.text), it.bounds, it.source) }
            .filter { !isNoise(it.text) }
            .distinctBy { TextNormalizer.ascii(it.text) }
            .map { CleanLine(it.text, it.bounds, it.source) }
            .toList()

    /** Öffentlich für Change-Detection: dieselbe Bereinigung wie die Fragen-Erkennung. */
    fun cleanLines(rawLines: List<String>): List<String> =
        clean(rawLines.map { RawTextLine(it) }).map { it.text }

    private fun markerMatch(line: String): MatchResult? {
        val t = TextNormalizer.display(line)
        return Regex("^\\s*[\\p{P}\\p{S}\\s]*[\\[\\(]?([A-Da-d1-4])[\\]\\)]?\\s*[\\.\\:\\)]\\s*").find(t)
            ?: Regex("^\\s*[\\p{P}\\p{S}\\s]*([A-Da-d])\\s+[-–—]\\s*").find(t)
    }

    /**
     * Kahoot zeigt Antwortkacheln ohne A/B/C/D-Marker, dafür aber als gleich große
     * Rechtecke (meist 2x2). Findet eine solche Gruppe anhand der Bildschirmpositionen.
     * Liefert (Fragenzeilen, sortierte Antwortzeilen) oder null, wenn kein eindeutiges
     * Kachel-Muster vorliegt.
     */
    private fun detectOptionsByBounds(cleaned: List<CleanLine>): Pair<List<CleanLine>, List<CleanLine>>? {
        val candidates = cleaned.filter {
            val b = it.bounds ?: return@filter false
            b.width >= 80 && b.height >= 35 && it.text.length <= 90
        }
        if (candidates.size < 2) return null

        var bestGroup = emptyList<CleanLine>()
        var bestScore = 0
        for (anchor in candidates) {
            val ab = anchor.bounds!!
            val group = candidates.filter {
                val b = it.bounds!!
                val w = b.width.toFloat() / ab.width.coerceAtLeast(1)
                val h = b.height.toFloat() / ab.height.coerceAtLeast(1)
                w in 0.75f..1.33f && h in 0.70f..1.43f
            }
            if (group.size !in 2..4) continue
            val averageY = group.sumOf { it.bounds!!.centerY } / group.size
            // Größere Gruppen gewinnen; bei Gleichstand die weiter unten liegende
            // (Antwortkacheln stehen unter der Frage).
            val score = group.size * 1000 + averageY / 100
            if (score > bestScore) {
                bestScore = score
                bestGroup = group
            }
        }
        if (bestGroup.size < 2) return null

        val groupSet = bestGroup.toSet()
        val questionLines = cleaned.filter { it !in groupSet }
        if (questionLines.isEmpty()) return null
        val questionText = questionLines.joinToString(" ") { it.text }.trim()
        if (questionText.length < 3) return null

        val optionTop = bestGroup.minOf { it.bounds!!.top }
        // Keine weiteren Textzeilen dürfen innerhalb des Kachelstreifens liegen.
        val intruders = questionLines.filter {
            val b = it.bounds
            b != null && b.bottom > optionTop + 30 && b.top < bestGroup.maxOf { it.bounds!!.bottom } - 30
        }
        if (intruders.isNotEmpty()) return null

        val ordered = bestGroup.sortedWith(
            compareBy<CleanLine> { it.bounds!!.top / 50 }.thenBy { it.bounds!!.left }
        )
        return questionLines to ordered
    }

    fun detectSubject(text: String): Subject {
        val a = TextNormalizer.ascii(text)
        var best: Subject = Subject.UNKNOWN
        var bestScore = 0
        for ((subject, words) in SUBJECT_KEYWORDS) {
            val score = words.sumOf { (word, weight) ->
                val key = TextNormalizer.ascii(word)
                // Deutsche Flexionsendungen zählen mit: "Chromosom" erkennt "Chromosomen",
                // "Zelle" erkennt "Zellen". Der Wortanfang bleibt fest, um Fehltreffer wie
                // "Stadt" in "Hauptstadt" zu vermeiden.
                val pattern = Regex("\\b${Regex.escape(key)}(?:en|er|n|e|s)?\\b")
                if (key.isNotEmpty() && pattern.containsMatchIn(a)) weight else 0
            }
            if (score > bestScore) {
                bestScore = score
                best = subject
            }
        }
        return if (bestScore == 0) Subject.GENERAL else best
    }

    /** Kompatible Variante für reine Textlisten. */
    fun parse(rawLines: List<String>, source: CaptureSource = CaptureSource.UNKNOWN): RecognizedQuestion? =
        parseWithLines(rawLines.map { RawTextLine(it, source = source) }, source)

    /** Haupteinstieg: verarbeitet Text plus optionale Bildschirmpositionen. */
    fun parseWithLines(lines: List<RawTextLine>, source: CaptureSource = CaptureSource.UNKNOWN): RecognizedQuestion? {
        val cleaned = clean(lines)
        if (cleaned.isEmpty()) return null

        val firstOption = cleaned.indexOfFirst { TextNormalizer.markerOf(it.text) != null }
        val questionLines: List<CleanLine>
        val optionLines = mutableListOf<CleanLine>()

        if (firstOption >= 0) {
            questionLines = cleaned.take(firstOption)
            var current: CleanLine? = null
            for (line in cleaned.drop(firstOption)) {
                val marker = TextNormalizer.markerOf(line.text)
                if (marker != null) {
                    current?.let { optionLines.add(it) }
                    current = line.copy(
                        text = TextNormalizer.stripMarker(line.text),
                        marker = marker
                    )
                } else if (current != null) {
                    // OCR teilt lange Antworten gelegentlich in mehrere Zeilen.
                    current = current.copy(text = "${current.text} ${line.text}".trim())
                }
            }
            current?.let { optionLines.add(it) }
        } else {
            val byBounds = detectOptionsByBounds(cleaned)
            if (byBounds != null) {
                questionLines = byBounds.first
                optionLines.addAll(byBounds.second)
            } else {
                val candidate = cleaned.takeLast(4)
                val looksLikeOptions = candidate.size >= 3 && candidate.all { it.text.length <= 90 }
                if (looksLikeOptions && cleaned.size >= 5) {
                    questionLines = cleaned.dropLast(4)
                    optionLines.addAll(candidate)
                } else {
                    questionLines = cleaned
                }
            }
        }

        val questionText = questionLines.joinToString(" ") { it.text }
            .replace(Regex("\\s+"), " ")
            .trim()
            .trimEnd('.', ' ')
        if (questionText.length < 3) return null

        val usedOrders = mutableSetOf<Int>()
        val options = optionLines.mapIndexed { idx, line ->
            val marker = line.marker
            val desired = marker?.let { if (it in 'A'..'D') it - 'A' else it - '1' } ?: idx
            val order = if (desired in usedOrders) idx else desired
            usedOrders.add(order)
            AnswerOption(
                index = order,
                text = line.text.trimEnd('.'),
                bounds = line.bounds
            )
        }.sortedBy { it.index }

        return RecognizedQuestion(
            text = questionText,
            options = options,
            subject = detectSubject(questionText + " " + options.joinToString(" ") { it.text }),
            source = optionLines.firstOrNull()?.source ?: questionLines.firstOrNull()?.source ?: source,
            rawLines = cleaned.map { it.text },
            fingerprint = TextNormalizer.ascii(questionText),
            identityKey = identityKey(questionText, options)
        )
    }

    /** Stabile Identität einer konkreten Frage inklusive ihrer Antwortoptionen. */
    fun identityKey(question: String, options: List<AnswerOption>): String {
        val q = TextNormalizer.ascii(question)
        val opts = options.sortedBy { it.index }
            .joinToString("|") { TextNormalizer.ascii(it.text) }
        return "$q#$opts"
    }
}
