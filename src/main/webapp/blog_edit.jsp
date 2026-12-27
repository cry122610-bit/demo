<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>编辑博客 - 我的博客</title>
    <link rel="stylesheet" href="editor.md-master/css/editormd.css">
    <link rel="stylesheet" href="css/blog.css">
</head>
<body>
<header class="navbar">
    <div class="navbar-inner">
        <a href="index.jsp" class="logo">我的博客</a>
        <div class="nav-links">
            <a href="index.jsp" class="nav-link">首页</a>
            <a href="blog_list.jsp" class="nav-link">文章列表</a>
            <a href="blog_add.jsp" class="nav-link">写博客</a>
            <div class="user-area">
                <a href="logout" class="nav-link">退出登录</a>
            </div>
        </div>
    </div>
</header>

<main class="add-page">
    <div class="blog-edit-container">
        <form action="editblog" method="post" style="height: 100%;">
            <input type="hidden" name="blogId" id="blogId" value="<%= request.getAttribute("blogId") %>">
            <div class="title">
                <input type="text" placeholder="在此处输入标题" name="title" id="title" required>
                <input type="submit" value="保存修改" id="submit" disabled>
            </div>
            <div id="editor">
                <textarea name="content" style="display: none;"></textarea>
            </div>
        </form>
    </div>
</main>

<footer class="footer">© 2026 我的博客 · 基于 Servlet + JSP 构建</footer>

<script src="http://libs.baidu.com/jquery/2.0.0/jquery.min.js"></script>
<script src="editor.md-master/editormd.js"></script>
<script>
    var editor = editormd("editor", {
        width: "100%",
        height: "calc(100vh - 280px)",
        markdown: "",
        path: "editor.md-master/lib/",
        saveHTMLToTextarea: true
    });

    // editor.md 同步 textarea 有延迟，提交前再手动同步一次，避免刚输入完就提交导致正文为空
    document.querySelector('form').addEventListener('submit', function () {
        document.querySelector('textarea[name="content"]').value = editor.getMarkdown();
    });

    var blogId = document.getElementById('blogId').value;
    fetch('blog?blogId=' + encodeURIComponent(blogId), { credentials: 'same-origin' })
        .then(function (res) { return res.json(); })
        .then(function (blog) {
            if (!blog) {
                throw new Error('博客不存在');
            }
            document.getElementById('title').value = blog.title || '';
            editor.setValue(blog.content || '');
            document.getElementById('submit').disabled = false;
        })
        .catch(function () {
            alert('博客内容加载失败，请返回后重试');
        });
</script>
</body>
</html>
