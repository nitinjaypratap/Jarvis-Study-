import { AlertTriangle, CheckCircle2, CircleAlert, MinusCircle } from 'lucide-react';

interface StatusLabelProps {
  tone: 'good' | 'warning' | 'critical' | 'unstarted';
  label: string;
}

/**
 * Dual-coded status indicator: always pairs color with an icon and explicit text label.
 */
export function StatusLabel({ tone, label }: StatusLabelProps) {
  const styles = {
    good: {
      color: 'text-[#34D399]',
      Icon: CheckCircle2,
    },
    warning: {
      color: 'text-[#FBBF24]',
      Icon: AlertTriangle,
    },
    critical: {
      color: 'text-[#F87171]',
      Icon: CircleAlert,
    },
    unstarted: {
      color: 'text-slate-400',
      Icon: MinusCircle,
    },
  }[tone];

  const Icon = styles.Icon;

  return (
    <span className={`inline-flex items-center gap-1.5 text-xs font-medium ${styles.color}`}>
      <Icon className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
      <span className="whitespace-nowrap">{label}</span>
    </span>
  );
}
