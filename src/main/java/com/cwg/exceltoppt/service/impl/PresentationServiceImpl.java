package com.cwg.exceltoppt.service.impl;


import com.cwg.exceltoppt.exception.InvalidFileException;
import com.cwg.exceltoppt.model.Product;
import com.cwg.exceltoppt.service.PresentationService;
import com.cwg.exceltoppt.util.PptGenerator;
import com.cwg.exceltoppt.util.SpreadsheetReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PresentationServiceImpl implements PresentationService {

    private final SpreadsheetReader spreadsheetReader;
    private final PptGenerator pptGenerator;

    @Override
    public byte[] convertToPresentation(MultipartFile file) {

        List<Product> products = spreadsheetReader.readProducts(file);

        try{
            return pptGenerator.buildPresentation(products);
        }catch (IOException e){
            throw new InvalidFileException("Failed to generate presentation: " + e.getMessage());
        }
    }
}
