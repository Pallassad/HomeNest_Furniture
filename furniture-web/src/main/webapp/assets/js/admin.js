/* =====================================================================
   admin.js — script KHU QUẢN TRỊ (không cần thư viện ngoài)
   1. Thông báo nhỏ (toast) + nút mẫu "đang phát triển"
   2. Menu bật lên (data-pop="id")
   3. Hộp xác nhận cho nút submit có data-confirm="Tiêu đề|Mô tả"
   4. Thu gọn menu trái / mở menu trên điện thoại
   5. Tìm nhanh Ctrl+K (đọc mục từ menu trái)
   6. Chọn nhiều dòng trong bảng
   7. Biểu đồ doanh thu (#revChart + JSON #revData)
   8. Tiện ích nhỏ: hiện mật khẩu, đóng thông báo, nút nhóm, chặn gửi 2 lần
   9. (@huy 20/12) Form người dùng: khối Chức năng được phép dùng (#permSet)
   ===================================================================== */
(function () {
    'use strict';
    var $ = function (s, root) { return (root || document).querySelector(s); };
    var $$ = function (s, root) { return Array.prototype.slice.call((root || document).querySelectorAll(s)); };
    var app = $('#app');

    /* Chữ hiển thị lấy từ <div id="i18n" data-...> do JSP in ra theo ngôn ngữ đang chọn (VI/EN) */
    var L = (document.getElementById('i18n') || { dataset: {} }).dataset;
    function t(key, arg) { var s = L[key] || key; return arg == null ? s : s.replace('{0}', arg); }

    /* ---------- 1. Toast ---------- */
    var toastTimer;
    function toast(msg) {
        var t = $('#toast'); if (!t) return;
        $('#toastMsg').textContent = msg;
        t.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () { t.classList.remove('show'); }, 2400);
    }

    /* ---------- 2. Popover ---------- */
    function closePops() { $$('.pop.open').forEach(function (p) { p.classList.remove('open'); }); }
    function openPop(pop, anchor) {
        var wasOpen = pop.classList.contains('open');
        closePops();
        if (wasOpen) return;
        pop.classList.add('open');
        var r = anchor.getBoundingClientRect(), w = pop.offsetWidth, h = pop.offsetHeight;
        var left = r.right - w; if (left < 8) left = r.left;
        left = Math.min(left, window.innerWidth - w - 8);
        var top = r.bottom + 6; if (top + h > window.innerHeight - 8) top = r.top - h - 6;
        pop.style.left = Math.max(8, left) + 'px';
        pop.style.top = Math.max(8, top) + 'px';
        var first = pop.querySelector('a,button'); if (first) first.focus({ preventScroll: true });
    }
    window.addEventListener('scroll', closePops, true);
    window.addEventListener('resize', closePops);

    /* ---------- 3. Xác nhận ---------- */
    var pendingBtn = null;
    function closeLayers() {
        closePops();
        $$('.modal.open, .scrim.open').forEach(function (e) { e.classList.remove('open'); });
        if (app) app.classList.remove('mnav');
    }
    function confirmSubmit(btn) {
        var parts = (btn.getAttribute('data-confirm') || '').split('|');
        $('#cTitle').textContent = parts[0] || t('confirmTitle');
        $('#cMsg').textContent = parts[1] || '';
        var ok = $('#cOk');
        ok.textContent = btn.getAttribute('data-confirm-ok') || t('ok');
        ok.className = 'btn ' + (btn.classList.contains('danger') ? 'danger-fill' : 'pri');
        ok.disabled = false;
        pendingBtn = btn;
        closePops();
        $('#scrim').classList.add('open');
        $('#confirm').classList.add('open');
        ok.focus();
    }
    var okBtn = $('#cOk');
    if (okBtn) okBtn.addEventListener('click', function () {
        if (!pendingBtn) return;
        okBtn.disabled = true;
        pendingBtn.form.submit();      // gửi form thật (POST kèm CSRF)
    });

    /* ---------- 4. Menu trái ---------- */
    var KEY = 'admin.sidebar.collapsed';
    try { if (localStorage.getItem(KEY) === '1' && app) app.classList.add('collapsed'); } catch (e) { /* bỏ qua */ }
    var cBtn = $('#collapseBtn');
    if (cBtn) cBtn.addEventListener('click', function () {
        var on = app.classList.toggle('collapsed');
        try { localStorage.setItem(KEY, on ? '1' : '0'); } catch (e) { /* bỏ qua */ }
    });
    var mBtn = $('#mnavBtn');
    if (mBtn) mBtn.addEventListener('click', function () {
        var on = app.classList.toggle('mnav');
        $('#scrim').classList.toggle('open', on);
    });

    /* ---------- 5. Ctrl+K ---------- */
    var cmdItems = $$('.side-nav .nav-a').map(function (el) {
        var label = (el.querySelector('span') || el).textContent.trim();
        return { label: label, href: el.getAttribute('href'), feature: el.getAttribute('data-feature'),
                 icon: (el.querySelector('use') || { getAttribute: function () { return '#i-chevron-right'; } }).getAttribute('href') };
    }).filter(function (i) { return i.href || i.feature; });
    $$('#createPop a, #createPop button').forEach(function (el) {
        cmdItems.push({ label: t('createPrefix') + el.textContent.trim(), href: el.getAttribute('href'), feature: el.getAttribute('data-feature'), icon: '#i-plus' });
    });
    var hl = 0, shown = [];
    /* So khớp không dấu: gõ "don" ra "Đơn hàng" (đ không tách được bằng NFD nên đổi riêng) */
    function plain(x) {
        return (x || '').toLowerCase().replace(/đ/g, 'd').normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }
    function renderCmd(q) {
        q = plain(q);
        shown = cmdItems.filter(function (i) { return plain(i.label).indexOf(q) >= 0; });
        hl = Math.min(hl, Math.max(0, shown.length - 1));
        $('#cmdList').innerHTML = shown.length ? shown.map(function (i, n) {
            var tag = i.href ? '' : '<span class="muted" style="margin-left:auto;font-size:12px">' + escapeHtml(t('soonTag')) + '</span>';
            return '<button type="button" class="' + (n === hl ? 'hl' : '') + '" data-cmd="' + n + '"><svg class="ic"><use href="' + i.icon + '"/></svg>' + escapeHtml(i.label) + tag + '</button>';
        }).join('') : '<div class="g">' + escapeHtml(t('noResults')) + '</div>';
    }
    function openCmd() {
        closeLayers();
        $('#scrim').classList.add('open'); $('#cmdk').classList.add('open');
        var inp = $('#cmdInput'); inp.value = ''; hl = 0; renderCmd('');
        inp.focus();
    }
    function runCmd(i) {
        closeLayers();
        if (!i) return;
        if (i.href) window.location.href = i.href;
        else toast(t('soon', i.feature));
    }
    var cmdInput = $('#cmdInput');
    if (cmdInput) cmdInput.addEventListener('input', function () { hl = 0; renderCmd(cmdInput.value); });
    var openCmdBtn = $('#openCmd'); if (openCmdBtn) openCmdBtn.addEventListener('click', openCmd);

    function escapeHtml(s) { return s.replace(/[&<>"']/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); }

    /* ---------- 6. Chọn nhiều dòng ---------- */
    function syncBulk() {
        var all = $$('[data-ck]'), on = all.filter(function (c) { return c.checked; });
        all.forEach(function (c) { c.closest('tr').classList.toggle('sel', c.checked); });
        var head = $('[data-ck-all]');
        if (head) { head.checked = on.length && on.length === all.length; head.indeterminate = on.length > 0 && on.length < all.length; }
        var bar = $('#bulkbar'), tb = $('#toolbar');
        if (bar && tb) { bar.hidden = !on.length; tb.hidden = !!on.length; $('#selCount').textContent = on.length; }
    }
    document.addEventListener('change', function (e) {
        if (e.target.matches('[data-ck-all]')) { $$('[data-ck]').forEach(function (c) { c.checked = e.target.checked; }); syncBulk(); }
        else if (e.target.matches('[data-ck]')) syncBulk();
    });

    /* ---------- Sự kiện click chung ---------- */
    document.addEventListener('click', function (e) {
        var el = e.target.closest('button, a, .scrim');
        if (!el) { closePops(); return; }

        if (el.classList.contains('scrim') || el.hasAttribute('data-close')) { closeLayers(); return; }

        if (el.hasAttribute('data-confirm')) { e.preventDefault(); confirmSubmit(el); return; }

        if (el.hasAttribute('data-pop')) {
            e.stopPropagation();
            var pop = document.getElementById(el.getAttribute('data-pop'));
            if (pop) { if (pop.parentElement !== document.body) document.body.appendChild(pop); openPop(pop, el); }
            return;
        }

        if (el.classList.contains('js-coming-soon')) {
            e.preventDefault(); closePops();
            toast(t('soon', el.getAttribute('data-feature') || ''));
            return;
        }

        if (el.hasAttribute('data-cmd')) { runCmd(shown[+el.getAttribute('data-cmd')]); return; }

        if (el.hasAttribute('data-clear-sel')) { $$('[data-ck], [data-ck-all]').forEach(function (c) { c.checked = false; }); syncBulk(); return; }

        if (el.hasAttribute('data-seg')) {
            $$('.btn', el.parentElement).forEach(function (b) { b.classList.toggle('on', b === el); });
            toast(t('periodSoon', el.textContent.trim()));
            return;
        }

        if (el.hasAttribute('data-toggle-password')) {
            var inp = document.getElementById(el.getAttribute('data-toggle-password'));
            var show = inp.type === 'password';
            inp.type = show ? 'text' : 'password';
            el.textContent = show ? t('hide') : t('show');
            el.setAttribute('aria-label', show ? t('hidePw') : t('showPw'));
            return;
        }

        if (el.hasAttribute('data-dismiss')) { el.closest('.alert').remove(); return; }

        if (el.closest('.pop')) closePops();
    });

    document.addEventListener('keydown', function (e) {
        if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') { e.preventDefault(); openCmd(); return; }
        if (e.key === 'Escape') { closeLayers(); return; }
        if ($('#cmdk') && $('#cmdk').classList.contains('open')) {
            if (e.key === 'ArrowDown') { hl = Math.min(hl + 1, shown.length - 1); renderCmd(cmdInput.value); e.preventDefault(); }
            if (e.key === 'ArrowUp') { hl = Math.max(hl - 1, 0); renderCmd(cmdInput.value); e.preventDefault(); }
            if (e.key === 'Enter') { e.preventDefault(); runCmd(shown[hl]); }
        }
    });

    /* Chặn bấm gửi form POST 2 lần (trừ nút đã qua hộp xác nhận) */
    document.addEventListener('submit', function (e) {
        var f = e.target;
        if ((f.method || '').toLowerCase() !== 'post') return;
        var btn = f.querySelector('button[type="submit"]:not([data-confirm])');
        if (btn) setTimeout(function () { btn.disabled = true; }, 0);
    });

    /* ---------- 7. Biểu đồ doanh thu ----------
       1 trục, đường chính 2px + vùng nhạt, kỳ trước nét đứt xám, crosshair + tooltip. */
    var wrap = $('#revChart'), dataEl = $('#revData');
    if (wrap && dataEl) {
        var data = JSON.parse(dataEl.textContent);
        var cur = data.current, prev = data.previous, N = cur.length;
        var start = new Date(data.start + 'T00:00:00');
        var dayLabel = function (i) { var d = new Date(start.getTime() + i * 864e5); return d.getDate() + '/' + (d.getMonth() + 1); };
        var svg = wrap.querySelector('svg'), tip = wrap.querySelector('.tip');
        var draw = function () {
            var W = wrap.clientWidth, H = 260, m = { l: 36, r: 8, t: 10, b: 26 };
            var iw = W - m.l - m.r, ih = H - m.t - m.b;
            var max = Math.ceil(Math.max.apply(null, cur.concat(prev)) / 25) * 25;
            var x = function (i) { return m.l + i / (N - 1) * iw; };
            var y = function (v) { return m.t + ih - v / max * ih; };
            var line = function (d) { return d.map(function (v, i) { return (i ? 'L' : 'M') + x(i).toFixed(1) + ' ' + y(v).toFixed(1); }).join(''); };
            var g = '';
            for (var v = 0; v <= max; v += 25) {
                g += '<line x1="' + m.l + '" x2="' + (W - m.r) + '" y1="' + y(v) + '" y2="' + y(v) + '" stroke="var(--line-2)"/>' +
                     '<text x="' + (m.l - 8) + '" y="' + (y(v) + 4) + '" text-anchor="end" font-size="11" fill="var(--muted)" font-family="var(--mono)">' + v + '</text>';
            }
            for (var i = 0; i < N; i += 7) g += '<text x="' + x(i) + '" y="' + (H - 6) + '" text-anchor="middle" font-size="11" fill="var(--muted)">' + dayLabel(i) + '</text>';
            svg.setAttribute('viewBox', '0 0 ' + W + ' ' + H); svg.setAttribute('height', H);
            svg.innerHTML = g +
                '<path d="' + line(cur) + 'L' + x(N - 1) + ' ' + y(0) + 'L' + x(0) + ' ' + y(0) + 'Z" fill="var(--accent)" opacity=".07"/>' +
                '<path d="' + line(prev) + '" fill="none" stroke="var(--neutral)" stroke-width="1.5" stroke-dasharray="4 4"/>' +
                '<path d="' + line(cur) + '" fill="none" stroke="var(--accent)" stroke-width="2" stroke-linejoin="round"/>' +
                '<line id="xh" y1="' + m.t + '" y2="' + (m.t + ih) + '" stroke="#9aa1ae" opacity="0"/>' +
                '<circle id="xd" r="4.5" fill="var(--accent)" stroke="#fff" stroke-width="2" opacity="0"/>' +
                '<rect id="hit" x="' + m.l + '" y="' + m.t + '" width="' + iw + '" height="' + ih + '" fill="transparent"/>';
            var hit = svg.querySelector('#hit'), xh = svg.querySelector('#xh'), xd = svg.querySelector('#xd');
            hit.addEventListener('mousemove', function (ev) {
                var r = svg.getBoundingClientRect(), px = (ev.clientX - r.left) * (W / r.width);
                var k = Math.max(0, Math.min(N - 1, Math.round((px - m.l) / iw * (N - 1))));
                xh.setAttribute('x1', x(k)); xh.setAttribute('x2', x(k)); xh.setAttribute('opacity', 1);
                xd.setAttribute('cx', x(k)); xd.setAttribute('cy', y(cur[k])); xd.setAttribute('opacity', 1);
                var diff = Math.round((cur[k] - prev[k]) / prev[k] * 100);
                tip.innerHTML = '<div class="t">' + dayLabel(k) + '</div>' +
                    '<div class="r"><span><i style="background:var(--accent)"></i>' + t('chartCur') + '</span><b>' + cur[k] + t('chartUnit') + '</b></div>' +
                    '<div class="r"><span><i style="background:var(--neutral)"></i>' + t('chartPrev') + '</span><b>' + prev[k] + t('chartUnit') + '</b></div>' +
                    '<div class="r" style="margin-top:4px"><span class="muted">' + t('chartDiff') + '</span><b>' + (diff >= 0 ? '+' : '') + diff + '%</b></div>';
                tip.style.left = Math.min(x(k) / W * r.width + 12, r.width - 170) + 'px';
                tip.style.top = '8px'; tip.style.opacity = 1;
            });
            hit.addEventListener('mouseleave', function () { xh.setAttribute('opacity', 0); xd.setAttribute('opacity', 0); tip.style.opacity = 0; });
        };
        draw();
        if (window.ResizeObserver) new ResizeObserver(draw).observe(wrap);
    }
})();

/* Kiểm tra ngay khi gõ cho ô có pattern + data-live-check (VD Tên đăng nhập).
   Chỉ để người dùng thấy lỗi sớm; form vẫn novalidate và server vẫn kiểm tra như cũ.
   Câu báo lỗi lấy từ thuộc tính title (JSP in ra bằng khóa i18n). */
(function () {
    'use strict';
    function check(el) {
        var box = el.closest('.field, .fld') || el.parentElement;
        var fb = box && box.querySelector('.invalid-feedback');
        var bad = el.value !== '' && !el.checkValidity();
        el.classList.toggle('is-invalid', bad);
        el.setAttribute('aria-invalid', bad ? 'true' : 'false');
        if (fb) fb.textContent = bad ? (el.getAttribute('title') || '') : '';
    }
    ['input', 'blur'].forEach(function (type) {
        document.addEventListener(type, function (e) {
            var el = e.target;
            if (el && el.matches && el.matches('input[pattern][data-live-check]')) check(el);
        }, true);
    });
})();

/* 9. (@huy 20/12) Form Thêm / Sửa người dùng: khối "Chức năng được phép dùng".
   - Chỉ hiện khi Vai trò = giá trị data-perm-role (STAFF); đổi #role thì ẩn/hiện ngay.
   - Nút data-perm-all / data-perm-none: chọn / bỏ chọn tất cả ô name="perm".
   - data-perm-count: số ô đang tick. Server vẫn tự lọc quyền theo vai trò. */
(function () {
    'use strict';
    var set = document.getElementById('permSet');
    var role = document.getElementById('role');
    if (!set) return;
    var boxes = Array.prototype.slice.call(set.querySelectorAll('input[name="perm"]'));
    var count = set.querySelector('[data-perm-count]');
    function refreshCount() {
        if (count) count.textContent = boxes.filter(function (b) { return b.checked; }).length;
    }
    function refreshRole() {
        if (role) set.hidden = role.value !== set.getAttribute('data-perm-role');
    }
    function tickAll(on) {
        boxes.forEach(function (b) { b.checked = on; });
        refreshCount();
    }
    set.addEventListener('change', function (e) {
        if (e.target && e.target.name === 'perm') refreshCount();
    });
    set.addEventListener('click', function (e) {
        var btn = e.target.closest && e.target.closest('[data-perm-all], [data-perm-none]');
        if (btn) tickAll(btn.hasAttribute('data-perm-all'));
    });
    if (role) role.addEventListener('change', refreshRole);
    refreshRole();
    refreshCount();
})();
