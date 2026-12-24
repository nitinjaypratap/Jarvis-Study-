import { useEffect, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  CircleAlert,
  Lightbulb,
  RotateCcw,
} from 'lucide-react';
import type {
  AnswerEvaluation,
  MissionDefinition,
  MissionProgress,
  SubjectId,
} from '../../domain/models';
import { evaluateMissionAnswer } from '../../domain/rules';
import { getSubjectMeta } from '../../data/curriculum';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';
import { StatusLabel } from '../components/StatusLabel';

interface MissionsScreenProps {
  missions: MissionDefinition[];
  progressMap: Record<string, MissionProgress>;
  activeMissionId: string | null;
  subjectFilter: SubjectId | 'all';
  offlineHintsEnabled: boolean;
  onSelectMission: (missionId: string | null) => void;
  onChangeSubjectFilter: (filter: SubjectId | 'all') => void;
  onRecordAttempt: (
    mission: MissionDefinition,
    isCorrect: boolean,
    xpAwarded: number,
    nextStatus: 'recovery' | 'completed',
    evidenceNote: string
  ) => void;
}

type StatusFilter = 'all' | 'ready' | 'recovery' | 'completed';

export function MissionsScreen({
  missions,
  progressMap,
  activeMissionId,
  subjectFilter,
  offlineHintsEnabled,
  onSelectMission,
  onChangeSubjectFilter,
  onRecordAttempt,
}: MissionsScreenProps) {
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('all');
  const [selectedOption, setSelectedOption] = useState<number | null>(null);
  const [evidenceNote, setEvidenceNote] = useState('');
  const [showHint, setShowHint] = useState(false);
  const [evaluation, setEvaluation] = useState<AnswerEvaluation | null>(null);

  const activeMission = missions.find((m) => m.id === activeMissionId) ?? null;

  useEffect(() => {
    setSelectedOption(null);
    setEvidenceNote('');
    setShowHint(false);
    setEvaluation(null);
  }, [activeMissionId]);

  const filteredMissions = missions.filter((mission) => {
    const status = progressMap[mission.id]?.status ?? 'ready';
    if (statusFilter !== 'all' && status !== statusFilter) return false;
    if (subjectFilter !== 'all' && mission.subject !== subjectFilter) return false;
    return true;
  });

  if (activeMission) {
    const meta = getSubjectMeta(activeMission.subject);
    const existing = progressMap[activeMission.id];
    const earnedAlready = (existing?.xpEarned ?? 0) > 0;

    function handleVerify() {
      if (selectedOption === null) return;
      const result = evaluateMissionAnswer(activeMission!, selectedOption, existing);
      setEvaluation(result);
      onRecordAttempt(
        activeMission!,
        result.isCorrect,
        result.xpAwarded,
        result.nextStatus === 'completed' ? 'completed' : 'recovery',
        evidenceNote
      );
    }

    function handleRetry() {
      setSelectedOption(null);
      setEvaluation(null);
    }

    return (
      <div className="space-y-6 animate-enter max-w-3xl">
        <div className="flex items-center justify-between gap-4">
          <button
            type="button"
            onClick={() => onSelectMission(null)}
            className="inline-flex items-center gap-2 text-sm text-slate-300 hover:text-[#E8EEF7] min-h-[44px] cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" aria-hidden="true" />
            <span>Back to Missions</span>
          </button>

          <span className="text-xs text-slate-400 tabular-nums">
            {meta.name} · {activeMission.difficulty} · {activeMission.xpReward} XP
          </span>
        </div>

        <GlowCard className="p-6 sm:p-8 space-y-6">
          <div className="space-y-2">
            <div className="flex items-center justify-between gap-3 flex-wrap">
              <p className="text-xs font-medium text-[#00E5FF]">
                {activeMission.chapter}
              </p>
              {existing?.status === 'completed' ? (
                <StatusLabel tone="good" label="Previously verified" />
              ) : existing?.status === 'recovery' ? (
                <StatusLabel tone="warning" label="In recovery" />
              ) : (
                <span className="text-xs text-slate-400">
                  Evidence required for XP
                </span>
              )}
            </div>
            <h1 className="text-2xl font-bold text-[#E8EEF7]">
              {activeMission.title}
            </h1>
          </div>

          <div className="p-4 rounded-[12px] bg-[#0A0E1A]/80 border border-slate-800/90">
            <p className="text-base text-[#E8EEF7] leading-relaxed">
              {activeMission.question.prompt}
            </p>
          </div>

          {/* Options */}
          <fieldset className="space-y-2.5" disabled={evaluation !== null}>
            <legend className="sr-only">Choose the best answer</legend>
            {activeMission.question.options.map((opt, idx) => {
              const isSelected = selectedOption === idx;
              const isCorrectChoice = idx === activeMission.question.correctIndex;
              let optionStyle =
                'border-slate-700/80 bg-[#0A0E1A]/60 text-slate-200 hover:border-slate-500';

              if (evaluation) {
                if (isCorrectChoice) {
                  optionStyle =
                    'border-[#34D399]/70 bg-[#34D399]/10 text-[#E8EEF7]';
                } else if (isSelected && !evaluation.isCorrect) {
                  optionStyle =
                    'border-[#F87171]/70 bg-[#F87171]/10 text-[#FCA5A5]';
                } else {
                  optionStyle =
                    'border-slate-800 bg-[#0A0E1A]/40 text-slate-500';
                }
              } else if (isSelected) {
                optionStyle =
                  'border-[#00E5FF] bg-[#00E5FF]/12 text-[#E8EEF7]';
              }

              return (
                <button
                  key={opt}
                  type="button"
                  onClick={() => setSelectedOption(idx)}
                  aria-pressed={isSelected}
                  className={`w-full min-h-[48px] px-4 py-3 rounded-[12px] border text-left text-sm flex items-center gap-3 transition-colors cursor-pointer disabled:cursor-default ${optionStyle}`}
                >
                  <span className="font-mono text-xs text-slate-400 shrink-0 w-5">
                    {String.fromCharCode(65 + idx)}.
                  </span>
                  <span className="flex-1">{opt}</span>
                </button>
              );
            })}
          </fieldset>

          {/* Optional evidence note */}
          {!evaluation && (
            <div className="space-y-2">
              <label
                htmlFor="evidence-note"
                className="block text-xs text-slate-400"
              >
                Optional: write your reasoning in one line (saved locally)
              </label>
              <input
                id="evidence-note"
                type="text"
                value={evidenceNote}
                onChange={(e) => setEvidenceNote(e.target.value)}
                maxLength={200}
                placeholder="e.g., Plugged values into D = b² - 4ac"
                className="w-full h-11 rounded-[12px] bg-[#0A0E1A] border border-slate-700/80 px-3.5 text-sm text-[#E8EEF7] placeholder:text-slate-500 focus:border-[#00E5FF] focus:outline-none"
              />
            </div>
          )}

          {/* Offline Hint */}
          {offlineHintsEnabled && !evaluation && (
            <div>
              {showHint ? (
                <div className="p-3.5 rounded-[12px] bg-[#BB86FC]/10 border border-[#BB86FC]/30 text-sm text-slate-200">
                  <span className="font-medium text-[#BB86FC]">Hint: </span>
                  {activeMission.question.hint}
                </div>
              ) : (
                <button
                  type="button"
                  onClick={() => setShowHint(true)}
                  className="inline-flex items-center gap-1.5 text-xs text-[#BB86FC] hover:text-[#D0A8FF] min-h-[36px] cursor-pointer"
                >
                  <Lightbulb className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Show Offline Hint</span>
                </button>
              )}
            </div>
          )}

          {/* Honest Feedback Panel */}
          {evaluation && (
            <div
              role="status"
              aria-live="polite"
              className={`p-5 rounded-[14px] border space-y-2.5 ${
                evaluation.isCorrect
                  ? 'border-[#34D399]/40 bg-[#34D399]/8'
                  : 'border-[#F87171]/40 bg-[#F87171]/8'
              }`}
            >
              <div className="flex items-center justify-between gap-3 flex-wrap">
                <div className="flex items-center gap-2">
                  {evaluation.isCorrect ? (
                    <CheckCircle2
                      className="w-5 h-5 text-[#34D399] shrink-0"
                      aria-hidden="true"
                    />
                  ) : (
                    <CircleAlert
                      className="w-5 h-5 text-[#F87171] shrink-0"
                      aria-hidden="true"
                    />
                  )}
                  <h2 className="text-sm font-semibold text-[#E8EEF7]">
                    {evaluation.feedbackTitle}
                  </h2>
                </div>
                <span
                  className={`font-mono text-xs font-medium tabular-nums ${
                    evaluation.xpAwarded > 0 ? 'text-[#34D399]' : 'text-slate-300'
                  }`}
                >
                  {evaluation.xpAwarded > 0
                    ? `+${evaluation.xpAwarded} XP earned`
                    : '0 XP awarded'}
                </span>
              </div>

              <p className="text-sm text-slate-200 leading-relaxed">
                {evaluation.feedbackBody}
              </p>

              {evaluation.recoveryAction && (
                <p className="text-xs text-[#FBBF24] pt-1">
                  {evaluation.recoveryAction}
                </p>
              )}

              <div className="pt-2 border-t border-slate-700/50 text-xs text-slate-400">
                <span className="font-medium text-slate-300">Key idea: </span>
                {activeMission.offlineKeyIdea}
              </div>
            </div>
          )}

          {/* Action bar */}
          <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
            {!evaluation ? (
              <>
                <span className="text-xs text-slate-400">
                  {earnedAlready
                    ? 'Review attempt (XP already earned)'
                    : 'No free XP — honest check required'}
                </span>
                <GradientButton
                  onClick={handleVerify}
                  disabled={selectedOption === null}
                >
                  <span>Verify Answer</span>
                  <ArrowRight className="w-4 h-4" aria-hidden="true" />
                </GradientButton>
              </>
            ) : (
              <div className="flex flex-wrap items-center gap-3 w-full justify-end">
                {!evaluation.isCorrect && (
                  <GradientButton variant="secondary" onClick={handleRetry}>
                    <RotateCcw className="w-4 h-4" aria-hidden="true" />
                    <span>Try Recovery Again</span>
                  </GradientButton>
                )}
                <GradientButton onClick={() => onSelectMission(null)}>
                  <span>Return to Missions</span>
                </GradientButton>
              </div>
            )}
          </div>
        </GlowCard>
      </div>
    );
  }

  return (
    <div className="space-y-6 animate-enter">
      <div className="space-y-1">
        <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7]">
          Study Missions
        </h1>
        <p className="text-sm text-slate-400">
          Every mission runs 100% offline. XP unlocks only when you verify real understanding.
        </p>
      </div>

      {/* Interactive Status Filter Controls */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div
          className="inline-flex items-center gap-1 p-1 rounded-[12px] bg-[#11172A] border border-slate-800/90 overflow-x-auto max-w-full"
          role="tablist"
          aria-label="Filter missions by status"
        >
          {(
            [
              { id: 'all', label: 'All' },
              { id: 'ready', label: 'Ready' },
              { id: 'recovery', label: 'Recovery' },
              { id: 'completed', label: 'Verified' },
            ] as const
          ).map((tab) => {
            const active = statusFilter === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setStatusFilter(tab.id)}
                className={`px-3.5 py-2 text-xs font-medium rounded-[9px] whitespace-nowrap shrink-0 min-h-[36px] transition-colors cursor-pointer ${
                  active
                    ? 'bg-[#00E5FF]/15 text-[#00E5FF]'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                {tab.label}
              </button>
            );
          })}
        </div>

        <label className="sr-only" htmlFor="subject-filter">
          Filter by subject
        </label>
        <select
          id="subject-filter"
          value={subjectFilter}
          onChange={(e) => onChangeSubjectFilter(e.target.value as SubjectId | 'all')}
          className="h-10 rounded-[12px] bg-[#11172A] border border-slate-800/90 px-3.5 text-xs text-[#E8EEF7] focus:border-[#00E5FF] focus:outline-none"
        >
          <option value="all">All Subjects</option>
          <option value="mathematics">Mathematics</option>
          <option value="physics">Physics</option>
          <option value="chemistry">Chemistry</option>
          <option value="biology">Biology</option>
          <option value="english">English</option>
          <option value="social_science">Social Science</option>
        </select>
      </div>

      {/* Mission Cards */}
      {filteredMissions.length === 0 ? (
        <GlowCard subtle className="p-8 text-center space-y-2">
          <p className="text-base font-medium text-[#E8EEF7]">
            No missions match this filter
          </p>
          <p className="text-sm text-slate-400">
            Switch the status or subject filter to see available chapters.
          </p>
        </GlowCard>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {filteredMissions.map((mission) => {
            const meta = getSubjectMeta(mission.subject);
            const prog = progressMap[mission.id];
            const status = prog?.status ?? 'ready';

            return (
              <GlowCard
                key={mission.id}
                subtle
                interactive
                className="p-5 flex flex-col justify-between gap-5"
              >
                <div className="space-y-2.5">
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs text-slate-400">
                      {meta.name} · {mission.difficulty}
                    </span>
                    {status === 'completed' ? (
                      <StatusLabel tone="good" label="Verified" />
                    ) : status === 'recovery' ? (
                      <StatusLabel tone="warning" label="Recovery" />
                    ) : (
                      <span className="font-mono text-xs text-[#00E5FF] tabular-nums">
                        {mission.xpReward} XP
                      </span>
                    )}
                  </div>

                  <h2 className="text-lg font-semibold text-[#E8EEF7]">
                    {mission.title}
                  </h2>

                  <p className="text-xs text-slate-400">
                    {mission.chapter} · {mission.estimatedMinutes} min
                    {prog && prog.attempts > 0
                      ? ` · ${prog.attempts} attempt${prog.attempts === 1 ? '' : 's'}`
                      : ''}
                  </p>
                </div>

                <div className="flex items-center justify-between gap-3 pt-2 border-t border-slate-800/70">
                  <span className="text-xs text-slate-400">
                    {status === 'completed'
                      ? 'Earned locally'
                      : status === 'recovery'
                      ? 'Review & retry'
                      : 'Ready offline'}
                  </span>
                  <GradientButton
                    size="sm"
                    variant={status === 'completed' ? 'secondary' : 'primary'}
                    onClick={() => onSelectMission(mission.id)}
                  >
                    <span>
                      {status === 'recovery'
                        ? 'Recover'
                        : status === 'completed'
                        ? 'Review'
                        : 'Start'}
                    </span>
                    <ArrowRight className="w-3.5 h-3.5" aria-hidden="true" />
                  </GradientButton>
                </div>
              </GlowCard>
            );
          })}
        </div>
      )}
    </div>
  );
}
