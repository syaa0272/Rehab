package myRehab.RehabTrack.y2024v1;
import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
public class helper_ZipUtil {
    public void zipFolder(File sourceFolder, File outputZipFile) throws IOException {
        FileOutputStream fos = new FileOutputStream(outputZipFile);
        ZipOutputStream zos = new ZipOutputStream(fos);
        zipFilesRecursively(sourceFolder, sourceFolder.getName(), zos);
        zos.close();
        fos.close();
    }

    public void zipFilesRecursively(File folder, String baseName, ZipOutputStream zos) throws IOException {
        File[] files = folder.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                zipFilesRecursively(file, baseName + "/" + file.getName(), zos);
            } else {
                FileInputStream fis = new FileInputStream(file);
                zos.putNextEntry(new ZipEntry(baseName + "/" + file.getName()));
                byte[] buffer = new byte[1024];
                int length;
                while ((length = fis.read(buffer)) >= 0) {
                    zos.write(buffer, 0, length);
                }
                zos.closeEntry();
                fis.close();
            }
        }
    }

}
