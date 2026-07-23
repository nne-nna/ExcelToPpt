package com.cwg.exceltoppt.service;

import org.springframework.web.multipart.MultipartFile;

public interface PresentationService {

    byte[] convertToPresentation(MultipartFile file);

}
