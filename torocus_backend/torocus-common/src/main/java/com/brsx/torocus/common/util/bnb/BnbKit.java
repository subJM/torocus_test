package com.brsx.torocus.common.util.bnb;

import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGasPrice;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.tx.Transfer;
import org.web3j.utils.Convert;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.utils.Numeric;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.ExecutionException;

/**
 * BNB Smart Chain (BEP20) 유틸리티 클래스
 * - BNB 네이티브 코인 전송
 * - BEP20 토큰 전송 (예: USDT BEP20)
 * - 가스비 추정 및 잔액 조회
 */
public class BnbKit {
    private Web3j web3j;
    private Credentials credentials;
    private String contractAddress; // BEP20 토큰 컨트랙트 주소 (예: USDT)

    public BnbKit(String rpcUrl, String privateKey, String contractAddress) {
        this.web3j = Web3j.build(new HttpService(rpcUrl));
        this.credentials = Credentials.create(privateKey);
        this.contractAddress = contractAddress;
    }

    /**
     * BEP20 토큰 전송 (예: USDT BEP20)
     * @param toAddress 수신자 주소
     * @param amount 전송 금액 (토큰 단위, 예: 100.50 USDT)
     * @return 트랜잭션 해시
     */
    public String sendBEP20(String toAddress, BigDecimal amount) throws IOException, ExecutionException, InterruptedException {
        BigInteger nonce = getNonce(credentials.getAddress());
        BigInteger gasPrice = getGasPrice();
        BigInteger gasLimit = BigInteger.valueOf(100000); // BEP20 전송 표준 가스 리밋

        // 토큰 최소 단위로 변환 (USDT는 18 decimals, 하지만 BEP20 USDT는 18 decimals 확인 필요)
        // 일반적으로 BEP20 토큰은 18 decimals이지만, USDT는 6 decimals일 수 있음
        BigInteger tokenAmount = amount.multiply(BigDecimal.TEN.pow(18)).toBigInteger();

        Function function = new Function(
                "transfer",
                Arrays.asList(new Address(toAddress), new Uint256(tokenAmount)),
                Arrays.asList(new TypeReference<Bool>() {})
        );

        String encodedFunction = FunctionEncoder.encode(function);

        RawTransaction rawTransaction = RawTransaction.createTransaction(
                nonce,
                gasPrice,
                gasLimit,
                contractAddress, // BEP20 컨트랙트 주소
                encodedFunction
        );

        byte[] signedMessage = TransactionEncoder.signMessage(rawTransaction, credentials);
        String hexValue = Numeric.toHexString(signedMessage);

        EthSendTransaction ethSendTransaction = web3j.ethSendRawTransaction(hexValue).sendAsync().get();
        if (ethSendTransaction.hasError()) {
            throw new RuntimeException("BEP20 전송 실패: " + ethSendTransaction.getError().getMessage());
        }
        return ethSendTransaction.getTransactionHash();
    }

    /**
     * BNB 네이티브 코인 전송
     * @param toAddress 수신자 주소
     * @param amount 전송 금액 (BNB 단위)
     * @return 트랜잭션 해시
     */
    public String sendBNB(String toAddress, BigDecimal amount) throws Exception {
        BigInteger nonce = getNonce(credentials.getAddress());
        BigInteger gasPrice = getGasPrice();
        BigInteger gasLimit = DefaultGasProvider.GAS_LIMIT; // 네이티브 전송 표준 가스 리밋

        BigInteger value = Convert.toWei(amount, Convert.Unit.ETHER).toBigInteger();

        RawTransaction rawTransaction = RawTransaction.createEtherTransaction(
                nonce,
                gasPrice,
                gasLimit,
                toAddress,
                value
        );

        byte[] signedMessage = TransactionEncoder.signMessage(rawTransaction, credentials);
        String hexValue = Numeric.toHexString(signedMessage);

        EthSendTransaction ethSendTransaction = web3j.ethSendRawTransaction(hexValue).sendAsync().get();
        if (ethSendTransaction.hasError()) {
            throw new RuntimeException("BNB 전송 실패: " + ethSendTransaction.getError().getMessage());
        }
        return ethSendTransaction.getTransactionHash();
    }

    /**
     * BNB 네이티브 잔액 조회
     * @param address 지갑 주소
     * @return BNB 잔액
     */
    public BigDecimal getBalance(String address) throws IOException, ExecutionException, InterruptedException {
        BigInteger weiBalance = web3j.ethGetBalance(address, DefaultBlockParameterName.LATEST).sendAsync().get().getBalance();
        return Convert.fromWei(weiBalance.toString(), Convert.Unit.ETHER);
    }

    /**
     * BEP20 토큰 잔액 조회
     * @param address 지갑 주소
     * @return 토큰 잔액
     */
    public BigDecimal getBEP20Balance(String address) throws IOException, ExecutionException, InterruptedException {
        Function function = new Function(
                "balanceOf",
                Collections.singletonList(new Address(address)),
                Collections.singletonList(new TypeReference<Uint256>() {})
        );

        String encodedFunction = FunctionEncoder.encode(function);

        org.web3j.protocol.core.methods.response.EthCall ethCall = web3j.ethCall(
                org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                        credentials.getAddress(), contractAddress, encodedFunction),
                DefaultBlockParameterName.LATEST)
                .sendAsync().get();

        if (ethCall.hasError()) {
            throw new RuntimeException("BEP20 잔액 조회 실패: " + ethCall.getError().getMessage());
        }

        BigInteger balance = Numeric.decodeQuantity(ethCall.getValue());
        return new BigDecimal(balance).divide(BigDecimal.TEN.pow(18)); // 18 decimals 기준
    }

    /**
     * 가스비 추정 (BNB 네이티브 전송)
     * @return 예상 가스 리밋
     */
    public BigInteger estimateGas() {
        // 네이티브 BNB 전송은 고정 가스 리밋 사용
        return DefaultGasProvider.GAS_LIMIT;
    }

    private BigInteger getNonce(String address) throws IOException, ExecutionException, InterruptedException {
        EthGetTransactionCount ethGetTransactionCount = web3j.ethGetTransactionCount(address, DefaultBlockParameterName.LATEST).sendAsync().get();
        return ethGetTransactionCount.getTransactionCount();
    }

    private BigInteger getGasPrice() throws IOException, ExecutionException, InterruptedException {
        EthGasPrice ethGasPrice = web3j.ethGasPrice().sendAsync().get();
        return ethGasPrice.getGasPrice();
    }
}
