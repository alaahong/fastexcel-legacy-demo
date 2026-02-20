package com.example.legacy.service;

import com.example.legacy.listener.OrderDataListener;
import com.example.legacy.listener.UserDataListener;
import com.example.legacy.model.DateFormatData;
import com.example.legacy.model.OrderData;
import com.example.legacy.model.UserData;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.excel.ExcelReader;
import org.apache.fesod.excel.ExcelWriter;
import org.apache.fesod.excel.FastExcel;
import org.apache.fesod.excel.read.metadata.ReadSheet;
import org.apache.fesod.excel.write.metadata.WriteSheet;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel service demonstrating various FastExcel usage patterns.
 *
 * <p>TODO [FESOD-MIGRATE] — Summary of changes needed in this file:
 * <ol>
 *   <li>Remove: import cn.idev.excel.ExcelWriter</li>
 *   <li>Remove: import cn.idev.excel.FastExcel</li>
 *   <li>Remove: import cn.idev.excel.write.metadata.WriteSheet</li>
 *   <li>Add:    import org.apache.fesod.sheet.ExcelWriter</li>
 *   <li>Add:    import org.apache.fesod.sheet.FesodSheet</li>
 *   <li>Add:    import org.apache.fesod.sheet.write.metadata.WriteSheet</li>
 *   <li>Rename: all FastExcel.xxx() calls -> FesodSheet.xxx()</li>
 * </ol>
 */
@Slf4j
@Service
public class ExcelService {

    // -------------------------------------------------------------------------
    // WRITE: Simple one-shot export
    // -------------------------------------------------------------------------

    /**
     * Export users to a file path. One-liner approach.
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.write -> FesodSheet.write
     */
    public void exportUsersToFile(String filePath, List<UserData> data) {
        FastExcel.write(filePath, UserData.class)
                .sheet("用户数据")
                .doWrite(data);
    }

    /**
     * Export users to an OutputStream (e.g., HTTP response).
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.write -> FesodSheet.write
     */
    public void exportUsersToStream(OutputStream out, List<UserData> data) {
        FastExcel.write(out, UserData.class)
                .sheet("用户数据")
                .doWrite(data);
    }

    /**
     * Export with lambda supplier — useful for lazy/paginated data loading.
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.write -> FesodSheet.write
     */
    public void exportUsersLazy(String filePath) {
        FastExcel.write(filePath, UserData.class)
                .sheet("用户数据")
                .doWrite(() -> buildMockUsers());
    }

    // -------------------------------------------------------------------------
    // WRITE: Multi-sheet export using ExcelWriter
    // -------------------------------------------------------------------------

    /**
     * Export users and orders to separate sheets in one workbook.
     * Uses ExcelWriter for fine-grained control.
     *
     * <p>TODO [FESOD-MIGRATE]:
     * - FastExcel.write(...)     -> FesodSheet.write(...)
     * - FastExcel.writerSheet(...) -> FesodSheet.writerSheet(...)
     * - ExcelWriter (cn.idev)   -> ExcelWriter (org.apache.fesod.sheet)
     * - WriteSheet (cn.idev)    -> WriteSheet (org.apache.fesod.sheet.write.metadata)
     */
    public void exportMultiSheet(OutputStream out) {
        // Use try-with-resources to ensure the writer is closed properly
        try (ExcelWriter excelWriter = FastExcel.write(out).build()) {

            WriteSheet userSheet = FastExcel.writerSheet(0, "用户数据")
                    .head(UserData.class)
                    .build();
            excelWriter.write(buildMockUsers(), userSheet);

            WriteSheet orderSheet = FastExcel.writerSheet(1, "订单数据")
                    .head(OrderData.class)
                    .build();
            excelWriter.write(buildMockOrders(), orderSheet);

        }
        log.info("Multi-sheet export completed.");
    }

    /**
     * Export with date/number formatting annotations demo.
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.write -> FesodSheet.write
     */
    public void exportDateFormatDemo(String filePath) {
        FastExcel.write(filePath, DateFormatData.class)
                .sheet("格式化演示")
                .doWrite(buildMockDateFormatData());
    }

    // -------------------------------------------------------------------------
    // READ: Import from file
    // -------------------------------------------------------------------------

    /**
     * Import users from an uploaded file (InputStream).
     * Uses a custom listener with batch-insert logic.
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.read -> FesodSheet.read
     */
    public void importUsersFromStream(InputStream inputStream) {
        UserDataListener listener = new UserDataListener();
        FastExcel.read(inputStream, UserData.class, listener)
                .sheet()
                .doRead();
    }

    /**
     * Import users from a local file path.
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.read -> FesodSheet.read
     */
    public List<UserData> importUsersFromFile(String filePath) {
        UserDataListener listener = new UserDataListener();
        FastExcel.read(filePath, UserData.class, listener)
                .sheet()
                .doRead();
        return listener.getCachedData();
    }

    /**
     * Read only the first N rows from a file (e.g., for preview).
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.read -> FesodSheet.read
     */
    public List<UserData> previewUsers(String filePath, int maxRows) {
        UserDataListener listener = new UserDataListener();
        FastExcel.read(filePath, UserData.class, listener)
                .numRows(maxRows)
                .sheet()
                .doRead();
        return listener.getCachedData();
    }

    /**
     * Read a specific sheet by index.
     *
     * <p>TODO [FESOD-MIGRATE]:
     * - FastExcel.read(...)      -> FesodSheet.read(...)
     * - FastExcel.readSheet(...) -> FesodSheet.readSheet(...)
     * - ExcelReader (cn.idev)   -> ExcelReader (org.apache.fesod.sheet)
     * - ReadSheet (cn.idev)     -> ReadSheet (org.apache.fesod.sheet.read.metadata)
     */
    public List<OrderData> importOrdersFromSheet(InputStream inputStream, int sheetIndex) {
        OrderDataListener listener = new OrderDataListener();
        try (ExcelReader reader =
                     FastExcel.read(inputStream, OrderData.class, listener).build()) {
            ReadSheet sheet =
                    FastExcel.readSheet(sheetIndex).build();
            reader.read(sheet);
        }
        return listener.getOrderList();
    }

    /**
     * Read while skipping hidden sheets — useful for template files that hide
     * reference/lookup sheets.
     *
     * <p>TODO [FESOD-MIGRATE]: FastExcel.read -> FesodSheet.read
     */
    public List<UserData> importIgnoringHiddenSheets(InputStream inputStream) {
        UserDataListener listener = new UserDataListener();
        FastExcel.read(inputStream, UserData.class, listener)
                .ignoreEmptyRow(true)
                .sheet()
                .doRead();
        return listener.getCachedData();
    }

    // -------------------------------------------------------------------------
    // Mock data helpers
    // -------------------------------------------------------------------------

    private List<UserData> buildMockUsers() {
        List<UserData> list = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            list.add(UserData.builder()
                    .id((long) i)
                    .username("user_" + i)
                    .email("user" + i + "@example.com")
                    .phone("1380000000" + i)
                    .registerTime(new Date())
                    .birthday(new Date())
                    .status(1)
                    .internalToken("secret_token_" + i)   // @ExcelIgnore — won't be exported
                    .passwordHash("hashed_pw_" + i)        // @ExcelIgnore — won't be exported
                    .build());
        }
        return list;
    }

    private List<OrderData> buildMockOrders() {
        List<OrderData> list = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            list.add(OrderData.builder()
                    .orderId("ORD-2026-" + String.format("%04d", i))
                    .userId((long) i)
                    .productName("商品" + i)
                    .quantity(i * 2)
                    .unitPrice(new BigDecimal("99.00"))
                    .totalAmount(new BigDecimal("99.00").multiply(new BigDecimal(i * 2)))
                    .orderTime(new Date())
                    .orderStatus("PAID")
                    .build());
        }
        return list;
    }

    private List<DateFormatData> buildMockDateFormatData() {
        List<DateFormatData> list = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            list.add(DateFormatData.builder()
                    .id((long) i)
                    .createDate(new Date())
                    .lastUpdateTime(new Date())
                    .amount(1000.0 * i)
                    .growthRate(0.05 * i)
                    .build());
        }
        return list;
    }
}