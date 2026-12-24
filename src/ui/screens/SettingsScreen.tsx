import { ArrowLeft, Shield } from 'lucide-react';
import type { AppSettings, StudentProfile } from '../../domain/models';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';

interface SettingsScreenProps {
  profile: StudentProfile;
  settings: AppSettings;
  storageBytes: number;
  onUpdateSettings: (next: AppSettings) => void;
  onUpdateBudget: (minutes: number) => void;
  onEditProfile: () => void;
  onOpenPrivacy: () => void;
  onBack: () => void;
}

export function SettingsScreen({
  profile,
  settings,
  storageBytes,
  onUpdateSettings,
  onUpdateBudget,
  onEditProfile,
  onOpenPrivacy,
  onBack,
}: SettingsScreenProps) {
  const storageKb = (storageBytes / 1024).toFixed(1);

  return (
    <main className="min-h-screen bg-[#0A0E1A] px-4 sm:px-8 py-6 sm:py-10">
      <div className="max-w-3xl mx-auto space-y-6 animate-enter">
        <div className="flex items-center justify-between gap-4">
          <button
            type="button"
            onClick={onBack}
            className="inline-flex items-center gap-2 text-sm text-slate-300 hover:text-[#E8EEF7] min-h-[44px] cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" aria-hidden="true" />
            <span>Back</span>
          </button>

          <button
            type="button"
            onClick={onOpenPrivacy}
            className="inline-flex items-center gap-1.5 text-sm text-[#00E5FF] hover:text-[#66F0FF] min-h-[44px] cursor-pointer"
          >
            <Shield className="w-4 h-4" aria-hidden="true" />
            <span>Privacy &amp; Safety</span>
          </button>
        </div>

        <div className="space-y-1">
          <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7]">
            Settings
          </h1>
          <p className="text-sm text-slate-400">
            Tune study balance guardrails, holographic visuals, and offline preferences.
          </p>
        </div>

        {/* Profile summary */}
        <GlowCard subtle className="p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <p className="text-sm font-semibold text-[#E8EEF7]">
              {profile.name}
            </p>
            <p className="text-xs text-slate-400 mt-0.5">
              Class {profile.studentClass} · {profile.board} · {profile.goal}
              {profile.isGuest ? ' · Guest Mode' : ''}
            </p>
          </div>
          <GradientButton size="sm" variant="secondary" onClick={onEditProfile}>
            Edit Profile
          </GradientButton>
        </GlowCard>

        {/* Study Wellness & Anti-Addiction */}
        <GlowCard className="p-6 space-y-5">
          <div>
            <h2 className="text-base font-semibold text-[#E8EEF7]">
              Study Wellness &amp; Focus Balance
            </h2>
            <p className="text-xs text-slate-400 mt-0.5">
              Healthy limits prevent burnout and enforce zero-addiction design.
            </p>
          </div>

          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <label htmlFor="settings-budget" className="text-sm text-slate-200">
                Daily Study Budget Cap
              </label>
              <span className="font-mono text-sm text-[#00E5FF] tabular-nums">
                {profile.dailyBudgetMinutes} min
              </span>
            </div>
            <input
              id="settings-budget"
              type="range"
              min={15}
              max={120}
              step={5}
              value={profile.dailyBudgetMinutes}
              onChange={(e) => onUpdateBudget(Number(e.target.value))}
              className="w-full accent-[#00E5FF] cursor-pointer"
            />
          </div>

          <div className="flex items-center justify-between gap-4 pt-3 border-t border-slate-800/80">
            <div>
              <p className="text-sm text-slate-200">Break Reminders</p>
              <p className="text-xs text-slate-400">
                Prompt short eye-rest breaks during longer sessions.
              </p>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={settings.breakReminderEnabled}
              onClick={() =>
                onUpdateSettings({
                  ...settings,
                  breakReminderEnabled: !settings.breakReminderEnabled,
                })
              }
              className={`w-12 h-7 rounded-full p-1 transition-colors cursor-pointer shrink-0 ${
                settings.breakReminderEnabled ? 'bg-[#00E5FF]' : 'bg-slate-700'
              }`}
            >
              <span
                className={`block w-5 h-5 rounded-full bg-[#0A0E1A] transition-transform ${
                  settings.breakReminderEnabled ? 'translate-x-5' : 'translate-x-0'
                }`}
              />
            </button>
          </div>

          <div className="flex items-center justify-between gap-4 pt-3 border-t border-slate-800/80">
            <div>
              <p className="text-sm text-slate-200">Break Interval</p>
              <p className="text-xs text-slate-400">
                Preferred study block length before resting.
              </p>
            </div>
            <div className="inline-flex items-center gap-1 p-1 rounded-[10px] bg-[#0A0E1A] border border-slate-800">
              {([25, 45] as const).map((mins) => (
                <button
                  key={mins}
                  type="button"
                  onClick={() =>
                    onUpdateSettings({ ...settings, breakIntervalMinutes: mins })
                  }
                  className={`px-3 py-1.5 text-xs font-mono rounded-[7px] tabular-nums cursor-pointer ${
                    settings.breakIntervalMinutes === mins
                      ? 'bg-[#00E5FF]/15 text-[#00E5FF]'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  {mins}m
                </button>
              ))}
            </div>
          </div>
        </GlowCard>

        {/* Display & Mentor Preferences */}
        <GlowCard subtle className="p-6 space-y-5">
          <div>
            <h2 className="text-base font-semibold text-[#E8EEF7]">
              Appearance &amp; Learning
            </h2>
            <p className="text-xs text-slate-400 mt-0.5">
              Phase 1 runs in Dark Cyberpunk theme only (#0A0E1A obsidian base).
            </p>
          </div>

          <div className="flex items-center justify-between gap-4">
            <div>
              <p className="text-sm text-slate-200">Holographic Border Intensity</p>
              <p className="text-xs text-slate-400">
                Choose between standard glow and calmer subtle borders.
              </p>
            </div>
            <div className="inline-flex items-center gap-1 p-1 rounded-[10px] bg-[#0A0E1A] border border-slate-800">
              {(['standard', 'subtle'] as const).map((mode) => (
                <button
                  key={mode}
                  type="button"
                  onClick={() =>
                    onUpdateSettings({ ...settings, glowIntensity: mode })
                  }
                  className={`px-3 py-1.5 text-xs capitalize rounded-[7px] cursor-pointer ${
                    settings.glowIntensity === mode
                      ? 'bg-[#BB86FC]/20 text-[#E8EEF7]'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  {mode}
                </button>
              ))}
            </div>
          </div>

          <div className="flex items-center justify-between gap-4 pt-3 border-t border-slate-800/80">
            <div>
              <p className="text-sm text-slate-200">Offline Hints in Missions</p>
              <p className="text-xs text-slate-400">
                Allow optional hints before submitting your answer.
              </p>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={settings.offlineHintsEnabled}
              onClick={() =>
                onUpdateSettings({
                  ...settings,
                  offlineHintsEnabled: !settings.offlineHintsEnabled,
                })
              }
              className={`w-12 h-7 rounded-full p-1 transition-colors cursor-pointer shrink-0 ${
                settings.offlineHintsEnabled ? 'bg-[#00E5FF]' : 'bg-slate-700'
              }`}
            >
              <span
                className={`block w-5 h-5 rounded-full bg-[#0A0E1A] transition-transform ${
                  settings.offlineHintsEnabled ? 'translate-x-5' : 'translate-x-0'
                }`}
              />
            </button>
          </div>

          <div className="flex items-center justify-between gap-4 pt-3 border-t border-slate-800/80">
            <div>
              <p className="text-sm text-slate-200">Reduce Motion</p>
              <p className="text-xs text-slate-400">
                Stop orb spinning and transition animations.
              </p>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={settings.reduceMotion}
              onClick={() =>
                onUpdateSettings({
                  ...settings,
                  reduceMotion: !settings.reduceMotion,
                })
              }
              className={`w-12 h-7 rounded-full p-1 transition-colors cursor-pointer shrink-0 ${
                settings.reduceMotion ? 'bg-[#00E5FF]' : 'bg-slate-700'
              }`}
            >
              <span
                className={`block w-5 h-5 rounded-full bg-[#0A0E1A] transition-transform ${
                  settings.reduceMotion ? 'translate-x-5' : 'translate-x-0'
                }`}
              />
            </button>
          </div>

          <div className="flex items-center justify-between gap-4 pt-3 border-t border-slate-800/80">
            <div>
              <p className="text-sm text-slate-200">JARVIS Explanation Style</p>
              <p className="text-xs text-slate-400">
                Language tone when asking questions in the mentor tab.
              </p>
            </div>
            <select
              aria-label="JARVIS explanation style"
              value={settings.preferredLanguageNote}
              onChange={(e) =>
                onUpdateSettings({
                  ...settings,
                  preferredLanguageNote: e.target.value as
                    | 'English'
                    | 'Hinglish-friendly',
                })
              }
              className="h-9 rounded-[10px] bg-[#0A0E1A] border border-slate-700/80 px-3 text-xs text-[#E8EEF7] focus:border-[#00E5FF] focus:outline-none"
            >
              <option value="English">Clear English</option>
              <option value="Hinglish-friendly">Hinglish-friendly</option>
            </select>
          </div>
        </GlowCard>

        {/* Local Storage Summary */}
        <GlowCard subtle className="p-5 flex items-center justify-between gap-4">
          <div>
            <p className="text-sm font-medium text-[#E8EEF7]">
              On-device Local Vault
            </p>
            <p className="text-xs text-slate-400">
              All Phase 1 data stays offline on this device.
            </p>
          </div>
          <span className="font-mono text-sm text-[#00E5FF] tabular-nums">
            {storageKb} KB
          </span>
        </GlowCard>
      </div>
    </main>
  );
}
