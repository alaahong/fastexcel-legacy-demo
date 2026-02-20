package com.example.legacy.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.apache.fesod.sheet.annotation.format.NumberFormat;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;

import java.util.Date;

/**
 * Demo model showcasing date and number formatting annotations.
 *
 * <p>This demo model uses Fesod-formatting annotations; imports were
 * updated to `org.apache.fesod.sheet.annotation.*` packages.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DateFormatData {

    @ExcelProperty("ID")
    @ColumnWidth(10)
    private Long id;

    /**
     * DateTimeFormat is still supported in Fesod — only the import package changes.
     * cn.idev.excel.annotation.format.DateTimeFormat
     * -> org.apache.fesod.sheet.annotation.DateTimeFormat
     */
    @ExcelProperty("创建日期")
    @DateTimeFormat("yyyy-MM-dd")
    @ColumnWidth(15)
    private Date createDate;

    @ExcelProperty("最后更新时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(22)
    private Date lastUpdateTime;

    /**
     * NumberFormat is also still supported — only the import package changes.
     * cn.idev.excel.annotation.format.NumberFormat
     * -> org.apache.fesod.sheet.annotation.NumberFormat
     */
    @ExcelProperty("金额")
    @NumberFormat("#,##0.00")
    @ColumnWidth(15)
    private Double amount;

    @ExcelProperty("增长率")
    @NumberFormat("0.00%")
    @ColumnWidth(12)
    private Double growthRate;
}