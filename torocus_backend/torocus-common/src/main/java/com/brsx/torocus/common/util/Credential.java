package com.brsx.torocus.common.util;

import com.brsx.torocus.common.util.usdt.Address;
import com.google.common.primitives.Bytes;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.Keys;
import org.web3j.crypto.Sign;
import org.web3j.utils.Numeric;

import java.math.BigInteger;

public class Credential {
  private ECKeyPair keyPair;
  
  private Credential(ECKeyPair keyPair){
    this.keyPair = keyPair;
  }
  
  public static Credential create(){
    try{
      ECKeyPair keyPair = Keys.createEcKeyPair();
      return new Credential(keyPair);
    }catch(Exception e){
      
      return null;
    }
  }
  
  public static Credential fromPrivateKey(String key){
    BigInteger privateKey = Numeric.toBigInt(key);
    ECKeyPair keyPair = ECKeyPair.create(privateKey);
    return new Credential(keyPair);
  }
  
  public String getPrivateKey(){
    return keyPair.getPrivateKey().toString(16);
  }
  
  public String getPublicKey(){
    return keyPair.getPublicKey().toString(16);
  }
  
  public Address getAddress(){
    return Address.fromPublicKey(getPublicKey());
  }
  
  public String sign(byte[] txhash){
    Sign.SignatureData sd = Sign.signMessage(txhash,keyPair,false);
    byte[] v = sd.getV();
    v[0] -= 27;
    byte[] output = Bytes.concat(sd.getR(),sd.getS(),v);
    return Numeric.toHexStringNoPrefix(output);
  }
  
  public String sign(String txid){
    byte[] txhash = Numeric.hexStringToByteArray(txid);
    return sign(txhash);
  }
}