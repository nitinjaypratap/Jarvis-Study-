import type {
  AnswerEvaluation,
  BoardType,
  ClassBand,
  LevelSummary,
  MissionDefinition,
  MissionProgress,
  StudyGoal,
  SubjectId,
  SubjectMastery,
  WellnessSummary,
} from './models';

export const SUBJECT_NAMES: Record<SubjectId, string> = {
  mathematics: 'Mathematics',
  physics: 'Physics',
  chemistry: 'Chemistry',
  biology: 'Biology',
  english: 'English',
  social_science: 'Social Science',
};

const LEVEL_THRESHOLDS = [
  { minXp: 0, level: 1, title: 'Apprentice' },
  { minXp: 150, level: 2, title: 'Observer' },
  { minXp: 350, level: 3, title: 'Problem Solver' },
  { minXp: 650, level: 4, title: 'Scholar' },
  { minXp: 1050, level: 5, title: 'Tactician' },
  { minXp: 1550, level: 6, title: 'Mentor Candidate' },
  { minXp: 2200, level: 7, title: 'Topper Tier' },
];

export function getClassBand(studentClass: number): ClassBand {
  if (studentClass <= 8) return 'middle';
  if (studentClass <= 10) return 'secondary';
  return 'senior';
}

export function getClassBandLabel(band: ClassBand): string {
  switch (band) {
    case 'middle':
      return 'Class 6–8';
    case 'secondary':
      return 'Class 9–10';
    case 'senior':
      return 'Class 11–12';
  }
}

export function calculateLevel(totalXp: number): LevelSummary {
  const safeXp = Math.max(0, Math.floor(totalXp));
  let current = LEVEL_THRESHOLDS[0];
  let nextThreshold = LEVEL_THRESHOLDS[1].minXp;

  for (let i = 0; i < LEVEL_THRESHOLDS.length; i++) {
    if (safeXp >= LEVEL_THRESHOLDS[i].minXp) {
      current = LEVEL_THRESHOLDS[i];
      nextThreshold =
        i < LEVEL_THRESHOLDS.length - 1
          ? LEVEL_THRESHOLDS[i + 1].minXp
          : current.minXp + 800;
    }
  }

  const span = Math.max(1, nextThreshold - current.minXp);
  const currentLevelXp = safeXp - current.minXp;
  const progressPercent = Math.min(100, Math.round((currentLevelXp / span) * 100));

  return {
    level: current.level,
    title: current.title,
    totalXp: safeXp,
    currentLevelXp,
    nextLevelXpRequired: span,
    progressPercent,
  };
}

/**
 * Enforces Golden Rules #1, #2, and #3:
 * - NO fake praise on wrong answers: honest correction explaining the exact gap.
 * - NO shaming: wrong answers queue a constructive recovery mission.
 * - NO free XP: XP is awarded only once per mission when correct learning evidence is provided.
 */
export function evaluateMissionAnswer(
  mission: MissionDefinition,
  selectedIndex: number,
  existingProgress?: MissionProgress
): AnswerEvaluation {
  const isCorrect = selectedIndex === mission.question.correctIndex;
  const alreadyEarnedXp = (existingProgress?.xpEarned ?? 0) > 0;

  if (!isCorrect) {
    return {
      isCorrect: false,
      xpAwarded: 0,
      nextStatus: alreadyEarnedXp ? 'completed' : 'recovery',
      feedbackTitle: 'Incorrect — let us fix the gap',
      feedbackBody: mission.question.honestCorrection,
      recoveryAction:
        'Review the concept summary below and retry this mission when ready. Recovery builds stronger recall than guessing.',
    };
  }

  if (alreadyEarnedXp) {
    return {
      isCorrect: true,
      xpAwarded: 0,
      nextStatus: 'completed',
      feedbackTitle: 'Verified again (no duplicate XP)',
      feedbackBody:
        'Your answer is right. Since you already earned XP for this mission, repeating it strengthens recall without inflating your score.',
      recoveryAction: null,
    };
  }

  const isRecoveryWin = existingProgress?.status === 'recovery';
  return {
    isCorrect: true,
    xpAwarded: mission.xpReward,
    nextStatus: 'completed',
    feedbackTitle: isRecoveryWin
      ? 'Recovery verified — concept corrected'
      : 'Evidence verified — XP awarded',
    feedbackBody: mission.question.conceptSummary,
    recoveryAction: null,
  };
}

export function calculateSubjectMastery(
  subjectId: SubjectId,
  missions: MissionDefinition[],
  progressMap: Record<string, MissionProgress>
): SubjectMastery {
  const relevant = missions.filter((m) => m.subject === subjectId);
  let completedMissions = 0;
  let recoveryMissions = 0;
  let totalAttempts = 0;
  let correctAttempts = 0;
  let xpEarned = 0;

  for (const mission of relevant) {
    const prog = progressMap[mission.id];
    if (!prog) continue;
    totalAttempts += prog.attempts;
    correctAttempts += prog.correctAttempts;
    xpEarned += prog.xpEarned;
    if (prog.status === 'completed') completedMissions += 1;
    if (prog.status === 'recovery') recoveryMissions += 1;
  }

  const accuracyPercent =
    totalAttempts > 0 ? Math.round((correctAttempts / totalAttempts) * 100) : 0;

  let status: SubjectMastery['status'] = 'unstarted';
  let statusLabel = 'Not started';

  if (totalAttempts > 0) {
    if (recoveryMissions > 0 && accuracyPercent < 50) {
      status = 'critical';
      statusLabel = 'Critical — Recovery needed';
    } else if (recoveryMissions > 0 || accuracyPercent < 70) {
      status = 'warning';
      statusLabel = 'Needs recovery';
    } else {
      status = 'good';
      statusLabel = 'Good standing';
    }
  }

  return {
    subjectId,
    name: SUBJECT_NAMES[subjectId],
    totalMissions: relevant.length,
    completedMissions,
    recoveryMissions,
    totalAttempts,
    correctAttempts,
    accuracyPercent,
    xpEarned,
    status,
    statusLabel,
  };
}

export function getOverallAccuracy(
  progressMap: Record<string, MissionProgress>
): { percent: number; totalAttempts: number; correctAttempts: number; label: string; status: 'good' | 'warning' | 'critical' | 'unstarted' } {
  let totalAttempts = 0;
  let correctAttempts = 0;

  for (const item of Object.values(progressMap)) {
    totalAttempts += item.attempts;
    correctAttempts += item.correctAttempts;
  }

  if (totalAttempts === 0) {
    return {
      percent: 0,
      totalAttempts: 0,
      correctAttempts: 0,
      label: 'No evidence yet',
      status: 'unstarted',
    };
  }

  const percent = Math.round((correctAttempts / totalAttempts) * 100);
  if (percent >= 75) {
    return { percent, totalAttempts, correctAttempts, label: 'Good', status: 'good' };
  }
  if (percent >= 50) {
    return { percent, totalAttempts, correctAttempts, label: 'Needs review', status: 'warning' };
  }
  return { percent, totalAttempts, correctAttempts, label: 'Critical', status: 'critical' };
}

/**
 * Enforces Golden Rule #4: Anti-addiction daily study budget.
 * Never punishes missed days or rewards unhealthy grinding.
 */
export function getWellnessStatus(
  minutesToday: number,
  dailyBudgetMinutes: number
): WellnessSummary {
  const safeMinutes = Math.max(0, Math.round(minutesToday));
  const safeBudget = Math.max(15, Math.min(180, Math.round(dailyBudgetMinutes)));
  const percentUsed = Math.min(100, Math.round((safeMinutes / safeBudget) * 100));

  if (safeMinutes >= safeBudget) {
    return {
      minutesToday: safeMinutes,
      dailyBudgetMinutes: safeBudget,
      percentUsed: 100,
      status: 'warning',
      label: 'Budget reached — rest advised',
      guidance:
        'You hit your healthy daily study cap. Step away, hydrate, or review notes offline before tomorrow.',
    };
  }

  if (percentUsed >= 75) {
    return {
      minutesToday: safeMinutes,
      dailyBudgetMinutes: safeBudget,
      percentUsed,
      status: 'warning',
      label: 'Wrapping up soon',
      guidance:
        'Close to your daily cap. Finish one focused concept check and avoid starting a heavy new topic.',
    };
  }

  return {
    minutesToday: safeMinutes,
    dailyBudgetMinutes: safeBudget,
    percentUsed,
    status: 'good',
    label: 'Balanced pace',
    guidance:
      'Quality recall beats endless hours. Stop as soon as you finish your planned mission.',
  };
}

export interface ProfileInput {
  name: string;
  studentClass: number;
  board: BoardType;
  goal: StudyGoal;
  focusSubjects: SubjectId[];
  dailyBudgetMinutes: number;
}

export interface ProfileValidationResult {
  valid: boolean;
  errors: Record<string, string>;
}

export function validateProfileInput(input: ProfileInput): ProfileValidationResult {
  const errors: Record<string, string> = {};
  const trimmedName = input.name.trim();

  if (trimmedName.length < 2) {
    errors.name = 'Enter at least 2 characters for your display name.';
  } else if (trimmedName.length > 40) {
    errors.name = 'Keep your display name under 40 characters.';
  }

  if (!Number.isInteger(input.studentClass) || input.studentClass < 6 || input.studentClass > 12) {
    errors.studentClass = 'Select a class between 6 and 12.';
  }

  if (!input.focusSubjects || input.focusSubjects.length === 0) {
    errors.focusSubjects = 'Choose at least 1 focus subject.';
  }

  if (
    !Number.isFinite(input.dailyBudgetMinutes) ||
    input.dailyBudgetMinutes < 15 ||
    input.dailyBudgetMinutes > 120
  ) {
    errors.dailyBudgetMinutes = 'Daily study budget must be between 15 and 120 minutes.';
  }

  return {
    valid: Object.keys(errors).length === 0,
    errors,
  };
}

export function getLocalDateKey(date: Date = new Date()): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function getTotalXp(progressMap: Record<string, MissionProgress>): number {
  return Object.values(progressMap).reduce((sum, item) => sum + item.xpEarned, 0);
}

export function sanitizeEvidenceNote(note: string): string {
  return note.trim().slice(0, 280);
}
