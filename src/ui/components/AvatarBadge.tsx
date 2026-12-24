import { useState } from 'react';
import { Compass, Hexagon, Orbit } from 'lucide-react';
import type { AvatarId } from '../../domain/models';

const SCHOLAR_CREST_SRC = '/src/assets/images/hero_avatar_scholar_1798108507657.jpg';

interface AvatarBadgeProps {
  avatarId: AvatarId;
  size?: 'sm' | 'md' | 'lg';
  alt?: string;
  decorative?: boolean;
}

export function AvatarBadge({
  avatarId,
  size = 'md',
  alt = 'Student crest avatar',
  decorative = false,
}: AvatarBadgeProps) {
  const [imgFailed, setImgFailed] = useState(false);

  const boxSize = {
    sm: 'w-10 h-10 rounded-[12px]',
    md: 'w-14 h-14 rounded-[14px]',
    lg: 'w-20 h-20 rounded-[16px]',
  }[size];

  const iconSize = {
    sm: 'w-5 h-5',
    md: 'w-7 h-7',
    lg: 'w-9 h-9',
  }[size];

  if (avatarId === 'scholar' && !imgFailed) {
    return (
      <div
        aria-hidden={decorative || undefined}
        className={`${boxSize} overflow-hidden shrink-0 border border-[#00E5FF]/35 bg-[#0A0E1A]`}
      >
        <img
          src={SCHOLAR_CREST_SRC}
          alt={decorative ? '' : alt}
          referrerPolicy="no-referrer"
          onError={() => setImgFailed(true)}
          className="w-full h-full object-cover"
        />
      </div>
    );
  }

  const palette = {
    scholar: 'from-[#00E5FF]/25 to-[#BB86FC]/25 text-[#00E5FF] border-[#00E5FF]/35',
    orbit: 'from-[#00E5FF]/25 to-[#2563EB]/25 text-[#00E5FF] border-[#00E5FF]/35',
    prism: 'from-[#BB86FC]/25 to-[#00E5FF]/20 text-[#BB86FC] border-[#BB86FC]/35',
    compass: 'from-[#34D399]/20 to-[#00E5FF]/20 text-[#34D399] border-[#34D399]/35',
  }[avatarId];

  const Icon = avatarId === 'orbit' ? Orbit : avatarId === 'prism' ? Hexagon : Compass;

  return (
    <div
      className={`${boxSize} shrink-0 border bg-gradient-to-br ${palette} flex items-center justify-center`}
      role={decorative ? undefined : 'img'}
      aria-label={decorative ? undefined : alt}
      aria-hidden={decorative || undefined}
    >
      <Icon className={iconSize} aria-hidden="true" />
    </div>
  );
}
