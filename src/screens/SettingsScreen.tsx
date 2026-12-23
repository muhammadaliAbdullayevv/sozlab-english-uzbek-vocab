import React, { useRef, useState } from 'react';
import { Download, Upload } from 'lucide-react';
import { TopBar } from '../components/TopBar';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';
import { AppLanguage, CEFR_ORDER, ThemeMode, TtsAccent } from '../types/vocab';

const REMINDER_PRESETS: Array<[number, number]> = [
  [9, 0],
  [13, 0],
  [20, 0],
  [21, 30],
];

function formatTime(h: number, m: number): string {
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`;
}

export const SettingsScreen: React.FC<{
  onBack: () => void;
}> = ({ onBack }) => {
  const {
    words,
    preferences,
    updatePreferences,
    exportBackupJson,
    importBackupJson,
  } = useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);

  const showToast = (msg: string) => {
    setStatusMessage(msg);
    setTimeout(() => {
      setStatusMessage((prev) => (prev === msg ? null : prev));
    }, 3500);
  };

  const handleExport = () => {
    const json = exportBackupJson();
    const blob = new Blob([json], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'sozlab_backup.json';
    a.click();
    URL.revokeObjectURL(url);
    showToast(
      strings.isUzbek ? 'Zaxira nusxa eksport qilindi' : 'Backup exported successfully'
    );
  };

  const handleImportFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const text = await file.text();
      const { restoredCount } = importBackupJson(text);
      showToast(
        strings.isUzbek
          ? `${restoredCount} ta yozuv tiklandi`
          : `Restored ${restoredCount} progress entries`
      );
    } catch {
      showToast(
        strings.isUzbek ? "Noto'g'ri zaxira fayli" : 'Invalid backup JSON file'
      );
    }
  };

  return (
    <div className="flex flex-col h-full bg-bg overflow-hidden">
      <TopBar
        title={strings.settingsTitle}
        onBack={onBack}
        showUtilityPills={false}
      />

      <div className="flex-1 min-h-0 overflow-y-auto thin-scrollbar overscroll-contain">
        <div className="max-w-5xl mx-auto px-4 lg:px-6 py-5 pb-10 grid grid-cols-1 lg:grid-cols-2 gap-4 animate-fade-in">
          {/* Left Column: Learning & Appearance */}
          <div className="flex flex-col gap-3.5">
            <SectionCard title={strings.interfaceLanguage}>
              <div className="flex flex-wrap gap-2">
                <Chip
                  selected={preferences.uiLanguage === AppLanguage.ENGLISH}
                  onClick={() => updatePreferences({ uiLanguage: AppLanguage.ENGLISH })}
                >
                  English
                </Chip>
                <Chip
                  selected={preferences.uiLanguage === AppLanguage.UZBEK}
                  onClick={() => updatePreferences({ uiLanguage: AppLanguage.UZBEK })}
                >
                  O&apos;zbekcha
                </Chip>
              </div>
            </SectionCard>

            <SectionCard title={strings.themeLabel}>
              <div className="flex flex-wrap gap-2">
                <Chip
                  selected={preferences.themeMode === ThemeMode.SYSTEM}
                  onClick={() => updatePreferences({ themeMode: ThemeMode.SYSTEM })}
                >
                  {strings.isUzbek ? 'Tizim' : 'System'}
                </Chip>
                <Chip
                  selected={preferences.themeMode === ThemeMode.LIGHT}
                  onClick={() => updatePreferences({ themeMode: ThemeMode.LIGHT })}
                >
                  {strings.isUzbek ? 'Kunduz' : 'Day'}
                </Chip>
                <Chip
                  selected={preferences.themeMode === ThemeMode.DARK}
                  onClick={() => updatePreferences({ themeMode: ThemeMode.DARK })}
                >
                  {strings.isUzbek ? 'Tun' : 'Night'}
                </Chip>
              </div>
            </SectionCard>

            <SectionCard title={strings.targetCefrLevel}>
              <div className="flex flex-wrap gap-2">
                {CEFR_ORDER.map((lvl) => (
                  <Chip
                    key={lvl}
                    selected={preferences.targetLevel === lvl}
                    onClick={() => updatePreferences({ targetLevel: lvl })}
                    mono
                  >
                    {lvl}
                  </Chip>
                ))}
              </div>
            </SectionCard>

            <SectionCard title={strings.dailyGoalLabel}>
              <div className="flex flex-wrap gap-2">
                {[20, 50, 100].map((xp) => (
                  <Chip
                    key={xp}
                    selected={preferences.dailyGoalXp === xp}
                    onClick={() => updatePreferences({ dailyGoalXp: xp })}
                    mono
                  >
                    {xp} XP
                  </Chip>
                ))}
              </div>
            </SectionCard>
          </div>

          {/* Right Column: Audio, Reminder & Backup */}
          <div className="flex flex-col gap-3.5">
            <SectionCard title={strings.ttsAccentLabel}>
              <div className="flex flex-wrap gap-2">
                <Chip
                  selected={preferences.ttsAccent === TtsAccent.US}
                  onClick={() => updatePreferences({ ttsAccent: TtsAccent.US })}
                >
                  US English
                </Chip>
                <Chip
                  selected={preferences.ttsAccent === TtsAccent.UK}
                  onClick={() => updatePreferences({ ttsAccent: TtsAccent.UK })}
                >
                  UK English
                </Chip>
              </div>
            </SectionCard>

            <SectionCard title={strings.reminderLabel}>
              <div className="flex items-center justify-between">
                <span className="font-mono text-base font-bold text-on-surface">
                  {formatTime(preferences.reminderHour, preferences.reminderMinute)}
                </span>
                <button
                  type="button"
                  role="switch"
                  aria-checked={preferences.reminderEnabled}
                  onClick={() =>
                    updatePreferences({ reminderEnabled: !preferences.reminderEnabled })
                  }
                  className={`w-12 h-7 rounded-full transition-colors relative ${
                    preferences.reminderEnabled ? 'bg-accent' : 'bg-outline-strong'
                  }`}
                >
                  <span
                    className={`block w-5 h-5 rounded-full bg-white shadow transition-transform duration-150 absolute top-1 ${
                      preferences.reminderEnabled ? 'translate-x-6' : 'translate-x-1'
                    }`}
                  />
                </button>
              </div>
              <div className="flex flex-wrap gap-2">
                {REMINDER_PRESETS.map(([h, m]) => (
                  <Chip
                    key={`${h}:${m}`}
                    selected={
                      preferences.reminderHour === h && preferences.reminderMinute === m
                    }
                    onClick={() => updatePreferences({ reminderHour: h, reminderMinute: m })}
                    mono
                  >
                    {formatTime(h, m)}
                  </Chip>
                ))}
              </div>
            </SectionCard>

            <SectionCard title={strings.serverSyncLabel}>
              <p className="text-sm text-on-surface-variant">
                {strings.isUzbek
                  ? `Mahalliy bazada: ${words.length} ta so'z`
                  : `Local offline cache: ${words.length} words`}
              </p>
              <button
                type="button"
                onClick={() =>
                  showToast(
                    strings.isUzbek
                      ? "Oflayn lug'at faol (PostgreSQL server ulanmagan)"
                      : 'Running on bundled offline dataset (no external server connected)'
                  )
                }
                className="w-full h-11 rounded-full border border-outline bg-surface-subtle text-sm font-bold text-on-surface hover:bg-surface-variant transition-colors"
              >
                {strings.syncNow}
              </button>
            </SectionCard>

            <SectionCard title={strings.backupRestoreLabel}>
              <input
                ref={fileInputRef}
                type="file"
                accept="application/json"
                onChange={handleImportFile}
                className="hidden"
              />
              <div className="grid grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={handleExport}
                  className="h-11 px-3 rounded-full border border-outline bg-surface-subtle text-sm font-bold text-on-surface inline-flex items-center justify-center gap-2 hover:bg-surface-variant transition-colors whitespace-nowrap"
                >
                  <Download className="w-4 h-4 text-primary" />
                  {strings.exportBackup}
                </button>
                <button
                  type="button"
                  onClick={() => fileInputRef.current?.click()}
                  className="h-11 px-3 rounded-full border border-outline bg-surface-subtle text-sm font-bold text-on-surface inline-flex items-center justify-center gap-2 hover:bg-surface-variant transition-colors whitespace-nowrap"
                >
                  <Upload className="w-4 h-4 text-primary" />
                  {strings.importBackup}
                </button>
              </div>
            </SectionCard>
          </div>
        </div>
      </div>

      {statusMessage && (
        <div className="fixed bottom-6 left-1/2 -translate-x-1/2 z-50 px-5 py-2.5 rounded-full bg-on-surface text-surface text-sm font-semibold shadow-xl animate-fade-in">
          {statusMessage}
        </div>
      )}
    </div>
  );
};

const SectionCard: React.FC<{ title: string; children: React.ReactNode }> = ({
  title,
  children,
}) => (
  <section className="rounded-[22px] bg-surface border border-outline shadow-card p-5 flex flex-col gap-3">
    <h2 className="font-display text-sm font-bold text-on-surface">{title}</h2>
    {children}
  </section>
);

const Chip: React.FC<{
  selected: boolean;
  onClick: () => void;
  mono?: boolean;
  children: React.ReactNode;
}> = ({ selected, onClick, mono = false, children }) => (
  <button
    type="button"
    onClick={onClick}
    className={`h-9 px-4 rounded-full text-sm font-semibold border transition-all whitespace-nowrap ${
      mono ? 'font-mono' : ''
    } ${
      selected
        ? 'bg-accent text-on-accent border-transparent shadow-active font-bold'
        : 'bg-surface-subtle border-outline text-on-surface hover:bg-surface-variant'
    }`}
  >
    {children}
  </button>
);
