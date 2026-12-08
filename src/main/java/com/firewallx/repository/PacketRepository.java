package com.firewallx.repository;
import com.firewallx.domain.PacketRecord; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface PacketRepository extends JpaRepository<PacketRecord,Long>{ List<PacketRecord> findTop100ByOrderByTimestampDesc(); }
