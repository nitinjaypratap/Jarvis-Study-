import test from 'node:test';
import assert from 'node:assert/strict';
import {
  calculateLevel,
  calculateSubjectMastery,
  evaluateMissionAnswer,
  getClassBand,
  getOverallAccuracy,
  getWellnessStatus,
  validateProfileInput,
} from './rules';
import type { MissionDefinition, MissionProgress } from './models';

const sampleMission: MissionDefinition = {
  id: 'm_test_1',
  title: 'Ohm Law Verification',
  subject: 'physics',
  chapter: 'Electricity',
  classBands: ['secondary'],
  difficulty: 'Core',
  estimatedMinutes: 5,
  xpReward: 60,
  offlineKeyIdea: 'V = I × R at constant temperature.',
  question: {
    id: 'q_test_1',
    prompt: 'If resistance doubles at constant voltage, what happens to current?',
    options: ['Doubles', 'Halves', 'Stays the same', 'Becomes zero'],
    correctIndex: 1,
    honestCorrection: 'By Ohm law, I = V / R. Doubling R divides current by 2.',
    conceptSummary: 'Current is inversely proportional to resistance for fixed voltage.',
    hint: 'Rearrange V = I × R for I.',
  },
};

test('calculateLevel derives correct level, title, and bounded progress', () => {
  const start = calculateLevel(0);
  assert.equal(start.level, 1);
  assert.equal(start.title, 'Apprentice');
  assert.equal(start.progressPercent, 0);

  const mid = calculateLevel(200);
  assert.equal(mid.level, 2);
  assert.equal(mid.title, 'Observer');
  assert.equal(mid.currentLevelXp, 50);
  assert.equal(mid.nextLevelXpRequired, 200);
  assert.equal(mid.progressPercent, 25);

  const clamped = calculateLevel(-50);
  assert.equal(clamped.totalXp, 0);
  assert.equal(clamped.level, 1);
});

test('evaluateMissionAnswer enforces no fake praise and no free XP on wrong answer', () => {
  const wrong = evaluateMissionAnswer(sampleMission, 0);
  assert.equal(wrong.isCorrect, false);
  assert.equal(wrong.xpAwarded, 0);
  assert.equal(wrong.nextStatus, 'recovery');
  assert.ok(wrong.feedbackBody.includes('I = V / R'));
  assert.ok(wrong.recoveryAction !== null);
});

test('evaluateMissionAnswer awards XP only on first correct evidence', () => {
  const recoveryState: MissionProgress = {
    missionId: sampleMission.id,
    status: 'recovery',
    attempts: 1,
    wrongAttempts: 1,
    correctAttempts: 0,
    xpEarned: 0,
    lastEvidenceNote: '',
    lastAttemptAt: '2026-01-01T00:00:00Z',
  };

  const firstCorrect = evaluateMissionAnswer(sampleMission, 1, recoveryState);
  assert.equal(firstCorrect.isCorrect, true);
  assert.equal(firstCorrect.xpAwarded, 60);
  assert.equal(firstCorrect.nextStatus, 'completed');
  assert.ok(firstCorrect.feedbackTitle.includes('Recovery verified'));

  const completedState: MissionProgress = {
    ...recoveryState,
    status: 'completed',
    attempts: 2,
    correctAttempts: 1,
    xpEarned: 60,
  };

  const repeatCorrect = evaluateMissionAnswer(sampleMission, 1, completedState);
  assert.equal(repeatCorrect.isCorrect, true);
  assert.equal(repeatCorrect.xpAwarded, 0);
  assert.equal(repeatCorrect.nextStatus, 'completed');
});

test('calculateSubjectMastery classifies recovery and good standing honestly', () => {
  const unstarted = calculateSubjectMastery('physics', [sampleMission], {});
  assert.equal(unstarted.status, 'unstarted');
  assert.equal(unstarted.accuracyPercent, 0);

  const critical = calculateSubjectMastery('physics', [sampleMission], {
    m_test_1: {
      missionId: 'm_test_1',
      status: 'recovery',
      attempts: 2,
      wrongAttempts: 2,
      correctAttempts: 0,
      xpEarned: 0,
      lastEvidenceNote: '',
      lastAttemptAt: '2026-01-01T00:00:00Z',
    },
  });
  assert.equal(critical.status, 'critical');
  assert.equal(critical.recoveryMissions, 1);

  const good = calculateSubjectMastery('physics', [sampleMission], {
    m_test_1: {
      missionId: 'm_test_1',
      status: 'completed',
      attempts: 1,
      wrongAttempts: 0,
      correctAttempts: 1,
      xpEarned: 60,
      lastEvidenceNote: 'I = V/R',
      lastAttemptAt: '2026-01-01T00:00:00Z',
    },
  });
  assert.equal(good.status, 'good');
  assert.equal(good.accuracyPercent, 100);
});

test('getOverallAccuracy computes combined evidence accurately', () => {
  const empty = getOverallAccuracy({});
  assert.equal(empty.status, 'unstarted');

  const mixed = getOverallAccuracy({
    a: {
      missionId: 'a',
      status: 'completed',
      attempts: 2,
      wrongAttempts: 1,
      correctAttempts: 1,
      xpEarned: 50,
      lastEvidenceNote: '',
      lastAttemptAt: '',
    },
    b: {
      missionId: 'b',
      status: 'completed',
      attempts: 2,
      wrongAttempts: 0,
      correctAttempts: 2,
      xpEarned: 50,
      lastEvidenceNote: '',
      lastAttemptAt: '',
    },
  });
  assert.equal(mixed.percent, 75);
  assert.equal(mixed.status, 'good');
});

test('getWellnessStatus discourages over-studying past daily budget', () => {
  assert.equal(getWellnessStatus(15, 45).status, 'good');
  assert.equal(getWellnessStatus(36, 45).status, 'warning');
  const capped = getWellnessStatus(60, 45);
  assert.equal(capped.percentUsed, 100);
  assert.ok(capped.label.toLowerCase().includes('rest'));
});

test('validateProfileInput rejects invalid fields without silent defaults', () => {
  const invalid = validateProfileInput({
    name: ' ',
    studentClass: 5,
    board: 'CBSE',
    goal: 'Board Mastery',
    focusSubjects: [],
    dailyBudgetMinutes: 10,
  });
  assert.equal(invalid.valid, false);
  assert.ok(invalid.errors.name);
  assert.ok(invalid.errors.studentClass);
  assert.ok(invalid.errors.focusSubjects);
  assert.ok(invalid.errors.dailyBudgetMinutes);

  const valid = validateProfileInput({
    name: 'Aarav Sharma',
    studentClass: 10,
    board: 'CBSE',
    goal: 'Board Mastery',
    focusSubjects: ['mathematics', 'physics'],
    dailyBudgetMinutes: 45,
  });
  assert.equal(valid.valid, true);
  assert.equal(Object.keys(valid.errors).length, 0);
});

test('getClassBand maps Indian school classes accurately', () => {
  assert.equal(getClassBand(6), 'middle');
  assert.equal(getClassBand(8), 'middle');
  assert.equal(getClassBand(9), 'secondary');
  assert.equal(getClassBand(10), 'secondary');
  assert.equal(getClassBand(11), 'senior');
  assert.equal(getClassBand(12), 'senior');
});
