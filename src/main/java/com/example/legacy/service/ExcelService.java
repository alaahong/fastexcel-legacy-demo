package com.example.legacy.service;

import com.example.legacy.listener.OrderDataListener;
import com.example.legacy.listener.UserDataListener;
import com.example.legacy.model.DateFormatData;
import com.example.legacy.model.OrderData;
import com.example.legacy.model.UserData;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.ExcelReader;
import org.apache.fesod.sheet.ExcelWriter;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.read.metadata.ReadSheet;
import org.apache.fesod.sheet.write.metadata.WriteSheet;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel service demonstrating various FesodSheet usage patterns.
 *
 * <p>This class has been migrated from FastExcel to Apache Fesod. All
 * call sites now use `FesodSheet` and imports target
 * `org.apache.fesod.sheet` packages; legacy TODOs have been cleared.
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
     * <p>Note: previously invoked FastExcel.write; now uses FesodSheet.write
     */
    public void exportUsersToFile(String filePath, List<UserData> data) {
        FesodSheet.write(filePath, UserData.class)
                .sheet("用户数据")
                .doWrite(data);
    }

    /**
     * Export users to an OutputStream (e.g., HTTP response).
     *
     * <p>Note: now uses FesodSheet.write instead of FastExcel.write
     */
    public void exportUsersToStream(OutputStream out, List<UserData> data) {
        FesodSheet.write(out, UserData.class)
                .sheet("用户数据")
                .doWrite(data);
    }

    /**
     * Export with lambda supplier — useful for lazy/paginated data loading.
     *
     * <p>Note: now uses FesodSheet.write instead of FastExcel.write
     */
    public void exportUsersLazy(String filePath) {
        FesodSheet.write(filePath, UserData.class)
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
     * <p>Note: the example has already been updated to use
     * `FesodSheet` and related sheet packages; legacy FastExcel names are gone.
     */
    public void exportMultiSheet(OutputStream out) {
        // Use try-with-resources to ensure the writer is closed properly
        try (ExcelWriter excelWriter = FesodSheet.write(out).build()) {

            WriteSheet userSheet = FesodSheet.writerSheet(0, "用户数据")
                    .head(UserData.class)
                    .build();
            excelWriter.write(buildMockUsers(), userSheet);

            WriteSheet orderSheet = FesodSheet.writerSheet(1, "订单数据")
                    .head(OrderData.class)
                    .build();
            excelWriter.write(buildMockOrders(), orderSheet);

        }
        log.info("Multi-sheet export completed.");
    }

    /**
     * Export with date/number formatting annotations demo.
     *
     * <p>Note: now uses FesodSheet.write instead of FastExcel.write
     */
    public void exportDateFormatDemo(String filePath) {
        FesodSheet.write(filePath, DateFormatData.class)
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
     * <p>Note: now uses FesodSheet.read instead of FastExcel.read
     */
    public void importUsersFromStream(InputStream inputStream) {
        UserDataListener listener = new UserDataListener();
        FesodSheet.read(inputStream, UserData.class, listener)
                .sheet()
                .doRead();
    }

    /**
     * Import users from a local file path.
     *
     * <p>Note: now uses FesodSheet.read instead of FastExcel.read
     */
    public List<UserData> importUsersFromFile(String filePath) {
        UserDataListener listener = new UserDataListener();
        FesodSheet.read(filePath, UserData.class, listener)
                .sheet()
                .doRead();
        return listener.getCachedData();
    }

    /**
     * Read only the first N rows from a file (e.g., for preview).
     *
     * <p>Note: now uses FesodSheet.read instead of FastExcel.read
     */
    public List<UserData> previewUsers(String filePath, int maxRows) {
        UserDataListener listener = new UserDataListener();
        FesodSheet.read(filePath, UserData.class, listener)
                .numRows(maxRows)
                .sheet()
                .doRead();
        return listener.getCachedData();
    }

    /**
     * Read a specific sheet by index.
     *
     * <p>Note: this method has been migrated and now uses
     * `FesodSheet`/`ExcelReader` from `org.apache.fesod.sheet`.
     */
    public List<OrderData> importOrdersFromSheet(InputStream inputStream, int sheetIndex) {
        OrderDataListener listener = new OrderDataListener();
        try (ExcelReader reader =
                     FesodSheet.read(inputStream, OrderData.class, listener).build()) {
            ReadSheet sheet =
                    FesodSheet.readSheet(sheetIndex).build();
            reader.read(sheet);
        }
        return listener.getOrderList();
    }

    /**
     * Read while skipping hidden sheets — useful for template files that hide
     * reference/lookup sheets.
     *
     * <p>Note: now uses FesodSheet.read instead of FastExcel.read
     */
    public List<UserData> importIgnoringHiddenSheets(InputStream inputStream) {
        UserDataListener listener = new UserDataListener();
        FesodSheet.read(inputStream, UserData.class, listener)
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