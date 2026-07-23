package com.cwg.exceltoppt.util;

import com.cwg.exceltoppt.model.Product;
import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.xslf.usermodel.*;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class PptGenerator {

    private static final int SLIDE_WIDTH = 960;
    private static final int SLIDE_HEIGHT = 540;

    private void addBulletLine(XSLFTextBox box, String text){
        XSLFTextParagraph para = box.addNewTextParagraph();
        para.setBullet(true);
        para.setSpaceAfter(12.0);
        XSLFTextRun run = para.addNewTextRun();
        run.setText(text);
        run.setFontSize(20.0);
    }

    private void addTitleSlide(XMLSlideShow ppt, int productCount){
        XSLFSlide slide = ppt.createSlide();

        XSLFTextBox titleBox = slide.createTextBox();
        titleBox.setAnchor(new Rectangle(60, 200, SLIDE_WIDTH -120, 100));
        //Rectangle tells powerpoint where the box should appear, how wide and tall.
        XSLFTextParagraph titlePara = titleBox.addNewTextParagraph();
        titlePara.setTextAlign(TextParagraph.TextAlign.CENTER);
        XSLFTextRun titleRun = titlePara.addNewTextRun();
        titleRun.setText("Product Catalog");
        titleRun.setFontSize(44.0);
        titleRun.setBold(true);

        XSLFTextBox subtitleBox = slide.createTextBox();
        subtitleBox.setAnchor(new Rectangle(60, 300, SLIDE_WIDTH -120, 60));
        XSLFTextParagraph subPara = subtitleBox.addNewTextParagraph();
        subPara.setTextAlign(TextParagraph.TextAlign.CENTER);
        XSLFTextRun subRun = subPara.addNewTextRun();
        subRun.setText(productCount + " products");
        subRun.setFontSize(20.0);
        subRun.setFontColor(Color.GRAY);
    }

    private void addProductSlide(XMLSlideShow ppt, Product product){
        XSLFSlide slide = ppt.createSlide();

        XSLFTextBox titleBox = slide.createTextBox();
        titleBox.setAnchor(new Rectangle(50, 40, SLIDE_WIDTH - 100, 60));
        XSLFTextParagraph titlePara = titleBox.addNewTextParagraph();
        XSLFTextRun titleRun = titlePara.addNewTextRun();
        titleRun.setText(product.getName());
        titleRun.setFontSize(32.0);
        titleRun.setBold(true);

        XSLFTextBox bodyBox = slide.createTextBox();
        bodyBox.setAnchor(new Rectangle(50, 130, SLIDE_WIDTH - 100, SLIDE_HEIGHT - 180));

        addBulletLine(bodyBox, "Category: " + product.getCategory());
        addBulletLine(bodyBox, "Price: $" + String.format("%.2f", product.getPrice()));
        addBulletLine(bodyBox, "Stock: " + product.getStock() + " units");
        addBulletLine(bodyBox, "Description: " + product.getDescription());

    }

    public byte[] buildPresentation(List<Product> products) throws IOException{
        try(XMLSlideShow ppt = new XMLSlideShow()){ //This creates an empty powerpoint presentation
            ppt.setPageSize(new Dimension(SLIDE_WIDTH, SLIDE_HEIGHT));

            addTitleSlide(ppt, products.size());

            for(Product product : products){
                addProductSlide(ppt, product);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ppt.write(out);
            return out.toByteArray();
        }
    }

}
