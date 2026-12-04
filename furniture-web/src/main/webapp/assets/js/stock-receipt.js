/* Form phiếu nhập (F4 – Nguyễn Văn Đăng): thêm / bớt dòng hàng và tính
   thành tiền, tổng số lượng, tổng tiền ngay trên trình duyệt.
   Số tiền thật vẫn do EJB tính lại khi lưu. */
(function () {
    'use strict';
    var tbody = document.querySelector('#lines tbody');
    var tpl = document.getElementById('lineTpl');
    if (!tbody || !tpl) {
        return;
    }
    var fmt = new Intl.NumberFormat(document.documentElement.lang === 'en' ? 'en-US' : 'vi-VN');

    function num(el) {
        return Number(String(el ? el.value : '').replace(/[\s.,]/g, '')) || 0;
    }

    function recalc() {
        var qtySum = 0;
        var costSum = 0;
        Array.prototype.forEach.call(tbody.rows, function (tr) {
            var qty = num(tr.querySelector('[name=qty]'));
            var total = qty * num(tr.querySelector('[name=unitCost]'));
            qtySum += qty;
            costSum += total;
            tr.querySelector('.line-total').textContent = fmt.format(total);
        });
        document.getElementById('sumQty').textContent = fmt.format(qtySum);
        document.getElementById('sumCost').textContent = fmt.format(costSum);
    }

    function addLine() {
        tbody.appendChild(tpl.content.cloneNode(true));
        recalc();
        tbody.rows[tbody.rows.length - 1].querySelector('select').focus();
    }

    document.getElementById('addLine').addEventListener('click', addLine);
    tbody.addEventListener('input', recalc);
    tbody.addEventListener('click', function (e) {
        var btn = e.target.closest('[data-remove]');
        if (btn) {
            btn.closest('tr').remove();
            if (!tbody.rows.length) {
                addLine();
            }
            recalc();
        }
    });

    if (tbody.rows.length) {
        recalc();
    } else {
        tbody.appendChild(tpl.content.cloneNode(true));
        recalc();
    }
})();
