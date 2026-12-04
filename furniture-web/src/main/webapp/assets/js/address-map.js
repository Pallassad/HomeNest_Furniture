/* address-map.js — Bản đồ MINH HỌA địa chỉ (Leaflet 1.9.4 tự host + Nominatim của OpenStreetMap).
   Không lưu tọa độ, không sửa CSDL. Tìm không ra hoặc mất mạng thì tự ẩn, form vẫn lưu bình thường.

   Cách dùng (xem docs/Claude_0911_TrangCaNhan.md):
     <div class="addr-map-box" data-map-box hidden>
         <div class="addr-map" data-address-map data-address="12 Lý Thái Tổ, Phường Hoàn Kiếm, Thành phố Hà Nội"></div>
         <p class="hint" data-map-note></p>
     </div>
   Hoặc theo dõi form: data-address-form="idForm" (đọc các ô detail, ward, province, gõ xong 1 giây mới tìm).
   Nạp sau leaflet.js:  <script src="${ctx}/assets/vendor/leaflet/leaflet.js"></script>
                        <script src="${ctx}/assets/js/address-map.js"></script>

   Giới hạn của Nominatim: ~1 yêu cầu/giây -> chờ 1 s sau khi gõ, mỗi lần gọi cách nhau >= 1,1 s, lưu tạm kết quả. */
(function () {
    'use strict';
    if (!window.L) return;                      // chưa nạp Leaflet thì thôi, không báo lỗi

    var T = (document.getElementById('i18n') || { dataset: {} }).dataset;
    var NOMINATIM = 'https://nominatim.openstreetmap.org/search';
    var TILES = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
    var DEBOUNCE_MS = 1000, GAP_MS = 1100;
    var ZOOM = [17, 15, 11];                    // số nhà, phường, tỉnh
    var NOTES = ['mapExact', 'mapWard', 'mapProvince'];

    var cache = {};                              // câu tìm -> {lat, lon} hoặc null
    var lastCall = 0;
    var queue = Promise.resolve();

    /* Gọi Nominatim lần lượt (xếp hàng) để luôn cách nhau >= GAP_MS */
    function geocode(q) {
        if (Object.prototype.hasOwnProperty.call(cache, q)) return Promise.resolve(cache[q]);
        var job = queue.then(function () {
            var wait = Math.max(0, lastCall + GAP_MS - Date.now());
            return new Promise(function (ok) { setTimeout(ok, wait); });
        }).then(function () {
            lastCall = Date.now();
            var url = NOMINATIM + '?format=jsonv2&limit=1&countrycodes=vn&accept-language=vi&q=' + encodeURIComponent(q);
            return fetch(url, { headers: { 'Accept': 'application/json' } })
                .then(function (r) { if (!r.ok) throw new Error(r.status); return r.json(); })
                .then(function (list) {
                    var hit = list && list.length ? { lat: +list[0].lat, lon: +list[0].lon } : null;
                    cache[q] = hit;
                    return hit;
                });
        });
        queue = job.catch(function () {});      // 1 lần lỗi không làm hỏng hàng đợi
        return job;
    }

    /* Thử lần lượt: "số nhà, phường, tỉnh" -> "phường, tỉnh" -> "tỉnh" */
    function locate(parts) {
        var tries = [];
        if (parts.detail && parts.ward && parts.province) tries.push([parts.detail, parts.ward, parts.province]);
        if (parts.ward && parts.province) tries.push([parts.ward, parts.province]);
        if (parts.province) tries.push([parts.province]);
        var start = 3 - tries.length;           // mức chính xác của lần thử đầu
        function next(i) {
            if (i >= tries.length) return Promise.resolve(null);
            return geocode(tries[i].join(', ')).then(function (hit) {
                return hit ? { hit: hit, level: start + i } : next(i + 1);
            });
        }
        return next(0);
    }

    /* "12 Lý Thái Tổ, Phường Hoàn Kiếm, Thành phố Hà Nội" -> 3 phần (lấy từ cuối) */
    function split(text) {
        var p = (text || '').split(',').map(function (s) { return s.trim(); }).filter(Boolean);
        if (p.length < 2) return { province: p[0] || '' };
        return { province: p[p.length - 1], ward: p[p.length - 2], detail: p.slice(0, -2).join(', ') };
    }

    function setup(el) {
        var box = el.closest('[data-map-box]') || el.parentElement;
        var note = box.querySelector('[data-map-note]');
        var map = null, marker = null, seq = 0, timer = null;

        function hide() { box.hidden = true; }

        function show(found) {
            box.hidden = false;
            var ll = [found.hit.lat, found.hit.lon];
            if (!map) {
                map = L.map(el, { scrollWheelZoom: false });
                L.tileLayer(TILES, {
                    maxZoom: 19,
                    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a>'
                }).addTo(map);
                marker = L.marker(ll).addTo(map);
            }
            marker.setLatLng(ll);
            map.setView(ll, ZOOM[found.level]);
            map.invalidateSize();               // khung vừa bỏ hidden nên phải đo lại kích thước
            if (note) note.textContent = T[NOTES[found.level]] || '';
        }

        function run(parts) {
            var my = ++seq;                     // chỉ lấy kết quả của lần tìm mới nhất
            if (!parts.province) { hide(); return; }
            if (!box.hidden && note) note.textContent = T.mapSearching || '';
            locate(parts).then(function (found) {
                if (my !== seq) return;
                if (found) show(found); else hide();
            }).catch(function () { if (my === seq) hide(); });
        }

        var formId = el.getAttribute('data-address-form');
        var form = formId && document.getElementById(formId);
        if (form) {
            var read = function () {
                function v(n) { var f = form.elements[n]; return f ? f.value.trim() : ''; }
                return { detail: v('detail'), ward: v('ward'), province: v('province') };
            };
            var later = function () {
                clearTimeout(timer);
                timer = setTimeout(function () { run(read()); }, DEBOUNCE_MS);
            };
            form.addEventListener('input', later);
            form.addEventListener('change', later);
            run(read());
        } else {
            run(split(el.getAttribute('data-address')));
        }
    }

    document.querySelectorAll('[data-address-map]').forEach(setup);
})();
