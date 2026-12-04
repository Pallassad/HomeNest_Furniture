/* Trang chi tiết sản phẩm (F2 – Nguyễn Văn Đăng): đổi ảnh chính khi bấm
   ảnh nhỏ; chọn biến thể thì đổi giá, SKU, kích thước, tình trạng kho. */
(function () {
    'use strict';
    var main = document.getElementById('pdMain');
    var stock = document.getElementById('pdStock');

    document.querySelectorAll('.pd-thumbs button').forEach(function (btn) {
        btn.addEventListener('click', function () {
            if (main) {
                main.src = btn.getAttribute('data-img');
            }
            document.querySelectorAll('.pd-thumbs .on').forEach(function (b) {
                b.classList.remove('on');
            });
            btn.classList.add('on');
        });
    });

    document.querySelectorAll('.pd-variants input').forEach(function (radio) {
        radio.addEventListener('change', function () {
            var inStock = Number(radio.getAttribute('data-stock')) > 0;
            document.getElementById('pdPrice').textContent = radio.getAttribute('data-price');
            document.getElementById('pdSku').textContent = radio.getAttribute('data-sku');
            document.getElementById('pdDims').textContent = radio.getAttribute('data-dims') || '—';
            stock.textContent = stock.getAttribute(inStock ? 'data-in' : 'data-out');
            stock.classList.toggle('out', !inStock);
        });
    });
    if (stock && stock.textContent.trim() === stock.getAttribute('data-out')) {
        stock.classList.add('out');
    }
})();
