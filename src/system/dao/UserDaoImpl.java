package system.dao;
import system.entity.User;
import system.utils.FileUtil;
import java.util.List;

/** 用户数据访问实现类 */
public class UserDaoImpl implements IUserDao {
    @Override public List<User> findAllUsers() {
        return FileUtil.loadUsers();
    }
    @Override public void saveUser(User user) {
        FileUtil.saveUser(user);
    }
}