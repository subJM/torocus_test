package com.brsx.torocus.common.util.bitcoin;

import org.bitcoinj.core.*;
import org.bitcoinj.crypto.TransactionSignature;
import org.bitcoinj.params.MainNetParams;
import org.bitcoinj.params.TestNet3Params;
import org.bitcoinj.script.Script;
import org.bitcoinj.script.ScriptBuilder;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

/**
 * Bitcoin 블록체인 유틸리티 클래스
 * - SegWit 지원 BTC 전송
 * - UTXO 기반 수수료 최적화
 * - P2WPKH, P2SH-P2WPKH, P2PKH 주소 생성
 */
public class BitcoinKit {
    private NetworkParameters params; // MainNetParams 또는 TestNet3Params
    private ECKey ecKey; // 서명용 개인키

    public BitcoinKit(String network, String privateKey) {
        this.params = "mainnet".equalsIgnoreCase(network) ? MainNetParams.get() : TestNet3Params.get();
        this.ecKey = ECKey.fromPrivate(new BigInteger(privateKey, 16));
    }

    /**
     * P2WPKH (SegWit Native) 주소 생성
     * @return SegWit 주소 (bc1...)
     */
    public Address generateSegWitAddress() {
        return Address.fromKey(params, ecKey, Script.ScriptType.P2WPKH);
    }

    /**
     * P2SH-P2WPKH (SegWit Compatible) 주소 생성
     * @return P2SH 주소 (3...)
     */
    public Address generateP2SHSegWitAddress() {
        return Address.fromKey(params, ecKey, Script.ScriptType.P2SH);
    }

    /**
     * Legacy P2PKH 주소 생성
     * @return Legacy 주소 (1...)
     */
    public Address generateLegacyAddress() {
        return Address.fromKey(params, ecKey, Script.ScriptType.P2PKH);
    }

    /**
     * BTC 전송 (UTXO 기반, SegWit 지원)
     * @param toAddress 수신 주소
     * @param amount 전송 금액 (BTC 단위)
     * @param utxos 사용 가능한 UTXO 목록
     * @param feePerByte 사토시/바이트 단위의 수수료율
     * @return 트랜잭션 Hex 문자열
     */
    public String sendBTC(String toAddress, BigDecimal amount, List<UTXO> utxos, long feePerByte) throws Exception {
        if (utxos == null || utxos.isEmpty()) {
            throw new IllegalArgumentException("UTXO가 없습니다.");
        }

        Coin amountToSend = Coin.parseCoin(amount.toPlainString());
        long totalInputAmount = utxos.stream().mapToLong(utxo -> utxo.getValue().value).sum();

        if (totalInputAmount < amountToSend.value) {
            throw new IllegalArgumentException("잔액이 부족합니다.");
        }

        Transaction tx = new Transaction(params);
        Address address = Address.fromString(params, toAddress);

        // UTXO 입력 추가
        for (UTXO utxo : utxos) {
            TransactionOutPoint outPoint = new TransactionOutPoint(params, utxo.getIndex(), utxo.getHash());
            TransactionInput input = new TransactionInput(params, tx, new byte[]{}, outPoint);
            tx.addInput(input);
        }

        // 출력 추가 (수신자)
        tx.addOutput(amountToSend, address);

        // 수수료 계산 (SegWit P2WPKH 기준)
        // P2WPKH input: ~68 vbytes (witness data 포함)
        // P2WPKH output: ~31 vbytes
        // Base transaction size: ~10 vbytes
        long estimatedSize = 10 + (utxos.size() * 68) + (tx.getOutputs().size() * 31);
        long fee = estimatedSize * feePerByte;

        long change = totalInputAmount - amountToSend.value - fee;

        if (change < 0) {
            throw new IllegalArgumentException("수수료를 포함한 잔액이 부족합니다. 필요한 수수료: " + Coin.valueOf(fee).toFriendlyString());
        }

        // 거스름돈 출력 추가 (Dust Limit: 546 satoshis)
        if (change > 546) {
            Address changeAddress = generateSegWitAddress();
            tx.addOutput(Coin.valueOf(change), changeAddress);
        }

        // SegWit 서명
        for (int i = 0; i < tx.getInputs().size(); i++) {
            TransactionInput input = tx.getInput(i);
            UTXO utxo = utxos.get(i);
            
            // P2WPKH 스크립트 생성
            Script scriptPubKey = ScriptBuilder.createP2WPKHOutputScript(ecKey);

            // SegWit 서명 해시 계산
            Sha256Hash sighash = tx.hashForWitnessSignature(
                i,
                scriptPubKey,
                utxo.getValue(),
                Transaction.SigHash.ALL,
                false
            );

            ECKey.ECDSASignature sig = ecKey.sign(sighash);
            TransactionSignature txSig = new TransactionSignature(sig, Transaction.SigHash.ALL, false);

            // Witness 데이터 설정
            TransactionWitness witness = TransactionWitness.redeemP2WPKH(txSig, ecKey);
            input.setWitness(witness);
            input.setScriptSig(new Script(new byte[]{})); // SegWit은 scriptSig 비움
        }

        return Utils.HEX.encode(tx.bitcoinSerialize());
    }

    /**
     * UTXO 기반 최적 수수료 계산 (SegWit P2WPKH 기준)
     * @param numInputs 입력 UTXO 개수
     * @param numOutputs 출력 개수 (보통 2개: 수신자, 거스름돈)
     * @param feePerByte 사토시/바이트
     * @return 최적 수수료 (Coin 단위)
     */
    public Coin calculateOptimalFee(int numInputs, int numOutputs, long feePerByte) {
        // P2WPKH input size: ~68 vbytes (witness 포함)
        // P2WPKH output size: ~31 vbytes
        // Base transaction size: ~10 vbytes
        long estimatedSize = 10 + (numInputs * 68) + (numOutputs * 31);
        return Coin.valueOf(estimatedSize * feePerByte);
    }
}
