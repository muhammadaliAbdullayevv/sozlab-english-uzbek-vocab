import { DailyActivity } from '../types/vocab';

export interface StreakSummary {
  currentStreakDays: number;
  longestStreakDays: number;
  todayXp: number;
  totalXp: number;
  totalReviews: number;
  goalCompletedToday: boolean;
}

export function calculateStreak(
  activities: DailyActivity[],
  todayEpochDay: number,
  dailyGoalXp: number
): StreakSummary {
  if (activities.length === 0) {
    return {
      currentStreakDays: 0,
      longestStreakDays: 0,
      todayXp: 0,
      totalXp: 0,
      totalReviews: 0,
      goalCompletedToday: false,
    };
  }

  const byDay = new Map<number, DailyActivity>();
  for (const a of activities) {
    byDay.set(a.epochDay, a);
  }

  const activeDaysSet = new Set<number>();
  for (const a of activities) {
    if (a.xpEarned > 0) activeDaysSet.add(a.epochDay);
  }
  const sortedActiveDays = Array.from(activeDaysSet).sort((a, b) => a - b);

  const todayXp = byDay.get(todayEpochDay)?.xpEarned ?? 0;
  const goalCompletedToday = todayXp >= dailyGoalXp;

  let currentStreak = 0;
  let cursor: number | null = activeDaysSet.has(todayEpochDay)
    ? todayEpochDay
    : activeDaysSet.has(todayEpochDay - 1)
      ? todayEpochDay - 1
      : null;

  while (cursor !== null && activeDaysSet.has(cursor)) {
    currentStreak++;
    cursor--;
  }

  let longestStreak = 0;
  let run = 0;
  let prevDay: number | null = null;
  for (const day of sortedActiveDays) {
    run = prevDay !== null && day === prevDay + 1 ? run + 1 : 1;
    if (run > longestStreak) longestStreak = run;
    prevDay = day;
  }

  const totalXp = activities.reduce((acc, a) => acc + a.xpEarned, 0);
  const totalReviews = activities.reduce((acc, a) => acc + a.wordsReviewed, 0);

  return {
    currentStreakDays: currentStreak,
    longestStreakDays: longestStreak,
    todayXp,
    totalXp,
    totalReviews,
    goalCompletedToday,
  };
}
