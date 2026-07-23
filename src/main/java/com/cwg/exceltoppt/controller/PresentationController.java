package com.cwg.exceltoppt.controller;

import com.cwg.exceltoppt.service.PresentationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition; //This tells browser that the response should be downloaded as a file
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType; //Tells the browser what type of data is being sent.
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/conversions")
@RequiredArgsConstructor
public class PresentationController {

    private final PresentationService presentationService;

    @PostMapping(value = "/products-to-ppt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> convertProductsToPpt(@RequestParam("file")MultipartFile file){
        byte[] pptxBytes = presentationService.convertToPresentation(file);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.presentationml.presentation"));
        headers
                .setContentDisposition(
                        ContentDisposition.attachment().filename("product-catalog.pptx").build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(pptxBytes);
    }
}
