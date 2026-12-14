package com.famari.notification.repository.sms;

import com.famari.notification.entity.sms.SmsSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SmsSettingRepository extends JpaRepository<SmsSetting, Long> {

    Optional<SmsSetting> findFirstByOrderByIdAsc();
}
