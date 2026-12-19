package edu.course.dormrepair.mapper;

import edu.course.dormrepair.model.OrderStatus;
import edu.course.dormrepair.model.RepairLog;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface RepairLogMapper {
    @Insert("""
            INSERT INTO repair_logs (order_id, operator_id, old_status, new_status)
            VALUES (#{orderId}, #{operatorId}, #{oldStatus}, #{newStatus})
            """)
    int insert(@Param("orderId") long orderId, @Param("operatorId") long operatorId,
               @Param("oldStatus") OrderStatus oldStatus, @Param("newStatus") OrderStatus newStatus);

    @Select("""
            SELECT id, order_id, operator_id, old_status, new_status, operated_at
            FROM repair_logs WHERE order_id = #{orderId} ORDER BY id
            """)
    List<RepairLog> findByOrder(long orderId);
}
