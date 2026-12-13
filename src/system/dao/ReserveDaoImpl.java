package system.dao;
import system.entity.ReserveRecord;
import system.utils.ReserveFileUtil;
import java.util.List;

/** 预约数据访问实现类 */
public class ReserveDaoImpl implements IReserveDao {
    @Override public List<ReserveRecord> findAllReserves() {
        return ReserveFileUtil.loadReserves();
    }
    @Override public void saveAllReserves(List<ReserveRecord> list) {
        ReserveFileUtil.saveReserves(list);
    }
}