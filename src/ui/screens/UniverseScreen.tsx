import { useState } from 'react';
import { ArrowRight } from 'lucide-react';
import type { MissionDefinition, SubjectId, SubjectMastery } from '../../domain/models';
import { SUBJECT_CATALOG } from '../../data/curriculum';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';
import { StatusLabel } from '../components/StatusLabel';

const NEBULA_SRC = '/src/assets/images/universe_nebula_backdrop_1798108506444.jpg';

interface UniverseScreenProps {
  subjectMasteries: SubjectMastery[];
  missions: MissionDefinition[];
  onJumpToSubjectMissions: (subjectId: SubjectId) => void;
}

const CONSTELLATION_LINKS: [SubjectId, SubjectId][] = [
  ['mathematics', 'physics'],
  ['physics', 'chemistry'],
  ['chemistry', 'biology'],
  ['mathematics', 'social_science'],
  ['english', 'social_science'],
  ['physics', 'social_science'],
  ['social_science', 'biology'],
];

export function UniverseScreen({
  subjectMasteries,
  missions,
  onJumpToSubjectMissions,
}: UniverseScreenProps) {
  const [selectedId, setSelectedId] = useState<SubjectId>('mathematics');
  const [backdropFailed, setBackdropFailed] = useState(false);

  const selectedMeta =
    SUBJECT_CATALOG.find((s) => s.id === selectedId) ?? SUBJECT_CATALOG[0];
  const selectedMastery = subjectMasteries.find((m) => m.subjectId === selectedId);
  const selectedMissions = missions.filter((m) => m.subject === selectedId);

  return (
    <div className="space-y-6 animate-enter">
      <div className="space-y-1">
        <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7]">
          Study Universe
        </h1>
        <p className="text-sm text-slate-400">
          Select any subject orbit to inspect verified mastery and jump straight into practice.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        {/* Interactive Constellation Map */}
        <GlowCard className="lg:col-span-8 relative overflow-hidden min-h-[340px] sm:min-h-[420px] flex items-center justify-center">
          {!backdropFailed && (
            <img
              src={NEBULA_SRC}
              alt=""
              aria-hidden="true"
              referrerPolicy="no-referrer"
              onError={() => setBackdropFailed(true)}
              className="absolute inset-0 w-full h-full object-cover opacity-80"
            />
          )}
          <div
            aria-hidden="true"
            className="absolute inset-0 bg-gradient-to-b from-[#0A0E1A]/20 via-transparent to-[#0A0E1A]/65"
          />

          <svg
            viewBox="0 0 1000 520"
            className="relative z-10 w-full h-full"
            role="group"
            aria-label="Interactive subject galaxy map"
          >
            {/* Soft orbital rings */}
            <ellipse
              cx="500"
              cy="260"
              rx="390"
              ry="195"
              fill="none"
              stroke="rgba(148,163,184,0.12)"
              strokeDasharray="6 8"
            />
            <ellipse
              cx="500"
              cy="260"
              rx="235"
              ry="118"
              fill="none"
              stroke="rgba(0,229,255,0.1)"
            />

            {/* Constellation links */}
            {CONSTELLATION_LINKS.map(([aId, bId]) => {
              const a = SUBJECT_CATALOG.find((s) => s.id === aId)!;
              const b = SUBJECT_CATALOG.find((s) => s.id === bId)!;
              const highlight = selectedId === aId || selectedId === bId;
              return (
                <line
                  key={`${aId}-${bId}`}
                  x1={a.planetX}
                  y1={a.planetY}
                  x2={b.planetX}
                  y2={b.planetY}
                  stroke={highlight ? 'rgba(0,229,255,0.45)' : 'rgba(148,163,184,0.16)'}
                  strokeWidth={highlight ? '1.8' : '1.1'}
                />
              );
            })}

            {/* Planet Nodes */}
            {SUBJECT_CATALOG.map((subject) => {
              const isSelected = selectedId === subject.id;
              const mastery = subjectMasteries.find(
                (m) => m.subjectId === subject.id
              );
              const progressRatio =
                mastery && mastery.totalMissions > 0
                  ? mastery.completedMissions / mastery.totalMissions
                  : 0;
              const ringCircumference = 2 * Math.PI * (subject.radius + 9);
              const dashOffset = ringCircumference * (1 - progressRatio);

              return (
                <g
                  key={subject.id}
                  transform={`translate(${subject.planetX}, ${subject.planetY})`}
                  onClick={() => setSelectedId(subject.id)}
                  role="button"
                  tabIndex={0}
                  aria-label={`${subject.name}: ${mastery?.completedMissions ?? 0} of ${mastery?.totalMissions ?? 0} missions verified`}
                  aria-pressed={isSelected}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                      e.preventDefault();
                      setSelectedId(subject.id);
                    }
                  }}
                  className="cursor-pointer focus:outline-none"
                >
                  {/* Selection halo */}
                  {isSelected && (
                    <circle
                      r={subject.radius + 17}
                      fill={subject.orbitColor}
                      fillOpacity="0.12"
                      stroke={subject.orbitColor}
                      strokeOpacity="0.55"
                      strokeWidth="1.2"
                    />
                  )}

                  {/* Progress orbit ring */}
                  <circle
                    r={subject.radius + 9}
                    fill="none"
                    stroke="rgba(148,163,184,0.22)"
                    strokeWidth="2.5"
                  />
                  {progressRatio > 0 && (
                    <circle
                      r={subject.radius + 9}
                      fill="none"
                      stroke={subject.orbitColor}
                      strokeWidth="2.8"
                      strokeLinecap="round"
                      strokeDasharray={ringCircumference}
                      strokeDashoffset={dashOffset}
                      transform="rotate(-90)"
                    />
                  )}

                  {/* Planet core */}
                  <circle
                    r={subject.radius}
                    fill="#11172A"
                    stroke={subject.orbitColor}
                    strokeWidth={isSelected ? '2.5' : '1.6'}
                  />
                  <circle
                    r={subject.radius * 0.48}
                    fill={subject.orbitColor}
                    fillOpacity={isSelected ? '0.32' : '0.18'}
                  />

                  {/* Label */}
                  <text
                    y={subject.radius + 29}
                    textAnchor="middle"
                    fill="#E8EEF7"
                    fontSize="14"
                    fontWeight={isSelected ? '700' : '500'}
                  >
                    {subject.shortLabel}
                  </text>
                  <text
                    y={subject.radius + 45}
                    textAnchor="middle"
                    fill="#94A3B8"
                    fontSize="11"
                  >
                    {mastery?.completedMissions ?? 0}/{mastery?.totalMissions ?? 0} verified
                  </text>
                </g>
              );
            })}
          </svg>
        </GlowCard>

        {/* Subject Inspector Panel */}
        <GlowCard subtle className="lg:col-span-4 p-6 flex flex-col justify-between gap-6">
          <div className="space-y-4">
            <div className="space-y-1.5">
              <div className="flex items-center justify-between gap-2">
                <span className="text-xs font-medium text-[#00E5FF]">
                  Selected orbit
                </span>
                {selectedMastery && (
                  <StatusLabel
                    tone={selectedMastery.status}
                    label={selectedMastery.statusLabel}
                  />
                )}
              </div>
              <h2 className="text-2xl font-bold text-[#E8EEF7]">
                {selectedMeta.name}
              </h2>
              <p className="text-sm text-slate-400 leading-relaxed">
                {selectedMeta.description}
              </p>
            </div>

            {selectedMastery && (
              <div className="grid grid-cols-2 gap-3 pt-2 border-t border-slate-800/80">
                <div>
                  <p className="text-xs text-slate-400">Verified</p>
                  <p className="font-mono text-xl font-semibold text-[#E8EEF7] tabular-nums">
                    {selectedMastery.completedMissions} / {selectedMastery.totalMissions}
                  </p>
                </div>
                <div>
                  <p className="text-xs text-slate-400">Accuracy</p>
                  <p className="font-mono text-xl font-semibold text-[#E8EEF7] tabular-nums">
                    {selectedMastery.totalAttempts > 0
                      ? `${selectedMastery.accuracyPercent}%`
                      : '—'}
                  </p>
                </div>
              </div>
            )}

            <div className="space-y-2 pt-2 border-t border-slate-800/80">
              <p className="text-xs text-slate-400">Chapters in this orbit</p>
              <ul className="space-y-2">
                {selectedMissions.map((m) => (
                  <li key={m.id} className="text-sm text-slate-200 flex items-baseline justify-between gap-3">
                    <span className="truncate">{m.title}</span>
                    <span className="font-mono text-xs text-slate-500 shrink-0 tabular-nums">
                      {m.xpReward} XP
                    </span>
                  </li>
                ))}
              </ul>
            </div>
          </div>

          <GradientButton
            fullWidth
            onClick={() => onJumpToSubjectMissions(selectedMeta.id)}
          >
            <span>Practice {selectedMeta.shortLabel}</span>
            <ArrowRight className="w-4 h-4" aria-hidden="true" />
          </GradientButton>
        </GlowCard>
      </div>
    </div>
  );
}
