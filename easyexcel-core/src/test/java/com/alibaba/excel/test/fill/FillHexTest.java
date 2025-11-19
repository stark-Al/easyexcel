package com.alibaba.excel.test.fill;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.fill.FillConfig;
import org.junit.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test fill with hexadecimal strings and date formats
 */
public class FillHexTest {

    @Test
    public void testFillHex() {
        // Create a temporary file
        String templateFileName = "template.xlsx";
        String fileName = System.getProperty("java.io.tmpdir") + File.separator + "fillHexTest.xlsx";

        // Prepare test data
        Map<String, Object> data = new HashMap<>();
        data.put("hexValue", "xB9f0");
        data.put("hexValue2", "0x1234");
        data.put("normalValue", "1234");
        data.put("dateValue", new Date());

        // Fill the template
        EasyExcel.write(fileName)
            .withTemplate(templateFileName)
            .sheet()
            .doFill(data);

        System.out.println("Fill completed. Output file: " + fileName);
    }

    @Test
    public void testFillCollectionHex() {
        // Create a temporary file
        String templateFileName = "template.xlsx";
        String fileName = System.getProperty("java.io.tmpdir") + File.separator + "fillCollectionHexTest.xlsx";

        // Prepare test data
        List<Map<String, Object>> data = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("hexValue", "xB9f0");
            item.put("hexValue2", "0x1234");
            item.put("normalValue", "1234");
            item.put("dateValue", new Date());
            data.add(item);
        }

        // Fill the template
        FillConfig fillConfig = FillConfig.builder().direction(FillConfig.FillDirection.VERTICAL).build();
        EasyExcel.write(fileName)
            .withTemplate(templateFileName)
            .sheet()
            .fill(data, fillConfig);

        System.out.println("Collection fill completed. Output file: " + fileName);
    }
}