package model;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户类 的基本操作
 * 这里实现的博客系统，不涉及用户的注册和注销操作。因此只有在数据库中进行查找的相关操作。
 * （1）根据 用户ID 查找用户信息（用于博客详情页，可以根据 用户ID 来查询作者的名字，并进行显示）
 * （2）根据 用户名 查找用户信息（用于登录页面）
 *
 * User: WangWZ
 * Date: 2023-05-07
 * Time: 19:05
 */
public class UserDao {
    //1.根据 用户ID 查找用户信息（用于博客详情页，可以根据 用户ID 来查询作者的名字，并进行显示）
    public User selectById(int userId) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DBUtil.getConnection();
            String sql = "select * from users where userId = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1,userId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                User user = new User();
                user.setUserId(resultSet.getInt("userId"));
                user.setUsername(resultSet.getString("username"));
                user.setPassword(resultSet.getString("password"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
        return null;
    }

    //2.根据 用户名 查找用户信息（用于登录页面）
    public User selectByName(String username) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DBUtil.getConnection();
            String sql = "select * from users where username = ?";
            statement = connection.prepareStatement(sql);
            statement.setString(1,username);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                User user = new User();
                user.setUserId(resultSet.getInt("userId"));
                user.setUsername(resultSet.getString("username"));
                user.setPassword(resultSet.getString("password"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
        return null;
    }

    //3.注册新用户：返回 null 表示成功，否则返回具体的失败原因
    public String insert(User user) {
        Connection connection = null;
        PreparedStatement idStatement = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DBUtil.getConnection();
            // users.userId 在数据库中不是自增列，直接插入 null 会报错，这里先查出下一个可用的 userId
            idStatement = connection.prepareStatement("select coalesce(max(userId), 0) + 1 from users");
            resultSet = idStatement.executeQuery();
            int nextUserId = 1;
            if (resultSet.next()) {
                nextUserId = resultSet.getInt(1);
            }
            resultSet.close();
            resultSet = null;
            idStatement.close();
            idStatement = null;

            String sql = "insert into users (userId, username, password) values(?,?,?)";
            statement = connection.prepareStatement(sql);
            statement.setInt(1,nextUserId);
            statement.setString(2,user.getUsername());
            statement.setString(3,user.getPassword());
            int rows = statement.executeUpdate();
            if (rows == 1) {
                return null;
            }
            return "写入用户表失败，影响行数：" + rows;
        } catch (SQLException e) {
            e.printStackTrace();
            return e.getMessage();
        } finally {
            DBUtil.close(connection,statement,resultSet);
        }
    }
}