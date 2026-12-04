/* =====================================================================
   appointment.js — Form đặt lịch hẹn (/appointments/new, F11)
   1. Chọn "Xem tại showroom" / "Khảo sát tại nhà": ẩn phần không dùng.
   2. Chọn showroom: chỉ hiện các giờ nằm trong giờ mở cửa của showroom đó.
   3. Chọn địa chỉ trong sổ địa chỉ: điền vào ô địa chỉ khảo sát.
   Tắt JS thì form vẫn dùng được; server kiểm tra lại mọi thứ.
   ===================================================================== */
(function () {
    'use strict';
    var form = document.querySelector('[data-appt-form]');
    if (!form) return;

    var showroom = form.querySelector('#showroomId');
    var time = form.querySelector('#time');

    function currentType() {
        var r = form.querySelector('input[name="type"]:checked');
        return r ? r.value : 'SHOWROOM';
    }

    /* Ẩn / hiện các ô theo hình thức đang chọn */
    function syncType() {
        var type = currentType();
        form.querySelectorAll('[data-for]').forEach(function (el) {
            el.hidden = el.getAttribute('data-for') !== type;
        });
        syncHours();
    }

    /* "08:30" hoặc "08:30:00" -> số phút trong ngày */
    function minutes(hhmm) {
        var p = (hhmm || '').split(':');
        return p.length < 2 ? NaN : parseInt(p[0], 10) * 60 + parseInt(p[1], 10);
    }

    /* Chỉ giữ các giờ trong [giờ mở, giờ đóng) của showroom đang chọn */
    function syncHours() {
        if (!time) return;
        var open = NaN, close = NaN;
        if (currentType() === 'SHOWROOM' && showroom && showroom.selectedIndex > 0) {
            var opt = showroom.options[showroom.selectedIndex];
            open = minutes(opt.getAttribute('data-open'));
            close = minutes(opt.getAttribute('data-close'));
        }
        Array.prototype.forEach.call(time.options, function (o) {
            if (!o.value) return;
            var m = minutes(o.value);
            var off = !isNaN(open) && !isNaN(close) && (m < open || m >= close);
            o.hidden = off;
            o.disabled = off;
        });
        var sel = time.options[time.selectedIndex];
        if (sel && sel.disabled) time.value = '';
    }

    form.addEventListener('change', function (e) {
        var t = e.target;
        if (t.name === 'type') syncType();
        else if (t === showroom) syncHours();
        else if (t.hasAttribute('data-fill-target') && t.value) {
            var target = document.getElementById(t.getAttribute('data-fill-target'));
            if (target) {
                target.value = t.value;
                target.classList.remove('is-invalid');
            }
        }
    });

    syncType();
})();
