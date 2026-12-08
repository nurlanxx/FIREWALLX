package com.firewallx.repository;
import com.firewallx.domain.EventLog; import org.springframework.data.jpa.repository.JpaRepository;
public interface EventRepository extends JpaRepository<EventLog,Long>{}
