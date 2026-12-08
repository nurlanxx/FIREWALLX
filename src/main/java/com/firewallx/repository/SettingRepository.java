package com.firewallx.repository;
import com.firewallx.domain.ApplicationSetting; import org.springframework.data.jpa.repository.JpaRepository;
public interface SettingRepository extends JpaRepository<ApplicationSetting,String>{}
