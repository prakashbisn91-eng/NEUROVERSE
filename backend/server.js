/**
 * NEUROVERSE Secure Backend Proxy for Gemini AI
 * Keeps GEMINI_API_KEY strictly on the server (never inside the Android APK).
 * Requires Node.js 18+ (uses built-in http & fetch; zero npm install needed).
 */
const http = require('http');

const PORT = process.env.PORT || 8080;
const GEMINI_API_KEY = process.env.GEMINI_API_KEY || '';
const GEMINI_MODEL = process.env.GEMINI_MODEL || 'gemini-2.0-flash';
const APP_AUTH_TOKEN = process.env.APP_AUTH_TOKEN || '';

// Simple in-memory per-IP rate limiter (30 requests per minute)
const rateBuckets = new Map();
const RATE_LIMIT = 30;
const WINDOW_MS = 60_000;

function checkRateLimit(ip) {
  const now = Date.now();
  const entry = rateBuckets.get(ip) || { count: 0, resetAt: now + WINDOW_MS };
  if (now > entry.resetAt) {
    entry.count = 0;
    entry.resetAt = now + WINDOW_MS;
  }
  entry.count += 1;
  rateBuckets.set(ip, entry);
  return entry.count <= RATE_LIMIT;
}

function sendJson(res, statusCode, payload) {
  res.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store'
  });
  res.end(JSON.stringify(payload));
}

const server = http.createServer(async (req, res) => {
  if (req.method === 'GET' && req.url === '/health') {
    return sendJson(res, 200, {
      status: 'ok',
      service: 'neuroverse-ai-backend',
      geminiConfigured: Boolean(GEMINI_API_KEY)
    });
  }

  if (req.method !== 'POST' || req.url !== '/api/neuro-ai') {
    return sendJson(res, 404, { error: 'Not found' });
  }

  const clientIp = req.headers['x-forwarded-for'] || req.socket.remoteAddress || 'unknown';
  if (!checkRateLimit(String(clientIp))) {
    return sendJson(res, 429, { error: 'Too many requests. Please wait a moment.' });
  }

  if (APP_AUTH_TOKEN) {
    const authHeader = req.headers['authorization'] || '';
    if (authHeader !== `Bearer ${APP_AUTH_TOKEN}`) {
      return sendJson(res, 401, { error: 'Unauthorized request.' });
    }
  }

  if (!GEMINI_API_KEY) {
    return sendJson(res, 503, { error: 'GEMINI_API_KEY is not configured on the backend server.' });
  }

  let body = '';
  req.on('data', (chunk) => {
    body += chunk;
    if (body.length > 64_000) {
      req.destroy();
    }
  });

  req.on('end', async () => {
    try {
      const parsed = JSON.parse(body || '{}');
      const prompt = typeof parsed.prompt === 'string' ? parsed.prompt.trim() : '';
      const mode = typeof parsed.mode === 'string' ? parsed.mode : 'LEARNING';
      const context = typeof parsed.context === 'string' ? parsed.context : '';

      if (!prompt || prompt.length > 4000) {
        return sendJson(res, 400, { error: 'Prompt must be between 1 and 4000 characters.' });
      }

      if (mode === 'CHALLENGE') {
        return sendJson(res, 200, {
          reply: 'Challenge Mode is active. Neuro AI assistance is paused until you finish or switch modes.',
          mode
        });
      }

      const systemInstruction = [
        'You are NEURO AI, the built-in personal cognitive and English tutor inside the NEUROVERSE Android app.',
        'Be encouraging, clear, structured, and concise. Never shame learners for mistakes.',
        mode === 'HINT'
          ? 'CRITICAL RULE: HINT MODE IS ACTIVE. Give a helpful strategic nudge or first step, and NEVER reveal the direct final answer unless the user explicitly writes "reveal solution".'
          : 'LEARNING MODE IS ACTIVE. Explain concepts clearly, support English and simple Hindi explanations when helpful, and teach transferable strategies.',
        context ? `Active App Context: ${context}` : ''
      ].filter(Boolean).join('\n');

      const geminiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(GEMINI_MODEL)}:generateContent?key=${encodeURIComponent(GEMINI_API_KEY)}`;
      const controller = new AbortController();
      const timeout = setTimeout(() => controller.abort(), 15_000);

      const apiRes = await fetch(geminiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        signal: controller.signal,
        body: JSON.stringify({
          system_instruction: { parts: [{ text: systemInstruction }] },
          contents: [{ role: 'user', parts: [{ text: prompt }] }],
          generationConfig: { temperature: 0.6, maxOutputTokens: 700 }
        })
      });
      clearTimeout(timeout);

      if (!apiRes.ok) {
        return sendJson(res, 502, { error: `Upstream AI service returned status ${apiRes.status}` });
      }

      const data = await apiRes.json();
      const reply = data?.candidates?.[0]?.content?.parts?.[0]?.text?.trim()
        || 'I could not generate a response right now. Please try rephrasing your question.';

      return sendJson(res, 200, { reply, mode, provider: 'gemini-backend' });
    } catch (err) {
      return sendJson(res, 500, { error: 'Backend request failed. Please try again.' });
    }
  });
});

server.listen(PORT, () => {
  console.log(`NEUROVERSE AI backend listening on port ${PORT}`);
});
