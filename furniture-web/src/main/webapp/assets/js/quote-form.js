/* Soạn dòng báo giá B2B (F9 - Nguyễn Ngọc Tường Vy): thêm / bớt dòng, điền
   sẵn giá lẻ khi chọn sản phẩm, tính thành tiền, tổng giá lẻ, tổng báo giá
   và % giảm ngay trên trình duyệt. Số tiền thật do EJB tính lại khi lưu. */
(function () {
    'use strict';
    var table = document.getElementById('qLines');
    var tpl = document.getElementById('lineTpl');
    var addBtn = document.getElementById('addLine');
    if (!table || !tpl) {
        return;
    }
    var tbody = table.tBodies[0];
    var deep = Number(table.getAttribute('data-deep')) || 20;
    var fmt = new Intl.NumberFormat(document.documentElement.lang === 'en' ? 'en-US' : 'vi-VN');

    function num(el) {
        return Number(String(el ? el.value : '').replace(/[\s.,]/g, '')) || 0;
    }

    function retail(tr) {
        var opt = tr.querySelector('select').selectedOptions[0];
        return opt ? Number(opt.getAttribute('data-price')) || 0 : 0;
    }

    function recalc() {
        var sumRetail = 0;
        var sumQuote = 0;
        Array.prototype.forEach.call(tbody.rows, function (tr) {
            var qty = num(tr.querySelector('[name=qty]'));
            var total = qty * num(tr.querySelector('[name=unitPrice]'));
            sumRetail += qty * retail(tr);
            sumQuote += total;
            tr.querySelector('.line-total').textContent = fmt.format(total);
        });
        var pct = sumRetail > 0 ? Math.max(0, (sumRetail - sumQuote) * 100 / sumRetail) : 0;
        document.getElementById('sumRetail').textContent = fmt.format(sumRetail);
        document.getElementById('sumQuote').textContent = fmt.format(sumQuote);
        document.getElementById('sumPct').textContent = pct > 0
            ? table.getAttribute('data-off').replace('{0}', Math.floor(pct)) : '';
        document.getElementById('deepWarn').hidden = pct <= deep;
    }

    function addLine() {
        tbody.appendChild(tpl.content.cloneNode(true));
        recalc();
        tbody.rows[tbody.rows.length - 1].querySelector('select').focus();
    }

    tbody.addEventListener('input', recalc);
    tbody.addEventListener('change', function (e) {
        var tr = e.target.closest('tr');
        if (e.target.tagName === 'SELECT' && tr) {
            var price = tr.querySelector('[name=unitPrice]');
            if (!price.value && retail(tr)) {
                price.value = retail(tr);
            }
        }
        recalc();
    });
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
    if (addBtn) {
        addBtn.addEventListener('click', addLine);
    }
    if (tbody.rows.length) {
        recalc();
    } else {
        addLine();
    }
})();
