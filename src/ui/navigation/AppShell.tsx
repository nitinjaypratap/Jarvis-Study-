import type { ReactNode } from 'react';
import {
  Home,
  Target,
  Orbit,
  Sparkles,
  User,
  Settings as SettingsIcon,
} from 'lucide-react';
import type { NavTab } from '../../domain/models';

interface AppShellProps {
  activeTab: NavTab;
  onSelectTab: (tab: NavTab) => void;
  onOpenSettings: () => void;
  children: ReactNode;
}

const NAV_ITEMS: { id: NavTab; label: string; Icon: typeof Home }[] = [
  { id: 'home', label: 'Home', Icon: Home },
  { id: 'missions', label: 'Missions', Icon: Target },
  { id: 'universe', label: 'Universe', Icon: Orbit },
  { id: 'jarvis', label: 'JARVIS', Icon: Sparkles },
  { id: 'hero', label: 'Hero', Icon: User },
];

export function AppShell({
  activeTab,
  onSelectTab,
  onOpenSettings,
  children,
}: AppShellProps) {
  return (
    <div className="min-h-screen bg-[#0A0E1A] flex flex-col">
      {/* Desktop & Mobile Top Bar (strict 3-zone contract) */}
      <header className="sticky top-0 z-30 h-14 bg-[#0A0E1A]/90 backdrop-blur-md border-b border-slate-800/80 px-4 sm:px-8">
        <div className="max-w-6xl mx-auto h-full flex items-center justify-between gap-8">
          {/* Zone 1: Single wordmark */}
          <button
            type="button"
            onClick={() => onSelectTab('home')}
            className="font-display text-lg font-bold tracking-tight text-[#E8EEF7] whitespace-nowrap shrink-0 cursor-pointer"
          >
            JARVIS
          </button>

          {/* Zone 2: 5 concise single-line desktop nav links */}
          <nav
            className="hidden md:flex items-center gap-6 h-full"
            aria-label="Primary navigation"
          >
            {NAV_ITEMS.map(({ id, label }) => {
              const active = activeTab === id;
              return (
                <button
                  key={id}
                  type="button"
                  onClick={() => onSelectTab(id)}
                  aria-current={active ? 'page' : undefined}
                  className={`relative h-full inline-flex items-center px-1 text-sm font-medium whitespace-nowrap shrink-0 transition-colors cursor-pointer ${
                    active
                      ? 'text-[#00E5FF]'
                      : 'text-slate-400 hover:text-[#E8EEF7]'
                  }`}
                >
                  {label}
                  {active && (
                    <span
                      aria-hidden="true"
                      className="absolute left-0 right-0 bottom-0 h-[2px] bg-gradient-to-r from-[#00E5FF] to-[#BB86FC]"
                    />
                  )}
                </button>
              );
            })}
          </nav>

          {/* Zone 3: 1 primary utility action */}
          <button
            type="button"
            onClick={onOpenSettings}
            aria-label="Open Settings"
            className="min-w-[44px] min-h-[44px] inline-flex items-center justify-center rounded-[12px] text-slate-300 hover:text-[#00E5FF] hover:bg-white/5 transition-colors shrink-0 cursor-pointer"
          >
            <SettingsIcon className="w-5 h-5" aria-hidden="true" />
          </button>
        </div>
      </header>

      {/* Main Content Area (extra bottom padding on mobile for 5-tab bar) */}
      <main className="flex-1 w-full max-w-6xl mx-auto px-4 sm:px-8 pt-6 pb-24 md:pb-12">
        {children}
      </main>

      {/* Mobile Fixed 5-Tab Bottom Navigation Bar (height 64px <= 15% of 844px mobile viewport) */}
      <nav
        aria-label="Mobile bottom navigation"
        className="md:hidden fixed bottom-0 left-0 right-0 z-40 h-16 bg-[#0D1326]/95 backdrop-blur-md border-t border-slate-800/90"
      >
        <div className="grid grid-cols-5 h-full">
          {NAV_ITEMS.map(({ id, label, Icon }) => {
            const active = activeTab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => onSelectTab(id)}
                aria-current={active ? 'page' : undefined}
                className={`flex flex-col items-center justify-center gap-1 min-h-[44px] transition-colors cursor-pointer ${
                  active ? 'text-[#00E5FF]' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <Icon className="w-5 h-5 shrink-0" aria-hidden="true" />
                <span className="text-[10px] font-medium tracking-tight whitespace-nowrap">
                  {label}
                </span>
              </button>
            );
          })}
        </div>
      </nav>
    </div>
  );
}
