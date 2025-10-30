package com.example.megaragolive.controller;

import com.example.megaragolive.service.ManifestJarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/manifest")

@CrossOrigin(origins = "*")

public class ManifestJarController {



    private final ManifestJarService manifestService;

    @Autowired
    public ManifestJarController(ManifestJarService manifestService) {
        this.manifestService = manifestService;
    }
    @PostMapping("/missing-jars")
    public ResponseEntity<List<String>> uploadAndCheckMissingJars(@RequestParam("earFile") MultipartFile earFile) {
        try {
            List<String> missingJars = manifestService.getMissingJars(earFile);
            return new ResponseEntity<>(missingJars, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @GetMapping("/jars")
    @ResponseBody
    public List<String> getJarNamesFromEARController() {
        String earFilePath = "C:/staagee:MegaCommon.ear"; // Mettez à jour avec le chemin vers votre fichier EAR
        List<String> jarNames = manifestService.getJarNamesFromEAR(earFilePath);
        return jarNames;
    }

    @PostMapping("/addJar")
    public String addContentToEarManifest(@RequestParam(value = "content") String content) {
        String earFilePath = "C:/staagee/MegaCommon.ear";// Provide the appropriate path to the EAR file
        try {
        	manifestService.addContentToEarManifest(earFilePath, content);
            return "Content added to the EAR manifest successfully!";
        } catch (IOException e) {
            e.printStackTrace();
            return "Error occurred while adding content to the EAR manifest.";
        }
    }
  
}

