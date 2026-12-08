package com.firewallx.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="packet_records")
public class PacketRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String sourceIp,destinationIp,protocol,direction,decision,matchedRuleName,explanation;
 private int port; private Long matchedRuleId; private Instant timestamp=Instant.now(); private boolean demonstration;
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getSourceIp(){return sourceIp;} public void setSourceIp(String v){sourceIp=v;} public String getDestinationIp(){return destinationIp;} public void setDestinationIp(String v){destinationIp=v;} public String getProtocol(){return protocol;} public void setProtocol(String v){protocol=v;} public String getDirection(){return direction;} public void setDirection(String v){direction=v;} public String getDecision(){return decision;} public void setDecision(String v){decision=v;} public String getMatchedRuleName(){return matchedRuleName;} public void setMatchedRuleName(String v){matchedRuleName=v;} public String getExplanation(){return explanation;} public void setExplanation(String v){explanation=v;} public int getPort(){return port;} public void setPort(int v){port=v;} public Long getMatchedRuleId(){return matchedRuleId;} public void setMatchedRuleId(Long v){matchedRuleId=v;} public Instant getTimestamp(){return timestamp;} public void setTimestamp(Instant v){timestamp=v;} public boolean isDemonstration(){return demonstration;} public void setDemonstration(boolean v){demonstration=v;}
}
