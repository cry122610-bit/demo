<%--
  Created by IntelliJ IDEA.
  User: Administrator
  Date: 2026/12/26
  Time: 19:30
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>登录</title>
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
        <form action="login" method="post">
            <div class="login-dialog">
                <h3>登录</h3>
                <% if ("1".equals(request.getParameter("registered"))) { %>
                <div class="form-success">注册成功，请使用新账号登录</div>
                <% } %>
                <div class="row">
                    <span>用户名</span>
                    <input type="text" id="username" name="username" placeholder="请输入用户名">
                </div>
                <div class="row">
                    <span>密码</span>
                    <input type="password" id="password" name="password" placeholder="请输入密码">
                </div>
                <div class="row">
                    <input type="submit" id="submit" value="登录">
                </div>
                <div class="login-switch">还没有账号？<a href="blog_register.jsp">立即注册</a></div>
            </div>
        </form>
    </div>
</div>
<footer class="footer">
    @Copyright 2026 我的博客
</footer>
</body>
</html>
