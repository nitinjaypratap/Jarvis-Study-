import { useState } from 'react';
import { ArrowLeft, Download, Trash2, ShieldCheck, MessageSquareOff } from 'lucide-react';
import type { LocalVaultState } from '../../domain/models';
import { exportVaultAsJsonFile } from '../../data/localVault';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';

interface PrivacyScreenProps {
  vault: LocalVaultState;
  storageBytes: number;
  onClearChatHistory: () => void;
  onEraseAllData: () => void;
  onBack: () => void;
}

const GOLDEN_RULES = [
  'No fake praise — incorrect answers always get honest correction.',
  'No shaming — mistakes move topics into constructive recovery, never insults.',
  'No free XP — rewards require verified learning evidence.',
  'No addiction design — daily study caps replace endless loops and streak penalties.',
  'Offline-first — core study missions, timer, and concept notes work without internet.',
  'Local data in Phase 1 — student profile and logs stay on this device.',
  'Guest mode always available — no forced account creation.',
];

export function PrivacyScreen({
  vault,
  storageBytes,
  onClearChatHistory,
  onEraseAllData,
  onBack,
}: PrivacyScreenProps) {
  const [confirmEraseOpen, setConfirmEraseOpen] = useState(false);
  const [exportSuccess, setExportSuccess] = useState(false);

  const missionRecords = Object.keys(vault.missionProgress).length;

  function handleExport() {
    exportVaultAsJsonFile(vault);
    setExportSuccess(true);
    window.setTimeout(() => setExportSuccess(false), 3000);
  }

  return (
    <main className="min-h-screen bg-[#0A0E1A] px-4 sm:px-8 py-6 sm:py-10">
      <div className="max-w-3xl mx-auto space-y-6 animate-enter">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex items-center gap-2 text-sm text-slate-300 hover:text-[#E8EEF7] min-h-[44px] cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" aria-hidden="true" />
          <span>Back</span>
        </button>

        <div className="space-y-1">
          <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7]">
            Privacy &amp; Safety Center
          </h1>
          <p className="text-sm text-slate-400">
            Designed for Indian students (Class 6–12) with transparent on-device data controls.
          </p>
        </div>

        {/* Local Data Inventory */}
        <GlowCard className="p-6 space-y-4">
          <div className="flex items-center gap-2.5">
            <ShieldCheck className="w-5 h-5 text-[#34D399] shrink-0" aria-hidden="true" />
            <h2 className="text-base font-semibold text-[#E8EEF7]">
              What Is Stored on This Device
            </h2>
          </div>

          <div className="divide-y divide-slate-800/80 text-sm">
            <div className="py-2.5 flex items-center justify-between gap-4">
              <span className="text-slate-300">Student Profile</span>
              <span className="font-mono text-xs text-slate-200 tabular-nums">
                {vault.profile
                  ? vault.profile.isGuest
                    ? '1 guest profile'
                    : '1 local profile'
                  : 'None'}
              </span>
            </div>
            <div className="py-2.5 flex items-center justify-between gap-4">
              <span className="text-slate-300">Mission Evidence Records</span>
              <span className="font-mono text-xs text-slate-200 tabular-nums">
                {missionRecords}
              </span>
            </div>
            <div className="py-2.5 flex items-center justify-between gap-4">
              <span className="text-slate-300">Focus Timer Logs</span>
              <span className="font-mono text-xs text-slate-200 tabular-nums">
                {vault.studyLogs.length}
              </span>
            </div>
            <div className="py-2.5 flex items-center justify-between gap-4">
              <span className="text-slate-300">Saved Mentor Messages</span>
              <span className="font-mono text-xs text-slate-200 tabular-nums">
                {vault.jarvisMessages.length}
              </span>
            </div>
            <div className="py-2.5 flex items-center justify-between gap-4">
              <span className="text-slate-300">Total Local Vault Size</span>
              <span className="font-mono text-xs text-[#00E5FF] tabular-nums">
                {(storageBytes / 1024).toFixed(1)} KB
              </span>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-3 pt-2">
            <GradientButton size="sm" variant="secondary" onClick={handleExport}>
              <Download className="w-3.5 h-3.5" aria-hidden="true" />
              <span>Export My Data (JSON)</span>
            </GradientButton>

            {vault.jarvisMessages.length > 0 && (
              <GradientButton
                size="sm"
                variant="ghost"
                onClick={onClearChatHistory}
              >
                <MessageSquareOff className="w-3.5 h-3.5" aria-hidden="true" />
                <span>Clear Mentor Chat</span>
              </GradientButton>
            )}

            <GradientButton
              size="sm"
              variant="danger"
              onClick={() => setConfirmEraseOpen(true)}
            >
              <Trash2 className="w-3.5 h-3.5" aria-hidden="true" />
              <span>Erase All Local Data</span>
            </GradientButton>
          </div>

          {exportSuccess && (
            <p className="text-xs text-[#34D399]" role="status">
              Backup JSON downloaded cleanly to your device.
            </p>
          )}
        </GlowCard>

        {/* Golden Rules */}
        <GlowCard subtle className="p-6 space-y-4">
          <h2 className="text-base font-semibold text-[#E8EEF7]">
            The 7 Golden Rules
          </h2>
          <ol className="space-y-2.5 text-sm text-slate-300">
            {GOLDEN_RULES.map((rule, idx) => (
              <li key={rule} className="flex items-start gap-3">
                <span className="font-mono text-xs text-[#00E5FF] pt-0.5 tabular-nums w-5 shrink-0">
                  {String(idx + 1).padStart(2, '0')}
                </span>
                <span>{rule}</span>
              </li>
            ))}
          </ol>
        </GlowCard>

        <p className="text-xs text-slate-500 leading-relaxed">
          Note: When you send a question in the JARVIS Mentor tab, only that question and basic class/board context are sent over HTTPS to our server to generate a study reply. Conversations are not stored on our server (`store: false`).
        </p>
      </div>

      {/* In-app Confirmation Modal (never uses window.confirm) */}
      {confirmEraseOpen && (
        <div
          className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-labelledby="erase-dialog-title"
        >
          <GlowCard className="w-full max-w-md p-6 space-y-4">
            <h2
              id="erase-dialog-title"
              className="text-lg font-bold text-[#E8EEF7]"
            >
              Erase all local student data?
            </h2>
            <p className="text-sm text-slate-300 leading-relaxed">
              This permanently removes your local profile, mission evidence, earned XP, study timer logs, and saved chat messages from this device.
            </p>
            <div className="flex items-center justify-end gap-3 pt-2">
              <GradientButton
                size="sm"
                variant="secondary"
                onClick={() => setConfirmEraseOpen(false)}
              >
                Cancel
              </GradientButton>
              <GradientButton
                size="sm"
                variant="danger"
                onClick={() => {
                  setConfirmEraseOpen(false);
                  onEraseAllData();
                }}
              >
                Confirm Erase
              </GradientButton>
            </div>
          </GlowCard>
        </div>
      )}
    </main>
  );
}
