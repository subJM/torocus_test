-- 버전 1.0.0으로 업데이트
-- 실행 방법: docker compose exec mysql mysql -uroot -p$MYSQL_ROOT_PASSWORD torocus < sql/update_version_1.0.0.sql

UPDATE `sys_config` 
SET `val` = '{"iosVersion":"1.0.0","version":"1.0.0","updateContent":"Initial release with modern version management system","isShowWin":"true","isForced":"false","downloadUrl":"","iosDownloadUrl":""}' 
WHERE `key_` = 'appupdatedata';

-- 업데이트 확인
SELECT `id`, `name`, `key_`, `val` FROM `sys_config` WHERE `key_` = 'appupdatedata';

