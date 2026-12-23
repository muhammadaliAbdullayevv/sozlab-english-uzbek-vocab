import { SrsState, StudyRating, WordProgress } from '../types/vocab';

export const MINUTE_MS = 60_000;
export const DAY_MS = 86_400_000;
const REQUEST_RETENTION = 0.9;
const DECAY = -0.5;
const FACTOR = 19.0 / 81.0;

export interface ReviewScheduleResult {
  updatedProgress: WordProgress;
  intervalMs: number;
}

interface ScheduleStep {
  state: SrsState;
  stability: number;
  difficulty: number;
  lapses: number;
  intervalMs: number;
}

function clamp(val: number, minVal: number, maxVal: number): number {
  return Math.min(maxVal, Math.max(minVal, val));
}

function adjustDifficulty(current: number, rating: StudyRating): number {
  let delta = -0.1;
  switch (rating) {
    case StudyRating.AGAIN:
      delta = 0.85;
      break;
    case StudyRating.HARD:
      delta = 0.35;
      break;
    case StudyRating.GOOD:
      delta = -0.1;
      break;
    case StudyRating.EASY:
      delta = -0.55;
      break;
  }
  const reverted = current + 0.08 * (5.0 - current) + delta;
  return clamp(reverted, 1.0, 10.0);
}

function computeMasteryLevel(state: SrsState, stability: number, reps: number): number {
  if (reps === 0) return 0;
  if (state === SrsState.LEARNING || state === SrsState.RELEARNING) return 1;
  if (stability < 7.0) return 2;
  if (stability < 21.0) return 3;
  return 4;
}

function scheduleFromNew(rating: StudyRating): ScheduleStep {
  const initialStability: Record<StudyRating, number> = {
    [StudyRating.AGAIN]: 0.4,
    [StudyRating.HARD]: 1.0,
    [StudyRating.GOOD]: 2.4,
    [StudyRating.EASY]: 5.0,
  };
  const initialDifficulty: Record<StudyRating, number> = {
    [StudyRating.AGAIN]: 7.2,
    [StudyRating.HARD]: 6.1,
    [StudyRating.GOOD]: 5.0,
    [StudyRating.EASY]: 3.6,
  };

  switch (rating) {
    case StudyRating.AGAIN:
      return {
        state: SrsState.LEARNING,
        stability: initialStability[rating],
        difficulty: initialDifficulty[rating],
        lapses: 0,
        intervalMs: 1 * MINUTE_MS,
      };
    case StudyRating.HARD:
      return {
        state: SrsState.LEARNING,
        stability: initialStability[rating],
        difficulty: initialDifficulty[rating],
        lapses: 0,
        intervalMs: 10 * MINUTE_MS,
      };
    case StudyRating.GOOD:
      return {
        state: SrsState.REVIEW,
        stability: initialStability[rating],
        difficulty: initialDifficulty[rating],
        lapses: 0,
        intervalMs: 1 * DAY_MS,
      };
    case StudyRating.EASY:
      return {
        state: SrsState.REVIEW,
        stability: initialStability[rating],
        difficulty: initialDifficulty[rating],
        lapses: 0,
        intervalMs: 4 * DAY_MS,
      };
  }
}

function scheduleFromLearning(prev: WordProgress, rating: StudyRating): ScheduleStep {
  const baseStability = Math.max(prev.stability, 0.6);
  const nextDifficulty = adjustDifficulty(prev.difficulty, rating);

  switch (rating) {
    case StudyRating.AGAIN:
      return {
        state: SrsState.LEARNING,
        stability: Math.max(0.4, baseStability * 0.6),
        difficulty: nextDifficulty,
        lapses: prev.lapses,
        intervalMs: 1 * MINUTE_MS,
      };
    case StudyRating.HARD:
      return {
        state: SrsState.LEARNING,
        stability: Math.max(1.0, baseStability * 1.15),
        difficulty: nextDifficulty,
        lapses: prev.lapses,
        intervalMs: 12 * MINUTE_MS,
      };
    case StudyRating.GOOD: {
      const days = Math.max(1, Math.round(baseStability * 1.2));
      return {
        state: SrsState.REVIEW,
        stability: Math.max(1.5, days),
        difficulty: nextDifficulty,
        lapses: prev.lapses,
        intervalMs: days * DAY_MS,
      };
    }
    case StudyRating.EASY: {
      const days = Math.max(4, Math.round(baseStability * 2.2));
      return {
        state: SrsState.REVIEW,
        stability: Math.max(4.0, days),
        difficulty: nextDifficulty,
        lapses: prev.lapses,
        intervalMs: days * DAY_MS,
      };
    }
  }
}

function scheduleFromReview(
  prev: WordProgress,
  rating: StudyRating,
  elapsedDays: number
): ScheduleStep {
  const stability = Math.max(1.0, prev.stability);
  const retrievability = Math.pow(
    1.0 + FACTOR * (Math.max(0.0, elapsedDays) / stability),
    DECAY
  );
  const nextDifficulty = adjustDifficulty(prev.difficulty, rating);

  if (rating === StudyRating.AGAIN) {
    const lapseStability = Math.max(
      0.5,
      stability * 0.35 * Math.exp(-0.1 * (nextDifficulty - 5.0))
    );
    return {
      state: SrsState.RELEARNING,
      stability: lapseStability,
      difficulty: nextDifficulty,
      lapses: prev.lapses + 1,
      intervalMs: 10 * MINUTE_MS,
    };
  }

  const bonus =
    rating === StudyRating.HARD ? 0.8 : rating === StudyRating.EASY ? 1.35 : 1.0;
  const difficultyFactor = (11.0 - nextDifficulty) * 0.14;
  const recallBoost =
    1.0 +
    Math.exp(0.4) *
      difficultyFactor *
      Math.pow(stability, -0.15) *
      (Math.exp((1.0 - retrievability) * 1.5) - 1.0 + 0.45) *
      bonus;

  const nextStability = Math.min(3650.0, Math.max(stability + 0.5, stability * recallBoost));
  const rawDays =
    nextStability * ((Math.pow(REQUEST_RETENTION, 1.0 / DECAY) - 1.0) / FACTOR);

  let clampedDays = 1;
  if (rating === StudyRating.HARD) {
    clampedDays = Math.max(1, Math.round(rawDays));
  } else if (rating === StudyRating.GOOD) {
    clampedDays = Math.max(2, Math.round(rawDays));
  } else if (rating === StudyRating.EASY) {
    clampedDays = Math.max(4, Math.round(rawDays * 1.25));
  }
  clampedDays = Math.min(365, clampedDays);

  return {
    state: SrsState.REVIEW,
    stability: nextStability,
    difficulty: nextDifficulty,
    lapses: prev.lapses,
    intervalMs: clampedDays * DAY_MS,
  };
}

export function scheduleReview(
  current: WordProgress | undefined,
  wordId: number,
  rating: StudyRating,
  nowEpochMs: number
): ReviewScheduleResult {
  const prev: WordProgress = current ?? {
    wordId,
    srsState: SrsState.NEW,
    stability: 0.0,
    difficulty: 5.0,
    reps: 0,
    lapses: 0,
    dueAtEpochMs: 0,
    lastReviewedAtEpochMs: 0,
    isBookmarked: false,
    masteryLevel: 0,
  };

  const elapsedDays =
    prev.lastReviewedAtEpochMs > 0 && nowEpochMs > prev.lastReviewedAtEpochMs
      ? (nowEpochMs - prev.lastReviewedAtEpochMs) / DAY_MS
      : 0.0;

  let step: ScheduleStep;
  switch (prev.srsState) {
    case SrsState.NEW:
      step = scheduleFromNew(rating);
      break;
    case SrsState.LEARNING:
    case SrsState.RELEARNING:
      step = scheduleFromLearning(prev, rating);
      break;
    case SrsState.REVIEW:
      step = scheduleFromReview(prev, rating, elapsedDays);
      break;
  }

  const nextReps = prev.reps + 1;
  const nextMastery = computeMasteryLevel(step.state, step.stability, nextReps);
  const updatedProgress: WordProgress = {
    ...prev,
    wordId,
    srsState: step.state,
    stability: step.stability,
    difficulty: clamp(step.difficulty, 1.0, 10.0),
    reps: nextReps,
    lapses: step.lapses,
    dueAtEpochMs: nowEpochMs + step.intervalMs,
    lastReviewedAtEpochMs: nowEpochMs,
    masteryLevel: nextMastery,
  };

  return { updatedProgress, intervalMs: step.intervalMs };
}

export function previewIntervals(
  current: WordProgress | undefined,
  wordId: number,
  nowEpochMs: number
): Record<StudyRating, number> {
  return {
    [StudyRating.AGAIN]: scheduleReview(current, wordId, StudyRating.AGAIN, nowEpochMs).intervalMs,
    [StudyRating.HARD]: scheduleReview(current, wordId, StudyRating.HARD, nowEpochMs).intervalMs,
    [StudyRating.GOOD]: scheduleReview(current, wordId, StudyRating.GOOD, nowEpochMs).intervalMs,
    [StudyRating.EASY]: scheduleReview(current, wordId, StudyRating.EASY, nowEpochMs).intervalMs,
  };
}

export function formatIntervalShort(intervalMs: number, isUzbek = false): string {
  const minutes = Math.max(1, Math.floor(intervalMs / MINUTE_MS));
  if (minutes < 60) {
    return isUzbek ? `${minutes}d` : `${minutes}m`;
  }
  if (intervalMs < DAY_MS) {
    const hours = Math.max(1, Math.floor(minutes / 60));
    return isUzbek ? `${hours}s` : `${hours}h`;
  }
  if (intervalMs < 30 * DAY_MS) {
    const days = Math.max(1, Math.floor(intervalMs / DAY_MS));
    return isUzbek ? `${days}k` : `${days}d`;
  }
  const months = Math.max(1, Math.floor(intervalMs / (30 * DAY_MS)));
  return isUzbek ? `${months}o` : `${months}mo`;
}
