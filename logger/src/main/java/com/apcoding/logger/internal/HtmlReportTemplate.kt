/*
 * Created by AmOL-PiNGALE on 04/12/26, 8:28 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

@Suppress("MaxLineLength")
internal object HtmlReportTemplate {

    const val ENTRIES_START_MARKER = "<!-- APCODING_LOG_ENTRIES_START -->"

    const val COLUMNS_HEADER_HTML = """
    <div class="cols-head" aria-hidden="true">
      <span>Level</span>
      <span>Time</span>
      <span>Tag</span>
      <span>Thread</span>
      <span>Message</span>
    </div>"""

    const val FOOTER_HTML = "\n<!-- APCODING_LOG_ENTRIES_END -->\n" +
        "    </div>\n" +
        "    <footer class=\"footer\">\n" +
        "      <span class=\"dot\" aria-hidden=\"true\"></span>\n" +
        "      <span id=\"log-count\">Total: 0 logs</span>\n" +
        "    </footer>\n" +
        "  </main>\n" +
        "  <script>\n" +
        "    (function() {\n" +
        "      var root = document.documentElement;\n" +
        "      var activeLevel = 'ALL';\n" +
        "      var searchInput = document.getElementById('search-input');\n" +
        "      var logList = document.getElementById('log-list');\n" +
        "      var countEl = document.getElementById('log-count');\n" +
        "      var emptyEl = document.getElementById('empty-state');\n" +
        "      var pills = document.querySelectorAll('.pill[data-l]');\n" +
        "      var themeBtn = document.getElementById('theme-toggle');\n" +
        "      var sunIcon = document.getElementById('icon-sun');\n" +
        "      var moonIcon = document.getElementById('icon-moon');\n" +
        "      var chevronSvg = '<svg width=\"16\" height=\"16\" viewBox=\"0 0 24 24\" fill=\"none\" " +
        "stroke=\"currentColor\" stroke-width=\"2.2\" stroke-linecap=\"round\" stroke-linejoin=\"round\">" +
        "<polyline points=\"6 9 12 15 18 9\"/></svg>';\n" +
        "      function setTheme(theme) {\n" +
        "        root.setAttribute('data-theme', theme);\n" +
        "        var isDark = theme === 'dark';\n" +
        "        if (sunIcon) sunIcon.style.display = isDark ? 'block' : 'none';\n" +
        "        if (moonIcon) moonIcon.style.display = isDark ? 'none' : 'block';\n" +
        "        if (themeBtn) {\n" +
        "          var label = isDark ? 'Switch to light mode' : 'Switch to dark mode';\n" +
        "          themeBtn.title = label;\n" +
        "          themeBtn.setAttribute('aria-label', label);\n" +
        "        }\n" +
        "        try { localStorage.setItem('apcoding_log_theme', theme); } catch (e) {}\n" +
        "      }\n" +
        "      var saved = null;\n" +
        "      try { saved = localStorage.getItem('apcoding_log_theme'); } catch (e) {}\n" +
        "      setTheme(saved === 'dark' ? 'dark' : 'light');\n" +
        "      if (themeBtn) {\n" +
        "        themeBtn.addEventListener('click', function() {\n" +
        "          setTheme(root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark');\n" +
        "        });\n" +
        "      }\n" +
        "      function overflows(el) {\n" +
        "        return el ? (el.scrollHeight > el.clientHeight + 2) : false;\n" +
        "      }\n" +
        "      function updateChevronAria(row) {\n" +
        "        var btn = row.querySelector('.chevron');\n" +
        "        if (!btn) return;\n" +
        "        var open = row.classList.contains('expanded');\n" +
        "        btn.setAttribute('aria-expanded', open ? 'true' : 'false');\n" +
        "        btn.setAttribute('aria-label', open ? 'Collapse log' : 'Expand log');\n" +
        "      }\n" +
        "      function syncRow(row) {\n" +
        "        if (row.style.display === 'none') return;\n" +
        "        var wasExpanded = row.classList.contains('expanded');\n" +
        "        if (wasExpanded) row.classList.remove('expanded');\n" +
        "        var needsExpand = overflows(row.querySelector('.txt')) || overflows(row.querySelector('.trace'));\n" +
        "        if (wasExpanded) row.classList.add('expanded');\n" +
        "        var btn = row.querySelector('.chevron');\n" +
        "        if (needsExpand) {\n" +
        "          row.classList.add('expandable');\n" +
        "          if (!btn) {\n" +
        "            btn = document.createElement('button');\n" +
        "            btn.type = 'button';\n" +
        "            btn.className = 'chevron';\n" +
        "            btn.innerHTML = chevronSvg;\n" +
        "            row.appendChild(btn);\n" +
        "          }\n" +
        "          btn.style.display = '';\n" +
        "        } else {\n" +
        "          row.classList.remove('expandable', 'expanded');\n" +
        "          if (btn) btn.style.display = 'none';\n" +
        "        }\n" +
        "        updateChevronAria(row);\n" +
        "      }\n" +
        "      function toggleRow(row) {\n" +
        "        if (!row || !row.classList.contains('expandable')) return;\n" +
        "        row.classList.toggle('expanded');\n" +
        "        updateChevronAria(row);\n" +
        "      }\n" +
        "      logList.addEventListener('click', function(e) {\n" +
        "        var btn = e.target.closest ? e.target.closest('.chevron') : null;\n" +
        "        if (btn) {\n" +
        "          e.stopPropagation();\n" +
        "          toggleRow(btn.closest('.row'));\n" +
        "          return;\n" +
        "        }\n" +
        "        var sel = window.getSelection ? window.getSelection().toString() : '';\n" +
        "        if (sel) return;\n" +
        "        var row = e.target.closest ? e.target.closest('.row.expandable') : null;\n" +
        "        if (row) toggleRow(row);\n" +
        "      });\n" +
        "      function applyFilters() {\n" +
        "        var q = (searchInput.value || '').trim().toLowerCase();\n" +
        "        var rows = logList.querySelectorAll('.row');\n" +
        "        var total = rows.length;\n" +
        "        var visible = 0;\n" +
        "        for (var i = 0; i < rows.length; i++) {\n" +
        "          var row = rows[i];\n" +
        "          var lvl = row.getAttribute('data-l') || '';\n" +
        "          var show = (activeLevel === 'ALL' || lvl === activeLevel) &&\n" +
        "            (!q || (row.textContent || '').toLowerCase().indexOf(q) !== -1);\n" +
        "          row.style.display = show ? '' : 'none';\n" +
        "          if (show) {\n" +
        "            visible++;\n" +
        "            syncRow(row);\n" +
        "          }\n" +
        "        }\n" +
        "        emptyEl.style.display = visible === 0 ? 'block' : 'none';\n" +
        "        countEl.textContent = (visible === total)\n" +
        "          ? ('Total: ' + total + (total === 1 ? ' log' : ' logs'))\n" +
        "          : ('Showing ' + visible + ' of ' + total + ' logs');\n" +
        "      }\n" +
        "      for (var j = 0; j < pills.length; j++) {\n" +
        "        pills[j].addEventListener('click', function() {\n" +
        "          activeLevel = this.getAttribute('data-l') || 'ALL';\n" +
        "          for (var k = 0; k < pills.length; k++) {\n" +
        "            pills[k].classList.toggle('active', pills[k] === this);\n" +
        "          }\n" +
        "          applyFilters();\n" +
        "        });\n" +
        "      }\n" +
        "      searchInput.addEventListener('input', applyFilters);\n" +
        "      window.addEventListener('resize', function() {\n" +
        "        var rows = logList.querySelectorAll('.row');\n" +
        "        for (var i = 0; i < rows.length; i++) syncRow(rows[i]);\n" +
        "      });\n" +
        "      applyFilters();\n" +
        "    })();\n" +
        "  </script>\n" +
        "</body>\n" +
        "</html>\n"

    const val TOOLBAR_HTML = """
    <section class="toolbar">
      <div class="pills" role="tablist" aria-label="Log level filter">
        <button type="button" class="pill active" data-l="ALL">All</button>
        <button type="button" class="pill" data-l="V">V</button>
        <button type="button" class="pill" data-l="D">D</button>
        <button type="button" class="pill" data-l="I">I</button>
        <button type="button" class="pill" data-l="W">W</button>
        <button type="button" class="pill" data-l="E">E</button>
        <button type="button" class="pill" data-l="WTF">WTF</button>
      </div>
      <div class="search-wrap">
        <svg class="search-icon" width="15" height="15" viewBox="0 0 24 24" fill="none"
          stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input type="search" id="search-input" class="search-input" placeholder="Search logs..." aria-label="Search logs">
      </div>
    </section>"""

    val STYLESHEET = """
    :root {
      --bg-page: #f1f5f9;
      --bg-card: #ffffff;
      --bg-subtle: #f8fafc;
      --bg-code: #eef2f7;
      --bg-err: #fef2f2;
      --border: #e2e8f0;
      --border-err: #fecaca;
      --text: #0f172a;
      --text-2: #475569;
      --muted: #64748b;
      --shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
      --accent: #3b6ef6;
      --v-bg: #eef2f6; --v-fg: #475569;
      --d-bg: #dbeafe; --d-fg: #1d4ed8;
      --i-bg: #dcfce7; --i-fg: #15803d;
      --w-bg: #fef3c7; --w-fg: #c2410c;
      --e-bg: #fee2e2; --e-fg: #b91c1c;
      --wtf-bg: #ede9fe; --wtf-fg: #7e22ce;
    }
    html[data-theme="dark"] {
      --bg-page: #0f172a;
      --bg-card: #181825;
      --bg-subtle: #1e1e2e;
      --bg-code: #23263a;
      --bg-err: rgba(239, 68, 68, 0.12);
      --border: #313244;
      --border-err: rgba(248, 113, 113, 0.35);
      --text: #cdd6f4;
      --text-2: #a6adc8;
      --muted: #9399b2;
      --shadow: 0 10px 28px rgba(0, 0, 0, 0.35);
      --accent: #5b8cff;
      --v-bg: rgba(148, 163, 184, 0.16); --v-fg: #cbd5e1;
      --d-bg: rgba(59, 130, 246, 0.2); --d-fg: #93c5fd;
      --i-bg: rgba(34, 197, 94, 0.18); --i-fg: #86efac;
      --w-bg: rgba(245, 158, 11, 0.2); --w-fg: #fcd34d;
      --e-bg: rgba(239, 68, 68, 0.2); --e-fg: #fca5a5;
      --wtf-bg: rgba(168, 85, 247, 0.22); --wtf-fg: #d8b4fe;
    }
    [data-l="V"] { --lv-bg: var(--v-bg); --lv-fg: var(--v-fg); }
    [data-l="D"] { --lv-bg: var(--d-bg); --lv-fg: var(--d-fg); }
    [data-l="I"] { --lv-bg: var(--i-bg); --lv-fg: var(--i-fg); }
    [data-l="W"] { --lv-bg: var(--w-bg); --lv-fg: var(--w-fg); }
    [data-l="E"] { --lv-bg: var(--e-bg); --lv-fg: var(--e-fg); }
    [data-l="WTF"] { --lv-bg: var(--wtf-bg); --lv-fg: var(--wtf-fg); }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      padding: 12px;
      background: var(--bg-page);
      color: var(--text);
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Inter, sans-serif;
      -webkit-font-smoothing: antialiased;
    }
    .card {
      max-width: 960px;
      margin: 0 auto;
      background: var(--bg-card);
      border: 1px solid var(--border);
      border-radius: 16px;
      box-shadow: var(--shadow);
    }
    .header, .toolbar, .footer {
      display: flex;
      align-items: center;
      padding: 14px 20px;
    }
    .header {
      justify-content: space-between;
      border-bottom: 1px solid var(--border);
      border-radius: 16px 16px 0 0;
    }
    .brand { display: flex; align-items: center; min-width: 0; margin-right: 12px; flex: 1; }
    .brand-icon {
      width: 40px; height: 40px;
      margin-right: 12px;
      border-radius: 10px;
      background: linear-gradient(135deg, #4f46e5, #6366f1);
      color: #fff;
      font: 700 15px/1 ui-monospace, SFMono-Regular, Menlo, monospace;
      display: flex; align-items: center; justify-content: center;
      flex-shrink: 0;
    }
    .brand-text { min-width: 0; }
    .brand-title { margin: 0; font-size: 18px; font-weight: 700; line-height: 1.25; }
    .brand-sub {
      margin: 2px 0 0; font-size: 12px; color: var(--muted);
      overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
    }
    .theme-btn {
      width: 38px; height: 38px; padding: 0;
      border-radius: 10px;
      border: 1px solid var(--border);
      background: var(--bg-subtle);
      color: var(--text);
      cursor: pointer;
      display: flex; align-items: center; justify-content: center;
      flex-shrink: 0;
    }
    .toolbar { justify-content: space-between; border-bottom: 1px solid var(--border); flex-wrap: wrap; }
    .pills { display: flex; align-items: center; flex-wrap: wrap; margin: -4px 8px -4px -4px; }
    .pill {
      margin: 4px;
      border: 1px solid transparent;
      border-radius: 999px;
      padding: 5px 12px;
      font-size: 12px; font-weight: 700;
      cursor: pointer;
      background: var(--lv-bg, var(--bg-subtle));
      color: var(--lv-fg, var(--text-2));
    }
    .pill[data-l="ALL"] { border-color: var(--border); }
    .pill.active { box-shadow: 0 0 0 2px var(--accent); }
    .pill[data-l="ALL"].active { background: var(--accent); color: #fff; border-color: var(--accent); box-shadow: none; }
    .search-wrap { position: relative; flex: 1 1 200px; max-width: 280px; min-width: 170px; }
    .search-icon {
      position: absolute; left: 10px; top: 50%; transform: translateY(-50%);
      color: var(--muted); pointer-events: none;
    }
    .search-input {
      width: 100%;
      padding: 7px 10px 7px 32px;
      border-radius: 10px;
      border: 1px solid var(--border);
      background: var(--bg-card);
      color: var(--text);
      font-size: 13px;
      outline: none;
    }
    .search-input:focus { border-color: var(--accent); }
    .log-list { max-height: 68vh; overflow-y: auto; }
    .cols-head, .row {
      display: grid;
      grid-template-columns: 48px 100px minmax(96px, 140px) minmax(76px, 120px) 1fr 22px;
      column-gap: 10px;
      padding: 12px 20px;
      border-bottom: 1px solid var(--border);
    }
    .cols-head {
      position: sticky;
      top: 0;
      z-index: 2;
      padding-top: 9px;
      padding-bottom: 9px;
      background: var(--bg-subtle);
      color: var(--muted);
      font-size: 11px;
      font-weight: 700;
      letter-spacing: 0.04em;
      text-transform: uppercase;
      align-items: center;
    }
    .empty-state { display: none; text-align: center; padding: 32px 12px; color: var(--muted); font-size: 13px; }
    .row { align-items: start; font-size: 13px; }
    .row:last-child { border-bottom: none; }
    .row.expandable { cursor: pointer; }
    .badge {
      justify-self: start;
      display: inline-flex; align-items: center; justify-content: center;
      min-width: 34px; padding: 3px 9px;
      border-radius: 999px;
      font-size: 11px; font-weight: 700;
      background: var(--lv-bg); color: var(--lv-fg);
    }
    .ts, .tag, .thread {
      border-right: 1px solid var(--border);
      padding-right: 10px;
      min-width: 0;
    }
    .ts {
      font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
      font-size: 12px; color: var(--muted);
      padding-top: 2px;
      white-space: nowrap;
    }
    .tag { font-weight: 600; color: var(--lv-fg); word-break: break-word; }
    .thread {
      font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
      font-size: 11.5px; color: var(--muted);
      padding-top: 2px;
      word-break: break-word;
    }
    .msg { min-width: 0; }
    .txt { font-size: 13.5px; line-height: 1.45; white-space: pre-wrap; word-break: break-word; }
    .row:not(.expanded) .txt {
      display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden;
    }
    .trace {
      margin: 6px 0 0;
      padding: 8px 10px;
      border-radius: 8px;
      background: var(--bg-code);
      border: 1px solid var(--border);
      font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
      font-size: 11.5px; line-height: 1.45;
      white-space: pre-wrap; word-break: break-word; overflow-x: auto;
    }
    .row:not(.expanded) .trace { max-height: 50px; overflow: hidden; }
    [data-l="E"] .trace, [data-l="WTF"] .trace { background: var(--bg-err); border-color: var(--border-err); }
    .chevron {
      border: none; background: transparent; color: var(--muted);
      padding: 2px; border-radius: 6px; cursor: pointer;
      display: flex; align-items: center; justify-content: center;
      transition: transform 0.15s ease, color 0.15s ease;
    }
    .row.expanded .chevron { transform: rotate(180deg); color: var(--accent); }
    .footer {
      background: var(--bg-subtle);
      border-top: 1px solid var(--border);
      border-radius: 0 0 16px 16px;
      font-size: 13px; font-weight: 500; color: var(--text-2);
    }
    .dot {
      width: 9px; height: 9px; margin-right: 8px;
      border-radius: 50%; background: #22c55e; display: inline-block; flex-shrink: 0;
    }
    @media (max-width: 640px) {
      body { padding: 6px; }
      .header, .toolbar, .footer { padding-left: 12px; padding-right: 12px; }
      .pills { margin-right: -4px; }
      .search-wrap { max-width: 100%; flex-basis: 100%; margin-top: 12px; }
      .log-list { max-height: none; }
      .cols-head {
        display: flex;
        flex-wrap: wrap;
        padding: 8px 12px;
        font-size: 10.5px;
      }
      .cols-head span { margin-right: 12px; }
      .row { display: flex; flex-wrap: wrap; align-items: center; padding: 12px; }
      .badge { order: 1; margin: 0 8px 6px 0; }
      .ts { order: 2; margin: 0 8px 6px 0; padding: 0 8px 0 0; }
      .tag { order: 3; margin: 0 6px 6px 0; border-right: none; padding-right: 0; }
      .thread {
        order: 4; margin: 0 8px 6px 0;
        padding: 1px 6px; border-radius: 5px;
        background: var(--bg-subtle); border: 1px solid var(--border);
        font-size: 10.5px;
      }
      .chevron { order: 5; margin-left: auto; margin-bottom: 6px; }
      .msg { order: 6; flex-basis: 100%; width: 100%; margin-top: 2px; }
    }
    """.trimIndent()

    fun buildReportHeader(safeTitle: String, safeSubtitle: String): String = """
    <header class="header">
      <div class="brand">
        <div class="brand-icon" aria-hidden="true">&lt;/&gt;</div>
        <div class="brand-text">
          <h1 class="brand-title">$safeTitle</h1>
          <p class="brand-sub">$safeSubtitle</p>
        </div>
      </div>
      <button type="button" class="theme-btn" id="theme-toggle" aria-label="Switch to dark mode" title="Switch to dark mode">
        <svg id="icon-moon" width="18" height="18" viewBox="0 0 24 24" fill="none"
          stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
        </svg>
        <svg id="icon-sun" width="18" height="18" viewBox="0 0 24 24" fill="none" style="display:none"
          stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="5"/>
          <line x1="12" y1="1" x2="12" y2="3"/>
          <line x1="12" y1="21" x2="12" y2="23"/>
          <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/>
          <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/>
          <line x1="1" y1="12" x2="3" y2="12"/>
          <line x1="21" y1="12" x2="23" y2="12"/>
          <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/>
          <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
        </svg>
      </button>
    </header>
    """.trimIndent()
}
