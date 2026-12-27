<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册 - 我的博客</title>
    <link rel="stylesheet" href="css/blog.css">
</head>
<body>
<header class="navbar">
    <div class="navbar-inner">
        <a href="index.jsp" class="logo">我的博客</a>
        <div class="nav-links">
            <a href="index.jsp" class="nav-link">首页</a>
            <a href="blog_list.jsp" class="nav-link">文章列表</a>
        </div>
    </div>
</header>
<div class="login-wrapper">
    <div class="login-container">
        <form action="register" method="post">
            <div class="login-dialog">
                <h3>注册账号</h3>
                <% if (request.getAttribute("error") != null) { %>
                <div class="form-error"><%= request.getAttribute("error") %></div>
                <% } %>
                <div class="row">
                    <span>用户名</span>
                    <input type="text" name="username" placeholder="请输入用户名" required>
                </div>
                <div class="row">
                    <span>密码</span>
                    <input type="password" name="password" placeholder="请输入密码" required>
                </div>
                <div class="row">
                    <span>确认密码</span>
                    <input type="password" name="confirmPassword" placeholder="请再次输入密码" required>
                </div>
                <div class="row">
                    <input type="submit" value="注册">
                </div>
                <div class="login-switch">已有账号？<a href="blog_login.jsp">返回登录</a></div>
            </div>
        </form>
    </div>
</div>
<footer class="footer">@Copyright 2026 我的博客</footer>
</body>
</html>
