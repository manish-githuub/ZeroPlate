const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const test = require("node:test");

const frontendRoot = path.resolve(__dirname, "..");

function read(relativePath) {
    return fs.readFileSync(path.join(frontendRoot, relativePath), "utf8");
}

test("shared shell provides skip navigation and a semantic main landmark", () => {
    const html = read("index.html");

    assert.match(html, /<a class="skip-link" href="#mainContent">Skip to main content<\/a>/);
    assert.match(html, /<main id="mainContent" class="container" tabindex="-1">/);
});

test("account control exposes disclosure menu semantics and menu items", () => {
    const html = read("index.html");
    const script = read("js/app.js");

    assert.match(html, /id="profileButton"[\s\S]*?aria-haspopup="menu"/);
    assert.match(html, /aria-controls="accountMenu"/);
    assert.match(html, /aria-expanded="false"/);
    assert.match(html, /id="accountMenu"[\s\S]*?role="menu"/);
    assert.match(html, /role="menuitem"/);
    assert.match(script, /profileButton\.addEventListener\("keydown"/);
    assert.match(script, /accountMenu\.addEventListener\("keydown"/);
    assert.match(script, /event\.key === "ArrowDown"/);
    assert.match(script, /event\.key === "Escape"/);
});

test("seasonal banner uses a polite status live region without repeated state updates", () => {
    const html = read("index.html");
    const script = read("js/app.js");

    assert.match(html, /id="seasonalBanner"[\s\S]*?role="status"[\s\S]*?aria-live="polite"[\s\S]*?aria-atomic="true"/);
    assert.match(script, /let activeSeason = null;/);
    assert.match(script, /if \(season === activeSeason\) \{\s*return;/);
});

test("mobile cancellation dialog keeps safe action first and destructive action secondary", () => {
    const html = read("index.html");
    const css = read("css/style.css");

    assert.match(html, /<button id="managerConfirmCancel" class="secondary-btn"/);
    assert.match(html, /<button id="managerConfirmAction" class="danger-btn"/);
    assert.match(css, /@media \(max-width: 600px\)[\s\S]*?\.manager-dialog-actions \{\s*flex-direction: column;/);
    assert.match(css, /\.manager-dialog-actions \.danger-btn \{[\s\S]*?background: var\(--surface\);[\s\S]*?color: var\(--danger\);/);
});

test("skip link and reduced-motion rules remain keyboard and motion accessible", () => {
    const css = read("css/style.css");

    assert.match(css, /\.skip-link \{[\s\S]*?position: fixed;/);
    assert.match(css, /\.skip-link:focus \{[\s\S]*?transform: translateY\(0\);/);
    assert.match(css, /@media \(prefers-reduced-motion: reduce\)/);
    assert.match(css, /animation-duration: \.01ms !important/);
});
