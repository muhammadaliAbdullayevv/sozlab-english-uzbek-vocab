import React, { useState } from 'react';
import { BookOpen } from 'lucide-react';
import { AppLanguage, CEFR_ORDER, CefrLevel } from '../types/vocab';

export const OnboardingScreen: React.FC<{
  onFinish: (params: {
    uiLanguage: AppLanguage;
    targetLevel: CefrLevel;
    dailyGoalXp: number;
    reminderEnabled: boolean;
    reminderHour: number;
    reminderMinute: number;
  }) => void;
}> = ({ onFinish }) => {
  const [language, setLanguage] = useState<AppLanguage>(AppLanguage.ENGLISH);
  const [targetLevel, setTargetLevel] = useState<CefrLevel>(CefrLevel.B1);
  const [dailyGoalXp, setDailyGoalXp] = useState<number>(50);
  const [reminderEnabled, setReminderEnabled] = useState<boolean>(false);

  const isUz = language === AppLanguage.UZBEK;

  const xpOptions = [
    { xp: 20, label: isUz ? 'Yengil (20 XP)' : 'Casual (20 XP)' },
    { xp: 50, label: isUz ? 'Odatiy (50 XP)' : 'Steady (50 XP)' },
    { xp: 100, label: isUz ? 'Jadal (100 XP)' : 'Intense (100 XP)' },
  ];

  return (
    <div className="min-h-screen bg-bg text-on-surface flex flex-col justify-center px-4 py-8 overflow-y-auto">
      <div className="max-w-xl w-full mx-auto flex flex-col gap-5 animate-fade-in">
        {/* Brand & Intro */}
        <div className="flex flex-col gap-2.5">
          <div className="inline-flex items-center gap-2.5">
            <div className="w-10 h-10 rounded-xl bg-primary text-on-primary flex items-center justify-center">
              <BookOpen className="w-5 h-5" />
            </div>
            <span className="font-display text-lg font-bold text-on-surface">
              So&apos;zLab
            </span>
          </div>
          <h1 className="font-display text-3xl sm:text-4xl font-bold text-on-surface tracking-tight mt-1">
            {isUz ? "So'zLab'ga xush kelibsiz!" : "Welcome to So'zLab"}
          </h1>
          <p className="text-[15px] leading-relaxed text-on-surface-variant">
            {isUz
              ? "Inglizcha va o'zbekcha so'zlarni aqlli takrorlash, testlar va talaffuz orqali oflayn o'rganing."
              : 'Master English–Uzbek vocabulary offline with FSRS spaced repetition, interactive quizzes, and pronunciation.'}
          </p>
        </div>

        {/* Single Unified Setup Surface — clean hairline dividers instead of stacked boxes */}
        <div className="rounded-3xl bg-surface border border-outline divide-y divide-outline overflow-hidden">
          <div className="p-5 flex flex-col gap-2.5">
            <span className="font-display text-sm font-bold text-on-surface">
              {isUz ? 'Ilova tili / App Language' : 'App Language / Ilova tili'}
            </span>
            <div className="flex flex-wrap gap-2">
              <OptionChip
                selected={language === AppLanguage.ENGLISH}
                onClick={() => setLanguage(AppLanguage.ENGLISH)}
              >
                English
              </OptionChip>
              <OptionChip
                selected={language === AppLanguage.UZBEK}
                onClick={() => setLanguage(AppLanguage.UZBEK)}
              >
                O&apos;zbekcha
              </OptionChip>
            </div>
          </div>

          <div className="p-5 flex flex-col gap-2.5">
            <span className="font-display text-sm font-bold text-on-surface">
              {isUz ? 'Maqsad darajangiz' : 'Target English Level'}
            </span>
            <div className="flex flex-wrap gap-2">
              {CEFR_ORDER.map((lvl) => (
                <OptionChip
                  key={lvl}
                  selected={targetLevel === lvl}
                  onClick={() => setTargetLevel(lvl)}
                  mono
                >
                  {lvl}
                </OptionChip>
              ))}
            </div>
          </div>

          <div className="p-5 flex flex-col gap-2.5">
            <span className="font-display text-sm font-bold text-on-surface">
              {isUz ? 'Kunlik mashq maqsadi' : 'Daily Study Goal'}
            </span>
            <div className="flex flex-wrap gap-2">
              {xpOptions.map(({ xp, label }) => (
                <OptionChip
                  key={xp}
                  selected={dailyGoalXp === xp}
                  onClick={() => setDailyGoalXp(xp)}
                >
                  {label}
                </OptionChip>
              ))}
            </div>
          </div>

          <div className="p-5 flex items-center justify-between gap-4">
            <div>
              <div className="font-display text-sm font-bold text-on-surface">
                {isUz ? 'Kunlik eslatma (20:00)' : 'Daily reminder (8:00 PM)'}
              </div>
              <div className="text-xs text-on-surface-variant mt-0.5">
                {isUz
                  ? 'Seriyani saqlab qolish uchun eslatma'
                  : 'Gentle nudge to keep your streak'}
              </div>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={reminderEnabled}
              onClick={() => setReminderEnabled((v) => !v)}
              className={`w-12 h-7 rounded-full transition-colors relative shrink-0 ${
                reminderEnabled ? 'bg-primary' : 'bg-outline-strong'
              }`}
            >
              <span
                className={`block w-5 h-5 rounded-full bg-white shadow transition-transform duration-150 absolute top-1 ${
                  reminderEnabled ? 'translate-x-6' : 'translate-x-1'
                }`}
              />
            </button>
          </div>
        </div>

        <button
          type="button"
          onClick={() =>
            onFinish({
              uiLanguage: language,
              targetLevel,
              dailyGoalXp,
              reminderEnabled,
              reminderHour: 20,
              reminderMinute: 0,
            })
          }
          className="w-full h-13 rounded-2xl bg-primary text-on-primary font-display font-bold text-base hover:bg-primary-hover active:scale-[0.99] transition-all duration-150"
        >
          {isUz ? "O'rganishni boshlash" : 'Start Learning'}
        </button>
      </div>
    </div>
  );
};

const OptionChip: React.FC<{
  selected: boolean;
  onClick: () => void;
  mono?: boolean;
  children: React.ReactNode;
}> = ({ selected, onClick, mono = false, children }) => (
  <button
    type="button"
    onClick={onClick}
    className={`h-9 px-3.5 rounded-xl text-sm font-medium border transition-colors whitespace-nowrap ${
      mono ? 'font-mono' : ''
    } ${
      selected
        ? 'bg-primary text-on-primary border-primary font-semibold'
        : 'bg-surface-subtle border-outline text-on-surface hover:bg-surface-variant'
    }`}
  >
    {children}
  </button>
);
