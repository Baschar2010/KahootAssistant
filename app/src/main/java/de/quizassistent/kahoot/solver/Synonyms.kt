package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.TextNormalizer

/**
 * Kleines, vollständig offline gespeichertes Synonymwörterbuch.
 * Es wird ausschließlich für den Antwortvergleich und die Erweiterung von Suchbegriffen genutzt.
 */
object Synonyms {

    private val GROUPS: List<Set<String>> = listOf(
        setOf("auto", "kraftwagen", "pk w", "pkw"),
        setOf("arzt", "mediziner", "doktor"),
        setOf("hauptstadt", "residenzstadt", "landeshauptstadt"),
        setOf("fluss", "strom", "gewasser"),
        setOf("meer", "ozean", "see"),
        setOf("gebirge", "bergkette", "massiv"),
        setOf("haus", "gebaude", "bauwerk"),
        setOf("buch", "werk", "schrift"),
        setOf("schriftsteller", "autor", "dichter"),
        setOf("dichter", "poet", "schriftsteller"),
        setOf("maler", "kunstler", "malerin"),
        setOf("komponist", "tonsetzer", "musiker"),
        setOf("sanger", "sangerin", "vokalinterpret"),
        setOf("lehrer", "pädagoge", "lehrkraft"),
        setOf("schuler", "student", "lernender"),
        setOf("forscher", "wissenschaftler", "gelehrter"),
        setOf("erfinder", "konstrukteur", "tüftler"),
        setOf("krieg", "bewaffneter konflikt", "kampf"),
        setOf("revolution", "umsturz", "aufstand"),
        setOf("beginn", "anfang", "start"),
        setOf("ende", "schluss", "abschluss"),
        setOf("sieger", "gewinner", "triumphator"),
        setOf("niederlage", "verlust", "sieg der gegenseite"),
        setOf("ursache", "grund", "ausloser"),
        setOf("wirkung", "folge", "ergebnis"),
        setOf("ergebnis", "resultat", "ausgang"),
        setOf("menge", "anzahl", "summe"),
        setOf("summe", "gesamt", "total"),
        setOf("geschwindigkeit", "tempo", "schnelligkeit"),
        setOf("kraft", "kraftwirkung", "force"),
        setOf("energie", "arbeit", "vermogen"),
        setOf("leistung", "power", "arbeitsrate"),
        setOf("spannung", "voltzahl", "potentialdifferenz"),
        setOf("stromstarke", "strom", "amperezahl"),
        setOf("warmme", "warme", "temperaturerhohung"),
        setOf("kalte", "kuhle", "niedrige temperatur"),
        setOf("licht", "strahlung", "schein"),
        setOf("schall", "ton", "gerausch"),
        setOf("atom", "teilchen", "atomteilchen"),
        setOf("molekul", "molekül", "verbindungsteilchen"),
        setOf("verbindung", "chemische verbindung", "stoff"),
        setOf("element", "chemisches element", "grundstoff"),
        setOf("saure", "säure", "acid"),
        setOf("base", "alkali", "lauge"),
        setOf("salz", "salzverbindung", "ionische verbindung"),
        setOf("ion", "geladenes teilchen", "ladungstrager"),
        setOf("elektron", "negatives teilchen", "electron"),
        setOf("proton", "positiv geladenes teilchen", "proton"),
        setOf("neutron", "neutrales teilchen", "neutron"),
        setOf("kern", "atomkern", "nukleus"),
        setOf("schale", "elektronenschale", "energieniveau"),
        setOf("bindung", "chemische bindung", "verbinding"),
        setOf("reaktion", "chemische reaktion", "umsatz"),
        setOf("katalysator", "beschleuniger", "reaktionsbeschleuniger"),
        setOf("losung", "lösung", "solution"),
        setOf("losungsmittel", "lösungsmittel", "solvens"),
        setOf("zelle", "zellte", "baustein des lebens"),
        setOf("organelle", "zellorganelle", "zellbestandteil"),
        setOf("kern der zelle", "zellkern", "nukleus der zelle"),
        setOf("membrane", "zellmembran", "plasmamembran"),
        setOf("blut", "blutflüssigkeit", "blutgewebe"),
        setOf("herz", "herzorgan", "pumpe des korpers"),
        setOf("lunge", "atmungsorgan", "atemsorgan"),
        setOf("niere", "ausscheidungsorgan", "filterorgan"),
        setOf("leber", "stoffwechselorgan", "entgiftungsorgan"),
        setOf("magen", "verdauungsorgan", "magensack"),
        setOf("darm", "verdauungstrakt", "gedarme"),
        setOf("haut", "hautorgan", "integument"),
        setOf("muskel", "muskelgewebe", "skelettmuskel"),
        setOf("knochen", "skelettteil", "bein"),
        setOf("gehirn", "hirn", "zentralnervensystem"),
        setOf("nerv", "nervenzelle", "neuron"),
        setOf("DNA", "desoxyribonukleinsaure", "erbsubstanz"),
        setOf("gen", "erbanlage", "genabschnitt"),
        setOf("chromosom", "erbtrager", "chromosomenstrang"),
        setOf("protein", "eiweiss", "eiweiß"),
        setOf("kohlenhydrat", "zucker", "saccharid"),
        setOf("fett", "lipid", "triglycerid"),
        setOf("vitamin", "vitaminstoff", "nahrstoff"),
        setOf("enzyme", "enzym", "biokatalysator"),
        setOf("hormon", "botenstoff", "hormoneller botenstoff"),
        setOf("insulin", "blutzuckersenkendes hormon", "bahnhormon"),
        setOf("adrenalin", "stresshormon", "epinephrin"),
        setOf("photosynthese", "fotosynthese", "lichtnutzung"),
        setOf("zellatmung", "atmungskette", "oxidative phosphorylation"),
        setOf("atmung", "einatmung", "respiration"),
        setOf("verdauung", "verdauungsprozess", "nahrungsaufschluss"),
        setOf("ausscheidung", "exkretion", "entfernung von stoffen"),
        setOf("fortpflanzung", "reproduktion", "vermehrung"),
        setOf("evolution", "entwicklung", "stammesgeschichte"),
        setOf("art", "species", "tierart"),
        setOf("okosystem", "ökosystem", "biozönose"),
        setOf("lebensraum", "habitat", "biotop"),
        setOf("nahrungskette", "nahrungsnetz", "trophische kette"),
        setOf("symbiose", "mutualismus", "zusammenleben"),
        setOf("parasit", "schmarotzer", "parasitismus"),
        setOf("pflanze", "gewachs", "flora"),
        setOf("tier", "fauna", "tierisches wesen"),
        setOf("insekt", "kerbtier", "sechsbeiner"),
        setOf("säugetier", "saeugetier", "mammalia"),
        setOf("vogel", "ave", "vogel tier"),
        setOf("fisch", "pisces", "wasserbewohner"),
        setOf("substantiv", "nomen", "hauptwort"),
        setOf("verb", "verbum", "zeitwort"),
        setOf("adjektiv", "eigenschaftswort", "beschreibungswort"),
        setOf("adverb", "umstandswort", "beschreibungswort der art"),
        setOf("pronomen", "fürwort", "fuerwort"),
        setOf("präposition", "praposition", "verhältniswort"),
        setOf("konjunktion", "bindewort", "konnektor"),
        setOf("artikel", "geschlechtswort", "bestimmungs Wort"),
        setOf("satzglied", "satzteil", "satzbestandteil"),
        setOf("subjekt", "satzsubjekt", "handelnde person"),
        setOf("objekt", "satzobjekt", "ergänzung"),
        setOf("prädikat", "aussagekern", "verbteil"),
        setOf("aktiv", "aktivsatz", "tätigkeitsform"),
        setOf("passiv", "passivsatz", "leidensform"),
        setOf("prateritum", "präteritum", "einfache vergangenheit"),
        setOf("perfekt", "vollendete gegenwart", "zusammengesetzte vergangenheit"),
        setOf("plusquamperfekt", "vorvergangenheit", "vollendete vergangenheit"),
        setOf("futur", "zukunft", "futurum"),
        setOf("konjunktiv", "möglichkeitsform", "wunschform"),
        setOf("imperativ", "befehlsform", "aufforderungsform"),
        setOf("rechtschreibung", "orthografie", "orthographie"),
        setOf("grammatik", "sprachlehre", "sprachregeln"),
        setOf("zeichensetzung", "interpunktion", "punktuation"),
        setOf("synonym", "sinnverwandtes wort", "bedeutungsgleiches wort"),
        setOf("antonym", "gegensinniges wort", "gegensatzbegriff"),
        setOf("fremdwort", "lehnwort", "entlehntes wort"),
        setOf("literatur", "schrifttum", "dichtung"),
        setOf("gedicht", "poesie", "lyrisches werk"),
        setOf("roman", "prosawerk", "langer erzähltext"),
        setOf("drama", "schauspiel", "bühnenwerk"),
        setOf("satz", "aussage", "gesamtsatz"),
        setOf("nebensatz", "untergeordneter satz", "abhängiger satz"),
        setOf("hauptsatz", "übergeordneter satz", "selbstständiger satz")
    )

    private val lookup: Map<String, Set<String>> by lazy {
        val map = HashMap<String, Set<String>>()
        for (group in GROUPS) {
            for (word in group) {
                val key = key(word)
                if (key.isNotEmpty()) map[key] = group.map { key(it) }.toSet()
            }
        }
        map
    }

    private fun key(value: String): String = TextNormalizer.ascii(value).trim()

    /** Alle zu einem Begriff gehörigen äquivalenten Begriffe (inkl. des Begriffs selbst). */
    fun variants(value: String): Set<String> = lookup[key(value)] ?: setOf(key(value))

    /** Zwei Begriffe gelten als synonym, wenn sie in derselben Gruppe liegen. */
    fun equivalent(a: String, b: String): Boolean {
        val ka = key(a)
        val kb = key(b)
        if (ka.isEmpty() || kb.isEmpty()) return false
        if (ka == kb) return true
        return variants(ka).contains(kb)
    }

    /** Fügt einem Keyword-Set alle bekannten Synonyme hinzu. */
    fun expand(keywords: Iterable<String>): Set<String> {
        val out = HashSet<String>()
        for (word in keywords) {
            val k = key(word)
            if (k.isEmpty()) continue
            out.add(k)
            out.addAll(variants(k))
        }
        return out
    }
}
