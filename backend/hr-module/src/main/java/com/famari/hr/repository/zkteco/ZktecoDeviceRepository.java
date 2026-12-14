package com.famari.hr.repository.zkteco;

import com.famari.hr.entity.zkteco.ZktecoDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ZktecoDeviceRepository extends JpaRepository<ZktecoDevice, Long>, JpaSpecificationExecutor<ZktecoDevice> {

    List<ZktecoDevice> findAllByOrderByCreatedAtDesc();

    List<ZktecoDevice> findByIsActiveTrueOrderByNameAsc();

    List<ZktecoDevice> findByDeviceIdIn(Collection<String> deviceIds);

    boolean existsByDeviceId(String deviceId);

    boolean existsByDeviceIdAndIdNot(String deviceId, Long id);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndIdNot(String serialNumber, Long id);

    long countByIsActiveTrue();
}
