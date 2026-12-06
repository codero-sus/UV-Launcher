/* ============================================================
   UV-Launcher — UI application
   Vanilla SPA: renders pages, talks to the JSON API, manages state.
   ============================================================ */

const API = (path, opts = {}) =>
  fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...opts,
    body: opts.body ? JSON.stringify(opts.body) : undefined
  }).then(async (r) => {
    const text = await r.text();
    const data = text ? JSON.parse(text) : {};
    if (!r.ok) throw new Error(data.error || `HTTP ${r.status}`);
    return data;
  });

const state = {
  route: 'home',
  info: {},
  preferences: {},
  settings: {},
  instances: [],
  accounts: [],
  versions: [],
  loaders: [],
  downloads: [],
  java: [],
  mods: [],
  logs: [],
  powerUser: false,
  toasts: []
};

/* ---------------- icons (inline svg) ---------------- */
const I = {
  home: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 9.5 12 3l9 6.5V21a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1z"/></svg>',
  block: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2 3 7v10l9 5 9-5V7z"/><path d="M3 7l9 5 9-5M12 12v10"/></svg>',
  user: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 4-6 8-6s8 2 8 6"/></svg>',
  download: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 3v12m0 0 4-4m-4 4-4-4M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2"/></svg>',
  package: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 8 12 3 3 8v8l9 5 9-5z"/><path d="M3 8l9 5 9-5M12 13v8"/></svg>',
  wrench: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14.7 6.3a4 4 0 0 0-5.4 5.4L4 17l3 3 5.3-5.3a4 4 0 0 0 5.4-5.4l-2.3 2.3-2-2z"/></svg>',
  server: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="7" rx="2"/><rect x="3" y="13" width="18" height="7" rx="2"/><path d="M7 7.5h.01M7 16.5h.01"/></svg>',
  log: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 4h16v16H4zM8 8h8M8 12h8M8 16h5"/></svg>',
  settings: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 0 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.9.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.9 1.7 1.7 0 0 0-1.5-1H3a2 2 0 0 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.9l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.9.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 0 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.9-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.9V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 0 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z"/></svg>',
  plus: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 5v14M5 12h14"/></svg>',
  play: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>',
  trash: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 6h18M8 6V4a1 1 0 0 1 1-1h6a1 1 0 0 1 1 1v2m2 0v14a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V6"/></svg>',
  copy: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h10a1 1 0 0 1 1 1v1"/></svg>',
  folder: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/></svg>',
  refresh: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12a9 9 0 1 1-3-6.7M21 4v5h-5"/></svg>',
  search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="7"/><path d="m21 21-4.3-4.3"/></svg>',
  x: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 6 6 18M6 6l12 12"/></svg>',
  edit: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4z"/></svg>',
  chip: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="6" y="6" width="12" height="12" rx="2"/><path d="M9 9h6v6H9zM9 2v2M15 2v2M9 20v2M15 20v2M2 9h2M2 15h2M20 9h2M20 15h2"/></svg>',
  check: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 6 9 17l-5-5"/></svg>'
};

/* ---------------- helpers ---------------- */
const el = (html) => {
  const t = document.createElement('template');
  t.innerHTML = html.trim();
  return t.content.firstElementChild;
};
const esc = (s) => String(s == null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const fmtBytes = (b) => { if (!b) return '0 B'; const u = ['B','KB','MB','GB']; const i = Math.floor(Math.log(b)/Math.log(1024)); return (b/Math.pow(1024,i)).toFixed(i?1:0) + ' ' + u[i]; };
const fmtTime = (t) => new Date(t).toLocaleTimeString();
const tag = (text, cls = '') => `<span class="tag ${cls}">${esc(text)}</span>`;

function toast(msg, type = '') {
  state.toasts.push({ msg, type });
  renderToasts();
  setTimeout(() => { state.toasts = state.toasts.filter((t) => t.msg !== msg); renderToasts(); }, 3200);
}
function renderToasts() {
  let wrap = document.querySelector('.toast-wrap');
  if (!wrap) { wrap = el('<div class="toast-wrap"></div>'); document.body.appendChild(wrap); }
  wrap.innerHTML = state.toasts.map((t) => `<div class="toast ${t.type}">${esc(t.msg)}</div>`).join('');
}

/* ---------------- navigation ---------------- */
const NAV = [
  { id: 'home', label: 'Home', icon: I.home },
  { id: 'instances', label: 'Instances', icon: I.block },
  { id: 'versions', label: 'Install Version', icon: I.download },
  { id: 'accounts', label: 'Accounts', icon: I.user },
  { section: 'Power User' },
  { id: 'mods', label: 'Mods', icon: I.package, power: true },
  { id: 'worlds', label: 'Worlds', icon: I.folder, power: true },
  { id: 'servers', label: 'Servers', icon: I.server, power: true },
  { id: 'downloads', label: 'Downloads', icon: I.download },
  { id: 'logs', label: 'Log Console', icon: I.log },
  { id: 'settings', label: 'Settings', icon: I.settings }
];

function navigate(id) {
  state.route = id;
  render();
}

/* ---------------- pages ---------------- */

const PAGES = {};

PAGES.home = async () => {
  const inst = state.instances.length;
  const acc = state.accounts.length;
  return `
    <div class="hero">
      <h1>Welcome back, Minecraftr ⚡</h1>
      <p>UV-Launcher is a free, open, cross-platform Minecraft launcher. Fast, beautiful, and simple — flip the Power-User toggle for deep control.</p>
      <div class="hero-actions">
        <button class="btn btn-primary" data-act="new-instance">${I.plus} New Instance</button>
        <button class="btn" data-act="nav:instances">${I.block} My Instances</button>
      </div>
    </div>
    <div class="stat-grid mb-4">
      <div class="stat"><div class="stat-val">${inst}</div><div class="stat-label">Instances</div></div>
      <div class="stat"><div class="stat-val">${acc}</div><div class="stat-label">Accounts</div></div>
      <div class="stat"><div class="stat-val">${state.versions.length || '—'}</div><div class="stat-label">Versions Available</div></div>
      <div class="stat"><div class="stat-val">${state.java.length || 0}</div><div class="stat-label">Java Installs</div></div>
    </div>
    <div class="section-title">Quick Actions</div>
    <div class="grid grid-3">
      <div class="card card-pad" data-act="nav:versions"><strong>${I.download} Install a Version</strong><p class="muted text-sm mt-2">Pick a release, snapshot, or a loader (Fabric, Forge, NeoForge, Quilt, OptiFine).</p></div>
      <div class="card card-pad" data-act="nav:accounts"><strong>${I.user} Switch Account</strong><p class="muted text-sm mt-2">Microsoft, offline, or Ely.by — multiple accounts in one vault.</p></div>
      <div class="card card-pad" data-act="nav:downloads"><strong>${I.download} Downloads</strong><p class="muted text-sm mt-2">Parallel, resumable, sha1-verified downloads with progress.</p></div>
    </div>
    <div class="divider"></div>
    <div class="section-title">News</div>
    <div class="card card-pad">
      <h3 class="mb-2">UV-Launcher v0.1.0</h3>
      <p class="muted">First milestone is live: instance management, version engine, download & launch pipeline, offline + Ely.by accounts, and a Power-User suite. Microsoft login is UI-ready — add your Azure client ID in Settings.</p>
    </div>
  `;
};

PAGES.instances = () => {
  const cards = state.instances.map((inst, i) => `
    <div class="instance-card" style="animation-delay:${i * 40}ms" data-act="instance:open" data-id="${esc(inst.id)}">
      ${inst.icon ? `<img class="instance-icon" src="${esc(inst.icon)}" onerror="this.style.display='none';this.nextElementSibling.style.display='grid'"/><div class="instance-icon" style="display:none">${I.block}</div>` : `<div class="instance-icon">${I.block}</div>`}
      <div class="instance-name">${esc(inst.name)}</div>
      <div class="instance-meta">${tag(inst.version)} ${inst.loader && inst.loader !== 'vanilla' ? tag(inst.loader, 'loader') : ''}</div>
      ${inst.note ? `<div class="instance-note">${esc(inst.note)}</div>` : ''}
      <div class="instance-card-actions">
        <button class="btn btn-primary btn-sm" data-act="instance:launch" data-id="${esc(inst.id)}">${I.play} Launch</button>
        <button class="btn btn-icon btn-sm" data-act="instance:duplicate" data-id="${esc(inst.id)}" title="Duplicate">${I.copy}</button>
        <button class="btn btn-icon btn-sm" data-act="instance:delete" data-id="${esc(inst.id)}" title="Delete">${I.trash}</button>
      </div>
    </div>
  `).join('');
  return `
    <div class="page-head row between">
      <div><h1>Instances</h1><p>Create, manage and launch your Minecraft instances.</p></div>
      <button class="btn btn-primary" data-act="new-instance">${I.plus} New Instance</button>
    </div>
    ${state.instances.length ? `<div class="grid grid-instances">${cards}</div>` : `<div class="empty"><div class="emoji">${I.block}</div><p>No instances yet. Create your first one to get started.</p><button class="btn btn-primary mt-3" data-act="new-instance">${I.plus} New Instance</button></div>`}
  `;
};

PAGES.versions = () => {
  const opts = state.versions.map((v) => `<option value="${esc(v.id)}">${esc(v.id)} (${esc(v.type)})</option>`).join('');
  const loaderOpts = state.loaders.map((l) => `<option value="${esc(l.id)}">${esc(l.name)} — ${esc(l.description)}</option>`).join('');
  return `
    <div class="page-head"><h1>Install a Version</h1><p>Choose a Minecraft version and loader. Wizard downloads everything automatically.</p></div>
    <div class="grid grid-3">
      <div class="card card-pad">
        <div class="section-title">1 · Minecraft Version</div>
        <div class="field">
          <label>Version</label>
          <select class="select" id="ver-select">${opts}</select>
        </div>
        <div class="field">
          <label class="row gap-2"><input type="checkbox" id="exp-toggle" ${state.preferences.showExperimentalVersions ? 'checked' : ''}/> Show experimental / old snapshots</label>
        </div>
      </div>
      <div class="card card-pad">
        <div class="section-title">2 · Loader</div>
        <div class="field">
          <label>Loader</label>
          <select class="select" id="loader-select">${loaderOpts}</select>
        </div>
        <div class="field">
          <label>Loader Version</label>
          <input class="input" id="loader-version" placeholder="auto (latest)"/>
        </div>
      </div>
      <div class="card card-pad">
        <div class="section-title">3 · Instance Name</div>
        <div class="field">
          <label>Instance name</label>
          <input class="input" id="inst-name" placeholder="e.g. My Fabric Server"/>
        </div>
        <button class="btn btn-primary w-full" data-act="versions:install" style="width:100%">${I.download} Install</button>
        <p class="hint mt-3">Installing queues a download task you can track on the Downloads page.</p>
      </div>
    </div>
  `;
};

PAGES.accounts = () => {
  const cards = state.accounts.map((a) => {
    const initial = (a.name || '?').charAt(0).toUpperCase();
    const kindLabel = { microsoft: 'Microsoft', offline: 'Offline', elyby: 'Ely.by' }[a.kind] || a.kind;
    const skin = a.profile && a.profile.skinUrl;
    return `
      <div class="account-card">
        <div class="account-avatar">${esc(initial)}</div>
        <div class="account-info">
          <div class="account-name">${esc(a.name)} ${tag(kindLabel)}</div>
          <div class="account-meta">${esc(a.uuid)} ${a.note ? '· ' + esc(a.note) : ''}</div>
        </div>
        <div class="btn-row">
          <button class="btn btn-sm" data-act="account:note" data-id="${esc(a.id)}">${I.edit} Note</button>
          <button class="btn btn-icon btn-sm btn-danger" data-act="account:delete" data-id="${esc(a.id)}">${I.trash}</button>
        </div>
      </div>
    `;
  }).join('');
  return `
    <div class="page-head"><h1>Accounts</h1><p>Multi-account vault. Microsoft (official), offline (free), and Ely.by.</p></div>
    <div class="grid grid-3 mb-4">
      <div class="card card-pad" data-act="account:offline">
        <div class="section-title">${I.user} Offline</div>
        <p class="muted text-sm">Free, no purchase. Name-only login with offline UUID and Mojang skin-by-name.</p>
        <button class="btn btn-primary mt-3">Add Offline Account</button>
      </div>
      <div class="card card-pad" data-act="account:elyby">
        <div class="section-title">${I.user} Ely.by</div>
        <p class="muted text-sm">Full Ely.by auth with skins & capes from skinsystem.ely.by.</p>
        <button class="btn btn-primary mt-3">Login with Ely.by</button>
      </div>
      <div class="card card-pad" data-act="account:microsoft">
        <div class="section-title">${I.user} Microsoft</div>
        <p class="muted text-sm">Official OAuth device-code → XSTS → Minecraft. ${state.settings.microsoftConfigured ? 'Configured ✓' : 'Needs Azure client ID'}</p>
        <button class="btn ${state.settings.microsoftConfigured ? 'btn-primary' : ''} mt-3">Device Code Login</button>
      </div>
    </div>
    <div class="section-title">Vault (${state.accounts.length})</div>
    ${state.accounts.length ? `<div class="col">${cards}</div>` : `<div class="empty"><div class="emoji">${I.user}</div><p>No accounts yet. Add one above.</p></div>`}
  `;
};

PAGES.downloads = () => {
  const rows = state.downloads.map((d) => {
    const pct = d.totalBytes ? Math.min(100, (d.bytesDownloaded / d.totalBytes) * 100) : 0;
    const cls = d.status === 'error' ? 'error' : d.status === 'done' ? 'done' : '';
    return `
      <div class="progress-row">
        <div class="progress-head"><span>${esc(d.label)}</span><span class="faint">${esc(d.status)} · ${fmtBytes(d.bytesDownloaded)}${d.totalBytes ? ' / ' + fmtBytes(d.totalBytes) : ''}</span></div>
        <div class="progress-track"><div class="progress-fill ${cls}" style="width:${pct}%"></div></div>
      </div>
    `;
  }).join('');
  return `
    <div class="page-head row between">
      <div><h1>Downloads</h1><p>Parallel, resumable, sha1-verified with mirror fallbacks.</p></div>
      <button class="btn" data-act="downloads:refresh">${I.refresh} Refresh</button>
    </div>
    <div class="card card-pad">
      ${state.downloads.length ? rows : `<div class="empty"><div class="emoji">${I.download}</div><p>No active downloads.</p></div>`}
    </div>
  `;
};

PAGES.mods = () => {
  const rows = state.mods.map((m) => `
    <div class="mod-row">
      <div class="mod-icon">${I.package}</div>
      <div class="mod-info">
        <div class="mod-name">${esc(m.name)} ${m.enabled ? tag('enabled', 'loader') : tag('disabled', 'warn')}</div>
        <div class="mod-desc">${esc(m.description || '')}</div>
        <div class="mod-stats">${esc(m.author || '')} · ${(m.downloads || 0).toLocaleString()} downloads</div>
      </div>
      <button class="btn btn-sm" data-act="mods:toggle" data-id="${esc(m.id)}">${m.enabled ? 'Disable' : 'Enable'}</button>
    </div>
  `).join('');
  return `
    <div class="page-head"><h1>Mod Manager</h1><p>Search and one-click install from Modrinth & CurseForge.</p></div>
    <div class="card card-pad mb-4">
      <div class="row gap-2 mb-3">
        <div class="grow row gap-2"><div class="grow"><input class="input" id="mod-q" placeholder="Search mods…"/></div>
          <select class="select" id="mod-loader" style="width:140px"><option value="fabric">Fabric</option><option value="forge">Forge</option><option value="neoforge">NeoForge</option><option value="quilt">Quilt</option></select>
          <select class="select" id="mod-platform" style="width:140px"><option value="modrinth">Modrinth</option><option value="curseforge">CurseForge</option></select>
        </div>
        <button class="btn btn-primary" data-act="mods:search">${I.search} Search</button>
      </div>
      <div id="mod-results"></div>
    </div>
    <div class="section-title">Installed (${state.mods.length})</div>
    ${state.mods.length ? rows : `<div class="empty"><div class="emoji">${I.package}</div><p>No mods installed. Search above to add one.</p></div>`}
  `;
};

PAGES.worlds = () => `
  <div class="page-head"><h1>Worlds</h1><p>Back up and snapshot your worlds.</p></div>
  <div class="empty"><div class="emoji">${I.folder}</div><p>Worlds manager — scans instance saves for backups & snapshots. <span class="faint">(Power User feature)</span></p></div>
`;

PAGES.servers = () => `
  <div class="page-head"><h1>Server List</h1><p>Manage servers and join on launch.</p></div>
  <div class="empty"><div class="emoji">${I.server}</div><p>Server list manager — add servers and join directly on launch. <span class="faint">(Power User feature)</span></p></div>
`;

PAGES.logs = () => {
  const lines = state.logs.map((l) => {
    const cls = l.level;
    return `<div class="log-line"><span class="log-ts">${fmtTime(l.timestamp)}</span> <span class="log-src">[${esc(l.source)}]</span> <span class="log-${cls}">${esc(l.message)}</span></div>`;
  }).join('');
  return `
    <div class="page-head row between">
      <div><h1>Log Console</h1><p>Live launcher & game log with search and crash-report analysis.</p></div>
      <div class="btn-row">
        <button class="btn" data-act="logs:refresh">${I.refresh} Refresh</button>
        <button class="btn btn-primary" data-act="logs:analyze">${I.chip} Analyze Crashes</button>
      </div>
    </div>
    <div class="field">
      <input class="input" id="log-search" placeholder="Filter logs…"/>
    </div>
    <div id="log-analyze"></div>
    <div class="log-console" id="log-console">${lines || '<div class="faint">No log entries yet.</div>'}</div>
  `;
};

PAGES.settings = () => `
  <div class="page-head"><h1>Settings</h1><p>Configure accounts, appearance and Power-User defaults.</p></div>
  <div class="grid grid-3">
    <div class="card card-pad">
      <div class="section-title">Microsoft Account</div>
      <div class="field">
        <label>Azure App Client ID</label>
        <input class="input" id="set-ms-client" value="${esc(state.settings.microsoftClientId || '')}" placeholder="your-azure-client-id"/>
        <p class="hint">Register an Azure app, enable "Public client flows", and paste the client ID here. Until set, Microsoft login is unavailable.</p>
      </div>
      <button class="btn btn-primary" data-act="settings:ms">Save Client ID</button>
      <p class="hint mt-2">Current status: ${state.settings.microsoftConfigured ? '✅ Configured' : '⚠️ Not configured'}</p>
    </div>
    <div class="card card-pad">
      <div class="section-title">Mods</div>
      <div class="field">
        <label>CurseForge API Key</label>
        <input class="input" id="set-cf-key" value="${esc(state.settings.curseforgeKey || '')}" placeholder="optional"/>
        <p class="hint">Required for full CurseForge mod search. Get one from CurseForge.</p>
      </div>
      <button class="btn btn-primary" data-act="settings:cf">Save Key</button>
    </div>
    <div class="card card-pad">
      <div class="section-title">Appearance</div>
      <div class="field">
        <label>Default memory for new instances (GB)</label>
        <input class="input" id="set-mem" type="number" min="1" max="64" value="${state.preferences.defaultMemory || 4}"/>
      </div>
      <div class="field">
        <label class="row gap-2"><input type="checkbox" id="set-exp" ${state.preferences.showExperimentalVersions ? 'checked' : ''}/> Show experimental versions</label>
      </div>
      <button class="btn btn-primary" data-act="settings:appearance">Save</button>
    </div>
  </div>
  <div class="divider"></div>
  <div class="card card-pad">
    <div class="section-title">About</div>
    <p class="muted text-sm">UV-Launcher <strong>${esc(state.info.version || '0.1.0')}</strong> — a free, open, cross-platform Minecraft launcher. Data is stored locally at <span class="mono">${esc(state.info.dataDir || '')}</span>.</p>
  </div>
`;

/* ---------------- instance detail modal ---------------- */

function instanceModal(inst) {
  const o = inst.overrides || {};
  return `
    <div class="modal-backdrop" data-act="close-modal">
      <div class="modal" data-stop>
        <div class="modal-head"><h2>${esc(inst.name)}</h2><button class="btn btn-icon btn-ghost" data-act="close-modal">${I.x}</button></div>
        <div class="modal-body">
          <div class="row gap-2 mb-3">${tag(inst.version)} ${inst.loader !== 'vanilla' ? tag(inst.loader, 'loader') : ''}</div>
          <div class="field"><label>Note</label><textarea class="textarea" id="m-note">${esc(inst.note || '')}</textarea></div>
          <div class="power-panel">
            <div class="section-title">Launch Overrides (Power User)</div>
            <div class="field"><label>Memory (GB)</label><input class="input" id="m-mem" type="number" min="1" max="64" value="${o.memory || 4}"/></div>
            <div class="field"><label>JVM args</label><input class="input" id="m-jvm" value="${esc(o.jvmArgs || '')}" placeholder="-XX:+UseG1GC"/></div>
            <div class="field"><label>Game args</label><input class="input" id="m-game" value="${esc(o.gameArgs || '')}" placeholder="--fullscreen"/></div>
            <div class="field"><label>Java path override</label><input class="input" id="m-java" value="${esc(o.javaPath || '')}" placeholder="auto-detect"/></div>
          </div>
          <div class="btn-row">
            <button class="btn btn-primary" data-act="instance:launch" data-id="${esc(inst.id)}">${I.play} Launch</button>
            <button class="btn" data-act="instance:rename" data-id="${esc(inst.id)}">${I.edit} Rename</button>
            <button class="btn" data-act="instance:folder" data-id="${esc(inst.id)}">${I.folder} Open Folder</button>
            <button class="btn" data-act="instance:repair" data-id="${esc(inst.id)}">${I.wrench} Repair</button>
          </div>
        </div>
      </div>
    </div>
  `;
}

/* ---------------- modals ---------------- */

function newInstanceModal() {
  const opts = state.versions.map((v) => `<option value="${esc(v.id)}">${esc(v.id)} (${esc(v.type)})</option>`).join('');
  const loaderOpts = state.loaders.map((l) => `<option value="${esc(l.id)}">${esc(l.name)}</option>`).join('');
  return `
    <div class="modal-backdrop" data-act="close-modal">
      <div class="modal" data-stop>
        <div class="modal-head"><h2>New Instance</h2><button class="btn btn-icon btn-ghost" data-act="close-modal">${I.x}</button></div>
        <div class="modal-body">
          <div class="field"><label>Name</label><input class="input" id="ni-name" placeholder="My Instance"/></div>
          <div class="field"><label>Minecraft version</label><select class="select" id="ni-version">${opts}</select></div>
          <div class="field"><label>Loader</label><select class="select" id="ni-loader">${loaderOpts}</select></div>
          <div class="modal-foot"><button class="btn" data-act="close-modal">Cancel</button><button class="btn btn-primary" data-act="instance:create-from-modal">Create</button></div>
        </div>
      </div>
    </div>
  `;
}

function offlineModal() {
  return `
    <div class="modal-backdrop" data-act="close-modal">
      <div class="modal" data-stop>
        <div class="modal-head"><h2>Offline Login</h2><button class="btn btn-icon btn-ghost" data-act="close-modal">${I.x}</button></div>
        <div class="modal-body">
          <div class="field"><label>Player name</label><input class="input" id="off-name" placeholder="PlayerName"/></div>
          <p class="hint">A deterministic offline UUID will be generated. Skins are fetched by name from Mojang when available.</p>
          <div class="modal-foot"><button class="btn" data-act="close-modal">Cancel</button><button class="btn btn-primary" data-act="account:offline-login">Login</button></div>
        </div>
      </div>
    </div>
  `;
}

function elybyModal() {
  return `
    <div class="modal-backdrop" data-act="close-modal">
      <div class="modal" data-stop>
        <div class="modal-head"><h2>Ely.by Login</h2><button class="btn btn-icon btn-ghost" data-act="close-modal">${I.x}</button></div>
        <div class="modal-body">
          <div class="field"><label>Email</label><input class="input" id="ely-email" placeholder="you@ely.by"/></div>
          <div class="field"><label>Password</label><input class="input" id="ely-pass" type="password" placeholder="••••••••"/></div>
          <div class="modal-foot"><button class="btn" data-act="close-modal">Cancel</button><button class="btn btn-primary" data-act="account:elyby-login">Login</button></div>
        </div>
      </div>
    </div>
  `;
}

function msModal(pending) {
  return `
    <div class="modal-backdrop" data-act="close-modal">
      <div class="modal" data-stop>
        <div class="modal-head"><h2>Microsoft Login</h2><button class="btn btn-icon btn-ghost" data-act="close-modal">${I.x}</button></div>
        <div class="modal-body">
          <p class="muted mb-3">Go to the link below and enter the code to authorize UV-Launcher.</p>
          <div class="card card-pad text-center mb-3">
            <div class="section-title">Visit</div>
            <a href="${esc(pending.verificationUrl)}" target="_blank" class="mono" style="color:var(--accent)">${esc(pending.verificationUrl)}</a>
            <div class="divider"></div>
            <div class="section-title">Enter code</div>
            <div class="mono" style="font-size:22px;letter-spacing:0.1em">${esc(pending.userCode)}</div>
          </div>
          <p class="hint">Waiting for authorization… the launcher will continue automatically.</p>
          <div class="modal-foot"><button class="btn" data-act="close-modal">Cancel</button><button class="btn btn-primary" data-act="account:ms-poll" data-pending='${esc(JSON.stringify(pending))}'>I've entered the code</button></div>
        </div>
      </div>
    </div>
  `;
}

/* ---------------- render ---------------- */

function renderShell() {
  document.body.classList.toggle('power-on', state.powerUser);
  const navHtml = NAV.map((n) => {
    if (n.section) return `<div class="nav-section-label">${esc(n.section)}</div>`;
    const active = state.route === n.id ? 'active' : '';
    const hidden = n.power && !state.powerUser ? 'style="display:none"' : '';
    return `<div class="nav-item ${active}" data-act="nav:${n.id}" ${hidden}>${n.icon}<span>${esc(n.label)}</span></div>`;
  }).join('');

  return `
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-logo">⚡</div>
        <div><div class="brand-name">UV-Launcher</div><div class="brand-sub">Next Gen MC Launcher</div></div>
      </div>
      <nav class="nav">${navHtml}</nav>
      <div class="sidebar-footer">v0.1.0 · Local-first</div>
    </aside>
    <div class="main">
      <div class="topbar">
        <div>
          <div class="topbar-title">${NAV.find((n) => n.id === state.route)?.label || ''}</div>
          <div class="topbar-sub">${state.powerUser ? 'Power User mode — advanced features visible' : 'Simple mode'}</div>
        </div>
        <div class="topbar-spacer"></div>
        <div class="power-toggle ${state.powerUser ? 'on' : ''}" data-act="toggle-power">
          <span class="bolt">⚡</span>
          <span class="label">I'm a Power User</span>
          <span class="switch"></span>
        </div>
      </div>
      <div class="content" id="page-content"></div>
    </div>
  `;
}

async function render() {
  const app = document.getElementById('app');
  app.innerHTML = renderShell();
  const content = document.getElementById('page-content');
  const page = PAGES[state.route] || PAGES.home;
  try {
    content.innerHTML = await page();
  } catch (e) {
    content.innerHTML = `<div class="empty"><div class="emoji">⚠️</div><p>${esc(e.message)}</p></div>`;
  }
  attachEvents(app);
}

/* ---------------- actions ---------------- */

async function act(act, dataset) {
  const d = dataset;
  if (act === 'nav:' + '') return;
  if (act.startsWith('nav:')) return navigate(act.slice(4));

  if (act === 'toggle-power') {
    state.powerUser = !state.powerUser;
    await API('/api/preferences/power-user', { method: 'POST', body: { powerUser: state.powerUser } });
    state.preferences.powerUser = state.powerUser;
    toast('Power User mode ' + (state.powerUser ? 'ON' : 'OFF'), state.powerUser ? 'success' : '');
    render();
    return;
  }

  if (act === 'new-instance') { mountModal(newInstanceModal()); return; }
  if (act === 'close-modal') { document.querySelector('.modal-backdrop')?.remove(); return; }

  if (act === 'instance:create-from-modal') {
    const name = document.getElementById('ni-name').value.trim() || 'New Instance';
    const version = document.getElementById('ni-version').value;
    const loader = document.getElementById('ni-loader').value;
    await API('/api/instances/create', { method: 'POST', body: { name, version, loader } });
    toast('Instance created', 'success');
    await loadInstances();
    document.querySelector('.modal-backdrop')?.remove();
    render();
    return;
  }
  if (act === 'instance:open') {
    const inst = state.instances.find((i) => i.id === d.id);
    if (inst) mountModal(instanceModal(inst));
    return;
  }
  if (act === 'instance:launch') {
    toast('Launching…', '');
    try { await API('/api/instances/launch', { method: 'POST', body: { id: d.id } }); toast('Game launch started', 'success'); }
    catch (e) { toast(e.message, 'error'); }
    return;
  }
  if (act === 'instance:duplicate') {
    await API('/api/instances/' + d.id + '/duplicate', { method: 'POST', body: {} });
    await loadInstances(); toast('Instance duplicated', 'success'); render(); return;
  }
  if (act === 'instance:delete') {
    if (!confirm('Delete this instance? This removes its files.')) return;
    await API('/api/instances/' + d.id + '/delete', { method: 'POST', body: {} });
    await loadInstances(); toast('Instance deleted', 'success'); render(); return;
  }
  if (act === 'instance:rename') {
    const name = prompt('New name:', state.instances.find((i) => i.id === d.id)?.name || '');
    if (name) { await API('/api/instances/' + d.id + '/rename', { method: 'POST', body: { name } }); await loadInstances(); toast('Renamed', 'success'); render(); }
    return;
  }
  if (act === 'instance:folder') { toast('Opening instance folder… (file manager)', ''); return; }
  if (act === 'instance:repair') {
    await API('/api/instances/repair', { method: 'POST', body: { id: d.id } });
    toast('Instance repaired', 'success'); return;
  }

  if (act === 'versions:install') {
    const version = document.getElementById('ver-select').value;
    const loader = document.getElementById('loader-select').value;
    const name = document.getElementById('inst-name').value.trim() || version + ' ' + loader;
    await API('/api/instances/create', { method: 'POST', body: { name, version, loader } });
    toast('Version install queued', 'success');
    await loadInstances();
    navigate('downloads');
    return;
  }
  if (act === 'exp-toggle') return;

  if (act === 'account:offline') { mountModal(offlineModal()); return; }
  if (act === 'account:elyby') { mountModal(elybyModal()); return; }
  if (act === 'account:microsoft') {
    try {
      const pending = await API('/api/accounts/ms/device', { method: 'POST', body: {} });
      mountModal(msModal(pending));
    } catch (e) { toast(e.message, 'error'); }
    return;
  }
  if (act === 'account:offline-login') {
    const name = document.getElementById('off-name').value.trim();
    if (!name) return toast('Enter a name', 'error');
    try { await API('/api/accounts/offline', { method: 'POST', body: { name } }); await loadAccounts(); toast('Offline login ok', 'success'); document.querySelector('.modal-backdrop')?.remove(); render(); }
    catch (e) { toast(e.message, 'error'); }
    return;
  }
  if (act === 'account:elyby-login') {
    const email = document.getElementById('ely-email').value.trim();
    const password = document.getElementById('ely-pass').value;
    try { await API('/api/accounts/elyby', { method: 'POST', body: { email, password } }); await loadAccounts(); toast('Ely.by login ok', 'success'); document.querySelector('.modal-backdrop')?.remove(); render(); }
    catch (e) { toast(e.message, 'error'); }
    return;
  }
  if (act === 'account:ms-poll') {
    const pending = JSON.parse(d.pending);
    try { await API('/api/accounts/ms/poll', { method: 'POST', body: pending }); await loadAccounts(); toast('Microsoft login ok', 'success'); document.querySelector('.modal-backdrop')?.remove(); render(); }
    catch (e) { toast(e.message, 'error'); }
    return;
  }
  if (act === 'account:note') {
    const note = prompt('Account note:', state.accounts.find((a) => a.id === d.id)?.note || '');
    if (note) { await API('/api/accounts/' + d.id + '/note', { method: 'POST', body: { note } }); await loadAccounts(); toast('Note saved', 'success'); render(); }
    return;
  }
  if (act === 'account:delete') {
    await API('/api/accounts/' + d.id + '/delete', { method: 'POST', body: {} });
    await loadAccounts(); toast('Account removed', 'success'); render(); return;
  }

  if (act === 'mods:search') {
    const q = document.getElementById('mod-q').value;
    const loader = document.getElementById('mod-loader').value;
    const platform = document.getElementById('mod-platform').value;
    const results = await API('/api/mods/search?query=' + encodeURIComponent(q) + '&loader=' + loader + '&platform=' + platform);
    const box = document.getElementById('mod-results');
    box.innerHTML = results.length ? results.map((m) => `
      <div class="mod-row">
        <div class="mod-icon">${I.package}</div>
        <div class="mod-info"><div class="mod-name">${esc(m.name)}</div><div class="mod-desc">${esc(m.description || '')}</div><div class="mod-stats">${esc(m.author || '')} · ${(m.downloads || 0).toLocaleString()} dl</div></div>
        <button class="btn btn-sm btn-primary" data-act="mods:install" data-id="${esc(m.versionId)}" data-name="${esc(m.name)}">Install</button>
      </div>`).join('') : `<div class="empty"><p>No results.</p></div>`;
    attachEvents(box);
    return;
  }
  if (act === 'mods:install') {
    try {
      await API('/api/mods/install', { method: 'POST', body: { instanceId: 'default', versionId: d.id } });
      toast('Installing ' + d.name + '…', 'success');
      setTimeout(() => { loadMods(); render(); }, 1500);
    } catch (e) { toast(e.message, 'error'); }
    return;
  }
  if (act === 'mods:toggle') {
    const mod = state.mods.find((m) => m.id === d.id);
    await API('/api/mods/' + d.id + '/enable', { method: 'POST', body: { instanceId: 'default', enabled: !mod.enabled } });
    await loadMods(); toast('Mod ' + (mod.enabled ? 'disabled' : 'enabled'), 'success'); render(); return;
  }

  if (act === 'downloads:refresh') { await loadDownloads(); render(); return; }
  if (act === 'logs:refresh') { await loadLogs(); render(); return; }
  if (act === 'logs:analyze') {
    const res = await API('/api/logs/analyze', { method: 'POST', body: {} });
    const box = document.getElementById('log-analyze');
    box.innerHTML = `<div class="card card-pad mb-3"><div class="section-title">Crash-report suggestions</div><ul>${res.suggestions.map((s) => `<li class="mb-2">${esc(s)}</li>`).join('')}</ul></div>`;
    return;
  }

  if (act === 'settings:ms') {
    const id = document.getElementById('set-ms-client').value.trim();
    await API('/api/settings', { method: 'POST', body: { microsoftClientId: id } });
    await loadSettings(); toast('Microsoft client ID saved', 'success'); render(); return;
  }
  if (act === 'settings:cf') {
    const key = document.getElementById('set-cf-key').value.trim();
    await API('/api/settings', { method: 'POST', body: { curseforgeKey: key } });
    await loadSettings(); toast('CurseForge key saved', 'success'); render(); return;
  }
  if (act === 'settings:appearance') {
    const mem = parseInt(document.getElementById('set-mem').value) || 4;
    const exp = document.getElementById('set-exp').checked;
    await API('/api/preferences', { method: 'POST', body: { defaultMemory: mem, showExperimentalVersions: exp } });
    await loadPreferences(); toast('Settings saved', 'success'); render(); return;
  }
}

function mountModal(html) {
  document.querySelector('.modal-backdrop')?.remove();
  document.body.insertAdjacentHTML('beforeend', html);
  attachEvents(document.body);
}

function attachEvents(root) {
  root.querySelectorAll('[data-act]').forEach((node) => {
    node.addEventListener('click', (e) => {
      if (node.dataset.stop && e.target !== node && !node.contains(e.target)) return;
      act(node.dataset.act, node.dataset);
    });
  });
  // experimental toggle on versions page
  const exp = document.getElementById('exp-toggle');
  if (exp) exp.addEventListener('change', async () => {
    await API('/api/preferences', { method: 'POST', body: { showExperimentalVersions: exp.checked } });
    await loadPreferences(); await loadVersions(); render();
  });
  // log search
  const ls = document.getElementById('log-search');
  if (ls) ls.addEventListener('input', async () => { await loadLogs(ls.value); document.getElementById('log-console').innerHTML = state.logs.map((l) => `<div class="log-line"><span class="log-ts">${fmtTime(l.timestamp)}</span> <span class="log-src">[${esc(l.source)}]</span> <span class="log-${l.level}">${esc(l.message)}</span></div>`).join('') || '<div class="faint">No log entries.</div>'; });
}

/* ---------------- data loaders ---------------- */

async function loadInfo() { state.info = await API('/api/info'); }
async function loadPreferences() { state.preferences = await API('/api/preferences'); state.powerUser = !!state.preferences.powerUser; }
async function loadSettings() { state.settings = await API('/api/settings'); }
async function loadInstances() { state.instances = await API('/api/instances'); }
async function loadAccounts() { state.accounts = await API('/api/accounts'); }
async function loadVersions() { try { state.versions = await API('/api/versions'); } catch { state.versions = []; } }
async function loadLoaders() { try { state.loaders = await API('/api/loaders'); } catch { state.loaders = []; } }
async function loadDownloads() { try { state.downloads = await API('/api/downloads'); } catch { state.downloads = []; } }
async function loadJava() { try { state.java = await API('/api/java'); } catch { state.java = []; } }
async function loadMods() {
  // Installed mods list is populated from search/install; no dedicated endpoint yet.
  state.mods = state.mods || [];
}
async function loadLogs(search) { state.logs = await API('/api/logs' + (search ? '?search=' + encodeURIComponent(search) : '')); }

async function boot() {
  try {
    await Promise.all([loadInfo(), loadPreferences(), loadSettings(), loadInstances(), loadAccounts(), loadVersions(), loadLoaders(), loadDownloads(), loadJava(), loadLogs()]);
  } catch (e) {
    // Graceful offline fallback — the UI still renders.
    state.preferences = { powerUser: false, defaultMemory: 4, showExperimentalVersions: false };
    state.versions = [{ id: '1.21.1', type: 'release' }, { id: '1.20.1', type: 'release' }];
    state.loaders = [{ id: 'vanilla', name: 'Vanilla', description: '' }, { id: 'fabric', name: 'Fabric', description: '' }];
    console.warn('UV-Launcher backend offline; running in demo mode.', e);
  }
  render();
  // Poll downloads + logs for live feel.
  setInterval(async () => { await loadDownloads(); if (state.route === 'downloads') render(); }, 4000);
  setInterval(async () => { await loadLogs(); if (state.route === 'logs') render(); }, 3000);
}

boot();
