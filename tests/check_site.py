from html.parser import HTMLParser
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
html = (ROOT / "index.html").read_text(encoding="utf-8")

class Check(HTMLParser):
    def __init__(self):
        super().__init__()
        self.ids, self.refs = set(), []
    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if attrs.get("id"):
            self.ids.add(attrs["id"])
        for key in ("src", "href"):
            value = attrs.get(key, "")
            if value.startswith("./") and not value.startswith(("./#", "./?")):
                self.refs.append(value.split("#")[0].split("?")[0])

parser = Check()
parser.feed(html)
assert "<title>NEXORA AI</title>" in html
assert 'name="viewport"' in html
assert 'id="page-chat"' in html
assert 'id="send"' in html
# Auth startup must never abort the entire UI when the remote SDK is unavailable.
assert "async function loadSupabaseSdk()" in html
assert "location.hostname==='appassets.androidplatform.net'" in html
assert "script.src='./vendor/supabase.js'" in html
assert "supabaseSdkError=error" in html
assert "sb=await supabaseSdkReady;" in html
assert "if(!sb)return;" in html
assert "supabaseSdkLoading=true" in html
assert 'id="authMessage" role="status" aria-live="polite"' in html
assert 'id="emailMode"' in html and 'id="phoneMode"' in html
assert 'id="authToggle"' in html
# Chat requests must stay bound to the conversation they started in.
assert "let chatSendInFlight=false;" in html
assert "if(chatSendInFlight)return;" in html
assert "let conversationId=activeConversation;" in html
assert "conversation_id:conversationId" in html
assert "const {data:latestConversations,error:listError}" in html
assert "Cloud workspace needs attention" in html
assert "Could not load conversation:" in html
assert "Sign out failed:" in html
assert "Object.assign(window," in html
assert "deleteMemory" in html and "extractPdf" in html and "askPdf" in html
assert "analyzeImage" in html and "ocrImage" in html
assert "async function deleteMemory()" in html
assert "content.length>20000" in html
# Specialist agents must send distinct system instructions to the protected AI endpoint.
assert "const agentSystems={" in html
for agent in ("Chat", "Research", "Coding", "Writing", "Study"):
    assert agent in html, f"Missing specialist agent: {agent}"
assert "system:agentSystems[activeAgent]||agentSystems.Chat" in html
assert "Task-specific instructions active" in html
assert "7 task workspaces" in html
# PDF Studio must support upload validation, preview, extraction and AI analysis.
for feature in ("page-pdf", "pdfFile", "pdfPreview", "extractPdf", "askPdf", "summarizePdf", "pdfjs-dist@4.10.38", "15*1024*1024", "doc.numPages>50"):
    assert feature in html, f"Missing PDF Studio feature: {feature}"
# Image Studio must validate, preview, analyze and OCR selected images.
for feature in ("page-image", "imageFile", "imagePreview", "analyzeImage", "ocrImage", "tesseract.js@5.1.1", "5*1024*1024", "image/png,image/jpeg,image/webp"):
    assert feature in html, f"Missing Image Studio feature: {feature}"
assert 'onclick="deleteMemory()"' in html
assert "nexora-shell-v14" in (ROOT / "sw.js").read_text(encoding="utf-8")
# Dark home layout and independent Studio pages.
for studio in ("Study Studio", "Research Studio", "Coding Studio", "Creative Studio", "Music Studio", "Social Studio", "Explore Studio", "Writing Studio", "Plugin Store"):
    assert studio in html, f"Missing studio tile: {studio}"
assert 'class="grid home-grid"' in html
assert 'id="studioPages"' in html
assert "const studioDefinitions=[" in html
assert "function mountStudioPages()" in html
assert "async function runStudioTask(item)" in html
assert "function renderPluginStore()" in html
assert "MCP gateway" in html
assert "nexora-shell-v14" in (ROOT / "sw.js").read_text(encoding="utf-8")
assert "serviceWorker.register('./sw.js')" in html
for ref in parser.refs:
    assert (ROOT / ref[2:]).exists(), f"Missing local asset: {ref}"
for path in ("manifest.webmanifest", "sw.js", "icon.svg"):
    assert (ROOT / path).exists(), f"Missing required file: {path}"
print(f"PASS: NEXORA static shell; {len(parser.ids)} IDs and {len(parser.refs)} local references checked.")