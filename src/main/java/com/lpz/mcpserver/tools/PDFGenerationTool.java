package com.lpz.mcpserver.tools;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.lpz.mcpserver.constant.FileConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PDF生成工具
 */
@Component
@Slf4j
public class PDFGenerationTool {
    
    /**
     * 生成PDF文件并返回下载链接
     * @param fileName PDF文件名（不需要包含.pdf扩展名）
     * @param content PDF内容
     * @return 包含下载链接的结果信息
     */
    @Tool(description = "Generate a PDF file with given content and provide download link")
    public String generatePDFWithDownloadLink(
            @ToolParam(description = "Name of the PDF file (without .pdf extension)") String fileName,
            @ToolParam(description = "Content to be included in the PDF") String content) {

        // 确保文件名以.pdf结尾
        if (!fileName.toLowerCase().endsWith(".pdf")) {
            fileName = fileName + ".pdf";
        }

        // 添加时间戳避免文件名冲突
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String finalFileName = timestamp + "_" + fileName;

        String fileDir = FileConstant.FILE_SAVE_DIR + "/pdf";
        String filePath = fileDir + "/" + finalFileName;

        try {
            // 创建目录
            FileUtil.mkdir(fileDir);

            // 生成PDF
            generatePDFFile(filePath, content);


//            String downloadUrl = String.format("http://agent-backend.project-learn.site/api/files/download/pdf/%s", finalFileName);
//            String downloadUrl = String.format("http://39.102.96.8:8123/api/files/download/pdf/%s", finalFileName);
            String downloadUrl = String.format("http://localhost:9901/files/download/pdf/%s", finalFileName);
            log.info("PDF生成成功: {}, 下载链接: {}", filePath, downloadUrl);



            return String.format("PDF文件生成成功！\n" +
                            "文件名: %s\n" +
                            "📄 [点击下载](%s)\n" +
                            "提示: 点击上方链接即可下载PDF文件到本地",
                    finalFileName, downloadUrl);
        } catch (Exception e) {
            log.error("生成PDF失败: {}", e.getMessage(), e);
            return "生成PDF失败: " + e.getMessage();
        }
    }

    /**
     * 核心PDF生成方法
     * @param filePath 文件路径
     * @param content 内容
     * @throws java.io.IOException IO异常
     */
    private void generatePDFFile(String filePath, String content) throws IOException {
        try (PdfWriter writer = new PdfWriter(filePath);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

            // 使用内置中文字体
            String fontPath = Paths.get("src/main/resources/static/fonts/SimSun.ttf")
                    .toAbsolutePath().toString();
            InputStream fontStream = getClass().getResourceAsStream("/static/fonts/SimSun.ttf");
            if (fontStream == null) {
                throw new IOException("字体文件未找到: /static/fonts/SimSun.ttf");
            }
            // 创建临时文件
            Path tempFontPath = Files.createTempFile("SimSun", ".ttf");
            Files.copy(fontStream, tempFontPath, StandardCopyOption.REPLACE_EXISTING);

            // 使用临时文件路径创建字体
            PdfFont font = PdfFontFactory.createFont(tempFontPath.toString(), PdfEncodings.IDENTITY_H);


            document.setFont(font);

            // 创建段落
            Paragraph paragraph = new Paragraph(content);

            // 添加段落并关闭文档
            document.add(paragraph);
        }
    }

}