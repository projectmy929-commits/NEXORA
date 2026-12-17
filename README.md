# NEXORA AI

A mobile-first personal AI workspace prototype, hosted as a static site.

## Current version: 0.2.0

### Working now
- Responsive dark dashboard for mobile and desktop
- AI Chat interface with clearly labelled local prototype responses
- Six specialist task workspaces: Research, Coding, Study, Creative, Automation, Project Manager
- Local chat history, memory notes and quick notes (browser local storage)
- Workspace settings and JSON export
- Installable PWA manifest, app icon and offline app-shell caching
- GitHub Actions static asset checks

### Important limitations
This is still a frontend prototype. It does **not** yet connect to an online generative AI model, live web search, cloud database, authentication, file processing, or background automation. The local assistant uses built-in responses only. Browser-local data stays on that browser/device and is not cloud-synced. Do not enter passwords, API keys, or sensitive personal information.

## GitHub Pages
Repository Settings → Pages → Deploy from a branch → `main` → `/ (root)` → Save.

Site URL: https://projectmy929-commits.github.io/NEXORA/

## Next backend setup
To activate real AI and cloud sync, NEXORA needs a Supabase project (or another backend) and server-side AI provider credentials. These cannot be provisioned safely without the owner's project/account authorization.

Planned backend:
1. Supabase Auth for sign-in.
2. A private per-user chat/memory schema with Row Level Security (RLS).
3. An Edge Function that calls the AI provider; keep provider secrets only in server-side function secrets.
4. Research tools with source citations and usage limits.
5. File processing and voice features after the core backend is verified.

## Free-tier approach
GitHub Pages and the PWA shell can be hosted at no cost within platform limits. Database and AI providers have quotas and may require payment beyond free usage; unlimited AI is not guaranteed to be free.

## Validation
Run locally with Python:
```bash
python tests/check_site.py
```
GitHub Actions runs the same static asset check on pushes and pull requests.
