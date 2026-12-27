function renderBlogPagination(container, result, onPageChange) {
    container.innerHTML = '';
    if (!result.totalPages || result.totalPages <= 1) {
        return;
    }

    var previous = document.createElement('button');
    previous.type = 'button';
    previous.className = 'btn page-btn';
    previous.textContent = '上一页';
    previous.disabled = result.page <= 1;
    previous.addEventListener('click', function () {
        onPageChange(result.page - 1);
    });
    container.appendChild(previous);

    var status = document.createElement('span');
    status.className = 'page-status';
    status.textContent = '第 ' + result.page + ' 页 / 共 ' + result.totalPages + ' 页';
    container.appendChild(status);

    var next = document.createElement('button');
    next.type = 'button';
    next.className = 'btn page-btn';
    next.textContent = '下一页';
    next.disabled = result.page >= result.totalPages;
    next.addEventListener('click', function () {
        onPageChange(result.page + 1);
    });
    container.appendChild(next);
}
