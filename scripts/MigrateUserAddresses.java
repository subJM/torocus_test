import java.sql.*;
import java.util.*;

/**
 * 테스트 유저 주소 마이그레이션 스크립트
 * 백엔드 서비스를 직접 호출하는 대신, 주소 생성 로직을 시뮬레이션합니다.
 */
public class MigrateUserAddresses {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/torocus";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "torocus_root_pass_2024";
    
    private static final String[] COINS = {"USDT_TRC20", "TRX", "CNM", "BNB"};
    
    public static void main(String[] args) {
        System.out.println("=== 테스트 유저 주소 마이그레이션 시작 ===");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // 테스트 유저 조회
            List<Long> userIds = getTestUserIds(conn);
            System.out.println("테스트 유저 수: " + userIds.size());
            
            int migratedCount = 0;
            for (Long userId : userIds) {
                System.out.println("\n유저 ID: " + userId);
                
                for (String coin : COINS) {
                    if (!hasAddress(conn, userId, coin)) {
                        // 주소 생성 (실제로는 AddressGenerator를 사용해야 함)
                        String address = generateTestAddress(coin, userId);
                        if (saveAddress(conn, userId, coin, address)) {
                            System.out.println("  ✅ " + coin + ": " + address.substring(0, Math.min(20, address.length())) + "...");
                            migratedCount++;
                        }
                    } else {
                        System.out.println("  ⏭️  " + coin + ": 이미 주소 있음");
                    }
                }
            }
            
            System.out.println("\n=== 마이그레이션 완료 ===");
            System.out.println("생성된 주소 수: " + migratedCount);
            
        } catch (Exception e) {
            System.err.println("오류 발생: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static List<Long> getTestUserIds(Connection conn) throws SQLException {
        List<Long> userIds = new ArrayList<>();
        String sql = "SELECT id FROM user WHERE phone IN (13800138001, 13800138002, 13800138003)";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                userIds.add(rs.getLong("id"));
            }
        }
        return userIds;
    }
    
    private static boolean hasAddress(Connection conn, Long userId, String coinType) throws SQLException {
        String sql = "SELECT COUNT(*) as cnt FROM deposit_address_mapping WHERE user_id = ? AND coin_type = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setString(2, coinType);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt") > 0;
                }
            }
        }
        return false;
    }
    
    private static String generateTestAddress(String coinType, Long userId) {
        // 실제 주소 생성은 AddressGenerator를 사용해야 하지만,
        // 테스트를 위해 간단한 더미 주소 생성
        String prefix = "";
        switch (coinType) {
            case "USDT_TRC20":
            case "TRX":
                prefix = "T";
                break;
            case "BNB":
            case "CNM":
                prefix = "0x";
                break;
        }
        // 더미 주소 생성 (실제로는 AddressGenerator.generateAddress() 사용)
        return prefix + String.format("%034d", userId) + "test" + System.currentTimeMillis();
    }
    
    private static boolean saveAddress(Connection conn, Long userId, String coinType, String address) throws SQLException {
        String sql = "INSERT INTO deposit_address_mapping (user_id, coin_type, external_address, asset_code, status, created, modified) " +
                     "VALUES (?, ?, ?, ?, 1, NOW(), NOW())";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setString(2, coinType);
            stmt.setString(3, address);
            stmt.setString(4, coinType); // asset_code는 coin_type과 동일
            return stmt.executeUpdate() > 0;
        }
    }
}

