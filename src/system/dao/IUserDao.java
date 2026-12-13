package system.dao;
import system.entity.User;
import java.util.List;

/** 用户数据访问接口 */
public interface IUserDao {
    List<User> findAllUsers();
    void saveUser(User user);
}
