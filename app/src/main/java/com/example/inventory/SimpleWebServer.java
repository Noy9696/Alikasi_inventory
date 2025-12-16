package com.example.inventory;

import fi.iki.elonen.NanoHTTPD;
import android.util.Log;

import java.io.*;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class SimpleWebServer extends NanoHTTPD {

    private static final String TAG = "SimpleWebServer";
    private static final String AUTH_TOKEN = "12345";

    public SimpleWebServer(int port) throws IOException {
        super(port);
        start(SOCKET_READ_TIMEOUT, false);
        Log.i(TAG, "✅ Server berjalan di port " + port);
    }

    @Override
    public Response serve(IHTTPSession session) {
        try {
            Map<String, String> params = session.getParms();
            String token = params.get("token");
            if (token == null || !AUTH_TOKEN.equals(token)) {
                return newFixedLengthResponse(Response.Status.UNAUTHORIZED, "text/plain", "Unauthorized: Token invalid");
            }

            String uri = session.getUri();
            switch (uri) {
                case "/list":
                    return handleList(params);
                case "/download":
                    return handleDownload(params);
                case "/zip":
                    return handleZip(params);
                case "/delete":
                    return handleDelete(params);
                case "/downloadAll":
                    return handleDownload(params);
                default:
                    return newFixedLengthResponse(Response.Status.OK, "text/plain",
                            "Server aktif di: http://127.0.0.1:8080/");
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error di server: ", e);
            return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain",
                    "Error: " + e.getMessage());
        }
    }

    // 🔹 List isi folder
    private Response handleList(Map<String, String> params) {
        String path = params.get("path");
        if (path == null) path = "/sdcard/";

        File dir = new File(path);
        if (!dir.exists() || !dir.isDirectory()) return newFixedLengthResponse("Folder tidak ada");

        StringBuilder sb = new StringBuilder();
        sb.append("Folder: ").append(path).append("\n\n");

        File parent = dir.getParentFile();
        if (parent != null) sb.append("../ (parent)\n");

        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                sb.append(f.getName());
                if (f.isDirectory()) sb.append("/");
                sb.append("\n");
            }
        } else {
            sb.append("(kosong)");
        }

        return newFixedLengthResponse(Response.Status.OK, "text/plain", sb.toString());
    }

    // 🔹 Download file tunggal
    private Response handleDownload(Map<String, String> params) {
        String filePath = params.get("path");
        if (filePath == null) return newFixedLengthResponse("Parameter 'path' tidak ada");

        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) return newFixedLengthResponse("File tidak ditemukan");

        try {
            FileInputStream fis = new FileInputStream(file);
            Response res = newFixedLengthResponse(Response.Status.OK,
                    "application/octet-stream", fis, file.length());
            res.addHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            return res;
        } catch (Exception e) {
            return newFixedLengthResponse("Error: " + e.getMessage());
        }
    }

    // 🔹 ZIP folder dan kirim hasilnya
    private Response handleZip(Map<String, String> params) {
        String folderPath = params.get("path");
        if (folderPath == null) return newFixedLengthResponse("Parameter 'path' tidak ada");

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory())
            return newFixedLengthResponse("Folder tidak ditemukan");

        try {
            File zipFile = File.createTempFile("folder_", ".zip");
            zipFolder(folder, zipFile);

            FileInputStream fis = new FileInputStream(zipFile);
            Response res = newFixedLengthResponse(Response.Status.OK,
                    "application/zip", fis, zipFile.length());
            res.addHeader("Content-Disposition", "attachment; filename=\"" + folder.getName() + ".zip\"");
            return res;
        } catch (Exception e) {
            Log.e(TAG, "Gagal membuat zip", e);
            return newFixedLengthResponse("Error: " + e.getMessage());
        }
    }

    // 🔹 Delete file
    private Response handleDelete(Map<String, String> params) {
        String filePath = params.get("path");
        if (filePath == null) return newFixedLengthResponse("Parameter 'path' tidak ada");

        File file = new File(filePath);
        if (!file.exists()) return newFixedLengthResponse("File tidak ditemukan");

        if (file.delete()) {
            return newFixedLengthResponse("✅ File dihapus: " + filePath);
        } else {
            return newFixedLengthResponse("❌ Gagal hapus: " + filePath);
        }
    }

    // 🔹 Fungsi bantu: zip folder
    private void zipFolder(File sourceFolder, File zipFile) throws IOException {
        FileOutputStream fos = new FileOutputStream(zipFile);
        ZipOutputStream zos = new ZipOutputStream(fos);
        zipFileRecursive(sourceFolder, sourceFolder.getName(), zos);
        zos.close();
        fos.close();
    }

    private void zipFileRecursive(File fileToZip, String fileName, ZipOutputStream zos) throws IOException {
        if (fileToZip.isHidden()) return;

        if (fileToZip.isDirectory()) {
            if (!fileName.endsWith("/")) fileName += "/";
            zos.putNextEntry(new ZipEntry(fileName));
            zos.closeEntry();

            File[] children = fileToZip.listFiles();
            if (children != null) {
                for (File child : children) {
                    zipFileRecursive(child, fileName + child.getName(), zos);
                }
            }
        } else {
            FileInputStream fis = new FileInputStream(fileToZip);
            ZipEntry zipEntry = new ZipEntry(fileName);
            zos.putNextEntry(zipEntry);
            byte[] bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0) {
                zos.write(bytes, 0, length);
            }
            fis.close();
        }
    }
    // 🔹 Download semua file dalam folder (gambar aja)
    private Response handleDownloadAll(Map<String, String> params) {
        String folderPath = params.get("path");
        if (folderPath == null)
            return newFixedLengthResponse("Parameter 'path' tidak ada");

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory())
            return newFixedLengthResponse("Folder tidak ditemukan");

        try {
            File zipFile = File.createTempFile("images_", ".zip");
            FileOutputStream fos = new FileOutputStream(zipFile);
            ZipOutputStream zos = new ZipOutputStream(fos);

            File[] files = folder.listFiles((dir, name) -> {
                // hanya file gambar umum
                String lower = name.toLowerCase();
                return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                        lower.endsWith(".png") || lower.endsWith(".gif") ||
                        lower.endsWith(".bmp") || lower.endsWith(".webp");
            });

            if (files != null && files.length > 0) {
                for (File f : files) {
                    FileInputStream fis = new FileInputStream(f);
                    ZipEntry zipEntry = new ZipEntry(f.getName());
                    zos.putNextEntry(zipEntry);

                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }

                    zos.closeEntry();
                    fis.close();
                }
            } else {
                zos.putNextEntry(new ZipEntry("info.txt"));
                zos.write("Tidak ada gambar di folder ini".getBytes());
                zos.closeEntry();
            }

            zos.close();
            fos.close();

            FileInputStream fis = new FileInputStream(zipFile);
            Response res = newFixedLengthResponse(Response.Status.OK, "application/zip", fis, zipFile.length());
            res.addHeader("Content-Disposition", "attachment; filename=\"" + folder.getName() + "_images.zip\"");
            return res;

        } catch (Exception e) {
            Log.e(TAG, "Gagal zip semua gambar", e);
            return newFixedLengthResponse("Error: " + e.getMessage());
        }
    }

}
