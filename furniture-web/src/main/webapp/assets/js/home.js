/* home.js — script cho TRANG KHÁCH (không cần thư viện ngoài) */
(function () {
    'use strict';
    /* Chữ hiển thị lấy từ <div id="i18n" data-...> do JSP in ra theo ngôn ngữ đang chọn (VI/EN) */
    var L = (document.getElementById('i18n') || { dataset: {} }).dataset;
    function t(key, arg) { var s = L[key] || key; return arg == null ? s : s.replace('{0}', arg); }

    var toastEl = document.getElementById('toast');
    var toastTimer;
    function toast(msg) {
        if (!toastEl) return;
        toastEl.textContent = msg;
        toastEl.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () { toastEl.classList.remove('show'); }, 2400);
    }

    document.addEventListener('click', function (e) {
        // 0. Nút có data-confirm (VD nút Xóa địa chỉ): hỏi lại, bấm Hủy thì không gửi form
        var ask = e.target.closest('[data-confirm]');
        if (ask && !window.confirm(ask.getAttribute('data-confirm'))) {
            e.preventDefault();
            return;
        }

        // 1. Nút mẫu chưa có chức năng
        var soon = e.target.closest('.js-coming-soon');
        if (soon) {
            e.preventDefault();
            toast(t('soon', soon.getAttribute('data-feature') || ''));
            return;
        }

        // 2. Menu tài khoản
        var ddToggle = e.target.closest('[data-dd-toggle]');
        document.querySelectorAll('[data-dd].open').forEach(function (dd) {
            if (!ddToggle || !dd.contains(ddToggle)) {
                dd.classList.remove('open');
                dd.querySelector('[data-dd-toggle]').setAttribute('aria-expanded', 'false');
            }
        });
        if (ddToggle) {
            var dd = ddToggle.closest('[data-dd]');
            var open = dd.classList.toggle('open');
            ddToggle.setAttribute('aria-expanded', open);
            return;
        }

        // 3. Menu điện thoại
        var navBtn = e.target.closest('[data-nav-toggle]');
        if (navBtn) {
            var nav = document.getElementById(navBtn.getAttribute('aria-controls'));
            var isOpen = nav.classList.toggle('open');
            navBtn.setAttribute('aria-expanded', isOpen);
            navBtn.textContent = isOpen ? t('close') : t('menu');
            return;
        }

        // 4. Hiện / ẩn mật khẩu
        var pw = e.target.closest('[data-toggle-password]');
        if (pw) {
            var input = document.getElementById(pw.getAttribute('data-toggle-password'));
            var show = input.type === 'password';
            input.type = show ? 'text' : 'password';
            pw.textContent = show ? t('hide') : t('show');
            pw.setAttribute('aria-label', show ? t('hidePw') : t('showPw'));
            return;
        }

        // 5. Đóng thông báo
        var close = e.target.closest('[data-dismiss]');
        if (close) { close.closest('.alert').remove(); return; }

        // 6. Chọn không gian ở khối trợ lý (chỉ đổi trạng thái hiển thị)
        var chip = e.target.closest('.chip');
        if (chip) {
            chip.parentElement.querySelectorAll('.chip').forEach(function (c) { c.setAttribute('aria-pressed', c === chip); });
            // @huy (F8): chip mang data-group thì gán vào ô ẩn group của form tư vấn AI
            var ask = document.getElementById('askForm');
            if (chip.dataset.group && ask) { ask.elements.group.value = chip.dataset.group; }
        }
    });

    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') document.querySelectorAll('[data-dd].open').forEach(function (dd) { dd.classList.remove('open'); });
    });

    // 7. Chặn bấm gửi form 2 lần
    document.addEventListener('submit', function (e) {
        var btn = e.target.querySelector('button[type="submit"]');
        if (btn && e.target.method && e.target.method.toLowerCase() === 'post') {
            setTimeout(function () { btn.disabled = true; }, 0);
        }
    });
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

/* Banner trang chủ (F10): luôn tự chuyển sau INTERVAL mili giây, bấm vạch để chọn banner
   (bấm xong thì đếm lại từ đầu). */
(function () {
    'use strict';
    var box = document.querySelector('[data-slider]');
    if (!box) return;
    var slides = box.querySelectorAll('[data-slide-item]');
    var dots = box.querySelectorAll('[data-slide-to]');
    if (slides.length < 2) return;
    var INTERVAL = 5000;
    var current = 0, timer = null;

    function show(i) {
        current = (i + slides.length) % slides.length;
        slides.forEach(function (s, k) { s.classList.toggle('on', k === current); });
        dots.forEach(function (d, k) {
            d.classList.toggle('on', k === current);
            d.setAttribute('aria-current', k === current ? 'true' : 'false');
        });
    }
    function play() {
        clearInterval(timer);
        timer = setInterval(function () { show(current + 1); }, INTERVAL);
    }

    dots.forEach(function (d) {
        d.addEventListener('click', function () { show(+d.getAttribute('data-slide-to')); play(); });
    });
    show(0);
    play();
})();
