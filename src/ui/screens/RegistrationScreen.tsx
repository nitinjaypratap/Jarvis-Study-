import { useState, type FormEvent } from 'react';
import { ArrowLeft, ArrowRight, UserCheck } from 'lucide-react';
import type {
  AvatarId,
  BoardType,
  StudentProfile,
  StudyGoal,
  SubjectId,
} from '../../domain/models';
import { validateProfileInput } from '../../domain/rules';
import { SUBJECT_CATALOG } from '../../data/curriculum';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';
import { AvatarBadge } from '../components/AvatarBadge';

interface RegistrationScreenProps {
  existingProfile?: StudentProfile | null;
  onSave: (data: {
    name: string;
    studentClass: number;
    board: BoardType;
    goal: StudyGoal;
    focusSubjects: SubjectId[];
    dailyBudgetMinutes: number;
    avatarId: AvatarId;
  }) => void;
  onBack: () => void;
  onContinueAsGuest?: () => void;
}

const BOARDS: BoardType[] = ['CBSE', 'ICSE', 'State Board'];
const GOALS: StudyGoal[] = [
  'Board Mastery',
  'Concept Clarity',
  'Exam Recovery',
  'Olympiad Prep',
];
const CLASSES = [6, 7, 8, 9, 10, 11, 12];
const AVATARS: { id: AvatarId; label: string }[] = [
  { id: 'scholar', label: 'Scholar' },
  { id: 'orbit', label: 'Orbit' },
  { id: 'prism', label: 'Prism' },
  { id: 'compass', label: 'Compass' },
];

export function RegistrationScreen({
  existingProfile,
  onSave,
  onBack,
  onContinueAsGuest,
}: RegistrationScreenProps) {
  const [name, setName] = useState(existingProfile?.name ?? '');
  const [studentClass, setStudentClass] = useState<number>(existingProfile?.studentClass ?? 10);
  const [board, setBoard] = useState<BoardType>(existingProfile?.board ?? 'CBSE');
  const [goal, setGoal] = useState<StudyGoal>(existingProfile?.goal ?? 'Board Mastery');
  const [focusSubjects, setFocusSubjects] = useState<SubjectId[]>(
    existingProfile?.focusSubjects ?? ['mathematics', 'physics']
  );
  const [dailyBudgetMinutes, setDailyBudgetMinutes] = useState<number>(
    existingProfile?.dailyBudgetMinutes ?? 45
  );
  const [avatarId, setAvatarId] = useState<AvatarId>(existingProfile?.avatarId ?? 'scholar');
  const [errors, setErrors] = useState<Record<string, string>>({});

  function toggleSubject(subjectId: SubjectId) {
    setFocusSubjects((prev) => {
      if (prev.includes(subjectId)) {
        return prev.filter((id) => id !== subjectId);
      }
      return [...prev, subjectId];
    });
    if (errors.focusSubjects) {
      setErrors((prev) => {
        const next = { ...prev };
        delete next.focusSubjects;
        return next;
      });
    }
  }

  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    const validation = validateProfileInput({
      name,
      studentClass,
      board,
      goal,
      focusSubjects,
      dailyBudgetMinutes,
    });

    if (!validation.valid) {
      setErrors(validation.errors);
      return;
    }

    setErrors({});
    onSave({
      name: name.trim(),
      studentClass,
      board,
      goal,
      focusSubjects,
      dailyBudgetMinutes,
      avatarId,
    });
  }

  return (
    <main className="min-h-screen bg-[#0A0E1A] px-4 sm:px-8 py-6 sm:py-10">
      <div className="max-w-3xl mx-auto">
        <div className="flex items-center justify-between gap-4 mb-6">
          <button
            type="button"
            onClick={onBack}
            className="inline-flex items-center gap-2 text-sm text-slate-300 hover:text-[#E8EEF7] min-h-[44px] cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" aria-hidden="true" />
            <span>Back</span>
          </button>

          {onContinueAsGuest && !existingProfile && (
            <button
              type="button"
              onClick={onContinueAsGuest}
              className="inline-flex items-center gap-1.5 text-sm text-[#00E5FF] hover:text-[#66F0FF] min-h-[44px] cursor-pointer"
            >
              <UserCheck className="w-4 h-4" aria-hidden="true" />
              <span>Use Guest Mode</span>
            </button>
          )}
        </div>

        <div className="mb-6">
          <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7]">
            {existingProfile ? 'Update Student Profile' : 'Create Local Student Profile'}
          </h1>
          <p className="mt-1.5 text-sm text-slate-400">
            Stored strictly on this device. No email, phone number, or password required.
          </p>
        </div>

        <GlowCard className="p-5 sm:p-8">
          <form onSubmit={handleSubmit} className="space-y-6" noValidate>
            {/* Display Name */}
            <div className="space-y-2">
              <label
                htmlFor="student-name"
                className="block text-sm font-medium text-[#E8EEF7]"
              >
                Display Name
              </label>
              <input
                id="student-name"
                type="text"
                value={name}
                onChange={(e) => {
                  setName(e.target.value);
                  if (errors.name) {
                    setErrors((prev) => {
                      const next = { ...prev };
                      delete next.name;
                      return next;
                    });
                  }
                }}
                placeholder="e.g., Aarav Sharma"
                maxLength={40}
                autoComplete="given-name"
                className="w-full h-12 rounded-[12px] bg-[#0A0E1A] border border-slate-700/80 px-4 text-sm text-[#E8EEF7] placeholder:text-slate-500 focus:border-[#00E5FF] focus:outline-none"
              />
              {errors.name && (
                <p className="text-xs text-[#F87171]" role="alert">
                  {errors.name}
                </p>
              )}
            </div>

            {/* Avatar Crest */}
            <div className="space-y-2.5">
              <span className="block text-sm font-medium text-[#E8EEF7]">
                Hero Emblem
              </span>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                {AVATARS.map((item) => {
                  const active = avatarId === item.id;
                  return (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => setAvatarId(item.id)}
                      aria-pressed={active}
                      className={`flex items-center gap-3 p-2.5 rounded-[12px] border text-left transition-colors min-h-[56px] cursor-pointer ${
                        active
                          ? 'border-[#00E5FF] bg-[#00E5FF]/10 text-[#E8EEF7]'
                          : 'border-slate-700/70 bg-[#0A0E1A]/60 text-slate-300 hover:border-slate-500'
                      }`}
                    >
                      <AvatarBadge avatarId={item.id} size="sm" alt="" decorative />
                      <span className="text-sm font-medium">{item.label}</span>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Class Selection */}
            <div className="space-y-2.5">
              <span className="block text-sm font-medium text-[#E8EEF7]">
                Current Class
              </span>
              <div className="grid grid-cols-4 sm:grid-cols-7 gap-2">
                {CLASSES.map((cls) => {
                  const active = studentClass === cls;
                  return (
                    <button
                      key={cls}
                      type="button"
                      onClick={() => setStudentClass(cls)}
                      aria-pressed={active}
                      className={`h-11 rounded-[12px] border text-sm font-medium tabular-nums transition-colors cursor-pointer ${
                        active
                          ? 'border-[#00E5FF] bg-[#00E5FF]/15 text-[#00E5FF]'
                          : 'border-slate-700/70 bg-[#0A0E1A]/60 text-slate-300 hover:border-slate-500'
                      }`}
                    >
                      {cls}
                    </button>
                  );
                })}
              </div>
              {errors.studentClass && (
                <p className="text-xs text-[#F87171]" role="alert">
                  {errors.studentClass}
                </p>
              )}
            </div>

            {/* Board & Goal */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-5">
              <div className="space-y-2">
                <label
                  htmlFor="student-board"
                  className="block text-sm font-medium text-[#E8EEF7]"
                >
                  Education Board
                </label>
                <select
                  id="student-board"
                  value={board}
                  onChange={(e) => setBoard(e.target.value as BoardType)}
                  className="w-full h-12 rounded-[12px] bg-[#0A0E1A] border border-slate-700/80 px-4 text-sm text-[#E8EEF7] focus:border-[#00E5FF] focus:outline-none"
                >
                  {BOARDS.map((b) => (
                    <option key={b} value={b}>
                      {b}
                    </option>
                  ))}
                </select>
              </div>

              <div className="space-y-2">
                <label
                  htmlFor="student-goal"
                  className="block text-sm font-medium text-[#E8EEF7]"
                >
                  Primary Study Goal
                </label>
                <select
                  id="student-goal"
                  value={goal}
                  onChange={(e) => setGoal(e.target.value as StudyGoal)}
                  className="w-full h-12 rounded-[12px] bg-[#0A0E1A] border border-slate-700/80 px-4 text-sm text-[#E8EEF7] focus:border-[#00E5FF] focus:outline-none"
                >
                  {GOALS.map((g) => (
                    <option key={g} value={g}>
                      {g}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {/* Focus Subjects */}
            <div className="space-y-2.5">
              <span className="block text-sm font-medium text-[#E8EEF7]">
                Focus Subjects
              </span>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
                {SUBJECT_CATALOG.map((subject) => {
                  const selected = focusSubjects.includes(subject.id);
                  return (
                    <button
                      key={subject.id}
                      type="button"
                      onClick={() => toggleSubject(subject.id)}
                      aria-pressed={selected}
                      className={`min-h-[44px] px-3.5 py-2 rounded-[12px] border text-sm font-medium transition-colors cursor-pointer whitespace-nowrap ${
                        selected
                          ? 'border-[#BB86FC] bg-[#BB86FC]/15 text-[#E8EEF7]'
                          : 'border-slate-700/70 bg-[#0A0E1A]/60 text-slate-400 hover:text-slate-200 hover:border-slate-500'
                      }`}
                    >
                      {subject.name}
                    </button>
                  );
                })}
              </div>
              {errors.focusSubjects && (
                <p className="text-xs text-[#F87171]" role="alert">
                  {errors.focusSubjects}
                </p>
              )}
            </div>

            {/* Healthy Daily Study Budget */}
            <div className="space-y-2.5">
              <div className="flex items-center justify-between">
                <label
                  htmlFor="daily-budget"
                  className="text-sm font-medium text-[#E8EEF7]"
                >
                  Daily Study Budget
                </label>
                <span className="font-mono text-sm text-[#00E5FF] tabular-nums">
                  {dailyBudgetMinutes} min
                </span>
              </div>
              <input
                id="daily-budget"
                type="range"
                min={15}
                max={120}
                step={5}
                value={dailyBudgetMinutes}
                onChange={(e) => setDailyBudgetMinutes(Number(e.target.value))}
                className="w-full accent-[#00E5FF] cursor-pointer"
              />
              <p className="text-xs text-slate-400">
                Anti-addiction cap: JARVIS reminds you to rest once you hit your daily limit.
              </p>
              {errors.dailyBudgetMinutes && (
                <p className="text-xs text-[#F87171]" role="alert">
                  {errors.dailyBudgetMinutes}
                </p>
              )}
            </div>

            <div className="pt-2 flex flex-col sm:flex-row gap-3 justify-end">
              <GradientButton variant="secondary" onClick={onBack}>
                Cancel
              </GradientButton>
              <GradientButton type="submit" size="md">
                <span>
                  {existingProfile ? 'Save Profile' : 'Enter Command Center'}
                </span>
                <ArrowRight className="w-4 h-4" aria-hidden="true" />
              </GradientButton>
            </div>
          </form>
        </GlowCard>
      </div>
    </main>
  );
}
