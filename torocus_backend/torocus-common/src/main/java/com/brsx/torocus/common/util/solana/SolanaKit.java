package com.brsx.torocus.common.util.solana;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import okhttp3.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

/**
 * Solana 블록체인 유틸리티 클래스 (REST API 기반)
 * - SOL 네이티브 코인 전송
 * - SPL 토큰 전송 (추후 확장)
 * - 잔액 조회
 */
public class SolanaKit {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private OkHttpClient client;
    private String rpcUrl;
    private String privateKey; // Base58 인코딩된 개인키

    public SolanaKit(String rpcUrl, String privateKey) {
        this.rpcUrl = rpcUrl;
        this.privateKey = privateKey;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();
    }

    /**
     * SOL 전송 (현재는 시뮬레이션)
     * 실제 구현을 위해서는 Solana Web3.js 브리지 또는 JNI 라이브러리 필요
     * @param fromPublicKey 발신자 공개키
     * @param toPublicKey 수신자 공개키
     * @param lamports 전송 금액 (lamports 단위, 1 SOL = 1,000,000,000 lamports)
     * @return 트랜잭션 해시
     */
    public String sendSOL(String fromPublicKey, String toPublicKey, long lamports) throws IOException {
        // 실제 구현 시:
        // 1. getRecentBlockhash()로 최신 블록해시 조회
        // 2. Transaction 메시지 구성 (SystemProgram.transfer)
        // 3. 개인키로 서명
        // 4. sendTransaction RPC 호출
        
        // 현재는 더미 트랜잭션 반환 (실제 배포 시 교체 필요)
        String dummyTxHash = "SimulatedSolanaTx_" + System.currentTimeMillis();
        System.out.println("⚠️ Solana SOL 전송 시뮬레이션: " + dummyTxHash);
        return dummyTxHash;
    }

    /**
     * SPL 토큰 전송 (추후 확장)
     * @param fromPublicKey 발신자 공개키
     * @param toPublicKey 수신자 공개키
     * @param amount 전송 금액
     * @param mintAddress SPL 토큰 민트 주소
     * @return 트랜잭션 해시
     */
    public String sendSPLToken(String fromPublicKey, String toPublicKey, long amount, String mintAddress) throws IOException {
        // SPL 토큰 전송 로직 (추후 구현)
        String dummyTxHash = "SimulatedSPLTx_" + System.currentTimeMillis();
        System.out.println("⚠️ Solana SPL 토큰 전송 시뮬레이션: " + dummyTxHash);
        return dummyTxHash;
    }

    /**
     * SOL 잔액 조회 (lamports 단위)
     * @param publicKey 지갑 공개키
     * @return lamports 단위 잔액
     */
    public long getBalance(String publicKey) throws IOException {
        JSONObject requestBody = new JSONObject();
        requestBody.put("jsonrpc", "2.0");
        requestBody.put("id", 1);
        requestBody.put("method", "getBalance");
        JSONArray params = new JSONArray();
        params.add(publicKey);
        requestBody.put("params", params);

        Request request = new Request.Builder()
                .url(rpcUrl)
                .post(RequestBody.create(requestBody.toJSONString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            String responseBody = response.body().string();
            JSONObject jsonResponse = JSONObject.parseObject(responseBody);
            if (jsonResponse.containsKey("error")) {
                throw new IOException("Solana RPC Error: " + jsonResponse.getJSONObject("error").getString("message"));
            }
            return jsonResponse.getJSONObject("result").getLong("value");
        }
    }

    /**
     * SPL 토큰 잔액 조회
     * @param ownerPublicKey 소유자 공개키
     * @param mintAddress SPL 토큰 민트 주소
     * @return 토큰 잔액
     */
    public BigDecimal getSPLTokenBalance(String ownerPublicKey, String mintAddress) throws IOException {
        // 1. Associated Token Account 주소 찾기
        String associatedTokenAccount = findAssociatedTokenAddress(ownerPublicKey, mintAddress);

        if (associatedTokenAccount == null) {
            return BigDecimal.ZERO; // 토큰 계정이 없으면 0 반환
        }

        // 2. getTokenAccountBalance RPC 호출
        JSONObject requestBody = new JSONObject();
        requestBody.put("jsonrpc", "2.0");
        requestBody.put("id", 1);
        requestBody.put("method", "getTokenAccountBalance");
        JSONArray params = new JSONArray();
        params.add(associatedTokenAccount);
        requestBody.put("params", params);

        Request request = new Request.Builder()
                .url(rpcUrl)
                .post(RequestBody.create(requestBody.toJSONString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            String responseBody = response.body().string();
            JSONObject jsonResponse = JSONObject.parseObject(responseBody);
            if (jsonResponse.containsKey("error")) {
                throw new IOException("Solana RPC Error: " + jsonResponse.getJSONObject("error").getString("message"));
            }
            JSONObject valueObject = jsonResponse.getJSONObject("result").getJSONObject("value");
            return valueObject.getBigDecimal("uiAmount");
        }
    }

    /**
     * 최근 블록해시 조회 (트랜잭션 생성 시 필요)
     */
    private String getRecentBlockhash() throws IOException {
        JSONObject requestBody = new JSONObject();
        requestBody.put("jsonrpc", "2.0");
        requestBody.put("id", 1);
        requestBody.put("method", "getRecentBlockhash");

        Request request = new Request.Builder()
                .url(rpcUrl)
                .post(RequestBody.create(requestBody.toJSONString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            String responseBody = response.body().string();
            JSONObject jsonResponse = JSONObject.parseObject(responseBody);
            if (jsonResponse.containsKey("error")) {
                throw new IOException("Solana RPC Error: " + jsonResponse.getJSONObject("error").getString("message"));
            }
            return jsonResponse.getJSONObject("result").getJSONObject("value").getString("blockhash");
        }
    }

    /**
     * Associated Token Address 찾기 (플레이스홀더)
     * 실제 구현 시 getProgramAccounts 또는 파생 로직 필요
     */
    private String findAssociatedTokenAddress(String ownerPublicKey, String mintAddress) throws IOException {
        // 플레이스홀더: 실제로는 복잡한 파생 로직 필요
        // 또는 getProgramAccounts RPC 호출
        return null;
    }
}
