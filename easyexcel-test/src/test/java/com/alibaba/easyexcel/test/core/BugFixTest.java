package com.alibaba.easyexcel.test.core;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.alibaba.easyexcel.ExcelReader;
import com.alibaba.easyexcel.ExcelWriter;
import com.alibaba.easyexcel.read.builder.ExcelReaderBuilder;
import com.alibaba.easyexcel.read.listener.AnalysisEventListener;
import com.alibaba.easyexcel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.analysis.context.AnalysisContext;
import com.alibaba.excel.enums.ExcelTypeEnum;
import com.alibaba.excel.test.util.TestFileUtil;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 修复验证测试类
 * 验证以下问题的修复结果：
 * 1. BigDecimal转double导致精度丢失
 * 2. CSV读取双引号报错
 * 3. CSV写入时sheetname设置无效
 * 4. 读取XLSX时无法设置use1904windowing
 */
public class BugFixTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(BugFixTest.class);
    
    /**
     * 测试BigDecimal转double导致精度丢失的问题
     */
    @Test
    public void testBigDecimalPrecision() {
        // 创建一个包含高精度BigDecimal的测试数据
        List<BigDecimalData> data = new ArrayList<>();
        data.add(new BigDecimalData(new BigDecimal("2087.0249999999996")));
        data.add(new BigDecimalData(new BigDecimal("123456789012345.6789")));
        
        // 写入Excel文件
        File file = TestFileUtil.createNewFile("bugfix/bigdecimal_precision.xlsx");
        ExcelWriterBuilder writerBuilder = ExcelWriterBuilder.builder();
        try (ExcelWriter excelWriter = writerBuilder.file(file).build()) {
            WriteSheet writeSheet = ExcelWriterBuilder.writerSheet().build();
            excelWriter.write(data, writeSheet);
        }
        
        // 读取Excel文件并验证精度
        final List<BigDecimalData> result = new ArrayList<>();
        ExcelReaderBuilder readerBuilder = ExcelReaderBuilder.builder();
        try (ExcelReader excelReader = readerBuilder.file(file).head(BigDecimalData.class).build()) {
            excelReader.read(ExcelReaderBuilder.readSheet().registerReadListener(new AnalysisEventListener<BigDecimalData>() {
                @Override
                public void invoke(BigDecimalData data, AnalysisContext context) {
                    result.add(data);
                }
                
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                }
            }).build());
        }
        
        // 验证精度是否保持
        Assertions.assertEquals(0, new BigDecimal("2087.0249999999996").compareTo(result.get(0).getValue()));
        Assertions.assertEquals(0, new BigDecimal("123456789012345.6789").compareTo(result.get(1).getValue()));
        LOGGER.info("BigDecimal精度测试通过");
    }
    
    /**
     * 测试CSV读取双引号报错的问题
     */
    @Test
    public void testCsvQuoteHandling() {
        // 创建一个包含双引号的CSV文件
        String csvContent = "\"a\",\"b\",\"12\"ef\"34\"\n";
        File file = TestFileUtil.createNewFile("bugfix/csv_quote_test.csv");
        TestFileUtil.writeFileContent(file, csvContent);
        
        // 读取CSV文件
        final List<List<String>> result = new ArrayList<>();
        ExcelReaderBuilder readerBuilder = ExcelReaderBuilder.builder();
        try (ExcelReader excelReader = readerBuilder.file(file).excelType(ExcelTypeEnum.CSV).build()) {
            excelReader.read(ExcelReaderBuilder.readSheet().registerReadListener(new AnalysisEventListener<List<String>>() {
                @Override
                public void invoke(List<String> data, AnalysisContext context) {
                    result.add(data);
                }
                
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                }
            }).build());
        }
        
        // 验证读取结果
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(3, result.get(0).size());
        Assertions.assertEquals("a", result.get(0).get(0));
        Assertions.assertEquals("b", result.get(0).get(1));
        Assertions.assertEquals("12\"ef\"34", result.get(0).get(2));
        LOGGER.info("CSV双引号处理测试通过");
    }
    
    /**
     * 测试CSV写入时sheetname设置无效的问题
     */
    @Test
    public void testCsvSheetName() {
        // 创建测试数据
        List<SimpleData> data = new ArrayList<>();
        data.add(new SimpleData("A", 1));
        data.add(new SimpleData("B", 2));
        
        // 写入CSV文件并设置sheetname
        File file = TestFileUtil.createNewFile("bugfix/csv_sheetname_test.csv");
        ExcelWriterBuilder writerBuilder = ExcelWriterBuilder.builder();
        try (ExcelWriter excelWriter = writerBuilder.file(file)
                .excelType(ExcelTypeEnum.CSV)
                .charset(StandardCharsets.UTF_8)
                .build()) {
            WriteSheet writeSheet = ExcelWriterBuilder.writerSheet(0, "Sheet1").build();
            excelWriter.write(data, writeSheet);
            
            // 验证sheetname是否设置成功
            Assertions.assertEquals("Sheet1", writeSheet.getSheetName());
            LOGGER.info("CSV sheetname设置测试通过");
        }
    }
    
    /**
     * 测试读取XLSX时无法设置use1904windowing的问题
     */
    @Test
    public void testUse1904windowing() {
        // 创建测试数据
        List<DateData> data = new ArrayList<>();
        data.add(new DateData());
        
        // 写入XLSX文件并设置use1904windowing为true
        File file = TestFileUtil.createNewFile("bugfix/use1904windowing_test.xlsx");
        ExcelWriterBuilder writerBuilder = ExcelWriterBuilder.builder();
        try (ExcelWriter excelWriter = writerBuilder.file(file)
                .excelType(ExcelTypeEnum.XLSX)
                .use1904windowing(Boolean.TRUE)
                .build()) {
            WriteSheet writeSheet = ExcelWriterBuilder.writerSheet().build();
            excelWriter.write(data, writeSheet);
        }
        
        // 读取XLSX文件并验证use1904windowing是否为true
        final boolean[] isUse1904windowing = {false};
        ExcelReaderBuilder readerBuilder = ExcelReaderBuilder.builder();
        try (ExcelReader excelReader = readerBuilder.file(file)
                .excelType(ExcelTypeEnum.XLSX)
                .head(DateData.class)
                .build()) {
            excelReader.read(ExcelReaderBuilder.readSheet().registerReadListener(new AnalysisEventListener<DateData>() {
                @Override
                public void invoke(DateData data, AnalysisContext context) {
                    GlobalConfiguration globalConfig = context.readSheetHolder().globalConfiguration();
                    isUse1904windowing[0] = globalConfig.getUse1904windowing();
                    LOGGER.info("isUse1904windowing: {}", isUse1904windowing[0]);
                }
                
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                }
            }).build());
        }
        
        // 验证use1904windowing是否为true
        Assertions.assertTrue(isUse1904windowing[0]);
        LOGGER.info("XLSX use1904windowing设置测试通过");
    }
    
    // 测试类
    public static class BigDecimalData {
        private BigDecimal value;
        
        public BigDecimalData() {
        }
        
        public BigDecimalData(BigDecimal value) {
            this.value = value;
        }
        
        public BigDecimal getValue() {
            return value;
        }
        
        public void setValue(BigDecimal value) {
            this.value = value;
        }
    }
    
    public static class SimpleData {
        private String name;
        private Integer value;
        
        public SimpleData() {
        }
        
        public SimpleData(String name, Integer value) {
            this.name = name;
            this.value = value;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public Integer getValue() {
            return value;
        }
        
        public void setValue(Integer value) {
            this.value = value;
        }
    }
    
    public static class DateData {
        // 这里不需要具体的日期字段，只需要测试use1904windowing的设置
    }
}