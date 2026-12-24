import { useEffect, useState } from 'react';
import {
  ArrowRight,
  Clock,
  Pause,
  Play,
  RotateCcw,
  Check,
  Shield,
  BookOpen,
} from 'lucide-react';
import type {
  MissionDefinition,
  MissionProgress,
  NavTab,
  StudentProfile,
  SubjectMastery,
} from '../../domain/models';
import {
  calculateLevel,
  getOverallAccuracy,
  getTotalXp,
  getWellnessStatus,
} from '../../domain/rules';
import { getSubjectMeta } from '../../data/curriculum';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';
import { StatusLabel } from '../components/StatusLabel';
import { AvatarBadge } from '../components/AvatarBadge';

interface DashboardScreenProps {
  profile: StudentProfile;
  missions: MissionDefinition[];
  progressMap: Record<string, MissionProgress>;
  minutesToday: number;
  subjectMasteries: SubjectMastery[];
  onStartMission: (missionId: string) => void;
  onLogStudyMinutes: (minutes: number, label: string) => void;
  onNavigateTab: (tab: NavTab) => void;
  onOpenPrivacy: () => void;
}

export function DashboardScreen({
  profile,
  missions,
  progressMap,
  minutesToday,
  subjectMasteries,
  onStartMission,
  onLogStudyMinutes,
  onNavigateTab,
  onOpenPrivacy,
}: DashboardScreenProps) {
  const totalXp = getTotalXp(progressMap);
  const levelInfo = calculateLevel(totalXp);
  const accuracy = getOverallAccuracy(progressMap);
  const wellness = getWellnessStatus(minutesToday, profile.dailyBudgetMinutes);

  const recoveryMissions = missions.filter(
    (m) => progressMap[m.id]?.status === 'recovery'
  );
  const completedCount = missions.filter(
    (m) => progressMap[m.id]?.status === 'completed'
  ).length;

  const focusMission =
    recoveryMissions[0] ??
    missions.find(
      (m) =>
        progressMap[m.id]?.status !== 'completed' &&
        profile.focusSubjects.includes(m.subject)
    ) ??
    missions.find((m) => progressMap[m.id]?.status !== 'completed') ??
    missions[0];

  // Offline Focus Timer (respects daily budget)
  const [secondsElapsed, setSecondsElapsed] = useState(0);
  const [timerRunning, setTimerRunning] = useState(false);

  useEffect(() => {
    if (!timerRunning) return;
    const id = window.setInterval(() => {
      setSecondsElapsed((prev) => prev + 1);
    }, 1000);
    return () => window.clearInterval(id);
  }, [timerRunning]);

  const formattedClock = `${String(Math.floor(secondsElapsed / 60)).padStart(2, '0')}:${String(
    secondsElapsed % 60
  ).padStart(2, '0')}`;

  function handleSaveSession() {
    const minutes = Math.max(1, Math.round(secondsElapsed / 60));
    onLogStudyMinutes(minutes, 'Focused study block');
    setTimerRunning(false);
    setSecondsElapsed(0);
  }

  const focusMeta = focusMission ? getSubjectMeta(focusMission.subject) : null;
  const focusProgress = focusMission ? progressMap[focusMission.id] : undefined;

  return (
    <div className="space-y-6 animate-enter">
      {/* Greeting row */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-4 min-w-0">
          <AvatarBadge avatarId={profile.avatarId} size="md" alt={`${profile.name} emblem`} />
          <div className="min-w-0">
            <h1 className="text-xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7] leading-tight">
              Welcome back, {profile.name}
            </h1>
            <p className="mt-0.5 text-sm text-slate-400">
              Class {profile.studentClass} · {profile.board} · {profile.goal}
              {profile.isGuest ? ' · Guest Mode' : ''}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2 shrink-0">
          <GradientButton variant="secondary" size="sm" onClick={onOpenPrivacy}>
            <Shield className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Safety Center</span>
          </GradientButton>
        </div>
      </div>

      {/* Main focal hero + timer split */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        <GlowCard className="lg:col-span-7 p-6 flex flex-col justify-between gap-6">
          <div className="space-y-3">
            <div className="flex items-center justify-between gap-3 flex-wrap">
              <span className="text-xs font-medium text-[#00E5FF]">
                {recoveryMissions.length > 0 ? 'Recovery priority' : 'Next focus mission'}
              </span>
              {focusProgress?.status === 'recovery' ? (
                <StatusLabel tone="warning" label="Needs recovery" />
              ) : focusProgress?.status === 'completed' ? (
                <StatusLabel tone="good" label="Verified" />
              ) : (
                <span className="text-xs text-slate-400 tabular-nums">
                  {focusMission?.estimatedMinutes ?? 5} min · {focusMission?.xpReward ?? 60} XP if verified
                </span>
              )}
            </div>

            {focusMission && focusMeta ? (
              <>
                <h2 className="text-xl sm:text-2xl font-bold text-[#E8EEF7]">
                  {focusMission.title}
                </h2>
                <p className="text-sm text-slate-300 leading-relaxed max-w-xl">
                  {focusMeta.name} · {focusMission.chapter}. Complete the concept check honestly — XP is awarded only when your understanding is verified.
                </p>
              </>
            ) : (
              <p className="text-sm text-slate-300">
                All local missions are ready in the Missions tab.
              </p>
            )}
          </div>

          <div className="flex flex-wrap items-center gap-3">
            {focusMission && (
              <GradientButton onClick={() => onStartMission(focusMission.id)}>
                <span>
                  {focusProgress?.status === 'recovery'
                    ? 'Retry Recovery Mission'
                    : focusProgress?.status === 'completed'
                    ? 'Review Mission'
                    : 'Start Mission'}
                </span>
                <ArrowRight className="w-4 h-4" aria-hidden="true" />
              </GradientButton>
            )}
            <GradientButton variant="secondary" onClick={() => onNavigateTab('missions')}>
              <BookOpen className="w-4 h-4" aria-hidden="true" />
              <span>View All Missions</span>
            </GradientButton>
          </div>
        </GlowCard>

        {/* Anti-addiction Focus Timer */}
        <GlowCard subtle className="lg:col-span-5 p-6 flex flex-col justify-between gap-5">
          <div className="space-y-2">
            <div className="flex items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#E8EEF7] inline-flex items-center gap-2">
                <Clock className="w-4 h-4 text-[#BB86FC]" aria-hidden="true" />
                <span>Offline Focus Timer</span>
              </h2>
              <StatusLabel tone={wellness.status} label={wellness.label} />
            </div>
            <p className="text-xs text-slate-400 leading-relaxed">
              {wellness.guidance}
            </p>
          </div>

          <div className="flex items-baseline justify-between gap-4 py-1">
            <span
              className="font-mono text-4xl font-semibold tracking-tight text-[#E8EEF7] tabular-nums"
              aria-live="off"
            >
              {formattedClock}
            </span>
            <span className="text-xs text-slate-400 tabular-nums text-right">
              Today: {minutesToday} / {profile.dailyBudgetMinutes} min
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <GradientButton
              size="sm"
              variant="secondary"
              onClick={() => setTimerRunning((prev) => !prev)}
            >
              {timerRunning ? (
                <>
                  <Pause className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Pause</span>
                </>
              ) : (
                <>
                  <Play className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Start Timer</span>
                </>
              )}
            </GradientButton>

            {secondsElapsed > 0 && (
              <>
                <GradientButton size="sm" variant="secondary" onClick={handleSaveSession}>
                  <Check className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Log Session</span>
                </GradientButton>
                <GradientButton
                  size="sm"
                  variant="ghost"
                  onClick={() => {
                    setTimerRunning(false);
                    setSecondsElapsed(0);
                  }}
                >
                  <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Reset</span>
                </GradientButton>
              </>
            )}
          </div>
        </GlowCard>
      </div>

      {/* Key metrics strip */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <GlowCard subtle className="p-5 space-y-2">
          <p className="text-xs text-slate-400">Level &amp; Rank</p>
          <p className="font-mono text-2xl font-bold text-[#E8EEF7] tabular-nums">
            Lv. {levelInfo.level}
          </p>
          <p className="text-xs text-[#00E5FF]">
            {levelInfo.title} · {levelInfo.totalXp} XP
          </p>
          <div className="h-1.5 w-full rounded-full bg-slate-800 overflow-hidden">
            <div
              className="h-full rounded-full bg-gradient-to-r from-[#00E5FF] to-[#BB86FC] transition-all duration-300"
              style={{ width: `${levelInfo.progressPercent}%` }}
            />
          </div>
        </GlowCard>

        <GlowCard subtle className="p-5 space-y-2">
          <p className="text-xs text-slate-400">Evidence Verified</p>
          <p className="font-mono text-2xl font-bold text-[#E8EEF7] tabular-nums">
            {completedCount} / {missions.length}
          </p>
          <p className="text-xs text-slate-400">
            {recoveryMissions.length} in recovery queue
          </p>
        </GlowCard>

        <GlowCard subtle className="p-5 space-y-2">
          <p className="text-xs text-slate-400">Honest Accuracy</p>
          <p className="font-mono text-2xl font-bold text-[#E8EEF7] tabular-nums">
            {accuracy.totalAttempts > 0 ? `${accuracy.percent}%` : '—'}
          </p>
          <StatusLabel tone={accuracy.status} label={accuracy.label} />
        </GlowCard>

        <GlowCard subtle className="p-5 space-y-2">
          <p className="text-xs text-slate-400">Daily Study Budget</p>
          <p className="font-mono text-2xl font-bold text-[#E8EEF7] tabular-nums">
            {wellness.percentUsed}%
          </p>
          <p className="text-xs text-slate-400 tabular-nums">
            {minutesToday} of {profile.dailyBudgetMinutes} min cap
          </p>
        </GlowCard>
      </div>

      {/* Subject mastery overview */}
      <GlowCard subtle className="p-6 space-y-4">
        <div className="flex items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-semibold text-[#E8EEF7]">
              Subject Mastery Overview
            </h2>
            <p className="text-xs text-slate-400 mt-0.5">
              Calculated strictly from verified mission attempts on this device.
            </p>
          </div>
          <button
            type="button"
            onClick={() => onNavigateTab('universe')}
            className="text-sm text-[#00E5FF] hover:text-[#66F0FF] whitespace-nowrap shrink-0 min-h-[40px] inline-flex items-center gap-1 cursor-pointer"
          >
            <span>Open Universe</span>
            <ArrowRight className="w-3.5 h-3.5" aria-hidden="true" />
          </button>
        </div>

        <div className="divide-y divide-slate-800/80">
          {subjectMasteries.map((item) => {
            const pct =
              item.totalMissions > 0
                ? Math.round((item.completedMissions / item.totalMissions) * 100)
                : 0;
            return (
              <div
                key={item.subjectId}
                className="py-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
              >
                <div className="min-w-0 sm:w-48">
                  <p className="text-sm font-medium text-[#E8EEF7]">{item.name}</p>
                  <p className="text-xs text-slate-400 tabular-nums">
                    {item.completedMissions}/{item.totalMissions} verified
                  </p>
                </div>

                <div className="flex-1 flex items-center gap-3">
                  <div className="h-2 flex-1 rounded-full bg-slate-800/90 overflow-hidden">
                    <div
                      className="h-full rounded-full bg-gradient-to-r from-[#00E5FF] to-[#BB86FC] transition-all duration-300"
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                  <span className="font-mono text-xs text-slate-300 w-10 text-right tabular-nums">
                    {pct}%
                  </span>
                </div>

                <div className="sm:w-44 sm:flex sm:justify-end">
                  <StatusLabel tone={item.status} label={item.statusLabel} />
                </div>
              </div>
            );
          })}
        </div>
      </GlowCard>
    </div>
  );
}
