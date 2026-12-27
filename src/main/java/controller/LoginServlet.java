package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import model.UserDao;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    //用于获取登录用户的信息
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");//从session中取user
        if (user == null) {//如果没有登录user为空直接结束
            user = new User();
            String userJson = new ObjectMapper().writeValueAsString(user);//user对象转Json
            resp.getWriter().write(userJson);
            return;
        }

        user.setPassword("");//脱敏
        String userJson = new ObjectMapper().writeValueAsString(user);//user对象转Json
        resp.getWriter().write(userJson);

    }

    //用于登录
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        if (username.isEmpty() || password.isEmpty()) {
            resp.getWriter().write("username or password is empty");
            return;
        }
        //查询数据库
        UserDao userDao = new UserDao();
        User user = userDao.selectByName(username);
        if (user == null || !user.getPassword().equals(password)) {//未注册的用户名或者密码错误
            resp.getWriter().write("username or password is error");
            return;
        }

        //正常登录
        HttpSession session = req.getSession();
        session.setAttribute("user", user);
        resp.sendRedirect(req.getContextPath() + "/index.jsp");

    }
}
