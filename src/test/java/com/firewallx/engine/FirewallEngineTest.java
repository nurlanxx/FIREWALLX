package com.firewallx.engine;

import com.firewallx.domain.*;
import com.firewallx.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FirewallEngineTest {
    RuleRepository rules; PacketRepository packets; SettingRepository settings; EventRepository events; FirewallEngine engine;
    @BeforeEach void setup(){rules=mock(RuleRepository.class);packets=mock(PacketRepository.class);settings=mock(SettingRepository.class);events=mock(EventRepository.class);when(packets.save(any(PacketRecord.class))).thenAnswer(i->i.getArgument(0));engine=new FirewallEngine(rules,packets,settings,events);}
    FirewallRule rule(String source,String destination,String port,String protocol,String direction,String action,int priority,boolean enabled){FirewallRule r=new FirewallRule();r.setId((long)priority);r.setName("rule-"+priority);r.setSourceIp(source);r.setDestinationIp(destination);r.setPort(port);r.setProtocol(protocol);r.setDirection(direction);r.setAction(action);r.setPriority(priority);r.setEnabled(enabled);return r;}
    PacketRequest tcp(int port){return new PacketRequest("192.168.1.45","10.0.0.10",port,"TCP","OUTBOUND");}
    @Test void acceptsMatchingRule(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","ANY","443","TCP","ANY","ACCEPT",10,true)));assertEquals("ACCEPT",engine.simulate(tcp(443)).getDecision());}
    @Test void dropsMatchingRule(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","ANY","23","TCP","ANY","DROP",10,true)));assertEquals("DROP",engine.simulate(tcp(23)).getDecision());}
    @Test void matchesSourceCidr(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("192.168.1.0/24","ANY","ANY","ANY","ANY","DROP",10,true)));assertEquals("DROP",engine.simulate(tcp(443)).getDecision());}
    @Test void matchesDestinationCidr(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","10.0.0.0/8","ANY","ANY","ANY","DROP",10,true)));assertEquals("DROP",engine.simulate(tcp(443)).getDecision());}
    @Test void portMismatchFallsThrough(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","ANY","80","TCP","ANY","ACCEPT",10,true)));when(settings.findById("defaultPolicy")).thenReturn(java.util.Optional.of(new ApplicationSetting("defaultPolicy","DROP")));assertEquals("DROP",engine.simulate(tcp(443)).getDecision());}
    @Test void protocolMismatchFallsThrough(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","ANY","ANY","UDP","ANY","ACCEPT",10,true)));when(settings.findById("defaultPolicy")).thenReturn(java.util.Optional.of(new ApplicationSetting("defaultPolicy","DROP")));assertEquals("DROP",engine.simulate(tcp(443)).getDecision());}
    @Test void directionMismatchFallsThrough(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","ANY","ANY","ANY","INBOUND","ACCEPT",10,true)));when(settings.findById("defaultPolicy")).thenReturn(java.util.Optional.of(new ApplicationSetting("defaultPolicy","DROP")));assertEquals("DROP",engine.simulate(tcp(443)).getDecision());}
    @Test void disabledRuleIsIgnored(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","ANY","ANY","ANY","ANY","ACCEPT",1,false)));when(settings.findById("defaultPolicy")).thenReturn(java.util.Optional.of(new ApplicationSetting("defaultPolicy","DROP")));assertEquals("DROP",engine.simulate(tcp(443)).getDecision());}
    @Test void lowerPriorityNumberWins(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of(rule("ANY","ANY","ANY","ANY","ANY","DROP",5,true),rule("ANY","ANY","ANY","ANY","ANY","ACCEPT",20,true)));var p=engine.simulate(tcp(443));assertEquals("DROP",p.getDecision());assertEquals("rule-5",p.getMatchedRuleName());}
    @Test void configuredDefaultAcceptsWhenNoRules(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of());when(settings.findById("defaultPolicy")).thenReturn(java.util.Optional.of(new ApplicationSetting("defaultPolicy","ACCEPT")));assertEquals("ACCEPT",engine.simulate(tcp(443)).getDecision());}
    @Test void noRulesDefaultsToDrop(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of());assertEquals("DROP",engine.simulate(tcp(443)).getDecision());}
    @Test void invalidSourceRejected(){assertThrows(IllegalArgumentException.class,()->engine.simulate(new PacketRequest("999.1.1.1","10.0.0.1",80,"TCP","OUTBOUND")));}
    @Test void invalidPortRejected(){assertThrows(IllegalArgumentException.class,()->engine.simulate(new PacketRequest("1.1.1.1","2.2.2.2",65536,"TCP","OUTBOUND")));}
    @Test void invalidProtocolRejected(){assertThrows(IllegalArgumentException.class,()->engine.simulate(new PacketRequest("1.1.1.1","2.2.2.2",80,"GRE","OUTBOUND")));}
    @Test void invalidDirectionRejected(){assertThrows(IllegalArgumentException.class,()->engine.simulate(new PacketRequest("1.1.1.1","2.2.2.2",80,"TCP","SIDEWAYS")));}
    @Test void acceptedPacketPersistsAndAudits(){when(rules.findAllByOrderByPriorityAscIdAsc()).thenReturn(List.of());engine.simulate(tcp(443));verify(packets).save(any(PacketRecord.class));verify(events).save(any(EventLog.class));}
}
