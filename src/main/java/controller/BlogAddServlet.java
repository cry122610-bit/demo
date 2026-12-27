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

@WebServlet("/addblog")
public class BlogAddServlet extends HttpServlet {
    //通过这个方法实现发布博客
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //读取请求中的标题和正文，构造 blog 对象，并插入数据库。最后跳转到博客列表页
        HttpSession session = req.getSession(false);
        if (session == null) {
            //说明当前用户未登录，无法提交
            writeError(resp, "当前用户未登录，不能提交博客");
            return;
        }
        //为了避免中文出现乱码：必须指定好请求按照哪种编码来解析
        req.setCharacterEncoding("UTF-8");
        String title = req.getParameter("title");
        String content = req.getParameter("content");
        //判断获取到的数据
        if (title == null || content == null || title.trim().isEmpty() || content.trim().isEmpty()) {
            //直接告诉客户端，请求参数不对
            writeError(resp, "提交博客失败，标题和正文不能为空");
            return;
        }
        title = title.trim();
        // 数据库当前字段限制：title varchar(50)，content varchar(255)
        if (title.length() > 50) {
            writeError(resp, "提交博客失败，标题不能超过 50 个字符（当前 " + title.length() + " 个）");
            return;
        }
        if (content.length() > 255) {
            writeError(resp, "提交博客失败，正文不能超过 255 个字符（当前 " + content.length() + " 个），请缩短后重试");
            return;
        }

        //数据正常，构造blog 对象，进行插入数据库
        Blog blog = new Blog();
        blog.setTitle(title);
        blog.setContent(content);
        //这里还需要插入博客作者的 id，而这个id 存放在session 中，因此再使用 session 来获取 user属性中的 userId
        User user =(User)session.getAttribute("user");
        if (user == null) {
            //说明当前用户未登录，不能提交博客。
            writeError(resp, "当前用户未登录，不能提交博客");
            return;
        }
        blog.setUserId(user.getUserId());

        //将 blog 对象插入数据库
        BlogDao blogDao = new BlogDao();
        String error = blogDao.insert(blog);
        if (error != null) {
            writeError(resp, "发布博客失败：" + error);
            return;
        }

        //发布完成，重定向到博客列表页
        resp.sendRedirect("index.jsp");
    }

    private void writeError(HttpServletResponse resp, String message) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write(message);
    }
}
