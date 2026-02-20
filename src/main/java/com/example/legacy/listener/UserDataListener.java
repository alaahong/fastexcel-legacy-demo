package com.example.legacy.listener;

import com.example.legacy.model.UserData;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.excel.context.AnalysisContext;
import org.apache.fesod.excel.read.listener.ReadListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Listener for reading UserData from Excel.
 *
 * <p>TODO [FESOD-MIGRATE]: Replace imports:
 * <ul>
 *   <li>cn.idev.excel.context.AnalysisContext
 *       -> org.apache.fesod.sheet.context.AnalysisContext</li>
 *   <li>cn.idev.excel.read.listener.ReadListener
 *       -> org.apache.fesod.sheet.read.listener.ReadListener</li>
 * </ul>
 * The method signatures and logic stay exactly the same.
 */
@Slf4j
public class UserDataListener implements ReadListener<UserData> {

    /** Batch size for DB insert — avoids too many single-row writes */
    private static final int BATCH_SIZE = 100;

    private final List<UserData> cachedData = new ArrayList<>();

    @Override
    public void invoke(UserData data, AnalysisContext context) {
        log.info("Parsed one row: id={}, username={}", data.getId(), data.getUsername());
        cachedData.add(data);

        if (cachedData.size() >= BATCH_SIZE) {
            saveToDatabase();
            cachedData.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // Handle any remaining rows that didn't fill a full batch
        if (!cachedData.isEmpty()) {
            saveToDatabase();
        }
        log.info("All rows parsed successfully.");
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        log.error("Error parsing row {}: {}", context.readRowHolder().getRowIndex(), exception.getMessage());
        // Re-throw to stop reading; or swallow to skip bad rows
        throw exception;
    }

    private void saveToDatabase() {
        log.info("Saving {} rows to database...", cachedData.size());
        // Inject and call your service/repository here
    }

    public List<UserData> getCachedData() {
        return new ArrayList<>(cachedData);
    }
}