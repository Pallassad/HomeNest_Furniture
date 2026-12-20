/* Thiết kế phòng 3D (Pham Nhut Gia Huy, 04/12). Trang /room-planner.
   - Phòng = đa giác mặt sàn (đơn vị cm) + chiều cao. Góc kéo tự do, nên
     tường có thể chéo bất kỳ; bấm đôi lên cạnh để thêm góc, lên góc để xóa.
   - Đồ = khối hộp đúng dài x ngang x cao của biến thể, dán ảnh sản phẩm
     (không dùng model 3D). Biến thể chưa nhập kích thước thì dùng cỡ ước lượng.
   - 2D: SVG mặt bằng (x sang phải, y = chiều sâu). 3D: CSS 3D, x -> X,
     y -> Z, chiều cao -> -Y; tường quay mặt trong vào phòng và ẩn mặt sau
     (backface-visibility) nên tường phía trước tự "trong suốt".
   - Đồ luôn nằm trọn trong phòng: 4 góc đáy phải ở trong đa giác và không
     cạnh nào cắt tường (đúng cả với phòng lõm). Đổi hình phòng thì đồ bị
     đẩy tới chỗ trống gần nhất. Đồ nâng được lên cao (it.z, cm) tới sát trần.
   - Đồ không xuyên qua nhau: 2 khối va chạm khi đáy (hình chữ nhật xoay)
     chồng nhau (định lý trục tách SAT) VÀ khoảng chiều cao [z, z + h] chồng
     nhau. Áp sát được; đặt lên trên được nếu nâng cao hơn mặt trên của đồ dưới.
   - Chỉ lưu trên trình duyệt (localStorage), server không lưu gì. */
(function () {
    'use strict';
    var root = document.getElementById('rp');
    if (!root) {
        return;
    }
    var KEY = 'homenest.roomPlanner.v1';
    var SNAP = 5;
    var EDGE = 0.5;
    var DEF = { length: 60, width: 60, height: 75 };
    var VIEW0 = { yaw: -30, pitch: 35, zoom: 1, panX: 0, panY: 0 };
    var T = root.dataset;
    var $ = function (id) { return document.getElementById(id); };
    var plan = $('rpPlan');
    var view = $('rp3d');
    var stage = $('rpStage');
    var form = $('rpRoomForm');
    /* form.length là số ô của form (thuộc tính có sẵn), nên lấy ô theo name */
    var inp = function (name) { return form.elements.namedItem(name); };

    var state = load() || newRoom(500, 400, 270);
    var sel = null;
    var cam = Object.assign({}, VIEW0);
    var box = null;
    var drag = null;
    /* Tường / góc đang chọn trên mặt bằng (cho nút Thêm góc, Xóa góc) */
    var pick = { wall: null, corner: null };
    var lastTap = { key: '', time: 0 };
    var results = [];
    var search = { q: '', page: 1, timer: 0, seq: 0 };
    var frame = 0;

    /* ---------- Lưu / đọc ---------- */
    function newRoom(l, w, h) {
        return {
            height: h,
            pts: [{ x: 0, y: 0 }, { x: l, y: 0 }, { x: l, y: w }, { x: 0, y: w }],
            items: state ? state.items : []
        };
    }

    function load() {
        try {
            var s = JSON.parse(localStorage.getItem(KEY));
            if (s && s.height > 0 && Array.isArray(s.pts) && s.pts.length >= 3 && Array.isArray(s.items)) {
                return s;
            }
        } catch (e) { /* localStorage bị tắt hoặc dữ liệu hỏng: tạo phòng mới */ }
        return null;
    }

    function save() {
        try {
            localStorage.setItem(KEY, JSON.stringify(state));
        } catch (e) {
            warn(T.storageOff);
        }
    }

    function warn(msg) {
        var el = $('rpWarn');
        el.textContent = msg;
        el.hidden = false;
        clearTimeout(warn.t);
        warn.t = setTimeout(function () { el.hidden = true; }, 4000);
    }

    /* ---------- Hình học ---------- */
    function bounds(pts) {
        var b = { x0: Infinity, y0: Infinity, x1: -Infinity, y1: -Infinity };
        pts.forEach(function (p) {
            b.x0 = Math.min(b.x0, p.x); b.y0 = Math.min(b.y0, p.y);
            b.x1 = Math.max(b.x1, p.x); b.y1 = Math.max(b.y1, p.y);
        });
        b.w = b.x1 - b.x0;
        b.h = b.y1 - b.y0;
        return b;
    }

    function area(pts) {
        var s = 0;
        pts.forEach(function (p, i) {
            var q = pts[(i + 1) % pts.length];
            s += p.x * q.y - q.x * p.y;
        });
        return Math.abs(s) / 2;
    }

    function inside(pt, pts) {
        var c = false;
        for (var i = 0, j = pts.length - 1; i < pts.length; j = i++) {
            var a = pts[i], b = pts[j];
            if ((a.y > pt.y) !== (b.y > pt.y)
                    && pt.x < (b.x - a.x) * (pt.y - a.y) / (b.y - a.y) + a.x) {
                c = !c;
            }
        }
        return c;
    }

    /* 4 góc đáy của món đồ ở vị trí / góc xoay thử, thu vào EDGE cm để
       đồ áp sát tường vẫn hợp lệ */
    function corners(it, x, y, rot) {
        var a = rot * Math.PI / 180, c = Math.cos(a), s = Math.sin(a);
        var hl = it.l / 2 - EDGE, hw = it.w / 2 - EDGE;
        return [[-hl, -hw], [hl, -hw], [hl, hw], [-hl, hw]].map(function (p) {
            return { x: x + p[0] * c - p[1] * s, y: y + p[0] * s + p[1] * c };
        });
    }

    function orient(p, q, r) {
        return (q.x - p.x) * (r.y - p.y) - (q.y - p.y) * (r.x - p.x);
    }

    function crosses(a, b, c, d) {
        return orient(a, b, c) * orient(a, b, d) < 0 && orient(c, d, a) * orient(c, d, b) < 0;
    }

    /* 2 hình chữ nhật (4 góc) có lấn vào nhau không: tìm được 1 trục chiếu
       tách rời 2 hình thì không lấn */
    function overlap(a, b) {
        return [a, b].every(function (r) {
            for (var i = 0; i < 2; i++) {
                var ax = r[i + 1].x - r[i].x, ay = r[i + 1].y - r[i].y;
                var pa = a.map(function (p) { return p.x * -ay + p.y * ax; });
                var pb = b.map(function (p) { return p.x * -ay + p.y * ax; });
                if (Math.max.apply(null, pa) <= Math.min.apply(null, pb)
                        || Math.max.apply(null, pb) <= Math.min.apply(null, pa)) {
                    return false;
                }
            }
            return true;
        });
    }

    /* Món đồ khác mà khối của it (ở vị trí thử) đâm vào, không có thì null */
    function hitItem(it, x, y, rot, z) {
        var cs = corners(it, x, y, rot);
        return state.items.filter(function (o) {
            var oz = o.z || 0;
            return o !== it && z < oz + o.h - EDGE && z + it.h > oz + EDGE
                && overlap(cs, corners(o, o.x, o.y, o.rot));
        })[0] || null;
    }

    function fits(it, x, y, rot, z) {
        return inRoom(it, x, y, rot) && !hitItem(it, x, y, rot, z == null ? it.z || 0 : z);
    }

    function inRoom(it, x, y, rot) {
        var cs = corners(it, x, y, rot), pts = state.pts, n = pts.length;
        if (!cs.every(function (p) { return inside(p, pts); })) {
            return false;
        }
        for (var i = 0; i < 4; i++) {
            for (var j = 0; j < n; j++) {
                if (crosses(cs[i], cs[(i + 1) % 4], pts[j], pts[(j + 1) % n])) {
                    return false;
                }
            }
        }
        return true;
    }

    /* Tiến từ chỗ hiện tại về phía (x, y) xa nhất mà không vướng tường / đồ */
    function approach(it, x, y) {
        var lo = 0, hi = 1, m, nx, ny;
        for (var i = 0; i < 12; i++) {
            m = (lo + hi) / 2;
            if (fits(it, it.x + (x - it.x) * m, it.y + (y - it.y) * m, it.rot)) {
                lo = m;
            } else {
                hi = m;
            }
        }
        nx = Math.round((it.x + (x - it.x) * lo) * 10) / 10;
        ny = Math.round((it.y + (y - it.y) * lo) * 10) / 10;
        if (lo > 0 && fits(it, nx, ny, it.rot)) {
            it.x = nx;
            it.y = ny;
        }
    }

    /* Dời đồ tới (x, y). Vướng tường / đồ khác thì áp sát rồi trượt dọc theo
       từng trục, nên kéo chéo vào góc vẫn vào tận góc. */
    function moveTo(it, x, y) {
        if (fits(it, x, y, it.rot)) {
            it.x = x;
            it.y = y;
        } else if (fits(it, it.x, it.y, it.rot)) {
            approach(it, x, y);
            approach(it, x, it.y);
            approach(it, it.x, y);
        }
    }

    /* Tìm chỗ trống gần (it.x, it.y) nhất trên lưới 5 cm, thử cả xoay 90°.
       Không có chỗ nào (đồ lớn hơn phòng / phòng đã kín) thì trả về false. */
    function place(it) {
        var b = bounds(state.pts);
        var best = null, bestD = Infinity, d, x, y, k, rot;
        if (fits(it, it.x, it.y, it.rot)) {
            return true;
        }
        for (k = 0; k < 2 && !best; k++) {
            rot = (it.rot + 90 * k) % 360;
            for (x = snap(b.x0); x <= b.x1; x += SNAP) {
                for (y = snap(b.y0); y <= b.y1; y += SNAP) {
                    d = (x - it.x) * (x - it.x) + (y - it.y) * (y - it.y);
                    if (d < bestD && fits(it, x, y, rot)) {
                        bestD = d;
                        best = { x: x, y: y, rot: rot };
                    }
                }
            }
        }
        if (best) {
            it.x = best.x;
            it.y = best.y;
            it.rot = best.rot;
        }
        return !!best;
    }

    function maxZ(it) {
        return Math.max(0, state.height - it.h);
    }

    /* Sau khi đổi hình / chiều cao phòng (hoặc mở dữ liệu cũ): hạ đồ chạm
       trần, rồi đẩy đồ vào trong phòng, tách các món đang lấn vào nhau */
    function settle() {
        state.items.forEach(function (it) {
            it.z = Math.min(it.z || 0, maxZ(it));
            place(it);
        });
    }

    function snap(v, free) {
        return free ? Math.round(v) : Math.round(v / SNAP) * SNAP;
    }

    function esc(s) {
        return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
            return '&#' + c.charCodeAt(0) + ';';
        });
    }

    function cssUrl(u) {
        return 'url(&quot;' + esc(String(u).replace(/["\\]/g, encodeURIComponent)) + '&quot;)';
    }

    function dims(it) {
        return (it.est ? '≈ ' : '') + it.l + ' × ' + it.w + ' × ' + it.h + ' cm';
    }

    function findItem(uid) {
        return state.items.filter(function (it) { return it.uid === uid; })[0] || null;
    }

    /* ---------- Vẽ lại (gom vào 1 khung hình) ---------- */
    function render() {
        if (!frame) {
            frame = requestAnimationFrame(function () {
                frame = 0;
                renderPlan();
                render3d();
                renderSide();
            });
        }
    }

    /* ---------- Mặt bằng 2D ---------- */
    function fitBox() {
        var all = state.pts.concat(state.items.map(function (it) { return { x: it.x, y: it.y }; }));
        var b = bounds(all);
        var m = Math.max(60, Math.max(b.w, b.h) * 0.12);
        return { x: b.x0 - m, y: b.y0 - m, w: b.w + 2 * m, h: b.h + 2 * m };
    }

    function renderPlan() {
        var pts = state.pts;
        var n = pts.length;
        var unit;
        var h = [];

        if (!drag || !box) {
            box = fitBox();
        }
        plan.setAttribute('viewBox', box.x + ' ' + box.y + ' ' + box.w + ' ' + box.h);
        unit = Math.max(box.w / (plan.clientWidth || 600), box.h / (plan.clientHeight || 400));
        h.push('<defs><pattern id="rpGrid" width="50" height="50" patternUnits="userSpaceOnUse">'
            + '<path d="M50 0H0V50" class="rp-grid"/></pattern></defs>');
        h.push('<rect class="rp-bg" x="' + (box.x - box.w) + '" y="' + (box.y - box.h)
            + '" width="' + box.w * 3 + '" height="' + box.h * 3 + '"/>');
        h.push('<polygon class="rp-floor2d" points="' + pts.map(function (p) { return p.x + ',' + p.y; }).join(' ') + '"/>');

        state.items.slice().sort(function (a, b) { return (a.z || 0) - (b.z || 0); }).forEach(function (it) {
            h.push('<g class="rp-it' + (it.uid === sel ? ' on' : '') + '" data-u="' + esc(it.uid)
                + '" transform="translate(' + it.x + ' ' + it.y + ') rotate(' + it.rot + ')">'
                + '<title>' + esc(it.name) + '</title>'
                + '<rect x="' + (-it.l / 2) + '" y="' + (-it.w / 2) + '" width="' + it.l + '" height="' + it.w + '"/>'
                + (it.img ? '<image href="' + esc(it.img) + '" x="' + (-it.l / 2) + '" y="' + (-it.w / 2)
                    + '" width="' + it.l + '" height="' + it.w + '" preserveAspectRatio="xMidYMid meet"/>' : '')
                + '<line class="rp-front" x1="' + (-it.l / 2) + '" y1="' + (it.w / 2) + '" x2="' + (it.l / 2)
                + '" y2="' + (it.w / 2) + '"/>'
                + (it.z > 0 ? '<text class="rp-zlab" transform="rotate(' + (-it.rot) + ')" style="font-size:' + 11 * unit
                    + 'px">↑' + Math.round(it.z) + '</text>' : '') + '</g>');
        });

        pts.forEach(function (a, i) {
            var b = pts[(i + 1) % n];
            var dx = b.x - a.x, dy = b.y - a.y;
            var len = Math.hypot(dx, dy) || 1;
            var nx = -dy / len, ny = dx / len;
            var mx = (a.x + b.x) / 2, my = (a.y + b.y) / 2;
            if (inside({ x: mx + nx, y: my + ny }, pts)) {
                nx = -nx;
                ny = -ny;
            }
            h.push('<line class="rp-wall2d' + (pick.wall === i ? ' on' : '') + '" x1="' + a.x + '" y1="' + a.y + '" x2="' + b.x + '" y2="' + b.y + '"/>');
            h.push('<line class="rp-hit" data-e="' + i + '" x1="' + a.x + '" y1="' + a.y + '" x2="' + b.x + '" y2="' + b.y
                + '" style="stroke-width:' + 14 * unit + '"><title>' + esc(T.wall) + '</title></line>');
            h.push('<text class="rp-len" x="' + (mx + nx * 16 * unit) + '" y="' + (my + ny * 16 * unit)
                + '" style="font-size:' + 12 * unit + 'px">' + Math.round(len) + ' cm</text>');
        });
        pts.forEach(function (p, i) {
            h.push('<circle class="rp-v' + (pick.corner === i ? ' on' : '') + '" data-v="' + i + '" cx="' + p.x + '" cy="' + p.y + '" r="' + (pick.corner === i ? 9 : 7) * unit + '"/>');
        });
        plan.innerHTML = h.join('');
    }

    function planPoint(e) {
        var pt = plan.createSVGPoint();
        pt.x = e.clientX;
        pt.y = e.clientY;
        pt = pt.matrixTransform(plan.getScreenCTM().inverse());
        return { x: pt.x, y: pt.y };
    }

    /* Nắn góc thẳng hàng với 2 góc kề khi kéo gần (dễ vẽ tường vuông) */
    function alignCorner(i, p) {
        var pts = state.pts, n = pts.length;
        var tol = 8 * (box.w / (plan.clientWidth || 600));
        [pts[(i + n - 1) % n], pts[(i + 1) % n]].forEach(function (q) {
            if (Math.abs(p.x - q.x) < tol) { p.x = q.x; }
            if (Math.abs(p.y - q.y) < tol) { p.y = q.y; }
        });
        return p;
    }

    plan.addEventListener('pointerdown', function (e) {
        var t = e.target;
        var p = planPoint(e);
        var it;

        if (t.dataset.v != null) {
            drag = { type: 'v', i: +t.dataset.v, key: 'v' + t.dataset.v };
        } else if (t.dataset.e != null) {
            var i = +t.dataset.e, j = (i + 1) % state.pts.length;
            drag = { type: 'e', i: i, j: j, at: p, key: 'e' + i,
                a: { x: state.pts[i].x, y: state.pts[i].y }, b: { x: state.pts[j].x, y: state.pts[j].y } };
        } else if (t.closest('.rp-it')) {
            it = findItem(t.closest('.rp-it').dataset.u);
            pick = { wall: null, corner: null };
            select(it.uid);
            drag = { type: 'i', it: it, dx: p.x - it.x, dy: p.y - it.y, key: 'i' };
        } else {
            pick = { wall: null, corner: null };
            select(null);
            return;
        }
        drag.at0 = p;
        drag.moved = false;
        plan.setPointerCapture(e.pointerId);
        e.preventDefault();
    });

    plan.addEventListener('pointermove', function (e) {
        var p, d;
        if (!drag) {
            return;
        }
        p = planPoint(e);
        if (!drag.moved && Math.hypot(p.x - drag.at0.x, p.y - drag.at0.y) < 2 * (box.w / (plan.clientWidth || 600))) {
            return;
        }
        drag.moved = true;
        if (drag.type === 'v') {
            state.pts[drag.i] = alignCorner(drag.i, { x: snap(p.x, e.shiftKey), y: snap(p.y, e.shiftKey) });
        } else if (drag.type === 'e') {
            d = { x: snap(p.x - drag.at.x, e.shiftKey), y: snap(p.y - drag.at.y, e.shiftKey) };
            state.pts[drag.i] = { x: drag.a.x + d.x, y: drag.a.y + d.y };
            state.pts[drag.j] = { x: drag.b.x + d.x, y: drag.b.y + d.y };
        } else {
            moveTo(drag.it, snap(p.x - drag.dx, e.shiftKey), snap(p.y - drag.dy, e.shiftKey));
        }
        render();
    });

    function endDrag(e) {
        var d = drag, now = Date.now();
        if (!d) {
            return;
        }
        drag = null;
        if (d.type === 'v') {
            pick = { wall: null, corner: d.i };
        } else if (d.type === 'e') {
            pick = { wall: d.i, corner: null };
        }
        if (d.moved) {
            if (d.type !== 'i') {
                settle();
            }
            save();
            render();
            return;
        }
        /* Bấm đôi tự xử lý: vì SVG được vẽ lại nên sự kiện dblclick gốc không ổn định */
        if (lastTap.key === d.key && now - lastTap.time < 400) {
            lastTap.key = '';
            if (d.type === 'v') {
                removeCorner(d.i);
            } else if (d.type === 'e') {
                addCorner(d.i, planPoint(e));
            }
            return;
        }
        lastTap = { key: d.key, time: now };
        render();
    }
    plan.addEventListener('pointerup', endDrag);
    plan.addEventListener('pointercancel', function () { drag = null; render(); });

    /* Chia tường thứ i bằng 1 góc mới tại điểm p (mặc định giữa tường);
       góc mới được chọn sẵn để kéo ra ngay */
    function addCorner(i, p) {
        var a = state.pts[i], b = state.pts[(i + 1) % state.pts.length];
        p = p || { x: (a.x + b.x) / 2, y: (a.y + b.y) / 2 };
        state.pts.splice(i + 1, 0, { x: Math.round(p.x), y: Math.round(p.y) });
        pick = { wall: null, corner: i + 1 };
        settle();
        save();
        render();
    }

    function longestWall() {
        var best = 0, len = -1;
        state.pts.forEach(function (a, i) {
            var b = state.pts[(i + 1) % state.pts.length];
            if (Math.hypot(b.x - a.x, b.y - a.y) > len) {
                len = Math.hypot(b.x - a.x, b.y - a.y);
                best = i;
            }
        });
        return best;
    }

    function removeCorner(i) {
        if (state.pts.length <= 3) {
            warn(T.minCorners);
            return;
        }
        state.pts.splice(i, 1);
        pick = { wall: null, corner: null };
        settle();
        save();
        render();
    }

    /* ---------- Khung 3D (CSS 3D) ---------- */
    function face(cls, w, h, tf, it) {
        var bg = it.img ? 'background-image:' + cssUrl(it.img) + ';' : '';
        return '<div class="rp-f ' + cls + (it.img ? '' : ' noimg') + '" style="width:' + w + 'px;height:' + h
            + 'px;transform:' + tf + ';' + bg + '">' + (it.img || cls !== 'f-front' ? '' : '<span>' + esc(it.name) + '</span>')
            + '</div>';
    }

    function render3d() {
        var pts = state.pts, H = state.height;
        var b = bounds(pts);
        var cx = (b.x0 + b.x1) / 2, cz = (b.y0 + b.y1) / 2;
        var fit = Math.min(view.clientWidth, view.clientHeight * 1.4) / (Math.max(b.w, b.h, H) * 1.7);
        var s = fit * cam.zoom;
        var h = [];

        stage.style.transform = 'translate(' + cam.panX + 'px,' + cam.panY + 'px) rotateX(' + (-cam.pitch) + 'deg) rotateY(' + cam.yaw + 'deg) scale3d(' + s + ',' + s + ',' + s + ')';

        h.push('<div class="rp-floor" style="width:' + b.w + 'px;height:' + b.h + 'px;transform:translate3d('
            + (b.x0 - cx) + 'px,' + H / 2 + 'px,' + (b.y0 - cz) + 'px) rotateX(90deg);clip-path:polygon('
            + pts.map(function (p) { return (p.x - b.x0) + 'px ' + (p.y - b.y0) + 'px'; }).join(',') + ')"></div>');

        pts.forEach(function (a0, i) {
            var a = a0, c = pts[(i + 1) % pts.length];
            var dx = c.x - a.x, dz = c.y - a.y;
            var len = Math.hypot(dx, dz);
            var light;
            if (len < 1) {
                return;
            }
            /* Mặt trước của tường phải quay vào trong phòng: sai chiều thì vẽ ngược */
            if (!inside({ x: (a.x + c.x) / 2 - dz / len, y: (a.y + c.y) / 2 + dx / len }, pts)) {
                a = c;
                c = a0;
                dx = -dx;
                dz = -dz;
            }
            light = 84 + Math.round(8 * ((-dz / len) * 0.6 + (dx / len) * 0.8));
            var tf = 'translate3d(' + (a.x - cx) + 'px,' + (-H / 2) + 'px,' + (a.y - cz) + 'px) rotateY('
                + Math.atan2(-dz, dx) + 'rad)';
            h.push('<div class="rp-wall" style="width:' + len + 'px;height:' + H + 'px;transform:' + tf
                + ';background-color:hsl(40,14%,' + light + '%)"></div>');
            h.push('<div class="rp-wall-out" style="width:' + len + 'px;height:' + H + 'px;transform:' + tf
                + ' translateX(' + len + 'px) rotateY(180deg)"></div>');
        });

        state.items.forEach(function (it) {
            var l = it.l, w = it.w, ht = it.h, z = it.z || 0;
            if (z > 0) {
                h.push('<div class="rp-shadow" style="width:' + l + 'px;height:' + w + 'px;transform:translate3d('
                    + (it.x - cx) + 'px,' + (H / 2 - 0.5) + 'px,' + (it.y - cz) + 'px) rotateY(' + (-it.rot)
                    + 'deg) translate3d(' + (-l / 2) + 'px,0,' + (-w / 2) + 'px) rotateX(90deg)"></div>');
            }
            h.push('<div class="rp-box3d' + (it.uid === sel ? ' on' : '') + '" data-u="' + esc(it.uid)
                + '" style="transform:translate3d(' + (it.x - cx) + 'px,' + (H / 2 - z) + 'px,' + (it.y - cz)
                + 'px) rotateY(' + (-it.rot) + 'deg)">'
                + face('f-front', l, ht, 'translate3d(' + (-l / 2) + 'px,' + (-ht) + 'px,' + (w / 2) + 'px)', it)
                + face('f-back', l, ht, 'translate3d(' + (l / 2) + 'px,' + (-ht) + 'px,' + (-w / 2) + 'px) rotateY(180deg)', it)
                + face('f-right', w, ht, 'translate3d(' + (l / 2) + 'px,' + (-ht) + 'px,' + (w / 2) + 'px) rotateY(90deg)', it)
                + face('f-left', w, ht, 'translate3d(' + (-l / 2) + 'px,' + (-ht) + 'px,' + (-w / 2) + 'px) rotateY(-90deg)', it)
                + face('f-top', l, w, 'translate3d(' + (-l / 2) + 'px,' + (-ht) + 'px,' + (-w / 2) + 'px) rotateX(90deg)', it)
                + '</div>');
        });
        stage.innerHTML = h.join('');
    }

    /* Chuột: kéo = xoay; Shift + kéo, chuột phải hoặc chuột giữa = dời khung
       nhìn; cuộn = phóng to / thu nhỏ quanh con trỏ. Cảm ứng: 1 ngón xoay,
       2 ngón dời + phóng to. */
    (function orbit() {
        var ptrs = {};
        var o = null;

        /* Tâm .rp-stage trên màn hình khi chưa dời (left 50%, top 55% trong CSS) */
        function origin() {
            var r = view.getBoundingClientRect();
            return { x: r.left + r.width / 2, y: r.top + r.height * 0.55 };
        }

        /* Phóng f lần giữ nguyên điểm (cx, cy) dưới con trỏ */
        function zoomAt(f, cx, cy) {
            var c = origin();
            var z = Math.max(0.3, Math.min(8, cam.zoom * f));
            f = z / cam.zoom;
            cam.panX = (cx - c.x) - ((cx - c.x) - cam.panX) * f;
            cam.panY = (cy - c.y) - ((cy - c.y) - cam.panY) * f;
            cam.zoom = z;
            render();
        }

        function pair() {
            var p = Object.keys(ptrs).map(function (k) { return ptrs[k]; });
            return {
                x: (p[0].x + p[1].x) / 2, y: (p[0].y + p[1].y) / 2,
                d: Math.hypot(p[0].x - p[1].x, p[0].y - p[1].y) || 1
            };
        }

        view.addEventListener('pointerdown', function (e) {
            ptrs[e.pointerId] = { x: e.clientX, y: e.clientY };
            view.setPointerCapture(e.pointerId);
            if (Object.keys(ptrs).length === 1) {
                o = { x: e.clientX, y: e.clientY, moved: false, target: e.target,
                    pan: e.button === 1 || e.button === 2 || e.shiftKey };
            } else {
                o.moved = true;
                o.pinch = pair();
            }
        });
        view.addEventListener('pointermove', function (e) {
            var dx, dy, p;
            if (!o || !ptrs[e.pointerId]) {
                return;
            }
            ptrs[e.pointerId] = { x: e.clientX, y: e.clientY };
            if (o.pinch && Object.keys(ptrs).length >= 2) {
                p = pair();
                cam.panX += p.x - o.pinch.x;
                cam.panY += p.y - o.pinch.y;
                zoomAt(p.d / o.pinch.d, p.x, p.y);
                o.pinch = p;
                return;
            }
            dx = e.clientX - o.x;
            dy = e.clientY - o.y;
            if (!o.moved && Math.hypot(dx, dy) < 3) {
                return;
            }
            o.moved = true;
            if (o.pan) {
                cam.panX += dx;
                cam.panY += dy;
            } else {
                cam.yaw += dx * 0.4;
                cam.pitch = Math.max(5, Math.min(89, cam.pitch + dy * 0.3));
            }
            o.x = e.clientX;
            o.y = e.clientY;
            render();
        });
        function up(e) {
            var boxEl, k;
            delete ptrs[e.pointerId];
            k = Object.keys(ptrs);
            if (k.length) {
                /* Nhấc 1 ngón sau khi phóng: ngón còn lại xoay tiếp, không giật */
                o.pinch = null;
                o.x = ptrs[k[0]].x;
                o.y = ptrs[k[0]].y;
                return;
            }
            if (o && !o.moved && e.type === 'pointerup') {
                boxEl = o.target.closest('.rp-box3d');
                select(boxEl ? boxEl.dataset.u : null);
            }
            o = null;
        }
        view.addEventListener('pointerup', up);
        view.addEventListener('pointercancel', up);
        view.addEventListener('contextmenu', function (e) { e.preventDefault(); });
        view.addEventListener('wheel', function (e) {
            e.preventDefault();
            zoomAt(Math.exp(-e.deltaY * 0.0015), e.clientX, e.clientY);
        }, { passive: false });
    })();

    $('rpViewReset').addEventListener('click', function () {
        cam = Object.assign({}, VIEW0);
        render();
    });
    $('rpViewTop').addEventListener('click', function () {
        cam.yaw = 0;
        cam.pitch = 89;
        render();
    });

    /* ---------- Cột trái: phòng, đồ đang chọn, danh sách đồ ---------- */
    function renderSide() {
        var b = bounds(state.pts);
        var it = findItem(sel);
        var list = $('rpItems');

        $('rpArea').textContent = T.area.replace('{0}', (area(state.pts) / 10000).toFixed(2));
        $('rpCorners').textContent = T.corners.replace('{0}', state.pts.length);
        $('rpDelCorner').disabled = pick.corner == null || state.pts.length <= 3;
        if (!form.contains(document.activeElement)) {
            inp('length').value = Math.round(b.w);
            inp('width').value = Math.round(b.h);
            inp('height').value = state.height;
        }
        $('rpSel').hidden = !it;
        if (it) {
            $('rpSelName').textContent = it.name + (it.label ? ' · ' + it.label : '');
            $('rpRot').value = it.rot;
            $('rpRotVal').textContent = Math.round(it.rot);
            $('rpZ').max = maxZ(it);
            $('rpZ').value = it.z || 0;
            if (document.activeElement !== $('rpZNum')) {
                $('rpZNum').max = maxZ(it);
                $('rpZNum').value = Math.round(it.z || 0);
            }
        }
        $('rpCount').textContent = state.items.length ? '(' + state.items.length + ')' : '';
        list.innerHTML = state.items.length ? state.items.map(function (x) {
            var out = !inRoom(x, x.x, x.y, x.rot);
            var hit = hitItem(x, x.x, x.y, x.rot, x.z || 0);
            var flags = (x.z > 0 ? ' · ' + esc(T.raised.replace('{0}', Math.round(x.z))) : '')
                + (out ? ' · <em class="rp-out">' + esc(T.outside) + '</em>' : '')
                + (hit ? ' · <em class="rp-out">' + esc(T.overlap) + '</em>' : '')
                + (x.h > state.height ? ' · <em class="rp-out">' + esc(T.tooTall) + '</em>' : '');
            return '<li class="' + (x.uid === sel ? 'on' : '') + '" data-u="' + esc(x.uid) + '">'
                + (x.img ? '<img src="' + esc(x.img) + '" alt="">' : '<span class="rp-noimg"></span>')
                + '<span class="rp-meta"><b>' + esc(x.name) + '</b><span class="small grey">' + esc(dims(x))
                + flags + '</span></span>'
                + '<button type="button" class="rp-ic" data-act="rot" title="' + esc(T.rotate) + '" aria-label="' + esc(T.rotate) + '">⟳</button>'
                + '<button type="button" class="rp-ic" data-act="del" title="' + esc(T.remove) + '" aria-label="' + esc(T.remove) + '">×</button>'
                + '</li>';
        }).join('') : '<li class="rp-empty small grey">' + esc(T.emptyRoom) + '</li>';
    }

    function select(uid) {
        sel = uid;
        render();
    }

    /* Xoay; vướng tường thì tìm chỗ gần nhất xoay được, không có thì giữ nguyên */
    function setRot(it, deg) {
        var old = { x: it.x, y: it.y, rot: it.rot };
        it.rot = ((Math.round(deg) % 360) + 360) % 360;
        if (!fits(it, it.x, it.y, it.rot)) {
            var r = it.rot;
            if (!place(it) || it.rot !== r) {
                it.x = old.x;
                it.y = old.y;
                it.rot = old.rot;
                warn(T.noFit);
            }
        }
        save();
        render();
    }

    function rotate(it, deg) {
        setRot(it, it.rot + deg);
    }

    /* Nâng / hạ; vướng đồ phía trên / dưới thì dừng sát mặt đồ đó */
    function setZ(it, z) {
        var from = it.z || 0, lo = 0, hi = 1, m;
        z = Math.max(0, Math.min(maxZ(it), Math.round(+z || 0)));
        if (fits(it, it.x, it.y, it.rot, z) || !fits(it, it.x, it.y, it.rot, from)) {
            it.z = z;
        } else {
            for (var i = 0; i < 12; i++) {
                m = (lo + hi) / 2;
                if (fits(it, it.x, it.y, it.rot, from + (z - from) * m)) {
                    lo = m;
                } else {
                    hi = m;
                }
            }
            /* Làm tròn về phía đang đi tới để đồ nằm khít trên mặt đồ dưới */
            m = from + (z - from) * lo;
            it.z = [z < from ? Math.ceil(m) : Math.floor(m), Math.round(m * 10) / 10, from].filter(function (v) {
                return fits(it, it.x, it.y, it.rot, v);
            })[0];
        }
        save();
        render();
    }

    function remove(uid) {
        state.items = state.items.filter(function (x) { return x.uid !== uid; });
        if (sel === uid) {
            sel = null;
        }
        save();
        render();
    }

    $('rpItems').addEventListener('click', function (e) {
        var li = e.target.closest('li[data-u]');
        var act = e.target.dataset.act;
        if (!li) {
            return;
        }
        if (act === 'del') {
            remove(li.dataset.u);
        } else if (act === 'rot') {
            rotate(findItem(li.dataset.u), 90);
        } else {
            select(li.dataset.u);
        }
    });

    $('rpRot').addEventListener('input', function () {
        var it = findItem(sel);
        if (it) {
            setRot(it, +this.value);
        }
    });
    $('rpZ').addEventListener('input', function () {
        if (findItem(sel)) {
            setZ(findItem(sel), this.value);
        }
    });
    $('rpZNum').addEventListener('change', function () {
        if (findItem(sel)) {
            setZ(findItem(sel), this.value);
            this.value = findItem(sel).z;
        }
    });
    $('rpRot90').addEventListener('click', function () { rotate(findItem(sel), 90); });
    $('rpDel').addEventListener('click', function () { remove(sel); });

    document.addEventListener('keydown', function (e) {
        var it = findItem(sel);
        var tag = (e.target.tagName || '').toLowerCase();
        var step = e.shiftKey ? 1 : SNAP;
        var moves = { ArrowLeft: [-step, 0], ArrowRight: [step, 0], ArrowUp: [0, -step], ArrowDown: [0, step] };
        if (!it || tag === 'input' || tag === 'textarea' || tag === 'select') {
            return;
        }
        if (e.key === 'Delete' || e.key === 'Backspace') {
            remove(it.uid);
        } else if (e.key === 'r' || e.key === 'R') {
            rotate(it, e.shiftKey ? -15 : 15);
        } else if (moves[e.key]) {
            moveTo(it, it.x + moves[e.key][0], it.y + moves[e.key][1]);
            save();
            render();
        } else if (e.key === 'PageUp' || e.key === 'PageDown') {
            setZ(it, (it.z || 0) + (e.key === 'PageUp' ? step : -step));
        } else if (e.key === 'Escape') {
            select(null);
        } else {
            return;
        }
        e.preventDefault();
    });

    /* Đọc 3 ô kích thước; sai thì null (báo lỗi khi loud = true) */
    function sizeInputs(loud) {
        var l = +inp('length').value, w = +inp('width').value, h = +inp('height').value;
        if (l >= 50 && l <= 5000 && w >= 50 && w <= 5000 && h >= 50 && h <= 1000) {
            return { l: Math.round(l), w: Math.round(w), h: Math.round(h) };
        }
        if (loud) {
            warn(T.badSize);
        }
        return null;
    }

    /* Đổi dài / ngang (khung bao ngoài) và cao mà GIỮ hình dáng phòng: co
       giãn mọi góc và vị trí đồ theo tỉ lệ, rồi dồn đồ cho khỏi lấn nhau */
    function resizeRoom(loud) {
        var v = sizeInputs(loud), b = bounds(state.pts), fx, fy;
        if (!v || (v.l === Math.round(b.w) && v.w === Math.round(b.h) && v.h === state.height)) {
            return;
        }
        fx = v.l / (b.w || 1);
        fy = v.w / (b.h || 1);
        state.pts = state.pts.map(function (p) {
            return { x: Math.round(b.x0 + (p.x - b.x0) * fx), y: Math.round(b.y0 + (p.y - b.y0) * fy) };
        });
        state.items.forEach(function (it) {
            it.x = Math.round(b.x0 + (it.x - b.x0) * fx);
            it.y = Math.round(b.y0 + (it.y - b.y0) * fy);
        });
        state.height = v.h;
        settle();
        save();
        render();
    }

    /* Áp dụng ngay khi gõ (chờ 0.5 giây), không cần Enter */
    form.addEventListener('input', function () {
        clearTimeout(resizeRoom.t);
        resizeRoom.t = setTimeout(function () { resizeRoom(false); }, 500);
    });
    form.addEventListener('change', function () {
        clearTimeout(resizeRoom.t);
        resizeRoom(true);
    });
    form.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            clearTimeout(resizeRoom.t);
            resizeRoom(true);
        }
    });
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        clearTimeout(resizeRoom.t);
        resizeRoom(true);
    });

    /* Thêm góc vào tường đang chọn; đang chọn góc thì vào tường sau góc đó;
       chưa chọn gì thì vào tường dài nhất */
    $('rpAddCorner').addEventListener('click', function () {
        addCorner(pick.wall != null ? pick.wall : pick.corner != null ? pick.corner : longestWall());
    });
    $('rpDelCorner').addEventListener('click', function () {
        if (pick.corner == null) {
            warn(T.pickCorner);
        } else {
            removeCorner(pick.corner);
        }
    });

    $('rpRect').addEventListener('click', function () {
        var v = sizeInputs(true);
        if (v) {
            pick = { wall: null, corner: null };
            state = newRoom(v.l, v.w, v.h);
            settle();
            save();
            render();
        }
    });

    $('rpClear').addEventListener('click', function () {
        if (window.confirm(T.confirmClear)) {
            state = null;
            pick = { wall: null, corner: null };
            state = newRoom(500, 400, 270);
            sel = null;
            save();
            render();
        }
    });

    /* ---------- Tìm sản phẩm ---------- */
    function fetchProducts(append) {
        var seq = ++search.seq;
        var url = T.api + '?q=' + encodeURIComponent(search.q) + '&page=' + search.page;
        fetch(url, { headers: { Accept: 'application/json' } })
            .then(function (r) {
                if (!r.ok) {
                    throw new Error(r.status);
                }
                return r.json();
            })
            .then(function (data) {
                if (seq !== search.seq) {
                    return;
                }
                results = append ? results.concat(data.items) : data.items;
                renderResults();
                $('rpMore').hidden = !data.hasNext;
            })
            .catch(function () {
                if (seq === search.seq) {
                    $('rpResults').innerHTML = '<li class="small grey">' + esc(T.loadError) + '</li>';
                    $('rpMore').hidden = true;
                }
            });
    }

    function size(v) {
        var est = v.length == null || v.width == null || v.height == null;
        return {
            l: v.length || DEF.length, w: v.width || DEF.width, h: v.height || DEF.height, est: est
        };
    }

    function renderResults() {
        var withVariants = results.filter(function (p) { return p.variants.length; });
        $('rpResults').innerHTML = withVariants.length ? withVariants.map(function (p) {
            var i = results.indexOf(p);
            var v0 = size(p.variants[0]);
            return '<li data-i="' + i + '">'
                + (p.img ? '<img src="' + esc(p.img) + '" alt="" loading="lazy">' : '<span class="rp-noimg"></span>')
                + '<span class="rp-meta"><a class="u" href="' + esc(p.url) + '" target="_blank" rel="noopener"><b>'
                + esc(p.name) + '</b></a>'
                + (p.variants.length > 1 ? '<select class="rp-var" aria-label="' + esc(p.name) + '">'
                    + p.variants.map(function (v, k) {
                        return '<option value="' + k + '">' + esc(v.label) + '</option>';
                    }).join('') + '</select>' : '')
                + '<span class="small grey rp-dims">' + esc(dims({ l: v0.l, w: v0.w, h: v0.h, est: v0.est })) + '</span>'
                + (v0.est ? '<span class="small rp-out">' + esc(T.est) + '</span>' : '')
                + '</span><button type="button" class="btn btn-ink rp-sm" data-act="add">' + esc(T.add) + '</button></li>';
        }).join('') : '<li class="small grey">' + esc(T.noResults) + '</li>';
    }

    $('rpResults').addEventListener('change', function (e) {
        var li = e.target.closest('li[data-i]');
        if (li && e.target.classList.contains('rp-var')) {
            li.querySelector('.rp-dims').textContent = dims(size(results[li.dataset.i].variants[e.target.value]));
        }
    });

    $('rpResults').addEventListener('click', function (e) {
        var li = e.target.closest('li[data-i]');
        var p, k, v, s, b, c;
        if (!li || e.target.dataset.act !== 'add') {
            return;
        }
        p = results[li.dataset.i];
        k = li.querySelector('.rp-var') ? +li.querySelector('.rp-var').value : 0;
        v = p.variants[k];
        s = size(v);
        b = bounds(state.pts);
        /* Xếp đồ mới vào chỗ trống gần góc trên-trái nhất để giữa phòng còn rộng */
        c = {
            uid: Date.now().toString(36) + Math.random().toString(36).slice(2, 6),
            vid: v.id, name: p.name, label: v.label, img: p.img, url: p.url,
            l: s.l, w: s.w, h: s.h, est: s.est, z: 0, rot: 0, x: b.x0, y: b.y0
        };
        if (!place(c)) {
            warn(T.noFit);
            return;
        }
        state.items.push(c);
        save();
        select(state.items[state.items.length - 1].uid);
    });

    $('rpQ').addEventListener('input', function () {
        var q = this.value.trim();
        clearTimeout(search.timer);
        search.timer = setTimeout(function () {
            search.q = q;
            search.page = 1;
            fetchProducts(false);
        }, 300);
    });
    $('rpMore').addEventListener('click', function () {
        search.page++;
        fetchProducts(true);
    });

    /* ---------- Khởi động ---------- */
    try {
        localStorage.setItem(KEY + '.test', '1');
        localStorage.removeItem(KEY + '.test');
    } catch (e) {
        warn(T.storageOff);
    }
    settle();
    window.addEventListener('resize', render);
    fetchProducts(false);
    render();
})();
