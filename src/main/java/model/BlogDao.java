package model;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 这个类用于封装 博客表 的基本操作（没有改的操作）
 * （1）往博客表里插入博客
 * （2）从博客表里，根据 博客ID 删除博客
 * （3）查询所有的博客（用于博客列表页）
 * （4）根据 博客ID 查询博客内容（用于博客详情页）
 *
 * 每个方法都要实现 JDBC 基本代码
 * （1）和数据库建立连接
 * （2）构造 SQL 语句
 * （3）执行 SQL 语句
 * （4）关闭连接，释放资源
 * User: WangWZ
 * Date: 2023-05-07
 * Time: 17:34
 */
public class BlogDao {
    //1、往 博客表 里插入一个博客：返回 null 表示成功，否则返回具体的失败原因
    public String insert(Blog blog) {
        Connection connection = null;
        PreparedStatement idStatement = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            //1.和数据库建立连接
            connection = DBUtil.getConnection();
            // blog.blogId 在数据库中不是自增列，且表中 postTime 列在 userId 之前，
            // 所以不能使用 values(null,?,?,?,now())，这里显式指定列名并手动生成主键
            idStatement = connection.prepareStatement("select coalesce(max(blogId), 0) + 1 from blog");
            resultSet = idStatement.executeQuery();
            int nextBlogId = 1;
            if (resultSet.next()) {
                nextBlogId = resultSet.getInt(1);
            }
            resultSet.close();
            resultSet = null;
            idStatement.close();
            idStatement = null;

            //2.构造 SQL
            String sql = "insert into blog (blogId, title, content, postTime, userId) values(?,?,?,now(),?)";
            statement = connection.prepareStatement(sql);
            statement.setInt(1,nextBlogId);
            statement.setString(2,blog.getTitle());
            statement.setString(3,blog.getContent());
            statement.setInt(4,blog.getUserId());
            //3.执行 SQL
            int rows = statement.executeUpdate();
            if (rows == 1) {
                return null;
            }
            return "写入博客表失败，影响行数：" + rows;
        } catch (SQLException e) {
            e.printStackTrace();
            return e.getMessage();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
    }

    //2、从 博客表 中，根据 博客ID 删除博客
    public void delete(int blogId) {
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DBUtil.getConnection();
            String sql = "delete from blog where blogId = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1,blogId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(connection,statement,null);
        }
    }

    //3、修改博客标题和正文，只允许修改当前作者自己的博客：返回 null 表示成功，否则返回具体的失败原因
    public String update(Blog blog) {
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DBUtil.getConnection();
            String sql = "update blog set title = ?, content = ? where blogId = ? and userId = ?";
            statement = connection.prepareStatement(sql);
            statement.setString(1,blog.getTitle());
            statement.setString(2,blog.getContent());
            statement.setInt(3,blog.getBlogId());
            statement.setInt(4,blog.getUserId());
            int rows = statement.executeUpdate();
            if (rows == 1) {
                return null;
            }
            return "博客不存在或没有权限修改";
        } catch (SQLException e) {
            e.printStackTrace();
            return e.getMessage();
        } finally {
            DBUtil.close(connection,statement,null);
        }
    }

    //4、查询所有博客（用于博客列表页，注意这里不一定会获取到完整的正文）
    public List<Blog> selectAll() {
        List<Blog> blogs = new ArrayList<Blog>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DBUtil.getConnection();
            String sql = "select * from blog order by postTime desc";
            statement = connection.prepareStatement(sql);
            resultSet = statement.executeQuery();
            while(resultSet.next()) {
                Blog blog = new Blog();
                blog.setBlogId(resultSet.getInt("blogId"));
                blog.setTitle(resultSet.getString("title"));

                //获取博客内容的时候要进行截取
                //自定义只显示前 50 行
//                blog.setContent(resultSet.getString("content"));
                String content = resultSet.getString("content");
                if(content.length() > 50) {
                    content = content.substring(0,50) + ".....";
                }
                blog.setContent(content);

                blog.setUserId(resultSet.getInt("userId"));
                blog.setPostTime(resultSet.getTimestamp("postTime"));
                blogs.add(blog);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
        return blogs;
    }

    //5、按标题或正文搜索博客，并分页查询博客摘要
    public List<Blog> selectPage(String keyword, int page, int pageSize) {
        List<Blog> blogs = new ArrayList<Blog>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        try {
            connection = DBUtil.getConnection();
            String sql = "select * from blog";
            if (hasKeyword) {
                sql += " where title like ? or content like ?";
            }
            sql += " order by postTime desc, blogId desc limit ?,?";
            statement = connection.prepareStatement(sql);
            int parameterIndex = 1;
            if (hasKeyword) {
                String pattern = "%" + keyword + "%";
                statement.setString(parameterIndex++,pattern);
                statement.setString(parameterIndex++,pattern);
            }
            statement.setInt(parameterIndex++,(page - 1) * pageSize);
            statement.setInt(parameterIndex,pageSize);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Blog blog = new Blog();
                blog.setBlogId(resultSet.getInt("blogId"));
                blog.setTitle(resultSet.getString("title"));
                String content = resultSet.getString("content");
                if (content != null && content.length() > 50) {
                    content = content.substring(0,50) + ".....";
                }
                blog.setContent(content);
                blog.setUserId(resultSet.getInt("userId"));
                blog.setPostTime(resultSet.getTimestamp("postTime"));
                blogs.add(blog);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
        return blogs;
    }

    //6、查询符合搜索条件的博客总数
    public int count(String keyword) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        try {
            connection = DBUtil.getConnection();
            String sql = "select count(*) from blog";
            if (hasKeyword) {
                sql += " where title like ? or content like ?";
            }
            statement = connection.prepareStatement(sql);
            if (hasKeyword) {
                String pattern = "%" + keyword + "%";
                statement.setString(1,pattern);
                statement.setString(2,pattern);
            }
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
        return 0;
    }

    //7、根据 博客ID 查询到博客内容（用于博客详情页）
    public Blog selectOne(int blogId) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DBUtil.getConnection();
            String sql = "select * from blog where blogId = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1,blogId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                Blog blog = new Blog();
                blog.setBlogId(resultSet.getInt("blogId"));
                blog.setTitle(resultSet.getString("title"));
                blog.setContent(resultSet.getString("content"));
                blog.setUserId(resultSet.getInt("userId"));
                blog.setPostTime(resultSet.getTimestamp("postTime"));
                return blog;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
        return null;
    }

}