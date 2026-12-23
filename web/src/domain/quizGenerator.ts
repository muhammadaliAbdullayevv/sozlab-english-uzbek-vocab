import { POS_LABELS, QuizDirection, QuizMode, Word } from '../types/vocab';

export type QuizQuestion =
  | {
      type: 'MULTIPLE_CHOICE';
      targetWord: Word;
      direction: QuizDirection;
      prompt: string;
      subtitle: string;
      options: string[];
      correctIndex: number;
    }
  | {
      type: 'TYPING';
      targetWord: Word;
      direction: QuizDirection;
      prompt: string;
      subtitle: string;
      expectedAnswer: string;
    }
  | {
      type: 'LISTENING';
      targetWord: Word;
      options: string[];
      correctIndex: number;
    }
  | {
      type: 'MATCHING';
      targetWord: Word;
      pairs: Word[];
    };

export function shuffleArray<T>(items: T[]): T[] {
  const copy = [...items];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

function distinctById(words: Word[]): Word[] {
  const seen = new Set<number>();
  const out: Word[] = [];
  for (const w of words) {
    if (!seen.has(w.id)) {
      seen.add(w.id);
      out.push(w);
    }
  }
  return out;
}

function pickDistractors(target: Word, pool: Word[], count: number): Word[] {
  const targetEn = target.english.toLowerCase();
  const targetUz = target.uzbekLatin.toLowerCase();
  const candidates = pool.filter(
    (w) =>
      w.id !== target.id &&
      w.english.toLowerCase() !== targetEn &&
      w.uzbekLatin.toLowerCase() !== targetUz
  );

  const samePosAndCefr = shuffleArray(
    candidates.filter(
      (w) => w.partOfSpeech === target.partOfSpeech && w.cefrLevel === target.cefrLevel
    )
  );
  const samePos = shuffleArray(
    candidates.filter(
      (w) => w.partOfSpeech === target.partOfSpeech && w.cefrLevel !== target.cefrLevel
    )
  );
  const others = shuffleArray(
    candidates.filter((w) => w.partOfSpeech !== target.partOfSpeech)
  );

  return distinctById([...samePosAndCefr, ...samePos, ...others]).slice(0, count);
}

export function generateQuizQuestions(
  mode: QuizMode,
  targetWords: Word[],
  distractorPool: Word[],
  count = 8
): QuizQuestion[] {
  if (targetWords.length === 0) return [];
  const combinedPool = distinctById([...targetWords, ...distractorPool]);

  if (mode === QuizMode.MATCHING) {
    const shuffled = shuffleArray(targetWords);
    const chunks: Word[][] = [];
    for (let i = 0; i < shuffled.length; i += 5) {
      const slice = shuffled.slice(i, i + 5);
      if (slice.length >= 3) chunks.push(slice);
      if (chunks.length >= 3) break;
    }
    if (chunks.length === 0 && combinedPool.length >= 3) {
      const shuffledIds = new Set(shuffled.map((w) => w.id));
      const singleGroup = [
        ...shuffled,
        ...combinedPool.filter((w) => !shuffledIds.has(w.id)),
      ].slice(0, 5);
      return [{ type: 'MATCHING', targetWord: singleGroup[0], pairs: singleGroup }];
    }
    return chunks.map((group) => ({
      type: 'MATCHING',
      targetWord: group[0],
      pairs: group,
    }));
  }

  const selected = shuffleArray(targetWords).slice(0, count);
  return selected.map((word, index) => {
    const direction = index % 2 === 0 ? QuizDirection.EN_TO_UZ : QuizDirection.UZ_TO_EN;
    if (mode === QuizMode.MULTIPLE_CHOICE) {
      const correctText =
        direction === QuizDirection.EN_TO_UZ ? word.uzbekLatin : word.english;
      const distractors = pickDistractors(word, combinedPool, 3).map((d) =>
        direction === QuizDirection.EN_TO_UZ ? d.uzbekLatin : d.english
      );
      const uniqueOptions = Array.from(new Set([...distractors, correctText]));
      const options = shuffleArray(uniqueOptions);
      return {
        type: 'MULTIPLE_CHOICE',
        targetWord: word,
        direction,
        prompt: direction === QuizDirection.EN_TO_UZ ? word.english : word.uzbekLatin,
        subtitle:
          direction === QuizDirection.EN_TO_UZ
            ? word.ipaUs
            : POS_LABELS[word.partOfSpeech].uz,
        options,
        correctIndex: options.indexOf(correctText),
      };
    }

    if (mode === QuizMode.TYPING) {
      return {
        type: 'TYPING',
        targetWord: word,
        direction,
        prompt: direction === QuizDirection.EN_TO_UZ ? word.english : word.uzbekLatin,
        subtitle:
          direction === QuizDirection.EN_TO_UZ ? word.definitionEn : word.definitionUz,
        expectedAnswer:
          direction === QuizDirection.EN_TO_UZ ? word.uzbekLatin : word.english,
      };
    }

    // LISTENING
    const correctText = `${word.english} — ${word.uzbekLatin}`;
    const distractors = pickDistractors(word, combinedPool, 3).map(
      (d) => `${d.english} — ${d.uzbekLatin}`
    );
    const options = shuffleArray(Array.from(new Set([...distractors, correctText])));
    return {
      type: 'LISTENING',
      targetWord: word,
      options,
      correctIndex: options.indexOf(correctText),
    };
  });
}

export function normalizeAnswer(raw: string): string {
  return raw
    .trim()
    .toLowerCase()
    .replace(/[ʻ‘’`]/g, "'")
    .replace(/\s+/g, ' ');
}

function levenshtein(a: string, b: string): number {
  const dp = Array.from({ length: b.length + 1 }, (_, idx) => idx);
  for (let i = 1; i <= a.length; i++) {
    let prev = dp[0];
    dp[0] = i;
    for (let j = 1; j <= b.length; j++) {
      const temp = dp[j];
      const cost = a[i - 1] === b[j - 1] ? 0 : 1;
      dp[j] = Math.min(Math.min(dp[j] + 1, dp[j - 1] + 1), prev + cost);
      prev = temp;
    }
  }
  return dp[b.length];
}

export function isTypingAnswerCorrect(input: string, expected: string): boolean {
  const normInput = normalizeAnswer(input);
  const normExpected = normalizeAnswer(expected);
  if (!normInput || !normExpected) return false;
  if (normInput === normExpected) return true;
  return normExpected.length >= 6 && levenshtein(normInput, normExpected) <= 1;
}
