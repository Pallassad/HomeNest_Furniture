/* address-form.js — Form địa chỉ 2 cấp (tỉnh/thành -> phường/xã/đặc khu).
   Đổi tỉnh thì nạp lại ô phường từ /data/vn-admin.json (cùng dữ liệu VnAdmin
   server dùng để kiểm tra). Trang vẫn dùng được khi tắt JS vì Servlet đã in sẵn
   danh sách phường của tỉnh đang chọn.
   Cách dùng: <select data-province-select data-ward-target="idÔPhường" data-src="${ctx}/data/vn-admin.json"> */
(function () {
    'use strict';
    var L10N = (document.getElementById('i18n') || { dataset: {} }).dataset;
    var cache = null;       // Promise dữ liệu, chỉ tải 1 lần

    function load(src) {
        if (!cache) {
            cache = fetch(src, { credentials: 'same-origin' })
                .then(function (r) { if (!r.ok) throw new Error(r.status); return r.json(); })
                .then(function (data) {
                    var map = {};
                    data.provinces.forEach(function (p) { map[p.name] = p.wards; });
                    return map;
                });
            cache.catch(function () { cache = null; });   // lỗi mạng: lần sau thử lại
        }
        return cache;
    }

    function fill(select, wards) {
        select.innerHTML = '';
        var first = document.createElement('option');
        first.value = '';
        first.textContent = L10N.pickWard || '';
        select.appendChild(first);
        (wards || []).forEach(function (w) {
            var o = document.createElement('option');
            o.value = w;
            o.textContent = w;          // textContent: không chèn HTML
            select.appendChild(o);
        });
    }

    document.querySelectorAll('[data-province-select]').forEach(function (prov) {
        var ward = document.getElementById(prov.getAttribute('data-ward-target'));
        var src = prov.getAttribute('data-src');
        if (!ward || !src) return;
        prov.addEventListener('change', function () {
            ward.disabled = true;
            load(src).then(function (map) {
                fill(ward, map[prov.value]);
            }).catch(function () {
                fill(ward, []);
            }).then(function () {
                ward.disabled = false;
                ward.dispatchEvent(new Event('change', { bubbles: true }));
            });
        });
    });
})();
