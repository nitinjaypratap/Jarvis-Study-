import { Shield, Settings as SettingsIcon, Edit3, CheckCircle2, Lock } from 'lucide-react';
import type {
  MissionProgress,
  StudentProfile,
  SubjectMastery,
} from '../../domain/models';
import {
  calculateLevel,
  getOverallAccuracy,
  getTotalXp,
} from '../../domain/rules';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';
import { AvatarBadge } from '../components/AvatarBadge';
import { StatusLabel } from '../components/StatusLabel';

interface HeroScreenProps {
  profile: StudentProfile;
  progressMap: Record<string, MissionProgress>;
  subjectMasteries: SubjectMastery[];
  totalStudyMinutes: number;
  onEditProfile: () => void;
  onOpenSettings: () => void;
  onOpenPrivacy: () => void;
}

export function HeroScreen({
  profile,
  progressMap,
  subjectMasteries,
  totalStudyMinutes,
  onEditProfile,
  onOpenSettings,
  onOpenPrivacy,
}: HeroScreenProps) {
  const totalXp = getTotalXp(progressMap);
  const levelInfo = calculateLevel(totalXp);
  const accuracy = getOverallAccuracy(progressMap);

  const completedList = Object.values(progressMap).filter(
    (p) => p.status === 'completed'
  );
  const recoveryWins = completedList.filter((p) => p.wrongAttempts > 0).length;

  const milestones = [
    {
      title: 'First Verified Proof',
      criteria: 'Verify 1 mission with a correct answer.',
      unlocked: completedList.length >= 1,
    },
    {
      title: 'Recovery Builder',
      criteria: 'Correct a missed concept and complete its recovery.',
      unlocked: recoveryWins >= 1,
    },
    {
      title: 'Multi-Subject Explorer',
      criteria: 'Earn verified XP in at least 3 different subjects.',
      unlocked:
        subjectMasteries.filter((s) => s.completedMissions > 0).length >= 3,
    },
    {
      title: 'Consistent Recall',
      criteria: 'Reach 200+ earned XP through evidence-backed practice.',
      unlocked: totalXp >= 200,
    },
  ];

  return (
    <div className="space-y-6 animate-enter">
      {/* Hero identity header */}
      <GlowCard className="p-6 sm:p-8 flex flex-col sm:flex-row sm:items-center justify-between gap-6">
        <div className="flex items-center gap-5 min-w-0">
          <AvatarBadge avatarId={profile.avatarId} size="lg" alt={`${profile.name} crest`} />
          <div className="space-y-1 min-w-0">
            <p className="text-xs font-medium text-[#00E5FF]">
              Level {levelInfo.level} · {levelInfo.title}
            </p>
            <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7] truncate">
              {profile.name}
            </h1>
            <p className="text-sm text-slate-400">
              Class {profile.studentClass} · {profile.board} · {profile.goal}
              {profile.isGuest ? ' · Local Guest' : ''}
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2 shrink-0">
          <GradientButton size="sm" variant="secondary" onClick={onEditProfile}>
            <Edit3 className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Edit Profile</span>
          </GradientButton>
          <GradientButton size="sm" variant="ghost" onClick={onOpenSettings}>
            <SettingsIcon className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Settings</span>
          </GradientButton>
        </div>
      </GlowCard>

      {/* Level bar & core stats */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        <GlowCard subtle className="lg:col-span-5 p-6 space-y-4">
          <h2 className="text-base font-semibold text-[#E8EEF7]">
            Verified Progression
          </h2>

          <div className="space-y-2">
            <div className="flex items-baseline justify-between">
              <span className="font-mono text-3xl font-bold text-[#E8EEF7] tabular-nums">
                {levelInfo.totalXp} XP
              </span>
              <span className="font-mono text-xs text-slate-400 tabular-nums">
                {levelInfo.currentLevelXp} / {levelInfo.nextLevelXpRequired} to Lv. {levelInfo.level + 1}
              </span>
            </div>
            <div className="h-2.5 w-full rounded-full bg-slate-800 overflow-hidden">
              <div
                className="h-full rounded-full bg-gradient-to-r from-[#00E5FF] to-[#BB86FC] transition-all duration-300"
                style={{ width: `${levelInfo.progressPercent}%` }}
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4 pt-3 border-t border-slate-800/80">
            <div>
              <p className="text-xs text-slate-400">Honest Accuracy</p>
              <p className="font-mono text-xl font-semibold text-[#E8EEF7] tabular-nums mt-0.5">
                {accuracy.totalAttempts > 0 ? `${accuracy.percent}%` : '—'}
              </p>
              <div className="mt-1">
                <StatusLabel tone={accuracy.status} label={accuracy.label} />
              </div>
            </div>
            <div>
              <p className="text-xs text-slate-400">Recovery Wins</p>
              <p className="font-mono text-xl font-semibold text-[#E8EEF7] tabular-nums mt-0.5">
                {recoveryWins}
              </p>
              <p className="text-xs text-slate-400 mt-1 tabular-nums">
                {totalStudyMinutes} min logged total
              </p>
            </div>
          </div>
        </GlowCard>

        {/* Evidence-based milestones */}
        <GlowCard subtle className="lg:col-span-7 p-6 space-y-4">
          <div>
            <h2 className="text-base font-semibold text-[#E8EEF7]">
              Earned Milestones
            </h2>
            <p className="text-xs text-slate-400 mt-0.5">
              Zero login-streak badges — milestones unlock only through real academic evidence.
            </p>
          </div>

          <div className="divide-y divide-slate-800/80">
            {milestones.map((m) => (
              <div key={m.title} className="py-3 flex items-start gap-3">
                {m.unlocked ? (
                  <CheckCircle2
                    className="w-4 h-4 text-[#34D399] shrink-0 mt-0.5"
                    aria-hidden="true"
                  />
                ) : (
                  <Lock
                    className="w-4 h-4 text-slate-500 shrink-0 mt-0.5"
                    aria-hidden="true"
                  />
                )}
                <div className="flex-1 min-w-0">
                  <p
                    className={`text-sm font-medium ${
                      m.unlocked ? 'text-[#E8EEF7]' : 'text-slate-400'
                    }`}
                  >
                    {m.title}
                  </p>
                  <p className="text-xs text-slate-500">{m.criteria}</p>
                </div>
                <span
                  className={`text-xs whitespace-nowrap shrink-0 ${
                    m.unlocked ? 'text-[#34D399]' : 'text-slate-500'
                  }`}
                >
                  {m.unlocked ? 'Unlocked' : 'Locked'}
                </span>
              </div>
            ))}
          </div>
        </GlowCard>
      </div>

      {/* Quick link to Privacy & Safety */}
      <GlowCard subtle className="p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-start gap-3">
          <Shield className="w-5 h-5 text-[#00E5FF] shrink-0 mt-0.5" aria-hidden="true" />
          <div>
            <h2 className="text-sm font-semibold text-[#E8EEF7]">
              Privacy &amp; Safety Center
            </h2>
            <p className="text-xs text-slate-400">
              Review all local data stored on this device, export a JSON backup, or erase your profile.
            </p>
          </div>
        </div>
        <GradientButton size="sm" variant="secondary" onClick={onOpenPrivacy}>
          Open Safety Center
        </GradientButton>
      </GlowCard>
    </div>
  );
}
