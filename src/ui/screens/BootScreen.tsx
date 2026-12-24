import { useEffect, useState } from 'react';
import { Check, ArrowRight } from 'lucide-react';
import { JarvisOrb } from '../components/JarvisOrb';
import { GradientButton } from '../components/GradientButton';

interface BootScreenProps {
  onComplete: () => void;
  reduceMotion: boolean;
}

const BOOT_STEPS = [
  'Opening local student vault',
  'Loading offline NCERT study missions',
  'Calibrating honest feedback rules',
  'Preparing daily focus guardrails',
];

export function BootScreen({ onComplete, reduceMotion }: BootScreenProps) {
  const [completedCount, setCompletedCount] = useState(reduceMotion ? BOOT_STEPS.length : 1);

  useEffect(() => {
    if (reduceMotion) {
      const quickTimer = window.setTimeout(onComplete, 450);
      return () => window.clearTimeout(quickTimer);
    }

    const stepTimers = [
      window.setTimeout(() => setCompletedCount(2), 450),
      window.setTimeout(() => setCompletedCount(3), 900),
      window.setTimeout(() => setCompletedCount(4), 1350),
      window.setTimeout(onComplete, 2000),
    ];

    return () => {
      stepTimers.forEach((t) => window.clearTimeout(t));
    };
  }, [onComplete, reduceMotion]);

  const progressPct = Math.round((completedCount / BOOT_STEPS.length) * 100);

  return (
    <main className="min-h-screen w-full bg-[#0A0E1A] flex flex-col items-center justify-center px-6 py-12 relative overflow-hidden">
      {/* Subtle radial ambient wash */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_50%_38%,rgba(0,229,255,0.12)_0%,rgba(187,134,252,0.06)_38%,transparent_72%)]"
      />

      <div className="relative z-10 w-full max-w-md flex flex-col items-center text-center">
        <JarvisOrb size="lg" thinking label="JARVIS startup sequence" />

        <div className="mt-8 space-y-2">
          <h1 className="text-3xl sm:text-4xl font-bold tracking-tight text-[#E8EEF7]">
            JARVIS
          </h1>
          <p className="text-sm text-slate-400">
            Project Topper 2.0 · Offline Study Universe
          </p>
        </div>

        {/* Boot progress bar */}
        <div className="mt-8 w-full">
          <div className="h-1.5 w-full rounded-full bg-slate-800/80 overflow-hidden">
            <div
              className="h-full rounded-full bg-gradient-to-r from-[#00E5FF] to-[#BB86FC] transition-all duration-300 ease-out"
              style={{ width: `${progressPct}%` }}
            />
          </div>

          <ul className="mt-5 space-y-2.5 text-left" aria-live="polite">
            {BOOT_STEPS.map((step, index) => {
              const isDone = index < completedCount;
              return (
                <li
                  key={step}
                  className={`flex items-center gap-3 text-sm transition-opacity duration-200 ${
                    isDone ? 'text-slate-200 opacity-100' : 'text-slate-500 opacity-60'
                  }`}
                >
                  <span
                    className={`w-5 h-5 rounded-full flex items-center justify-center shrink-0 border ${
                      isDone
                        ? 'border-[#00E5FF]/60 bg-[#00E5FF]/15 text-[#00E5FF]'
                        : 'border-slate-700 bg-transparent text-transparent'
                    }`}
                  >
                    <Check className="w-3 h-3" aria-hidden="true" />
                  </span>
                  <span>{step}</span>
                </li>
              );
            })}
          </ul>
        </div>

        <div className="mt-8">
          <GradientButton variant="secondary" size="sm" onClick={onComplete}>
            <span>Skip Intro</span>
            <ArrowRight className="w-3.5 h-3.5" aria-hidden="true" />
          </GradientButton>
        </div>
      </div>
    </main>
  );
}
