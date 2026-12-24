import type { ReactNode } from 'react';

interface GlowCardProps {
  children: ReactNode;
  className?: string;
  subtle?: boolean;
  interactive?: boolean;
}

export function GlowCard({
  children,
  className = '',
  subtle = false,
  interactive = false,
}: GlowCardProps) {
  const baseClass = subtle ? 'glow-card-subtle' : 'glow-card';
  const hoverClass = interactive ? 'glow-card-interactive' : '';

  return (
    <div className={`${baseClass} ${hoverClass} ${className}`}>
      {children}
    </div>
  );
}
