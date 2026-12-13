package system.ui;

import system.entity.Result;
import system.entity.User;
import system.exception.BusinessException;
import system.service.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * 任务 10 V3.1 视图展示层
 * 职责：只负责输入输出与调用 Service 层，绝不涉及 Dao 和业务校验
 */
public class SystemMain {

    private final static Scanner scanner = new Scanner(System.in);

    // 只依赖 Service 层接口/实现
    private final static UserService userService = new UserService();
    private final static ResourceService resourceService = new ResourceService();
    private final static ReserveService reserveService = new ReserveService();

    private static User currentUser = null;

    public static void main(String[] args) {
        boolean isRunning = true;
        while (isRunning) {
            try {
                if (currentUser == null) {
                    isRunning = displayGuestMenu();
                } else if ("admin".equals(currentUser.getRole())) {
                    displayAdminMenu();
                } else {
                    displayStudentMenu();
                }
            } catch (BusinessException e) {
                // 统一捕获业务异常并展示给用户
                System.out.println("【操作提示】" + e.getMessage());
            } catch (Exception e) {
                System.out.println("【系统错误】系统异常！");
            }
        }
        scanner.close();
    }

    /**
     * 显示游客菜单
     */
    private static boolean displayGuestMenu() {
        System.out.println("\n=== 校园资源系统 ===");
        System.out.println("1. 登录  2. 注册  3. 退出");
        System.out.print("请输入：");
        String choice = scanner.nextLine();
        Result<?> result;

        switch (choice) {
            case "1":
                System.out.print("账号："); String u = scanner.nextLine();
                System.out.print("密码："); String p = scanner.nextLine();
                result = userService.executeLogin(u, p);
                if (result.isSuccess()) {
                    currentUser = (User) result.getData();
                }
                break;
            case "2":
                System.out.print("账号："); String ru = scanner.nextLine();
                System.out.print("密码："); String rp = scanner.nextLine();
                System.out.print("角色(admin/student)："); String rr = scanner.nextLine();
                result = userService.executeRegister(ru, rp, rr);
                break;
            case "3":
                System.out.println("退出。");
                return false;
            default:
                System.out.println("无效！");
                return true;
        }
        displayResult(result);
        return true;
    }

    /**
     * 显示管理员菜单
     */
    private static void displayAdminMenu() {
        System.out.println("\n--- 管理员菜单 ---");
        System.out.println("1. 新增资源  2. 查询资源  3. 修改资源  4. 删除资源");
        System.out.println("5. 查看全部预约  6. 审核预约  7. 条件查询预约  8. 注销");
        System.out.print("请输入：");
        String choice = scanner.nextLine();
        Result<?> result;

        switch (choice) {
            case "1":
                System.out.print("名称："); String n = scanner.nextLine();
                System.out.print("类型："); String t = scanner.nextLine();
                System.out.print("位置："); String l = scanner.nextLine();
                System.out.print("描述："); String d = scanner.nextLine();
                result = resourceService.addResource(n, t, l, d);
                break;
            case "2":
                result = resourceService.displayAllResources();
                break;
            case "3":
                System.out.print("资源ID："); String uid = scanner.nextLine();
                System.out.print("新名称："); String nn = scanner.nextLine();
                System.out.print("新状态："); String ns = scanner.nextLine();
                result = resourceService.updateResource(uid, nn, ns);
                break;
            case "4":
                System.out.print("资源ID："); String did = scanner.nextLine();
                result = resourceService.deleteResource(did);
                break;
            case "5":
                result = reserveService.getAllReserves();
                break;
            case "6":
                System.out.print("预约单号："); String rid = scanner.nextLine();
                System.out.print("1.通过  2.驳回："); String act = scanner.nextLine();
                result = reserveService.auditReserve(rid, "1".equals(act));
                break;
            case "7":
                System.out.print("申请人(回车忽略)："); String su = scanner.nextLine();
                System.out.print("状态(回车忽略)："); String ss = scanner.nextLine();
                result = reserveService.searchReserves(su, ss);
                break;
            case "8":
                currentUser = null;
                System.out.println("注销成功。");
                return;
            default:
                System.out.println("无效！");
                return;
        }
        displayResult(result);
    }

    /**
     * 显示学生菜单
     */
    private static void displayStudentMenu() {
        System.out.println("\n--- 学生菜单 ---");
        System.out.println("1. 查可预约资源  2. 提交预约  3. 查我的预约  4. 取消预约  5. 注销");
        System.out.print("请输入：");
        String choice = scanner.nextLine();
        Result<?> result;

        switch (choice) {
            case "1":
                result = resourceService.displayAvailableResources();
                break;
            case "2":
                System.out.print("资源ID："); String rid = scanner.nextLine();
                System.out.print("开始时间(yyyy-MM-dd HH:mm)："); String st = scanner.nextLine();
                System.out.print("结束时间(yyyy-MM-dd HH:mm)："); String et = scanner.nextLine();
                System.out.print("备注："); String rk = scanner.nextLine();
                // UI层负责处理输入格式
                result = reserveService.submitReserve(rid, currentUser.getUsername(),
                        parseDateTime(st), parseDateTime(et), rk);
                break;
            case "3":
                result = reserveService.getMyReserves(currentUser.getUsername());
                break;
            case "4":
                System.out.print("预约单号："); String cid = scanner.nextLine();
                result = reserveService.cancelReserve(cid, currentUser.getUsername());
                break;
            case "5":
                currentUser = null;
                System.out.println("注销成功。");
                return;
            default:
                System.out.println("无效！");
                return;
        }
        displayResult(result);
    }

    /**
     * 统一展示 Result 结果
     */
    private static void displayResult(Result<?> result) {
        if (result.isSuccess()) {
            System.out.println("【成功】" + result.getMsg());
            if (result.getData() instanceof List) {
                for (Object obj : (List<?>) result.getData()) System.out.println(obj);
            } else if (result.getData() != null) {
                System.out.println(result.getData());
            }
        } else {
            System.out.println("【失败】" + result.getMsg());
        }
    }

    /**
     * 解析时间字符串（UI层转换格式）
     */
    private static LocalDateTime parseDateTime(String timeStr) {
        try {
            return LocalDateTime.parse(timeStr.replace(" ", "T"));
        } catch (Exception e) {
            throw new BusinessException("时间格式错误，请使用 yyyy-MM-dd HH:mm");
        }
    }
}