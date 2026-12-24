interface JarvisOrbProps {
  size?: 'sm' | 'md' | 'lg';
  thinking?: boolean;
  label?: string;
}

export function JarvisOrb({
  size = 'md',
  thinking = false,
  label = 'JARVIS mentor orb',
}: JarvisOrbProps) {
  const dimensions = {
    sm: 'w-14 h-14',
    md: 'w-28 h-28',
    lg: 'w-44 h-44',
  }[size];

  return (
    <div
      className={`relative ${dimensions} flex items-center justify-center shrink-0 select-none`}
      role="img"
      aria-label={label}
    >
      {/* Ambient radial halo */}
      <div
        className={`absolute inset-0 rounded-full bg-[radial-gradient(circle,rgba(0,229,255,0.28)_0%,rgba(187,134,252,0.16)_46%,transparent_74%)] ${
          thinking ? 'orb-breathe' : ''
        }`}
      />

      {/* Outer orbital ring */}
      <svg
        viewBox="0 0 120 120"
        className={`absolute inset-0 w-full h-full orb-ring-cw ${
          thinking ? 'opacity-100' : 'opacity-80'
        }`}
        fill="none"
      >
        <circle
          cx="60"
          cy="60"
          r="54"
          stroke="url(#orbGradCyan)"
          strokeWidth="1.4"
          strokeDasharray="18 10 42 12"
          strokeLinecap="round"
        />
        <defs>
          <linearGradient id="orbGradCyan" x1="0" y1="0" x2="120" y2="120">
            <stop offset="0%" stopColor="#00E5FF" />
            <stop offset="60%" stopColor="#7C83FD" stopOpacity="0.4" />
            <stop offset="100%" stopColor="#BB86FC" />
          </linearGradient>
        </defs>
      </svg>

      {/* Inner counter-rotating ring */}
      <svg
        viewBox="0 0 120 120"
        className="absolute inset-0 w-full h-full orb-ring-ccw opacity-85"
        fill="none"
      >
        <circle
          cx="60"
          cy="60"
          r="42"
          stroke="#BB86FC"
          strokeOpacity="0.55"
          strokeWidth="1.2"
          strokeDasharray="24 14"
          strokeLinecap="round"
        />
      </svg>

      {/* Core glass sphere */}
      <div className="relative w-[56%] h-[56%] rounded-full orb-breathe bg-[radial-gradient(circle_at_35%_30%,#E0FBFF_0%,#00E5FF_28%,#2563EB_58%,#11172A_92%)] border border-[#00E5FF]/60 shadow-[0_0_28px_rgba(0,229,255,0.45)] flex items-center justify-center">
        <div className="w-[38%] h-[38%] rounded-full bg-white/80 blur-[1px]" />
      </div>
    </div>
  );
}
