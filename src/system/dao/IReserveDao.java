package system.dao;
import system.entity.ReserveRecord;
import java.util.List;

/** 预约数据访问接口 */
public interface IReserveDao {
    List<ReserveRecord> findAllReserves();
    void saveAllReserves(List<ReserveRecord> list);
}
