<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>文章列表 - 我的博客</title>
    <link rel="stylesheet" href="css/blog.css">
</head>
<body>
<header class="navbar">
    <div class="navbar-inner">
        <a href="index.jsp" class="logo">我的博客</a>
        <div class="nav-links">
            <a href="index.jsp" class="nav-link">首页</a>
            <a href="blog_list.jsp" class="nav-link primary">文章列表</a>
            <a href="blog_add.jsp" class="nav-link">写博客</a>
            <div class="user-area">
                <div class="card"><h3></h3></div>
                <a href="logout" class="nav-link">退出登录</a>
            </div>
        </div>
    </div>
</header>

<section class="page-banner">
    <h1>全部文章</h1>
    <p>浏览博客系统中的所有文章</p>
</section>

<main class="container">
    <div class="list-header">
        <h2>文章列表</h2>
        <span class="list-count" id="blogCount"></span>
    </div>
    <form class="search-form" id="searchForm">
        <input type="search" id="searchInput" placeholder="搜索文章标题或正文" aria-label="搜索文章">
        <button type="submit" class="btn btn-primary">搜索</button>
        <button type="button" class="btn btn-reset" id="resetSearch">清空</button>
    </form>
    <div class="right"></div>
    <div class="pagination" id="pagination"></div>
</main>

<footer class="footer">© 2026 我的博客 · 基于 Servlet + JSP 构建</footer>

<script src="http://libs.baidu.com/jquery/2.0.0/jquery.min.js"></script>
<script src="js/common.js"></script>
<script src="js/pagination.js"></script>
<script>
    var currentPage = 1;
    var currentKeyword = '';

    // 通过 ajax 分页获取博客列表，并显示在界面上
    function getBlogList(page) {
        if (typeof page === 'number') {
            currentPage = page;
        }
        let rightDiv = document.querySelector('.right');
        rightDiv.innerHTML = '<div class="state-box">正在加载文章...</div>';
        $.ajax({
            type: 'get',
            url: 'blogpage',
            data: {
                page: currentPage,
                keyword: currentKeyword
            },
            success: function(result) {
                let body = result.blogs || [];
                currentPage = result.page;
                rightDiv.innerHTML = '';
                document.getElementById('blogCount').textContent = '共 ' + result.total + ' 篇' + (currentKeyword ? '，关键词：' + currentKeyword : '');
                renderBlogPagination(document.getElementById('pagination'),result,function (nextPage) {
                    getBlogList(nextPage);
                });
                if (body.length === 0) {
                    if (currentKeyword) {
                        rightDiv.innerHTML = '<div class="state-box">没有找到相关文章，请尝试其他关键词。</div>';
                    } else {
                        rightDiv.innerHTML = '<div class="state-box">还没有文章，快去<a href="blog_add.jsp">写一篇</a>吧！</div>';
                    }
                    return;
                }
                for (let blog of body) {
                    let blogDiv = document.createElement('div');
                    blogDiv.className = 'blog';
                    let titleDiv = document.createElement('div');
                    titleDiv.className = 'title';
                    titleDiv.textContent = blog.title;
                    blogDiv.appendChild(titleDiv);
                    let dateDiv = document.createElement('div');
                    dateDiv.className = 'date';
                    dateDiv.textContent = blog.postTime;
                    blogDiv.appendChild(dateDiv);
                    let descDiv = document.createElement('div');
                    descDiv.className = 'desc';
                    descDiv.textContent = blog.content;
                    blogDiv.appendChild(descDiv);
                    let a = document.createElement('a');
                    a.innerHTML = '查看全文 &gt;&gt';
                    a.href = "blog_detail.jsp?blogId=" + blog.blogId;
                    blogDiv.appendChild(a);
                    rightDiv.appendChild(blogDiv);
                }
            },
            error: function() {
                rightDiv.innerHTML = '<div class="state-box">文章加载失败，请刷新页面重试。</div>';
                document.getElementById('blogCount').textContent = '';
                document.getElementById('pagination').innerHTML = '';
            }
        });
    }

    document.getElementById('searchForm').addEventListener('submit',function (event) {
        event.preventDefault();
        currentKeyword = document.getElementById('searchInput').value.trim();
        getBlogList(1);
    });

    document.getElementById('resetSearch').addEventListener('click',function () {
        document.getElementById('searchInput').value = '';
        currentKeyword = '';
        getBlogList(1);
    });

    getBlogList(1);
</script>
</body>
</html>
