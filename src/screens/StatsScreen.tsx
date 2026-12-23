import React from 'react';
import { Flame } from 'lucide-react';
import { CefrBadge } from '../components/CommonComponents';
import { TopBar } from '../components/TopBar';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';

export const StatsScreen: React.FC<{
  onOpenSettings: () => void;
}> = ({ onOpenSettings }) => {
  const { preferences, streak, startedCount, masteredCount, last7Days, cefrStats } =
    useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const maxXp = Math.max(preferences.dailyGoalXp, ...last7Days.map((d) => d.xp));
  const goalLinePct = Math.round((preferences.dailyGoalXp / Math.max(1, maxXp)) * 100);

  return (
    <div className="flex flex-col h-full overflow-hidden">
      <TopBar
        title={strings.navProgress}
        onOpenSettings={onOpenSettings}
      />

      <div className="flex-1 min-h-0 overflow-y-auto thin-scrollbar overscroll-contain">
        <div className="max-w-5xl mx-auto px-4 lg:px-6 py-5 flex flex-col gap-5 pb-8 animate-fade-in">
          {/* 4-Metric Summary Strip */}
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-3.5">
            <div className="rounded-[20px] bg-surface border border-outline shadow-card p-4 flex flex-col gap-1">
              <span className="text-xs font-medium text-on-surface-variant">
                {strings.isUzbek ? 'Joriy seriya' : 'Current Streak'}
              </span>
              <div className="flex items-center gap-1.5 mt-0.5">
                <Flame className="w-5 h-5 text-streak" fill="currentColor" />
                <span className="font-mono tabular-nums text-2xl sm:text-3xl font-bold text-streak">
                  {streak.currentStreakDays}
                </span>
              </div>
              <span className="text-xs font-mono tabular-nums text-on-surface-variant">
                {strings.isUzbek
                  ? `Eng uzun: ${streak.longestStreakDays}`
                  : `Best: ${streak.longestStreakDays}`}
              </span>
            </div>

            <div className="rounded-[20px] bg-surface border border-outline shadow-card p-4 flex flex-col gap-1">
              <span className="text-xs font-medium text-on-surface-variant">
                {strings.isUzbek ? 'Jami XP' : 'Total XP'}
              </span>
              <span className="font-mono tabular-nums text-2xl sm:text-3xl font-bold text-primary mt-0.5">
                {streak.totalXp}
              </span>
              <span className="text-xs font-mono tabular-nums text-on-surface-variant">
                {strings.isUzbek
                  ? `Bugun: ${streak.todayXp} XP`
                  : `Today: ${streak.todayXp} XP`}
              </span>
            </div>

            <div className="rounded-[20px] bg-surface border border-outline shadow-card p-4 flex flex-col gap-1">
              <span className="text-xs font-medium text-on-surface-variant">
                {strings.isUzbek ? "Boshlangan so'zlar" : 'Words Started'}
              </span>
              <span className="font-mono tabular-nums text-2xl sm:text-3xl font-bold text-on-surface mt-0.5">
                {startedCount}
              </span>
              <span className="text-xs font-mono tabular-nums text-on-surface-variant">
                {strings.isUzbek
                  ? `${streak.totalReviews} takrorlash`
                  : `${streak.totalReviews} reviews`}
              </span>
            </div>

            <div className="rounded-[20px] bg-surface border border-outline shadow-card p-4 flex flex-col gap-1">
              <span className="text-xs font-medium text-on-surface-variant">
                {strings.isUzbek ? "O'zlashtirildi" : 'Mastered'}
              </span>
              <span className="font-mono tabular-nums text-2xl sm:text-3xl font-bold text-success mt-0.5">
                {masteredCount}
              </span>
              <span className="text-xs font-mono tabular-nums text-on-surface-variant">
                {strings.isUzbek
                  ? `Maqsad: ${preferences.targetLevel}`
                  : `Target: ${preferences.targetLevel}`}
              </span>
            </div>
          </div>

          {/* 2-Column Analytics Grid on Desktop */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-4 items-stretch">
            {/* 7-day XP Bar Chart */}
            <section className="rounded-[22px] bg-surface border border-outline shadow-card p-5 flex flex-col gap-4">
              <div className="flex items-center justify-between gap-2">
                <h2 className="font-display text-base font-bold text-on-surface">
                  {strings.isUzbek
                    ? 'Oxirgi 7 kunlik faollik (XP)'
                    : 'Last 7 Days Activity (XP)'}
                </h2>
                <span className="font-mono tabular-nums text-xs text-on-surface-variant">
                  {strings.isUzbek ? 'Maqsad' : 'Goal'}: {preferences.dailyGoalXp} XP
                </span>
              </div>

              <div className="relative flex-1 min-h-[168px] flex items-end justify-between gap-2 pt-6">
                {/* Daily goal reference hairline */}
                <div
                  className="absolute left-0 right-0 border-t border-dashed border-outline-strong pointer-events-none"
                  style={{ bottom: `${Math.round(112 * (goalLinePct / 100)) + 26}px` }}
                />

                {last7Days.map((day) => {
                  const ratio = Math.max(0.06, Math.min(1, day.xp / Math.max(1, maxXp)));
                  const reachedGoal = day.xp >= preferences.dailyGoalXp;
                  const barColor = reachedGoal
                    ? 'bg-accent'
                    : day.xp > 0
                      ? 'bg-primary/60'
                      : 'bg-surface-variant';
                  return (
                    <div
                      key={day.epochDay}
                      className="flex-1 flex flex-col items-center justify-end h-full gap-1.5 relative z-10"
                    >
                      <span className="font-mono tabular-nums text-[11px] text-on-surface-variant h-4">
                        {day.xp > 0 ? day.xp : ''}
                      </span>
                      <div className="w-full flex justify-center items-end h-28">
                        <div
                          className={`w-3/5 max-w-9 rounded-t-xl transition-all duration-300 ${barColor}`}
                          style={{ height: `${Math.round(112 * ratio)}px` }}
                        />
                      </div>
                      <span className="text-xs font-medium text-on-surface-variant">
                        {day.dayLabel}
                      </span>
                    </div>
                  );
                })}
              </div>
            </section>

            {/* CEFR Mastery Breakdown */}
            <section className="rounded-[22px] bg-surface border border-outline shadow-card p-5 flex flex-col gap-4">
              <h2 className="font-display text-base font-bold text-on-surface">
                {strings.isUzbek
                  ? "CEFR darajalari bo'yicha o'zlashtirish"
                  : 'Mastery by CEFR Level'}
              </h2>
              <div className="flex flex-col gap-3.5 my-auto">
                {cefrStats.map((stat) => {
                  const startedPct =
                    stat.totalWords > 0
                      ? Math.round((stat.startedWords / stat.totalWords) * 100)
                      : 0;
                  const masteredPct =
                    stat.totalWords > 0
                      ? Math.round((stat.masteredWords / stat.totalWords) * 100)
                      : 0;
                  return (
                    <div key={stat.level} className="flex flex-col gap-1.5">
                      <div className="flex items-center justify-between gap-2">
                        <CefrBadge level={stat.level} />
                        <span className="font-mono tabular-nums text-xs text-on-surface-variant">
                          {stat.masteredWords} {strings.masteredLabel} · {stat.startedWords}/
                          {stat.totalWords}
                        </span>
                      </div>
                      <div className="relative w-full h-2 rounded-full bg-surface-variant overflow-hidden">
                        <div
                          className="absolute inset-y-0 left-0 bg-primary/35 rounded-full transition-all duration-300"
                          style={{ width: `${startedPct}%` }}
                        />
                        <div
                          className="absolute inset-y-0 left-0 bg-accent rounded-full transition-all duration-300"
                          style={{ width: `${masteredPct}%` }}
                        />
                      </div>
                    </div>
                  );
                })}
              </div>
            </section>
          </div>
        </div>
      </div>
    </div>
  );
};
