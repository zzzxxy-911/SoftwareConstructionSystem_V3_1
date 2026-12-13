package system.dao;
import system.entity.CampusResource;
import system.utils.ResourceFileUtil;
import java.util.List;

/** 资源数据访问实现类 */
public class ResourceDaoImpl implements IResourceDao {
    @Override public List<CampusResource> findAllResources() {
        return ResourceFileUtil.loadResources();
    }
    @Override public void saveAllResources(List<CampusResource> list) {
        ResourceFileUtil.saveResources(list);
    }
}
