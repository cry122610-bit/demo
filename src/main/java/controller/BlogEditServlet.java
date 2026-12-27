package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Blog;
import model.BlogDao;
import model.User;

import java.io.IOException;

@WebServlet("/editblog")
public class BlogEditServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        User user = getLoginUser(req);
        if (user == null) {
            resp.getWriter().write("当前用户未登录，不能编辑博客");
            return;
        }

        int blogId;
        try {
            blogId = Integer.parseInt(req.getParameter("blogId"));
        } catch (NumberFormatException e) {
            resp.getWriter().write("当前博客Id参数不对");
            return;
        }

        BlogDao blogDao = new BlogDao();
        Blog blog = blogDao.selectOne(blogId);
        if (blog == null) {
            resp.getWriter().write("要编辑的博客不存在");
            return;
        }
        if (user.getUserId() != blog.getUserId()) {
            resp.getWriter().write("当前登录的用户不是作者，没有权限进行编辑");
            return;
        }

        req.setAttribute("blogId",blogId);
        req.getRequestDispatcher("blog_edit.jsp").forward(req,resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        User user = getLoginUser(req);
        if (user == null) {
            resp.getWriter().write("当前用户未登录，不能编辑博客");
            return;
        }

        int blogId;
        try {
            blogId = Integer.parseInt(req.getParameter("blogId"));
        } catch (NumberFormatException e) {
            resp.getWriter().write("当前博客Id参数不对");
            return;
        }
        String title = req.getParameter("title");
        String content = req.getParameter("content");
        if (title == null || content == null || title.trim().isEmpty() || content.trim().isEmpty()) {
            resp.getWriter().write("修改博客失败，标题和正文不能为空");
            return;
        }
        title = title.trim();
        if (title.length() > 50) {
            resp.getWriter().write("修改博客失败，标题不能超过 50 个字符（当前 " + title.length() + " 个）");
            return;
        }
        if (content.length() > 255) {
            resp.getWriter().write("修改博客失败，正文不能超过 255 个字符（当前 " + content.length() + " 个），请缩短后重试");
            return;
        }

        BlogDao blogDao = new BlogDao();
        Blog oldBlog = blogDao.selectOne(blogId);
        if (oldBlog == null) {
            resp.getWriter().write("要编辑的博客不存在");
            return;
        }
        if (user.getUserId() != oldBlog.getUserId()) {
            resp.getWriter().write("当前登录的用户不是作者，没有权限进行编辑");
            return;
        }

        Blog blog = new Blog();
        blog.setBlogId(blogId);
        blog.setTitle(title);
        blog.setContent(content);
        blog.setUserId(user.getUserId());
        String error = blogDao.update(blog);
        if (error != null) {
            resp.getWriter().write("修改博客失败：" + error);
            return;
        }
        resp.sendRedirect("blog_detail.jsp?blogId=" + blogId);
    }

    private User getLoginUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("user");
    }
}
