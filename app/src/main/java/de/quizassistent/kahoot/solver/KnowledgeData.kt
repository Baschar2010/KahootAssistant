package de.quizassistent.kahoot.solver

/**
 * Zentraler, vollständig offline gebündelter Wissensbestand.
 * Die Daten werden einmalig und deterministisch beim ersten Zugriff erzeugt.
 */
object KnowledgeData {

    val all: List<KnowledgeFact> by lazy {
        FactCollector.reset()
        GermanFacts.populate(FactCollector)
        ChemistryFacts.populate(FactCollector)
        BiologyFacts.populate(FactCollector)
        GeneralFacts.populate(FactCollector)
        AdditionalFacts.populate(FactCollector)
        Grade10EconomicsTechFacts.populate(FactCollector)
        Grade10LanguagesEthicsFacts.populate(FactCollector)
        Grade10HumanitiesFacts.populate(FactCollector)
        Grade10GermanMathFacts.populate(FactCollector)
        Grade10ScienceFacts.populate(FactCollector)
        Grade10EnglishFacts.populate(FactCollector)
        FactCollector.all.toList()
    }
}
