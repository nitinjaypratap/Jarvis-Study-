export type BoardType = 'CBSE' | 'ICSE' | 'State Board';

export type StudyGoal =
  | 'Board Mastery'
  | 'Concept Clarity'
  | 'Exam Recovery'
  | 'Olympiad Prep';

export type SubjectId =
  | 'mathematics'
  | 'physics'
  | 'chemistry'
  | 'biology'
  | 'english'
  | 'social_science';

export type ClassBand = 'middle' | 'secondary' | 'senior';

export type NavTab = 'home' | 'missions' | 'universe' | 'jarvis' | 'hero';

export type AppScreen =
  | 'boot'
  | 'welcome'
  | 'registration'
  | 'app'
  | 'settings'
  | 'privacy';

export type GlowIntensity = 'standard' | 'subtle';

export type AvatarId = 'scholar' | 'orbit' | 'prism' | 'compass';

export interface StudentProfile {
  id: string;
  name: string;
  isGuest: boolean;
  studentClass: number; // 6 to 12
  board: BoardType;
  goal: StudyGoal;
  focusSubjects: SubjectId[];
  dailyBudgetMinutes: number; // 15 to 120
  avatarId: AvatarId;
  createdAt: string;
  updatedAt: string;
}

export interface MissionQuestion {
  id: string;
  prompt: string;
  options: string[];
  correctIndex: number;
  honestCorrection: string;
  conceptSummary: string;
  hint: string;
}

export interface MissionDefinition {
  id: string;
  title: string;
  subject: SubjectId;
  chapter: string;
  classBands: ClassBand[];
  difficulty: 'Core' | 'Applied' | 'Challenge';
  estimatedMinutes: number;
  xpReward: number;
  question: MissionQuestion;
  offlineKeyIdea: string;
}

export type MissionStatus = 'ready' | 'recovery' | 'completed';

export interface MissionProgress {
  missionId: string;
  status: MissionStatus;
  attempts: number;
  wrongAttempts: number;
  correctAttempts: number;
  xpEarned: number;
  lastEvidenceNote: string;
  lastAttemptAt: string;
  completedAt?: string;
}

export interface StudySessionLog {
  id: string;
  dateKey: string; // YYYY-MM-DD local date
  minutes: number;
  subject?: SubjectId;
  label: string;
  createdAt: string;
}

export interface JarvisMessage {
  id: string;
  role: 'user' | 'jarvis';
  content: string;
  createdAt: string;
  isError?: boolean;
}

export interface AppSettings {
  breakReminderEnabled: boolean;
  breakIntervalMinutes: number; // 25 or 45
  reduceMotion: boolean;
  glowIntensity: GlowIntensity;
  offlineHintsEnabled: boolean;
  preferredLanguageNote: 'English' | 'Hinglish-friendly';
}

export interface LocalVaultState {
  schemaVersion: number;
  profile: StudentProfile | null;
  missionProgress: Record<string, MissionProgress>;
  studyLogs: StudySessionLog[];
  jarvisMessages: JarvisMessage[];
  settings: AppSettings;
}

export interface SubjectMeta {
  id: SubjectId;
  name: string;
  shortLabel: string;
  orbitColor: string;
  description: string;
  planetX: number; // percentage on SVG viewBox 0..1000
  planetY: number; // percentage on SVG viewBox 0..540
  radius: number;
}

export interface SubjectMastery {
  subjectId: SubjectId;
  name: string;
  totalMissions: number;
  completedMissions: number;
  recoveryMissions: number;
  totalAttempts: number;
  correctAttempts: number;
  accuracyPercent: number;
  xpEarned: number;
  status: 'good' | 'warning' | 'critical' | 'unstarted';
  statusLabel: string;
}

export interface LevelSummary {
  level: number;
  title: string;
  totalXp: number;
  currentLevelXp: number;
  nextLevelXpRequired: number;
  progressPercent: number;
}

export interface AnswerEvaluation {
  isCorrect: boolean;
  xpAwarded: number;
  nextStatus: MissionStatus;
  feedbackTitle: string;
  feedbackBody: string;
  recoveryAction: string | null;
}

export interface WellnessSummary {
  minutesToday: number;
  dailyBudgetMinutes: number;
  percentUsed: number;
  status: 'good' | 'warning' | 'critical';
  label: string;
  guidance: string;
}
