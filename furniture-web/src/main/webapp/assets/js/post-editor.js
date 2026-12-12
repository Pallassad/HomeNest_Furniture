// Trinh soan bai viet Quill (F10): thay o noi dung HTML, tai anh len server.
// Tat JS hoac Quill khong nap duoc thi textarea thuong van dung duoc.
(function () {
	'use strict';
	var box = document.getElementById('postEditor');
	var area = document.getElementById('content');
	var info = document.getElementById('editorStatus');
	if (!box || !area || !window.Quill) {
		return;
	}
	var ctx = box.getAttribute('data-ctx') || '';
	var TYPES = ['image/png', 'image/jpeg', 'image/gif', 'image/webp',
		'image/avif', 'image/bmp', 'image/svg+xml', 'image/heic'];

	function t(key) {
		return box.getAttribute('data-t-' + key.toLowerCase()) || '';
	}

	function say(text) {
		info.textContent = text;
	}

	// Bai cu co bang: Quill khong co bang, mo ra se mat bang.
	if (/<table/i.test(area.value)) {
		say(t('legacyTable'));
		return;
	}

	// Anh luu trong CSDL la /uploads/...; trong o soan can them ctx de hien.
	function withCtx(html) {
		return ctx ? html.replace(/(src|href)="\//g, '$1="' + ctx + '/') : html;
	}

	function withoutCtx(html) {
		return ctx ? html.split('src="' + ctx + '/').join('src="/')
			.split('href="' + ctx + '/').join('href="/') : html;
	}

	function pickImage() {
		var input = document.createElement('input');
		input.type = 'file';
		input.accept = 'image/*';
		input.addEventListener('change', function () {
			if (input.files.length) {
				upload(input.files[0]);
			}
		});
		input.click();
	}

	function upload(file) {
		var range = quill.getSelection(true);
		var index = range ? range.index : quill.getLength();
		var data = new FormData();
		data.append('image', file);
		say(t('uploading'));
		fetch(box.getAttribute('data-upload'), {
			method: 'POST', body: data, credentials: 'same-origin',
			headers: {Accept: 'application/json'}
		}).then(function (resp) {
			// Het phien / loi CSRF tra HTML: coi nhu that bai
			if (!/json/.test(resp.headers.get('Content-Type') || '')) {
				return {ok: false, body: null};
			}
			return resp.json().then(function (body) {
				return {ok: resp.ok, body: body};
			});
		}).then(function (res) {
			if (res.ok && res.body && res.body.url) {
				index = Math.min(index, quill.getLength() - 1);
				quill.insertEmbed(index, 'image', ctx + res.body.url, 'user');
				quill.setSelection(index + 1, 0, 'silent');
				say('');
			} else {
				say(res.body && res.body.error ? res.body.error
					: t('uploadFailed'));
			}
		}).catch(function () {
			say(t('uploadFailed'));
		});
	}

	box.hidden = false;
	area.hidden = true;
	var quill = new Quill(box, {
		theme: 'snow',
		placeholder: t('placeholder'),
		modules: {
			toolbar: {
				container: [[{header: 2}, {header: 3}],
					['bold', 'italic', 'underline'],
					[{list: 'bullet'}, {list: 'ordered'}],
					['blockquote', 'link', 'image'], ['clean']],
				handlers: {image: pickImage}
			},
			uploader: {
				mimetypes: TYPES,
				handler: function (range, files) {
					Array.prototype.forEach.call(files, upload);
				}
			}
		}
	});

	// Chu thich cac nut theo ngon ngu dang chon
	var TITLES = {'.ql-header[value="2"]': 'h2', '.ql-header[value="3"]': 'h3',
		'.ql-bold': 'bold', '.ql-italic': 'italic',
		'.ql-underline': 'underline', '.ql-list[value="bullet"]': 'bullet',
		'.ql-list[value="ordered"]': 'ordered',
		'.ql-blockquote': 'quote', '.ql-link': 'link',
		'.ql-image': 'image', '.ql-clean': 'clean'};
	var toolbar = quill.getModule('toolbar').container;
	Object.keys(TITLES).forEach(function (sel) {
		var btn = toolbar.querySelector(sel);
		if (btn) {
			btn.title = t(TITLES[sel]);
			btn.setAttribute('aria-label', t(TITLES[sel]));
		}
	});

	// Chu trong o nhap link (CSS post-editor.css doc cac thuoc tinh nay)
	var tip = quill.theme.tooltip;
	tip.root.setAttribute('data-visit', t('linkVisit'));
	tip.root.setAttribute('data-enter', t('linkEnter'));
	tip.textbox.setAttribute('data-link', 'https://');
	var action = tip.root.querySelector('a.ql-action');
	action.setAttribute('data-edit', t('linkEdit'));
	action.setAttribute('data-save', t('linkSave'));
	tip.root.querySelector('a.ql-remove')
		.setAttribute('data-remove', t('linkRemove'));

	// Anh dan tu Word (data:, file:) khong dung duoc: bo va bao
	var Delta = Quill.import('delta');
	quill.clipboard.addMatcher('IMG', function (node, delta) {
		var src = node.getAttribute('src') || '';
		if (/^(\/(?!\/)|https:\/\/)/.test(src)) {
			return delta;
		}
		say(t('imageSkipped'));
		return new Delta();
	});

	quill.setContents(quill.clipboard.convert({html: withCtx(area.value)}),
		'silent');

	// Gui HTML qua textarea; server van loc bang HtmlUtil.clean.
	// Khong dung root.innerHTML: Quill 2 xuat li[data-list], bi loc mat.
	area.form.addEventListener('submit', function () {
		var html = withoutCtx(quill.getSemanticHTML())
			.replace(/&nbsp;/g, ' ');
		var filled = quill.getText().trim() !== ''
			|| quill.root.querySelector('img') !== null;
		area.value = filled ? html : '';
	});
})();
