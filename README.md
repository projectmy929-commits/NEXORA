# NEXORA AI

A mobile-first personal AI workspace, hosted on GitHub Pages and connected to a dedicated Supabase backend.

## Current version: 0.3.0 — Core cloud foundation

### Connected
- Supabase project: `NEXORA-AI` (separate from PAHU)
- Supabase Auth: email + password sign-up and sign-in
- Cloud conversations and messages
- Private per-user memory stored in Postgres
- Row Level Security (RLS) on all NEXORA tables
- Mobile-first dashboard and installable PWA shell
- Six specialist workspaces: Research, Coding, Study, Creative, Automation, Project Manager
- Local quick notes and chat export

### Important limitations
- Chat messages are saved to the cloud, but AI responses are currently starter responses. A real generative AI model is **not connected yet**.
- Email verification may be required depending on the Supabase Auth settings.
- Quick Notes remain browser-local; cloud memory is account-synced.
- Research/web search, file processing, voice and autonomous agent actions are not connected yet.
- Do not put passwords, secret keys or service-role keys in this public repository.

## Architecture
- Frontend/PWA: HTML, CSS and JavaScript
- Hosting/source control: GitHub Pages + GitHub
- Authentication/database: Supabase Auth + Postgres
- Data security: per-user Row Level Security (RLS)
- Planned AI execution: Supabase Edge Function calling a server-side AI provider secret

## GitHub Pages
Repository Settings → Pages → Deploy from a branch → `main` → `/ (root)` → Save.

Site URL: https://projectmy929-commits.github.io/NEXORA/

## Free-tier approach
GitHub Pages and Supabase may be usable within their free quotas, subject to current platform limits. AI model providers have their own rate limits and may require payment; unlimited AI is not guaranteed to be free.

## Next milestones
1. Connect a real AI model through a server-side Edge Function.
2. Test sign-up, email verification, sign-in, chat persistence and memory across devices.
3. Add secure file uploads and PDF/image understanding.
4. Add voice input/output, live research with citations, and agent workflows.
5. Add automation and optional social-media integrations only when needed.
