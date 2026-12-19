package edu.course.dormrepair;

import edu.course.dormrepair.mapper.RepairLogMapper;
import edu.course.dormrepair.mapper.RepairOrderMapper;
import edu.course.dormrepair.mapper.UserMapper;
import edu.course.dormrepair.model.RepairLog;
import edu.course.dormrepair.model.RepairOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static edu.course.dormrepair.model.OrderStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "REPAIR_DB_USER", matches = ".+")
class RepairMapperTest {
    @Autowired UserMapper users;
    @Autowired RepairOrderMapper orders;
    @Autowired RepairLogMapper logs;
    @Autowired JdbcTemplate jdbc;

    private long studentA, studentB, workerA, workerB;

    @BeforeEach
    void loadDemoAccounts() {
        studentA = account("student_a", "STUDENT");
        studentB = account("student_b", "STUDENT");
        workerA = account("worker_a", "WORKER");
        workerB = account("worker_b", "WORKER");
    }

    private long account(String name, String role) {
        var user = users.findByUsername(name);
        assertThat(user).isNotNull();
        assertThat(user.username()).isEqualTo(name);
        assertThat(user.role()).isEqualTo(role);
        return user.id();
    }

    private long submit(long studentId) {
        var order = new RepairOrder();
        order.setStudentId(studentId);
        order.setBuilding("3 栋");
        order.setRoom("402");
        order.setDescription("水龙头漏水");
        assertThat(orders.insert(order)).isOne();
        assertThat(order.getId()).isPositive();
        assertThat(logs.insert(order.getId(), studentId, null, PENDING)).isOne();
        return order.getId();
    }

    @Test
    void readsGeneratedOrderAndSeparatesStudents() {
        long a = submit(studentA);
        long b = submit(studentB);
        var order = orders.findById(a);
        assertThat(order.getId()).isEqualTo(a);
        assertThat(order.getStudentId()).isEqualTo(studentA);
        assertThat(order.getBuilding()).isEqualTo("3 栋");
        assertThat(order.getRoom()).isEqualTo("402");
        assertThat(order.getDescription()).isEqualTo("水龙头漏水");
        assertThat(order.getStatus()).isEqualTo(PENDING);
        assertThat(order.getCreatedAt()).isNotNull();
        assertThat(order.getWorkerId()).isNull();
        assertThat(order.getAcceptedAt()).isNull();
        assertThat(order.getCompletedAt()).isNull();
        assertThat(order.getRepairResult()).isNull();
        assertThat(orders.findByStudent(studentA)).extracting(RepairOrder::getId).contains(a).doesNotContain(b);
        assertThat(orders.findByStudent(studentB)).extracting(RepairOrder::getId).contains(b).doesNotContain(a);
        assertThat(orders.findPending()).extracting(RepairOrder::getId).contains(a, b);
        assertThat(logs.findByOrder(a)).singleElement().satisfies(log -> {
            assertThat(log.orderId()).isEqualTo(a);
            assertThat(log.operatorId()).isEqualTo(studentA);
            assertThat(log.oldStatus()).isNull();
            assertThat(log.newStatus()).isEqualTo(PENDING);
            assertThat(log.operatedAt()).isNotNull();
        });
    }

    @Test
    void onlyFirstWorkerCanAcceptAndCompleteOnce() {
        long id = submit(studentA);
        assertThat(orders.complete(id, workerA, "提前完工")).isZero();
        assertThat(orders.accept(id, workerA)).isOne();
        assertThat(logs.insert(id, workerA, PENDING, IN_PROGRESS)).isOne();
        assertThat(orders.accept(id, workerB)).isZero();
        assertThat(orders.findPending()).extracting(RepairOrder::getId).doesNotContain(id);
        assertThat(orders.findByWorker(workerA)).extracting(RepairOrder::getId).contains(id);
        assertThat(orders.findByWorker(workerB)).extracting(RepairOrder::getId).doesNotContain(id);
        var accepted = orders.findById(id);
        assertThat(accepted.getStatus()).isEqualTo(IN_PROGRESS);
        assertThat(accepted.getWorkerId()).isEqualTo(workerA);
        assertThat(accepted.getAcceptedAt()).isNotNull();
        assertThat(orders.complete(id, workerB, "他人完工")).isZero();
        assertThat(orders.complete(id, workerA, "   ")).isZero();
        assertThat(orders.complete(id, workerA, "已更换垫片")).isOne();
        assertThat(logs.insert(id, workerA, IN_PROGRESS, COMPLETED)).isOne();
        assertThat(orders.complete(id, workerA, "重复完工")).isZero();
        var completed = orders.findById(id);
        assertThat(completed.getStatus()).isEqualTo(COMPLETED);
        assertThat(completed.getRepairResult()).isEqualTo("已更换垫片");
        assertThat(completed.getCompletedAt()).isNotNull();
        assertThat(logs.findByOrder(id)).extracting(RepairLog::newStatus)
                .containsExactly(PENDING, IN_PROGRESS, COMPLETED);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM repair_orders
                WHERE id = ? AND worker_id = ? AND status = 'COMPLETED' AND repair_result = ?
                """, Integer.class, id, workerA, "已更换垫片")).isOne();
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM repair_logs WHERE order_id = ? AND operator_id = ?
                AND old_status = 'PENDING' AND new_status = 'IN_PROGRESS'
                """, Integer.class, id, workerA)).isOne();
    }
}
