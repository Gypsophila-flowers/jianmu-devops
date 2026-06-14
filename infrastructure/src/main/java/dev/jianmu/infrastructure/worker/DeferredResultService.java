package dev.jianmu.infrastructure.worker;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 异步延迟结果服务
 * <p>
 * 属于 infrastructure 模块 worker 子包，管理 Worker 的长轮询和任务监控 DeferredResult。
 * 支持 Worker 拉取任务和监控任务终止两种异步模式。
 * </p>
 *
 * @author Daihw
 */
@Service
public class DeferredResultService {

    /** Worker 拉取任务的超时时间，默认 30 分钟 */
    private final static Long pullTimeout = 1000L * 60 * 30;
    /** Worker 监控任务终止的超时时间，默认 1 分钟 */
    private final static Long watchTimeout = 1000L * 60;

    /** WorkerID 到拉取任务延迟结果列表的映射 */
    private final Map<String, List<DeferredResult<ResponseEntity<?>>>> pullDeferredResults = new ConcurrentHashMap<>();
    /** WorkerID 到（业务ID到监控延迟结果）映射的映射 */
    private final Map<String, Map<String, DeferredResult<ResponseEntity<?>>>> watchDeferredResults = new ConcurrentHashMap<>();

    /**
     * 创建拉取任务的 DeferredResult
     *
     * @param workerId WorkerID
     * @return 异步延迟结果
     */
    public DeferredResult<ResponseEntity<?>> newPullDeferredResult(String workerId) {
        var deferredResult = new DeferredResult<ResponseEntity<?>>(pullTimeout, null);
        this.pullDeferredResults.putIfAbsent(workerId, new CopyOnWriteArrayList<>());
        this.pullDeferredResults.get(workerId).add(deferredResult);

        deferredResult.onError(Throwable -> deferredResult.setResult(ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body("error")));
        deferredResult.onTimeout(() -> deferredResult.setErrorResult(ResponseEntity.status(HttpStatus.NO_CONTENT).body("timeout")));
        deferredResult.onCompletion(() -> this.pullDeferredResults.get(workerId).remove(deferredResult));
        return deferredResult;
    }

    /**
     * 清除指定 Worker 的所有拉取延迟结果
     *
     * @param workerId WorkerID
     */
    public void clearWorker(String workerId) {
        var list = this.pullDeferredResults.get(workerId);
        if (list == null || list.isEmpty()) {
            return;
        }
        list.forEach(deferredResult -> deferredResult.setResult(ResponseEntity.status(HttpStatus.NO_CONTENT).body("retry")));
        this.pullDeferredResults.remove(workerId);
    }

    /**
     * 判断是否存在指定 Worker 和业务ID的监控延迟结果
     *
     * @param workerId   WorkerID
     * @param businessId 业务ID
     * @return 是否存在监控延迟结果
     */
    public boolean existWatchDeferredResult(String workerId, String businessId) {
        if (!this.watchDeferredResults.containsKey(workerId)) {
            return false;
        }
        return this.watchDeferredResults.get(workerId).containsKey(businessId);
    }

    /**
     * 创建获取终止任务的 DeferredResult
     *
     * @param workerId   WorkerID
     * @param businessId 业务ID
     * @return 异步延迟结果
     */
    public DeferredResult<ResponseEntity<?>> newWatchDeferredResult(String workerId, String businessId) {
        var deferredResult = new DeferredResult<ResponseEntity<?>>(watchTimeout, null);
        this.watchDeferredResults.putIfAbsent(workerId, new ConcurrentHashMap<>());
        this.watchDeferredResults.get(workerId).put(businessId, deferredResult);

        deferredResult.onError(Throwable -> deferredResult.setResult(ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body("error")));
        deferredResult.onTimeout(() -> deferredResult.setErrorResult(ResponseEntity.status(HttpStatus.NO_CONTENT).body("timeout")));
        deferredResult.onCompletion(() -> this.watchDeferredResults.get(workerId).remove(businessId));
        return deferredResult;
    }

    /**
     * 终止指定 Worker 和业务ID的监控延迟结果
     *
     * @param workerId   WorkerID
     * @param businessId 业务ID
     */
    public void terminateDeferredResult(String workerId, String businessId) {
        var map = this.watchDeferredResults.get(workerId);
        if (map == null) {
            return;
        }
        var deferredResult = map.get(businessId);
        if (deferredResult != null) {
            deferredResult.setResult(ResponseEntity.status(HttpStatus.OK).body(businessId));
            map.remove(businessId);
        }
    }
}
