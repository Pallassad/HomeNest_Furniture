// Chon san pham gan vao bai viet (F10): go ten -> goi y -> bam de them the.
(function () {
	'use strict';
	var box = document.getElementById('postProducts');
	if (!box) {
		return;
	}
	var input = document.getElementById('productSearch');
	var results = box.querySelector('.pick-results');
	var list = box.querySelector('.pick-list');
	var max = parseInt(box.dataset.max, 10);
	var timer = null;
	var seq = 0;

	function ids() {
		return Array.prototype.map.call(
			list.querySelectorAll('input[name="productIds"]'),
			function (el) { return el.value; });
	}

	function money(v) {
		return Number(v).toLocaleString('vi-VN') + ' \u20ab';
	}

	function thumb(item) {
		if (!item.img) {
			return null;
		}
		var img = document.createElement('img');
		img.src = item.img;
		img.alt = '';
		return img;
	}

	function close() {
		results.hidden = true;
		results.textContent = '';
	}

	function add(item) {
		var id = String(item.id);
		if (ids().indexOf(id) >= 0) {
			return;
		}
		if (ids().length >= max) {
			input.setCustomValidity(box.dataset.limit);
			input.reportValidity();
			input.setCustomValidity('');
			return;
		}
		var li = document.createElement('li');
		var hidden = document.createElement('input');
		var name = document.createElement('span');
		var btn = document.createElement('button');
		var img = thumb(item);
		li.className = 'pick-chip';
		hidden.type = 'hidden';
		hidden.name = 'productIds';
		hidden.value = id;
		name.textContent = item.name;
		btn.type = 'button';
		btn.textContent = '\u00d7';
		btn.setAttribute('aria-label', box.dataset.remove);
		li.appendChild(hidden);
		if (img) {
			li.appendChild(img);
		}
		li.appendChild(name);
		li.appendChild(btn);
		list.appendChild(li);
		close();
		input.value = '';
	}

	function render(items) {
		results.textContent = '';
		var picked = ids();
		if (!items.length) {
			var none = document.createElement('li');
			none.className = 'pick-none';
			none.textContent = box.dataset.empty;
			results.appendChild(none);
		}
		items.forEach(function (item) {
			var li = document.createElement('li');
			var name = document.createElement('span');
			var price = document.createElement('small');
			var img = thumb(item);
			li.tabIndex = 0;
			if (picked.indexOf(String(item.id)) >= 0) {
				li.setAttribute('aria-selected', 'true');
			}
			if (img) {
				li.appendChild(img);
			}
			name.textContent = item.name;
			price.textContent = money(item.price);
			li.appendChild(name);
			li.appendChild(price);
			li.addEventListener('click', function () { add(item); });
			li.addEventListener('keydown', function (e) {
				if (e.key === 'Enter') {
					e.preventDefault();
					add(item);
				}
			});
			results.appendChild(li);
		});
		results.hidden = false;
	}

	function search() {
		var q = input.value.trim();
		var mine = ++seq;
		if (!q) {
			close();
			return;
		}
		fetch(box.dataset.url + '?q=' + encodeURIComponent(q),
			{ credentials: 'same-origin' })
			.then(function (r) { return r.json(); })
			.then(function (data) {
				if (mine === seq) {
					render(data.items);
				}
			})
			.catch(function () {});
	}

	input.addEventListener('input', function () {
		clearTimeout(timer);
		timer = setTimeout(search, 300);
	});
	input.addEventListener('keydown', function (e) {
		if (e.key === 'Enter') {
			e.preventDefault();
		} else if (e.key === 'Escape') {
			close();
		}
	});
	list.addEventListener('click', function (e) {
		var btn = e.target.closest('button');
		if (btn) {
			btn.closest('li').remove();
		}
	});
	document.addEventListener('click', function (e) {
		if (!box.contains(e.target)) {
			close();
		}
	});
}());
