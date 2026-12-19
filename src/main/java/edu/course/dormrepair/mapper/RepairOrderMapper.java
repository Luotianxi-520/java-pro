package edu.course.dormrepair.mapper;

import edu.course.dormrepair.model.RepairOrder;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface RepairOrderMapper {
    @Insert("""
            INSERT INTO repair_orders (student_id, building, room, description)
            VALUES (#{studentId}, #{building}, #{room}, #{description})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RepairOrder order);

    @Select("SELECT * FROM repair_orders WHERE id = #{id}")
    RepairOrder findById(long id);

    @Select("SELECT * FROM repair_orders WHERE student_id = #{studentId} ORDER BY id DESC")
    List<RepairOrder> findByStudent(long studentId);

    @Select("""
            SELECT * FROM repair_orders
            WHERE status = 'PENDING' AND worker_id IS NULL ORDER BY id
            """)
    List<RepairOrder> findPending();

    @Select("SELECT * FROM repair_orders WHERE worker_id = #{workerId} ORDER BY id DESC")
    List<RepairOrder> findByWorker(long workerId);

    @Update("""
            UPDATE repair_orders
            SET status = 'IN_PROGRESS', worker_id = #{workerId}, accepted_at = CURRENT_TIMESTAMP(6)
            WHERE id = #{id} AND status = 'PENDING' AND worker_id IS NULL
            """)
    int accept(@Param("id") long id, @Param("workerId") long workerId);

    @Update("""
            UPDATE repair_orders
            SET status = 'COMPLETED', repair_result = #{result}, completed_at = CURRENT_TIMESTAMP(6)
            WHERE id = #{id} AND status = 'IN_PROGRESS' AND worker_id = #{workerId}
              AND CHAR_LENGTH(TRIM(#{result})) > 0
            """)
    int complete(@Param("id") long id, @Param("workerId") long workerId,
                 @Param("result") String result);
}
