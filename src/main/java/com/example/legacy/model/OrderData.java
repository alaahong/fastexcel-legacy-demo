package com.example.legacy.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;
import org.apache.fesod.sheet.annotation.write.style.ContentStyle;
import org.apache.fesod.sheet.enums.poi.HorizontalAlignmentEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Order data model for multi-sheet export demo.
 *
 * <p>This model has been migrated to Apache Fesod; all imports now
 * reference `org.apache.fesod.sheet` packages.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderData {

    @ExcelProperty(value = "订单号", index = 0)
    @ColumnWidth(20)
    private String orderId;

    @ExcelProperty(value = "用户ID", index = 1)
    @ColumnWidth(10)
    private Long userId;

    @ExcelProperty(value = "商品名称", index = 2)
    @ColumnWidth(30)
    private String productName;

    @ExcelProperty(value = "数量", index = 3)
    @ColumnWidth(8)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private Integer quantity;

    @ExcelProperty(value = "单价", index = 4)
    @ColumnWidth(12)
    private BigDecimal unitPrice;

    @ExcelProperty(value = "总金额", index = 5)
    @ColumnWidth(12)
    private BigDecimal totalAmount;

    /**
     * Previously used the `format` attribute, which Fesod no longer supports.
     * Use `@DateTimeFormat` on the field if formatting is required.
     */
    @ExcelProperty(value = "下单时间", index = 6)
    @ColumnWidth(20)
    private Date orderTime;

    @ExcelProperty(value = "订单状态", index = 7)
    @ColumnWidth(12)
    private String orderStatus;
}