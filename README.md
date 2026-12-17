# NEXORA AI

A mobile-first personal AI workspace prototype.

## Current version: 0.1.0

### Working now
- Responsive dark dashboard for mobile and desktop
- AI Chat interface with clearly labelled local prototype responses
- Six specialist agent workspaces: Research, Coding, Study, Creative, Automation, Project Manager
- Local chat history
- Local memory notes and quick notes
- Workspace settings
- Export local data as JSON

### Important limitations
This version is a frontend prototype. It does **not** yet connect to an online generative AI model, live web search, cloud database, authentication, file processing, or background automation. The local assistant uses simple built-in responses. Do not enter secrets or API keys.

## GitHub Pages
Repository Settings → Pages → Deploy from a branch → `main` → `/ (root)` → Save.

Site URL: https://projectmy929-commits.github.io/NEXORA/

## Next development steps
1. Add a secure server-side AI endpoint; keep provider keys in server secrets.
2. Add Supabase Auth and per-user database policies (RLS).
3. Persist chats and memory in the database.
4. Add real agent routing and web research with citations.
5. Add safe file upload and processing.
6. Add tests, accessibility improvements and installable PWA support.

## Free-tier approach
The frontend and GitHub Pages can be hosted free within their limits. AI inference, database usage and other APIs may have free quotas or usage limits and are not guaranteed to remain free.
