/* advisor.js: tư vấn AI (F8). Gửi câu hỏi bằng fetch, không tải lại trang; tắt JS thì form POST thường. */
(function () {
    'use strict';
    var log = document.getElementById('aiLog');
    var form = document.getElementById('aiAsk');
    var L = (document.getElementById('aiI18n') || { dataset: {} }).dataset;

    // Form mở phiên: khóa nút sau lần bấm đầu, tránh sinh 2 phiên
    document.querySelectorAll('form[data-once]').forEach(function (f) {
        f.addEventListener('submit', function () {
            var b = f.querySelector('button[type=submit]');
            setTimeout(function () { b.disabled = true; }, 0);
        });
    });

    if (!log || !form) { if (log) { window.scrollTo(0, document.body.scrollHeight); } return; }

    var box = form.elements.text;
    var btn = form.querySelector('button[type=submit]');
    var err = document.getElementById('aiErr');
    var leftEl = document.getElementById('aiLeft');
    var left = parseInt(form.dataset.left, 10);

    function showLeft() { leftEl.textContent = form.dataset.tpl.replace('{0}', left); }

    function fail(msg) {
        err.textContent = msg;
        btn.disabled = false;
    }

    form.addEventListener('submit', function (e) {
        e.preventDefault();
        if (!box.value.trim()) { return; }
        err.textContent = '';
        btn.disabled = true;
        var wait = document.createElement('article');
        wait.className = 'ai-msg ai-bot ai-wait';
        wait.textContent = L.thinking;
        log.appendChild(wait);
        wait.scrollIntoView({ block: 'end' });
        // urlencoded, không multipart: CsrfFilter đọc _csrf trước khi servlet nhận multipart
        var opts = { method: 'POST', body: new URLSearchParams(new FormData(form)), headers: { 'X-Requested-With': 'fetch' } };
        if (window.AbortSignal && AbortSignal.timeout) { opts.signal = AbortSignal.timeout(45000); }
        fetch(form.action, opts).then(function (r) {
            return r.text().then(function (body) { return { ok: r.ok, status: r.status, body: body }; });
        }).then(function (r) {
            wait.remove();
            if (!r.ok) { fail(r.status === 422 ? r.body : L.error); return; }
            log.insertAdjacentHTML('beforeend', r.body);
            box.value = '';
            btn.disabled = false;
            if (r.body.indexOf('data-fallback="1"') < 0) { left -= 1; }
            if (left <= 0) { location.reload(); return; }
            showLeft();
            log.lastElementChild.scrollIntoView({ block: 'end' });
        }).catch(function () {
            wait.remove();
            fail(L.error);
        });
    });

    box.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) { form.requestSubmit(); }
    });
    window.scrollTo(0, document.body.scrollHeight);
})();
