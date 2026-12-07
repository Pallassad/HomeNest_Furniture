/* Vòng quay may mắn (/events, 07/12).
   Vẽ vòng quay bằng SVG từ <ol class="lw-data"> của mỗi thẻ. Bấm Quay: gửi POST /events/spin,
   server chọn ô trúng (theo tỉ lệ) và lưu lại; JS chỉ quay hình tới đúng ô đó rồi hiện mã.
   Hiệu ứng: đèn viền nháy (nhanh hơn khi quay), kim nảy + tiếng "tách" mỗi lần qua 1 ô,
   ô trúng sáng nhấp nháy, pháo giấy + tiếng chuông khi trúng mã.
   Không xét prefers-reduced-motion: Windows tắt "Animation effects" là Chrome báo reduce, vòng quay
   sẽ nhảy thẳng tới kết quả, mất ý nghĩa của trò chơi. */
(function () {
    'use strict';
    var root = document.getElementById('lw');
    if (!root) { return; }
    var L = root.dataset;
    var COLORS = ['#e9b949', '#2f5a4b', '#f1cfc4', '#d9573b', '#a9c8e3', '#5b3a4a', '#cfe1d2', '#dcd6ea'];
    var DARK = ['#2f5a4b', '#d9573b', '#5b3a4a'];
    var NS = 'http://www.w3.org/2000/svg';
    var BULBS = 18;
    var SPIN_MS = 5500;
    var unlimited = L.unlimited === 'true';
    var audio = null;

    /* ---------- Vẽ ---------- */

    /* Góc tính theo chiều kim đồng hồ, 0 độ = đỉnh (chỗ kim chỉ). */
    function pt(deg, r) {
        var a = deg * Math.PI / 180;
        return (r * Math.sin(a)).toFixed(2) + ' ' + (-r * Math.cos(a)).toFixed(2);
    }

    function el(name, attrs, text) {
        var e = document.createElementNS(NS, name);
        Object.keys(attrs).forEach(function (k) { e.setAttribute(k, attrs[k]); });
        if (text) { e.textContent = text; }
        return e;
    }

    /* Viền + đèn đứng yên, chỉ nhóm rotor (các ô + chữ) quay. */
    function draw(svg, items) {
        var seg = 360 / items.length;
        var rotor = el('g', { 'class': 'lw-rotor' });
        var paths = [];
        var i;
        svg.appendChild(el('circle', { r: 99, fill: '#141414' }));
        items.forEach(function (it, idx) {
            var a0 = idx * seg, a1 = a0 + seg, mid = a0 + seg / 2;
            var color = COLORS[idx % COLORS.length];
            var label = it.label.length > 15 ? it.label.slice(0, 14) + '…' : it.label;
            var path = el('path', {
                d: 'M0 0 L' + pt(a0, 86) + ' A86 86 0 ' + (seg > 180 ? 1 : 0) + ' 1 ' + pt(a1, 86) + ' Z',
                fill: color, stroke: '#fff', 'stroke-width': 1, 'class': 'lw-slice'
            });
            paths.push(path);
            rotor.appendChild(path);
            rotor.appendChild(el('text', {
                transform: 'rotate(' + (mid - 90) + ') translate(50 0)',
                'text-anchor': 'middle', 'dominant-baseline': 'middle',
                fill: DARK.indexOf(color) >= 0 ? '#fff' : '#141414'
            }, label));
        });
        svg.appendChild(rotor);
        svg.appendChild(el('circle', { r: 86.5, fill: 'none', stroke: '#e9b949', 'stroke-width': 1.5 }));
        for (i = 0; i < BULBS; i++) {
            var p = pt(i * 360 / BULBS, 92.5).split(' ');
            svg.appendChild(el('circle', { cx: p[0], cy: p[1], r: 2.6, 'class': 'lw-bulb' + (i % 2 ? ' odd' : '') }));
        }
        svg.appendChild(el('circle', { r: 15, fill: '#141414', stroke: '#e9b949', 'stroke-width': 2.5 }));
        svg.appendChild(el('circle', { r: 5, fill: '#e9b949' }));
        return { seg: seg, rotor: rotor, paths: paths };
    }

    /* ---------- Âm thanh (tạo bằng Web Audio, không cần file) ---------- */

    function beep(freq, start, dur, type, vol) {
        var o = audio.createOscillator();
        var g = audio.createGain();
        var t = audio.currentTime + start;
        o.type = type;
        o.frequency.value = freq;
        g.gain.setValueAtTime(vol, t);
        g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
        o.connect(g).connect(audio.destination);
        o.start(t);
        o.stop(t + dur);
    }

    function sound(kind) {
        if (!audio) { return; }
        if (kind === 'tick') {
            beep(1500, 0, 0.03, 'square', 0.03);
        } else if (kind === 'win') {
            [523, 659, 784, 1047].forEach(function (f, i) { beep(f, i * 0.11, 0.35, 'triangle', 0.12); });
        } else {
            beep(392, 0, 0.25, 'sine', 0.1);
            beep(330, 0.22, 0.4, 'sine', 0.1);
        }
    }

    /* ---------- Pháo giấy ---------- */

    function confetti() {
        var cv = document.createElement('canvas');
        var ctx = cv.getContext('2d');
        var parts = [];
        var start = performance.now();
        var i;
        cv.className = 'lw-confetti';
        cv.width = window.innerWidth;
        cv.height = window.innerHeight;
        document.body.appendChild(cv);
        for (i = 0; i < 180; i++) {
            parts.push({
                x: cv.width / 2 + (Math.random() - 0.5) * 120, y: cv.height * 0.35,
                vx: (Math.random() - 0.5) * 16, vy: -Math.random() * 15 - 4,
                w: 6 + Math.random() * 6, h: 4 + Math.random() * 4,
                r: Math.random() * 6, vr: (Math.random() - 0.5) * 0.4,
                c: COLORS[i % COLORS.length]
            });
        }
        (function frame(now) {
            var t = now - start;
            ctx.clearRect(0, 0, cv.width, cv.height);
            ctx.globalAlpha = Math.max(0, 1 - t / 3200);
            parts.forEach(function (p) {
                p.vy += 0.35;
                p.vx *= 0.99;
                p.x += p.vx;
                p.y += p.vy;
                p.r += p.vr;
                ctx.save();
                ctx.translate(p.x, p.y);
                ctx.rotate(p.r);
                ctx.fillStyle = p.c;
                ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
                ctx.restore();
            });
            if (t < 3200) {
                requestAnimationFrame(frame);
            } else {
                cv.remove();
            }
        })(start);
    }

    /* ---------- Kết quả ---------- */

    function span(cls, text) {
        var s = document.createElement('span');
        s.className = cls;
        s.textContent = text;
        return s;
    }

    function showResult(box, d) {
        var b = document.createElement('b');
        var copy;
        box.textContent = '';
        box.hidden = false;
        box.classList.remove('pop');
        void box.offsetWidth;
        box.classList.add('pop');
        if (!d.code) {
            b.textContent = L.lost;
            box.appendChild(b);
            return;
        }
        b.textContent = L.won.replace('{0}', d.label);
        copy = document.createElement('button');
        copy.type = 'button';
        copy.className = 'lw-copy';
        copy.textContent = L.copy;
        copy.addEventListener('click', function () {
            if (navigator.clipboard) {
                navigator.clipboard.writeText(d.code).then(function () { copy.textContent = L.copied; });
            }
        });
        box.append(b,
            span('grey small', L.yourCode + (d.description ? ' · ' + d.description : '')
                + ' · ' + L.until.replace('{0}', d.end)),
            span('lw-code', d.code), copy);
    }

    /* Ghi vào bảng Phần thưởng của tôi, khỏi phải tải lại trang. Lượt mới thay dòng cũ của cùng
       sự kiện (khớp với server khi đang cho quay không giới hạn). */
    function addMine(card, d) {
        var body = document.getElementById('lwMine');
        var none = body.querySelector('.lw-none');
        var old = body.querySelector('tr[data-event="' + card.dataset.event + '"]');
        var tr = document.createElement('tr');
        var now = new Date();
        var pad = function (n) { return (n < 10 ? '0' : '') + n; };
        if (none) { none.remove(); }
        if (old) { old.remove(); }
        tr.dataset.event = card.dataset.event;
        tr.className = 'lw-new';
        [card.dataset.title, d.label, d.code || '—',
            pad(now.getDate()) + '/' + pad(now.getMonth() + 1) + '/' + now.getFullYear()
            + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes())].forEach(function (v) {
            var td = document.createElement('td');
            td.textContent = v;
            tr.appendChild(td);
        });
        body.prepend(tr);
    }

    /* ---------- Quay ---------- */

    /* Góc đang quay của rotor (0–360), đọc từ ma trận CSS giữa lúc chuyển động. */
    function currentAngle(node) {
        var m = getComputedStyle(node).transform;
        var v;
        if (!m || m === 'none') { return 0; }
        v = m.match(/matrix\(([^)]+)\)/)[1].split(',').map(parseFloat);
        return (Math.atan2(v[1], v[0]) * 180 / Math.PI + 360) % 360;
    }

    /* Kim nảy + tiếng tách mỗi khi 1 ô mới đi qua đỉnh. */
    function watchTicks(card, wheel, pointer) {
        var last = -1;
        var running = true;
        (function loop() {
            var under = Math.floor(((360 - currentAngle(wheel.rotor)) % 360) / wheel.seg);
            if (!running) { return; }
            if (under !== last) {
                if (last >= 0) {
                    pointer.classList.remove('tick');
                    void pointer.offsetWidth;
                    pointer.classList.add('tick');
                    sound('tick');
                }
                last = under;
            }
            requestAnimationFrame(loop);
        })();
        return function () { running = false; };
    }

    document.querySelectorAll('.lw-card').forEach(function (card) {
        var items = Array.prototype.map.call(card.querySelectorAll('.lw-data li'), function (li) {
            return { id: li.dataset.id, label: li.dataset.label };
        });
        var wheel = draw(card.querySelector('.lw-svg'), items);
        var pointer = card.querySelector('.lw-pointer');
        var btn = card.querySelector('[data-spin]');
        var box = card.querySelector('.lw-result');
        var rot = 0;
        if (!btn) { return; }

        function finish(d, idx) {
            card.classList.remove('is-spinning');
            wheel.paths[idx].classList.add('lw-win');
            showResult(box, d);
            addMine(card, d);
            if (d.code) {
                card.classList.add('is-won');
                sound('win');
                confetti();
            } else {
                sound('lost');
            }
            if (unlimited) {
                btn.disabled = false;
                btn.textContent = L.again;
            } else {
                btn.textContent = L.spun;
            }
        }

        btn.addEventListener('click', function () {
            var label = btn.textContent;
            if (!audio && (window.AudioContext || window.webkitAudioContext)) {
                audio = new (window.AudioContext || window.webkitAudioContext)();
            }
            btn.disabled = true;
            btn.textContent = L.spinning;
            box.hidden = true;
            card.classList.remove('is-won');
            wheel.paths.forEach(function (p) { p.classList.remove('lw-win'); });
            fetch(L.api, {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: new URLSearchParams({ _csrf: L.csrf, eventId: card.dataset.event })
            }).then(function (r) { return r.json(); }).then(function (d) {
                var idx, stop, timer;
                var ended = false;
                if (!d.ok) {
                    box.hidden = false;
                    box.textContent = d.message;
                    btn.textContent = label;
                    return;
                }
                idx = items.findIndex(function (it) { return String(it.id) === String(d.prizeId); });
                /* Cộng dồn góc để lần quay sau vẫn quay tiếp chiều kim đồng hồ; 7 vòng rồi dừng ở ô trúng,
                   lệch ngẫu nhiên trong ô cho tự nhiên. */
                rot = rot - (rot % 360) + 360 * 7 + (360 - (idx * wheel.seg + wheel.seg / 2))
                    + (Math.random() - 0.5) * wheel.seg * 0.6;
                card.classList.add('is-spinning');
                stop = watchTicks(card, wheel, pointer);
                /* Kết thúc đúng 1 lần: khi transform quay xong, hoặc hết giờ dự phòng (tab bị ẩn thì
                   trình duyệt có thể không báo transitionend). */
                function end(e) {
                    if (ended || (e && (e.target !== wheel.rotor || e.propertyName !== 'transform'))) { return; }
                    ended = true;
                    clearTimeout(timer);
                    wheel.rotor.removeEventListener('transitionend', end);
                    stop();
                    finish(d, idx);
                }
                wheel.rotor.addEventListener('transitionend', end);
                timer = setTimeout(end, SPIN_MS + 500);
                wheel.rotor.style.transition = 'transform ' + SPIN_MS + 'ms cubic-bezier(.12,.78,.16,1)';
                void wheel.rotor.getBoundingClientRect();
                wheel.rotor.style.transform = 'rotate(' + rot + 'deg)';
            }).catch(function () {
                box.hidden = false;
                box.textContent = L.error;
                btn.textContent = label;
            });
        });
    });
})();
