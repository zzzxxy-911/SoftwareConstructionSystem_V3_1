package system.service;

import system.entity.CampusResource;
import system.entity.Result;
import system.dao.IResourceDao;
import system.dao.ResourceDaoImpl;
import system.dao.IReserveDao;
import system.dao.ReserveDaoImpl;
import system.exception.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 资源业务逻辑层
 */
public class ResourceService {

    private final IResourceDao resourceDao = new ResourceDaoImpl();
    private final IReserveDao reserveDao = new ReserveDaoImpl();

    /**
     * 新增资源
     */
    public Result<Void> addResource(String name, String type, String location, String desc) {
        if (name == null || name.trim().isEmpty()){
            throw new ParamEmptyException("资源名称不能为空！");
        }

        List<CampusResource> list = resourceDao.findAllResources();
        String id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        list.add(new CampusResource(id, name, type, "AVAILABLE", location, desc));
        resourceDao.saveAllResources(list);
        return Result.success("新增成功，ID：" + id);
    }

    /**
     * 查询所有资源
     */
    public Result<List<CampusResource>> displayAllResources() {
        List<CampusResource> list = resourceDao.findAllResources();
        if (list.isEmpty()) {
            return Result.fail("系统暂无资源。");
        }
        return Result.success("查询成功", list);
    }

    /**
     * 查询可预约资源
     */
    public Result<List<CampusResource>> displayAvailableResources() {
        List<CampusResource> list = resourceDao.findAllResources().stream()
                .filter(r -> "AVAILABLE".equals(r.getStatus()))
                .collect(Collectors.toList());
        if (list.isEmpty()){
            return Result.fail("当前没有可预约的资源。");
        }
        return Result.success("查询成功", list);
    }

    /**
     * 修改资源信息
     */
    public Result<Void> updateResource(String id, String newName, String newStatus) {
        List<CampusResource> list = resourceDao.findAllResources();
        CampusResource target = list.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("找不到该ID对应的资源！"));

        target.setName(newName);
        if (!newStatus.equals("AVAILABLE") && !newStatus.equals("OCCUPIED") && !newStatus.equals("DISABLED")) {
            throw new BusinessException("状态非法！");
        }
        target.setStatus(newStatus);
        resourceDao.saveAllResources(list);
        return Result.success("资源更新成功！");
    }

    /**
     * 删除资源（含预约拦截校验）
     */
    public Result<Void> deleteResource(String id) {
        List<CampusResource> list = resourceDao.findAllResources();
        CampusResource target = list.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("找不到该ID对应的资源！"));

        boolean hasPassed = reserveDao.findAllReserves().stream()
                .filter(r -> r.getResourceId().equals(id))
                .anyMatch(r -> r.getStatus().name().equals("PASS"));

        if (hasPassed){
            throw new BusinessException("存在已通过的预约，禁止删除！");
        }

        list.remove(target);
        resourceDao.saveAllResources(list);
        return Result.success("资源删除成功！");
    }
}