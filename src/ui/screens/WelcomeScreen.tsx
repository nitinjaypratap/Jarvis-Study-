import { useState } from 'react';
import { ArrowRight, ShieldCheck, WifiOff, Target, Scale, UserCheck } from 'lucide-react';
import { GradientButton } from '../components/GradientButton';
import { GlowCard } from '../components/GlowCard';

const WELCOME_HERO_SRC = '/src/assets/images/jarvis_welcome_hero_1798108506499.jpg';

interface WelcomeScreenProps {
  onStartRegistration: () => void;
  onContinueAsGuest: () => void;
  onOpenPrivacy: () => void;
}

const PRINCIPLES = [
  {
    icon: Scale,
    title: 'Honest feedback',
    text: 'Wrong answers get clear explanations — never fake praise or shaming.',
  },
  {
    icon: Target,
    title: 'Evidence-based XP',
    text: 'Progress unlocks only when you demonstrate real understanding.',
  },
  {
    icon: WifiOff,
    title: 'Offline-first',
    text: 'Core missions, timer, and concept notes work without internet.',
  },
  {
    icon: ShieldCheck,
    title: 'Local by default',
    text: 'Your student profile stays strictly on this device in Phase 1.',
  },
];

export function WelcomeScreen({
  onStartRegistration,
  onContinueAsGuest,
  onOpenPrivacy,
}: WelcomeScreenProps) {
  const [heroFailed, setHeroFailed] = useState(false);

  return (
    <main className="min-h-screen bg-[#0A0E1A] flex flex-col justify-between px-5 sm:px-8 lg:px-12 py-6 lg:py-10">
      {/* Clean top bar */}
      <header className="w-full max-w-6xl mx-auto flex items-center justify-between gap-6">
        <span className="font-display text-lg font-bold tracking-tight text-[#E8EEF7] whitespace-nowrap shrink-0">
          JARVIS
        </span>
        <button
          type="button"
          onClick={onOpenPrivacy}
          className="text-sm text-slate-300 hover:text-[#00E5FF] transition-colors whitespace-nowrap shrink-0 min-h-[44px] inline-flex items-center cursor-pointer"
        >
          Privacy &amp; Safety
        </button>
      </header>

      {/* Main split hero */}
      <section className="w-full max-w-6xl mx-auto my-8 lg:my-12 grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-12 items-center">
        <div className="lg:col-span-6 space-y-6 animate-enter">
          <p className="text-xs sm:text-sm text-[#00E5FF] tracking-wide">
            For Indian students · Class 6 to 12
          </p>

          <h1 className="text-4xl sm:text-5xl font-bold tracking-tight text-[#E8EEF7] leading-[1.08]">
            Don&apos;t escape reality. Level up in reality.
          </h1>

          <p className="text-base text-slate-300 leading-relaxed max-w-xl">
            Build genuine mastery across CBSE, ICSE, and State Board subjects with honest correction, recovery-first practice, and healthy daily study caps — stored privately on your device.
          </p>

          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3 pt-2">
            <GradientButton size="lg" onClick={onStartRegistration}>
              <span>Create Local Profile</span>
              <ArrowRight className="w-4 h-4" aria-hidden="true" />
            </GradientButton>

            <GradientButton
              size="lg"
              variant="secondary"
              onClick={onContinueAsGuest}
            >
              <UserCheck className="w-4 h-4" aria-hidden="true" />
              <span>Continue as Guest</span>
            </GradientButton>
          </div>

          <p className="text-xs text-slate-400">
            No account required · No ads · No streak penalties
          </p>
        </div>

        {/* Hero visual stage */}
        <div className="lg:col-span-6">
          <GlowCard className="overflow-hidden aspect-[16/10] bg-[#0A0E1A]">
            {!heroFailed ? (
              <img
                src={WELCOME_HERO_SRC}
                alt="Holographic cyan and purple orbital study universe"
                referrerPolicy="no-referrer"
                onError={() => setHeroFailed(true)}
                className="w-full h-full object-cover"
              />
            ) : (
              <div className="w-full h-full flex flex-col items-center justify-center bg-[radial-gradient(circle_at_50%_50%,rgba(0,229,255,0.16),rgba(187,134,252,0.08)_55%,#0A0E1A)] p-8 text-center">
                <span className="font-display text-2xl font-bold text-[#E8EEF7]">
                  Project Topper 2.0
                </span>
                <span className="mt-2 text-sm text-slate-400">
                  Offline-first Study Universe
                </span>
              </div>
            )}
          </GlowCard>
        </div>
      </section>

      {/* Core principles strip */}
      <section className="w-full max-w-6xl mx-auto pt-6 border-t border-slate-800/80">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          {PRINCIPLES.map((item) => {
            const Icon = item.icon;
            return (
              <div key={item.title} className="space-y-1.5">
                <div className="flex items-center gap-2 text-[#E8EEF7]">
                  <Icon className="w-4 h-4 text-[#00E5FF] shrink-0" aria-hidden="true" />
                  <h2 className="text-sm font-semibold">{item.title}</h2>
                </div>
                <p className="text-xs text-slate-400 leading-relaxed">{item.text}</p>
              </div>
            );
          })}
        </div>
      </section>
    </main>
  );
}
