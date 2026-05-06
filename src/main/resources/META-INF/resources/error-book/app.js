(function () {
  'use strict';

  let allCodes = [];
  let summary = { categories: [], modules: [] };

  const $ = (id) => document.getElementById(id);
  const COL_COUNT = 7;
  let _seq = 0;

  async function loadData() {
    try {
      const [codesResp, summaryResp] = await Promise.all([
        fetch('api/codes'),
        fetch('api/summary')
      ]);
      allCodes = await codesResp.json();
      summary = await summaryResp.json();

      $('totalCount').textContent = allCodes.length;
      populateFilters();
      renderStats();
      render();
    } catch (e) {
      $('rows').innerHTML = '<tr class="empty"><td colspan="' + COL_COUNT + '">데이터를 불러올 수 없습니다: ' + escapeHtml(String(e)) + '</td></tr>';
    }
  }

  function populateFilters() {
    fillSelect('categoryFilter', summary.categories || []);
    fillSelect('moduleFilter', summary.modules || []);
  }

  function fillSelect(id, options) {
    const sel = $(id);
    const first = sel.firstElementChild;
    sel.innerHTML = '';
    sel.appendChild(first);
    options.forEach(o => {
      const opt = document.createElement('option');
      opt.value = o; opt.textContent = o;
      sel.appendChild(opt);
    });
  }

  function renderStats() {
    const stats = $('stats');
    const byStatus = {};
    allCodes.forEach(c => {
      const s = c.statusCode || 0;
      const bucket = s >= 500 ? '5xx' : s >= 400 ? '4xx' : s >= 200 ? '2xx' : '기타';
      byStatus[bucket] = (byStatus[bucket] || 0) + 1;
    });
    const sources = new Set(allCodes.map(c => c.sourceClassShort).filter(Boolean));
    stats.innerHTML =
      '<div class="stat-item"><strong>' + sources.size + '</strong>개 enum</div>' +
      '<div class="stat-item"><strong>' + (summary.modules || []).length + '</strong>개 모듈</div>' +
      '<div class="stat-item"><strong>' + (summary.categories || []).length + '</strong>개 카테고리</div>' +
      Object.entries(byStatus).map(([k, v]) =>
        '<div class="stat-item"><strong>' + v + '</strong>건 ' + k + '</div>'
      ).join('');
  }

  function render() {
    const q = $('search').value.trim().toLowerCase();
    const cat = $('categoryFilter').value;
    const mod = $('moduleFilter').value;
    const statusBucket = $('statusFilter').value;
    const view = $('viewMode').value;

    const filtered = allCodes.filter(c => {
      if (cat && c.category !== cat) return false;
      if (mod && c.module !== mod) return false;
      if (statusBucket && (!c.statusCode || String(c.statusCode).charAt(0) !== statusBucket)) return false;
      if (q) {
        const hay = [
          c.code, c.message, c.sourceClassShort, c.sourceMember, c.module, c.category
        ].filter(Boolean).join(' ').toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });

    const rows = $('rows');
    _seq = 0;
    if (filtered.length === 0) {
      rows.innerHTML = '<tr class="empty"><td colspan="' + COL_COUNT + '">조건에 맞는 에러코드가 없습니다.</td></tr>';
    } else if (view === 'group') {
      rows.innerHTML = renderGrouped(filtered, q);
    } else {
      rows.innerHTML = filtered.map(c => renderRow(c, q)).join('');
    }
    $('visibleCount').textContent = filtered.length;
  }

  function renderGrouped(items, q) {
    const groups = new Map();
    items.forEach(c => {
      const key = c.module || '기타';
      if (!groups.has(key)) groups.set(key, []);
      groups.get(key).push(c);
    });
    const sortedKeys = [...groups.keys()].sort((a, b) => groups.get(b).length - groups.get(a).length);
    let groupIdx = 0;
    return sortedKeys.map(key => {
      groupIdx++;
      const list = groups.get(key);
      const sources = new Set(list.map(c => c.sourceClassShort).filter(Boolean));
      const sourceLabel = [...sources].join(', ');
      const header =
        '<tr class="group-header"><td colspan="' + COL_COUNT + '">' +
          '<span class="group-num">' + groupIdx + '.</span>' +
          '<span class="group-name">' + escapeHtml(key) + '</span>' +
          '<span class="group-meta">' + list.length + '건' +
            (sourceLabel ? ' · ' + escapeHtml(sourceLabel) : '') +
          '</span>' +
        '</td></tr>';
      return header + list.map(c => renderRow(c, q)).join('');
    }).join('');
  }

  function renderRow(c, q) {
    _seq++;
    const sevClass = sevToClass(c.severity);
    const codeAttr = c.code ? ' data-code="' + escapeHtml(c.code) + '" title="클릭하여 복사"' : '';
    return '<tr' + (sevClass ? ' class="' + sevClass + '"' : '') + '>' +
      '<td class="no-cell">' + _seq + '</td>' +
      '<td><span class="code"' + codeAttr + '>' + highlight(escapeHtml(c.code || ''), q) + '</span></td>' +
      '<td>' + httpPill(c.statusCode, c.httpStatusName) + '</td>' +
      '<td>' + (c.category ? '<span class="chip">' + escapeHtml(c.category) + '</span>' : '') + '</td>' +
      '<td>' + (c.module ? '<span class="mod-pill">' + escapeHtml(c.module) + '</span>' : '') + '</td>' +
      '<td>' + highlight(escapeHtml(c.message || ''), q) + '</td>' +
      '<td><span class="src">' + escapeHtml(c.sourceClassShort || '') + '<br>· ' + escapeHtml(c.sourceMember || '') + '</span></td>' +
      '</tr>';
  }

  function sevToClass(sev) {
    if (!sev) return '';
    const s = String(sev).toUpperCase();
    if (s === 'ERROR' || s === 'CRITICAL' || s === 'FATAL') return 'sev-error';
    if (s === 'WARN' || s === 'WARNING') return 'sev-warn';
    if (s === 'INFO' || s === 'DEBUG' || s === 'TRACE') return 'sev-info';
    return '';
  }

  function httpPill(status, name) {
    if (!status) return '';
    const cls = status >= 500 ? 's5xx' : status >= 400 ? 's4xx' : 's2xx';
    return '<span class="status-pill ' + cls + '">' + status + (name ? ' ' + escapeHtml(name) : '') + '</span>';
  }

  function highlight(text, q) {
    if (!q) return text;
    const idx = text.toLowerCase().indexOf(q);
    if (idx < 0) return text;
    return text.substring(0, idx) + '<mark>' + text.substring(idx, idx + q.length) + '</mark>' + text.substring(idx + q.length);
  }

  function escapeHtml(s) {
    return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
  }

  function buildDownloadUrl(base, dedupe) {
    const params = [];
    const m = $('moduleFilter').value;
    if (m) params.push('module=' + encodeURIComponent(m));
    if (dedupe) params.push('dedupe=true');
    return params.length ? base + '?' + params.join('&') : base;
  }

  function countDuplicates() {
    const m = $('moduleFilter').value;
    const scope = m ? allCodes.filter(c => c.module === m) : allCodes;
    const seen = new Set();
    let dup = 0;
    for (const c of scope) {
      const key = (c.code || '') + '' + (c.message || '');
      if (seen.has(key)) dup++;
      else seen.add(key);
    }
    return dup;
  }

  let _pendingDownload = null;

  function openDedupeModal(base, format) {
    const dup = countDuplicates();
    if (dup === 0) {
      triggerDownload(buildDownloadUrl(base, false));
      return;
    }
    _pendingDownload = { base: base, format: format };
    $('dedupeCount').textContent = dup;
    $('dedupeFormatHint').textContent = format + ' 형식으로 어떻게 내보낼까요?';
    document.querySelector('input[name="dedupeChoice"][value="true"]').checked = true;
    $('dedupeModal').classList.add('show');
    $('dedupeModal').setAttribute('aria-hidden', 'false');
  }

  function closeDedupeModal() {
    $('dedupeModal').classList.remove('show');
    $('dedupeModal').setAttribute('aria-hidden', 'true');
    _pendingDownload = null;
  }

  function triggerDownload(url) {
    const a = document.createElement('a');
    a.href = url;
    a.setAttribute('download', '');
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
  }

  function confirmDedupe() {
    if (!_pendingDownload) return;
    const choice = document.querySelector('input[name="dedupeChoice"]:checked');
    const dedupe = choice ? choice.value === 'true' : true;
    triggerDownload(buildDownloadUrl(_pendingDownload.base, dedupe));
    closeDedupeModal();
  }

  function bind() {
    ['search', 'categoryFilter', 'moduleFilter', 'statusFilter', 'viewMode'].forEach(id => {
      const el = $(id);
      el.addEventListener('input', render);
      el.addEventListener('change', render);
    });
    $('resetBtn').addEventListener('click', resetFilters);

    document.querySelectorAll('button[data-export]').forEach(btn => {
      btn.addEventListener('click', () => {
        openDedupeModal(btn.getAttribute('data-export'), btn.getAttribute('data-format') || '');
      });
    });
    $('dedupeConfirm').addEventListener('click', confirmDedupe);
    $('dedupeCancel').addEventListener('click', closeDedupeModal);
    $('dedupeClose').addEventListener('click', closeDedupeModal);
    $('dedupeModal').addEventListener('click', (e) => {
      if (e.target === $('dedupeModal')) closeDedupeModal();
    });

    $('rows').addEventListener('click', (e) => {
      const codeEl = e.target.closest('.code[data-code]');
      if (!codeEl) return;
      const code = codeEl.getAttribute('data-code');
      copyToClipboard(code).then(() => {
        codeEl.classList.add('copied');
        setTimeout(() => codeEl.classList.remove('copied'), 600);
        showToast(code);
      }).catch(() => showToast(code, true));
    });

    document.addEventListener('keydown', (e) => {
      const tag = (e.target && e.target.tagName) || '';
      const isTyping = tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT';
      if (e.key === '/' && !isTyping && !e.ctrlKey && !e.metaKey && !e.altKey) {
        e.preventDefault();
        $('search').focus();
        $('search').select();
      } else if (e.key === 'Escape') {
        if ($('dedupeModal').classList.contains('show')) {
          e.preventDefault();
          closeDedupeModal();
          return;
        }
        e.preventDefault();
        resetFilters();
        if (document.activeElement && typeof document.activeElement.blur === 'function') {
          document.activeElement.blur();
        }
      }
    });
  }

  function resetFilters() {
    $('search').value = '';
    $('categoryFilter').value = '';
    $('moduleFilter').value = '';
    $('statusFilter').value = '';
    $('viewMode').value = 'group';
    render();
  }

  function copyToClipboard(text) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      return navigator.clipboard.writeText(text);
    }
    return new Promise((resolve, reject) => {
      try {
        const ta = document.createElement('textarea');
        ta.value = text;
        ta.style.position = 'fixed'; ta.style.opacity = '0';
        document.body.appendChild(ta);
        ta.select();
        const ok = document.execCommand('copy');
        document.body.removeChild(ta);
        ok ? resolve() : reject(new Error('execCommand failed'));
      } catch (e) { reject(e); }
    });
  }

  let _toastTimer = null;
  function showToast(code, failed) {
    const el = $('toast');
    el.innerHTML = failed
      ? '복사 실패 — <span class="toast-code">' + escapeHtml(code) + '</span>'
      : '<span class="toast-code">' + escapeHtml(code) + '</span> 복사됨';
    el.classList.add('show');
    clearTimeout(_toastTimer);
    _toastTimer = setTimeout(() => el.classList.remove('show'), 1600);
  }

  document.addEventListener('DOMContentLoaded', () => {
    bind();
    loadData();
  });
})();
