package com.firewallx.repository;
import com.firewallx.domain.FirewallRule; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface RuleRepository extends JpaRepository<FirewallRule,Long>{ List<FirewallRule> findAllByOrderByPriorityAscIdAsc(); }
