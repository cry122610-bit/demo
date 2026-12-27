package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Blog;
import model.BlogDao;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/blogpage")
public class BlogPageServlet extends HttpServlet {
    private static final int PAGE_SIZE = 5;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        String keyword = req.getParameter("keyword");
        keyword = keyword == null ? "" : keyword.trim();

        int page = 1;
        try {
            page = Integer.parseInt(req.getParameter("page"));
        } catch (NumberFormatException ignored) {
            // 页码缺失或格式不正确时显示第一页
        }
        if (page < 1) {
            page = 1;
        }

        BlogDao blogDao = new BlogDao();
        int total = blogDao.count(keyword);
        int totalPages = (total + PAGE_SIZE - 1) / PAGE_SIZE;
        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }
        List<Blog> blogs = blogDao.selectPage(keyword,page,PAGE_SIZE);

        Map<String,Object> result = new LinkedHashMap<String,Object>();
        result.put("blogs",blogs);
        result.put("total",total);
        result.put("page",page);
        result.put("pageSize",PAGE_SIZE);
        result.put("totalPages",totalPages);
        result.put("keyword",keyword);
        resp.getWriter().write(new ObjectMapper().writeValueAsString(result));
    }
}
