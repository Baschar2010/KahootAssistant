package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.Subject

/** Erhält und erweitert die bisherigen Fakten aus Geografie, Geschichte, Physik, Englisch und Allgemeinwissen. */
object GeneralFacts {
    fun populate(c: FactCollector) {
        data class G(val subject: Subject, val category: String, val q: String, val a: String, val e: String, val k: List<String>)
        val facts = listOf(
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Frankreich?", "Paris", "Paris ist die Hauptstadt und größte Stadt Frankreichs.", listOf("hauptstadt", "frankreich", "paris")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Deutschland?", "Berlin", "Berlin ist die Hauptstadt der Bundesrepublik Deutschland.", listOf("hauptstadt", "deutschland", "berlin")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Italien?", "Rom", "Rom ist die Hauptstadt Italiens und war Zentrum des Römischen Reiches.", listOf("hauptstadt", "italien", "rom")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Spanien?", "Madrid", "Madrid liegt im Zentrum der Iberischen Halbinsel.", listOf("hauptstadt", "spanien", "madrid")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Großbritannien?", "London", "London ist die Hauptstadt des Vereinigten Königreichs.", listOf("hauptstadt", "großbritannien", "england", "london")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt der USA?", "Washington", "Washington, D.C. ist der Regierungssitz der Vereinigten Staaten.", listOf("hauptstadt", "usa", "vereinigte staaten", "washington")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Japan?", "Tokio", "Tokio ist die Hauptstadt Japans und eine der größten Städte der Welt.", listOf("hauptstadt", "japan", "tokio")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Österreich?", "Wien", "Wien ist die Bundeshauptstadt Österreichs.", listOf("hauptstadt", "österreich", "wien")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt der Schweiz?", "Bern", "Bern ist der Regierungssitz der Schweizer Eidgenossenschaft.", listOf("hauptstadt", "schweiz", "bern")),
            G(Subject.GEOGRAPHY, "Hauptstädte", "Was ist die Hauptstadt von Australien?", "Canberra", "Canberra wurde als geplante Hauptstadt Australiens angelegt.", listOf("hauptstadt", "australien", "canberra")),
            G(Subject.GEOGRAPHY, "Kontinente", "Was ist der größte Kontinent der Erde?", "Asien", "Asien umfasst etwa ein Drittel der Landfläche der Erde.", listOf("größter", "kontinent", "asien")),
            G(Subject.GEOGRAPHY, "Kontinente", "Was ist der kleinste Kontinent?", "Australien", "Australien ist der kleinste Kontinent und zugleich ein eigenes Land.", listOf("kleinster", "kontinent", "australien")),
            G(Subject.GEOGRAPHY, "Gewässer", "Was ist der längste Fluss Deutschlands?", "Rhein", "Der Rhein ist mit etwa 1230 Kilometern der längste Fluss Deutschlands.", listOf("längster", "fluss", "deutschland", "rhein")),
            G(Subject.PHYSICS, "Einheiten", "Was ist die SI-Einheit der Kraft?", "Newton", "Ein Newton ist die Kraft, die einer Masse von einem Kilogramm eine Beschleunigung von einem Meter pro Quadratsekunde erteilt.", listOf("einheit", "kraft", "newton")),
            G(Subject.PHYSICS, "Einheiten", "Was ist die SI-Einheit der Energie?", "Joule", "Ein Joule entspricht einem Newtonmeter und der Arbeit bei einem Newton über einen Meter.", listOf("einheit", "energie", "arbeit", "joule")),
            G(Subject.PHYSICS, "Einheiten", "Was ist die SI-Einheit der Leistung?", "Watt", "Ein Watt ist eine Joule pro Sekunde.", listOf("einheit", "leistung", "watt")),
            G(Subject.PHYSICS, "Einheiten", "Was ist die SI-Einheit der elektrischen Spannung?", "Volt", "Ein Volt ist das Potentialgefälle, bei dem ein Joule pro Coulomb Arbeit verrichtet wird.", listOf("einheit", "spannung", "volt")),
            G(Subject.PHYSICS, "Einheiten", "Was ist die SI-Einheit der Stromstärke?", "Ampere", "Das Ampere ist die Basiseinheit der elektrischen Stromstärke im SI-System.", listOf("einheit", "stromstärke", "strom", "ampere")),
            G(Subject.PHYSICS, "Mechanik", "Wie groß ist die Fallbeschleunigung auf der Erde?", "9,81 m/s²", "Die normale Fallbeschleunigung g beträgt etwa 9,81 Meter pro Quadratsekunde.", listOf("erdanziehung", "schwerkraft", "beschleunigung", "erde")),
            G(Subject.PHYSICS, "Optik", "Wie groß ist die Lichtgeschwindigkeit im Vakuum?", "300.000 km/s", "Die Lichtgeschwindigkeit im Vakuum beträgt etwa 299.792 Kilometer pro Sekunde.", listOf("lichtgeschwindigkeit", "vakuum", "licht")),
            G(Subject.HISTORY, "Kriege", "In welchem Jahr begann der Erste Weltkrieg?", "1914", "Der Erste Weltkrieg begann 1914 nach dem Attentat von Sarajevo.", listOf("erste weltkrieg", "begann", "beginn", "1914")),
            G(Subject.HISTORY, "Kriege", "In welchem Jahr endete der Erste Weltkrieg?", "1918", "Der Erste Weltkrieg endete 1918 mit dem Waffenstillstand von Compiègne.", listOf("erste weltkrieg", "endete", "ende", "1918")),
            G(Subject.HISTORY, "Kriege", "In welchem Jahr begann der Zweite Weltkrieg?", "1939", "Der Zweite Weltkrieg begann 1939 mit dem deutschen Überfall auf Polen.", listOf("zweite weltkrieg", "begann", "beginn", "1939")),
            G(Subject.HISTORY, "Deutsche Geschichte", "In welchem Jahr fiel die Berliner Mauer?", "1989", "Die Berliner Mauer fiel am 9. November 1989.", listOf("berliner mauer", "fall", "1989")),
            G(Subject.HISTORY, "Deutsche Geschichte", "In welchem Jahr erfolgte die deutsche Wiedervereinigung?", "1990", "Die Bundesrepublik Deutschland und die DDR wurden am 3. Oktober 1990 vereint.", listOf("wiedervereinigung", "deutschland", "1990")),
            G(Subject.HISTORY, "Revolutionen", "In welchem Jahr begann die Französische Revolution?", "1789", "Die Französische Revolution begann 1789 mit dem Sturm auf die Bastille.", listOf("französische revolution", "beginn", "1789")),
            G(Subject.ENGLISH, "Unregelmäßige Verben", "Was ist die Vergangenheitsform von „go“?", "went", "Das unregelmäßige Verb go hat das Präteritum went und das Perfekt have gone.", listOf("past tense", "vergangenheit", "go", "went")),
            G(Subject.ENGLISH, "Unregelmäßige Verben", "Was ist die Vergangenheitsform von „eat“?", "ate", "Das unregelmäßige Verb eat hat das Präteritum ate und das Perfekt have eaten.", listOf("past tense", "vergangenheit", "eat", "ate")),
            G(Subject.ENGLISH, "Plural", "Wie lautet der Plural von „child“?", "children", "Das englische Wort child bildet den unregelmäßigen Plural children.", listOf("plural", "child", "children")),
            G(Subject.ENGLISH, "Plural", "Wie lautet der Plural von „mouse“?", "mice", "Das englische Wort mouse bildet den unregelmäßigen Plural mice.", listOf("plural", "mouse", "mice")),
            G(Subject.ENGLISH, "Grammatik", "Wie lautet die Vergleichsform von „good“?", "better", "Good ist unregelmäßig und steigert sich zu better und best.", listOf("comparative", "good", "better", "steigerung")),
            G(Subject.GERMAN, "Plural", "Wie lautet der Plural von „Kind“?", "Kinder", "Das deutsche Wort Kind bildet den Plural Kinder.", listOf("plural", "kind", "kinder")),
            G(Subject.GENERAL, "Natur", "Wie viele Farben hat der Regenbogen?", "7", "Der Regenbogen zeigt traditionell sieben Farben: Rot, Orange, Gelb, Grün, Blau, Indigo und Violett.", listOf("farben", "regenbogen", "sieben")),
            G(Subject.GENERAL, "Astronomie", "Wie viele Planeten gehören zum Sonnensystem?", "8", "Seit der Neudefinition 2006 werden acht Planeten zum Sonnensystem gezählt.", listOf("planeten", "sonnensystem", "acht")),
            G(Subject.GENERAL, "Zeit", "Wie viele Tage hat eine Woche?", "7", "Eine Woche besteht aus sieben Tagen.", listOf("tage", "woche", "sieben")),
            G(Subject.GENERAL, "Zeit", "Wie viele Monate hat ein Jahr?", "12", "Ein Jahr besteht aus zwölf Monaten.", listOf("monate", "jahr", "zwölf")),
            G(Subject.MATH, "Grundlagen", "Wie viele Ecken hat ein Dreieck?", "3", "Ein Dreieck ist ein Polygon mit drei Ecken und drei Seiten.", listOf("dreieck", "ecken", "seiten", "geometrie")),
            G(Subject.MATH, "Grundlagen", "Wie groß ist die Winkelsumme im Dreieck?", "180°", "Die Innenwinkel eines Dreiecks ergeben zusammen 180 Grad.", listOf("winkelsumme", "dreieck", "grad", "geometrie"))
        )
        for (f in facts) c.add(f.subject, f.category, f.q, f.a, f.e, f.k)
    }
}
