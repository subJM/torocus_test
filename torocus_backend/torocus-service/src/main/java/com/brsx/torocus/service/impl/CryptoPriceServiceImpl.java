package com.brsx.torocus.service.impl;

import com.brsx.torocus.service.CryptoPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CryptoPriceServiceImpl implements CryptoPriceService {
    
    private static final Logger logger = LoggerFactory.getLogger(CryptoPriceServiceImpl.class);
    
    private static final String COINGECKO_API = 
        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,tether,tron,binancecoin,solana&vs_currencies=usd&include_24hr_change=true";
    
    // 캐시된 가격 데이터 (Thread-safe)
    private final Map<String, Map<String, Double>> priceCache = new ConcurrentHashMap<>();
    
    public CryptoPriceServiceImpl() {
        // 서비스 시작 시 즉시 가격 업데이트
        updatePrices();
    }
    
    @Override
    public Map<String, Map<String, Double>> getCryptoPrices() {
        if (priceCache.isEmpty()) {
            // 캐시가 비어있으면 즉시 업데이트 시도
            updatePrices();
        }
        return new HashMap<>(priceCache);
    }
    
    @Override
    @Scheduled(fixedRate = 300000) // 5분마다 (300,000ms)
    public void updatePrices() {
        try {
            logger.info("🔄 Updating crypto prices from CoinGecko...");
            
            URL url = new URL(COINGECKO_API);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                
                // 간단한 JSON 파싱 (org.json 대신 수동 파싱)
                String jsonData = response.toString();
                
                // 기존 캐시 클리어
                priceCache.clear();
                
                // Bitcoin
                priceCache.put("bitcoin", parsePrice(jsonData, "\"bitcoin\""));
                
                // Ethereum
                priceCache.put("ethereum", parsePrice(jsonData, "\"ethereum\""));
                
                // Tether
                priceCache.put("tether", parsePrice(jsonData, "\"tether\""));
                
                // Tron
                priceCache.put("tron", parsePrice(jsonData, "\"tron\""));
                
                // Binancecoin
                priceCache.put("binancecoin", parsePrice(jsonData, "\"binancecoin\""));
                
                // Solana
                priceCache.put("solana", parsePrice(jsonData, "\"solana\""));
                
                logger.info("✅ Crypto prices updated successfully: " + priceCache.size() + " coins");
            } else {
                logger.error("❌ CoinGecko API returned code: " + responseCode);
            }
            
        } catch (Exception e) {
            logger.error("❌ Failed to update crypto prices", e);
        }
    }
    
    /**
     * JSON 문자열에서 특정 코인의 가격 정보 추출
     */
    private Map<String, Double> parsePrice(String json, String coinKey) {
        Map<String, Double> result = new HashMap<>();
        
        try {
            // coinKey 위치 찾기
            int startIndex = json.indexOf(coinKey);
            if (startIndex == -1) return result;
            
            // 해당 코인 블록 추출
            int blockStart = json.indexOf("{", startIndex);
            int blockEnd = json.indexOf("}", blockStart);
            String block = json.substring(blockStart, blockEnd);
            
            // "usd": 값 추출
            int usdIndex = block.indexOf("\"usd\":");
            if (usdIndex != -1) {
                int commaIndex = block.indexOf(",", usdIndex);
                String usdStr = block.substring(usdIndex + 6, commaIndex).trim();
                result.put("usd", Double.parseDouble(usdStr));
            }
            
            // "usd_24h_change": 값 추출
            int changeIndex = block.indexOf("\"usd_24h_change\":");
            if (changeIndex != -1) {
                String changeStr = block.substring(changeIndex + 17).trim();
                // 끝부분 처리 (쉼표 또는 끝)
                if (changeStr.contains(",")) {
                    changeStr = changeStr.substring(0, changeStr.indexOf(","));
                }
                result.put("usd_24h_change", Double.parseDouble(changeStr));
            }
            
        } catch (Exception e) {
            logger.error("Failed to parse price for " + coinKey, e);
        }
        
        return result;
    }
    
    @Override
    public String getChartData(String coinId, String days) {
        try {
            logger.info("📊 Fetching chart data for {} ({}days)", coinId, days);
            
            String url = String.format(
                "https://api.coingecko.com/api/v3/coins/%s/market_chart?vs_currency=usd&days=%s",
                coinId, days
            );
            
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                
                logger.info("✅ Chart data fetched successfully");
                return response.toString();
            } else {
                logger.error("❌ CoinGecko Chart API returned code: " + responseCode);
                return "{\"error\":\"Failed to fetch chart data\"}";
            }
            
        } catch (Exception e) {
            logger.error("❌ Failed to fetch chart data", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}

