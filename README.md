# NEXORA AI

A mobile-first AI workspace hosted on GitHub Pages with a dedicated Supabase backend.

## Current implementation

- Email/password authentication through Supabase Auth.
- Phone-number SMS OTP flow in the interface (requires Phone Auth and an SMS provider configured in Supabase).
- Cloud conversations and messages in Supabase Postgres.
- Per-user cloud memory.
- Home and Studio workspaces with Research, Coding, Study, Creative, Automation and Project Manager prompt workspaces.
- Local quick notes and JSON chat export.
- PWA shell and Android WebView wrapper.

## AI connection

The chat frontend calls the Supabase Edge Function `nexora-chat`. Actual AI replies depend on that function being deployed correctly and its provider secret/model configuration being valid. Never place an AI provider key, Supabase service-role key, or other secret in this public repository or in browser code.

## Current limitations

- The specialist workspaces currently prepare prompts; they are not independent autonomous agents.
- Web search, PDF/document processing, image understanding, voice, file uploads and external automation are not implemented as complete end-to-end features.
- Quick Notes are stored locally in the current browser/device; cloud memory is account-backed.
- SMS delivery depends on a configured provider and may incur charges.
- A successful GitHub Actions build does not prove authentication, SMS delivery, AI replies or Android installation work on a real device. These require live integration tests.

## Architecture

- Frontend/PWA: HTML, CSS and JavaScript
- Hosting: GitHub Pages
- Authentication/database: Supabase Auth and Postgres
- AI execution: Supabase Edge Function calling a server-side AI provider
- Android: WebView wrapper loading the hosted web app

## GitHub Pages

Repository Settings → Pages → Deploy from a branch → `main` → `/(root)`.

Site: https://projectmy929-commits.github.io/NEXORA/

## Security

Use Row Level Security for all user-owned records. Keep provider secrets and Supabase service-role credentials in server-side secrets only. Do not commit credentials to Git.

## Cost

GitHub Pages and Supabase may fit within free quotas, subject to current limits. SMS and AI provider usage may cost money; unlimited use is not guaranteed to be free.
