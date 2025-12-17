package com.brsx.torocus.common.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.util.Base64;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.UUID;

public class FileUtil {


    /**
     * 上传文件
     *
     * @param file      上传的文件
     * @param targetDir 目标目录
     * @return
     * @throws IOException
     */
    public static File uploadFile(File file, String targetDir) {
        File newImageFile = null;
        if (null != file && !StringUtils.isEmpty(targetDir)) {
            // 文件存储目录 目标目录 + 当前日期
            String targetFilePath = targetDir + DateUtils.getCurrentDate2();

            // 文件存储目录是否存在，不存在则创建
            File targetFile = new File(targetFilePath);
            if (!targetFile.exists()) {
                if (!targetFile.mkdirs()) {
                    throw new RuntimeException("创建文件存储目录失败, path: {}" + targetFile);
                }
            }

            // 后缀名
            String suffix = getFileSuffix(file);
            // 新文件名
            String newImageName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;

            String pathName = targetFile + File.separator;
            newImageFile = new File(pathName, newImageName);
            if (!newImageFile.exists()) {
                InputStream in = null;
                OutputStream out = null;
                try {
                    in = new FileInputStream(file);
                    out = new FileOutputStream(newImageFile);
                    byte[] buffer = new byte[1024 * 1024];
                    int length;
                    while ((length = in.read(buffer)) > 0) {
                        out.write(buffer, 0, length);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    newImageFile = null;
                } finally {
                    try {
                        if (null != in) {
                            in.close();
                        }
                        if (null != out) {
                            out.close();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return newImageFile;
    }

    /**
     * 上传文件
     *
     * @param file      上传的文件
     * @param targetDir 目标目录
     * @return
     * @throws IOException
     */
    public static File uploadFile(MultipartFile file, String targetDir) {
        if (null == file || StringUtils.isEmpty(targetDir)) {
            return null;
        }

        // 文件存储目录 目标目录 + 当前日期
        String targetFilePath = targetDir + DateUtils.getCurrentDate2();

        // 文件存储目录是否存在，不存在则创建
        File targetFile = new File(targetFilePath);
        if (!targetFile.exists()) {
            if (!targetFile.mkdirs()) {
                throw new RuntimeException("创建文件存储目录失败, path:" + targetFile);
            }
        }

        // 后缀名
        String suffix = getFileSuffix(file);
        // 新文件名
        String newImageName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;

        String filePath = targetFile + File.separator;
        File newImageFile = new File(filePath, newImageName);
        // 判断文件是否存在
        if (!newImageFile.exists()) {
            try {
                if (!newImageFile.createNewFile()) {
                    throw new Exception("创建文件失败, path:" + targetFile);
                }
                file.transferTo(newImageFile);
            } catch (Exception e) {
                e.printStackTrace();
                newImageFile = null;
            }
        }
        return newImageFile;
    }


    public static File uploadFile(byte[] buffer, String targetDir, String suffix) {
        if (null == buffer || StringUtils.isEmpty(targetDir) || StringUtils.isEmpty(suffix)) {
            return null;
        }

        // 文件存储目录 目标目录 + 当前日期
        String targetFilePath = targetDir + DateUtils.getCurrentDate2();
        File targetFile = new File(targetFilePath);
        if (!targetFile.exists()) {
            if (!targetFile.mkdirs()) {
                throw new RuntimeException("创建文件存储目录失败, path:" + targetFile);
            }
        }

        // 新图片名 uuid + 文件后缀
        String newImageName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;

        String filePath = targetFile + File.separator;
        File newImageFile = new File(filePath, newImageName);
        // 判断文件是否存在
        if (!newImageFile.exists()) {
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(newImageFile);
                fos.write(buffer);
            } catch (IOException e) {
                e.printStackTrace();
                newImageFile = null;
            } finally {
                if (null != fos) {
                    try {
                        fos.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        return newImageFile;
    }

    public static File uploadSimpleFile(byte[] buffer, String targetFilePath, String fileName) {
        if (null == buffer || StringUtils.isEmpty(targetFilePath) || StringUtils.isEmpty(fileName)) {
            return null;
        }

        // 文件存储目录
        File targetFile = new File(targetFilePath);
        if (!targetFile.exists()) {
            if (!targetFile.mkdirs()) {
                throw new RuntimeException("创建文件存储目录失败, path:" + targetFile);
            }
        }

        String filePath = targetFile + File.separator;
        File newImageFile = new File(filePath, fileName);
        // 判断文件是否存在
        if (!newImageFile.exists()) {
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(newImageFile);
                fos.write(buffer);
            } catch (IOException e) {
                e.printStackTrace();
                newImageFile = null;
            } finally {
                if (null != fos) {
                    try {
                        fos.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        return newImageFile;
    }

    /**
     * 删除文件，只删除文件，不删除目录
     *
     * @param file 要删除的文件
     * @return
     */
    public static boolean deleteFile(File file) {
        boolean result = false;
        if (file.exists()) {
            result = file.delete();
        }
        return result;
    }

    public static byte[] readInputStream(InputStream inStream) throws Exception {
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        //创建一个Buffer字符串
        byte[] buffer = new byte[1024];
        //每次读取的字符串长度，如果为-1，代表全部读取完毕
        int len;
        //使用一个输入流从buffer里把数据读取出来
        while ((len = inStream.read(buffer)) != -1) {
            //用输出流往buffer里写入数据，中间参数代表从哪个位置开始读，len代表读取的长度
            outStream.write(buffer, 0, len);
        }
        //关闭输入流
        inStream.close();
        //把outStream里的数据写入内存
        return outStream.toByteArray();
    }

    public static byte[] readFileToByteArray(File file) {
        byte[] buffer = null;
        try {
            FileInputStream fis = new FileInputStream(file);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[1024];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            fis.close();
            bos.close();
            buffer = bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return buffer;
    }

    /**
     * 获取文件后缀名
     *
     * @param fileName 文件名
     * @return
     */
    public static String getFileSuffix(String fileName) {
        String fileSuffix = "";
        if (!StringUtils.isEmpty(fileName)) {
            int lastIndex = fileName.lastIndexOf("?");
            if (lastIndex == -1) {
                lastIndex = fileName.length();
            }
            fileName = fileName.substring(0, lastIndex);

            int firstIndex = fileName.lastIndexOf(".");
            if (firstIndex != -1) {
                fileSuffix = fileName.substring(firstIndex + 1, fileName.length());
            }
        }
        return fileSuffix;
    }

    /**
     * 获取文件后缀名
     *
     * @param file 文件
     * @return
     */
    public static String getFileSuffix(File file) {
        String fileSuffix = "";
        if (null == file || !file.exists() || file.isDirectory()) {
            return fileSuffix;
        }

        String fileName = file.getName();
        int firstIndex = fileName.lastIndexOf(".");
        if (firstIndex != -1) {
            fileSuffix = fileName.substring(firstIndex + 1, fileName.length());
        }
        return fileSuffix;
    }

    /**
     * 获取文件后缀
     *
     * @param multipartFile
     * @return
     */
    public static String getFileSuffix(MultipartFile multipartFile) {
        String fileSuffix = "";
        String originalFilename = multipartFile.getOriginalFilename();
        if (!StringUtils.isEmpty(originalFilename)) {
            int lastIndex = originalFilename.lastIndexOf(".");
            if (lastIndex != -1) {
                fileSuffix = originalFilename.substring(lastIndex + 1, originalFilename.length());
            }
        }
        return fileSuffix;
    }

    /**
     * base64转换为byte
     *
     * @param imageStr base64串
     * @return
     */
    public static ByteBuffer transBase64ToByte(String imageStr) {
        if (StringUtils.isEmpty(imageStr)) {
            return null;
        }

        ByteBuffer byteBuffer = null;
        // 解密
        try {
            byte[] bytes = Base64.getDecoder().decode(imageStr);
            byteBuffer = ByteBuffer.wrap(bytes);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
        // 处理数据
        return byteBuffer;
    }

    /**
     * 返回图片相对路径
     *
     * @param imagePath 图片路径
     * @param imagePath 图片路径
     * @return
     */
    public static String getRelativePath(String imagePath, String imageDirPath) {
        String relativePath = null;
        if (!StringUtils.isEmpty(imagePath)) {

            File dir = new File(imageDirPath);
            if (dir.exists()) {
                if (dir.isDirectory()) {
                    relativePath = imagePath.replace(dir.getPath(), "");
                }
            }
            //转换windows路径
            relativePath = relativePath.replaceAll("\\\\", "/");
        }
        return relativePath;
    }
}
