package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import model.UserDao;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        if (username == null || password == null || confirmPassword == null
                || username.trim().isEmpty() || password.isEmpty()) {
            showError(req,resp,"用户名和密码不能为空");
            return;
        }
        username = username.trim();
        if (!password.equals(confirmPassword)) {
            showError(req,resp,"两次输入的密码不一致");
            return;
        }

        UserDao userDao = new UserDao();
        if (userDao.selectByName(username) != null) {
            showError(req,resp,"用户名已存在，请更换用户名");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        if (!userDao.insert(user)) {
            showError(req,resp,"注册失败，请稍后重试");
            return;
        }
        resp.sendRedirect("blog_login.jsp?registered=1");
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String message) throws ServletException, IOException {
        req.setAttribute("error",message);
        req.getRequestDispatcher("blog_register.jsp").forward(req,resp);
    }
}
