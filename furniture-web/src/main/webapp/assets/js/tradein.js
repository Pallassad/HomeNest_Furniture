// Thu cũ đổi mới (F13 - Phạm Nhựt Gia Huy): ẩn hiện nơi nhận, xem trước ảnh, khóa nút gửi, chép mã, hiện giá theo khung.
(function () {
	'use strict';

	var form = document.querySelector('[data-ti-form]');
	if (form) {
		var places = form.querySelectorAll('[data-ti-place]');
		var radios = form.querySelectorAll('[data-ti-method]');
		var files = form.querySelector('[data-ti-files]');
		var names = form.querySelector('[data-ti-names]');
		var button = form.querySelector('[data-ti-submit]');
		var showPlace = function () {
			var method = form.querySelector('[data-ti-method]:checked');
			places.forEach(function (p) {
				p.hidden = !method || p.getAttribute('data-ti-place') !== method.value;
			});
		};
		radios.forEach(function (r) { r.addEventListener('change', showPlace); });
		showPlace();
		files.addEventListener('change', function () {
			var list = Array.prototype.map.call(files.files, function (f) { return f.name; });
			names.textContent = list.join(', ');
			files.setCustomValidity(list.length > Number(form.getAttribute('data-max'))
				? form.getAttribute('data-too-many') : '');
			files.reportValidity();
		});
		form.addEventListener('submit', function () {
			// Gửi có gọi AI nên chạy lâu: khóa nút để khách không bấm lần 2
			window.setTimeout(function () {
				button.disabled = true;
				button.textContent = form.getAttribute('data-sending');
			}, 0);
		});
	}

	document.querySelectorAll('[data-ti-copy]').forEach(function (b) {
		b.addEventListener('click', function () {
			if (navigator.clipboard) {
				navigator.clipboard.writeText(b.getAttribute('data-ti-copy')).then(function () {
					b.textContent = b.getAttribute('data-copied');
				});
			}
		});
	});

	var offer = document.querySelector('[data-ti-offer]');
	if (offer) {
		var type = offer.querySelector('[data-ti-type]');
		var grade = offer.querySelector('[data-ti-grade]');
		var out = offer.querySelector('[data-ti-price]');
		var show = function () {
			var opt = type.options[type.selectedIndex];
			var price = opt && grade.value ? opt.getAttribute('data-price-' + grade.value.toLowerCase()) : null;
			out.textContent = price === null ? '—' : Number(price).toLocaleString('vi-VN') + ' ₫';
		};
		type.addEventListener('change', show);
		grade.addEventListener('change', show);
		show();
	}
}());
