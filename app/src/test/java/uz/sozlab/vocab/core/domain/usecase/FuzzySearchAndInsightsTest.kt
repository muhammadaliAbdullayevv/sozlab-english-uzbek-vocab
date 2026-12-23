package uz.sozlab.vocab.core.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.domain.model.Word
import uz.sozlab.vocab.core.domain.model.WordListEntry

class FuzzySearchAndInsightsTest {

    @Test
    fun fuzzyMatcher_correctsEnglishAndUzbekTypos() {
        val candidates = listOf(
            WordListEntry(1L, "ability", "qobiliyat", false),
            WordListEntry(2L, "accommodate", "joylashtirmoq", false),
            WordListEntry(3L, "responsible", "mas'uliyatli", false),
            WordListEntry(4L, "environment", "atrof-muhit", false)
        )

        val enMatches = FuzzySearchMatcher.findBestMatches("abillity", candidates)
        assertTrue(enMatches.isNotEmpty())
        assertEquals("ability", enMatches.first().english)

        val uzMatches = FuzzySearchMatcher.findBestMatches("qobilyat", candidates)
        assertTrue(uzMatches.isNotEmpty())
        assertEquals("ability", uzMatches.first().english)
    }

    @Test
    fun wordInsights_extractsIrregularFormsAndCollocations() {
        val goWord = Word(
            1L, "go", "bormoq", "", "/ɡoʊ/", "/ɡəʊ/",
            PartOfSpeech.VERB, CefrLevel.A1, 1, "", "", "", ""
        )
        val goInsights = WordInsightsHelper.extractInsights(goWord)
        assertNotNull(goInsights.formsLabel)
        assertTrue(goInsights.formsLabel!!.contains("went"))
        assertTrue(goInsights.formsLabel!!.contains("gone"))

        val abilityWord = Word(
            2L, "ability", "qobiliyat", "", "", "",
            PartOfSpeech.NOUN, CefrLevel.A2, 2, "", "", "", ""
        )
        val abilityInsights = WordInsightsHelper.extractInsights(abilityWord)
        assertEquals("singular: ability · plural: abilities", abilityInsights.formsLabel)
        assertTrue(abilityInsights.collocations.any { it.contains("ability to") })
    }
}
