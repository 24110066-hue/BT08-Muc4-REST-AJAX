'use strict';

window.CatalogApi = (() => {
    const base = document.body.dataset.api;

    function ajax(options) {
        return new Promise((resolve, reject) => {
            $.ajax(options).done(resolve).fail((xhr) => {
                const payload = xhr.responseJSON;
                const message = payload?.errors?.[0]?.message || payload?.message ||
                    (xhr.status === 0 ? 'Không kết nối được với máy chủ.' : 'Yêu cầu thất bại (HTTP ' + xhr.status + ').');
                reject(new Error(message));
            });
        });
    }

    function endpoint(resource, id) {
        return base + '/' + resource + (id == null ? '' : '/' + encodeURIComponent(id));
    }

    return {
        categories() {
            return ajax({ url: endpoint('category'), dataType: 'json' });
        },
        search(resource, keyword, page, size) {
            return ajax({ url: endpoint(resource) + '/search', data: { keyword, page, size }, dataType: 'json' });
        },
        detail(resource, id) {
            return ajax({ url: endpoint(resource, id), dataType: 'json' });
        },
        save(resource, id, input, file) {
            const options = { url: endpoint(resource, id), method: id == null ? 'POST' : 'PUT', dataType: 'json' };
            if (file) {
                const parts = new FormData();
                parts.append('data', new Blob([JSON.stringify(input)], { type: 'application/json' }));
                parts.append(resource === 'product' ? 'imageFile' : 'icon', file);
                return ajax({ ...options, data: parts, processData: false, contentType: false });
            }
            return ajax({ ...options, data: JSON.stringify(input), contentType: 'application/json' });
        },
        remove(resource, id) {
            return ajax({ url: endpoint(resource, id), method: 'DELETE' });
        }
    };
})();
