package com.example.legacy.listener;

import com.example.legacy.model.OrderData;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.context.AnalysisContext;
import org.apache.fesod.sheet.event.SyncReadListener;

import java.util.List;
import java.util.ArrayList;

/**
 * Synchronous listener for reading OrderData — collects all rows in memory.
 * Suitable for small files only.
 *
 * <p>The imports have been updated to `org.apache.fesod.sheet.*`; the
 * listener behavior is unchanged.
 */
@Slf4j
public class OrderDataListener extends SyncReadListener {

    @Override
    public void invoke(Object data, AnalysisContext context) {
        super.invoke(data, context);
        log.debug("Parsed order row at index {}", context.readRowHolder().getRowIndex());
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        super.doAfterAllAnalysed(context);
        log.info("Finished reading orders, total rows: {}", getList().size());
    }

    public List<OrderData> getOrderList() {
        List<?> raw = getList();
        List<OrderData> typed = new ArrayList<>(raw.size());
        for (Object o : raw) {
            typed.add((OrderData) o);
        }
        return typed;
    }
}