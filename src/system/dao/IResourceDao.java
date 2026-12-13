package system.dao;
import system.entity.CampusResource;
import java.util.List;

/** 资源数据访问接口 */
public interface IResourceDao {
    List<CampusResource> findAllResources();
    void saveAllResources(List<CampusResource> list);
}