/* Trang thanh toán (F6 – Nguyễn Sĩ Minh Nhật): đổi địa chỉ giao thì tự
   bấm nút "Áp dụng" để tính lại phí giao theo tỉnh mới (GET /checkout). */
(function () {
    'use strict';
    var recalc = document.getElementById('coRecalc');
    var csrf = document.querySelector('#coForm input[name=_csrf]');

    // Tính lại là GET: bỏ token CSRF để nó không lộ ra trên URL.
    if (recalc && csrf) {
        recalc.addEventListener('click', function () {
            csrf.disabled = true;
        });
    }

    document.querySelectorAll('[data-recalc]').forEach(function (radio) {
        radio.addEventListener('change', function () {
            if (recalc) {
                recalc.click();
            }
        });
    });
})();
