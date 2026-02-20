package com.example.legacy.service;

import com.example.legacy.listener.UserDataListener;
import com.example.legacy.model.OrderData;
import com.example.legacy.model.UserData;
import org.apache.fesod.excel.FastExcel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ExcelService demonstrating read/write round-trips.
 *
 * <p>TODO [FESOD-MIGRATE]: Replace:
 * <ul>
 *   <li>import cn.idev.excel.FastExcel -> import org.apache.fesod.sheet.FesodSheet</li>
 *   <li>FastExcel.read(...) -> FesodSheet.read(...)</li>
 *   <li>FastExcel.write(...) -> FesodSheet.write(...)</li>
 * </ul>
 */
class ExcelServiceTest {

    private final ExcelService service = new ExcelService();

    @TempDir
    Path tempDir;

    @Test
    void testExportAndImportUsers() {
        // GIVEN: some user data
        List<UserData> original = buildUsers(5);

        // WHEN: export to a temp file
        String filePath = tempDir.resolve("users.xlsx").toString();
        service.exportUsersToFile(filePath, original);

        // THEN: re-import and verify row count
        // TODO [FESOD-MIGRATE]: FastExcel.read -> FesodSheet.read
        UserDataListener listener = new UserDataListener();
        FastExcel.read(filePath, UserData.class, listener).sheet().doRead();

        assertEquals(5, listener.getCachedData().size(), "Should have imported 5 rows");
    }

    @Test
    void testExportMultiSheetToStream() {
        // WHEN: export multi-sheet to byte stream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertDoesNotThrow(() -> service.exportMultiSheet(out));
        assertTrue(out.size() > 0, "Output stream should not be empty");
    }

    @Test
    void testImportFromStream() {
        // GIVEN: export to byte array first
        List<UserData> original = buildUsers(3);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // TODO [FESOD-MIGRATE]: FastExcel.write -> FesodSheet.write
        FastExcel.write(out, UserData.class).sheet("test").doWrite(original);

        // WHEN: import from the same byte array
        ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
        assertDoesNotThrow(() -> service.importUsersFromStream(in));
    }

    @Test
    void testPreviewLimitsRows() {
        // GIVEN: 20 rows exported
        List<UserData> original = buildUsers(20);
        String filePath = tempDir.resolve("big.xlsx").toString();

        // TODO [FESOD-MIGRATE]: FastExcel.write -> FesodSheet.write
        FastExcel.write(filePath, UserData.class).sheet("Sheet1").doWrite(original);

        // WHEN: preview with limit of 5
        List<UserData> preview = service.previewUsers(filePath, 5);

        // THEN: should not exceed the requested limit
        assertTrue(preview.size() <= 5, "Preview should return at most 5 rows");
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private List<UserData> buildUsers(int count) {
        List<UserData> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            list.add(UserData.builder()
                    .id((long) i)
                    .username("user_" + i)
                    .email("user" + i + "@test.com")
                    .phone("138000000" + String.format("%02d", i))
                    .registerTime(new Date())
                    .birthday(new Date())
                    .status(1)
                    .internalToken("tok_" + i)
                    .passwordHash("pw_" + i)
                    .build());
        }
        return list;
    }

    private List<OrderData> buildOrders(int count) {
        List<OrderData> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            list.add(OrderData.builder()
                    .orderId("ORD-" + i)
                    .userId((long) i)
                    .productName("Product " + i)
                    .quantity(i)
                    .unitPrice(new BigDecimal("10.00"))
                    .totalAmount(new BigDecimal("10.00").multiply(BigDecimal.valueOf(i)))
                    .orderTime(new Date())
                    .orderStatus("PAID")
                    .build());
        }
        return list;
    }
}