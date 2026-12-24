import type {
  AppSettings,
  JarvisMessage,
  LocalVaultState,
  MissionProgress,
  StudentProfile,
  StudySessionLog,
} from '../domain/models';

const STORAGE_KEY = 'jarvis_topper_v2_vault';
const SCHEMA_VERSION = 1;

export const DEFAULT_SETTINGS: AppSettings = {
  breakReminderEnabled: true,
  breakIntervalMinutes: 25,
  reduceMotion: false,
  glowIntensity: 'standard',
  offlineHintsEnabled: true,
  preferredLanguageNote: 'English',
};

export function createEmptyVault(): LocalVaultState {
  return {
    schemaVersion: SCHEMA_VERSION,
    profile: null,
    missionProgress: {},
    studyLogs: [],
    jarvisMessages: [],
    settings: { ...DEFAULT_SETTINGS },
  };
}

function isObject(val: unknown): val is Record<string, unknown> {
  return typeof val === 'object' && val !== null && !Array.isArray(val);
}

/**
 * Room-equivalent local DAO/Repository backed by localStorage.
 * All Phase 1 student data stays 100% on-device and works offline.
 */
export function loadVault(): LocalVaultState {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return createEmptyVault();
    const parsed: unknown = JSON.parse(raw);
    if (!isObject(parsed)) return createEmptyVault();

    const settings: AppSettings = isObject(parsed.settings)
      ? {
          breakReminderEnabled:
            typeof parsed.settings.breakReminderEnabled === 'boolean'
              ? parsed.settings.breakReminderEnabled
              : DEFAULT_SETTINGS.breakReminderEnabled,
          breakIntervalMinutes:
            parsed.settings.breakIntervalMinutes === 45 ? 45 : 25,
          reduceMotion: Boolean(parsed.settings.reduceMotion),
          glowIntensity:
            parsed.settings.glowIntensity === 'subtle' ? 'subtle' : 'standard',
          offlineHintsEnabled:
            typeof parsed.settings.offlineHintsEnabled === 'boolean'
              ? parsed.settings.offlineHintsEnabled
              : true,
          preferredLanguageNote:
            parsed.settings.preferredLanguageNote === 'Hinglish-friendly'
              ? 'Hinglish-friendly'
              : 'English',
        }
      : { ...DEFAULT_SETTINGS };

    const profile = isObject(parsed.profile)
      ? (parsed.profile as unknown as StudentProfile)
      : null;

    const missionProgress = isObject(parsed.missionProgress)
      ? (parsed.missionProgress as Record<string, MissionProgress>)
      : {};

    const studyLogs = Array.isArray(parsed.studyLogs)
      ? (parsed.studyLogs as StudySessionLog[])
      : [];

    const jarvisMessages = Array.isArray(parsed.jarvisMessages)
      ? (parsed.jarvisMessages as JarvisMessage[])
      : [];

    return {
      schemaVersion: SCHEMA_VERSION,
      profile,
      missionProgress,
      studyLogs,
      jarvisMessages,
      settings,
    };
  } catch {
    return createEmptyVault();
  }
}

export function saveVault(vault: LocalVaultState): boolean {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(vault));
    return true;
  } catch {
    return false;
  }
}

export function clearVault(): void {
  try {
    window.localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Ignore storage denial errors gracefully
  }
}

export function getVaultStorageBytes(): number {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return 0;
    return new Blob([raw]).size;
  } catch {
    return 0;
  }
}

export function exportVaultAsJsonFile(vault: LocalVaultState): void {
  const payload = {
    exportedAt: new Date().toISOString(),
    application: 'JARVIS: Project Topper 2.0 (Phase 1 Local Vault)',
    data: vault,
  };
  const blob = new Blob([JSON.stringify(payload, null, 2)], {
    type: 'application/json',
  });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = `jarvis-topper-local-backup-${new Date().toISOString().slice(0, 10)}.json`;
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  URL.revokeObjectURL(url);
}
