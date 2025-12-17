package com.brsx.torocus.common.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;

/**
 * AES工具类
 *
 * @author Administrator
 */
public class AES {

    private static String key = "ZArRxwIEO3CffamQCa1YwkwJky/uk3w9CBueQ3h4iwc=";
    private static Cipher encryptCipher = null;
    private static Cipher decryptCipher = null;

    private static final String algorithm = "AES";
    //AES长度要求128 或者 192 或者 256
    private static final int key_size = 256;

    private static final String encode = "utf-8";

    static {
        try {
            encryptCipher = Cipher.getInstance(algorithm);
            encryptCipher.init(Cipher.ENCRYPT_MODE, parseKey(key));

            decryptCipher = Cipher.getInstance(algorithm);
            decryptCipher.init(Cipher.DECRYPT_MODE, parseKey(key));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 转换key
     *
     * @param keyStr
     * @return
     */
    private static Key parseKey(String keyStr) {
        Key key = new SecretKeySpec(Base64.decodeBase64(keyStr), algorithm);
        return key;
    }

    /**
     * 加密字符串
     *
     * @param str
     * @return
     * @throws Exception
     */
    public static String encrypt(String str) throws Exception {
        byte[] data = encryptCipher.doFinal(str.getBytes(encode));
        return Base64.encodeBase64String(data);
    }

    /**
     * 解密字符串
     *
     * @param str
     * @return
     * @throws Exception
     */
    public static String decrypt(String str) throws Exception {
        byte[] data = decryptCipher.doFinal(Base64.decodeBase64(str));
        return new String(data, encode);
    }


    private static byte[] createKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(algorithm);
        keyGenerator.init(key_size);
        Key aeskey = keyGenerator.generateKey();
        return aeskey.getEncoded();
    }

    public static void main(String[] args) throws Exception {

        System.out.println(decrypt("NkL34JGlJYR4Oin2PzkN6A=="));
    }

}
