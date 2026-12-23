package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.Subject

/**
 * Offline-Wissen für Deutsch. Basistabellen werden mit festen, fachlich geprüften
 * Daten gefüttert und deterministisch zu einzelnen Fakten expandiert.
 */
object GermanFacts {

    // Infinitiv;Präteritum;Perfekt
    private val VERBS = """
        gehen;ging;ist gegangen
        sehen;sah;hat gesehen
        essen;aß;hat gegessen
        trinken;trank;hat getrunken
        schlafen;schlief;hat geschlafen
        laufen;lief;ist gelaufen
        fahren;fuhr;ist gefahren
        reiten;ritt;ist geritten
        fliegen;flog;ist geflogen
        schwimmen;schwamm;ist geschwommen
        fallen;fiel;ist gefallen
        steigen;stieg;ist gestiegen
        stehen;stand;hat gestanden
        sitzen;saß;hat gesessen
        liegen;lag;hat gelegen
        halten;hielt;hat gehalten
        bringen;brachte;hat gebracht
        denken;dachte;hat gedacht
        wissen;wusste;hat gewusst
        kennen;kannte;hat gekannt
        nennen;nannte;hat genannt
        rennen;rannte;ist gerannt
        brennen;brannte;hat gebrannt
        senden;sandte;hat gesandt
        wenden;wandte;hat gewandt
        geben;gab;hat gegeben
        nehmen;nahm;hat genommen
        schreiben;schrieb;hat geschrieben
        lesen;las;hat gelesen
        sprechen;sprach;hat gesprochen
        helfen;half;hat geholfen
        werfen;warf;hat geworfen
        fangen;fing;hat gefangen
        finden;fand;hat gefunden
        binden;band;hat gebunden
        winden;wand;hat gewunden
        singen;sang;hat gesungen
        sinken;sank;ist gesunken
        stinken;stank;hat gestunken
        rufen;rief;hat gerufen
        schlagen;schlug;hat geschlagen
        schneiden;schnitt;hat geschnitten
        schreien;schrie;hat geschrien
        schweigen;schwieg;hat geschwiegen
        stehlen;stahl;hat gestohlen
        tragen;trug;hat getragen
        waschen;wusch;hat gewaschen
        ziehen;zog;hat gezogen
        fließen;floss;ist geflossen
        gießen;goss;hat gegossen
        schießen;schoss;hat geschossen
        schließen;schloss;hat geschlossen
        entscheiden;entschied;hat entschieden
        erziehen;erzog;hat erzogen
        verlieren;verlor;hat verloren
        gewinnen;gewann;hat gewonnen
        beginnen;begann;hat begonnen
        werden;wurde;ist geworden
        sein;war;ist gewesen
        haben;hatte;hat gehabt
        tun;tat;hat getan
        kommen;kam;ist gekommen
        bleiben;blieb;ist geblieben
        mögen;mochte;hat gemocht
        müssen;musste;hat gemusst
        können;konnte;hat gekonnt
        wollen;wollte;hat gewollt
        sollen;sollte;hat gesollt
        dürfen;durfte;hat gedurft
        backen;backte;hat gebacken
        melken;molk;hat gemolken
        quellen;quoll;ist gequollen
        glimmen;glomm;hat geglommen
    """.trimIndent()

    // Fremdwort; Bedeutung
    private val LOANWORDS = """
        Abonnement;regelmäßiger Bezug von Waren oder Dienstleistungen gegen Zahlung
        Adresse;genaue Anschrift eines Wohn- oder Geschäftssitzes
        Akademie;Einrichtung für wissenschaftliche oder künstlerische Arbeit
        Akzent;betonte Aussprache oder Nachdruck in der Rede
        Alarm;Warnsignal bei Gefahr
        Alternative;eine andere mögliche Wahl oder Lösung
        Analyse;Untersuchung eines Gegenstands nach seinen Bestandteilen
        Anarchie;Zustand ohne staatliche Ordnung oder Herrschaft
        Anonym;ohne Angabe des Namens
        Antagonist;Gegenspieler einer Handlung
        Archiv;Aufbewahrungsort für schriftliche Dokumente
        Argument;Grund oder Beleg für eine Behauptung
        Aristokratie;Herrschaft des Adels
        Armee;gesamtheit der Streitkräfte eines Staates
        Atmosphäre;Lufthülle eines Planeten oder eine bestimmte Stimmung
        Attentat;gezielter Mordanschlag auf eine Person
        Auktion;Versteigerung von Gegenständen an den meistbietenden Käufer
        Authentisch;echt und glaubwürdig
        Autonom;selbstständig und unabhängig
        Banal;alltäglich und ohne besondere Bedeutung
        Basis;Grundlage, auf der etwas aufbaut
        Biografie;Lebensbeschreibung einer Person
        Bürokratie;Verwaltung nach festen Regeln und Formularen
        Chaos;zustand völliger Unordnung
        Charakter;Gesamtheit der Wesensmerkmale einer Person oder Figur
        Chronik;fortlaufende Aufzeichnung von Ereignissen
        Dekoration;ausschmückende Gestaltung
        Demokratie;Staatsform, in der das Volk die Herrschaft ausübt
        Demonstration;kundgebung oder anschauliche Vorführung
        Depression;anhaltende Niedergeschlagenheit mit Antriebsmangel
        Detail;einzelnes Merkmal oder Teil eines Ganzen
        Dialekt;landschaftlich geprägte Form einer Sprache
        Diktatur;Herrschaft eines Einzelnen oder einer kleinen Gruppe
        Diskussion;Meinungsaustausch über ein Thema
        Distanz;räumlicher oder übertragener Abstand
        Diversität;Vielfalt unterschiedlicher Merkmale
        Dokument;Urkunde oder Beweisstück
        Dynamisch;beweglich, aktiv und veränderungsfreudig
        Effekt;durch eine Ursache bewirkte Folge
        Effizient;ergebnisreich bei geringem Aufwand
        Egoismus;ausschließliches Streben nach eigenem Nutzen
        Elegant;geschmackvoll, anmutig und schlicht zugleich
        Eskalation;verschärfung eines Konflikts
        Etappe;bestimmter Abschnitt einer Reise oder Entwicklung
        Ethik;Lehre vom sittlich richtigen Handeln
        Evolution;allmähliche Entwicklung von Arten über Generationen
        Exakt;genau und präzise
        Experiment;wissenschaftlicher Versuch zur Prüfung einer Annahme
        Explosion;plötzliche, heftige Ausbreitung von Energie
        Export;Ausfuhr von Waren in ein anderes Land
        Fakt;nachweislich vorhandene Tatsache
        Fantasie;fähigkeit, Vorstellungsbilder zu schaffen
        Fiktion;erdichtete, nicht wirkliche Darstellung
        Finale;entscheidender Schlussteil eines Wettbewerbs oder Werks
        Fokus;Brennpunkt der Aufmerksamkeit
        Fragment;unvollständiges Bruchstück
        Fundament;tragfähige Grundlage eines Bauwerks oder einer Argumentation
        Genie;überragende geistige Begabung
        Gigantisch;von außergewöhnlicher Größe
        Global;die ganze Welt betreffend
        Harmonie;Einklang oder Wohlklang mehrerer Teile
        Humor;fähigkeit, das Komische zu erkennen
        Ideal;Vorbild oder vollkommener Zustand
        Import;Einfuhr von Waren aus dem Ausland
        Individuum;einzelnes Lebewesen oder einzelne Person
        Industrie;gewerbliche Herstellung in großem Maßstab
        Infrastruktur;grundlegende Einrichtungen eines Gemeinwesens
        Innovation;Neuerung, die etwas verbessert
        Inspiration;plötzliche Eingebung oder Anregung
        Instinkt;angeborenes, nicht bewusst gelerntes Verhalten
        Integrität;Redlichkeit und innere Unversehrtheit
        Intensiv;besonders stark und nachhaltig
        Interpretation;deutung oder Auslegung eines Textes
        Interview;geführtes Gespräch zur Informationsgewinnung
        Introvertiert;auf das eigene Innenleben konzentrierte Veranlagung
        Investition;Anlage von Geld oder Arbeit mit künftigem Nutzen
        Isolation;absonderung von der Umgebung
        Karriere;beruflicher Werdegang
        Katalysator;Stoff, der eine Reaktion beschleunigt, ohne sich zu verbrauchen
        Kategorie;Oberbegriff für die Einordnung von Dingen
        Klima;durchschnittlicher Wetterzustand eines Gebiets über lange Zeit
        Kommunikation;gezielter Austausch von Informationen
        Kompromiss;Einigung, bei der beide Seiten Zugeständnisse machen
        Konflikt;Auseinandersetzung zwischen widersprüchlichen Interessen
        Kongress;größere Tagung zu einem bestimmten Thema
        Konsequenz;logische Folge oder entschlossenes Festhalten
        Kontrast;deutlicher Gegensatz
        Konzept;Grundidee und Plan eines Vorhabens
        Kooperation;geplante Zusammenarbeit
        Kreativität;fähigkeit, Neues und Originelles zu schaffen
        Krise;schwierige Lage mit Entscheidungsbedarf
        Kriterium;Maßstab zur Bewertung
        Kultur;gesamtheit der geistigen und gesellschaftlichen Errungenschaften
        Legende;volkstümliche Erzählung oder Erläuterung unter einem Bild
        Logik;Lehre vom folgerichtigen Denken
        Loyalität;Treue zu einer Person, Gruppe oder Sache
        Luxus;kostspieliger, nicht notwendiger Aufwand
        Manifest;förmliche öffentliche Erklärung
        Manipulation;gezielte Beeinflussung zum eigenen Vorteil
        Markt;Ort oder System des Austauschs von Waren
        Methode;planmäßiges Vorgehen zur Erreichung eines Ziels
        Mikroskop;Gerät zur starken Vergrößerung kleiner Gegenstände
        Minimal;auf das kleinstmögliche Maß beschränkt
        Modell;vereinfachtes Abbild eines wirklichen Systems
        Motivation;Gesamtheit der Gründe für ein Verhalten
        Mysterium;unerklärtes Geheimnis
        Neutral;unparteiisch, ohne Partei zu ergreifen
        Nimbus;Ruf oder Heiligenschein, der eine Person umgibt
        Nukleus;Kern eines Atoms oder einer Zelle
        Objektiv;unparteiisch und sachlich
        Offiziell;von einer amtlichen Stelle ausgehend
        Option;vorhandene Wahlmöglichkeit
        Optimismus;zuversichtliche Grundeinstellung
        Orbit;Umlaufbahn eines Himmelskörpers
        Organisation;geordnetes Gefüge mit gemeinsamem Ziel
        Original;ursprüngliche Fassung eines Werks
        Panorama;weiter Rundblick oder Gesamtdarstellung
        Paradox;auf den ersten Blick widersprüchlich, aber möglicherweise wahr
        Parallel;gleichlaufend oder nebeneinander angeordnet
        Passiv;Leidensform des Verbs oder untätige Haltung
        Perfekt;vollendet und makellos
        Perspektive;Blickwinkel oder Aussicht
        Phase;bestimmter Abschnitt eines Ablaufs
        Phänomen;auffällige Erscheinung
        Philosoph;Denker, der über Grundfragen des Lebens nachdenkt
        Physisch;den Körper oder die Naturgesetze betreffend
        Poetisch;dichterisch und bildhaft
        Politik;Gestaltung der Angelegenheiten eines Gemeinwesens
        Präzise;genau, klar und eindeutig
        Prinzip;grundlegender Satz oder Grundregel
        Priorität;vorrangige Bedeutung einer Aufgabe
        Prozess;fortlaufender Ablauf oder gerichtliches Verfahren
        Publikum;Gesamtheit der Zuschauer, Zuhörer oder Leser
        Qualität;Beschaffenheit und Wert eines Gegenstands
        Quantität;bezifferbare Menge
        Quelle;Herkunftsort einer Information
        Radikal;bis zur Grundlage gehend oder äußerst entschieden
        Realität;die tatsächlich vorhandene Wirklichkeit
        Reform;gezielte Verbesserung bestehender Verhältnisse
        Regime;herrschendes politisches System
        Relevanz;Bedeutung und Wichtigkeit für einen Zusammenhang
        Republik;Staatsform ohne erblichen Monarchen
        Resignation;Verzicht auf weiteren Widerstand nach Enttäuschung
        Ressource;verfügbarer Vorrat oder Hilfsmittel
        Retrospektive;Rückblick auf vergangene Ereignisse
        Rhetorik;Kunst der überzeugenden Rede
        Robust;widerstandsfähig gegenüber Störungen
        Routine;durch Übung geläufige, wiederholte Handlung
        Sanktion;Strafe oder zwingende Maßnahme
        Szenario;möglicher gedachter Ablauf
        Sensor;Messfühler, der physikalische Größen erfasst
        Simulation; Nachbildung eines Ablaufs unter kontrollierten Bedingungen
        Skala;Maßstab mit eingeteilten Werten
        Skepsis;kritische, zweifelnde Haltung
        Standard;anerkannter Maßstab oder Normalwert
        Status;gesellschaftliche Stellung oder momentaner Zustand
        Strategie;langfristiger Plan zur Erreichung eines Ziels
        Struktur;Aufbau und Zusammenhang eines Ganzen
        Substanz;stoffliche Grundlage oder das Wesentliche einer Sache
        Symbol;Zeichen, das für etwas anderes steht
        Symptom;sichtbares Anzeichen eines Vorgangs oder einer Krankheit
        Synonym;wort mit gleicher oder ähnlicher Bedeutung
        System;geordnetes Ganzes aus zusammenwirkenden Teilen
        Technologie;angewandte Lehre von technischen Verfahren
        Tendenz;Neigung oder Richtung einer Entwicklung
        Territorium;abgegrenztes Gebiet unter einer Herrschaft
        Theorie;gedankliches Modell zur Erklärung von Erscheinungen
        These;Behauptung, die zu prüfen ist
        Toleranz;Duldung anderer Ansichten oder zulässige Abweichung
        Tradition;überlieferter Brauch oder fortgeführte Praxis
        Transaktion;abgeschlossener Geschäftsvorgang
        Transfer;Übertragung von Daten, Wissen oder Gütern
        Transparent;durchsichtig oder für Dritte nachvollziehbar
        Trend;vorherrschende Entwicklungslinie
        Uniform;einheitliche Kleidung einer Gruppe
        Universität;hohe Schule mit Lehre und Forschung
        Utopie;unrealistisches, aber erstrebenswertes Wunschbild
        Variante;abgewandelte Form eines Grundmusters
        Vegetation;Gesamtheit der Pflanzen eines Gebiets
        Ventil;Bauteil zur Regelung eines Stoffflusses
        Version;bestimmte Fassung eines Textes oder Programms
        Vibration;schnelle, kleine Schwingung
        Virtuell;computerbasiert oder nur scheinbar vorhanden
        Vision;Zukunftsbild oder Sehvermögen
        Vital;lebenskräftig und entscheidend wichtig
        Vokabular; Gesamtheit der Wörter einer Sprache oder Person
        Volumen;Rauminhalt eines Körpers oder Lautstärke
        Zivilisation; entwickelte Gesellschafts- und Kulturform
        Zyklus;wiederkehrender Kreislauf von Abläufen
    """.trimIndent()

    // Synonym; synonyme Variante
    private val SYNONYMS = """
        Auto;Kraftwagen
        Arzt;Mediziner
        Haus;Gebäude
        Buch;Werk
        Schriftsteller;Autor
        Dichter;Poet
        Maler;Künstler
        Komponist;Tonsetzer
        Lehrer;Pädagoge
        Schüler;Lernender
        Forscher;Wissenschaftler
        Erfinder;Konstrukteur
        Krieg;bewaffneter Konflikt
        Revolution;Umsturz
        Beginn;Anfang
        Ende;Schluss
        Sieger;Gewinner
        Ursache;Grund
        Wirkung;Folge
        Ergebnis;Resultat
        Menge;Anzahl
        Summe;Gesamtbetrag
        Geschwindigkeit;Tempo
        Kraft;Kraftwirkung
        Energie;Arbeitsvermögen
        Leistung;Arbeitsrate
        Spannung;Potentialdifferenz
        Stromstärke;Stromfluss
        Wärme;Wärmeenergie
        Kälte;Niedrigtemperatur
        Licht;Strahlung
        Schall;Geräusch
        Atom;Teilchen
        Molekül;Verbindungsteilchen
        Verbindung;chemische Verbindung
        Element;Grundstoff
        Säure;Acid
        Base;Lauge
        Salz;Salzverbindung
        Ion;geladenes Teilchen
        Elektron;Elektronenteilchen
        Proton;Protonenteilchen
        Neutron;Neutronenteilchen
        Atomkern;Nukleus
        Elektronenschale;Energieniveau
        Bindung;chemische Bindung
        Reaktion;Umsatz
        Katalysator;Reaktionsbeschleuniger
        Lösung;Solution
        Lösungsmittel;Solvens
        Zelle;Zellbau
        Zellorganelle;Zellbestandteil
        Zellkern;Nukleus der Zelle
        Zellmembran;Plasmamembran
        Blut;Blutgewebe
        Herz;Herzpumpe
        Lunge;Atmungsorgan
        Niere;Filterorgan
        Leber;Stoffwechselorgan
        Magen;Verdauungsorgan
        Darm;Verdauungstrakt
        Haut;Integument
        Muskel;Muskelgewebe
        Knochen;Skelettteil
        Gehirn;Hirn
        Nerv;Neuron
        Erbsubstanz;DNA
        Gen;Erbanlage
        Chromosom;Erbträger
        Protein;Eiweiß
        Kohlenhydrat;Saccharid
        Fett;Lipid
        Vitamin;Nährstoff
        Enzym;Biokatalysator
        Hormon;Botenstoff
        Insulin;Blutzuckerhormon
        Adrenalin;Stresshormon
        Fotosynthese;Lichtnutzung
        Zellatmung;Atmungskette
        Atmung;Respiration
        Verdauung;Nahrungsaufschluss
        Ausscheidung;Exkretion
        Fortpflanzung;Reproduktion
        Evolution;Stammesgeschichte
        Art;Species
        Ökosystem;Biozönose
        Lebensraum;Habitat
        Nahrungskette;Nahrungsnetz
        Symbiose;Zusammenleben
        Parasit;Schmarotzer
        Pflanze;Gewächs
        Tier;Fauna
        Insekt;Kerbtier
        Säugetier;Mammalia
        Vogel;Aves
        Fisch;Pisces
        Substantiv;Nomen
        Verb;Zeitwort
        Adjektiv;Eigenschaftswort
        Adverb;Umstandswort
        Pronomen;Fürwort
        Präposition;Verhältniswort
        Konjunktion;Bindewort
        Artikel;Geschlechtswort
        Satzglied;Satzteil
        Subjekt;Satzsubjekt
        Objekt;Satzobjekt
        Prädikat;Aussagekern
        Aktiv;Tätigkeitsform
        Passiv;Leidensform
        Präteritum;Einfache Vergangenheit
        Perfekt;Vollendete Gegenwart
        Plusquamperfekt;Vorvergangenheit
        Futur;Zukunftsform
        Konjunktiv;Möglichkeitsform
        Imperativ;Befehlsform
        Rechtschreibung;Orthografie
        Grammatik;Sprachlehre
        Zeichensetzung;Interpunktion
        Antonym;Gegensatzbegriff
        Fremdwort;Lehnwort
        Literatur;Dichtung
        Gedicht;Poesie
        Roman;Prosawerk
        Drama;Schauspiel
        Satz;Aussage
        Nebensatz;abhängiger Satz
        Hauptsatz;selbstständiger Satz
    """.trimIndent()

    fun populate(c: FactCollector) {
        for (line in VERBS.lines()) {
            if (line.isBlank()) continue
            val p = line.split(';')
            if (p.size != 3) continue
            val inf = p[0]; val pret = p[1]; val perf = p[2]
            c.add(
                Subject.GERMAN, "Zeitformen",
                "Was ist das Präteritum von „$inf“?",
                pret,
                "Das unregelmäßige Verb „$inf“ bildet das Präteritum „$pret“ und das Perfekt „$perf“.",
                listOf(inf, "präteritum", "vergangenheit", "unregelmäßig", "starkes verb", pret)
            )
            c.add(
                Subject.GERMAN, "Zeitformen",
                "Wie lautet das Perfekt von „$inf“?",
                perf,
                "Das Perfekt von „$inf“ lautet „$perf“. Es entsteht aus einem Hilfsverb und dem Partizip II.",
                listOf(inf, "perfekt", "vergangenheit", "partizip ii", "hilfsverb", perf)
            )
        }

        for (line in LOANWORDS.lines()) {
            if (line.isBlank()) continue
            val p = line.split(';', limit = 2)
            if (p.size != 2) continue
            val word = p[0].trim(); val meaning = p[1].trim()
            c.add(
                Subject.GERMAN, "Fremdwörter",
                "Was bedeutet „$word“?",
                meaning,
                "Das Fremdwort „$word“ bedeutet „$meaning“ und stammt aus einer anderen Sprache.",
                listOf(word, "bedeutung", "fremdwort", "erklärung", meaning)
            )
        }

        for (line in SYNONYMS.lines()) {
            if (line.isBlank()) continue
            val p = line.split(';')
            if (p.size != 2) continue
            val a = p[0].trim(); val b = p[1].trim()
            c.add(
                Subject.GERMAN, "Bedeutungen und Synonyme",
                "Welches Synonym gibt es für „$a“?",
                b,
                "Die Wörter „$a“ und „$b“ haben eine ähnliche Bedeutung und können in vielen Sätzen austauschbar sein.",
                listOf(a, b, "synonym", "sinnverwandt", "bedeutungsgleich", "wortschatz")
            )
            c.add(
                Subject.GERMAN, "Bedeutungen und Synonyme",
                "Was ist ein sinnverwandtes Wort für „$a“?",
                b,
                "Ein sinnverwandtes Wort zu „$a“ ist „$b“; beide Begriffe decken einen ähnlichen Bedeutungsbereich ab.",
                listOf(a, b, "sinnverwandt", "synonym", "bedeutung", "ähnlich")
            )
        }

        grammar(c)
        literature(c)
    }

    private fun grammar(c: FactCollector) {
        data class G(val category: String, val q: String, val a: String, val e: String, val k: List<String>)
        val list = listOf(
            G("Rechtschreibung", "Wann schreibt man „dass“ mit ss?", "Wenn es ein Bindewort ist, das einen Nebensatz einleitet.", "Das Bindewort dass wird immer mit ss geschrieben; das Pronomen das kann mit einem s stehen.", listOf("dass", "das", "bindewort", "rechtschreibung", "nebensatz")),
            G("Rechtschreibung", "Wann schreibt man „das“ mit einem s?", "Wenn es ein Artikelwort oder Relativpronomen ist.", "Das steht korrekt mit einem s, wenn es ein Artikelwort oder ein Relativpronomen ist.", listOf("das", "dass", "artikel", "rechtschreibung")),
            G("Rechtschreibung", "Wie schreibt man das Wort für einen unangenehmen Geruch korrekt?", "Geruch", "Geruch ist ein Nomen und wird mit großem Anfangsbuchstaben geschrieben.", listOf("geruch", "rechtschreibung", "nomen", "großschreibung")),
            G("Rechtschreibung", "Groß- oder kleingeschrieben: „freitag“?", "Freitag", "Wochentage sind Nomen und werden immer großgeschrieben.", listOf("freitag", "wochentag", "großschreibung", "rechtschreibung")),
            G("Rechtschreibung", "Groß- oder kleingeschrieben: „haus“?", "Haus", "Nomen werden im Deutschen grundsätzlich großgeschrieben.", listOf("haus", "nomen", "großschreibung", "rechtschreibung")),
            G("Rechtschreibung", "Wie schreibt man „wieder“ und „wider“ unterschiedlich?", "„wieder“ bedeutet erneut, „wider“ bedeutet gegen.", "Mit ie bezeichnet man die Wiederholung, mit i die Gegenrichtung oder den Widerstand.", listOf("wieder", "wider", "rechtschreibung", "bedeutung")),
            G("Rechtschreibung", "Wann verwendet man „wieder“?", "Wenn etwas erneut geschieht.", "Wieder ist ein Adverb mit der Bedeutung „noch einmal“.", listOf("wieder", "erneut", "adverb", "rechtschreibung")),
            G("Rechtschreibung", "Wann verwendet man „wider“?", "Wenn eine Handlung gegen etwas gerichtet ist.", "Wider steht in Verbindungen wie „wider Willen“ oder „sich widersetzen“.", listOf("wider", "gegen", "präposition", "rechtschreibung")),
            G("Rechtschreibung", "Wie lautet die korrekte Schreibweise: „seit“ oder „seid“?", "„seit“ ist die Präposition für Zeit, „seid“ ist die Form von sein.", "Seit bezeichnet einen Zeitpunkt, seid gehört zum Verb sein (ihr seid).", listOf("seit", "seid", "rechtschreibung", "zeit")),
            G("Rechtschreibung", "Was bedeutet die Präposition „seit“?", "Seit einem Zeitpunkt bis zur Gegenwart.", "Seit wird mit dem Dativ verwendet und beschreibt den Beginn eines Zeitraums.", listOf("seit", "dativ", "zeit", "präposition")),
            G("Rechtschreibung", "Welche Präposition verlangt immer den Dativ: „mit“?", "Mit", "Nach mit steht immer der Dativ, zum Beispiel „mit dem Freund“.", listOf("mit", "dativ", "präposition", "rektion")),
            G("Rechtschreibung", "Welchen Kasus verlangt die Präposition „für“?", "Akkusativ", "Für ist eine Akkusativpräposition: „für den Freund“.", listOf("für", "akkusativ", "präposition", "rektion")),
            G("Rechtschreibung", "Welchen Kasus verlangt die Präposition „durch“?", "Akkusativ", "Durch steht immer mit dem Akkusativ: „durch den Wald“.", listOf("durch", "akkusativ", "präposition", "rektion")),
            G("Rechtschreibung", "Welchen Kasus verlangt die Präposition „aus“?", "Dativ", "Aus steht mit dem Dativ: „aus dem Haus“.", listOf("aus", "dativ", "präposition", "rektion")),
            G("Rechtschreibung", "Welchen Kasus verlangt die Präposition „nach“?", "Dativ", "Nach steht mit dem Dativ: „nach dem Essen“.", listOf("nach", "dativ", "präposition", "rektion")),
            G("Rechtschreibung", "Welche Präpositionen stehen teils mit Dativ, teils mit Akkusativ?", "In, an, auf, vor, hinter, neben, über, unter, zwischen", "Diese Wechselpräpositionen stehen mit Dativ bei Ruhe und mit Akkusativ bei Bewegung.", listOf("wechselpräposition", "dativ", "akkusativ", "lokal", "präposition")),
            G("Zeichensetzung", "Wann setzt man ein Komma vor „und“?", "Wenn zwei selbstständige Hauptsätze verbunden werden.", "Zwischen zwei Hauptsätzen steht vor und ein Komma, bei gleichrangigen Satzteilen nicht.", listOf("komma", "und", "hauptsatz", "zeichensetzung")),
            G("Zeichensetzung", "Wann setzt man kein Komma vor „und“?", "Wenn nur zwei Wörter oder Satzteile verbunden werden.", "Bei einfachen Aufzählungen wie „rot und blau“ entfällt das Komma.", listOf("komma", "und", "aufzählung", "zeichensetzung")),
            G("Zeichensetzung", "Wie setzt man ein Komma bei einem Nebensatz?", "Der Nebensatz wird durch Kommas eingeschlossen.", "Ein einschiebbarer Nebensatz beginnt nach einem Komma und endet mit einem weiteren Komma.", listOf("komma", "nebensatz", "einschiebung", "zeichensetzung")),
            G("Zeichensetzung", "Was ist eine Apposition?", "Eine nachträgliche Erläuterung eines Begriffs.", "Eine Apposition wird durch Kommas vom Bezugswort getrennt: „Berlin, die Hauptstadt Deutschlands, …“.", listOf("apposition", "komma", "erläuterung", "zeichensetzung")),
            G("Zeichensetzung", "Wofür verwendet man einen Doppelpunkt?", "Für eine Ankündigung, Erläuterung oder Zitat-Einleitung.", "Der Doppelpunkt leitet eine Erklärung oder eine wörtliche Rede ein.", listOf("doppelpunkt", "satzeichen", "erläuterung", "zeichensetzung")),
            G("Zeichensetzung", "Wofür verwendet man ein Semikolon?", "Zur Verbindung zweier selbstständiger, aber zusammenhängender Sätze.", "Das Semikolon ist stärker als ein Komma und schwächer als ein Punkt.", listOf("semikolon", "satzeichen", "zeichensetzung")),
            G("Zeichensetzung", "Wofür verwendet man einen Gedankenstrich?", "Für eine Unterbrechung oder einen Einschub im Satz.", "Der Gedankenstrich markiert eine Zäsur oder eine nachträgliche Bemerkung.", listOf("gedankenstrich", "satzeichen", "einschub", "zeichensetzung")),
            G("Zeichensetzung", "Wann setzt man Anführungszeichen?", "Bei wörtlicher Rede und bei Zitaten.", "Anführungszeichen kennzeichnen wörtlich wiedergegebene Äußerungen.", listOf("anführungszeichen", "zitat", "wörtliche rede", "zeichensetzung")),
            G("Zeichensetzung", "Wann setzt man ein Apostroph?", "Bei Auslassungen und bei Eigennamen auf s nachgestellten Genitiv.", "Das Apostroph zeigt eine Auslassung an, zum Beispiel „’s“ in „Wie geht’s?“.", listOf("apostroph", "auslassung", "zeichensetzung")),
            G("Zeichensetzung", "Wie endet ein Fragesatz?", "Mit einem Fragezeichen.", "Ein Fragesatz erhält am Ende ein Fragezeichen, auch bei indirekter Frage nicht.", listOf("fragezeichen", "fragesatz", "zeichensetzung")),
            G("Zeichensetzung", "Wie endet ein Ausrufesatz?", "Mit einem Ausrufezeichen.", "Ein Ausrufezeichen drückt Nachdruck, Überraschung oder einen Befehl aus.", listOf("ausrufezeichen", "ausruf", "zeichensetzung")),
            G("Wortarten", "Was ist ein Substantiv?", "Ein Nomen, das Dinge, Personen oder Begriffe benennt.", "Substantive werden im Deutschen großgeschrieben und haben ein grammatisches Geschlecht.", listOf("substantiv", "nomen", "hauptwort", "wortart")),
            G("Wortarten", "Was ist ein Verb?", "Ein Zeitwort, das eine Handlung oder einen Zustand ausdrückt.", "Verben werden konjugiert und bilden die Zeitformen des Satzes.", listOf("verb", "zeitwort", "wortart", "konjugation")),
            G("Wortarten", "Was ist ein Adjektiv?", "Ein Eigenschaftswort, das ein Nomen näher beschreibt.", "Adjektive können gesteigert werden und stehen oft vor dem Nomen.", listOf("adjektiv", "eigenschaftswort", "wortart", "steigerung")),
            G("Wortarten", "Was ist ein Adverb?", "Ein Umstandswort, das eine Verbart, Zeit oder Art näher bestimmt.", "Adverbien sind unveränderlich, zum Beispiel „schnell“ oder „gestern“.", listOf("adverb", "umstandswort", "wortart")),
            G("Wortarten", "Was ist ein Pronomen?", "Ein Fürwort, das ein Nomen vertritt.", "Pronomen wie „er“, „sie“ oder „dieser“ ersetzen ein zuvor genanntes Nomen.", listOf("pronomen", "fürwort", "wortart", "vertretung")),
            G("Wortarten", "Was ist eine Präposition?", "Ein Verhältniswort, das eine Beziehung zwischen Satzteilen herstellt.", "Präpositionen stehen vor einer Nominalphrase und verlangen einen bestimmten Kasus.", listOf("präposition", "verhältniswort", "wortart", "kasus")),
            G("Wortarten", "Was ist eine Konjunktion?", "Ein Bindewort, das Sätze oder Satzteile verbindet.", "Konjunktionen wie „und“, „aber“ oder „weil“ stellen Beziehungen her.", listOf("konjunktion", "bindewort", "wortart")),
            G("Wortarten", "Was ist ein Artikel?", "Ein Geschlechtswort, das ein Nomen begleitet.", "Der bestimmte Artikel ist „der/die/das“, der unbestimmte „ein/eine“.", listOf("artikel", "geschlechtswort", "nomen", "wortart")),
            G("Wortarten", "Was ist ein Numerale?", "Ein Zahlwort.", "Numerale geben eine Anzahl oder eine Reihenfolge an, zum Beispiel „drei“ oder „dritter“.", listOf("numerale", "zahlwort", "wortart")),
            G("Wortarten", "Was ist eine Interjektion?", "Ein Empfindungswort wie „oh“ oder „au“.", "Interjektionen drücken Gefühle oder Rufe aus und sind meist frei im Satz.", listOf("interjektion", "empfindungswort", "wortart")),
            G("Satzglieder", "Was ist das Subjekt?", "Der Satzteil, der die Handlung ausführt oder der Träger des Zustands ist.", "Das Subjekt steht im Nominativ und wird meist mit „wer oder was?“ erfragt.", listOf("subjekt", "satzglied", "nominativ", "wer oder was")),
            G("Satzglieder", "Was ist das Prädikat?", "Der Aussagekern des Satzes, meist das konjugierte Verb.", "Das Prädikat wird mit „was tut das Subjekt?“ erfragt und steht an Position zwei im Hauptsatz.", listOf("prädikat", "verb", "satzglied", "aussagekern")),
            G("Satzglieder", "Was ist ein Akkusativobjekt?", "Das Satzobjekt im Akkusativ.", "Es wird mit „wen oder was?“ erfragt, zum Beispiel „Ich sehe den Hund“.", listOf("akkusativobjekt", "objekt", "wen oder was", "satzglied")),
            G("Satzglieder", "Was ist ein Dativobjekt?", "Das Satzobjekt im Dativ.", "Es wird mit „wem?“ erfragt, zum Beispiel „Ich helfe dem Kind“.", listOf("dativobjekt", "objekt", "wem", "satzglied")),
            G("Satzglieder", "Was ist ein Genitivobjekt?", "Das Satzobjekt im Genitiv.", "Es wird mit „wessen?“ erfragt, zum Beispiel „Ich gedenke der Toten“.", listOf("genitivobjekt", "objekt", "wessen", "satzglied")),
            G("Satzglieder", "Was ist eine adverbiale Bestimmung?", "Ein Satzteil, der Ort, Zeit, Art, Grund oder Mittel angibt.", "Adverbiale Bestimmungen werden mit wo, wann, wie, warum oder womit erfragt.", listOf("adverbiale bestimmung", "satzglied", "ort", "zeit", "art")),
            G("Satzbau", "Welche Stellung hat das konjugierte Verb im Hauptsatz?", "Meist an zweiter Stelle.", "Im Aussagesatz steht das finite Verb an Position zwei; bei Inversion kann es an Position eins stehen.", listOf("verbstellung", "hauptsatz", "zweite stellung", "satzbau")),
            G("Satzbau", "Wo steht das konjugierte Verb im Nebensatz?", "Am Ende des Nebensatzes.", "Im Nebensatz rückt das finite Verb an die letzte Position.", listOf("verbendstellung", "nebensatz", "satzbau", "verb")),
            G("Satzbau", "Was bedeutet Inversion im Deutschen?", "Das Verb steht vor dem Subjekt.", "Wenn der Satz nicht mit dem Subjekt beginnt, folgt das Verb und dann das Subjekt.", listOf("inversion", "verb", "subjekt", "satzbau")),
            G("Satzbau", "Was ist ein Hauptsatz?", "Ein selbstständiger Satz, der allein stehen kann.", "Ein Hauptsatz enthält ein konjugiertes Verb und kann ohne Nebensatz vorkommen.", listOf("hauptsatz", "satzbau", "selbstständig")),
            G("Satzbau", "Was ist ein Nebensatz?", "Ein Satz, der von einem Hauptsatz abhängt.", "Ein Nebensatz beginnt meist mit einer Konjunktion und endet mit dem Verb.", listOf("nebensatz", "unterordnung", "konjunktion", "satzbau")),
            G("Satzbau", "Was bewirkt die Konjunktion „weil“?", "Sie leitet einen Nebensatz mit einer Begründung ein.", "Auf weil folgt ein Nebensatz mit Verbendstellung; die Frage lautet „warum?“.", listOf("weil", "begründung", "nebensatz", "konjunktion")),
            G("Satzbau", "Was bewirkt die Konjunktion „deshalb“?", "Sie leitet einen Hauptsatz mit einer Folge ein.", "Deshalb ist ein Adverb, nach dem das Verb an zweiter Stelle steht.", listOf("deshalb", "folge", "adverb", "satzbau")),
            G("Satzbau", "Was bewirkt die Konjunktion „obwohl“?", "Sie leitet einen Nebensatz mit einem Gegensatz ein.", "Obwohl zeigt eine Einschränkung an und verlangt Verbendstellung.", listOf("obwohl", "gegensatz", "nebensatz", "konjunktion")),
            G("Satzbau", "Was bewirkt die Konjunktion „damit“?", "Sie leitet einen Nebensatz mit einer Absicht ein.", "Damit drückt ein Ziel aus und wird mit „wozu?“ erfragt.", listOf("damit", "absicht", "nebensatz", "finalsatz")),
            G("Satzbau", "Was bewirkt die Konjunktion „wenn“ in Bedingungssätzen?", "Sie leitet die Bedingung ein.", "Der wenn-Satz kann vor oder nach dem Hauptsatz stehen; das Verb steht am Ende.", listOf("wenn", "bedingung", "konditionalsatz", "nebensatz")),
            G("Satzbau", "Was bewirkt die Konjunktion „falls“?", "Sie leitet eine mögliche Bedingung ein.", "Falls entspricht „für den Fall, dass“ und steht mit dem Nebensatz.", listOf("falls", "bedingung", "konjunktion", "nebensatz")),
            G("Satzbau", "Was ist ein Relativsatz?", "Ein Nebensatz, der ein Nomen näher bestimmt.", "Relativsätze beginnen mit „der, die, das“ oder „welcher“ und stehen nach dem Bezugswort.", listOf("relativsatz", "bezugspronomen", "nebensatz", "attribut")),
            G("Aktiv und Passiv", "Wie bildet man das Passiv?", "Mit werden und dem Partizip II des Verbs.", "Das Passiv entsteht aus der Form von werden plus dem Partizip II, zum Beispiel „wird geöffnet“.", listOf("passiv", "werden", "partizip ii", "leidensform")),
            G("Aktiv und Passiv", "Wie bildet man das Passiv im Perfekt?", "Mit ist/sind und dem Partizip II plus worden.", "Das Perfekt des Passivs lautet zum Beispiel „ist geöffnet worden“.", listOf("passiv", "perfekt", "worden", "werden")),
            G("Aktiv und Passiv", "Was wird im Passiv zum Subjekt?", "Das ehemalige Akkusativobjekt.", "Beim Übergang ins Passiv wird das Objekt des Aktivsatzes zum neuen Subjekt.", listOf("passiv", "subjekt", "objekt", "aktiv")),
            G("Aktiv und Passiv", "Was ist das Agens?", "Der Handelnde im Passivsatz.", "Das Agens wird im Passiv oft mit „von“ bei Personen oder „durch“ bei Sachen eingeführt.", listOf("agens", "passiv", "von", "durch")),
            G("Aktiv und Passiv", "Wann ist ein Passiv nicht bildbar?", "Wenn das Verb kein Akkusativobjekt hat.", "Intransitive Verben wie „schlafen“ haben kein Objekt, das zum Passivsubjekt werden könnte.", listOf("passiv", "intransitiv", "objekt", "aktiv")),
            G("Zeitformen", "Welche Zeitform drückt eine abgeschlossene Handlung der Vergangenheit aus?", "Präteritum oder Perfekt.", "Das Präteritum wird vor allem in Schrifttexten, das Perfekt in der gesprochenen Sprache verwendet.", listOf("präteritum", "perfekt", "vergangenheit", "zeitform")),
            G("Zeitformen", "Was ist das Plusquamperfekt?", "Die Vorvergangenheit.", "Das Plusquamperfekt wird mit hatte/waren plus Partizip II gebildet und beschreibt etwas, das vor einer anderen Vergangenheit lag.", listOf("plusquamperfekt", "vorvergangenheit", "hatte", "zeitform")),
            G("Zeitformen", "Wie bildet man das Futur I?", "Mit werden und dem Infinitiv.", "Das Futur I drückt eine Vermutung oder Zukunft aus: „wird kommen“.", listOf("futur i", "zukunft", "werden", "infinitiv")),
            G("Zeitformen", "Wie bildet man das Futur II?", "Mit werden, Partizip II und sein/haben im Infinitiv.", "Das Futur II beschreibt eine als abgeschlossen vermutete Handlung in der Zukunft.", listOf("futur ii", "zukunft", "vollendung", "werden")),
            G("Zeitformen", "Welche Verben bilden das Perfekt mit „sein“?", "Verben der Bewegung und Zustandsänderung.", "Zum Beispiel „gehen“, „kommen“, „fallen“ und „werden“ verwenden sein als Hilfsverb.", listOf("perfekt", "sein", "bewegung", "hilfsverb")),
            G("Zeitformen", "Welche Verben bilden das Perfekt mit „haben“?", "Die meisten transitiven und viele intransitive Verben.", "Zum Beispiel „sehen“, „essen“ und „schlafen“ verwenden haben als Hilfsverb.", listOf("perfekt", "haben", "hilfsverb", "transitiv")),
            G("Grammatik", "Was ist der Konjunktiv I?", "Die Möglichkeitsform der indirekten Rede.", "Der Konjunktiv I wird vor allem in der indirekten Rede verwendet, zum Beispiel „er sagte, er sei krank“.", listOf("konjunktiv i", "indirekte rede", "möglichkeitsform", "modus")),
            G("Grammatik", "Was ist der Konjunktiv II?", "Die irreale oder höfliche Form des Verbs.", "Der Konjunktiv II steht in Wunschsätzen und Höflichkeitsformen, zum Beispiel „ich hätte“.", listOf("konjunktiv ii", "irrealis", "höflichkeit", "modus")),
            G("Grammatik", "Was ist der Imperativ?", "Die Befehls- oder Aufforderungsform.", "Der Imperativ wird ohne Subjekt gebildet, zum Beispiel „Mach das!“.", listOf("imperativ", "befehl", "aufforderung", "modus")),
            G("Grammatik", "Wann verwendet man „nicht“ und wann „kein“?", "„kein“ verneint Nomen ohne Artikel, „nicht“ verneint den Rest.", "Nach einem unbestimmten Artikel oder ohne Artikel steht kein; bei bestimmten Artikeln und Verben steht nicht.", listOf("nicht", "kein", "negation", "artikel")),
            G("Grammatik", "Was bedeutet das indefinitpronomen „man“?", "Eine unbestimmte Person.", "Man wird wie ein Subjekt im Nominativ verwendet und meint „jemand“ oder „die Leute“.", listOf("man", "pronomen", "unbestimmt", "subjekt")),
            G("Grammatik", "Wie bildet man die Steigerung eines Adjektivs?", "Grundform, Komparativ, Superlativ.", "Zum Beispiel „schnell – schneller – am schnellsten“.", listOf("steigerung", "komparativ", "superlativ", "adjektiv")),
            G("Grammatik", "Wie lautet die Steigerung von „gut“?", "gut – besser – am besten.", "Die Steigerung von gut ist unregelmäßig und wird nicht mit „guter“ gebildet.", listOf("gut", "besser", "besten", "unregelmäßige steigerung")),
            G("Grammatik", "Wie lautet die Steigerung von „viel“?", "viel – mehr – am meisten.", "Für mengenmäßige Vergleiche verwendet man die unregelmäßigen Formen mehr und meisten.", listOf("viel", "mehr", "meisten", "steigerung")),
            G("Grammatik", "Was ist ein Rektionsverb?", "Ein Verb, das einen bestimmten Kasus oder eine Präposition verlangt.", "Zum Beispiel „sich erinnern an“ verlangt den Akkusativ.", listOf("rektion", "verb", "kasus", "präposition")),
            G("Grammatik", "Welchen Kasus verlangt „sich erinnern an“?", "Akkusativ.", "Die feste Verbindung lautet „sich erinnern an jemanden oder etwas“ im Akkusativ.", listOf("sich erinnern", "an", "akkusativ", "rektion")),
            G("Grammatik", "Welchen Kasus verlangt „sich freuen auf“?", "Akkusativ.", "„Sich freuen auf“ drückt Vorfreude aus und steht mit dem Akkusativ.", listOf("sich freuen auf", "akkusativ", "rektion", "vorfreude")),
            G("Grammatik", "Welchen Kasus verlangt „teilnehmen an“?", "Dativ.", "„An einer Veranstaltung teilnehmen“ steht mit dem Dativ.", listOf("teilnehmen", "an", "dativ", "rektion")),
            G("Grammatik", "Welchen Kasus verlangt „sich interessieren für“?", "Akkusativ.", "„Sich interessieren für“ ist eine feste Präpositionalverbindung mit Akkusativ.", listOf("interessieren", "für", "akkusativ", "rektion")),
            G("Grammatik", "Welchen Kasus verlangt „sich ärgern über“?", "Akkusativ.", "„Sich ärgern über“ wird mit dem Akkusativ konstruiert.", listOf("ärgern", "über", "akkusativ", "rektion")),
            G("Grammatik", "Welchen Kasus verlangt „zweifeln an“?", "Dativ.", "„An etwas zweifeln“ steht mit dem Dativ.", listOf("zweifeln", "an", "dativ", "rektion")),
            G("Grammatik", "Was ist eine Kongruenz?", "Die Übereinstimmung von Satzteilen in Numerus und Kasus.", "Subjekt und Prädikat müssen in Person und Zahl übereinstimmen, zum Beispiel „er geht“.", listOf("kongruenz", "subjekt", "prädikat", "numerus")),
            G("Literatur", "Wer schrieb „Faust“?", "Johann Wolfgang von Goethe.", "Goethes „Faust“ ist ein berühmtes Drama in zwei Teilen.", listOf("faust", "goethe", "drama", "literatur")),
            G("Literatur", "Wer schrieb „Die Verwandlung“?", "Franz Kafka.", "Kafkas Erzählung handelt von Gregor Samsa, der sich in einen Käfer verwandelt.", listOf("die verwandlung", "kafka", "erzählung", "literatur")),
            G("Literatur", "Wer schrieb „Die Räuber“?", "Friedrich Schiller.", "„Die Räuber“ ist Schillers frühes Drama über den Konflikt zwischen zwei Brüdern.", listOf("die räuber", "schiller", "drama", "literatur")),
            G("Literatur", "Wer schrieb „Nathan der Weise“?", "Gotthold Ephraim Lessing.", "Das Drama enthält die berühmte Ringparabel über Toleranz.", listOf("nathan der weise", "lessing", "drama", "aufklärung")),
            G("Literatur", "Wer schrieb „Der Prozess“?", "Franz Kafka.", "Der Roman schildert die vergeblich versuchte Verteidigung des Josef K.", listOf("der prozess", "kafka", "roman", "literatur")),
            G("Literatur", "Wer schrieb „Buddenbrooks“?", "Thomas Mann.", "Der Roman erzählt die Geschichte einer Lübecker Kaufmannsfamilie.", listOf("buddenbrooks", "thomas mann", "roman", "literatur")),
            G("Literatur", "Wer schrieb „Die Dreigroschenoper“?", "Bertolt Brecht.", "Die Dreigroschenoper ist ein musikalisches Theaterstück mit Musik von Kurt Weill.", listOf("dreigroschenoper", "brecht", "theater", "literatur")),
            G("Literatur", "Wer schrieb „Im Westen nichts Neues“?", "Erich Maria Remarque.", "Der Antikriegsroman schildert die Erlebnisse eines deutschen Soldaten im Ersten Weltkrieg.", listOf("im westen nichts neues", "remarque", "roman", "krieg")),
            G("Literatur", "Wer schrieb „Der kleine Prinz“?", "Antoine de Saint-Exupéry.", "Die französische Erzählung ist ein poetisches Märchen über Freundschaft und Verantwortung.", listOf("der kleine prinz", "saint exupery", "erzählung", "literatur")),
            G("Literatur", "Wer schrieb „Moby Dick“?", "Herman Melville.", "Der Roman erzählt die Jagd des Kapitäns Ahab auf einen weißen Wal.", listOf("moby dick", "melville", "roman", "literatur")),
            G("Literatur", "Was ist ein Sonett?", "Ein Gedicht mit 14 Zeilen.", "Das Sonett hat zwei Quartette und zwei Terzette mit einem festen Reimschema.", listOf("sonett", "gedichtform", "14 zeilen", "literatur")),
            G("Literatur", "Was ist ein Haiku?", "Ein japanisches Kurzgedicht mit 5-7-5 Silben.", "Haikus bestehen aus drei Zeilen und enthalten oft ein Naturmotiv und ein Jahreszeitenwort.", listOf("haiku", "gedichtform", "japan", "literatur")),
            G("Literatur", "Was ist eine Ballade?", "Ein erzählendes Gedicht mit dramatischer Handlung.", "Balladen erzählen eine Geschichte und haben oft einen tragischen oder heldenhaften Helden.", listOf("ballade", "gedichtform", "erzählung", "literatur")),
            G("Literatur", "Was ist ein Epigramm?", "Ein kurzes, pointiertes Gedicht.", "Epigramme sind prägnant und enden meist mit einer überraschenden Pointe.", listOf("epigramm", "gedichtform", "punkte", "literatur")),
            G("Literatur", "Was ist eine Ode?", "Ein feierliches, lobendes Gedicht.", "Oden sind meist strophisch aufgebaut und drücken Bewunderung oder Dankbarkeit aus.", listOf("ode", "gedichtform", "lob", "literatur")),
            G("Literatur", "Was ist ein freier Vers?", "Ein Gedicht ohne festes Versmaß und ohne Reim.", "Freie Verse folgen dem natürlichen Rhythmus der Sprache statt einer festen Metrik.", listOf("freier vers", "gedichtform", "reim", "literatur")),
            G("Literatur", "Was ist ein Reimschema?", "Die Anordnung der Reime in einer Strophe.", "Ein Kreuzreim hat das Schema ABAB, ein Paarreim AABB.", listOf("reimschema", "reim", "strophe", "literatur")),
            G("Literatur", "Was bedeutet „Epik“?", "Die erzählende Literatur.", "Zur Epik zählen Epos, Roman, Novelle und Erzählung.", listOf("epik", "erzählung", "literatur", "gattung")),
            G("Literatur", "Was bedeutet „Lyrik“?", "Die gedichtartige, gefühlsbetonte Literatur.", "Lyrik umfasst Gedichte, Balladen und Lieder.", listOf("lyrik", "gedicht", "literatur", "gattung")),
            G("Literatur", "Was bedeutet „Dramatik“?", "Die Literatur für die Bühne.", "Dramen sind in Akte und Szenen gegliedert und bestehen überwiegend aus Dialog.", listOf("dramatik", "drama", "bühne", "gattung")),
            G("Literatur", "Was ist eine Novelle?", "Eine mittellange Erzählung mit einer zentralen Begebenheit.", "Die Novelle konzentriert sich auf ein prägnantes Ereignis und hat oft eine Wendung.", listOf("novelle", "erzählung", "literatur", "gattung")),
            G("Literatur", "Was ist ein Epos?", "Ein langes, heldenhaftes Erzählgedicht.", "Epen erzählen ausführlich von Taten eines Helden und enthalten oft mythologische Elemente.", listOf("epos", "heldengedicht", "literatur", "gattung"))
        )

        for (g in list) {
            c.add(Subject.GERMAN, g.category, g.q, g.a, g.e, g.k)
        }
    }

    private fun literature(c: FactCollector) {
        // Zusätzliche Sprachverständnis- und Bedeutungsfragen.
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was bedeutet „sarkastisch“?", "Spöttisch und beißend, oft mit versteckter Kritik.", "Sarkasmus ist eine scharfe, ironische Äußerung, die das Gegenteil des Gemeinten sagt.", listOf("sarkastisch", "spöttisch", "ironie", "bedeutung"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was bedeutet „ironisch“?", "Anders, als es wörtlich klingt, mit einem Augenzwinkern.", "Ironie sagt etwas und meint oft das Gegenteil, um eine Haltung auszudrücken.", listOf("ironisch", "ironie", "bedeutung", "sprachverständnis"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was bedeutet „metaphorisch“?", "Übertragen im Sinne eines Bildes.", "Eine Metapher überträgt einen Begriff auf einen anderen Bereich, zum Beispiel „das Meer der Möglichkeiten“.", listOf("metaphorisch", "metapher", "übertragen", "bedeutung"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was ist das Gegenteil von „aufrichtig“?", "Unehrlich oder heuchlerisch.", "Das Antonym zu aufrichtig beschreibt jemanden, der seine wahren Absichten verbirgt.", listOf("aufrichtig", "antonym", "unehrlich", "gegensatz"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was ist das Gegenteil von „optimistisch“?", "Pessimistisch.", "Wer pessimistisch ist, erwartet eher einen negativen Ausgang.", listOf("optimistisch", "pessimistisch", "antonym", "gegensatz"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was ist das Gegenteil von „selten“?", "Häufig oder oft.", "Häufig beschreibt etwas, das oft vorkommt, während selten etwas Weniges beschreibt.", listOf("selten", "häufig", "antonym", "gegensatz"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was ist das Gegenteil von „kurz“?", "Lang.", "Kurz und lang sind Antonyme, die sich auf die Ausdehnung beziehen.", listOf("kurz", "lang", "antonym", "gegensatz"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was ist das Gegenteil von „hell“?", "Dunkel.", "Hell und dunkel bezeichnen gegensätzliche Lichtverhältnisse.", listOf("hell", "dunkel", "antonym", "gegensatz"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was ist das Gegenteil von „öffnen“?", "Schließen.", "Öffnen und schließen sind Verben mit gegensätzlicher Bedeutung.", listOf("öffnen", "schließen", "antonym", "verben"))
        c.add(Subject.GERMAN, "Bedeutungen und Synonyme", "Was ist das Gegenteil von „vor“?", "Hinter.", "Vor und hinter sind lokale Antonyme, die eine Position beschreiben.", listOf("vor", "hinter", "antonym", "präposition"))
    }
}
