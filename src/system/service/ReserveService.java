package system.service;

import system.entity.*;
import system.dao.*;
import system.exception.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 预约业务逻辑层（核心复杂业务）
 */
public class ReserveService {

    private final IReserveDao reserveDao = new ReserveDaoImpl();
    private final IResourceDao resourceDao = new ResourceDaoImpl();

    /**
     * 提交预约申请（含时间冲突校验、状态联动）
     */
    public Result<Void> submitReserve(String resourceId, String username,
                                      LocalDateTime start, LocalDateTime end, String remark) {
        // 1. 校验资源状态
        List<CampusResource> resList = resourceDao.findAllResources();
        CampusResource resource = resList.stream()
                .filter(r -> r.getId().equals(resourceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("资源不存在！"));

        if (!"AVAILABLE".equals(resource.getStatus())) {
            throw new BusinessException("该资源当前不可预约！");
        }
        // 2. 校验时间合法性
        if (start.isAfter(end)) {
            throw new BusinessException("开始时间不能晚于结束时间！");
        }
        if (end.isBefore(LocalDateTime.now())) {
            throw new BusinessException("结束时间不能早于当前时间！");
        }

        // 3. 校验时间重叠冲突
        List<ReserveRecord> records = reserveDao.findAllReserves();
        boolean hasConflict = records.stream()
                .filter(r -> r.getResourceId().equals(resourceId))
                .filter(r -> r.getStatus() == ReserveStatus.PASS)
                .anyMatch(r -> start.isBefore(r.getReserveEndTime()) && r.getReserveStartTime().isBefore(end));

        if (hasConflict) {
            throw new BusinessException("预约失败：该时间段已被占用！");
        }

        // 4. 创建并保存预约记录
        String recordId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        records.add(new ReserveRecord(recordId, resourceId, username, LocalDateTime.now(), start, end, ReserveStatus.PENDING, remark));
        reserveDao.saveAllReserves(records);
        return Result.success("预约申请已提交！单号：" + recordId);
    }

    /**
     * 获取当前学生的预约列表
     */
    public Result<List<ReserveRecord>> getMyReserves(String username) {
        List<ReserveRecord> list = reserveDao.findAllReserves().stream()
                .filter(r -> r.getApplicantUsername().equals(username))
                .collect(Collectors.toList());
        if (list.isEmpty()){
            return Result.fail("暂无预约记录。");
        }
        return Result.success("查询成功", list);
    }

    /**
     * 取消预约（含状态联动）
     */
    public Result<Void> cancelReserve(String recordId, String username) {
        List<ReserveRecord> records = reserveDao.findAllReserves();
        ReserveRecord record = records.stream()
                .filter(r -> r.getRecordId().equals(recordId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("找不到该预约记录！"));

        // 权限与状态校验
        if (!record.getApplicantUsername().equals(username)) {
            throw new PermissionDeniedException("无权取消他人预约！");
        }
        if (record.getStatus() != ReserveStatus.PENDING && record.getStatus() != ReserveStatus.PASS) {
            throw new BusinessException("当前状态不可取消！");
        }

        // 联动逻辑：若已通过，释放资源
        if (record.getStatus() == ReserveStatus.PASS) {
            List<CampusResource> resList = resourceDao.findAllResources();
            resList.stream().filter(r -> r.getId().equals(record.getResourceId()))
                    .findFirst().ifPresent(r -> r.setStatus("AVAILABLE"));
            resourceDao.saveAllResources(resList);
        }

        record.setStatus(ReserveStatus.CANCEL);
        reserveDao.saveAllReserves(records);
        return Result.success("预约已取消！");
    }

    /**
     * 审核预约（含状态联动）
     */
    public Result<Void> auditReserve(String recordId, boolean isPass) {
        List<ReserveRecord> records = reserveDao.findAllReserves();
        ReserveRecord record = records.stream()
                .filter(r -> r.getRecordId().equals(recordId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("找不到该预约记录！"));

        if (record.getStatus() != ReserveStatus.PENDING){
            throw new BusinessException("该预约已被处理！");
        }

        if (isPass) {
            record.setStatus(ReserveStatus.PASS);
            // 联动逻辑：通过则占用资源
            List<CampusResource> resList = resourceDao.findAllResources();
            resList.stream().filter(r -> r.getId().equals(record.getResourceId()))
                    .findFirst().ifPresent(r -> r.setStatus("OCCUPIED"));
            resourceDao.saveAllResources(resList);
        } else {
            record.setStatus(ReserveStatus.REJECT);
        }
        reserveDao.saveAllReserves(records);
        return Result.success("审核完成！");
    }

    public Result<List<ReserveRecord>> getAllReserves() {
        List<ReserveRecord> list = reserveDao.findAllReserves();
        if (list.isEmpty()) {
            return Result.fail("系统暂无预约记录。");
        }
        return Result.success("查询成功", list);
    }

    public Result<List<ReserveRecord>> searchReserves(String username, String status) {
        List<ReserveRecord> list = reserveDao.findAllReserves().stream()
                .filter(r -> username.trim().isEmpty() || r.getApplicantUsername().contains(username))
                .filter(r -> status.trim().isEmpty() || r.getStatus().name().equals(status))
                .collect(Collectors.toList());
        if (list.isEmpty()) {
            return Result.fail("未找到匹配的预约记录。");
        }
        return Result.success("查询成功", list);
    }
}
