package com.example.legacy.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.excel.annotation.ExcelProperty;
import org.apache.fesod.excel.annotation.write.style.ColumnWidth;
import org.apache.fesod.excel.annotation.write.style.ContentStyle;
import org.apache.fesod.excel.enums.poi.HorizontalAlignmentEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Order data model for multi-sheet export demo.
 *
 * <p>TODO [FESOD-MIGRATE]: Replace all cn.idev.excel imports with
 * org.apache.fesod.sheet equivalents.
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
     * TODO [FESOD-MIGRATE]: @ExcelProperty(format=...) is REMOVED in Fesod 2.0.
     * Change to:
     *
     * <pre>
     * {@literal @}ExcelProperty("下单时间")
     * {@literal @}DateTimeFormat("yyyy-MM-dd HH:mm:ss")
     * private Date orderTime;
     * </pre>
     */
    @ExcelProperty(value = "下单时间", index = 6)
    @ColumnWidth(20)
    private Date orderTime;

    @ExcelProperty(value = "订单状态", index = 7)
    @ColumnWidth(12)
    private String orderStatus;
}