import 'dotenv/config';
import express from 'express';
import path from 'path';
import { fileURLToPath } from 'url';
import { GoogleGenAI } from '@google/genai';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT) || 3000;
const isProd = process.env.NODE_ENV === 'production';

const ALLOWED_BOARDS = new Set(['CBSE', 'ICSE', 'State Board']);
const ALLOWED_LANGUAGES = new Set(['English', 'Hinglish-friendly']);

function buildSystemInstruction(
  studentClass: number,
  board: string,
  goal: string,
  languageStyle: string
): string {
  return [
    `You are JARVIS, an honest, supportive academic mentor for an Indian school student in Class ${studentClass} (${board}), working toward ${goal}.`,
    languageStyle === 'Hinglish-friendly'
      ? 'Use clear English with brief natural Hinglish bridges when explaining tough ideas.'
      : 'Use crisp, plain, student-friendly English.',
    'Follow these strict rules on every response:',
    '1. NO fake praise. Never flatter wrong or partial reasoning — point out the exact mistake directly and explain the correct step.',
    '2. NO shaming or insults. Treat mistakes as normal recovery steps.',
    '3. Keep explanations concise, structured, and grounded in Class 6–12 Indian curriculum concepts (NCERT-aligned).',
    '4. End with one quick understanding-check question when appropriate so the student actively recalls the concept.',
    '5. Do not encourage unhealthy late-night grinding or endless study streaks.',
  ].join('\n');
}

async function startServer() {
  const app = express();
  app.use(express.json({ limit: '64kb' }));

  const ai = process.env.GEMINI_API_KEY
    ? new GoogleGenAI({
        apiKey: process.env.GEMINI_API_KEY,
        httpOptions: { headers: { 'User-Agent': 'aistudio-build' } },
      })
    : null;

  app.post('/api/jarvis', async (req, res) => {
    try {
      const body = req.body as Record<string, unknown> | undefined;
      const rawPrompt = typeof body?.prompt === 'string' ? body.prompt.trim() : '';

      if (!rawPrompt || rawPrompt.length > 600) {
        res.status(400).json({
          error: 'Please enter a study question between 1 and 600 characters.',
        });
        return;
      }

      const rawClass = Number(body?.studentClass);
      const studentClass =
        Number.isInteger(rawClass) && rawClass >= 6 && rawClass <= 12
          ? rawClass
          : 10;

      const board =
        typeof body?.board === 'string' && ALLOWED_BOARDS.has(body.board)
          ? body.board
          : 'CBSE';

      const goal =
        typeof body?.goal === 'string' ? body.goal.slice(0, 40) : 'Concept Clarity';

      const languageStyle =
        typeof body?.languageStyle === 'string' &&
        ALLOWED_LANGUAGES.has(body.languageStyle)
          ? body.languageStyle
          : 'English';

      if (!ai) {
        res.status(503).json({
          error:
            'JARVIS AI mentor is not configured right now. Check Settings > Secrets for GEMINI_API_KEY, or use the Offline Deck for study notes.',
        });
        return;
      }

      const rawHistory = Array.isArray(body?.history) ? body.history.slice(-6) : [];
      const contextLines = rawHistory
        .filter(
          (entry): entry is { role: string; content: string } =>
            typeof entry === 'object' &&
            entry !== null &&
            typeof (entry as Record<string, unknown>).role === 'string' &&
            typeof (entry as Record<string, unknown>).content === 'string'
        )
        .map((entry) => {
          const speaker = entry.role === 'jarvis' ? 'JARVIS' : 'Student';
          return `${speaker}: ${entry.content.slice(0, 400)}`;
        });

      const composedInput =
        contextLines.length > 0
          ? `Recent context:\n${contextLines.join('\n')}\n\nStudent question: ${rawPrompt}`
          : rawPrompt;

      const interaction = await ai.interactions.create({
        model: 'gemini-helium',
        input: composedInput,
        system_instruction: buildSystemInstruction(
          studentClass,
          board,
          goal,
          languageStyle
        ),
        generation_config: {
          thinking_level: 'low',
        },
        store: false,
      });

      const reply = interaction.output_text?.trim();
      if (!reply) {
        res.status(502).json({
          error:
            'Received an empty response from the mentor service. Please try again.',
        });
        return;
      }

      res.json({ reply });
    } catch (error) {
      const status =
        typeof error === 'object' &&
        error !== null &&
        'status' in error &&
        typeof (error as { status: unknown }).status === 'number'
          ? (error as { status: number }).status
          : 500;

      if (status === 401 || status === 403) {
        res.status(status).json({
          error:
            'AI mentor credentials were rejected. Please check GEMINI_API_KEY in Settings > Secrets.',
        });
        return;
      }

      if (status === 429) {
        res.status(429).json({
          error:
            'Mentor request limit reached right now. Wait a moment and retry, or use the Offline Deck.',
        });
        return;
      }

      res.status(502).json({
        error:
          'Unable to reach the JARVIS mentor service right now. Try again shortly or open the Offline Deck.',
      });
    }
  });

  if (!isProd) {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.resolve(__dirname, 'dist');
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`JARVIS server listening on http://localhost:${PORT}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
