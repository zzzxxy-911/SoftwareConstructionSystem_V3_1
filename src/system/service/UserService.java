package system.service;

import system.entity.Result;
import system.entity.User;
import system.dao.IUserDao;
import system.dao.UserDaoImpl;
import system.exception.*;

import java.util.List;

/**
 * 用户业务逻辑层
 * 依赖倒置原则：依赖 IUserDao 接口
 */
public class UserService {

    private final IUserDao userDao = new UserDaoImpl();

    /**
     * 执行登录校验
     */
    public Result<User> executeLogin(String username, String password) {
        List<User> userList = userDao.findAllUsers();

        User targetUser = userList.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElseThrow(() -> new UserNotExistsException("用户不存在！"));

        if (!targetUser.getPassword().equals(password)) {
            throw new WrongPasswordException("密码错误！");
        }
        return Result.success("登录成功！欢迎，" + targetUser.getUsername(), targetUser);
    }

    /**
     * 执行注册校验
     */
    public Result<Void> executeRegister(String username, String password, String role) {
        if (username == null || username.trim().isEmpty()) {
            throw new ParamEmptyException("账号不能为空！");
        }
        if (password == null || password.length() < 6) {
            throw new ParamEmptyException("密码不能少于6位！");
        }

        List<User> userList = userDao.findAllUsers();
        boolean exists = userList.stream().anyMatch(u -> u.getUsername().equals(username));
        if (exists) {
            throw new UserExistsException("账号已存在！");
        }

        User newUser = new User(username, password, role);
        userDao.saveUser(newUser);
        return Result.success("注册成功！请登录。");
    }
}