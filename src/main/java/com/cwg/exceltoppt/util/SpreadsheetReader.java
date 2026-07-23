package com.cwg.exceltoppt.util;

import com.cwg.exceltoppt.exception.InvalidFileException;
import com.cwg.exceltoppt.model.Product;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile; //this represents an uploaded file

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets; //defines UTF encoding for understanding currencies.
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class SpreadsheetReader {

    //This class reads uploaded files and converts them into Product objects

    private Double parseDouble(String value){
        try{
            return value == null || value.isBlank() ? 0.0 : Double.parseDouble(value.trim());
        } catch (NumberFormatException e){
            return 0.0;
        }
    }

    private Integer parseInt(String value){
        try{
            return value == null || value.isBlank() ? 0 : (int) Double.parseDouble(value.trim());
        } catch (NumberFormatException e){
            return 0;
        }
    }

    private List<Product> readFromExcel(InputStream inputStream) throws IOException {
        List<Product> products = new ArrayList<>();

        try(Workbook workbook = new XSSFWorkbook(inputStream)) { //equivalent to double clicking the uploaded file
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            for (Row row : sheet) {
                if(row.getRowNum() == 0) continue;

                String name = formatter.formatCellValue(row.getCell(0));
                if(name == null || name.isBlank()) continue;

                products.add(Product.builder()
                                .name(name)
                                .category(formatter.formatCellValue(row.getCell(1)))
                                .price(parseDouble(formatter.formatCellValue(row.getCell(2))))
                                .stock(parseInt(formatter.formatCellValue(row.getCell(3))))
                                .description(formatter.formatCellValue(row.getCell(4)))
                        .build());
            }
        }

        if(products.isEmpty()){
            throw new InvalidFileException("No product rows found in the uploaded file");
        }
        return products;
    }

    private List<Product> readFromCsv(InputStream inputStream) throws IOException{
        List<Product> products = new ArrayList<>();

        try(BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))){
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null){
                if(firstLine){
                    firstLine = false;
                    continue;
                }
                if(line.isBlank()) continue;;

                String[] fields = line.split(",", -1);
                if(fields.length < 5) continue;

                products.add(Product.builder()
                                .name(fields[0].trim())
                                .category(fields[1].trim())
                                .price(parseDouble(fields[2].trim()))
                                .stock(parseInt(fields[3].trim()))
                                .description(fields[4].trim())
                        .build());
            }
        }

        if(products.isEmpty()){
            throw new InvalidFileException("No product rows found in the uploaded file");
        }
        return products;
    }

    public List<Product> readProducts(MultipartFile file){
        if(file == null || file.isEmpty()){
            throw new InvalidFileException("Uploaded file is empty or missing");
        }

        String filename = Objects.requireNonNullElse(file.getOriginalFilename(), "").toLowerCase();

        try{
            if(filename.endsWith(".xlsx")){
                return readFromExcel(file.getInputStream());
            }else if(filename.endsWith(".csv")){
                return readFromCsv(file.getInputStream());
            }else {
                throw new InvalidFileException("Unsupported file type. Please upload a .csv or .xlsx file");
            }
        } catch (IOException e){
            throw new InvalidFileException("Could not read uploaded file: " + e.getMessage());
        }
    }
}
