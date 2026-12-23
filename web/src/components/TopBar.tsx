import React from 'react';
import { ArrowLeft, Flame, Globe, Moon, Settings, Sun } from 'lucide-react';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';
import { AppLanguage, ThemeMode } from '../types/vocab';

interface TopBarProps {
  title: string;
  subtitle?: string;
  onBack?: () => void;
  onOpenStats?: () => void;
  onOpenSettings?: () => void;
  rightAction?: React.ReactNode;
  showUtilityPills?: boolean;
}

export const TopBar: React.FC<TopBarProps> = ({
  title,
  subtitle,
  onBack,
  onOpenStats,
  onOpenSettings,
  rightAction,
  showUtilityPills = true,
}) => {
  const { preferences, streak, updatePreferences } = useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const isCurrentlyDark =
    preferences.themeMode === ThemeMode.DARK ||
    (preferences.themeMode === ThemeMode.SYSTEM &&
      typeof window !== 'undefined' &&
      window.matchMedia('(prefers-color-scheme: dark)').matches);

  const toggleLanguage = () => {
    updatePreferences({
      uiLanguage:
        preferences.uiLanguage === AppLanguage.UZBEK
          ? AppLanguage.ENGLISH
          : AppLanguage.UZBEK,
    });
  };

  const toggleDayNight = () => {
    updatePreferences({
      themeMode: isCurrentlyDark ? ThemeMode.LIGHT : ThemeMode.DARK,
    });
  };

  return (
    <header className="shrink-0 bg-bg border-b border-outline/80 z-20">
      <div className="h-16 px-4 lg:px-6 flex items-center justify-between gap-3 max-w-7xl mx-auto">
        {/* Left: Soft Parchment Back pill (subpages) or Screen Title */}
        <div className="flex items-center gap-3 min-w-0">
          {onBack && (
            <button
              type="button"
              onClick={onBack}
              className="h-9 px-3.5 rounded-full bg-surface border border-outline shadow-xs text-on-surface text-xs sm:text-sm font-semibold inline-flex items-center gap-1.5 hover:bg-surface-subtle active:scale-95 transition-all shrink-0 whitespace-nowrap"
            >
              <ArrowLeft className="w-4 h-4" />
              <span>{strings.isUzbek ? 'Orqaga' : 'Back'}</span>
            </button>
          )}
          <div className="flex items-baseline gap-2.5 min-w-0">
            <h1 className="font-display text-xl sm:text-2xl font-bold tracking-tight text-on-surface truncate">
              {title}
            </h1>
            {subtitle && (
              <span className="font-mono tabular-nums text-xs text-on-surface-variant whitespace-nowrap hidden sm:inline">
                {subtitle}
              </span>
            )}
          </div>
        </div>

        {/* Right: Soft Warm Pill Controls */}
        <div className="flex items-center gap-2 shrink-0">
          {rightAction}

          {showUtilityPills && (
            <>
              <button
                type="button"
                onClick={toggleLanguage}
                aria-label={strings.interfaceLanguage}
                title={strings.interfaceLanguage}
                className="h-9 px-3 rounded-full bg-surface border border-outline shadow-xs text-on-surface text-xs font-semibold inline-flex items-center gap-1.5 hover:bg-primary-container/60 active:scale-95 transition-all whitespace-nowrap"
              >
                <Globe className="w-3.5 h-3.5 text-primary" />
                <span>{strings.isUzbek ? "O'Z" : 'EN'}</span>
              </button>

              <button
                type="button"
                onClick={toggleDayNight}
                aria-label={strings.themeLabel}
                title={
                  isCurrentlyDark
                    ? strings.isUzbek
                      ? 'Kunduzgi rejim'
                      : 'Day mode'
                    : strings.isUzbek
                      ? 'Tungi rejim'
                      : 'Night mode'
                }
                className="h-9 px-3 rounded-full bg-surface border border-outline shadow-xs text-on-surface text-xs font-semibold inline-flex items-center gap-1.5 hover:bg-tertiary-container/70 active:scale-95 transition-all whitespace-nowrap"
              >
                {isCurrentlyDark ? (
                  <Moon className="w-3.5 h-3.5 text-gold" />
                ) : (
                  <Sun className="w-3.5 h-3.5 text-gold" />
                )}
                <span className="hidden sm:inline">
                  {isCurrentlyDark
                    ? strings.isUzbek
                      ? 'Tun'
                      : 'Night'
                    : strings.isUzbek
                      ? 'Kunduz'
                      : 'Day'}
                </span>
              </button>

              {onOpenStats && (
                <button
                  type="button"
                  onClick={onOpenStats}
                  aria-label={strings.dayStreak}
                  title={`${streak.currentStreakDays} ${strings.dayStreak}`}
                  className="h-9 px-3 rounded-full bg-tertiary-container/80 border border-tertiary/25 text-on-surface text-xs font-bold inline-flex items-center gap-1.5 hover:brightness-95 active:scale-95 transition-all whitespace-nowrap"
                >
                  <Flame className="w-3.5 h-3.5 text-streak" fill="currentColor" />
                  <span className="font-mono tabular-nums">{streak.currentStreakDays}</span>
                </button>
              )}

              {onOpenSettings && (
                <button
                  type="button"
                  onClick={onOpenSettings}
                  aria-label={strings.settingsTitle}
                  title={strings.settingsTitle}
                  className="md:hidden w-9 h-9 rounded-full bg-surface border border-outline shadow-xs text-on-surface flex items-center justify-center hover:bg-surface-subtle active:scale-95 transition-all"
                >
                  <Settings className="w-4 h-4" />
                </button>
              )}
            </>
          )}
        </div>
      </div>
    </header>
  );
};
