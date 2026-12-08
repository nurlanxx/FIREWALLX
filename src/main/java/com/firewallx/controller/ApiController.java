package com.firewallx.controller;
import com.firewallx.domain.*;import com.firewallx.engine.*;import com.firewallx.repository.*;import jakarta.validation.Valid;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api") public class ApiController {
 private final RuleRepository rules;private final PacketRepository packets;private final EventRepository events;private final SettingRepository settings;private final FirewallEngine engine;
 public ApiController(RuleRepository r,PacketRepository p,EventRepository e,SettingRepository s,FirewallEngine f){rules=r;packets=p;events=e;settings=s;engine=f;}
 @GetMapping("/rules") public List<FirewallRule> allRules(){return rules.findAllByOrderByPriorityAscIdAsc();}
 @GetMapping("/rules/{id}") public FirewallRule rule(@PathVariable Long id){return rules.findById(id).orElseThrow(()->new NoSuchElementException("Rule not found"));}
 @PostMapping("/rules") public ResponseEntity<FirewallRule> create(@Valid @RequestBody FirewallRule r){validate(r);r.setId(null);FirewallRule saved=rules.save(r);events.save(new EventLog("RULE_CREATED","INFO","Created rule "+saved.getName()));return ResponseEntity.status(201).body(saved);}
 @PutMapping("/rules/{id}") public FirewallRule update(@PathVariable Long id,@Valid @RequestBody FirewallRule r){FirewallRule old=rule(id);validate(r);r.setId(id);r.setCreatedAt(old.getCreatedAt());events.save(new EventLog("RULE_UPDATED","INFO","Updated rule "+r.getName()));return rules.save(r);}
 @DeleteMapping("/rules/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){FirewallRule old=rule(id);rules.delete(old);events.save(new EventLog("RULE_DELETED","WARNING","Deleted rule "+old.getName()));return ResponseEntity.noContent().build();}
 private void validate(FirewallRule r){if(!Set.of("ACCEPT","DROP").contains(up(r.getAction()))||!Set.of("TCP","UDP","ICMP","ANY").contains(up(r.getProtocol()))||!Set.of("INBOUND","OUTBOUND","ANY").contains(up(r.getDirection()))||!CidrMatcher.valid(r.getSourceIp())||!CidrMatcher.valid(r.getDestinationIp()))throw new IllegalArgumentException("Invalid rule action, protocol, direction, or IPv4/CIDR value");if(!r.getPort().equalsIgnoreCase("ANY"))try{int p=Integer.parseInt(r.getPort());if(p<0||p>65535)throw new Exception();}catch(Exception e){throw new IllegalArgumentException("Port must be ANY or 0-65535");}}
 private String up(String s){return s==null?"":s.toUpperCase();}
 @PostMapping("/simulator/simulate") public PacketRecord simulate(@Valid @RequestBody PacketRequest q){return engine.simulate(q);}
 @PostMapping("/simulator/batch") public List<PacketRecord> batch(@Valid @RequestBody List<@Valid PacketRequest> qs){if(qs.size()>100)throw new IllegalArgumentException("Batch limit is 100 packets");return qs.stream().map(engine::simulate).toList();}
 @GetMapping("/simulator/history") public List<PacketRecord> history(){return packets.findTop100ByOrderByTimestampDesc();}
 @GetMapping("/traffic") public List<PacketRecord> traffic(){return history();}
 @GetMapping("/traffic/statistics") public Map<String,Object> trafficStats(){return stats();}
 @GetMapping("/dashboard/statistics") public Map<String,Object> stats(){List<PacketRecord> ps=packets.findAll();long accepted=ps.stream().filter(p->"ACCEPT".equals(p.getDecision())).count();return Map.of("totalRules",rules.count(),"activeRules",rules.findAll().stream().filter(FirewallRule::isEnabled).count(),"totalPackets",ps.size(),"accepted",accepted,"blocked",ps.size()-accepted,"blockRate",ps.isEmpty()?0:Math.round(100.0*(ps.size()-accepted)/ps.size()));}
 @GetMapping("/dashboard/activity") public List<PacketRecord> activity(){return history();}
 @GetMapping("/logs") public List<EventLog> logs(){return events.findAll();}
 @GetMapping(value="/logs/export",produces="text/csv") public String export(){return "id,eventType,severity,description,timestamp\n"+events.findAll().stream().map(e->e.getId()+","+e.getEventType()+","+e.getSeverity()+",\""+e.getDescription().replace("\"","\"\"")+"\","+e.getTimestamp()).reduce("",(a,b)->a+b+"\n");}
 @DeleteMapping("/settings/history") public ResponseEntity<Void> clearHistory(){packets.deleteAll();return ResponseEntity.noContent().build();}
 @GetMapping("/settings") public Map<String,String> getSettings(){Map<String,String> m=new HashMap<>();settings.findAll().forEach(s->m.put(s.getSettingKey(),s.getSettingValue()));return m;}
 @PutMapping("/settings") public Map<String,String> putSettings(@RequestBody Map<String,String> input){input.forEach((k,v)->{if(Set.of("defaultPolicy","refreshInterval","theme").contains(k)){if(k.equals("defaultPolicy")&&!Set.of("ACCEPT","DROP").contains(up(v)))throw new IllegalArgumentException("Policy must be ACCEPT or DROP");settings.save(new ApplicationSetting(k,v));}});return getSettings();}
 @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<Map<String,String>> missing(Exception e){return ResponseEntity.status(404).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler({IllegalArgumentException.class,org.springframework.web.bind.MethodArgumentNotValidException.class}) public ResponseEntity<Map<String,String>> bad(Exception e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()==null?"Invalid request":e.getMessage()));}
}
