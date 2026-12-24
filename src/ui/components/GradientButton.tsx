import type { ButtonHTMLAttributes, ReactNode } from 'react';

interface GradientButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  children: ReactNode;
  variant?: 'primary' | 'secondary' | 'ghost' | 'danger';
  size?: 'sm' | 'md' | 'lg';
  fullWidth?: boolean;
}

export function GradientButton({
  children,
  variant = 'primary',
  size = 'md',
  fullWidth = false,
  className = '',
  type = 'button',
  ...rest
}: GradientButtonProps) {
  const sizeClasses = {
    sm: 'px-4 py-2 text-xs min-h-[38px] rounded-[12px]',
    md: 'px-5 py-2.5 text-sm min-h-[44px] rounded-[12px]',
    lg: 'px-6 py-3 text-sm sm:text-base min-h-[48px] rounded-[14px]',
  }[size];

  const variantClasses = {
    primary: 'gradient-btn',
    secondary:
      'bg-[#161E36] text-[#E8EEF7] border border-slate-400/20 hover:border-[#00E5FF]/50 hover:bg-[#1B2542] transition-colors',
    ghost:
      'bg-transparent text-slate-300 hover:text-[#E8EEF7] hover:bg-white/5 transition-colors',
    danger:
      'bg-[#2A151B] text-[#FCA5A5] border border-[#F87171]/35 hover:bg-[#3A1B23] transition-colors',
  }[variant];

  return (
    <button
      type={type}
      className={`inline-flex items-center justify-center gap-2 font-medium whitespace-nowrap shrink-0 cursor-pointer disabled:cursor-not-allowed ${sizeClasses} ${variantClasses} ${fullWidth ? 'w-full' : ''} ${className}`}
      {...rest}
    >
      {children}
    </button>
  );
}
