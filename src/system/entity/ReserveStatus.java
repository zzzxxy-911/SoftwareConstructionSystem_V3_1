package system.entity;

/**
 * 预约状态枚举
 */
public enum ReserveStatus {
    PENDING, // 待审核
    PASS,    // 已通过
    REJECT,  // 已驳回
    CANCEL   // 已取消
}