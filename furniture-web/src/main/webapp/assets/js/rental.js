/* Form thuê nội thất (Nguyễn Sĩ Minh Nhật, 08/12): đổi địa chỉ, ngày, số
   tháng, số lượng thì tự bấm "Tính lại" (GET /account/rentals/new).
   Tính lại là GET nên bỏ token CSRF để nó không lộ ra trên URL. */
(function () {
    'use strict';
    var recalc = document.getElementById('rtRecalc');
    var csrf = document.querySelector('#rtForm input[name=_csrf]');

    if (!recalc) {
        return;
    }
    if (csrf) {
        recalc.addEventListener('click', function () {
            csrf.disabled = true;
        });
    }
    document.querySelectorAll('[data-recalc]').forEach(function (el) {
        el.addEventListener('change', function () {
            recalc.click();
        });
    });
})();
