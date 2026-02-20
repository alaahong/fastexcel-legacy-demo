package com.example.legacy.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelIgnore;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;
import org.apache.fesod.sheet.annotation.write.style.HeadFontStyle;
import org.apache.fesod.sheet.annotation.write.style.HeadStyle;
import org.apache.fesod.sheet.enums.BooleanEnum;

import java.util.Date;

/**
 * User data model for Excel import/export.
 *
 * <p>This model has been updated for Apache Fesod. All annotation imports
 * now come from `org.apache.fesod.sheet.annotation` and the removed
 * `format` attribute is no longer used (use `@DateTimeFormat` when needed).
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
     * Originally used a `format` attribute; Fesod removes this option.
     * Use `@DateTimeFormat` on the field if formatting is required.
     */
    @ExcelProperty(value = "注册时间", index = 4)
    @ColumnWidth(20)
    private Date registerTime;

    /**
     * Originally used a `format` attribute; Fesod removes this option.
     * Use `@DateTimeFormat` on the field if formatting is required.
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