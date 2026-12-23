package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.Subject

object ChemistryFacts {

    private val ELEMENTS = """
        1;H;Wasserstoff
        2;He;Helium
        3;Li;Lithium
        4;Be;Beryllium
        5;B;Bor
        6;C;Kohlenstoff
        7;N;Stickstoff
        8;O;Sauerstoff
        9;F;Fluor
        10;Ne;Neon
        11;Na;Natrium
        12;Mg;Magnesium
        13;Al;Aluminium
        14;Si;Silicium
        15;P;Phosphor
        16;S;Schwefel
        17;Cl;Chlor
        18;Ar;Argon
        19;K;Kalium
        20;Ca;Calcium
        21;Sc;Scandium
        22;Ti;Titan
        23;V;Vanadium
        24;Cr;Chrom
        25;Mn;Mangan
        26;Fe;Eisen
        27;Co;Cobalt
        28;Ni;Nickel
        29;Cu;Kupfer
        30;Zn;Zink
        31;Ga;Gallium
        32;Ge;Germanium
        33;As;Arsen
        34;Se;Selen
        35;Br;Brom
        36;Kr;Krypton
        37;Rb;Rubidium
        38;Sr;Strontium
        39;Y;Yttrium
        40;Zr;Zirconium
        41;Nb;Niob
        42;Mo;Molybdän
        43;Tc;Technetium
        44;Ru;Ruthenium
        45;Rh;Rhodium
        46;Pd;Palladium
        47;Ag;Silber
        48;Cd;Cadmium
        49;In;Indium
        50;Sn;Zinn
        51;Sb;Antimon
        52;Te;Tellur
        53;I;Iod
        54;Xe;Xenon
        55;Cs;Cäsium
        56;Ba;Barium
        57;La;Lanthan
        58;Ce;Cer
        59;Pr;Praseodym
        60;Nd;Neodym
        61;Pm;Promethium
        62;Sm;Samarium
        63;Eu;Europium
        64;Gd;Gadolinium
        65;Tb;Terbium
        66;Dy;Dysprosium
        67;Ho;Holmium
        68;Er;Erbium
        69;Tm;Thulium
        70;Yb;Ytterbium
        71;Lu;Lutetium
        72;Hf;Hafnium
        73;Ta;Tantal
        74;W;Wolfram
        75;Re;Rhenium
        76;Os;Osmium
        77;Ir;Iridium
        78;Pt;Platin
        79;Au;Gold
        80;Hg;Quecksilber
        81;Tl;Thallium
        82;Pb;Blei
        83;Bi;Wismut
        84;Po;Polonium
        85;At;Astat
        86;Rn;Radon
        87;Fr;Francium
        88;Ra;Radium
        89;Ac;Actinium
        90;Th;Thorium
        91;Pa;Protactinium
        92;U;Uran
        93;Np;Neptunium
        94;Pu;Plutonium
        95;Am;Americium
        96;Cm;Curium
        97;Bk;Berkelium
        98;Cf;Californium
        99;Es;Einsteinium
        100;Fm;Fermium
        101;Md;Mendelevium
        102;No;Nobelium
        103;Lr;Lawrencium
        104;Rf;Rutherfordium
        105;Db;Dubnium
        106;Sg;Seaborgium
        107;Bh;Bohrium
        108;Hs;Hassium
        109;Mt;Meitnerium
        110;Ds;Darmstadtium
        111;Rg;Röntgenium
        112;Cn;Copernicium
        113;Nh;Nihonium
        114;Fl;Flerovium
        115;Mc;Moscovium
        116;Lv;Livermorium
        117;Ts;Tenness
        118;Og;Oganesson
    """.trimIndent()

    private fun addRows(c: FactCollector, table: String) {
        for (line in table.lines()) {
            if (line.isBlank()) continue
            val f = line.split(';')
            if (f.size < 5) continue
            c.add(
                Subject.CHEMISTRY,
                f[0].trim(),
                f[1].trim(),
                f[2].trim(),
                f[3].trim(),
                f[4].split(',').map { it.trim() }.filter { it.isNotEmpty() }
            )
        }
    }

    private val ATOMS = """
        Atome und Moleküle;Was ist die kleinste Einheit eines Elements, die dessen chemische Eigenschaften trägt?;Das Atom;Ein Atom bewahrt die chemischen Eigenschaften des Elements und besteht aus Kern und Elektronenhülle.;Atom,Element,Eigenschaften,Kleinste Einheit
        Atome und Moleküle;Was entsteht, wenn zwei oder mehr Atome chemisch miteinander verbunden sind?;Ein Molekül;Ein Molekül ist ein elektrisch neutraler Verband aus zwei oder mehr Atomen.;Molekül,Atom,Verband,neutral
        Atome und Moleküle;Welche Ladung besitzt ein Proton?;Eine positive Ladung (+1);Ein Proton trägt eine elementare positive Ladung und liegt im Atomkern.;Proton,Ladung,positiv,Atomkern
        Atome und Moleküle;Welche Ladung besitzt ein Elektron?;Eine negative Ladung (-1);Ein Elektron trägt eine elementare negative Ladung und umkreist den Atomkern.;Elektron,Ladung,negativ,Hülle
        Atome und Moleküle;Welche Ladung besitzt ein Neutron?;Keine Ladung (neutral);Ein Neutron ist elektrisch neutral und befindet sich zusammen mit den Protonen im Kern.;Neutron,neutral,Atomkern,Teilchen
        Atome und Moleküle;Was ist die Massenzahl eines Atoms?;Die Summe aus Protonen und Neutronen;Die Massenzahl gibt die Gesamtzahl der Nukleonen im Atomkern an.;Massenzahl,Nukleonen,Protonen,Neutronen
        Atome und Moleküle;Was sind Isotope?;Atome desselben Elements mit unterschiedlicher Neutronenzahl;Isotope besitzen die gleiche Ordnungszahl, unterscheiden sich aber in der Massenzahl.;Isotope,Neutronen,Massenzahl,Ordnungszahl
        Atome und Moleküle;Was ist ein Ion?;Ein elektrisch geladenes Atom oder Molekül;Ein Ion entsteht durch Aufnahme oder Abgabe von Elektronen.;Ion,Ladung,Elektronen,Kation,Anion
        Atome und Moleküle;Was bedeutet die Ordnungszahl eines Elements?;Die Anzahl der Protonen im Atomkern;Die Ordnungszahl legt die Position im Periodensystem und die Protonenzahl fest.;Ordnungszahl,Protonen,Periodensystem,Kernladungszahl
        Atome und Moleküle;Aus wie vielen Atomen besteht ein Sauerstoffmolekül?;Aus zwei Atomen;Ein Sauerstoffmolekül hat die Formel O2 und ist ein zweiatomiges Molekül.;Sauerstoff,O2,Molekül,zweiatomig
        Atome und Moleküle;Was ist die Avogadro-Konstante?;6,022e23 Teilchen pro Mol;Die Avogadro-Konstante gibt die Anzahl der Teilchen in einem Mol an.;Avogadro,Teilchen,Mol,Konstante
        Atome und Moleküle;Welche Elektronenschale wird zuerst gefüllt?;Die K-Schale mit der Hauptquantenzahl 1;Die K-Schale ist die innerste Schale und wird vor allen anderen besetzt.;K-Schale,Elektronen,Schale,Quantenzahl
        Atome und Moleküle;Was ist ein Kation?;Ein positiv geladenes Ion;Ein Kation entsteht, wenn ein Atom Elektronen abgibt.;Kation,positiv,Ion,Elektronenabgabe
        Atome und Moleküle;Was ist ein Anion?;Ein negativ geladenes Ion;Ein Anion entsteht, wenn ein Atom Elektronen aufnimmt.;Anion,negativ,Ion,Elektronenaufnahme
    """.trimIndent()

    private val BONDING = """
        Chemische Bindungen;Was ist eine ionische Bindung?;Die elektrostatische Anziehung zwischen Kation und Anion;Die ionische Bindung beruht auf der Anziehung entgegengesetzt geladener Ionen.;ionisch,Ionen,Kation,Anion,elektrostatisch
        Chemische Bindungen;Welche Bindung liegt in Natriumchlorid vor?;Eine ionische Bindung;Natrium gibt ein Elektron ab und Chlor nimmt es auf, wodurch sich die Ionen anziehen.;Natriumchlorid,NaCl,ionisch,Ionen
        Chemische Bindungen;Was ist eine kovalente Bindung?;Eine Bindung durch ein gemeinsames Elektronenpaar;Bei der kovalenten Bindung teilen sich zwei Atome ein Elektronenpaar.;kovalent,Elektronenpaar,Atom,gemeinsam
        Chemische Bindungen;Wann entsteht eine Wasserstoffbrückenbindung?;Wenn ein Wasserstoffatom an einem stark elektronegativen Atom sitzt;Die Wasserstoffbrücke verbindet diesen Wasserstoff mit einem einsamen Elektronenpaar eines anderen Atoms.;Wasserstoffbrücke,Elektronegativität,Wasser,Elektronenpaar
        Chemische Bindungen;Welche Bindung herrscht in einem Metallgitter?;Die metallische Bindung;Die metallische Bindung wird durch frei bewegliche Elektronen zwischen den Metallkationen vermittelt.;metallisch,Metallgitter,Elektronen,Kationen
        Chemische Bindungen;Wie viele kovalente Bindungen geht Kohlenstoff meistens ein?;Vier;Kohlenstoff besitzt vier Außenelektronen und bildet daher vier Bindungen.;Kohlenstoff,Bindungen,vier,Außenelektronen
        Chemische Bindungen;Was ist ein Dipolmolekül?;Ein Molekül mit dauerhafter Ladungstrennung;Ein Dipol besitzt ein positives und ein negatives Ende durch ungleiche Elektronenverteilung.;Dipol,polar,Ladungstrennung,Molekül
        Chemische Bindungen;Ist Wasser ein polares Molekül?;Ja;Wasser ist gewinkelt, wodurch die Bindungsdipole nicht aufgehoben werden.;Wasser,polar,gewinkelt,Dipol
        Chemische Bindungen;Was beschreibt die Elektronegativität?;Die Fähigkeit eines Atoms, Bindungselektronen anzuziehen;Ein hoher Wert bedeutet eine starke Anziehung von Elektronen in einer Bindung.;Elektronegativität,Bindung,Elektronen,Anziehung
        Chemische Bindungen;Welches Element besitzt die höchste Elektronegativität?;Fluor;Fluor zieht Bindungselektronen stärker an als jedes andere Element.;Fluor,Elektronegativität,höchste,Halogen
        Chemische Bindungen;Was ist eine Doppelbindung?;Eine Bindung aus zwei gemeinsamen Elektronenpaaren;Eine Doppelbindung liegt zum Beispiel zwischen zwei Sauerstoffatomen im O2 vor.;Doppelbindung,Elektronenpaare,O2,kovalent
        Chemische Bindungen;Warum leiten Metalle elektrischen Strom?;Wegen der frei beweglichen Elektronen;Die Elektronen im Metallgitter können sich unter dem Einfluss eines Feldes bewegen.;Metalle,Leitung,Elektronen,Strom
        Chemische Bindungen;Was ist eine koordinative Bindung?;Eine Bindung, bei der ein Atom beide Elektronen bereitstellt;Bei der koordinativen Bindung stammt das Elektronenpaar aus einem einsamen Paar nur eines Atoms.;koordinativ,Elektronenpaar,Donator,Akzeptor
        Chemische Bindungen;Was hält ein Ionenkristall zusammen?;Die ionische Bindung;Die regelmäßige Anordnung von Kationen und Anionen wird durch elektrostatische Anziehung stabilisiert.;Ionenkristall,ionisch,Gitter,Anziehung
        Chemische Bindungen;Was ist eine Dreifachbindung?;Eine Bindung aus drei gemeinsamen Elektronenpaaren;Eine Dreifachbindung liegt zum Beispiel im Stickstoffmolekül N2 vor.;Dreifachbindung,Elektronenpaare,Stickstoff,N2
    """.trimIndent()

    private val ACIDS = """
        Säuren und Basen;Was ist eine Säure nach Brønsted-Lowry?;Ein Protonendonator;Eine Säure gibt ein Wasserstoffion an einen anderen Stoff ab.;Säure,Bronsted,Protonendonator,H+
        Säuren und Basen;Was ist eine Base nach Brønsted-Lowry?;Ein Protonenakzeptor;Eine Base nimmt ein Wasserstoffion auf.;Base,Bronsted,Protonenakzeptor,OH-
        Säuren und Basen;Was entsteht bei einer Neutralisation?;Ein Salz und Wasser;Bei der Neutralisation reagieren Säure und Base zu Salz und Wasser.;Neutralisation,Salz,Wasser,Säure,Base
        Säuren und Basen;Wie lautet die chemische Bezeichnung für Salzsäure?;Chlorwasserstoffsäure (HCl);Salzsäure ist eine wässrige Lösung von Chlorwasserstoff.;Salzsäure,HCl,Chlorwasserstoffsäure,stark
        Säuren und Basen;Was ist die Summenformel der Schwefelsäure?;H2SO4;Schwefelsäure ist eine starke, ätzende Säure mit zwei sauren Wasserstoffatomen.;Schwefelsäure,H2SO4,stark,ätzend
        Säuren und Basen;Was ist die Summenformel der Salpetersäure?;HNO3;Salpetersäure ist eine starke Säure und ein starkes Oxidationsmittel.;Salpetersäure,HNO3,Oxidationsmittel,stark
        Säuren und Basen;Was ist Natronlauge?;Eine wässrige Lösung von Natriumhydroxid (NaOH);Natronlauge ist eine starke Base und wirkt ätzend.;Natronlauge,NaOH,Natriumhydroxid,Base
        Säuren und Basen;Was ist Kalkwasser?;Eine gesättigte Lösung von Calciumhydroxid (Ca(OH)2);Kalkwasser wird zum Nachweis von Kohlendioxid verwendet.;Kalkwasser,Calciumhydroxid,Calcium,Base
        Säuren und Basen;Was ist ein amphoteres Oxid?;Ein Oxid, das sowohl mit Säuren als auch mit Basen reagiert;Amphotere Oxide zeigen je nach Partner saures oder basisches Verhalten.;amphoteres Oxid,Säure,Base,Reaktion
        Säuren und Basen;Welches Oxid ist ein bekanntes amphoteres Oxid?;Aluminiumoxid (Al2O3);Aluminiumoxid löst sich sowohl in Salzsäure als auch in Natronlauge.;Aluminiumoxid,Al2O3,amphoter,Reaktion
        Säuren und Basen;Was ist eine starke Säure?;Eine Säure, die in Wasser vollständig ionisiert;Starke Säuren geben ihre Protonen praktisch vollständig ab.;starke Säure,Ionisation,Protonen,Wasser
        Säuren und Basen;Was ist eine schwache Säure?;Eine Säure, die in Wasser nur teilweise ionisiert;Essigsäure ist ein Beispiel für eine schwache Säure.;schwache Säure,Ionisation,Essigsäure,Gleichgewicht
        Säuren und Basen;Wie reagiert ein unedles Metall mit einer Säure?;Es entsteht ein Salz und Wasserstoff;Das Metall gibt Elektronen ab und Wasserstoffionen werden zu Wasserstoff reduziert.;Metall,Säure,Wasserstoff,Salz
        Säuren und Basen;Was ist Ammoniak in Wasser?;Eine schwache Base;Ammoniak nimmt ein Proton aus dem Wasser auf und bildet Ammonium und Hydroxid.;Ammoniak,Base,schwach,Ammonium
        Säuren und Basen;Was bedeutet ein Basenüberschuss bei der Neutralisation?;Eine verbleibend basische Lösung;Wenn mehr Base als Säure vorhanden ist, bleibt ein Überschuss an Hydroxidionen.;Überschuss,Base,Neutralisation,Hydroxid
    """.trimIndent()

    private val PH = """
        pH-Wert;Welchen pH-Wert besitzt reines Wasser bei 25 Grad Celsius?;7;Reines Wasser ist neutral, weil die H+- und OH--Konzentration gleich groß ist.;pH,Wasser,neutral,7
        pH-Wert;Was bedeutet ein pH-Wert unter 7?;Eine saure Lösung;Ein pH-Wert unter 7 zeigt eine höhere Wasserstoffionenkonzentration an.;pH,sauer,H+,Konzentration
        pH-Wert;Was bedeutet ein pH-Wert über 7?;Eine basische Lösung;Ein pH-Wert über 7 bedeutet mehr Hydroxidionen als Wasserstoffionen.;pH,basisch,alkalisch,OH-
        pH-Wert;Wie stark ändert sich die H+-Konzentration bei einer pH-Änderung um eine Einheit?;Um den Faktor 10;Der pH-Wert ist logarithmisch, jede Einheit entspricht einer Zehnerpotenz.;pH,logarithmisch,Faktor,Zehnerpotenz
        pH-Wert;Wie lautet die Definitionsgleichung des pH-Werts?;pH = -lg[H+];Der pH-Wert ist der negative dekadische Logarithmus der Wasserstoffionenkonzentration.;pH,Formel,lg,H+
        pH-Wert;Welchen pH-Wert hat eine 0,1 molare Salzsäurelösung ungefähr?;Etwa 1;Salzsäure ist stark und liefert praktisch 0,1 Mol H+ pro Liter.;pH,HCl,stark,Säure
        pH-Wert;Was ist ein pH-Indikator?;Ein Farbstoff, dessen Farbe vom pH-Wert abhängt;Indikatoren zeigen durch einen Farbumschlag den Bereich des pH-Werts an.;Indikator,Farbe,pH,Farbumschlag
        pH-Wert;Welche Farbe besitzt Lackmus in saurer Lösung?;Rot;Lackmus schlägt im sauren Bereich nach Rot um.;Lackmus,rot,sauer,Indikator
        pH-Wert;Welche Farbe besitzt Lackmus in basischer Lösung?;Blau;Lackmus schlägt im basischen Bereich nach Blau um.;Lackmus,blau,basisch,Indikator
        pH-Wert;Welche Farbe besitzt Phenolphthalein in saurer Lösung?;Farblos;Phenolphthalein ist im sauren und neutralen Bereich farblos.;Phenolphthalein,farblos,sauer,Indikator
        pH-Wert;Welche Farbe besitzt Phenolphthalein in basischer Lösung?;Rot bis Pink;Im basischen Bereich ab etwa pH 8,2 färbt sich Phenolphthalein rot.;Phenolphthalein,rot,basisch,Indikator
        pH-Wert;Was misst ein pH-Meter?;Die Wasserstoffionenaktivität der Lösung;Ein pH-Meter bestimmt den pH-Wert elektrochemisch über eine Glaselektrode.;pH-Meter,Glaselektrode,Aktivität,Messung
    """.trimIndent()

    private val EQUATIONS = """
        Reaktionsgleichungen;Was ist eine Reaktionsgleichung?;Die symbolische Darstellung einer chemischen Reaktion;Eine Reaktionsgleichung zeigt Edukte, Produkte und die stofflichen Umwandlungen.;Reaktionsgleichung,Edukte,Produkte,Symbol
        Reaktionsgleichungen;Was steht links vom Reaktionspfeil?;Die Edukte;Die Edukte sind die Ausgangsstoffe, die bei der Reaktion verbraucht werden.;Edukte,Ausgangsstoffe,links,Pfeil
        Reaktionsgleichungen;Was steht rechts vom Reaktionspfeil?;Die Produkte;Die Produkte sind die Stoffe, die bei der Reaktion entstehen.;Produkte,Ergebnis,rechts,Pfeil
        Reaktionsgleichungen;Was bedeutet ein Pluszeichen zwischen zwei Formeln?;Dass die Stoffe gemeinsam als Edukte oder Produkte auftreten;Das Pluszeichen verbindet mehrere Stoffe auf derselben Seite der Gleichung.;Pluszeichen,Edukte,Produkte,Verbindung
        Reaktionsgleichungen;Was bedeutet ein nach oben gerichteter Pfeil bei einem Produkt?;Dass ein Gas entweicht;Der Pfeil kennzeichnet einen gasförmigen, entweichenden Stoff.;Gas,Pfeil,entweicht,Produkt
        Reaktionsgleichungen;Was bedeutet ein nach unten gerichteter Pfeil bei einem Produkt?;Dass ein Niederschlag ausfällt;Der Pfeil kennzeichnet einen festen, sich abscheidenden Stoff.;Niederschlag,Pfeil,fest,Ausfällung
        Reaktionsgleichungen;Wie lautet die Gleichung für die Verbrennung von Methan?;CH4 + 2 O2 -> CO2 + 2 H2O;Methan verbrennt mit Sauerstoff zu Kohlendioxid und Wasser.;Methan,Verbrennung,CH4,Sauerstoff
        Reaktionsgleichungen;Was ist ein Katalysator?;Ein Stoff, der die Reaktionsgeschwindigkeit erhöht, ohne selbst verbraucht zu werden;Ein Katalysator senkt die Aktivierungsenergie einer Reaktion.;Katalysator,Geschwindigkeit,Aktivierungsenergie,Reaktion
        Reaktionsgleichungen;Was bedeutet ein Dreieck über dem Reaktionspfeil?;Dass die Reaktion erhitzt wird;Das Dreieck weist auf Wärmezufuhr als Reaktionsbedingung hin.;Erhitzen,Wärme,Dreieck,Bedingung
        Reaktionsgleichungen;Was ist ein Gleichgewicht in einer Reaktion?;Ein Zustand, in dem Hin- und Rückreaktion gleich schnell ablaufen;Im dynamischen Gleichgewicht ändern sich die Konzentrationen nicht mehr.;Gleichgewicht,dynamisch,Hinreaktion,Rückreaktion
        Reaktionsgleichungen;Wie lautet die Neutralisationsgleichung von Salzsäure und Natronlauge?;HCl + NaOH -> NaCl + H2O;Salzsäure und Natriumhydroxid ergeben Natriumchlorid und Wasser.;Neutralisation,HCl,NaOH,NaCl
        Reaktionsgleichungen;Was ist ein Niederschlag?;Ein fester Stoff, der aus einer Lösung ausfällt;Ein Niederschlag entsteht, wenn die Löslichkeit überschritten wird.;Niederschlag,fest,Lösung,Löslichkeit
        Reaktionsgleichungen;Was bedeutet die Angabe (aq) hinter einer Formel?;Dass der Stoff in wässriger Lösung vorliegt;(aq) steht für aqua und kennzeichnet gelöste Ionen oder Stoffe.;aq,wässrig,Lösung,Ionen
    """.trimIndent()

    private val REDOX = """
        Redoxreaktionen;Was ist Oxidation?;Die Abgabe von Elektronen;Bei der Oxidation gibt ein Stoff Elektronen ab und seine Oxidationszahl steigt.;Oxidation,Elektronenabgabe,Oxidationszahl,erhöhen
        Redoxreaktionen;Was ist Reduktion?;Die Aufnahme von Elektronen;Bei der Reduktion nimmt ein Stoff Elektronen auf und seine Oxidationszahl sinkt.;Reduktion,Elektronenaufnahme,Oxidationszahl,sinken
        Redoxreaktionen;Was ist eine Redoxreaktion?;Eine Reaktion mit gleichzeitiger Oxidation und Reduktion;Bei einer Redoxreaktion werden Elektronen von einem Stoff auf einen anderen übertragen.;Redoxreaktion,Oxidation,Reduktion,Elektronenübertragung
        Redoxreaktionen;Was ist ein Oxidationsmittel?;Der Stoff, der Elektronen aufnimmt;Das Oxidationsmittel wird dabei selbst reduziert.;Oxidationsmittel,Reduktion,Elektronen,akzeptieren
        Redoxreaktionen;Was ist ein Reduktionsmittel?;Der Stoff, der Elektronen abgibt;Das Reduktionsmittel wird dabei selbst oxidiert.;Reduktionsmittel,Oxidation,Elektronen,Donator
        Redoxreaktionen;Was ist die Oxidationszahl?;Die formale Ladung eines Atoms in einer Verbindung;Die Oxidationszahl hilft, Elektronenübertragungen zu verfolgen.;Oxidationszahl,formale Ladung,Verbindung,Rechnung
        Redoxreaktionen;Welche Oxidationszahl besitzt Sauerstoff in den meisten Verbindungen?;Minus II;Sauerstoff besitzt meist die Oxidationszahl -II, zum Beispiel in Wasser.;Sauerstoff,Oxidationszahl,Wasser,Verbindung
        Redoxreaktionen;Welche Oxidationszahl besitzt Wasserstoff in den meisten Verbindungen?;Plus I;Wasserstoff hat meist die Oxidationszahl +I, außer in Metallhydriden.;Wasserstoff,Oxidationszahl,Hydrid,Verbindung
        Redoxreaktionen;Welche Oxidationszahl besitzt ein Element im Grundzustand?;Null;Ein reines Element im Grundzustand besitzt die Oxidationszahl 0.;Element,Grundzustand,Oxidationszahl,null
        Redoxreaktionen;Was ist die Oxidationszahl von Mangan im Permanganat-Ion (MnO4-)?;Plus VII;Sauerstoff hat -II, also ergibt sich für Mangan +VII.;Mangan,Permanganat,MnO4,Oxidationszahl
        Redoxreaktionen;Was verursacht das Rosten von Eisen?;Sauerstoff und Wasser;Eisen wird durch Sauerstoff in Gegenwart von Wasser zu Eisenoxid oxidiert.;Rosten,Eisen,Sauerstoff,Wasser,Oxidation
        Redoxreaktionen;Was ist Korrosion?;Die Zerstörung eines Materials durch chemische Reaktion;Korrosion ist meist eine Oxidation eines Metalls durch die Umgebung.;Korrosion,Oxidation,Metall,Zerstörung
        Redoxreaktionen;Was läuft bei der Zellatmung redoxchemisch ab?;Glucose wird oxidiert und Sauerstoff reduziert;Bei der Zellatmung werden Elektronen von Glucose auf Sauerstoff übertragen.;Zellatmung,Glucose,Sauerstoff,Redox
    """.trimIndent()

    private val SALTS = """
        Salze;Was ist ein Salz?;Eine ionische Verbindung aus Kationen und Anionen;Salze entstehen häufig durch Neutralisation oder Reaktion eines Metalls mit einer Säure.;Salz,Ionen,Kation,Anion
        Salze;Wie heißt die chemische Verbindung NaCl?;Natriumchlorid;Natriumchlorid ist das gewöhnliche Kochsalz.;NaCl,Natriumchlorid,Kochsalz,Salz
        Salze;Was ist die Summenformel von Calciumcarbonat?;CaCO3;Calciumcarbonat ist der Hauptbestandteil von Kalkstein und Marmor.;Calciumcarbonat,CaCO3,Kalk,Marmor
        Salze;Was ist Natriumhydrogencarbonat?;NaHCO3, auch Backsoda genannt;Natriumhydrogencarbonat setzt beim Erhitzen Kohlendioxid frei.;NaHCO3,Backsoda,Salz,Kohlendioxid
        Salze;Was ist Kaliumnitrat?;KNO3, auch Salpeter genannt;Kaliumnitrat ist ein Salz der Salpetersäure und ein Düngemittel.;KNO3,Salpeter,Dünger,Nitrat
        Salze;Was ist Magnesiumsulfat?;MgSO4, bekannt als Bittersalz;Magnesiumsulfat ist ein Salz der Schwefelsäure.;MgSO4,Bittersalz,Sulfat,Salz
        Salze;Was ist Kristallwasser?;Wasser, das in einem Kristallgitter gebunden ist;Kristallwasser lässt sich beim Erhitzen oft austreiben.;Kristallwasser,Hydrat,Wasser,Kristall
        Salze;Was bedeutet das Pentahydrat bei Kupfersulfat?;Fünf Moleküle Kristallwasser pro Formeleinheit;CuSO4 mal 5 H2O enthält fünf Wassermoleküle je Kupfersulfat.;Pentahydrat,Kupfersulfat,Kristallwasser,CuSO4
        Salze;Was ist eine gesättigte Salzlösung?;Eine Lösung, in der sich kein weiteres Salz löst;Bei Sättigung stehen Auflösung und Ausfällung im Gleichgewicht.;gesättigt,Lösung,Salz,Gleichgewicht
        Salze;Was ist eine Ausfällungsreaktion?;Die Bildung eines schwer löslichen Salzes;Zwei gelöste Salze tauschen Ionen und bilden einen Niederschlag.;Ausfällung,Niederschlag,Salz,Ionen
        Salze;Was ist ein Hydrat?;Eine Verbindung mit gebundenem Wasser;Ein Hydrat enthält Wasser in seiner Kristallstruktur.;Hydrat,Wasser,Kristall,Verbindung
    """.trimIndent()

    private val MIXTURES = """
        Stoffgemische und Trennverfahren;Was ist ein Stoffgemisch?;Die Vereinigung von zwei oder mehr Stoffen;In einem Gemisch behalten die Stoffe ihre eigenen Eigenschaften.;Gemisch,Stoffe,Eigenschaften,Vereinigung
        Stoffgemische und Trennverfahren;Was ist ein homogenes Gemisch?;Ein Gemisch mit gleichmäßiger Verteilung der Stoffe;Eine Lösung ist ein homogenes Gemisch auf Teilchenebene.;homogen,Lösung,gleichmäßig,Gemisch
        Stoffgemische und Trennverfahren;Was ist ein heterogenes Gemisch?;Ein Gemisch mit ungleichmäßiger Verteilung;Sand in Wasser ist ein Beispiel für ein heterogenes Gemisch.;heterogen,ungleichmäßig,Sand,Wasser
        Stoffgemische und Trennverfahren;Was ist eine Lösung?;Ein homogenes Gemisch aus Lösungsmittel und Gelöstem;Das Lösungsmittel nimmt den gelösten Stoff gleichmäßig auf.;Lösung,Lösungsmittel,Gelöstes,homogen
        Stoffgemische und Trennverfahren;Was ist Filtration?;Die Trennung von Feststoff und Flüssigkeit durch ein Filter;Der Filter hält den Feststoff zurück, während die Flüssigkeit durchläuft.;Filtration,Filter,Feststoff,Flüssigkeit
        Stoffgemische und Trennverfahren;Was ist Destillation?;Die Trennung von Stoffen nach unterschiedlichen Siedepunkten;Bei der Destillation wird eine Flüssigkeit verdampft und der Dampf wieder kondensiert.;Destillation,Siedepunkt,verdampfen,kondensieren
        Stoffgemische und Trennverfahren;Was ist Chromatographie?;Ein Trennverfahren aufgrund unterschiedlicher Verteilung zwischen zwei Phasen;Die Stoffe wandern unterschiedlich schnell durch eine stationäre Phase.;Chromatographie,Phase,Trennung,Laufmittel
        Stoffgemische und Trennverfahren;Was ist Extraktion?;Die Überführung eines Stoffes in ein anderes Lösungsmittel;Die Extraktion nutzt unterschiedliche Löslichkeiten in zwei nicht mischbaren Phasen.;Extraktion,Löslichkeit,Lösungsmittel,Phase
        Stoffgemische und Trennverfahren;Was ist Kristallisation?;Die Gewinnung eines festen Stoffes aus einer Lösung;Beim Abkühlen oder Verdunsten bildet der gelöste Stoff Kristalle.;Kristallisation,Kristalle,Lösung,Abkühlen
        Stoffgemische und Trennverfahren;Was ist Zentrifugieren?;Die Trennung von Bestandteilen durch Fliehkraft;In der Zentrifuge sinken dichtere Teilchen schneller nach unten.;Zentrifuge,Fliehkraft,Trennung,Dichte
        Stoffgemische und Trennverfahren;Was ist Dekantieren?;Das vorsichtige Abgießen einer Flüssigkeit vom Bodensatz;Das Dekantieren trennt eine klare Flüssigkeit von einem abgesetzten Feststoff.;dekantieren,abgießen,Bodensatz,Trennung
        Stoffgemische und Trennverfahren;Wie trennt man Eisenpulver von Sand?;Mit einem Magneten;Eisen ist ferromagnetisch, Sand hingegen nicht.;Magnet,Eisen,Sand,Trennung
        Stoffgemische und Trennverfahren;Was ist ein Kolloid?;Ein feindisperses Gemisch mit Teilchen zwischen 1 und 1000 Nanometern;Kolloidale Teilchen setzen sich nicht schnell ab.;Kolloid,feindispers,Teilchen,Gemisch
    """.trimIndent()

    private val ORGANIC_A = """
        Organische Chemie;Was sind Alkane?;Gesättigte Kohlenwasserstoffe mit nur Einfachbindungen;Alkane enthalten ausschließlich Kohlenstoff, Wasserstoff und Einfachbindungen.;Alkane,Kohlenwasserstoffe,gesättigt,Einfachbindung
        Organische Chemie;Wie lautet die Summenformel der Alkane?;CnH2n+2;Jedes Alkan folgt der allgemeinen Formel CnH2n+2.;Alkane,Summenformel,Formel,gesättigt
        Organische Chemie;Was ist Methan?;CH4, das einfachste Alkan;Methan besteht aus einem Kohlenstoffatom und vier Wasserstoffatomen.;Methan,CH4,Alkan,einfachste
        Organische Chemie;Was ist Ethan?;C2H6;Ethan ist ein Alkan mit zwei Kohlenstoffatomen.;Ethan,C2H6,Alkan,Kohlenstoff
        Organische Chemie;Was ist Propan?;C3H8;Propan ist ein Alkan mit drei Kohlenstoffatomen.;Propan,C3H8,Alkan,Gas
        Organische Chemie;Was ist Butan?;C4H10;Butan ist ein Alkan mit vier Kohlenstoffatomen.;Butan,C4H10,Alkan,Gas
        Organische Chemie;Was sind Alkene?;Kohlenwasserstoffe mit mindestens einer Kohlenstoff-Doppelbindung;Alkene sind ungesättigt und reagieren daher leicht.;Alkene,Doppelbindung,ungesättigt,Kohlenwasserstoffe
        Organische Chemie;Wie lautet die Summenformel der Alkene mit einer Doppelbindung?;CnH2n;Einfach ungesättigte Alkene folgen der Formel CnH2n.;Alkene,Summenformel,Formel,Doppelbindung
        Organische Chemie;Was ist Ethen?;C2H4, auch Ethylen genannt;Ethen ist das einfachste Alken und ein Pflanzenhormon.;Ethen,C2H4,Ethylen,Alken
        Organische Chemie;Was sind Alkine?;Kohlenwasserstoffe mit mindestens einer Dreifachbindung;Alkine sind stark ungesättigt.;Alkine,Dreifachbindung,ungesättigt,Kohlenwasserstoffe
        Organische Chemie;Was ist Ethin?;C2H2, auch Acetylen genannt;Ethin ist das einfachste Alkin und wird zum Schweißen verwendet.;Ethin,C2H2,Acetylen,Alkin
        Organische Chemie;Was ist eine funktionelle Gruppe?;Eine Atomgruppe, die die chemischen Eigenschaften eines Moleküls bestimmt;Die funktionelle Gruppe bestimmt die Reaktivität einer Verbindung.;funktionelle Gruppe,Eigenschaften,Reaktivität,Molekül
        Organische Chemie;Welche funktionelle Gruppe kennzeichnet Alkohole?;Die Hydroxygruppe (-OH);Alkohole besitzen eine oder mehrere OH-Gruppen.;Alkohole,Hydroxygruppe,OH,Gruppe
        Organische Chemie;Was ist Ethanol?;C2H5OH, auch Ethylalkohol genannt;Ethanol entsteht bei der Gärung von Zucker.;Ethanol,C2H5OH,Alkohol,Gärung
        Organische Chemie;Was ist Methanol?;CH3OH, auch Methylalkohol genannt;Methanol ist der einfachste Alkohol und giftig.;Methanol,CH3OH,Alkohol,giftig
        Organische Chemie;Was ist Glycerin?;Propan-1,2,3-triol;Glycerin besitzt drei Hydroxygruppen und ist Bestandteil von Fetten.;Glycerin,Triol,OH,Fette
        Organische Chemie;Welche funktionelle Gruppe kennzeichnet Carbonsäuren?;Die Carboxylgruppe (-COOH);Carbonsäuren sind durch die COOH-Gruppe sauer.;Carbonsäuren,Carboxylgruppe,COOH,sauer
        Organische Chemie;Was ist Essigsäure?;CH3COOH, auch Ethansäure genannt;Essigsäure ist eine schwache organische Säure und Bestandteil des Essigs.;Essigsäure,CH3COOH,Ethansäure,schwach
        Organische Chemie;Was ist Ameisensäure?;HCOOH, auch Methansäure genannt;Ameisensäure ist die einfachste Carbonsäure.;Ameisensäure,HCOOH,Methansäure,Carbonsäure
        Organische Chemie;Was sind Ester?;Verbindungen aus einer Carbonsäure und einem Alkohol;Ester entstehen durch Veresterung unter Wasserabspaltung.;Ester,Veresterung,Carbonsäure,Alkohol
        Organische Chemie;Was ist Essigsäureethylester?;Ethylacetat;Essigsäureethylester ist ein Ester mit fruchtigem Geruch.;Ethylacetat,Ester,Essigsäure,Ethanol
    """.trimIndent()

    private val ORGANIC_B = """
        Organische Chemie;Was sind Amine?;Ammoniakderivate mit einem oder mehreren organischen Resten;Amine sind organische Basen.;Amine,Ammoniak,organisch,Basen
        Organische Chemie;Was ist Methylamin?;CH3NH2;Methylamin ist ein einfaches primäres Amin.;Methylamin,CH3NH2,Amin,primär
        Organische Chemie;Was sind Kohlenhydrate?;Polyhydroxyaldehyde oder Polyhydroxyketone;Kohlenhydrate bestehen aus Kohlenstoff, Wasserstoff und Sauerstoff.;Kohlenhydrate,Zucker,Polyhydroxyaldehyde,Sauerstoff
        Organische Chemie;Was ist Glucose?;C6H12O6, auch Traubenzucker genannt;Glucose ist ein einfacher Zucker und ein wichtiger Energielieferant.;Glucose,C6H12O6,Traubenzucker,Zucker
        Organische Chemie;Was ist Saccharose?;C12H22O11, auch Haushaltszucker genannt;Saccharose ist ein Disaccharid aus Glucose und Fructose.;Saccharose,Haushaltszucker,Disaccharid,Fructose
        Organische Chemie;Was ist Stärke?;Ein Polysaccharid aus Glucoseeinheiten;Stärke ist ein Speicherkohlenhydrat der Pflanzen.;Stärke,Polysaccharid,Glucose,Speicher
        Organische Chemie;Was ist Cellulose?;Ein Polysaccharid aus beta-verknüpften Glucoseeinheiten;Cellulose ist ein Gerüststoff in Pflanzenzellen.;Cellulose,Polysaccharid,Glucose,beta
        Organische Chemie;Was sind Proteine?;Biopolymere aus Aminosäuren;Proteine bestehen aus einer oder mehreren Polypeptidketten.;Proteine,Aminosäuren,Polypeptid,Eiweiß
        Organische Chemie;Was ist eine Aminosäure?;Eine Verbindung mit Amino- und Carboxylgruppe;Aminosäuren sind die Bausteine der Proteine.;Aminosäure,Aminogruppe,Carboxylgruppe,Baustein
        Organische Chemie;Was ist eine Peptidbindung?;Die Amidbindung zwischen zwei Aminosäuren;Die Peptidbindung entsteht unter Wasserabspaltung.;Peptidbindung,Amidbindung,Aminosäuren,Wasserabspaltung
        Organische Chemie;Was sind Fette?;Triglyceride aus Glycerin und Fettsäuren;Fette sind Ester des Glycerins mit langkettigen Carbonsäuren.;Fette,Triglyceride,Glycerin,Fettsäuren
        Organische Chemie;Was ist eine Fettsäure?;Eine langkettige Carbonsäure;Fettsäuren können gesättigt oder ungesättigt sein.;Fettsäure,Carbonsäure,Kette,ungesättigt
        Organische Chemie;Was ist ein Aldehyd?;Eine Verbindung mit einer -CHO-Gruppe;Aldehyde entstehen oft durch Oxidation primärer Alkohole.;Aldehyd,CHO,Oxidation,Alkohol
        Organische Chemie;Was ist Acetaldehyd?;CH3CHO, auch Ethanal genannt;Acetaldehyd ist das einfachste Aldehyd.;Acetaldehyd,Ethanal,Aldehyd,CH3CHO
        Organische Chemie;Was ist Aceton?;CH3COCH3, auch Propanon genannt;Aceton ist das einfachste Keton und ein gutes Lösungsmittel.;Aceton,Propanon,Keton,Lösungsmittel
        Organische Chemie;Was ist Benzol?;C6H6;Benzol ist ein aromatischer Kohlenwasserstoff mit einem sechsgliedrigen Ring.;Benzol,C6H6,aromatisch,Ring
        Organische Chemie;Was ist Toluol?;Methylbenzol;Toluol ist Benzol mit einer Methylgruppe.;Toluol,Methylbenzol,Benzol,aromatisch
        Organische Chemie;Was ist Polymerisation?;Die Verkettung von Monomeren zu einem Polymer;Bei der Polymerisation entstehen lange Molekülketten.;Polymerisation,Monomer,Polymer,Kette
        Organische Chemie;Was ist Polyethylen?;Ein Polymer aus Ethen;Polyethylen entsteht durch Addition von Ethenmolekülen.;Polyethylen,Ethen,Polymer,Kunststoff
        Organische Chemie;Was ist PVC?;Polyvinylchlorid;PVC entsteht durch Polymerisation von Vinylchlorid.;PVC,Polyvinylchlorid,Vinylchlorid,Kunststoff
        Organische Chemie;Was ist Verseifung?;Die basische Hydrolyse eines Esters;Bei der Verseifung entstehen Alkohol und ein Carbonsäuresalz.;Verseifung,Ester,Hydrolyse,Base
    """.trimIndent()

    private val FORMULAS = """
        Chemische Formeln;Was bedeutet die Formel H2O?;Zwei Wasserstoffatome und ein Sauerstoffatom;Der Index 2 gibt die Anzahl der Wasserstoffatome im Wassermolekül an.;H2O,Wasser,Index,Atome
        Chemische Formeln;Was gibt der Index in einer chemischen Formel an?;Die Anzahl der Atome des direkt davor stehenden Elements;Ein Index ohne Klammern bezieht sich nur auf das vorangegangene Atomsymbol.;Index,Atome,Formel,Symbol
        Chemische Formeln;Was ist eine Summenformel?;Die Angabe der Atomarten und ihrer Anzahl in einer Verbindung;Die Summenformel beschreibt die Zusammensetzung ohne Bindungen.;Summenformel,Atome,Zusammensetzung,Formel
        Chemische Formeln;Was ist eine Strukturformel?;Eine Darstellung, die die Bindungen zwischen Atomen zeigt;Die Strukturformel gibt die räumliche Verbindung der Atome wieder.;Strukturformel,Bindungen,Atome,Darstellung
        Chemische Formeln;Wie lautet die Formel des Sulfat-Ions?;SO4^2-;Das Sulfat-Ion besteht aus einem Schwefel- und vier Sauerstoffatomen mit zwei Ladungen.;Sulfat,SO4,Ion,Ladung
        Chemische Formeln;Wie lautet die Formel des Carbonat-Ions?;CO3^2-;Das Carbonat-Ion enthält ein Kohlenstoff- und drei Sauerstoffatome.;Carbonat,CO3,Ion,Kohlenstoff
        Chemische Formeln;Wie lautet die Formel des Ammonium-Ions?;NH4^+;Das Ammonium-Ion entsteht durch Aufnahme eines Protons durch Ammoniak.;Ammonium,NH4,Ion,Ammoniak
        Chemische Formeln;Wie lautet die Formel des Hydroxid-Ions?;OH^-;Das Hydroxid-Ion besteht aus Sauerstoff und Wasserstoff und trägt eine negative Ladung.;Hydroxid,OH,Ion,Base
        Chemische Formeln;Was ist die Summenformel von Wasserstoffperoxid?;H2O2;Wasserstoffperoxid besitzt zwei Sauerstoffatome in einer O-O-Bindung.;H2O2,Peroxid,Wasserstoff,Sauerstoff
        Chemische Formeln;Was ist die Summenformel von Kohlendioxid?;CO2;Kohlendioxid besteht aus einem Kohlenstoff- und zwei Sauerstoffatomen.;CO2,Kohlendioxid,Treibhausgas,Formel
        Chemische Formeln;Was bedeutet ein Klammernindex wie (OH)2?;Dass die gesamte Gruppe in der Klammer zweimal vorkommt;Der Index nach einer Klammer multipliziert alle Atome in der Klammer.;Klammer,Index,OH,Formel
    """.trimIndent()

    private val ELECTRO = """
        Elektrochemie;Was ist ein galvanisches Element?;Eine Zelle, die chemische Energie in elektrische Energie umwandelt;Ein galvanisches Element nutzt eine freiwillige Redoxreaktion.;galvanisch,Zelle,Redox,Energie
        Elektrochemie;Was ist eine Elektrode?;Ein leitender Körper, über den Elektronen in oder aus der Zelle fließen;Elektroden verbinden den elektronenleitenden mit dem ionenleitenden Teil.;Elektrode,Leiter,Elektronen,Zelle
        Elektrochemie;Was ist die Anode?;Die Elektrode, an der Oxidation stattfindet;An der Anode geben Teilchen Elektronen ab.;Anode,Oxidation,Elektronen,Elektrode
        Elektrochemie;Was ist die Kathode?;Die Elektrode, an der Reduktion stattfindet;An der Kathode nehmen Teilchen Elektronen auf.;Kathode,Reduktion,Elektronen,Elektrode
        Elektrochemie;Was ist ein Elektrolyt?;Eine ionenleitende Lösung oder Schmelze;Der Elektrolyt enthält frei bewegliche Ionen.;Elektrolyt,Ionen,Leitung,Lösung
        Elektrochemie;Was ist eine Batterie?;Eine oder mehrere galvanische Zellen in einem Gehäuse;Eine Batterie liefert eine bestimmte Spannung und Kapazität.;Batterie,Zelle,Spannung,Energie
        Elektrochemie;Was ist ein Akkumulator?;Eine wiederaufladbare galvanische Zelle;Ein Akkumulator kann durch externe Stromzufuhr wieder geladen werden.;Akkumulator,wiederaufladbar,Zelle,Strom
        Elektrochemie;Was ist ein Standardpotential?;Das Potential einer Halbzelle unter Standardbedingungen;Das Standardpotential wird gegen die Wasserstoffelektrode gemessen.;Standardpotential,Halbzelle,Wasserstoffelektrode,Spannung
        Elektrochemie;Was ist Elektrolyse?;Eine chemische Reaktion, die durch elektrischen Strom erzwungen wird;Bei der Elektrolyse läuft eine nicht freiwillige Redoxreaktion ab.;Elektrolyse,Strom,Redox,erzwungen
        Elektrochemie;Was entsteht bei der Elektrolyse von Wasser?;Wasserstoff und Sauerstoff;An der Kathode entsteht Wasserstoff, an der Anode Sauerstoff.;Elektrolyse,Wasser,H2,O2
        Elektrochemie;Was ist eine Salzbrücke?;Die ionenleitende Verbindung zwischen zwei Halbzellen;Die Salzbrücke hält die Ladung durch Ionenwanderung ausgeglichen.;Salzbrücke,Ionen,Halbzelle,Verbindung
        Elektrochemie;Was ist eine Opferanode?;Ein unedleres Metall, das zum Schutz eines anderen Metalls oxidiert wird;Die Opferanode wird statt des geschützten Metalls korrodiert.;Opferanode,Korrosion,Schutz,Oxidation
    """.trimIndent()

    private val STATES = """
        Aggregatzustände;Welche drei klassischen Aggregatzustände gibt es?;Fest, flüssig und gasförmig;Diese Zustände unterscheiden sich in Form und Volumen.;Aggregatzustand,fest,flüssig,gasförmig
        Aggregatzustände;Was ist der Schmelzpunkt?;Die Temperatur, bei der ein Feststoff flüssig wird;Beim Schmelzpunkt koexistieren feste und flüssige Phase.;Schmelzpunkt,schmelzen,fest,flüssig
        Aggregatzustände;Was ist der Siedepunkt?;Die Temperatur, bei der der Dampfdruck dem Umgebungsdruck entspricht;Beim Siedepunkt verdampft die Flüssigkeit im ganzen Volumen.;Siedepunkt,Dampfdruck,verdampfen,Flüssigkeit
        Aggregatzustände;Was ist Sublimation?;Der direkte Übergang von fest zu gasförmig;Beim Sublimieren wird die flüssige Phase übersprungen.;Sublimation,fest,gasförmig,Übergang
        Aggregatzustände;Was ist Desublimation?;Der direkte Übergang von gasförmig zu fest;Desublimation ist das Gegenteil der Sublimation.;Desublimation,gasförmig,fest,Resublimation
        Aggregatzustände;Was ist Kondensation?;Der Übergang von gasförmig zu flüssig;Kondensation tritt beim Abkühlen eines Dampfes ein.;Kondensation,Dampf,flüssig,Abkühlen
        Aggregatzustände;Was ist Verdampfung?;Der Übergang von flüssig zu gasförmig;Verdampfung kann an der Oberfläche oder beim Sieden erfolgen.;Verdampfung,flüssig,gasförmig,Sieden
        Aggregatzustände;Was ist Plasma?;Ein ionisiertes Gas;Plasma besteht aus freien Elektronen und positiven Ionen.;Plasma,ionisiert,Gas,Ionen
        Aggregatzustände;Was ist der Tripelpunkt?;Der Punkt, an dem feste, flüssige und gasförmige Phase koexistieren;Am Tripelpunkt sind Temperatur und Druck eindeutig festgelegt.;Tripelpunkt,Phasen,koexistieren,Druck
        Aggregatzustände;Was ist Schmelzwärme?;Die Wärmemenge, die ein Stoff beim Schmelzen aufnimmt;Die Schmelzwärme wird ohne Temperaturänderung aufgenommen.;Schmelzwärme,Wärme,schmelzen,Energie
        Aggregatzustände;Warum nimmt ein Gas den ganzen Raum ein?;Weil sich seine Teilchen frei und weit bewegen;Gasteilchen haben nur schwache Wechselwirkungen.;Gas,Teilchen,Bewegung,Raum
        Aggregatzustände;Was entsteht beim Erhitzen von festem Iod?;Ioddampf;Iod sublimiert beim Erhitzen direkt in den gasförmigen Zustand.;Iod,Sublimation,Dampf,fest
    """.trimIndent()

    private val SAFETY = """
        Laborsicherheit;Welche Schutzbrille gehört im Labor zur Grundausstattung?;Eine Schutzbrille mit Seitenschutz;Die Brille schützt die Augen vor Spritzern und Splittern.;Schutzbrille,Augen,Spritzer,Sicherheit
        Laborsicherheit;Was ist bei einem Säureunfall auf der Haut zu tun?;Sofort mit viel Wasser spülen;Die Säure muss unverzüglich verdünnt und entfernt werden.;Säure,Haut,Wasser,spülen
        Laborsicherheit;Wie sollte man chemische Stoffe riechen?;Nur durch vorsichtiges Wedeln mit der Hand;Dadurch gelangt nur eine geringe Menge Dampf zur Nase.;riechen,Wedeln,Dampf,Sicherheit
        Laborsicherheit;Warum darf man nicht direkt aus einem Gefäß riechen?;Weil ätzende oder giftige Dämpfe die Atemwege schädigen können;Das vorsichtige Wedeln begrenzt die aufgenommene Dampfmenge.;Dämpfe,giftig,ätzend,Atemwege
        Laborsicherheit;Was ist ein Abzug?;Ein Arbeitsplatz mit Absaugung für schädliche Dämpfe;Der Abzug leitet gefährliche Gase nach außen.;Abzug,Absaugung,Dämpfe,Arbeitsplatz
        Laborsicherheit;Wie erhitzt man ein Reagenzglas sicher?;Mit der Öffnung von Personen wegzeigen;Die Öffnung darf nie auf einen selbst oder andere gerichtet sein.;Reagenzglas,erhitzen,Öffnung,Sicherheit
        Laborsicherheit;Womit greift man heiße Tiegel an?;Mit einer Tiegelzange;Die Zange schützt die Hand vor Verbrennungen.;Tiegelzange,heiß,Verbrennung,Greifen
        Laborsicherheit;Wohin gehören Chemikalienreste?;In den gekennzeichneten Chemikalienabfall;Chemikalien dürfen nicht einfach in den Hausmüll gegeben werden.;Abfall,Chemikalien,entsorgen,Behälter
        Laborsicherheit;Was bedeutet das Gefahrensymbol für ätzend?;Dass der Stoff Haut und Metall angreift;Das Symbol zeigt zwei Reagenzgläser, die eine Hand und ein Metallstück angreifen.;ätzend,Gefahrensymbol,Haut,Metall
        Laborsicherheit;Was bedeutet das Flammensymbol auf einem Gefahrsetikett?;Dass der Stoff leicht entzündbar ist;Das Symbol warnt vor Brand- und Explosionsgefahr.;Flamme,entzündbar,Brand,Gefahrensymbol
        Laborsicherheit;Wie muss Natrium im Labor gelagert werden?;Unter Mineralöl und trocken;Natrium reagiert heftig mit Wasser und muss davon getrennt werden.;Natrium,Mineralöl,Wasser,Lagerung
        Laborsicherheit;Was ist bei einem Laborbrand zuerst zu tun?;Den Brand melden und die Gefahrenzone verlassen;Danach wird mit einem geeigneten Löschmittel gelöscht.;Brand,melden,Löschmittel,Sicherheit
        Laborsicherheit;Warum trägt man im Labor Schutzhandschuhe?;Zum Schutz der Haut vor gefährlichen Stoffen;Handschuhe verhindern direkten Kontakt mit ätzenden oder giftigen Chemikalien.;Handschuhe,Haut,Schutz,Kontakt
        Laborsicherheit;Was ist das GHS-System?;Ein weltweit harmonisiertes System zur Einstufung gefährlicher Stoffe;Das GHS-System regelt Gefahrensymbole, Signalwörter und Hinweise.;GHS,Einstufung,Gefahrensymbol,Signalwort
    """.trimIndent()

    private val MOLE = """
        Mol und Konzentration;Was ist die Einheit Mol?;Die Basiseinheit der Stoffmenge im SI-System;Ein Mol enthält so viele Teilchen wie 12 Gramm Kohlenstoff-12 Atome.;Mol,Stoffmenge,SI,Einheit
        Mol und Konzentration;Wie viele Teilchen enthält ein Mol?;6,022e23 Teilchen;Die Avogadro-Konstante gibt die Teilchenzahl pro Mol an.;Avogadro,Teilchen,Mol,Zahl
        Mol und Konzentration;Was ist die molare Masse?;Die Masse eines Stoffes pro Mol in Gramm pro Mol;Die molare Masse ergibt sich aus den Atommassen der Formel.;molare Masse,Mol,Gramm,Atommasse
        Mol und Konzentration;Wie berechnet man die Stoffmenge aus Masse und molarer Masse?;n = m / M;Die Stoffmenge n ergibt sich aus Masse m und molarer Masse M.;Stoffmenge,Masse,Formel,Rechnung
        Mol und Konzentration;Wie berechnet man die Stoffmengenkonzentration?;c = n / V;Die Konzentration ist die Stoffmenge geteilt durch das Volumen.;Konzentration,Volumen,Stoffmenge,Formel
        Mol und Konzentration;Welche Einheit besitzt die Stoffmengenkonzentration?;Mol pro Liter;Die übliche Einheit ist mol/L.;mol/L,Einheit,Konzentration,Liter
        Mol und Konzentration;Wie lautet die Verdünnungsgleichung?;c1 * V1 = c2 * V2;Beim Verdünnen bleibt die Stoffmenge konstant.;Verdünnung,Formel,Volumen,Konzentration
        Mol und Konzentration;Was geschieht beim Verdünnen einer Lösung?;Die Konzentration sinkt bei gleichbleibender Stoffmenge;Es wird nur Lösungsmittel hinzugefügt.;Verdünnen,Konzentration,Lösungsmittel,Stoffmenge
        Mol und Konzentration;Wie groß ist das Molvolumen eines idealen Gases bei Normbedingungen?;Etwa 22,4 Liter pro Mol;Bei 0 Grad Celsius und 1,013 bar nimmt ein Mol Gas dieses Volumen ein.;Molvolumen,Gas,Normbedingungen,Liter
        Mol und Konzentration;Was ist die molare Masse von Wasser?;18 Gramm pro Mol;Wasser besteht aus zwei Wasserstoff- und einem Sauerstoffatom.;Wasser,Masse,Gramm,Atome
        Mol und Konzentration;Was ist die Massenkonzentration?;Die Masse des gelösten Stoffes pro Volumen der Lösung;Sie wird meist in Gramm pro Liter angegeben.;Massenkonzentration,Masse,Volumen,Lösung
        Mol und Konzentration;Was bedeutet eine 1-molare Lösung?;Ein Mol Gelöstes pro Liter Lösung;Die Konzentration einer 1-molaren Lösung beträgt 1 mol/L.;molar,Konzentration,Lösung,Liter
        Mol und Konzentration;Wie berechnet man die Teilchenzahl aus der Stoffmenge?;N = n * N_A;Die Teilchenzahl ist das Produkt aus Stoffmenge und Avogadro-Konstante.;Teilchenzahl,Stoffmenge,Avogadro,Formel
        Mol und Konzentration;Was ist der Referenzzustand in der Thermodynamik?;Ein Druck von 1 bar und eine Temperatur von 25 Grad Celsius;Unter diesen Bedingungen werden Standardgrößen wie das Standardpotential definiert.;Standardzustand,Druck,Temperatur,Thermodynamik
    """.trimIndent()


    fun populate(c: FactCollector) {
        for (line in ELEMENTS.lines()) {
            if (line.isBlank()) continue
            val parts = line.split(';')
            if (parts.size < 3) continue
            val number = parts[0].trim()
            val symbol = parts[1].trim()
            val name = parts[2].trim()
            c.add(
                Subject.CHEMISTRY,
                "Periodensystem",
                "Was ist das Elementsymbol für $name?",
                symbol,
                "Das Elementsymbol für $name lautet $symbol; die Ordnungszahl $number gibt die Anzahl der Protonen im Atomkern an.",
                listOf(name, symbol, "Elementsymbol", "Ordnungszahl", "chemisches Symbol", "Kurzzeichen")
            )
            c.add(
                Subject.CHEMISTRY,
                "Periodensystem",
                "Wie viele Protonen hat ein $name-Atom?",
                number,
                "Ein $name-Atom besitzt $number Protonen im Atomkern, weil die Ordnungszahl $number genau dieser Protonenzahl entspricht.",
                listOf(name, symbol, "Protonen", "Ordnungszahl", "Atomkern", "Kernladungszahl")
            )
        }
        addRows(c, ATOMS)
        addRows(c, BONDING)
        addRows(c, ACIDS)
        addRows(c, PH)
        addRows(c, EQUATIONS)
        addRows(c, REDOX)
        addRows(c, SALTS)
        addRows(c, MIXTURES)
        addRows(c, ORGANIC_A)
        addRows(c, ORGANIC_B)
        addRows(c, FORMULAS)
        addRows(c, ELECTRO)
        addRows(c, STATES)
        addRows(c, SAFETY)
        addRows(c, MOLE)
    }
}
