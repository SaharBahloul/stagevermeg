package com.example.megaragolive.service;


import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.*;
import java.util.zip.ZipEntry;
@Service
public class ManifestJarService {

	//liste des jar dans manifest
    String earFilePath = "C:/staagee:MegaCommon.ear" ;

	
	
    // add jar to manifest manually by clicking
    
    

    
   //diffrences show the difference between ear and manifest
    public List<String> getMissingJars(MultipartFile earFile) throws IOException {
        List<String> missingJars = new ArrayList<>();

        // Save the uploaded EAR file to a temporary location
        Path tempFile = Files.createTempFile("uploaded-ear", ".ear");
        earFile.transferTo(tempFile.toFile());

        try (JarFile jarFile = new JarFile(tempFile.toString())) {
            Manifest manifest = jarFile.getManifest();

            if (manifest != null) {
                Set<String> manifestJars = getManifestJars(manifest);
                Set<String> earJars = getEarJars(jarFile);

                List<String> missingInManifest = new ArrayList<>();
                List<String> missingInEar = new ArrayList<>();

                // Check for missing jars in both directions
                for (String jar : manifestJars) {
                    if (!earJars.contains(jar)) {
                        missingInEar.add(jar);
                    }
                }

                for (String jar : earJars) {
                    if (!manifestJars.contains(jar)) {
                        missingInManifest.add(jar);
                    }
                }

                // Add the phrases and the corresponding lists to the main list
                if (!missingInManifest.isEmpty()) {
                    missingJars.add("JARs listed in the EAR but not present in the Manifest :");
                    missingJars.addAll(missingInManifest);
                }

                if (!missingInEar.isEmpty()) {
                    missingJars.add("JARs present in the manifest file but not listed in the EAR file:");
                    missingJars.addAll(missingInEar);
                }
            }
        }

        // Delete the temporary file after processing
        Files.delete(tempFile);

        return missingJars;
    }
    private Set<String> getManifestJars(Manifest manifest) {
        Set<String> manifestJars = new HashSet<>();

        String classPath = manifest.getMainAttributes().getValue("Class-Path");
        if (classPath != null) {
            String[] classPathEntries = classPath.split(" ");
            for (String entry : classPathEntries) {
                if (entry.endsWith(".jar")) {
                    manifestJars.add(entry);
                }
            }
        }

        return manifestJars;
    }

    private Set<String> getEarJars(JarFile jarFile) throws IOException {
        Set<String> earJars = new HashSet<>();

        Enumeration<JarEntry> entries = jarFile.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            if (entry.getName().endsWith(".jar")) {
                earJars.add(entry.getName());
            }
        }

        return earJars;
    }

    ////list right
    public List<String> getJarNamesFromEAR(String earFilePath) {
        List<String> jarList = new ArrayList<>();

        try {
            JarFile earFile = new JarFile(earFilePath);
            Enumeration<JarEntry> entries = earFile.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.getName().equalsIgnoreCase("META-INF/MANIFEST.MF")) {
                    InputStream inputStream = earFile.getInputStream(entry);
                    Manifest manifest = new Manifest(inputStream);
                    Attributes attributes = manifest.getMainAttributes();
                    String classPath = attributes.getValue("Class-Path");

                    if (classPath != null) {
                        String[] jars = classPath.trim().split(" ");

                        for (String jar : jars) {
                            if (jar.endsWith(".jar")) {
                                jarList.add(jar);
                            }
                        }
                    }

                    inputStream.close();
                    break; // Exit the loop after processing the manifest file
                }
            }

            earFile.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return jarList;
    }
    
   /////////////// add true ///////////
     public static void addContentToEarManifest(String earFilePath, String content) throws IOException {
	        File earFile = new File(earFilePath);

	        // Create a temporary file to hold the updated manifest
	        String tempFilePath = earFilePath + ".temp";
	        File tempFile = new File(tempFilePath);

	        // Create a temporary JarOutputStream to write to the temporary JAR
	        try (JarOutputStream jos = new JarOutputStream(new FileOutputStream(tempFile))) {

	            try (JarFile jarFile = new JarFile(earFile)) {
	                // Get the existing manifest from the EAR file
	                Manifest manifest = jarFile.getManifest();

	                // Create a new manifest if one doesn't exist in the EAR file
	                if (manifest == null) {
	                    manifest = new Manifest();
	                }

	                // Get the main attributes from the manifest
	                Attributes mainAttributes = manifest.getMainAttributes();

	                // Read the existing custom attribute value, if it exists
	                String existingValue = mainAttributes.getValue("Class-Path");

	                // If the custom attribute already has a value, append the new content to it
	                if (existingValue != null) {
	                    content = existingValue + " " + content;
	                }

	                // Set the updated custom attribute value in the manifest
	                mainAttributes.putValue("Class-Path", content);

	                // Write the updated manifest to the temporary JAR
	                ZipEntry manifestEntry = new ZipEntry("META-INF/MANIFEST.MF");
	                jos.putNextEntry(manifestEntry);
	                manifest.write(jos);

	                // Copy the entries from the original EAR to the temporary JAR
	                byte[] buffer = new byte[1024];
	                Enumeration<JarEntry> entries = jarFile.entries();
	                while (entries.hasMoreElements()) {
	                    JarEntry entry = entries.nextElement();
	                    // Skip the original manifest entry, as we have already added the updated manifest
	                    if (entry.getName().equals("META-INF/MANIFEST.MF")) {
	                        continue;
	                    }
	                    jos.putNextEntry(entry);
	                    try (InputStream is = jarFile.getInputStream(entry)) {
	                        int bytesRead;
	                        while ((bytesRead = is.read(buffer)) != -1) {
	                            jos.write(buffer, 0, bytesRead);
	                        }
	                    }
	                }
	            }
	        }

	        // Replace the original EAR file with the temporary one
	        if (earFile.delete()) {
	            tempFile.renameTo(earFile);
	        }
	    }



}