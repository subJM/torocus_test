package com.brsx.torocus.service;

/**
 * 주소 마이그레이션 서비스 인터페이스
 * 가짜 주소를 실제 메인넷 주소로 교체
 */
public interface IAddressMigrationService {
    
    /**
     * 가짜 주소를 감지하고 실제 메인넷 주소로 교체
     * @param limit 처리할 최대 레코드 수 (null이면 전체 처리)
     * @return 마이그레이션 결과 (성공 수, 실패 수)
     */
    MigrationResult migrateFakeAddressesToReal(Integer limit);
    
    /**
     * 마이그레이션 결과 클래스
     */
    class MigrationResult {
        private int totalProcessed;
        private int fakeAddressesFound;
        private int addressesRegenerated;
        private int failures;
        
        public MigrationResult(int totalProcessed, int fakeAddressesFound, 
                              int addressesRegenerated, int failures) {
            this.totalProcessed = totalProcessed;
            this.fakeAddressesFound = fakeAddressesFound;
            this.addressesRegenerated = addressesRegenerated;
            this.failures = failures;
        }
        
        public int getTotalProcessed() {
            return totalProcessed;
        }
        
        public int getFakeAddressesFound() {
            return fakeAddressesFound;
        }
        
        public int getAddressesRegenerated() {
            return addressesRegenerated;
        }
        
        public int getFailures() {
            return failures;
        }
    }
}

