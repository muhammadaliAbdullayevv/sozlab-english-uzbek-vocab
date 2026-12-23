package uz.sozlab.vocab.core.domain.usecase

import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.domain.model.Word

data class WordInsights(
    val formsLabel: String? = null,
    val collocations: List<String> = emptyList()
)

/**
 * Generates irregular/inflected word forms and common English collocations offline.
 */
object WordInsightsHelper {

    private val irregularVerbs: Map<String, Triple<String, String, String>> = mapOf(
        "arise" to Triple("arose", "arisen", "arising"),
        "awake" to Triple("awoke", "awoken", "awaking"),
        "be" to Triple("was / were", "been", "being"),
        "bear" to Triple("bore", "borne", "bearing"),
        "beat" to Triple("beat", "beaten", "beating"),
        "become" to Triple("became", "become", "becoming"),
        "begin" to Triple("began", "begun", "beginning"),
        "bend" to Triple("bent", "bent", "bending"),
        "bet" to Triple("bet", "bet", "betting"),
        "bind" to Triple("bound", "bound", "binding"),
        "bite" to Triple("bit", "bitten", "biting"),
        "bleed" to Triple("bled", "bled", "bleeding"),
        "blow" to Triple("blew", "blown", "blowing"),
        "break" to Triple("broke", "broken", "breaking"),
        "bring" to Triple("brought", "brought", "bringing"),
        "build" to Triple("built", "built", "building"),
        "burn" to Triple("burnt / burned", "burnt / burned", "burning"),
        "buy" to Triple("bought", "bought", "buying"),
        "catch" to Triple("caught", "caught", "catching"),
        "choose" to Triple("chose", "chosen", "choosing"),
        "come" to Triple("came", "come", "coming"),
        "cost" to Triple("cost", "cost", "costing"),
        "cut" to Triple("cut", "cut", "cutting"),
        "deal" to Triple("dealt", "dealt", "dealing"),
        "dig" to Triple("dug", "dug", "digging"),
        "do" to Triple("did", "done", "doing"),
        "draw" to Triple("drew", "drawn", "drawing"),
        "dream" to Triple("dreamt / dreamed", "dreamt / dreamed", "dreaming"),
        "drink" to Triple("drank", "drunk", "drinking"),
        "drive" to Triple("drove", "driven", "driving"),
        "eat" to Triple("ate", "eaten", "eating"),
        "fall" to Triple("fell", "fallen", "falling"),
        "feed" to Triple("fed", "fed", "feeding"),
        "feel" to Triple("felt", "felt", "feeling"),
        "fight" to Triple("fought", "fought", "fighting"),
        "find" to Triple("found", "found", "finding"),
        "fly" to Triple("flew", "flown", "flying"),
        "forbid" to Triple("forbade", "forbidden", "forbidding"),
        "forget" to Triple("forgot", "forgotten", "forgetting"),
        "forgive" to Triple("forgave", "forgiven", "forgiving"),
        "freeze" to Triple("froze", "frozen", "freezing"),
        "get" to Triple("got", "got / gotten", "getting"),
        "give" to Triple("gave", "given", "giving"),
        "go" to Triple("went", "gone", "going"),
        "grow" to Triple("grew", "grown", "growing"),
        "hang" to Triple("hung", "hung", "hanging"),
        "have" to Triple("had", "had", "having"),
        "hear" to Triple("heard", "heard", "hearing"),
        "hide" to Triple("hid", "hidden", "hiding"),
        "hit" to Triple("hit", "hit", "hitting"),
        "hold" to Triple("held", "held", "holding"),
        "hurt" to Triple("hurt", "hurt", "hurting"),
        "keep" to Triple("kept", "kept", "keeping"),
        "know" to Triple("knew", "known", "knowing"),
        "lay" to Triple("laid", "laid", "laying"),
        "lead" to Triple("led", "led", "leading"),
        "learn" to Triple("learnt / learned", "learnt / learned", "learning"),
        "leave" to Triple("left", "left", "leaving"),
        "lend" to Triple("lent", "lent", "lending"),
        "let" to Triple("let", "let", "letting"),
        "lie" to Triple("lay", "lain", "lying"),
        "light" to Triple("lit", "lit", "lighting"),
        "lose" to Triple("lost", "lost", "losing"),
        "make" to Triple("made", "made", "making"),
        "mean" to Triple("meant", "meant", "meaning"),
        "meet" to Triple("met", "met", "meeting"),
        "pay" to Triple("paid", "paid", "paying"),
        "put" to Triple("put", "put", "putting"),
        "read" to Triple("read /red/", "read /red/", "reading"),
        "ride" to Triple("rode", "ridden", "riding"),
        "ring" to Triple("rang", "rung", "ringing"),
        "rise" to Triple("rose", "risen", "rising"),
        "run" to Triple("ran", "run", "running"),
        "say" to Triple("said", "said", "saying"),
        "see" to Triple("saw", "seen", "seeing"),
        "seek" to Triple("sought", "sought", "seeking"),
        "sell" to Triple("sold", "sold", "selling"),
        "send" to Triple("sent", "sent", "sending"),
        "set" to Triple("set", "set", "setting"),
        "shake" to Triple("shook", "shaken", "shaking"),
        "shine" to Triple("shone", "shone", "shining"),
        "shoot" to Triple("shot", "shot", "shooting"),
        "show" to Triple("showed", "shown", "showing"),
        "shut" to Triple("shut", "shut", "shutting"),
        "sing" to Triple("sang", "sung", "singing"),
        "sink" to Triple("sank", "sunk", "sinking"),
        "sit" to Triple("sat", "sat", "sitting"),
        "sleep" to Triple("slept", "slept", "sleeping"),
        "speak" to Triple("spoke", "spoken", "speaking"),
        "spend" to Triple("spent", "spent", "spending"),
        "stand" to Triple("stood", "stood", "standing"),
        "steal" to Triple("stole", "stolen", "stealing"),
        "stick" to Triple("stuck", "stuck", "sticking"),
        "strike" to Triple("struck", "struck", "striking"),
        "swear" to Triple("swore", "sworn", "swearing"),
        "sweep" to Triple("swept", "swept", "sweeping"),
        "swim" to Triple("swam", "swum", "swimming"),
        "take" to Triple("took", "taken", "taking"),
        "teach" to Triple("taught", "taught", "teaching"),
        "tear" to Triple("tore", "torn", "tearing"),
        "tell" to Triple("told", "told", "telling"),
        "think" to Triple("thought", "thought", "thinking"),
        "throw" to Triple("threw", "thrown", "throwing"),
        "understand" to Triple("understood", "understood", "understanding"),
        "wake" to Triple("woke", "woken", "waking"),
        "wear" to Triple("wore", "worn", "wearing"),
        "win" to Triple("won", "won", "winning"),
        "write" to Triple("wrote", "written", "writing")
    )

    private val irregularNouns: Map<String, String> = mapOf(
        "child" to "children",
        "person" to "people",
        "man" to "men",
        "woman" to "women",
        "foot" to "feet",
        "tooth" to "teeth",
        "mouse" to "mice",
        "goose" to "geese",
        "life" to "lives",
        "knife" to "knives",
        "leaf" to "leaves",
        "wife" to "wives",
        "analysis" to "analyses",
        "basis" to "bases",
        "crisis" to "crises",
        "criterion" to "criteria",
        "phenomenon" to "phenomena"
    )

    private val irregularAdjectives: Map<String, Pair<String, String>> = mapOf(
        "good" to ("better" to "best"),
        "bad" to ("worse" to "worst"),
        "far" to ("farther / further" to "farthest / furthest"),
        "little" to ("less" to "least"),
        "many" to ("more" to "most"),
        "much" to ("more" to "most")
    )

    private val collocationMap: Map<String, List<String>> = mapOf(
        "ability" to listOf("ability to do", "have the ability", "natural ability"),
        "absent" to listOf("absent from"),
        "access" to listOf("access to", "have access to", "gain access"),
        "accustomed" to listOf("accustomed to"),
        "achieve" to listOf("achieve a goal", "achieve success"),
        "adapt" to listOf("adapt to", "adapt quickly"),
        "addicted" to listOf("addicted to"),
        "advantage" to listOf("take advantage of", "have an advantage"),
        "advice" to listOf("give advice", "ask for advice", "follow advice"),
        "afraid" to listOf("afraid of"),
        "agree" to listOf("agree with someone", "agree to a plan", "agree on"),
        "aim" to listOf("aim at", "aim to do"),
        "allergic" to listOf("allergic to"),
        "allow" to listOf("allow someone to do"),
        "angry" to listOf("angry with someone", "angry about"),
        "anxious" to listOf("anxious about"),
        "apologize" to listOf("apologize for", "apologize to"),
        "apply" to listOf("apply for a job", "apply to"),
        "approve" to listOf("approve of"),
        "argue" to listOf("argue with", "argue about"),
        "arrive" to listOf("arrive at (place)", "arrive in (city/country)"),
        "ashamed" to listOf("ashamed of"),
        "ask" to listOf("ask for", "ask about"),
        "attention" to listOf("pay attention to"),
        "attitude" to listOf("attitude toward"),
        "aware" to listOf("aware of"),
        "base" to listOf("based on"),
        "believe" to listOf("believe in"),
        "belong" to listOf("belong to"),
        "benefit" to listOf("benefit from"),
        "blame" to listOf("blame someone for"),
        "bored" to listOf("bored with"),
        "borrow" to listOf("borrow from"),
        "capable" to listOf("capable of"),
        "care" to listOf("care about", "take care of"),
        "chance" to listOf("take a chance", "by chance"),
        "charge" to listOf("in charge of", "charge for"),
        "choose" to listOf("choose between"),
        "comment" to listOf("comment on"),
        "compare" to listOf("compare with / to"),
        "complain" to listOf("complain about"),
        "concentrate" to listOf("concentrate on"),
        "concerned" to listOf("concerned about"),
        "confidence" to listOf("have confidence in", "build confidence"),
        "confident" to listOf("confident about / of"),
        "congratulate" to listOf("congratulate on"),
        "connect" to listOf("connect with / to"),
        "consist" to listOf("consist of"),
        "contribute" to listOf("contribute to"),
        "cope" to listOf("cope with"),
        "count" to listOf("count on"),
        "crazy" to listOf("crazy about"),
        "crowded" to listOf("crowded with"),
        "curious" to listOf("curious about"),
        "deal" to listOf("deal with"),
        "decide" to listOf("decide on", "decide to do", "make a decision"),
        "decision" to listOf("make a decision", "reach a decision"),
        "depend" to listOf("depend on"),
        "describe" to listOf("describe as"),
        "difference" to listOf("make a difference", "difference between"),
        "different" to listOf("different from"),
        "difficulty" to listOf("have difficulty doing"),
        "disappointed" to listOf("disappointed with / in"),
        "discuss" to listOf("discuss with someone"),
        "divide" to listOf("divide into"),
        "dream" to listOf("dream of / about"),
        "effect" to listOf("have an effect on"),
        "effort" to listOf("make an effort"),
        "emphasis" to listOf("put emphasis on"),
        "encourage" to listOf("encourage someone to do"),
        "enjoy" to listOf("enjoy doing"),
        "enthusiastic" to listOf("enthusiastic about"),
        "equal" to listOf("equal to"),
        "escape" to listOf("escape from"),
        "excited" to listOf("excited about"),
        "excuse" to listOf("excuse for"),
        "experience" to listOf("experience in / of"),
        "explain" to listOf("explain to someone"),
        "familiar" to listOf("familiar with"),
        "famous" to listOf("famous for"),
        "fed up" to listOf("fed up with"),
        "focus" to listOf("focus on"),
        "fond" to listOf("fond of"),
        "forget" to listOf("forget to do", "forget about"),
        "forgive" to listOf("forgive someone for"),
        "friendly" to listOf("friendly with / to"),
        "frightened" to listOf("frightened of"),
        "full" to listOf("full of"),
        "generous" to listOf("generous with"),
        "good" to listOf("good at", "good for"),
        "grateful" to listOf("grateful to someone for"),
        "guilty" to listOf("guilty of"),
        "habit" to listOf("break a habit", "in the habit of"),
        "happen" to listOf("happen to"),
        "happy" to listOf("happy about / with"),
        "harmful" to listOf("harmful to"),
        "hope" to listOf("hope for", "hope to do"),
        "impact" to listOf("have an impact on"),
        "important" to listOf("important to / for"),
        "impress" to listOf("impressed by / with"),
        "improve" to listOf("improve skills", "room for improvement"),
        "increase" to listOf("increase in", "increase by"),
        "influence" to listOf("have influence on / over"),
        "inform" to listOf("inform someone about / of"),
        "insist" to listOf("insist on"),
        "instead" to listOf("instead of"),
        "interest" to listOf("take an interest in"),
        "interested" to listOf("interested in"),
        "interfere" to listOf("interfere with / in"),
        "invest" to listOf("invest in"),
        "invite" to listOf("invite someone to"),
        "involve" to listOf("involved in"),
        "jealous" to listOf("jealous of"),
        "keen" to listOf("keen on"),
        "kind" to listOf("kind of", "kind to"),
        "knowledge" to listOf("knowledge of / about"),
        "lack" to listOf("lack of"),
        "laugh" to listOf("laugh at"),
        "lead" to listOf("lead to"),
        "learn" to listOf("learn about", "learn from"),
        "listen" to listOf("listen to"),
        "look" to listOf("look at", "look for", "look forward to"),
        "make" to listOf("make a mistake", "make progress", "make sure"),
        "married" to listOf("married to"),
        "mistake" to listOf("make a mistake", "by mistake"),
        "need" to listOf("in need of", "need to do"),
        "nervous" to listOf("nervous about"),
        "object" to listOf("object to"),
        "opportunity" to listOf("have an opportunity", "miss an opportunity"),
        "participate" to listOf("participate in"),
        "patient" to listOf("patient with"),
        "pay" to listOf("pay for", "pay attention to"),
        "pleased" to listOf("pleased with"),
        "polite" to listOf("polite to"),
        "popular" to listOf("popular with"),
        "prefer" to listOf("prefer A to B"),
        "prepare" to listOf("prepare for"),
        "prevent" to listOf("prevent someone from doing"),
        "proud" to listOf("proud of"),
        "provide" to listOf("provide someone with"),
        "protect" to listOf("protect from / against"),
        "purpose" to listOf("on purpose", "for the purpose of"),
        "react" to listOf("react to"),
        "ready" to listOf("ready for"),
        "reason" to listOf("reason for"),
        "recover" to listOf("recover from"),
        "refer" to listOf("refer to"),
        "related" to listOf("related to"),
        "rely" to listOf("rely on"),
        "remember" to listOf("remember to do"),
        "remind" to listOf("remind someone of / about"),
        "reply" to listOf("reply to"),
        "research" to listOf("do research on / into"),
        "responsible" to listOf("responsible for"),
        "result" to listOf("result in", "result from", "as a result of"),
        "rich" to listOf("rich in"),
        "risk" to listOf("at risk of", "take a risk"),
        "satisfied" to listOf("satisfied with"),
        "search" to listOf("search for"),
        "sensitive" to listOf("sensitive to"),
        "serious" to listOf("serious about"),
        "share" to listOf("share with"),
        "shocked" to listOf("shocked at / by"),
        "short" to listOf("short of", "short for"),
        "similar" to listOf("similar to"),
        "solution" to listOf("solution to"),
        "sorry" to listOf("sorry about / for"),
        "spend" to listOf("spend time / money on"),
        "stand" to listOf("stand for", "can't stand"),
        "succeed" to listOf("succeed in"),
        "suffer" to listOf("suffer from"),
        "suitable" to listOf("suitable for"),
        "supply" to listOf("supply with"),
        "support" to listOf("in support of"),
        "sure" to listOf("sure about / of", "make sure"),
        "surprised" to listOf("surprised at / by"),
        "suspect" to listOf("suspect of"),
        "take" to listOf("take part in", "take place", "take care of"),
        "talk" to listOf("talk to / about"),
        "thank" to listOf("thank someone for"),
        "think" to listOf("think about / of"),
        "tired" to listOf("tired of", "tired from"),
        "translate" to listOf("translate into"),
        "trust" to listOf("trust in"),
        "typical" to listOf("typical of"),
        "used" to listOf("used to doing"),
        "wait" to listOf("wait for"),
        "warn" to listOf("warn about / against"),
        "worry" to listOf("worry about"),
        "worth" to listOf("worth doing")
    )

    fun extractInsights(word: Word): WordInsights {
        val clean = word.english.trim().lowercase()
        val isSingleWord = clean.isNotEmpty() && !clean.contains(' ') && clean.all { it.isLetter() }

        val formsLabel: String? = when {
            !isSingleWord -> null
            word.partOfSpeech == PartOfSpeech.VERB -> {
                val irr = irregularVerbs[clean]
                if (irr != null) {
                    "$clean · ${irr.first} · ${irr.second} · ${irr.third}"
                } else {
                    val past = regularPast(clean)
                    val ing = regularIng(clean)
                    val sForm = regularThirdPerson(clean)
                    "$clean · $past · $ing · $sForm"
                }
            }
            word.partOfSpeech == PartOfSpeech.NOUN -> {
                val plural = irregularNouns[clean] ?: regularPlural(clean)
                "singular: $clean · plural: $plural"
            }
            word.partOfSpeech == PartOfSpeech.ADJECTIVE -> {
                val irr = irregularAdjectives[clean]
                when {
                    irr != null -> "$clean · ${irr.first} · ${irr.second}"
                    clean.length <= 5 || clean.endsWith("y") -> {
                        val (comp, sup) = regularComparative(clean)
                        "$clean · $comp · $sup"
                    }
                    else -> "$clean · more $clean · most $clean"
                }
            }
            else -> null
        }

        val collocations = collocationMap[clean].orEmpty()
        return WordInsights(
            formsLabel = formsLabel,
            collocations = collocations
        )
    }

    private fun regularPast(v: String): String = when {
        v.endsWith("e") -> "${v}d"
        v.endsWith("y") && v.length > 2 && !isVowel(v[v.length - 2]) -> "${v.dropLast(1)}ied"
        else -> "${v}ed"
    }

    private fun regularIng(v: String): String = when {
        v.endsWith("ie") -> "${v.dropLast(2)}ying"
        v.endsWith("e") && !v.endsWith("ee") && v.length > 2 -> "${v.dropLast(1)}ing"
        else -> "${v}ing"
    }

    private fun regularThirdPerson(v: String): String = when {
        v.endsWith("y") && v.length > 2 && !isVowel(v[v.length - 2]) -> "${v.dropLast(1)}ies"
        v.endsWith("s") || v.endsWith("sh") || v.endsWith("ch") || v.endsWith("x") || v.endsWith("z") || v.endsWith("o") -> "${v}es"
        else -> "${v}s"
    }

    private fun regularPlural(n: String): String = when {
        n.endsWith("y") && n.length > 2 && !isVowel(n[n.length - 2]) -> "${n.dropLast(1)}ies"
        n.endsWith("s") || n.endsWith("sh") || n.endsWith("ch") || n.endsWith("x") || n.endsWith("z") -> "${n}es"
        else -> "${n}s"
    }

    private fun regularComparative(adj: String): Pair<String, String> = when {
        adj.endsWith("e") -> "${adj}r" to "${adj}st"
        adj.endsWith("y") && adj.length > 2 && !isVowel(adj[adj.length - 2]) -> {
            val base = adj.dropLast(1)
            "${base}ier" to "${base}iest"
        }
        else -> "${adj}er" to "${adj}est"
    }

    private fun isVowel(c: Char): Boolean = c in "aeiou"
}
