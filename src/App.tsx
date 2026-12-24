/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useCallback, useEffect, useMemo, useState } from 'react';
import type {
  AppScreen,
  AppSettings,
  AvatarId,
  BoardType,
  JarvisMessage,
  LocalVaultState,
  MissionDefinition,
  NavTab,
  StudentProfile,
  StudyGoal,
  SubjectId,
} from './domain/models';
import {
  calculateSubjectMastery,
  getLocalDateKey,
  sanitizeEvidenceNote,
} from './domain/rules';
import { SUBJECT_CATALOG, getMissionsForClass } from './data/curriculum';
import {
  clearVault,
  createEmptyVault,
  getVaultStorageBytes,
  loadVault,
  saveVault,
} from './data/localVault';
import { AppShell } from './ui/navigation/AppShell';
import { BootScreen } from './ui/screens/BootScreen';
import { WelcomeScreen } from './ui/screens/WelcomeScreen';
import { RegistrationScreen } from './ui/screens/RegistrationScreen';
import { DashboardScreen } from './ui/screens/DashboardScreen';
import { MissionsScreen } from './ui/screens/MissionsScreen';
import { UniverseScreen } from './ui/screens/UniverseScreen';
import { JarvisScreen } from './ui/screens/JarvisScreen';
import { HeroScreen } from './ui/screens/HeroScreen';
import { SettingsScreen } from './ui/screens/SettingsScreen';
import { PrivacyScreen } from './ui/screens/PrivacyScreen';

function createGuestProfile(): StudentProfile {
  const now = new Date().toISOString();
  return {
    id: `guest_${Date.now()}`,
    name: 'Guest Explorer',
    isGuest: true,
    studentClass: 10,
    board: 'CBSE',
    goal: 'Concept Clarity',
    focusSubjects: ['mathematics', 'physics', 'chemistry'],
    dailyBudgetMinutes: 45,
    avatarId: 'orbit',
    createdAt: now,
    updatedAt: now,
  };
}

export default function App() {
  const [vault, setVault] = useState<LocalVaultState>(() => loadVault());
  const [screen, setScreen] = useState<AppScreen>(() => {
    const params = new URLSearchParams(window.location.search);
    if (params.get('autostart') === '1') {
      return 'app';
    }
    return 'boot';
  });
  const [returnScreen, setReturnScreen] = useState<AppScreen>('welcome');
  const [editingProfile, setEditingProfile] = useState(false);
  const [activeTab, setActiveTab] = useState<NavTab>('home');
  const [activeMissionId, setActiveMissionId] = useState<string | null>(null);
  const [missionSubjectFilter, setMissionSubjectFilter] = useState<
    SubjectId | 'all'
  >('all');
  const [storageBytes, setStorageBytes] = useState<number>(() =>
    getVaultStorageBytes()
  );

  // If ?autostart=1 on a brand-new device with no profile, seed a local Guest profile cleanly.
  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    if (params.get('autostart') === '1' && !vault.profile) {
      const guest = createGuestProfile();
      setVault((prev) => ({ ...prev, profile: guest }));
    }
  }, [vault.profile]);

  // Persist every state change to the offline-first local vault.
  useEffect(() => {
    saveVault(vault);
    setStorageBytes(getVaultStorageBytes());
  }, [vault]);

  // Sync user visual preferences to root element.
  useEffect(() => {
    const root = document.documentElement;
    root.classList.toggle('reduce-motion', vault.settings.reduceMotion);
    root.classList.toggle(
      'glow-intensity-subtle',
      vault.settings.glowIntensity === 'subtle'
    );
  }, [vault.settings.reduceMotion, vault.settings.glowIntensity]);

  const activeProfile = vault.profile ?? null;

  const missions = useMemo(
    () => getMissionsForClass(activeProfile?.studentClass ?? 10),
    [activeProfile?.studentClass]
  );

  const subjectMasteries = useMemo(
    () =>
      SUBJECT_CATALOG.map((subj) =>
        calculateSubjectMastery(subj.id, missions, vault.missionProgress)
      ),
    [missions, vault.missionProgress]
  );

  const todayKey = getLocalDateKey();
  const minutesToday = useMemo(
    () =>
      vault.studyLogs
        .filter((log) => log.dateKey === todayKey)
        .reduce((sum, log) => sum + log.minutes, 0),
    [vault.studyLogs, todayKey]
  );

  const totalStudyMinutes = useMemo(
    () => vault.studyLogs.reduce((sum, log) => sum + log.minutes, 0),
    [vault.studyLogs]
  );

  const handleBootComplete = useCallback(() => {
    setScreen(vault.profile ? 'app' : 'welcome');
  }, [vault.profile]);

  function handleContinueAsGuest() {
    const guest = createGuestProfile();
    setVault((prev) => ({ ...prev, profile: guest }));
    setEditingProfile(false);
    setActiveTab('home');
    setScreen('app');
  }

  function handleSaveProfile(data: {
    name: string;
    studentClass: number;
    board: BoardType;
    goal: StudyGoal;
    focusSubjects: SubjectId[];
    dailyBudgetMinutes: number;
    avatarId: AvatarId;
  }) {
    const now = new Date().toISOString();
    setVault((prev) => ({
      ...prev,
      profile: {
        id: prev.profile?.id ?? `student_${Date.now()}`,
        name: data.name,
        isGuest: false,
        studentClass: data.studentClass,
        board: data.board,
        goal: data.goal,
        focusSubjects: data.focusSubjects,
        dailyBudgetMinutes: data.dailyBudgetMinutes,
        avatarId: data.avatarId,
        createdAt: prev.profile?.createdAt ?? now,
        updatedAt: now,
      },
    }));
    setEditingProfile(false);
    setScreen('app');
  }

  function handleRecordMissionAttempt(
    mission: MissionDefinition,
    isCorrect: boolean,
    xpAwarded: number,
    nextStatus: 'recovery' | 'completed',
    evidenceNote: string
  ) {
    const now = new Date().toISOString();
    const cleanedNote = sanitizeEvidenceNote(evidenceNote);

    setVault((prev) => {
      const existing = prev.missionProgress[mission.id];
      const updated = {
        missionId: mission.id,
        status: nextStatus,
        attempts: (existing?.attempts ?? 0) + 1,
        wrongAttempts: (existing?.wrongAttempts ?? 0) + (isCorrect ? 0 : 1),
        correctAttempts: (existing?.correctAttempts ?? 0) + (isCorrect ? 1 : 0),
        xpEarned: (existing?.xpEarned ?? 0) + xpAwarded,
        lastEvidenceNote: cleanedNote || existing?.lastEvidenceNote || '',
        lastAttemptAt: now,
        completedAt:
          nextStatus === 'completed'
            ? existing?.completedAt ?? now
            : existing?.completedAt,
      };

      return {
        ...prev,
        missionProgress: {
          ...prev.missionProgress,
          [mission.id]: updated,
        },
      };
    });
  }

  function handleLogStudyMinutes(minutes: number, label: string) {
    const safeMinutes = Math.max(1, Math.min(180, Math.round(minutes)));
    const now = new Date().toISOString();
    setVault((prev) => ({
      ...prev,
      studyLogs: [
        {
          id: `log_${Date.now()}`,
          dateKey: getLocalDateKey(),
          minutes: safeMinutes,
          label,
          createdAt: now,
        },
        ...prev.studyLogs,
      ],
    }));
  }

  function handleAppendJarvisMessage(msg: JarvisMessage) {
    setVault((prev) => ({
      ...prev,
      jarvisMessages: [...prev.jarvisMessages, msg],
    }));
  }

  function handleClearChatHistory() {
    setVault((prev) => ({ ...prev, jarvisMessages: [] }));
  }

  function handleUpdateSettings(next: AppSettings) {
    setVault((prev) => ({ ...prev, settings: next }));
  }

  function handleUpdateBudget(minutes: number) {
    const safe = Math.max(15, Math.min(120, Math.round(minutes)));
    setVault((prev) =>
      prev.profile
        ? {
            ...prev,
            profile: {
              ...prev.profile,
              dailyBudgetMinutes: safe,
              updatedAt: new Date().toISOString(),
            },
          }
        : prev
    );
  }

  function handleEraseAllData() {
    clearVault();
    setVault(createEmptyVault());
    setActiveMissionId(null);
    setActiveTab('home');
    setEditingProfile(false);
    setScreen('welcome');
  }

  function openSettings() {
    setReturnScreen(screen === 'privacy' ? returnScreen : screen);
    setScreen('settings');
  }

  function openPrivacy() {
    setReturnScreen(screen === 'settings' ? 'settings' : screen);
    setScreen('privacy');
  }

  function openEditProfile() {
    setEditingProfile(true);
    setReturnScreen(screen);
    setScreen('registration');
  }

  if (screen === 'boot') {
    return (
      <BootScreen
        onComplete={handleBootComplete}
        reduceMotion={vault.settings.reduceMotion}
      />
    );
  }

  if (screen === 'welcome') {
    return (
      <WelcomeScreen
        onStartRegistration={() => {
          setEditingProfile(false);
          setReturnScreen('welcome');
          setScreen('registration');
        }}
        onContinueAsGuest={handleContinueAsGuest}
        onOpenPrivacy={openPrivacy}
      />
    );
  }

  if (screen === 'registration') {
    return (
      <RegistrationScreen
        existingProfile={editingProfile ? activeProfile : null}
        onSave={handleSaveProfile}
        onBack={() => {
          setEditingProfile(false);
          setScreen(returnScreen === 'registration' ? 'welcome' : returnScreen);
        }}
        onContinueAsGuest={handleContinueAsGuest}
      />
    );
  }

  if (screen === 'privacy') {
    return (
      <PrivacyScreen
        vault={vault}
        storageBytes={storageBytes}
        onClearChatHistory={handleClearChatHistory}
        onEraseAllData={handleEraseAllData}
        onBack={() => {
          if (returnScreen === 'settings' && activeProfile) {
            setScreen('settings');
          } else if (activeProfile) {
            setScreen('app');
          } else {
            setScreen('welcome');
          }
        }}
      />
    );
  }

  if (screen === 'settings' && activeProfile) {
    return (
      <SettingsScreen
        profile={activeProfile}
        settings={vault.settings}
        storageBytes={storageBytes}
        onUpdateSettings={handleUpdateSettings}
        onUpdateBudget={handleUpdateBudget}
        onEditProfile={openEditProfile}
        onOpenPrivacy={openPrivacy}
        onBack={() => setScreen('app')}
      />
    );
  }

  // Fallback guard if profile is absent inside app view
  if (!activeProfile) {
    return (
      <WelcomeScreen
        onStartRegistration={() => {
          setEditingProfile(false);
          setReturnScreen('welcome');
          setScreen('registration');
        }}
        onContinueAsGuest={handleContinueAsGuest}
        onOpenPrivacy={openPrivacy}
      />
    );
  }

  return (
    <AppShell
      activeTab={activeTab}
      onSelectTab={(tab) => {
        setActiveTab(tab);
        if (tab !== 'missions') setActiveMissionId(null);
      }}
      onOpenSettings={openSettings}
    >
      {activeTab === 'home' && (
        <DashboardScreen
          profile={activeProfile}
          missions={missions}
          progressMap={vault.missionProgress}
          minutesToday={minutesToday}
          subjectMasteries={subjectMasteries}
          onStartMission={(missionId) => {
            setActiveMissionId(missionId);
            setActiveTab('missions');
          }}
          onLogStudyMinutes={handleLogStudyMinutes}
          onNavigateTab={setActiveTab}
          onOpenPrivacy={openPrivacy}
        />
      )}

      {activeTab === 'missions' && (
        <MissionsScreen
          missions={missions}
          progressMap={vault.missionProgress}
          activeMissionId={activeMissionId}
          subjectFilter={missionSubjectFilter}
          offlineHintsEnabled={vault.settings.offlineHintsEnabled}
          onSelectMission={setActiveMissionId}
          onChangeSubjectFilter={setMissionSubjectFilter}
          onRecordAttempt={handleRecordMissionAttempt}
        />
      )}

      {activeTab === 'universe' && (
        <UniverseScreen
          subjectMasteries={subjectMasteries}
          missions={missions}
          onJumpToSubjectMissions={(subjectId) => {
            setMissionSubjectFilter(subjectId);
            setActiveMissionId(null);
            setActiveTab('missions');
          }}
        />
      )}

      {activeTab === 'jarvis' && (
        <JarvisScreen
          profile={activeProfile}
          messages={vault.jarvisMessages}
          preferredLanguageNote={vault.settings.preferredLanguageNote}
          onAppendMessage={handleAppendJarvisMessage}
          onClearHistory={handleClearChatHistory}
        />
      )}

      {activeTab === 'hero' && (
        <HeroScreen
          profile={activeProfile}
          progressMap={vault.missionProgress}
          subjectMasteries={subjectMasteries}
          totalStudyMinutes={totalStudyMinutes}
          onEditProfile={openEditProfile}
          onOpenSettings={openSettings}
          onOpenPrivacy={openPrivacy}
        />
      )}
    </AppShell>
  );
}
