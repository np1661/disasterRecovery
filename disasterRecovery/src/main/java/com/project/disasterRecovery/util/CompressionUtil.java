package com.project.disasterRecovery.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class CompressionUtil {
	 public static String zipFile(String filePath) throws IOException{
		 String zipFilePath = filePath + ".zip";
		 
		 try (FileOutputStream fos = new FileOutputStream(zipFilePath);
		      ZipOutputStream zos = new ZipOutputStream(fos);
		      FileInputStream fis = new FileInputStream(filePath)
		     ) {
	            ZipEntry zipEntry = new ZipEntry(new File(filePath).getName());
	            zos.putNextEntry(zipEntry);

	            byte[] buffer = new byte[1024];
	            int length;
	            while ((length = fis.read(buffer)) > 0) {
	                zos.write(buffer, 0, length);
	            }
	            zos.closeEntry();
	        }
		 return zipFilePath;
	 }
	 
	 public static void encryptFile(String filePath) throws IOException {
		    File file = new File(filePath);
		    byte[] content = java.nio.file.Files.readAllBytes(file.toPath());

		    for (int i = 0; i < content.length; i++) {
		        content[i] = (byte) (content[i] ^ 5);
		    }
		    java.nio.file.Files.write(file.toPath(), content);
		}
}
