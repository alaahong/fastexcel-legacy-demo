package com.example.legacy.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.excel.annotation.ExcelIgnore;
import org.apache.fesod.excel.annotation.ExcelProperty;
import org.apache.fesod.excel.annotation.write.style.ColumnWidth;
import org.apache.fesod.excel.annotation.write.style.HeadFontStyle;
import org.apache.fesod.excel.annotation.write.style.HeadStyle;
import org.apache.fesod.excel.enums.BooleanEnum;

import java.util.Date;

/**
 * User data model for Excel import/export.
 *
 * <p>TODO [FESOD-MIGRATE]: Replace all cn.idev.excel.annotation imports with
 * org.apache.fesod.sheet.annotation equivalents.
 *
 * <p>TODO [FESOD-MIGRATE]: The @ExcelProperty(format=...) attribute has been removed in Fesod 2.0.
 * Replace with @DateTimeFormat annotation from org.apache.fesod.sheet.annotation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserData {

    @ExcelProperty(value = "用户ID", index = 0)
    @ColumnWidth(10)
    private Long id;

    @ExcelProperty(value = "用户名", index = 1)
    @ColumnWidth(20)
    @HeadStyle(fillForegroundColor = 40)
    @HeadFontStyle(bold = BooleanEnum.TRUE)
    private String username;

    @ExcelProperty(value = "邮箱", index = 2)
    @ColumnWidth(30)
    private String email;

    @ExcelProperty(value = "手机号", index = 3)
    @ColumnWidth(15)
    private String phone;

    /**
     * TODO [FESOD-MIGRATE]: @ExcelProperty(format=...) is REMOVED in Fesod 2.0.
     * Change to:
     *
     * <pre>
     * {@literal @}ExcelProperty("注册时间")
     * {@literal @}DateTimeFormat("yyyy-MM-dd HH:mm:ss")
     * private Date registerTime;
     * </pre>
     */
    @ExcelProperty(value = "注册时间", index = 4)
    @ColumnWidth(20)
    private Date registerTime;

    /**
     * TODO [FESOD-MIGRATE]: @ExcelProperty(format=...) is REMOVED in Fesod 2.0.
     * Change to:
     *
     * <pre>
     * {@literal @}ExcelProperty("生日")
     * {@literal @}DateTimeFormat("yyyy-MM-dd")
     * private Date birthday;
     * </pre>
     */
    @ExcelProperty(value = "生日", index = 5)
    @ColumnWidth(15)
    private Date birthday;

    @ExcelProperty(value = "状态", index = 6)
    @ColumnWidth(10)
    private Integer status;

    /** This field is for internal use only and should not appear in the exported file. */
    @ExcelIgnore
    private String internalToken;

    /** This field will also be excluded from export. */
    @ExcelIgnore
    private String passwordHash;
}