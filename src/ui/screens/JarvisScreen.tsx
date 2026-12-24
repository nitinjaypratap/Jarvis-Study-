import { useState, type FormEvent } from 'react';
import { Send, BookOpen, AlertCircle, RotateCcw, Trash2 } from 'lucide-react';
import type { JarvisMessage, StudentProfile } from '../../domain/models';
import { OFFLINE_REFERENCE_CARDS, getSubjectMeta } from '../../data/curriculum';
import { GlowCard } from '../components/GlowCard';
import { GradientButton } from '../components/GradientButton';
import { JarvisOrb } from '../components/JarvisOrb';

interface JarvisScreenProps {
  profile: StudentProfile;
  messages: JarvisMessage[];
  preferredLanguageNote: 'English' | 'Hinglish-friendly';
  onAppendMessage: (msg: JarvisMessage) => void;
  onClearHistory: () => void;
}

const STARTER_PROMPTS = [
  'Explain Ohm law with a simple Indian home example.',
  'Why does discriminant D = 0 give equal quadratic roots?',
  'Compare mitosis and meiosis in 3 clear bullets.',
  'Give me a 1-question honesty check on Article 32.',
];

export function JarvisScreen({
  profile,
  messages,
  preferredLanguageNote,
  onAppendMessage,
  onClearHistory,
}: JarvisScreenProps) {
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [lastPrompt, setLastPrompt] = useState<string | null>(null);
  const [showOfflineDeck, setShowOfflineDeck] = useState(false);

  async function sendPrompt(promptText: string) {
    const clean = promptText.trim();
    if (!clean || loading) return;

    setErrorMsg(null);
    setLastPrompt(clean);

    const userMsg: JarvisMessage = {
      id: `msg_${Date.now()}_u`,
      role: 'user',
      content: clean,
      createdAt: new Date().toISOString(),
    };
    onAppendMessage(userMsg);
    setInput('');
    setLoading(true);

    try {
      const response = await fetch('/api/jarvis', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          prompt: clean,
          studentClass: profile.studentClass,
          board: profile.board,
          goal: profile.goal,
          languageStyle: preferredLanguageNote,
          history: messages.slice(-6).map((m) => ({
            role: m.role,
            content: m.content,
          })),
        }),
      });

      const data = (await response.json().catch(() => ({}))) as {
        reply?: string;
        error?: string;
      };

      if (!response.ok || !data.reply) {
        throw new Error(
          data.error ||
            'Unable to reach the JARVIS mentor service right now. You can use the Offline Reference cards below.'
        );
      }

      onAppendMessage({
        id: `msg_${Date.now()}_j`,
        role: 'jarvis',
        content: data.reply,
        createdAt: new Date().toISOString(),
      });
    } catch (err) {
      const message =
        err instanceof Error
          ? err.message
          : 'Connection unavailable. Use Offline Concept Reference below.';
      setErrorMsg(message);
    } finally {
      setLoading(false);
    }
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    void sendPrompt(input);
  }

  return (
    <div className="space-y-6 animate-enter">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="space-y-1">
          <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#E8EEF7]">
            JARVIS Mentor
          </h1>
          <p className="text-sm text-slate-400">
            Honest explanations for Class {profile.studentClass} {profile.board} · No fake praise
          </p>
        </div>

        <div className="flex items-center gap-2">
          <GradientButton
            size="sm"
            variant="secondary"
            onClick={() => setShowOfflineDeck((prev) => !prev)}
          >
            <BookOpen className="w-3.5 h-3.5" aria-hidden="true" />
            <span>{showOfflineDeck ? 'Hide Offline Deck' : 'Offline Deck'}</span>
          </GradientButton>
          {messages.length > 0 && (
            <GradientButton
              size="sm"
              variant="ghost"
              onClick={onClearHistory}
              aria-label="Clear chat history"
            >
              <Trash2 className="w-3.5 h-3.5" aria-hidden="true" />
              <span>Clear</span>
            </GradientButton>
          )}
        </div>
      </div>

      {/* Offline Formula Reference Deck */}
      {showOfflineDeck && (
        <GlowCard subtle className="p-5 space-y-4">
          <div className="space-y-0.5">
            <h2 className="text-base font-semibold text-[#E8EEF7]">
              Offline Concept Reference
            </h2>
            <p className="text-xs text-slate-400">
              Available anytime without internet access.
            </p>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
            {OFFLINE_REFERENCE_CARDS.map((card) => {
              const meta = getSubjectMeta(card.subject);
              return (
                <div
                  key={card.id}
                  className="p-4 rounded-[12px] bg-[#0A0E1A]/80 border border-slate-800/90 space-y-1.5"
                >
                  <p className="text-xs text-[#00E5FF]">{meta.name}</p>
                  <h3 className="text-sm font-semibold text-[#E8EEF7]">
                    {card.title}
                  </h3>
                  <p className="font-mono text-xs text-slate-200">{card.formula}</p>
                  <p className="text-xs text-slate-400">{card.note}</p>
                </div>
              );
            })}
          </div>
        </GlowCard>
      )}

      {/* Main Mentor Workspace */}
      <GlowCard className="p-5 sm:p-6 flex flex-col gap-5 min-h-[460px]">
        <div className="flex-1 space-y-4 overflow-y-auto max-h-[460px] pr-1">
          {messages.length === 0 ? (
            <div className="py-8 flex flex-col items-center text-center space-y-5">
              <JarvisOrb size="md" thinking={loading} />
              <div className="space-y-1.5 max-w-md">
                <h2 className="text-lg font-semibold text-[#E8EEF7]">
                  Ask a concept question
                </h2>
                <p className="text-sm text-slate-400">
                  I give clear steps, point out mistakes directly, and never reward guessing. Messages stay stored only on this device.
                </p>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 w-full max-w-2xl pt-2">
                {STARTER_PROMPTS.map((starter) => (
                  <button
                    key={starter}
                    type="button"
                    onClick={() => void sendPrompt(starter)}
                    className="p-3.5 rounded-[12px] bg-[#0A0E1A]/75 border border-slate-800 text-left text-xs text-slate-200 hover:border-[#00E5FF]/50 transition-colors min-h-[48px] cursor-pointer"
                  >
                    {starter}
                  </button>
                ))}
              </div>
            </div>
          ) : (
            <div className="space-y-4">
              {messages.map((msg) => (
                <div
                  key={msg.id}
                  className={`flex ${
                    msg.role === 'user' ? 'justify-end' : 'justify-start'
                  }`}
                >
                  <div
                    className={`max-w-[85%] sm:max-w-[76%] rounded-[14px] px-4 py-3 text-sm leading-relaxed whitespace-pre-wrap ${
                      msg.role === 'user'
                        ? 'bg-[#00E5FF]/14 border border-[#00E5FF]/35 text-[#E8EEF7]'
                        : 'bg-[#0A0E1A]/90 border border-slate-800 text-slate-200'
                    }`}
                  >
                    <p className="text-[11px] text-slate-400 mb-1">
                      {msg.role === 'user' ? profile.name : 'JARVIS'}
                    </p>
                    {msg.content}
                  </div>
                </div>
              ))}

              {loading && (
                <div className="flex items-center gap-3 text-sm text-slate-400">
                  <JarvisOrb size="sm" thinking label="Thinking" />
                  <span>Preparing an honest explanation…</span>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Error banner — never silently masked with fake answers */}
        {errorMsg && (
          <div
            role="alert"
            className="p-4 rounded-[12px] border border-[#F87171]/40 bg-[#F87171]/10 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
          >
            <div className="flex items-start gap-2.5 text-sm text-[#FCA5A5]">
              <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" aria-hidden="true" />
              <span>{errorMsg}</span>
            </div>
            {lastPrompt && (
              <GradientButton
                size="sm"
                variant="secondary"
                onClick={() => void sendPrompt(lastPrompt)}
              >
                <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
                <span>Retry</span>
              </GradientButton>
            )}
          </div>
        )}

        {/* Composer */}
        <form onSubmit={handleSubmit} className="flex items-center gap-2.5 pt-2 border-t border-slate-800/80">
          <label htmlFor="jarvis-input" className="sr-only">
            Ask JARVIS a study question
          </label>
          <input
            id="jarvis-input"
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask a doubt from Maths, Science, English, or Social..."
            maxLength={500}
            className="flex-1 h-12 rounded-[12px] bg-[#0A0E1A] border border-slate-700/80 px-4 text-sm text-[#E8EEF7] placeholder:text-slate-500 focus:border-[#00E5FF] focus:outline-none"
          />
          <GradientButton type="submit" disabled={loading || input.trim().length === 0}>
            <Send className="w-4 h-4" aria-hidden="true" />
            <span>Send</span>
          </GradientButton>
        </form>
      </GlowCard>
    </div>
  );
}
