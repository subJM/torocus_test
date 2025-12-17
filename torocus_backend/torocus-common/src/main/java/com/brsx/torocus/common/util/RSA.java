package com.brsx.torocus.common.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;
/**
 * 描述:RSA非对称加密解密
 * @author colonel_zhou
 * 2020 年 下午2:34:18
 * @name:RSA
 */
public class RSA {
	    
	    //非对称加密算法
		public static final String key_algorithm="RSA";
		
		//密钥长度，dh算法默认密钥长度为1024，密钥长度规则必须是64的倍数，范围到512-1024
		private static final int key_size = 1024;
		
		private static final String map_public_key = "pkey";
		
		private static final String map_private_key = "prvkey";
		
		/**
		 * 初始化甲方密匙
		 * @return
		 * @throws Exception
		 */
		public static Map<String, Object> initKey() throws Exception{
			//实例化秘钥对生成器
			KeyPairGenerator keyPairGenerator 
			= KeyPairGenerator.getInstance(key_algorithm);
			//初始化
			keyPairGenerator.initialize(key_size);
			//生产密匙对
			KeyPair keyPair = keyPairGenerator.generateKeyPair();
			
			//甲方公钥
			RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
			//甲方私钥
			RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
		    
			Map<String, Object> map = new HashMap<>();
			map.put(map_public_key, publicKey);
			map.put(map_private_key, privateKey);
			
			return map;
		}
		
		/**
		 * 获取私钥
		 * @param map
		 * @return
		 */
		public static byte[] getPrivateKey(Map<String, Object> map){
			Key key = (Key) map.get(map_private_key);
			return key.getEncoded();
		}
		/**
		 * 获取公钥
		 * @param map
		 * @return
		 */
		public static byte[] getPublicKey(Map<String, Object> map){
			Key key = (Key) map.get(map_public_key);
			return key.getEncoded();
		}
		
		
		/**
		 * 私钥加密
		 * @param data
		 * @param privateKey
		 * @return
		 * @throws Exception
		 */
		public static byte[] encrytByPrivateKey(byte[] data,byte[] privateKey) throws Exception{
			//取的私钥
			PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(privateKey);
			//实例化密钥工厂
			KeyFactory keyFactory = KeyFactory.getInstance(key_algorithm);
			//生产私钥
			PrivateKey privKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec);
			
			Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
			cipher.init(Cipher.ENCRYPT_MODE, privKey);
			return cipher.doFinal(data);
		}
		
		/**
		 * 公钥加密
		 * @param data
		 * @param publicKey
		 * @return
		 * @throws Exception
		 */
		public static byte[] encrytByPublicKey(byte[] data,byte[] publicKey) throws Exception{
			//获取公钥
			X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(publicKey);
			//实例化密钥工厂
			KeyFactory keyFactory = KeyFactory.getInstance(key_algorithm);
			
			//生产公钥
			PublicKey pKey = keyFactory.generatePublic(x509EncodedKeySpec);
			
			Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
			cipher.init(Cipher.ENCRYPT_MODE, pKey);
			return cipher.doFinal(data);
		}
		
		/**
		 * 公钥解密
		 * @param data
		 * @param publicKey
		 * @return
		 * @throws Exception
		 */
		public static byte[] decryptByPublicKey(byte[] data,byte[] publicKey) throws Exception{
			//获取公钥
			X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(publicKey);
			//实例化密钥工厂
			KeyFactory keyFactory = KeyFactory.getInstance(key_algorithm);
			
			//生产公钥
			PublicKey pKey = keyFactory.generatePublic(x509EncodedKeySpec);
			
			Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
			
			cipher.init(Cipher.DECRYPT_MODE, pKey);
			return cipher.doFinal(data);
		}
		
		/**
		 * 私钥解密
		 * @param data
		 * @param privateKey
		 * @return
		 * @throws Exception
		 */
		public static byte[] decryptByPrivateKey(byte[] data,byte[] privateKey) throws Exception{
			//取的私钥
			PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(privateKey);
			//实例化密钥工厂
			KeyFactory keyFactory = KeyFactory.getInstance(key_algorithm);
			//生产私钥
			PrivateKey privKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec);
			
			Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
			cipher.init(Cipher.DECRYPT_MODE, privKey);
			return cipher.doFinal(data);
		}
		
		public static void main(String[] args) throws Exception {
			Map<String, Object> ob = initKey();

			String encryptStr = "";
			String depcrptStr = "";
			
			String source = "你好";
			System.out.println("源字符串:" + source);
			//私钥加密，公钥解密
			encryptStr = Base64.encodeBase64String(encrytByPrivateKey(source.getBytes(), getPrivateKey(ob)));
			System.out.println(encryptStr);
			depcrptStr =  new String(decryptByPublicKey(Base64.decodeBase64(encryptStr), getPublicKey(ob)));
			System.out.println(depcrptStr);
			System.out.println("==============================");
			//公钥加密，私钥解密
			System.out.println();
			encryptStr=Base64.encodeBase64String(encrytByPublicKey(source.getBytes(), getPublicKey(ob)));
			System.out.println(encryptStr);
			
		}
}
